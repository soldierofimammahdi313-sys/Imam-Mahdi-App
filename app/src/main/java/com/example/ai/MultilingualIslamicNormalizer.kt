package com.example.ai

/**
 * Normalizes Arabic, Urdu, Persian, and transliterated English queries so
 * both Room FTS lexical search and the ONNX semantic neural embedder bridge
 * scripts seamlessly with sub-millisecond overhead.
 */
object MultilingualIslamicNormalizer {

    private val DIACRITICS_REGEX = Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")
    private val PUNCT_SPLIT_REGEX = Regex("[^\\p{L}\\p{N}]+")

    // High-value cross-lingual Islamic concept dictionary bridging Arabic, Urdu, Persian & Roman-Urdu to core English/Arabic concepts
    private val CONCEPT_BRIDGE: Map<String, String> = mapOf(
        // Prayer & Purification
        "نماز" to "prayer salah salat",
        "صلاة" to "prayer salah salat",
        "صلوۃ" to "prayer salah salat",
        "صلوة" to "prayer salah salat",
        "namaz" to "prayer salah salat",
        "salah" to "prayer salah",
        "salat" to "prayer salah",
        "وضو" to "wudu ablution washing wiping feet masah",
        "wuzu" to "wudu ablution washing wiping feet",
        "wudhu" to "wudu ablution washing wiping feet",
        "مسح" to "wiping masah feet head wudu",
        "غسل" to "ghusl purification bath janabah",
        "تيمم" to "tayammum dry ablution earth",
        "قبلة" to "qibla makkah kaaba direction",
        "قبلہ" to "qibla makkah kaaba direction",
        "اذان" to "adhan call prayer iqamah",
        "قنوت" to "qunut supplication prayer witr fajr",
        "تورک" to "prayer sitting tashahhud",
        "جمع" to "combining prayers jam zuhr asr maghrib isha",

        // Fasting, Charity, Pilgrimage
        "روزه" to "fasting sawm ramadan suhoor iftar",
        "روزہ" to "fasting sawm ramadan",
        "صوم" to "fasting sawm ramadan",
        "roza" to "fasting sawm ramadan",
        "زكاة" to "zakah zakat charity nisab silver gold",
        "زکوۃ" to "zakah zakat charity nisab",
        "زکات" to "zakah zakat charity",
        "خمس" to "khums fifth 20% ghanimah surplus",
        "حج" to "hajj pilgrimage makkah arafat kaaba",
        "عمره" to "umrah pilgrimage makkah",

        // Qur'an & Famous Verses (keep expansions specific so SQLite FTS4 hits exact verses first)
        "قرآن" to "quran revelation",
        "تفسير" to "tafsir commentary exegesis",
        "تفسیر" to "tafsir commentary exegesis",
        "كرسي" to "kursi throne 255 slumber sustainer",
        "کرسی" to "kursi throne 255 slumber sustainer",
        "فاتحة" to "fatiha opening praise",
        "فاتحہ" to "fatiha opening praise",
        "اخلاص" to "ikhlas sincerity 112 tawhid",
        "ياسين" to "yasin yaseen 36",
        "يس" to "yasin 36",
        "رحمن" to "rahman merciful 55",
        "توحيد" to "tawhid oneness monotheism",
        "توحید" to "tawhid oneness monotheism",

        // Ahl al-Bayt, Imam Mahdi, Hadith & History
        "مهدي" to "mahdi occultation ghaybah awaited twelfth",
        "مہدی" to "mahdi occultation ghaybah awaited",
        "غيبت" to "ghaybah occultation concealment",
        "غیبت" to "ghaybah occultation mahdi",
        "ظهور" to "zuhoor reappearance mahdi",
        "غدير" to "ghadir khumm thaqalayn mawla",
        "غدیر" to "ghadir khumm thaqalayn mawla",
        "ثقلين" to "thaqalayn weighty ahl bayt",
        "ثقلین" to "thaqalayn weighty ahl bayt",
        "كربلا" to "karbala husayn ashura euphrates",
        "کربلا" to "karbala husayn ashura euphrates",
        "حسين" to "husayn hussain karbala martyr",
        "حسین" to "husayn hussain karbala",
        "بدر" to "badr wells 313",
        "احد" to "uhud mountain archers",
        "خيبر" to "khaybar fortress gates",
        "خیبر" to "khaybar fortress",
        "نهج" to "nahj balagha sermons letters",
        "نہج" to "nahj balagha sermons",
        "صحيفة" to "sahifa sajjadiyya supplications",
        "صحیفہ" to "sahifa sajjadiyya supplications",
        "حديث" to "hadith sunnah bukhari muslim kafi",
        "حدیث" to "hadith sunnah bukhari muslim kafi",
        "اسناد" to "isnad chain narrators",
        "فقه" to "fiqh jurisprudence hanafi jafari shafii maliki hanbali",
        "فقہ" to "fiqh jurisprudence hanafi jafari shafii maliki hanbali",
        "حنفي" to "hanafi qiyas",
        "حنفی" to "hanafi qiyas",
        "جعفري" to "jafari sadiq",
        "جعفری" to "jafari sadiq",
        "شافعي" to "shafii jurisprudence",
        "مالكي" to "maliki madinah muwatta",
        "حنبلي" to "hanbali hanbal",

        // Transliterated Romanized English/Urdu anchors
        "kursi" to "throne 255 slumber sustainer drowsing",
        "fatiha" to "fatiha opening praise",
        "yasin" to "yasin yaseen 36",
        "ikhlas" to "ikhlas sincerity 112 tawhid",
        "rahman" to "rahman merciful 55",
        "ghadir" to "ghadir khumm thaqalayn mawla",
        "thaqalayn" to "thaqalayn weighty khumm",
        "karbala" to "karbala husayn ashura euphrates",
        "khums" to "khums fifth ghanimah surplus",
        "zakah" to "zakah zakat nisab silver gold",
        "zakat" to "zakah zakat nisab silver gold",
        "wudu" to "wudu ablution washing wiping feet masah",

        // Ethics, Justice & Economy
        "عدل" to "justice adl fairness equity",
        "عدالت" to "justice adl fairness equity",
        "اقتصاد" to "economy wealth riba zakah khums",
        "معاشی" to "economic justice wealth riba",
        "ربا" to "riba interest usury finance",
        "سود" to "riba interest usury finance",
        "دعا" to "dua supplication forgiveness mercy",
        "استغفار" to "istighfar repentance forgiveness",
        "رحمت" to "mercy rahmah compassion",
        "صبر" to "patience sabr steadfastness",
        "توبة" to "tawbah repentance forgiveness",
        "توبہ" to "tawbah repentance forgiveness"
    )

