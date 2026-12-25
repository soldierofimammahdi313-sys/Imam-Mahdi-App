package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ai.GroundedScholarComposer
import com.example.ai.MultilingualIslamicNormalizer
import com.example.ai.OnDeviceOnnxEngine
import com.example.ai.PrecomputedVectorStore
import com.example.ai.WordPieceTokenizer
import com.example.audio.RecitationState
import com.example.data.*
import com.example.domain.PrayerAndHijriCalculator
import com.example.ui.components.DigitalTasbihContent
import com.example.ui.components.OnboardingWizardContent
import com.example.ui.components.SanctuarySettingsContent
import com.example.ui.theme.ImamMahdiTheme
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SanctuaryPlayAndScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun captureViewToPng(view: View?, name: String) {
        composeRule.waitForIdle()
        val target = view ?: error("Target view was null for $name")
        var bitmap: Bitmap? = null
        composeRule.runOnUiThread {
            val width = target.width.coerceAtLeast(824)
            val height = target.height.coerceAtLeast(1830)
            target.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
            )
            target.layout(0, 0, width, height)
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            target.draw(canvas)
            bitmap = bmp
        }
        val rendered = bitmap ?: error("Failed to render bitmap for $name")
        assertTrue(rendered.width > 0 && rendered.height > 0)

        val dirs = listOf(
            File("/.aistudio/artifacts/brain/960239c1-3fa1-48a0-98d6-73ef37e6e835/screenshots"),
            File("../play_store_screenshots"),
            File("play_store_screenshots")
        )
        dirs.forEach { dir ->
            runCatching {
                dir.mkdirs()
                FileOutputStream(File(dir, "$name.png")).use { out ->
                    rendered.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
            }
        }
    }

    @Test
    fun test00_verifyPlayComplianceAndCorpora() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Imam Mahdi Civilizition", appName)
        assertTrue("Play title must be <= 30 chars", appName.length <= 30)

        val repo = SanctuaryDataRepository(context)
        val surahs = repo.loadQuranCorpus()
        val hadiths = repo.loadHadithCollections()
        val asma = repo.loadAsmaUlHusna()
        val sahifa = repo.loadSahifaSajjadiyya()

        assertEquals(114, surahs.size)
        assertEquals(10, hadiths.size)
        assertEquals(99, asma.size)
        assertTrue(sahifa.isNotEmpty())

        val zakahCalc = PrayerAndHijriCalculator.calculateZakahAndKhums(
            cashAndSavings = 10_000.0,
            goldGrams = 0.0,
            silverGrams = 0.0,
            goldPricePerGram = 85.0,
            silverPricePerGram = 1.05,
            debtsAndLiabilities = 0.0,
            annualSurplus = 4_000.0,
            useSilverNisab = false
        )
        assertTrue(zakahCalc.isZakahDue)
        assertEquals(250.0, zakahCalc.zakahAmount, 0.01)
        assertEquals(800.0, zakahCalc.khumsAmount, 0.01)
    }

    @Test
    fun test01_captureOnboardingWizardScreenshot() {
        var rootRef: View? = null
        composeRule.setContent {
            ImamMahdiTheme {
                val view = LocalView.current
                SideEffect { rootRef = view.rootView }
                OnboardingWizardContent(
                    initialLanguage = "en",
                    initialFiqh = FiqhPrayerRule.HANAFI,
                    initialStorage = StorageMode.OFFLINE_BUNDLE,
                    onComplete = { _, _, _ -> }
                )
            }
        }
        composeRule.onNodeWithTag("onboarding_next_button").assertIsDisplayed()
        captureViewToPng(rootRef, "01_onboarding_welcome")
    }

    @Test
    fun test02_captureAllSanctuaryTabsScreenshots() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = SanctuaryDataRepository(context)
        val surahs = repo.loadQuranCorpus()
        val hadithCollections = repo.loadHadithCollections()
        val asma = repo.loadAsmaUlHusna()
        val sahifa = repo.loadSahifaSajjadiyya()
        val schedule = PrayerAndHijriCalculator.calculatePrayerSchedule(
            PrayerAndHijriCalculator.CITY_PRESETS[0],
            FiqhPrayerRule.HANAFI
        )
        val hijri = PrayerAndHijriCalculator.calculateHijriDate(LocalDate.of(2026, 12, 22), 0)

        val sampleHardware = HardwareExecutionProfile(
            backend = HardwareBackend.NNAPI_NPU,
            threadCount = 4,
            abi = "arm64-v8a",
            onnxReady = true,
            vectorCorpusCount = 6729,
            lastInferenceMs = 18L,
            lastRagLatencyMs = 26L
        )

        val sampleMessages = listOf(
            ScholarMessage(
                id = "ai-1",
                isUser = false,
                text = """
                    ### Grounded Scholarly Synthesis · General Scholar
                    Synthesized offline from **3 verified primary sources** across the sanctuary archive:

                    **Primary Anchor (Qur'an 2:255):** Surah Al-Baqarah (2:255) · The Cow
                    > اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ
                    - Allah — there is no deity except Him, the Ever-Living, the Sustainer of existence.

                    ### Supporting Scriptural & Historical Evidence
                    • **Fiqh: Feet in Wudu**: 5-School comparative rulings on washing vs. wiping
                    • **Sahih al-Bukhari #163**: Authentic prophetic narration on ablution
                """.trimIndent(),
                citations = listOf(
                    ScholarCitation("quran:2:255", "Qur'an 2:255", "QURAN", 1, "2"),
                    ScholarCitation("fiqh:wudu-feet", "Fiqh: Feet in Wudu", "FIQH", 2, "wudu-feet"),
                    ScholarCitation("hadith:bukhari:163", "Sahih al-Bukhari #163", "HADITH", 3, "bukhari")
                ),
                telemetryBadge = "Offline ONNX · NNAPI NPU/GPU · 3 Sources · 26 ms",
                detectedLang = "en",
                suggestedInquiries = listOf(
                    "Explain Ayat al-Kursi",
                    "وضو میں پاؤں دھونا یا مسح",
                    "حديث الثقلين والغدير"
                )
            )
        )

        val completedPrefs = UserPreferences(
            onboardingCompleted = true,
            languageCode = "en",
            fiqhRule = FiqhPrayerRule.HANAFI,
            storageMode = StorageMode.OFFLINE_BUNDLE,
            offlineModeActive = true,
            tasbihCount = 14,
            tasbihTarget = 33,
            tasbihLifetimeTotal = 313,
            dailyAyahGoal = 20,
            ayahsReadCount = 12,
            bookmarkedAyahKeys = setOf("2:255", "36:1")
        )

        var rootRef: View? = null
        composeRule.setContent {
            ImamMahdiTheme {
                val view = LocalView.current
                SideEffect { rootRef = view.rootView }
                SanctuaryAppScaffold(
                    preferences = completedPrefs,
                    schedule = schedule,
                    hijriDate = hijri,
                    surahs = surahs,
                    hadithCollections = hadithCollections,
                    nahjChapters = repo.getNahjChapters(),
                    sahifaChapters = sahifa,
                    asmaList = asma,
                    fiqhTopics = repo.getComparativeFiqhTopics(),
                    battleSites = repo.getBattleSites(),
                    researchArticles = repo.getResearchArticles(),
                    quranicDuas = repo.getQuranicDuas(),
                    dhikrPresets = repo.getDhikrPresets(),
                    recitationState = RecitationState(),
                    searchQuery = "",
                    searchResults = emptyList(),
                    aiMessages = sampleMessages,
                    isAiBusy = false,
                    aiError = null,
                    hardwareProfile = sampleHardware
                )
            }
        }
        captureViewToPng(rootRef, "02_sanctuary_hub")

        composeRule.onNodeWithTag("nav_tab_quran").performClick()
        captureViewToPng(rootRef, "03_noble_quran")

        composeRule.onNodeWithTag("surah_item_1").performClick()
        captureViewToPng(rootRef, "04_quran_reader")

        composeRule.onNodeWithTag("surah_back_button").performClick()
        composeRule.onNodeWithTag("nav_tab_fiqh").performClick()
        captureViewToPng(rootRef, "05_comparative_fiqh")

        composeRule.onNodeWithTag("nav_tab_library").performClick()
        captureViewToPng(rootRef, "06_bayt_al_hikma_library")

        composeRule.onNodeWithTag("nav_tab_ai").performClick()
        captureViewToPng(rootRef, "07_scholarly_ai")
    }

    @Test
    fun test03_captureDigitalTasbihScreenshot() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = SanctuaryDataRepository(context)
        val prefs = UserPreferences(
            onboardingCompleted = true,
            tasbihCount = 19,
            tasbihTarget = 33,
            tasbihLifetimeTotal = 313
        )
        var rootRef: View? = null

        composeRule.setContent {
            ImamMahdiTheme {
                val dialogView = LocalView.current
                SideEffect { rootRef = dialogView.rootView }
                DigitalTasbihContent(
                    preferences = prefs,
                    presets = repo.getDhikrPresets(),
                    onIncrement = {},
                    onReset = {},
                    onSelectPreset = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("tasbih_tap_ring").assertIsDisplayed()
        captureViewToPng(rootRef, "08_digital_tasbih")
    }

    @Test
    fun test04_captureSettingsAndPrivacyScreenshot() {
        val prefs = UserPreferences(
            onboardingCompleted = true,
            bookmarkedAyahKeys = setOf("2:255", "36:1"),
            ayahNotes = mapOf("2:255" to "Ayat al-Kursi reflection"),
            dailyAyahGoal = 20,
            ayahsReadCount = 15
        )
        val sampleHardware = HardwareExecutionProfile(
            backend = HardwareBackend.NNAPI_NPU,
            threadCount = 4,
            abi = "arm64-v8a",
            onnxReady = true,
            vectorCorpusCount = 6729,
            lastInferenceMs = 18L,
            lastRagLatencyMs = 26L
        )
        var rootRef: View? = null

        composeRule.setContent {
            ImamMahdiTheme {
                val dialogView = LocalView.current
                SideEffect { rootRef = dialogView.rootView }
                SanctuarySettingsContent(
                    preferences = prefs,
                    surahsLoadedCount = 114,
                    hadithCollectionsCount = 10,
                    hardwareProfile = sampleHardware,
                    onSetDailyAyahGoal = {},
                    onBuildExportMarkdown = { "" },
                    onRunAiBenchmark = {},
                    onReopenOnboarding = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("ai_diagnostics_card").assertIsDisplayed()
        composeRule.onNodeWithTag("privacy_policy_card").assertIsDisplayed()
        composeRule.onNodeWithTag("privacy_policy_card").performClick()
        captureViewToPng(rootRef, "09_settings_and_privacy")
    }

    @Test
    fun test05_offlineOnnxVectorAndMultilingualNormalizer() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // 1. Multilingual script detection & normalization
        assertEquals("ur", MultilingualIslamicNormalizer.detectPrimaryLanguage("وضو میں پاؤں دھونا یا مسح"))
        assertEquals("ar", MultilingualIslamicNormalizer.detectPrimaryLanguage("حديث الثقلين والغدير"))
        assertEquals("fa", MultilingualIslamicNormalizer.detectPrimaryLanguage("حکم فقهی زکات و خمس چیست؟"))
        assertEquals("en", MultilingualIslamicNormalizer.detectPrimaryLanguage("Explain Ayat al-Kursi"))

        val expandedUr = MultilingualIslamicNormalizer.buildExpandedSemanticQuery("وضو میں پاؤں مسح")
        assertTrue(expandedUr.contains("wudu"))
        assertTrue(expandedUr.contains("ablution"))

        val ftsSafe = MultilingualIslamicNormalizer.buildFtsMatchQuery("Explain \"Ayat\"; al-Kursi (2:255)!")
        assertFalse(ftsSafe.contains(";"))
        assertTrue(ftsSafe.contains("kursi"))
        assertTrue(ftsSafe.contains("255"))

        // 2. WordPiece tokenizer verification against bundled vocab.txt
        val tokenizer = WordPieceTokenizer.fromAsset(context)
        val encoded = tokenizer.tokenize("Explain Ayat al-Kursi and Wudu")
        assertTrue(encoded.inputIds.size >= 6)
        assertEquals(101L, encoded.inputIds[0]) // [CLS]
        assertTrue(encoded.attentionMask.sum() >= 6L)

        // 3. Precomputed quantized INT8 vector matrix verification (6,729 x 384)
        val store = PrecomputedVectorStore.loadFromAssets(context)
        assertEquals(384, store.dim)
        assertEquals(6729, store.count)
        val unitQuery = FloatArray(384) { idx -> if (idx == 0) 1f else 0f }
        val topHits = store.topK(unitQuery, k = 5)
        assertEquals(5, topHits.size)
        assertTrue(topHits.all { it.score.isFinite() })
    }

    @Test
    fun test06_offlineHybridRagAndStreamingFlow() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dataRepo = SanctuaryDataRepository(context)
        val onnx = OnDeviceOnnxEngine(context)
        val rag = CorpusRagRepository(context, dataRepo, onnx)

        val indexedVectors = rag.ensureReady()
        assertEquals(6729, indexedVectors)

        // English Qur'an query
        val enRes = rag.searchHybrid("Explain Ayat al-Kursi", "Tafsir & Qur'an", limit = 5)
        assertEquals("en", enRes.detectedLanguage)
        assertTrue(enRes.evidence.isNotEmpty())
        assertTrue(enRes.evidence.any { it.passage.id == "quran:2:255" })

        val chunks = GroundedScholarComposer.streamGroundedAnswer("Explain Ayat al-Kursi", "Tafsir & Qur'an", enRes).toList()
        assertTrue(chunks.size >= 2)
        assertTrue(chunks.last().isFinished)
        assertTrue(chunks.last().citations.any { it.targetId == "2" && it.targetTab == 1 })
        assertTrue(chunks.last().telemetryBadge.contains("Offline ONNX"))

        // Urdu Comparative Fiqh query
        val urRes = rag.searchHybrid("وضو میں پاؤں دھونا یا مسح", "5-School Fiqh", limit = 5)
        assertEquals("ur", urRes.detectedLanguage)
        assertTrue(urRes.evidence.isNotEmpty())
        val urChunks = GroundedScholarComposer.streamGroundedAnswer("وضو میں پاؤں دھونا یا مسح", "5-School Fiqh", urRes).toList()
        assertTrue(urChunks.last().isFinished)
        assertTrue(urChunks.last().accumulatedText.contains("تحقیقی جواب"))

        // Arabic Hadith / History query
        val arRes = rag.searchHybrid("حديث الثقلين والغدير", "Hadith Verification", limit = 5)
        assertEquals("ar", arRes.detectedLanguage)
        assertTrue(arRes.evidence.isNotEmpty())

        // Direct Surah:Ayah lookup (36:58) & multi-turn context resolution
        val directVerse = rag.searchHybrid("Explain 36:58", "Tafsir & Qur'an", limit = 5)
        assertEquals("quran:36:58", directVerse.evidence.first().passage.id)

        val followUp = rag.searchHybrid("Compare views on this", "General Scholar", limit = 5, contextHint = "wudu feet wiping washing")
        assertTrue(followUp.evidence.any { it.passage.sourceType == "FIQH" })

        // Hybrid Universal Search across multiple corpora
        val universalHits = rag.searchUniversal("ghadir", limit = 10)
        assertTrue(universalHits.isNotEmpty())

        // TTS Markdown cleaner check
        val cleanedSpeech = GroundedScholarComposer.stripMarkdownForSpeech("### Heading\n**Bold Text**\n> Quote")
        assertFalse(cleanedSpeech.contains("###"))
        assertFalse(cleanedSpeech.contains("**"))
        assertTrue(cleanedSpeech.contains("Bold Text"))

        // Prayer interval progress check
        val schedule = PrayerAndHijriCalculator.calculatePrayerSchedule(
            PrayerAndHijriCalculator.CITY_PRESETS[0],
            FiqhPrayerRule.JAFARI
        )
        assertTrue(schedule.intervalProgressFraction in 0.03f..1.0f)

        onnx.release()
    }
}
