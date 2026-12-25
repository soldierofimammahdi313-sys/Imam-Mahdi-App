package com.example.ai

import com.example.data.HybridRagResult
import com.example.data.RetrievedEvidence
import com.example.data.ScholarCitation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class ScholarStreamChunk(
    val accumulatedText: String,
    val citations: List<ScholarCitation>,
    val suggestions: List<String>,
    val telemetryBadge: String,
    val detectedLang: String,
    val isFinished: Boolean
)

/**
 * Synthesizes grounded, non-sectarian multilingual responses strictly from retrieved
 * bundled scriptures and streams output live token-by-token via Kotlin Flow.
 */
object GroundedScholarComposer {

    fun streamGroundedAnswer(
        query: String,
        scholarMode: String,
        ragResult: HybridRagResult
    ): Flow<ScholarStreamChunk> = flow {
        val lang = ragResult.detectedLanguage
        val evidence = ragResult.evidence
        val citations = evidence.map { ev ->
            ScholarCitation(
                id = ev.passage.id,
                label = ev.passage.citationLabel,
                sourceType = ev.passage.sourceType,
                targetTab = ev.passage.targetTab,
                targetId = ev.passage.targetId
            )
        }

        val confidencePct = evidence.firstOrNull()?.let { top ->
            val sim = top.vectorSimilarity
            if (sim > 0f) " · ${(sim * 100f).toInt().coerceIn(55, 99)}% Match" else ""
        }.orEmpty()
        val telemetry = "Offline ONNX · ${ragResult.backend.label} · ${evidence.size} Sources$confidencePct · ${ragResult.latencyMs} ms"
        val fullMarkdown = composeMarkdown(query, scholarMode, lang, evidence)
        val suggestions = buildFollowUps(lang, evidence)

        // Token-by-token live streaming over word boundaries
        val tokens = fullMarkdown.split(Regex("(?<=\\s)"))
        val acc = StringBuilder()
        val batchSize = 3
        for (i in tokens.indices step batchSize) {
            val end = (i + batchSize).coerceAtMost(tokens.size)
            for (j in i until end) {
                acc.append(tokens[j])
            }
            val finished = end >= tokens.size
            emit(
                ScholarStreamChunk(
                    accumulatedText = acc.toString().trimEnd(),
                    citations = if (finished) citations else emptyList(),
                    suggestions = if (finished) suggestions else emptyList(),
                    telemetryBadge = telemetry,
                    detectedLang = lang,
                    isFinished = finished
                )
            )
            if (!finished) delay(16L)
        }
    }

    fun stripMarkdownForSpeech(raw: String): String {
        return raw
            .replace(Regex("^#{1,6}\\s*", RegexOption.MULTILINE), "")
            .replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
            .replace(Regex("^\\s*[>✦•\\-]+\\s*", RegexOption.MULTILINE), "")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
    }