    fun normalizeArabicScript(input: String): String {
        val noDiacritics = DIACRITICS_REGEX.replace(input, "")
        val sb = StringBuilder(noDiacritics.length)
        for (ch in noDiacritics) {
            when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ى', 'ی', 'ئ', 'ې' -> sb.append('ي')
                'ک', 'ګ' -> sb.append('ك')
                'ة', 'ہ', 'ھ', 'ە' -> sb.append('ه')
                'ؤ' -> sb.append('و')
                '\u200C', '\u200D' -> sb.append(' ') // ZWNJ / ZWJ -> boundary space
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }

    /**
     * Detects dominant script/language among "ur", "fa", "ar", and "en".
     */
    fun detectPrimaryLanguage(rawQuery: String): String {
        var arabicScriptChars = 0
        var urduSpecific = 0
        var persianSpecific = 0
        for (ch in rawQuery) {
            if (ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' || ch in '\uFB50'..'\uFDFF') {
                arabicScriptChars++
                when (ch) {
                    'ٹ', 'ڈ', 'ڑ', 'ں', 'ے', 'ہ', 'ھ', 'ۃ', 'ۂ' -> urduSpecific++
                    'پ', 'چ', 'ژ', 'گ' -> persianSpecific++
                }
            }
        }
        if (arabicScriptChars == 0) return "en"
        val lower = rawQuery.lowercase()
        val hasUrduWords = urduSpecific > 0 || listOf("کیا", "ہیں", "اور", "کے", "میں", "سے", "کو", "پر", "کی").any { it in rawQuery }
        val hasPersianWords = !hasUrduWords && (persianSpecific > 0 || listOf("است", "در", "می", "های", "این", "چگونه", "برای").any { it in rawQuery })
        return when {
            hasUrduWords -> "ur"
            hasPersianWords -> "fa"
            persianSpecific > 0 && lower.isNotEmpty() -> "fa"
            else -> "ar"
        }
    }

    /**
     * Expands Arabic, Urdu, Persian, and Roman-Urdu terms into rich English+Arabic semantic tokens
     * so ONNX semantic embeddings and Room FTS find cross-lingual hits effortlessly.
     */
    fun buildExpandedSemanticQuery(rawQuery: String): String {
        val cleaned = rawQuery.trim()
        val normalized = normalizeArabicScript(cleaned)
        val tokens = PUNCT_SPLIT_REGEX.split("$cleaned $normalized".lowercase())
            .filter { it.length >= 2 }
            .distinct()

        val expansions = LinkedHashSet<String>()
        for (tok in tokens) {
            CONCEPT_BRIDGE[tok]?.let { expansions.add(it) }
            val normTok = normalizeArabicScript(tok)
            CONCEPT_BRIDGE[normTok]?.let { expansions.add(it) }
            // Also check substring match for compound Urdu/Arabic tokens
            for ((k, v) in CONCEPT_BRIDGE) {
                val nk = normalizeArabicScript(k)
                if (nk.length >= 3 && (normTok.contains(nk) || tok.contains(k))) {
                    expansions.add(v)
                }
            }
        }
        return if (expansions.isEmpty()) {
            cleaned
        } else {
            "$cleaned ${expansions.joinToString(" ")}"
        }
    }

    /**
     * Extracts clean searchable terms for FTS4 and lexical overlap scoring.
     */
    fun extractSearchTerms(rawQuery: String): List<String> {
        val expanded = buildExpandedSemanticQuery(rawQuery)
        val normExpanded = normalizeArabicScript(expanded)
        val stopWords = setOf(
            "the", "is", "are", "was", "were", "what", "who", "how", "why", "when", "where",
            "in", "on", "of", "for", "to", "and", "or", "with", "about", "explain", "tell", "me",
            "please", "does", "do", "say", "says", "among", "between", "from", "can", "you",
            "this", "that", "it", "more", "further", "compare", "views", "view", "details", "elaborate",
            "al", "ul", "el", "bin", "ibn", "abu", "میں", "اور", "کیا", "ہیں", "ہے", "کو", "پر", "یا",
            "فی", "في", "من", "عن", "على", "الى", "إلى", "و", "او", "أو"
        )
        val genericWords = setOf(
            "allah", "quran", "surah", "ayah", "ayat", "verse", "hadith", "حديث", "حدیث", "قرآن", "dua", "prayer"
        )
        val allTerms = (PUNCT_SPLIT_REGEX.split(expanded.lowercase()) + PUNCT_SPLIT_REGEX.split(normExpanded.lowercase()))
            .map { it.trim() }
            .filter { it.length >= 2 && it !in stopWords }
            .distinct()

        val focused = allTerms.filter { it !in genericWords }
        return (if (focused.isNotEmpty()) focused else allTerms).take(14)
    }

    /**
     * Builds an injection-safe SQLite FTS4 MATCH query string.
     */
    fun buildFtsMatchQuery(rawQuery: String): String {
        val terms = extractSearchTerms(rawQuery)
        return if (terms.isEmpty()) {
            ""
        } else {
            terms.joinToString(" OR ") { token -> "${token}*" }
        }
    }
}
