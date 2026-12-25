package com.example.data

enum class FiqhPrayerRule(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val arabicName: String,
    val formulaBadge: String,
    val description: String
) {
    HANAFI(
        id = "hanafi",
        titleEn = "Hanafi",
        titleUr = "فقہ حنفی",
        arabicName = "الحنفي",
        formulaBadge = "Karachi · Asr 2x Shadow",
        description = "Sunset/Shadow 2x ratio for Asr, University of Islamic Sciences Karachi formula (18° Fajr / 18° Isha)."
    ),
    JAFARI(
        id = "jafari",
        titleEn = "Ja'fari (Shia Ithna Ashari)",
        titleUr = "فقہ جعفری",
        arabicName = "الجعفري",
        formulaBadge = "Leva Qum · Fajr 16° · Maghrib Delay",
        description = "Leva Research Institute Qum formula (Fajr 16°, Maghrib 4° sunset delay, Isha 14°)."
    ),
    SHAFII_MALIKI_HANBALI(
        id = "shafii",
        titleEn = "Shafi'i / Maliki / Hanbali",
        titleUr = "فقہ شافعی / مالکی / حنبلی",
        arabicName = "الشافعي / المالكي / الحنبلي",
        formulaBadge = "Umm al-Qura Makkah · Asr 1x",
        description = "Umm al-Qura University Makkah formula (Fajr 18.5°, Asr 1x shadow, Isha +90 min)."
    )
}

enum class StorageMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String
) {
    BASIC_LIGHT(
        id = "basic_light",
        title = "Basic Light (Online Streaming)",
        subtitle = "Zero Local Overhead",
        description = "Ultra-fast minimal footprint; streams supplementary tafsir and research directly from edge."
    ),
    OFFLINE_BUNDLE(
        id = "offline_bundle",
        title = "Offline Quran & Duas Bundle",
        subtitle = "114 Surahs + 99 Names + Duas",
        description = "Pre-caches all 114 Surahs (Arabic, Urdu, English), 99 Names of Allah, and daily fortress supplications."
    ),
    SCHOLAR_PRO(
        id = "scholar_pro",
        title = "Scholar & Pro Research Sync",
        subtitle = "Full Library + 5-School Fiqh",
        description = "Unlocks deep research workbench, 10 Hadith compendiums, Nahj al-Balagha, Sahifa Sajjadiyya, and multi-school comparisons."
    )
}

data class LanguageOption(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val isRtl: Boolean = false,
    val isPrimary: Boolean = false
)

data class CityPreset(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneOffsetHours: Double
)

data class DhikrPreset(
    val id: String,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val defaultTarget: Int
)

data class SacredIslamicDate(
    val title: String,
    val arabicTitle: String,
    val hijriMonth: Int,
    val hijriDay: Int,
    val significance: String,
    val daysUntil: Int
)

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val languageCode: String = "en",
    val fiqhRule: FiqhPrayerRule = FiqhPrayerRule.HANAFI,
    val storageMode: StorageMode = StorageMode.OFFLINE_BUNDLE,
    val hijriOffsetDays: Int = 0,
    val offlineModeActive: Boolean = false,
    val cityIndex: Int = 0,
    val bookmarkedAyahKeys: Set<String> = emptySet(),
    val bookmarkedHadithKeys: Set<String> = emptySet(),
    val ayahNotes: Map<String, String> = emptyMap(),
    val lastReadSurah: Int = 1,
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihLifetimeTotal: Int = 0,
    val tasbihActiveId: String = "subhanallah",
    val dailyAyahGoal: Int = 20,
    val ayahsReadCount: Int = 0,
    val completedDailyHabits: Set<String> = emptySet(),
    val dhikrSessionCycles: Int = 0
)

data class SurahInfo(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String,
    val juzStart: Int,
    val ayahs: List<AyahEntry>
)

data class AyahEntry(
    val globalNumber: Int,
    val numberInSurah: Int,
    val arabic: String,
    val english: String,
    val urdu: String
)