    private fun composeMarkdown(
        query: String,
        scholarMode: String,
        lang: String,
        evidence: List<RetrievedEvidence>
    ): String {
        if (evidence.isEmpty()) {
            return when (lang) {
                "ur" -> """
                    ### تحقیقی خلاصہ (آف لائن انجن)
                    آپ کے سوال **"$query"** کے لیے مقامی قرآن، احادیث یا فقہی ذخیرے میں براہِ راست مماثلت نہیں ملی۔ براہِ کرم سورہ نمبر (مثلاً 2:255)، حدیث کی کتاب (بخاری، مسلم، الکافی) یا فقہی موضوع (وضو، نماز، زکوٰۃ، خمس، غدیر) کا واضح نام درج کریں۔
                """.trimIndent()
                "ar" -> """
                    ### خلاصة البحث (المحرك المحلي بدون إنترنت)
                    لم يتم العثور على نص مطابق مباشرة لاستفساركم **"$query"** في الفهرس المحلي. يُرجى تحديد رقم الآية (مثل 2:255) أو الكتاب الحديثي أو المسألة الفقهية (الوضوء، الصلاة، الخمس، الغدير).
                """.trimIndent()
                "fa" -> """
                    ### خلاصه پژوهش علمی (موتور آفلاین)
                    در فهرست محلی قرآن، احادیث و فقه تطابق مستقیمی برای **"$query"** یافت نشد. لطفاً شماره آیه (مانند 2:255)، کتاب حدیثی یا موضوع فقهی را دقیق‌تر بنویسید.
                """.trimIndent()
                else -> """
                    ### Offline Research Summary
                    No exact passage matched **"$query"** in the local bundled index. Try naming a verse reference (e.g., *2:255* or *Ayat al-Kursi*), a Hadith collection (*Bukhari*, *Muslim*, *Al-Kafi*), a Comparative Fiqh topic (*Wudu*, *Prayer*, *Zakah/Khums*), or a historical event (*Badr*, *Karbala*, *Ghadir*).
                """.trimIndent()
            }
        }

        val sb = StringBuilder()
        val top = evidence.first()

        // Section 1: Direct Answer Header localized cleanly
        when (lang) {
            "ur" -> {
                sb.appendLine("### تحقیقی جواب · $scholarMode")
                sb.appendLine("آن ڈیوائس **ONNX** اور مستند اسلامی ذخیرے کی روشنی میں **${evidence.size} مستند مآخذ** سے اخذ کردہ خلاصہ:")
            }
            "ar" -> {
                sb.appendLine("### الجواب العلمي الموثّق · $scholarMode")
                sb.appendLine("بناءً على البحث الدلالي المحلي في المصادر المعتمدة (${evidence.size} شواهد موثقة):")
            }
            "fa" -> {
                sb.appendLine("### پاسخ علمی مستند · $scholarMode")
                sb.appendLine("تحلیل آفلاین بر پایه **${evidence.size} منبع معتبر** قرآنی، حدیثی و فقهی:")
            }
            else -> {
                sb.appendLine("### Grounded Scholarly Synthesis · $scholarMode")
                sb.appendLine("Synthesized offline from **${evidence.size} verified primary sources** across the sanctuary archive:")
            }
        }
        sb.appendLine()

        // Lead Anchor Highlight
        val leadP = top.passage
        sb.appendLine("**Primary Anchor (${leadP.citationLabel}):** ${leadP.title}")
        if (leadP.arabicText.isNotBlank()) {
            sb.appendLine("> ${leadP.arabicText.take(420)}")
        }
        if (lang == "ur" && leadP.urduText.isNotBlank()) {
            sb.appendLine("- **اردو مفہوم:** ${leadP.urduText.take(360)}")
        }
        if (leadP.englishText.isNotBlank()) {
            sb.appendLine("- ${leadP.englishText.take(420)}")
        }
        sb.appendLine()

        // Structured 5-School Comparative Fiqh Section
        val fiqhHits = evidence.filter { it.passage.sourceType == "FIQH" && it.passage.schoolSummary.isNotBlank() }
        if (fiqhHits.isNotEmpty()) {
            val fiqhHeading = when (lang) {
                "ur" -> "### پانچ فقہی مکاتب کا تقابلی جائزہ"
                "ar" -> "### المذاهب الفقهية الخمسة"
                "fa" -> "### دیدگاه مکاتب پنج‌گانه فقهی"
                else -> "### 5-School Comparative Jurisprudence"
            }
            sb.appendLine(fiqhHeading)
            fiqhHits.take(2).forEach { ev ->
                sb.appendLine("**${ev.passage.title}**")
                sb.appendLine(ev.passage.schoolSummary)
                sb.appendLine()
            }
        }

        // Group remaining supporting evidence clearly by Qur'an vs Hadith/Classics vs History
        val remaining = evidence.drop(1).filter {
            it.passage.sourceType != "FIQH" || fiqhHits.none { f -> f.passage.id == it.passage.id }
        }
        if (remaining.isNotEmpty()) {
            val supportHeading = when (lang) {
                "ur" -> "### مزید مستند شواہد (قرآن، احادیثِ اہلِ سنت و اہلِ بیت، تاریخ)"
                "ar" -> "### الشواهد الإضافية من القرآن والحديث والتاريخ"
                "fa" -> "### شواهد تکمیلی از قرآن، حدیث و تاریخ"
                else -> "### Supporting Qur'anic, Hadith & Historical Evidence"
            }
            sb.appendLine(supportHeading)
            remaining.take(5).forEach { ev ->
                val p = ev.passage
                sb.appendLine("**• ${p.citationLabel}** — ${p.title}")
                if (p.arabicText.isNotBlank()) {
                    sb.appendLine("  > ${p.arabicText.take(220)}")
                }
                if (lang == "ur" && p.urduText.isNotBlank()) {
                    sb.appendLine("  ${p.urduText.take(220)}")
                } else if (p.englishText.isNotBlank()) {
                    sb.appendLine("  ${p.englishText.take(220)}")
                }
            }
        }

        return sb.toString().trim()
    }

    private fun buildFollowUps(lang: String, evidence: List<RetrievedEvidence>): List<String> {
        val types = evidence.map { it.passage.sourceType }.toSet()
        return when (lang) {
            "ur" -> listOfNotNull(
                if ("QURAN" in types) "اس آیت کی مزید تفسیر اور پس منظر بیان کریں" else "وضو اور نماز میں پانچ مکاتبِ فکر کا تقابل",
                "حدیثِ ثقلین اور غدیر خم کے مستند مآخذ",
                "عدلِ الٰہی اور معاشی انصاف کے قرآنی اصول"
            ).take(3)
            "ar" -> listOf(
                "ما هي أوجه الاتفاق والاختلاف بين المذاهب الخمسة في الوضوء؟",
                "اشرح آية الكرسي (2:255) ومكانتها في القرآن الكريم",
                "ما دلالات حديث الثقلين في المصادر السنية والشيعية؟"
            )
            "fa" -> listOf(
                "مقایسه فقهی وضو در پنج مذهب اسلامی",
                "تفسیر آیة الکرسی (2:255) و جایگاه توحید",
                "اسناد حدیث ثقلین در منابع شیعه و سنی"
            )
            else -> {
                val dynamic = mutableListOf<String>()
                evidence.firstOrNull()?.let { top ->
                    when (top.passage.sourceType) {
                        "QURAN" -> dynamic.add("Compare classical Tafsir themes related to ${top.passage.citationLabel}")
                        "FIQH" -> dynamic.add("Explain Usul methodology behind ${top.passage.citationLabel}")
                        "HADITH" -> dynamic.add("Cross-check ${top.passage.citationLabel} with Qur'anic principles")
                        "BATTLE" -> dynamic.add("Historical lessons and chronicles of ${top.passage.citationLabel}")
                        else -> dynamic.add("Primary Qur'an & Hadith citations for ${top.passage.citationLabel}")
                    }
                }
                dynamic.add("Compare 5-School Fiqh positions on Wudu & Prayer")
                dynamic.add("Hadith al-Thaqalayn & Economic Justice in Islam")
                dynamic.distinct().take(3)
            }
        }
    }
}
