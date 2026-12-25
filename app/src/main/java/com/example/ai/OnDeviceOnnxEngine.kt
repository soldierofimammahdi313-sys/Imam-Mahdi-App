package com.example.ai

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.providers.NNAPIFlags
import android.content.Context
import android.os.Build
import android.util.Log
import com.example.data.HardwareBackend
import com.example.data.HardwareExecutionProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.nio.LongBuffer
import java.util.EnumSet
import kotlin.math.sqrt

private const val TAG = "OnDeviceOnnxEngine"
private const val MODEL_ASSET_PATH = "ai/bge_micro_v2_int8.onnx"
private const val EMBED_DIM = 384

/**
 * Self-contained 100% offline open-source ONNX Runtime neural embedding engine.
 * Probes device hardware (NNAPI NPU/DSP on API 29+, XNNPACK ARM64 SIMD CPU) and safely falls back
 * if an OEM driver lacks op support or if executing in a headless JVM unit test environment.
 */
class OnDeviceOnnxEngine(private val context: Context) {

    private val initMutex = Mutex()
    private val inferMutex = Mutex()

    @Volatile
    private var initialized = false

    private var tokenizer: WordPieceTokenizer? = null
    private var ortEnv: OrtEnvironment? = null
    private var ortSession: OrtSession? = null

    @Volatile
    var profile: HardwareExecutionProfile = HardwareExecutionProfile(
        abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a",
        sdkInt = Build.VERSION.SDK_INT,
        threadCount = Runtime.getRuntime().availableProcessors().coerceIn(2, 6)
    )
        private set

