package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class SanctuaryDataRepository(private val context: Context) {

    @Volatile
    private var cachedSurahs: List<SurahInfo>? = null

    @Volatile
    private var cachedHadithCollections: List<HadithCollection>? = null

    @Volatile
    private var cachedSahifa: List<ClassicChapter>? = null

    @Volatile
    private var cachedAsma: List<AsmaUlHusna>? = null

    private val juzStarts = listOf(
        1 to 1, 2 to 142, 2 to 253, 3 to 93, 4 to 24, 4 to 148,
        5 to 82, 6 to 111, 7 to 88, 8 to 41, 9 to 93, 11 to 6,
        12 to 53, 15 to 1, 17 to 1, 18 to 75, 21 to 1, 23 to 1,
        25 to 21, 27 to 56, 29 to 46, 33 to 31, 36 to 28, 39 to 32,
        41 to 47, 46 to 1, 51 to 31, 58 to 1, 67 to 1, 78 to 1
    )

    private fun estimateJuzForSurah(surahNumber: Int): Int {
        var juz = 1
        for (i in juzStarts.indices) {
            if (surahNumber >= juzStarts[i].first) {
                juz = i + 1
            }
        }
        return juz
    }

    suspend fun loadQuranCorpus(): List<SurahInfo> = withContext(Dispatchers.IO) {
        cachedSurahs?.let { return@withContext it }
        val jsonStr = context.assets.open("quran_corpus.json").bufferedReader().use { it.readText() }
        val root = JSONObject(jsonStr)
        val surahsJson = root.getJSONArray("surahs")
        val result = ArrayList<SurahInfo>(surahsJson.length())
        for (i in 0 until surahsJson.length()) {
            val sObj = surahsJson.getJSONObject(i)
            val sNum = sObj.getInt("number")
            val ayahsJson = sObj.getJSONArray("ayahs")
            val ayahs = ArrayList<AyahEntry>(ayahsJson.length())
            for (j in 0 until ayahsJson.length()) {
                val aObj = ayahsJson.getJSONObject(j)
                ayahs.add(
                    AyahEntry(
                        globalNumber = aObj.optInt("number", 0),
                        numberInSurah = aObj.getInt("numberInSurah"),
                        arabic = aObj.getString("ar").trimStart('\uFEFF'),
                        english = aObj.optString("en", ""),
                        urdu = aObj.optString("ur", "")
                    )
                )
            }
            val revType = sObj.optString("revelationType", "Meccan")
            val displayRev = if (revType.equals("Meccan", ignoreCase = true)) "Makki" else "Madani"
            result.add(
                SurahInfo(
                    number = sNum,
                    arabicName = sObj.getString("name"),
                    englishName = sObj.getString("englishName"),
                    englishTranslation = sObj.getString("englishNameTranslation"),
                    numberOfAyahs = sObj.getInt("numberOfAyahs"),
                    revelationType = displayRev,
                    juzStart = estimateJuzForSurah(sNum),
                    ayahs = ayahs
                )
            )
        }
        cachedSurahs = result
        result
    }

    suspend fun loadHadithCollections(): List<HadithCollection> = withContext(Dispatchers.IO) {
        cachedHadithCollections?.let { return@withContext it }
        val jsonStr = context.assets.open("hadith_collections.json").bufferedReader().use { it.readText() }
        val root = JSONObject(jsonStr)
        val arr = root.getJSONArray("collections")
        val list = ArrayList<HadithCollection>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val chaptersJson = obj.getJSONArray("chapters")
            val chapters = (0 until chaptersJson.length()).map { chaptersJson.getString(it) }
            val hadithsJson = obj.getJSONArray("hadiths")
            val hadiths = (0 until hadithsJson.length()).map { idx ->
                val h = hadithsJson.getJSONObject(idx)
                HadithItem(
                    number = h.optString("number", "${idx + 1}"),
                    book = h.optString("book", ""),
                    arabic = h.optString("arabic", ""),
                    text = h.optString("text", "")
                )
            }
            list.add(
                HadithCollection(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    arabic = obj.getString("arabic"),
                    subtitle = obj.getString("subtitle"),
                    count = obj.getString("count"),
                    tradition = obj.getString("tradition"),
                    chapters = chapters,
                    hadiths = hadiths
                )
            )
        }
        cachedHadithCollections = list
        list
    }

    suspend fun loadSahifaSajjadiyya(): List<ClassicChapter> = withContext(Dispatchers.IO) {
        cachedSahifa?.let { return@withContext it }
        val jsonStr = context.assets.open("sahifa_sajjadiyya.json").bufferedReader().use { it.readText() }
        val root = JSONObject(jsonStr)
        val items = root.getJSONArray("items")
        val list = ArrayList<ClassicChapter>(items.length())
        for (i in 0 until items.length()) {
            val item = items.getJSONObject(i)
            val num = item.getInt("number")
            val arTitle = item.optString("title", "الدعاء $num")
            val arText = item.optString("arabicText", "")
            list.add(
                ClassicChapter(
                    id = "sahifa-$num",
                    bookId = "sahifa-sajjadiyya",
                    number = num,
                    title = "Supplication $num: $arTitle",
                    arabicText = arText,
                    translation = "Al-Sahifah al-Kamilah al-Sajjadiyyah — Supplication #$num attributed to Imam Ali ibn al-Husayn Zayn al-Abidin (a.s.). Read attentively with academic font zoom.",
                    category = "Supplications (Ad'iyah)"
                )
            )
        }
        cachedSahifa = list
        list
    }

    suspend fun loadAsmaUlHusna(): List<AsmaUlHusna> = withContext(Dispatchers.IO) {
        cachedAsma?.let { return@withContext it }
        val jsonStr = context.assets.open("asma_ul_husna.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(jsonStr)
        val list = ArrayList<AsmaUlHusna>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                AsmaUlHusna(
                    number = obj.getInt("number"),
                    arabic = obj.getString("name"),
                    transliteration = obj.getString("transliteration"),
                    meaning = obj.getString("meaning")
                )
            )
        }
        cachedAsma = list
        list
    }

    fun getNahjChapters(): List<ClassicChapter> = CuratedIslamicCorpora.NAHJ_AL_BALAGHA_CHAPTERS
    fun getComparativeFiqhTopics(): List<FiqhTopic> = CuratedIslamicCorpora.COMPARATIVE_FIQH_TOPICS
    fun getBattleSites(): List<BattleSite> = CuratedIslamicCorpora.BATTLE_SITES
    fun getResearchArticles(): List<ResearchArticle> = CuratedIslamicCorpora.RESEARCH_ARTICLES
    fun getQuranicDuas(): List<QuranicDua> = CuratedIslamicCorpora.QURANIC_DUAS
    fun getDhikrPresets(): List<DhikrPreset> = CuratedIslamicCorpora.DHIKR_PRESETS
}
