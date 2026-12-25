package com.example.ai

import android.content.Context
import java.io.BufferedInputStream
import java.io.DataInputStream
import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Loads the pre-computed 384-dim INT8 quantized embedding index (~2.6 MB for 6,729 passages)
 * generated from TaylorAI/bge-micro-v2 and performs fast integer dot-product similarity scans.
 */
class PrecomputedVectorStore private constructor(
    val dim: Int,
    val count: Int,
    private val ids: Array<String>,
    private val scales: FloatArray,
    private val flatVecs: ByteArray
) {
    data class VectorHit(val id: String, val score: Float)

    fun topK(queryEmbedding: FloatArray, k: Int = 24): List<VectorHit> {
        if (count == 0 || queryEmbedding.size != dim) return emptyList()

        // Scalar-quantize normalized query vector to INT8 once per query for fast integer inner loop
        var qMax = 1e-6f
        for (v in queryEmbedding) {
            val a = abs(v)
            if (a > qMax) qMax = a
        }
        val qScale = qMax / 127.0f
        val qQuant = IntArray(dim) { i ->
            (queryEmbedding[i] / qScale).roundToInt().coerceIn(-127, 127)
        }

        val heap = PriorityQueue<VectorHit>(k + 1, compareBy { it.score })
        for (row in 0 until count) {
            val base = row * dim
            var acc = 0
            for (d in 0 until dim) {
                acc += qQuant[d] * flatVecs[base + d].toInt()
            }
            val score = acc * qScale * scales[row]
            if (heap.size < k) {
                heap.offer(VectorHit(ids[row], score))
            } else if (score > heap.peek()!!.score) {
                heap.poll()
                heap.offer(VectorHit(ids[row], score))
            }
        }
        return heap.sortedByDescending { it.score }
    }

    companion object {
        fun loadFromAssets(
            context: Context,
            assetPath: String = "ai/corpus_vec_int8.bin"
        ): PrecomputedVectorStore {
            context.assets.open(assetPath).use { raw ->
                val dis = DataInputStream(BufferedInputStream(raw, 64 * 1024))
                val magic = ByteArray(4)
                dis.readFully(magic)
                require(String(magic, Charsets.US_ASCII) == "IMCV") { "Invalid vector store header" }
                val version = dis.readInt()
                require(version == 1) { "Unsupported vector store version: $version" }
                val dim = dis.readInt()
                val count = dis.readInt()

                val ids = Array(count) { "" }
                val scales = FloatArray(count)
                val flatVecs = ByteArray(count * dim)
                val idBuf = ByteArray(256)

                for (i in 0 until count) {
                    val idLen = dis.readUnsignedShort()
                    val buf = if (idLen <= idBuf.size) idBuf else ByteArray(idLen)
                    dis.readFully(buf, 0, idLen)
                    ids[i] = String(buf, 0, idLen, Charsets.UTF_8)
                    scales[i] = dis.readFloat()
                    dis.readFully(flatVecs, i * dim, dim)
                }
                return PrecomputedVectorStore(dim, count, ids, scales, flatVecs)
            }
        }
    }
}