    suspend fun ensureInitialized(corpusVectorCount: Int = 0): HardwareExecutionProfile {
        if (initialized) {
            if (corpusVectorCount > 0 && profile.vectorCorpusCount != corpusVectorCount) {
                profile = profile.copy(vectorCorpusCount = corpusVectorCount)
            }
            return profile
        }
        return initMutex.withLock {
            if (initialized) return@withLock profile
            withContext(Dispatchers.IO) {
                val cores = Runtime.getRuntime().availableProcessors().coerceIn(2, 6)
                val primaryAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a"

                tokenizer = runCatching { WordPieceTokenizer.fromAsset(context) }
                    .onFailure { Log.w(TAG, "Tokenizer asset load failed", it) }
                    .getOrNull()

                var backend = HardwareBackend.FALLBACK_VECTOR_FTS
                var ready = false

                try {
                    val env = OrtEnvironment.getEnvironment()
                    val modelBytes = context.assets.open(MODEL_ASSET_PATH).use { it.readBytes() }

                    val nnapiAttempt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        runCatching {
                            val opts = OrtSession.SessionOptions().apply {
                                setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
                                setIntraOpNumThreads(cores)
                                setMemoryPatternOptimization(true)
                                addNnapi(EnumSet.of(NNAPIFlags.USE_FP16))
                            }
                            env.createSession(modelBytes, opts).also { sess ->
                                // Quick warm-up verification so buggy OEM NNAPI drivers trip immediately
                                runWarmup(env, sess)
                            }
                        }
                    } else {
                        Result.failure(UnsupportedOperationException("NNAPI requires API 29+"))
                    }

                    if (nnapiAttempt.isSuccess) {
                        ortEnv = env
                        ortSession = nnapiAttempt.getOrThrow()
                        backend = HardwareBackend.NNAPI_NPU
                        ready = true
                    } else {
                        val xnnAttempt = runCatching {
                            val opts = OrtSession.SessionOptions().apply {
                                setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
                                setIntraOpNumThreads(cores)
                                setMemoryPatternOptimization(true)
                                setCPUArenaAllocator(true)
                                runCatching { addXnnpack(mapOf("intra_op_num_threads" to cores.toString())) }
                            }
                            env.createSession(modelBytes, opts).also { sess ->
                                runWarmup(env, sess)
                            }
                        }
                        if (xnnAttempt.isSuccess) {
                            ortEnv = env
                            ortSession = xnnAttempt.getOrThrow()
                            backend = HardwareBackend.CPU_XNNPACK
                            ready = true
                        } else {
                            Log.w(TAG, "XNNPACK session init failed; falling back to FTS+Vector", xnnAttempt.exceptionOrNull())
                        }
                    }
                } catch (t: Throwable) {
                    // Graceful handling in headless JVM Robolectric tests where Android bionic .so isn't loaded
                    Log.i(TAG, "ONNX native runtime unavailable in current host; using Vector+FTS fallback: ${t.message}")
                }

                profile = HardwareExecutionProfile(
                    backend = backend,
                    threadCount = cores,
                    abi = primaryAbi,
                    sdkInt = Build.VERSION.SDK_INT,
                    modelName = "bge-micro-v2-int8.onnx",
                    modelSizeMb = 16.6f,
                    vectorCorpusCount = corpusVectorCount,
                    lastInferenceMs = profile.lastInferenceMs,
                    lastRagLatencyMs = profile.lastRagLatencyMs,
                    onnxReady = ready
                )
                initialized = true
                profile
            }
        }
    }

    private fun runWarmup(env: OrtEnvironment, session: OrtSession) {
        val ids = longArrayOf(101L, 7592L, 102L)
        val mask = longArrayOf(1L, 1L, 1L)
        val types = longArrayOf(0L, 0L, 0L)
        val shape = longArrayOf(1L, 3L)
        OnnxTensor.createTensor(env, LongBuffer.wrap(ids), shape).use { tIds ->
            OnnxTensor.createTensor(env, LongBuffer.wrap(mask), shape).use { tMask ->
                OnnxTensor.createTensor(env, LongBuffer.wrap(types), shape).use { tTypes ->
                    session.run(
                        mapOf(
                            "input_ids" to tIds,
                            "attention_mask" to tMask,
                            "token_type_ids" to tTypes
                        )
                    ).use { res ->
                        res[0].value
                    }
                }
            }
        }
    }

    suspend fun embedQuery(expandedQuery: String): FloatArray? {
        ensureInitialized(profile.vectorCorpusCount)
        val env = ortEnv ?: return null
        val session = ortSession ?: return null
        val tok = tokenizer ?: return null

        return inferMutex.withLock {
            withContext(Dispatchers.Default) {
                runCatching {
                    val t0 = System.nanoTime()
                    val tokenized = tok.tokenize(expandedQuery)
                    val len = tokenized.inputIds.size
                    val shape = longArrayOf(1L, len.toLong())

                    OnnxTensor.createTensor(env, LongBuffer.wrap(tokenized.inputIds), shape).use { tIds ->
                        OnnxTensor.createTensor(env, LongBuffer.wrap(tokenized.attentionMask), shape).use { tMask ->
                            OnnxTensor.createTensor(env, LongBuffer.wrap(tokenized.tokenTypeIds), shape).use { tTypes ->
                                session.run(
                                    mapOf(
                                        "input_ids" to tIds,
                                        "attention_mask" to tMask,
                                        "token_type_ids" to tTypes
                                    )
                                ).use { result ->
                                    @Suppress("UNCHECKED_CAST")
                                    val tensor = result[0].value as Array<Array<FloatArray>>
                                    val pooled = FloatArray(EMBED_DIM)
                                    val seqMatrix = tensor[0]
                                    for (t in 0 until len) {
                                        val row = seqMatrix[t]
                                        for (d in 0 until EMBED_DIM) {
                                            pooled[d] += row[d]
                                        }
                                    }
                                    var norm = 0.0
                                    for (d in 0 until EMBED_DIM) {
                                        pooled[d] /= len.toFloat()
                                        norm += (pooled[d] * pooled[d]).toDouble()
                                    }
                                    val denom = sqrt(norm).toFloat().coerceAtLeast(1e-9f)
                                    for (d in 0 until EMBED_DIM) {
                                        pooled[d] /= denom
                                    }
                                    val elapsedMs = ((System.nanoTime() - t0) / 1_000_000L).coerceAtLeast(1L)
                                    profile = profile.copy(lastInferenceMs = elapsedMs)
                                    pooled
                                }
                            }
                        }
                    }
                }.onFailure {
                    Log.w(TAG, "ONNX inference error; falling back to lexical FTS", it)
                }.getOrNull()
            }
        }
    }

    fun updateRagLatency(totalMs: Long, vectorCount: Int) {
        profile = profile.copy(
            lastRagLatencyMs = totalMs,
            vectorCorpusCount = vectorCount
        )
    }

    fun release() {
        runCatching { ortSession?.close() }
        runCatching { ortEnv?.close() }
        ortSession = null
        ortEnv = null
    }
}
