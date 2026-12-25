package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ai.MultilingualIslamicNormalizer
import com.example.ai.OnDeviceOnnxEngine
import com.example.ai.PrecomputedVectorStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Entity(tableName = "corpus_passages")
data class CorpusPassageEntity(
    @PrimaryKey val id: String,
    val sourceType: String,     // QURAN, HADITH, FIQH, NAHJ, SAHIFA, ARTICLE, BATTLE, ASMA, DUA
    val title: String,
    val arabicText: String,
    val englishText: String,
    val urduText: String,
    val searchableText: String,
    val citationLabel: String,
    val targetTab: Int,
    val targetId: String,
    val schoolSummary: String = ""
)

@Fts4(contentEntity = CorpusPassageEntity::class)
@Entity(tableName = "corpus_passages_fts")
data class CorpusPassageFtsEntity(
    val title: String,
    val searchableText: String
)

@Dao
interface CorpusRagDao {
    @Query("SELECT COUNT(*) FROM corpus_passages")
    suspend fun countPassages(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CorpusPassageEntity>)

    @Query(
        """
        SELECT p.* FROM corpus_passages p
        JOIN corpus_passages_fts f ON p.rowid = f.rowid
        WHERE corpus_passages_fts MATCH :ftsQuery
        LIMIT :limit
        """
    )
    suspend fun searchFts(ftsQuery: String, limit: Int = 24): List<CorpusPassageEntity>