enum class FiqhSchoolId(
    val id: String,
    val label: String,
    val arabicLabel: String,
    val founder: String,
    val usulBasis: String
) {
    HANAFI("hanafi", "Hanafi", "حنفی", "Imam Abu Hanifa (d. 150 AH)", "Qur'an, Mashhur Sunnah, Qiyas, Istihsan, Urf"),
    JAFARI("jafari", "Ja'fari", "جعفری", "Imam Ja'far al-Sadiq (a.s.) (d. 148 AH)", "Qur'an, Ahl al-Bayt Sunnah, Ijma, 'Aql, Istishab"),
    SHAFII("shafii", "Shafi'i", "شافعی", "Imam Muhammad ibn Idris al-Shafi'i (d. 204 AH)", "Qur'an, Sahih Hadith, Systematic Qiyas"),
    MALIKI("maliki", "Maliki", "مالکی", "Imam Malik ibn Anas (d. 179 AH)", "Qur'an, Al-Muwatta & 'Amal Ahl al-Madinah, Maslahah"),
    HANBALI("hanbali", "Hanbali", "حنبلی", "Imam Ahmad ibn Hanbal (d. 241 AH)", "Qur'an, Marfu' & Mursal Hadith, Athar of Sahabah")
}

data class FiqhTopic(
    val id: String,
    val title: String,
    val arabicTitle: String,
    val category: String,
    val summary: String,
    val isIjma: Boolean,
    val statusNote: String,
    val evidenceArabic: String,
    val evidenceTranslation: String,
    val evidenceSource: String,
    val corePrinciples: Map<FiqhSchoolId, String>,
    val positions: Map<FiqhSchoolId, String>,
    val nuance: String
)

data class HadithCollection(
    val id: String,
    val name: String,
    val arabic: String,
    val subtitle: String,
    val count: String,
    val tradition: String,
    val chapters: List<String>,
    val hadiths: List<HadithItem>
)

data class HadithItem(
    val number: String,
    val book: String,
    val arabic: String,
    val text: String
)

data class ClassicChapter(
    val id: String,
    val bookId: String,
    val number: Int,
    val title: String,
    val arabicText: String,
    val translation: String,
    val category: String
)

data class BattleSite(
    val id: String,
    val name: String,
    val arabic: String,
    val year: String,
    val place: String,
    val terrain: String,
    val strategicAnalysis: String,
    val muslimStrength: String,
    val opponentStrength: String,
    val commanders: String,
    val outcome: String,
    val lesson: String,
    val sourceNote: String,
    val markers: List<TacticalMarker>,
    val phaseNotes: List<String> = listOf(
        "Phase 1 (Deployment): Initial terrain reconnaissance and fortification of water or ridge approaches.",
        "Phase 2 (Engagement): Tactical maneuvers across the central valley and flanks.",
        "Phase 3 (Resolution): Decisive moral steadfastness and historical outcome."
    )
)

data class TacticalMarker(
    val label: String,
    val role: String,
    val xFraction: Float,
    val yFraction: Float,
    val isAllied: Boolean
)

data class ResearchArticle(
    val id: String,
    val title: String,
    val category: String,
    val readingMinutes: Int,
    val excerpt: String,
    val urduSummary: String,
    val body: String,
    val citations: List<String>
)

data class QuranicDua(
    val id: String,
    val surah: Int,
    val ayah: Int,
    val surahName: String,
    val theme: String,
    val transliteration: String,
    val arabic: String,
    val meaningEn: String,
    val meaningUr: String
)

data class AsmaUlHusna(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val meaning: String
)

enum class HardwareBackend(val label: String) {
    NNAPI_NPU("NNAPI NPU/DSP"),
    CPU_XNNPACK("XNNPACK ARM64 SIMD"),
    FALLBACK_VECTOR_FTS("On-Device Vector + FTS4")
}

data class HardwareExecutionProfile(
    val backend: HardwareBackend = HardwareBackend.CPU_XNNPACK,
    val threadCount: Int = 4,
    val abi: String = "arm64-v8a",
    val sdkInt: Int = 36,
    val modelName: String = "bge-micro-v2-int8.onnx",
    val modelSizeMb: Float = 16.6f,
    val vectorCorpusCount: Int = 0,
    val lastInferenceMs: Long = 0L,
    val lastRagLatencyMs: Long = 0L,
    val onnxReady: Boolean = false
)

data class ScholarCitation(
    val id: String,
    val label: String,
    val sourceType: String,
    val targetTab: Int,
    val targetId: String
)

data class ScholarMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val suggestedInquiries: List<String> = emptyList(),
    val isStreaming: Boolean = false,
    val citations: List<ScholarCitation> = emptyList(),
    val telemetryBadge: String? = null,
    val detectedLang: String = "en"
)

data class UniversalSearchResult(
    val id: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val arabicSnippet: String = "",
    val targetTab: Int,
    val targetId: String
)