    @Query("SELECT * FROM corpus_passages WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<String>): List<CorpusPassageEntity>

    @Query("SELECT * FROM corpus_passages WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CorpusPassageEntity?

    @Query("SELECT * FROM corpus_passages WHERE sourceType = 'QURAN' AND targetId = :surahNum LIMIT :limit")
    suspend fun getSurahPassages(surahNum: String, limit: Int = 5): List<CorpusPassageEntity>
}

@Database(
    entities = [CorpusPassageEntity::class, CorpusPassageFtsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SanctuaryRagDatabase : RoomDatabase() {
    abstract fun corpusDao(): CorpusRagDao

    companion object {
        @Volatile
        private var INSTANCE: SanctuaryRagDatabase? = null

        fun getInstance(context: Context): SanctuaryRagDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SanctuaryRagDatabase::class.java,
                    "sanctuary_offline_rag.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}

data class RetrievedEvidence(
    val passage: CorpusPassageEntity,
    val rrfScore: Double,
    val vectorSimilarity: Float
)

data class HybridRagResult(
    val evidence: List<RetrievedEvidence>,
    val latencyMs: Long,
    val inferenceMs: Long,
    val backend: HardwareBackend,
    val detectedLanguage: String
)

class CorpusRagRepository(
    private val context: Context,
    private val dataRepo: SanctuaryDataRepository,
    val onnxEngine: OnDeviceOnnxEngine
) {
    private val db = SanctuaryRagDatabase.getInstance(context)
    private val dao = db.corpusDao()
    private val indexMutex = Mutex()

    @Volatile
    private var vectorStore: PrecomputedVectorStore? = null

    @Volatile
    private var indexed = false

    suspend fun ensureReady(): Int {
        if (indexed && vectorStore != null) return vectorStore?.count ?: 0
        return indexMutex.withLock {
            withContext(Dispatchers.IO) {
                if (vectorStore == null) {
                    vectorStore = runCatching { PrecomputedVectorStore.loadFromAssets(context) }.getOrNull()
                }
                val vecCount = vectorStore?.count ?: 0
                onnxEngine.ensureInitialized(vecCount)

                val existing = dao.countPassages()
                if (existing < 6700) {
                    val passages = buildAllPassages()
                    // Insert in clean transaction batches
                    passages.chunked(500).forEach { batch ->
                        dao.insertAll(batch)
                    }
                }
                indexed = true
                vecCount
            }
        }
    }

    private suspend fun buildAllPassages(): List<CorpusPassageEntity> {
        val list = ArrayList<CorpusPassageEntity>(6800)

        val surahs = runCatching { dataRepo.loadQuranCorpus() }.getOrDefault(emptyList())
        for (s in surahs) {
            for (a in s.ayahs) {
                val normAr = MultilingualIslamicNormalizer.normalizeArabicScript(a.arabic)
                val normUr = MultilingualIslamicNormalizer.normalizeArabicScript(a.urdu)
                list.add(
                    CorpusPassageEntity(
                        id = "quran:${s.number}:${a.numberInSurah}",
                        sourceType = "QURAN",
                        title = "Surah ${s.englishName} (${s.number}:${a.numberInSurah}) · ${s.englishTranslation}",
                        arabicText = a.arabic,
                        englishText = a.english,
                        urduText = a.urdu,
                        searchableText = "${s.englishName} ${s.englishTranslation} ${s.arabicName} ${s.number}:${a.numberInSurah} ${a.english} ${a.urdu} ${a.arabic} $normAr $normUr",
                        citationLabel = "Qur'an ${s.number}:${a.numberInSurah}",
                        targetTab = 1,
                        targetId = s.number.toString()
                    )
                )
            }
        }

        val hadithCols = runCatching { dataRepo.loadHadithCollections() }.getOrDefault(emptyList())
        val seenH = HashSet<String>()
        for (col in hadithCols) {
            col.hadiths.forEachIndexed { idx, h ->
                var pid = "hadith:${col.id}:${h.number}"
                if (!seenH.add(pid)) pid = "hadith:${col.id}:${h.number}_$idx"
                val normAr = MultilingualIslamicNormalizer.normalizeArabicScript(h.arabic)
                list.add(
                    CorpusPassageEntity(
                        id = pid,
                        sourceType = "HADITH",
                        title = "${col.name} · ${h.book} (#${h.number})",
                        arabicText = h.arabic,
                        englishText = h.text,
                        urduText = "",
                        searchableText = "${col.name} ${col.tradition} ${h.book} ${h.number} ${h.text} ${h.arabic} $normAr",
                        citationLabel = "${col.name} #${h.number}",
                        targetTab = 3,
                        targetId = col.id
                    )
                )
            }
        }

        dataRepo.getComparativeFiqhTopics().forEach { topic ->
            val schoolText = topic.positions.entries.joinToString("\n") { (school, pos) ->
                "• ${school.label} (${school.arabicLabel}): $pos"
            }
            val normAr = MultilingualIslamicNormalizer.normalizeArabicScript("${topic.arabicTitle} ${topic.evidenceArabic}")
            list.add(
                CorpusPassageEntity(
                    id = "fiqh:${topic.id}",
                    sourceType = "FIQH",
                    title = "${topic.title} (${topic.category})",
                    arabicText = topic.evidenceArabic,
                    englishText = "${topic.summary}\n${topic.evidenceTranslation}\nNuance: ${topic.nuance}",
                    urduText = "",
                    searchableText = "${topic.title} ${topic.arabicTitle} ${topic.category} ${topic.summary} ${topic.evidenceTranslation} $schoolText $normAr",
                    citationLabel = "Fiqh: ${topic.title.take(22)}",
                    targetTab = 2,
                    targetId = topic.id,
                    schoolSummary = schoolText
                )
            )
        }

        dataRepo.getNahjChapters().forEach { ch ->
            val normAr = MultilingualIslamicNormalizer.normalizeArabicScript("${ch.title} ${ch.arabicText}")
            list.add(
                CorpusPassageEntity(
                    id = "nahj:${ch.id}",
                    sourceType = "NAHJ",
                    title = ch.title,
                    arabicText = ch.arabicText,
                    englishText = ch.translation,
                    urduText = "",
                    searchableText = "Nahj al-Balagha Imam Ali ${ch.title} ${ch.category} ${ch.translation} $normAr",
                    citationLabel = "Nahj al-Balagha #${ch.number}",
                    targetTab = 3,
                    targetId = ch.id
                )
            )
        }

        val sahifa = runCatching { dataRepo.loadSahifaSajjadiyya() }.getOrDefault(emptyList())
        sahifa.forEach { ch ->
            val normAr = MultilingualIslamicNormalizer.normalizeArabicScript("${ch.title} ${ch.arabicText}")
            list.add(
                CorpusPassageEntity(
                    id = "sahifa:${ch.number}",
                    sourceType = "SAHIFA",
                    title = ch.title,
                    arabicText = ch.arabicText,
                    englishText = ch.translation,
                    urduText = "",
                    searchableText = "Sahifa Sajjadiyya Imam Zayn al-Abidin ${ch.title} $normAr",
                    citationLabel = "Sahifa Dua #${ch.number}",
                    targetTab = 3,
                    targetId = ch.id
                )
            )
        }

        dataRepo.getResearchArticles().forEach { art ->
            val normUr = MultilingualIslamicNormalizer.normalizeArabicScript(art.urduSummary)
            list.add(
                CorpusPassageEntity(
                    id = "article:${art.id}",
                    sourceType = "ARTICLE",
                    title = art.title,
                    arabicText = "",
                    englishText = "${art.excerpt}\n${art.body.take(450)}",
                    urduText = art.urduSummary,
                    searchableText = "${art.title} ${art.category} ${art.excerpt} ${art.urduSummary} ${art.body} ${art.citations.joinToString(" ")} $normUr",
                    citationLabel = art.title.take(24),
                    targetTab = 0,
                    targetId = art.id
                )
            )
        }

        dataRepo.getBattleSites().forEach { site ->
            list.add(
                CorpusPassageEntity(
                    id = "battle:${site.id}",
                    sourceType = "BATTLE",
                    title = "${site.name} (${site.year} · ${site.place})",
                    arabicText = site.arabic,
                    englishText = "${site.strategicAnalysis} Outcome: ${site.outcome} Lesson: ${site.lesson}",
                    urduText = "",
                    searchableText = "${site.name} ${site.arabic} ${site.place} ${site.commanders} ${site.strategicAnalysis} ${site.outcome} ${site.sourceNote}",
                    citationLabel = site.name,
                    targetTab = 0,
                    targetId = site.id
                )
            )
        }

        dataRepo.getQuranicDuas().forEach { dua ->
            val normUr = MultilingualIslamicNormalizer.normalizeArabicScript(dua.meaningUr)
            list.add(
                CorpusPassageEntity(
                    id = "dua:${dua.id}",
                    sourceType = "DUA",
                    title = "${dua.theme} (${dua.surahName} ${dua.surah}:${dua.ayah})",
                    arabicText = dua.arabic,
                    englishText = "${dua.transliteration} — ${dua.meaningEn}",
                    urduText = dua.meaningUr,
                    searchableText = "Dua supplication ${dua.theme} ${dua.surahName} ${dua.meaningEn} ${dua.meaningUr} $normUr",
                    citationLabel = "Dua ${dua.surah}:${dua.ayah}",
                    targetTab = 1,
                    targetId = dua.surah.toString()
                )
            )
        }

        val asma = runCatching { dataRepo.loadAsmaUlHusna() }.getOrDefault(emptyList())
        asma.forEach { name ->
            list.add(
                CorpusPassageEntity(
                    id = "asma:${name.number}",
                    sourceType = "ASMA",
                    title = "Al-Asma al-Husna #${name.number}: ${name.transliteration}",
                    arabicText = name.arabic,
                    englishText = name.meaning,
                    urduText = "",
                    searchableText = "Allah Name Asma Husna ${name.transliteration} ${name.meaning} ${name.arabic}",
                    citationLabel = "${name.transliteration} (#${name.number})",
                    targetTab = 0,
                    targetId = ""
                )
            )
        }

        return list
    }

    suspend fun searchHybrid(
        rawQuery: String,
        scholarMode: String,
        limit: Int = 6,
        contextHint: String = ""
    ): HybridRagResult = coroutineScope {
        val t0 = System.nanoTime()
        ensureReady()

        val detectedLang = MultilingualIslamicNormalizer.detectPrimaryLanguage(rawQuery)
        val combinedQuery = if (contextHint.isNotBlank()) "$rawQuery $contextHint" else rawQuery
        val expanded = MultilingualIslamicNormalizer.buildExpandedSemanticQuery(combinedQuery)
        val searchTerms = MultilingualIslamicNormalizer.extractSearchTerms(combinedQuery)
        val ftsQuery = MultilingualIslamicNormalizer.buildFtsMatchQuery(combinedQuery)

        // Direct Surah:Ayah (e.g. 2:255, 36:58) and "Surah 112" resolution
        val directDeferred = async(Dispatchers.IO) {
            val found = mutableListOf<CorpusPassageEntity>()
            val verseRegex = Regex("\\b(\\d{1,3})\\s*:\\s*(\\d{1,3})\\b")
            for (m in verseRegex.findAll(combinedQuery)) {
                val s = m.groupValues[1].toIntOrNull()
                val a = m.groupValues[2].toIntOrNull()
                if (s != null && a != null && s in 1..114) {
                    dao.getById("quran:$s:$a")?.let { found.add(it) }
                }
            }
            if (found.isEmpty()) {
                val surahRegex = Regex("(?:surah|sura|سورة|سورہ)\\s*(\\d{1,3})", RegexOption.IGNORE_CASE)
                surahRegex.find(combinedQuery)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { sNum ->
                    if (sNum in 1..114) {
                        found.addAll(dao.getSurahPassages(sNum.toString(), limit = 4))
                    }
                }
            }
            found
        }

        val ftsDeferred = async(Dispatchers.IO) {
            if (ftsQuery.isBlank()) emptyList()
            else runCatching { dao.searchFts(ftsQuery, limit = 160) }.getOrDefault(emptyList())
        }

        val vecDeferred = async(Dispatchers.Default) {
            val store = vectorStore ?: return@async emptyList()
            val queryEmb = onnxEngine.embedQuery(expanded) ?: return@async emptyList()
            store.topK(queryEmb, k = 32)
        }

        val directHits = directDeferred.await()
        val rawFtsHits = ftsDeferred.await()
        val vecHits = vecDeferred.await()

        // Re-rank FTS hits by keyword overlap rather than raw SQLite rowid order
        val ftsHits = rawFtsHits.sortedByDescending { p ->
            val hay = p.searchableText.lowercase()
            var hits = 0.0
            for (term in searchTerms) {
                if (hay.contains(term)) {
                    hits += if (term.length >= 4) 1.5 else 1.0
                }
            }
            hits
        }.take(36)

        val vecMap = vecHits.associateBy({ it.id }, { it.score })
        val missingIds = vecHits.map { it.id }.filter { id ->
            ftsHits.none { it.id == id } && directHits.none { it.id == id }
        }
        val extraPassages = if (missingIds.isNotEmpty()) {
            withContext(Dispatchers.IO) { dao.getByIds(missingIds) }
        } else emptyList()

        val passageById = (directHits + ftsHits + extraPassages).associateBy { it.id }

        // Reciprocal Rank Fusion (RRF) with scholar lens weighting + direct verse anchor boost
        val scores = HashMap<String, Double>()
        val kConst = 20.0
        directHits.forEachIndexed { idx, p ->
            scores[p.id] = (scores[p.id] ?: 0.0) + (8.0 / (idx + 1))
        }
        ftsHits.forEachIndexed { idx, p ->
            scores[p.id] = (scores[p.id] ?: 0.0) + (1.15 / (kConst + idx + 1))
        }
        vecHits.forEachIndexed { idx, hit ->
            scores[hit.id] = (scores[hit.id] ?: 0.0) + (1.0 / (kConst + idx + 1)) + (hit.score.coerceAtLeast(0f) * 0.025)
        }

        val lowerRaw = rawQuery.lowercase()
        val comparativeIntent = listOf("compare", "school", "fiqh", "ruling", "madhhab", "مذاهب", "فقہ", "فقه", "حکم").any { it in lowerRaw }

        // Apply scholar lens priority boost
        val boosted = scores.entries.mapNotNull { (id, baseScore) ->
            val passage = passageById[id] ?: return@mapNotNull null
            val lensMultiplier = when (scholarMode) {
                "Tafsir & Qur'an" -> if (passage.sourceType == "QURAN" || passage.sourceType == "DUA") 1.45 else 1.0
                "5-School Fiqh" -> if (passage.sourceType == "FIQH") 1.65 else if (passage.sourceType == "HADITH" || passage.sourceType == "QURAN") 1.2 else 1.0
                "Hadith Verification" -> if (passage.sourceType == "HADITH" || passage.sourceType == "NAHJ") 1.55 else 1.0
                "History & Seerah" -> if (passage.sourceType == "BATTLE" || passage.sourceType == "ARTICLE" || passage.sourceType == "NAHJ") 1.6 else 1.0
                else -> if (passage.sourceType == "FIQH") (if (comparativeIntent) 1.75 else 1.35) else if (passage.sourceType == "ARTICLE") 1.25 else 1.1
            }
            RetrievedEvidence(
                passage = passage,
                rrfScore = baseScore * lensMultiplier,
                vectorSimilarity = vecMap[id] ?: 0f
            )
        }.sortedByDescending { it.rrfScore }
            .distinctBy { it.passage.citationLabel }
            .take(limit)

        val totalMs = ((System.nanoTime() - t0) / 1_000_000L).coerceAtLeast(1L)
        onnxEngine.updateRagLatency(totalMs, vectorStore?.count ?: 0)

        HybridRagResult(
            evidence = boosted,
            latencyMs = totalMs,
            inferenceMs = onnxEngine.profile.lastInferenceMs,
            backend = onnxEngine.profile.backend,
            detectedLanguage = detectedLang
        )
    }

    suspend fun searchUniversal(rawQuery: String, limit: Int = 28): List<UniversalSearchResult> {
        val rag = searchHybrid(rawQuery = rawQuery, scholarMode = "General Scholar", limit = limit)
        return rag.evidence.map { ev ->
            val p = ev.passage
            val typeLabel = when (p.sourceType) {
                "QURAN" -> p.citationLabel
                "HADITH" -> p.citationLabel
                "FIQH" -> "5-School Fiqh"
                "NAHJ" -> "Nahj al-Balagha"
                "SAHIFA" -> "Sahifa Sajjadiyya"
                "BATTLE" -> "Historical Atlas"
                "ARTICLE" -> "Research Article"
                "DUA" -> "Qur'anic Dua"
                "ASMA" -> "Al-Asma al-Husna"
                else -> p.citationLabel
            }
            UniversalSearchResult(
                id = "rag-${p.id}",
                type = typeLabel,
                title = p.title,
                subtitle = p.englishText.ifBlank { p.urduText }.take(130),
                arabicSnippet = p.arabicText.take(110),
                targetTab = p.targetTab,
                targetId = p.targetId
            )
        }
    }

    suspend fun runSelfBenchmark(): HybridRagResult {
        return searchHybrid(
            rawQuery = "Ayat al-Kursi comparative Fiqh on wudu and justice",
            scholarMode = "General Scholar",
            limit = 5
        )
    }
}
