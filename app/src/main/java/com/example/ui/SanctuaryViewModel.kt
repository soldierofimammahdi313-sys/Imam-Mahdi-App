package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GroundedScholarComposer
import com.example.ai.OnDeviceOnnxEngine
import com.example.audio.RecitationState
import com.example.audio.TtsRecitationController
import com.example.data.*
import com.example.domain.HijriDateInfo
import com.example.domain.PrayerAndHijriCalculator
import com.example.domain.PrayerSchedule
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZonedDateTime
import java.util.UUID

private const val TAG = "SanctuaryViewModel"

class SanctuaryViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val dataRepo = SanctuaryDataRepository(application)
    private val ttsController = TtsRecitationController(application)
    private val onnxEngine = OnDeviceOnnxEngine(application)
    private val ragRepo = CorpusRagRepository(application, dataRepo, onnxEngine)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences()
    )

    val recitationState: StateFlow<RecitationState> = ttsController.state

    private val _hardwareProfile = MutableStateFlow(onnxEngine.profile)
    val hardwareProfile: StateFlow<HardwareExecutionProfile> = _hardwareProfile.asStateFlow()

    private val _surahs = MutableStateFlow<List<SurahInfo>>(emptyList())
    val surahs: StateFlow<List<SurahInfo>> = _surahs.asStateFlow()

    private val _hadithCollections = MutableStateFlow<List<HadithCollection>>(emptyList())
    val hadithCollections: StateFlow<List<HadithCollection>> = _hadithCollections.asStateFlow()

    private val _sahifaChapters = MutableStateFlow<List<ClassicChapter>>(emptyList())
    val sahifaChapters: StateFlow<List<ClassicChapter>> = _sahifaChapters.asStateFlow()

    private val _asmaList = MutableStateFlow<List<AsmaUlHusna>>(emptyList())
    val asmaList: StateFlow<List<AsmaUlHusna>> = _asmaList.asStateFlow()

    val nahjChapters: List<ClassicChapter> = dataRepo.getNahjChapters()
    val fiqhTopics: List<FiqhTopic> = dataRepo.getComparativeFiqhTopics()
    val battleSites: List<BattleSite> = dataRepo.getBattleSites()
    val researchArticles: List<ResearchArticle> = dataRepo.getResearchArticles()
    val quranicDuas: List<QuranicDua> = dataRepo.getQuranicDuas()
    val dhikrPresets: List<DhikrPreset> = dataRepo.getDhikrPresets()

    private val _prayerSchedule = MutableStateFlow(
        PrayerAndHijriCalculator.calculatePrayerSchedule(
            PrayerAndHijriCalculator.CITY_PRESETS[0],
            FiqhPrayerRule.HANAFI
        )
    )
    val prayerSchedule: StateFlow<PrayerSchedule> = _prayerSchedule.asStateFlow()

    private val _hijriDate = MutableStateFlow(
        PrayerAndHijriCalculator.calculateHijriDate(LocalDate.now(), 0)
    )
    val hijriDate: StateFlow<HijriDateInfo> = _hijriDate.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<UniversalSearchResult>>(emptyList())
    val searchResults: StateFlow<List<UniversalSearchResult>> = _searchResults.asStateFlow()

    private val _aiMessages = MutableStateFlow<List<ScholarMessage>>(
        listOf(
            ScholarMessage(
                id = "welcome-scholar",
                isUser = false,
                text = "Assalamu Alaikum wa Rahmatullahi wa Barakatuh. Welcome to Al-Muhaqqiq al-Dhaki (المحقق الذكي) — 100% offline ONNX-powered scholarly assistant for Imam Mahdi Civilizition. Ask in English, Urdu, Arabic, or Persian across the Noble Qur'an, 10 Hadith Compendiums, 5-School Comparative Fiqh, Nahj al-Balagha, and Sahifa Sajjadiyya.",
                suggestedInquiries = listOf(
                    "Explain Ayat al-Kursi",
                    "Comparative Fiqh on Wudu",
                    "Event of Ghadir & Hadith al-Thaqalayn"
                ),
                telemetryBadge = "100% Offline ONNX · Room FTS4 + INT8 Vector RAG"
            )
        )
    )
    val aiMessages: StateFlow<List<ScholarMessage>> = _aiMessages.asStateFlow()

    private val _isAiBusy = MutableStateFlow(false)
    val isAiBusy: StateFlow<Boolean> = _isAiBusy.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private var activeAiJob: Job? = null
    private var searchJob: Job? = null

    init {
        loadBundledCorpora()
        warmUpOfflineAi()
        startChronometerTicker()
    }

    private fun loadBundledCorpora() {
        viewModelScope.launch {
            runCatching { dataRepo.loadQuranCorpus() }.onSuccess { _surahs.value = it }
            runCatching { dataRepo.loadHadithCollections() }.onSuccess { _hadithCollections.value = it }
            runCatching { dataRepo.loadSahifaSajjadiyya() }.onSuccess { _sahifaChapters.value = it }
            runCatching { dataRepo.loadAsmaUlHusna() }.onSuccess { _asmaList.value = it }
        }
    }

    private fun warmUpOfflineAi() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                ragRepo.ensureReady()
                _hardwareProfile.value = onnxEngine.profile
            }.onFailure {
                Log.w(TAG, "Offline AI warm-up warning", it)
            }
        }
    }

    private fun startChronometerTicker() {
        viewModelScope.launch {
            combine(preferences, kotlinx.coroutines.flow.flow {
                while (true) {
                    emit(ZonedDateTime.now())
                    delay(1000L)
                }
            }) { prefs, now ->
                val city = PrayerAndHijriCalculator.CITY_PRESETS.getOrElse(prefs.cityIndex) {
                    PrayerAndHijriCalculator.CITY_PRESETS[0]
                }
                val schedule = PrayerAndHijriCalculator.calculatePrayerSchedule(city, prefs.fiqhRule, now)
                val hijri = PrayerAndHijriCalculator.calculateHijriDate(LocalDate.now(), prefs.hijriOffsetDays)
                schedule to hijri
            }.collect { (schedule, hijri) ->
                _prayerSchedule.value = schedule
                _hijriDate.value = hijri
            }
        }
    }

    fun completeOnboarding(languageCode: String, fiqhRule: FiqhPrayerRule, storageMode: StorageMode) {
        viewModelScope.launch {
            prefsRepo.completeOnboarding(languageCode, fiqhRule, storageMode)
        }
    }

    fun reopenOnboarding() {
        viewModelScope.launch { prefsRepo.reopenOnboarding() }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { prefsRepo.setLanguage(code) }
    }

    fun setFiqhRule(rule: FiqhPrayerRule) {
        viewModelScope.launch { prefsRepo.setFiqhRule(rule) }
    }

    fun setHijriOffset(offset: Int) {
        viewModelScope.launch { prefsRepo.setHijriOffset(offset) }
    }

    fun toggleOfflineMode() {
        viewModelScope.launch {
            prefsRepo.setOfflineMode(!preferences.value.offlineModeActive)
        }
    }

    fun setCityIndex(index: Int) {
        viewModelScope.launch { prefsRepo.setCityIndex(index) }
    }

    fun setLastReadSurah(surahNumber: Int) {
        viewModelScope.launch { prefsRepo.setLastReadSurah(surahNumber) }
    }

    fun toggleAyahBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            prefsRepo.toggleAyahBookmark("$surahNumber:$ayahNumber")
        }
    }

    fun toggleHadithBookmark(collectionId: String, hadithNumber: String) {
        viewModelScope.launch {
            prefsRepo.toggleHadithBookmark("$collectionId:$hadithNumber")
        }
    }

    fun saveAyahNote(surahNumber: Int, ayahNumber: Int, noteText: String) {
        viewModelScope.launch {
            prefsRepo.saveAyahNote("$surahNumber:$ayahNumber", noteText)
        }
    }

    fun incrementTasbih() {
        viewModelScope.launch { prefsRepo.incrementTasbih() }
    }

    fun resetTasbih() {
        viewModelScope.launch { prefsRepo.resetTasbih() }
    }

    fun selectDhikrPreset(preset: DhikrPreset) {
        viewModelScope.launch { prefsRepo.selectDhikrPreset(preset.id, preset.defaultTarget) }
    }

    fun setDailyAyahGoal(goal: Int) {
        viewModelScope.launch { prefsRepo.setDailyAyahGoal(goal) }
    }

    fun incrementAyahsRead(delta: Int = 1) {
        viewModelScope.launch { prefsRepo.incrementAyahsRead(delta) }
    }

    fun toggleDailyHabit(habitId: String) {
        viewModelScope.launch { prefsRepo.toggleDailyHabit(habitId) }
    }

    fun buildScholarlyExportMarkdown(): String {
        val prefs = preferences.value
        val sb = StringBuilder()
        sb.appendLine("# Imam Mahdi Civilizition — Scholarly Study Export")
        sb.appendLine("Language: ${prefs.languageCode} | Fiqh Rule: ${prefs.fiqhRule.titleEn}")
        sb.appendLine("Lifetime Tasbih Dhikr: ${prefs.tasbihLifetimeTotal} (${prefs.dhikrSessionCycles} completed cycles)")
        sb.appendLine("Qur'an Ayahs Read: ${prefs.ayahsReadCount} / Daily Goal ${prefs.dailyAyahGoal}")
        sb.appendLine("Daily Sanctuary Practices Completed: ${prefs.completedDailyHabits.size}/5")
        sb.appendLine()
        sb.appendLine("## Bookmarked Qur'anic Ayahs (${prefs.bookmarkedAyahKeys.size})")
        prefs.bookmarkedAyahKeys.sorted().forEach { key ->
            val parts = key.split(":")
            val sNum = parts.getOrNull(0)?.toIntOrNull()
            val aNum = parts.getOrNull(1)?.toIntOrNull()
            val surah = _surahs.value.find { it.number == sNum }
            val ayah = surah?.ayahs?.find { it.numberInSurah == aNum }
            if (surah != null && ayah != null) {
                sb.appendLine("### ${surah.englishName} ($key)")
                sb.appendLine(ayah.arabic)
                sb.appendLine("- **English**: ${ayah.english}")
                if (ayah.urdu.isNotBlank()) sb.appendLine("- **Urdu**: ${ayah.urdu}")
                sb.appendLine()
            } else {
                sb.appendLine("- Ayah $key")
            }
        }
        sb.appendLine("## Personal Ayah Reflections (${prefs.ayahNotes.size})")
        prefs.ayahNotes.forEach { (key, note) ->
            sb.appendLine("- **$key**: $note")
        }
        sb.appendLine()
        sb.appendLine("## Bookmarked Hadiths (${prefs.bookmarkedHadithKeys.size})")
        prefs.bookmarkedHadithKeys.sorted().forEach { hKey ->
            sb.appendLine("- $hKey")
        }
        return sb.toString()
    }

    fun playSurahRecitation(surah: SurahInfo, startAyahIndex: Int = 0, languageTag: String = "ar") {
        val items = surah.ayahs.map { ayah ->
            val text = when (languageTag) {
                "ur" -> ayah.urdu.ifBlank { ayah.arabic }
                "en" -> ayah.english.ifBlank { ayah.arabic }
                else -> ayah.arabic
            }
            ayah.numberInSurah to text
        }
        ttsController.playSurahAyahs("Surah ${surah.englishName}", items, startAyahIndex, languageTag)
    }

    fun playSingleText(title: String, text: String, languageTag: String = "ar") {
        ttsController.playSurahAyahs(title, listOf(1 to text), 0, languageTag)
    }

    fun toggleAudioPlayPause() = ttsController.togglePlayPause()
    fun cycleAudioSpeed() = ttsController.cycleSpeed()
    fun stopAudio() = ttsController.stop()

    fun updateUniversalSearch(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _searchResults.value = emptyList()
            return
        }
        searchJob = viewModelScope.launch {
            delay(110L)
            val hits = withContext(Dispatchers.Default) {
                val combined = mutableListOf<UniversalSearchResult>()
                val q = trimmed.lowercase()

                // Instant Surah title / number catalog matches
                for (surah in _surahs.value) {
                    if (surah.englishName.lowercase().contains(q) ||
                        surah.englishTranslation.lowercase().contains(q) ||
                        surah.arabicName.contains(trimmed) ||
                        surah.number.toString() == q
                    ) {
                        combined.add(
                            UniversalSearchResult(
                                id = "surah-${surah.number}",
                                type = "Qur'an Surah",
                                title = "${surah.number}. ${surah.englishName} (${surah.englishTranslation})",
                                subtitle = "${surah.revelationType} · ${surah.numberOfAyahs} Ayahs",
                                arabicSnippet = surah.arabicName,
                                targetTab = 1,
                                targetId = surah.number.toString()
                            )
                        )
                    }
                    if (combined.size >= 8) break
                }

                // Hybrid Room FTS4 + ONNX Vector Search across all 6,729+ indexed passages (9 corpora)
                val semanticHits = runCatching { ragRepo.searchUniversal(trimmed, limit = 26) }.getOrDefault(emptyList())
                combined.addAll(semanticHits)
                combined.distinctBy { "${it.targetTab}:${it.targetId}:${it.title}" }.take(32)
            }
            _searchResults.value = hits
        }
    }

    fun clearAiConversation() {
        activeAiJob?.cancel()
        _isAiBusy.value = false
        _aiError.value = null
        _aiMessages.value = listOf(
            ScholarMessage(
                id = "welcome-scholar-${UUID.randomUUID()}",
                isUser = false,
                text = "New 100% offline scholarly session started. Ask in English, Urdu, Arabic, or Persian across the Noble Qur'an, 10 Hadith Compendiums, 5-School Comparative Fiqh, Nahj al-Balagha, and Sahifa Sajjadiyya.",
                suggestedInquiries = listOf(
                    "Explain Ayat al-Kursi",
                    "Comparative Fiqh on Wudu",
                    "Event of Ghadir & Hadith al-Thaqalayn"
                ),
                telemetryBadge = "100% Offline ONNX · ${onnxEngine.profile.backend.label}"
            )
        )
    }

    fun stopAiStreaming() {
        activeAiJob?.cancel()
        _isAiBusy.value = false
        _aiMessages.value = _aiMessages.value.map { msg ->
            if (msg.isStreaming) msg.copy(isStreaming = false) else msg
        }
    }

    fun runAiBenchmark() {
        viewModelScope.launch {
            runCatching {
                ragRepo.runSelfBenchmark()
                _hardwareProfile.value = onnxEngine.profile
            }.onFailure {
                Log.w(TAG, "Benchmark error", it)
            }
        }
    }

    fun sendScholarPrompt(rawQuery: String, scholarMode: String = "General Scholar") {
        val query = rawQuery.trim()
        if (query.isBlank() || _isAiBusy.value) return

        val contextHint = buildFollowUpContextHint(query, _aiMessages.value)

        _aiError.value = null
        val userMsg = ScholarMessage(id = UUID.randomUUID().toString(), isUser = true, text = query)
        val assistantMsgId = UUID.randomUUID().toString()
        val placeholderAiMsg = ScholarMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true
        )
        _aiMessages.value = _aiMessages.value + userMsg + placeholderAiMsg
        _isAiBusy.value = true

        activeAiJob = viewModelScope.launch {
            try {
                val ragResult = ragRepo.searchHybrid(
                    rawQuery = query,
                    scholarMode = scholarMode,
                    limit = 6,
                    contextHint = contextHint
                )
                _hardwareProfile.value = onnxEngine.profile

                GroundedScholarComposer.streamGroundedAnswer(
                    query = query,
                    scholarMode = scholarMode,
                    ragResult = ragResult
                ).collect { chunk ->
                    _aiMessages.value = _aiMessages.value.map { msg ->
                        if (msg.id == assistantMsgId) {
                            msg.copy(
                                text = chunk.accumulatedText,
                                citations = chunk.citations,
                                suggestedInquiries = chunk.suggestions,
                                telemetryBadge = chunk.telemetryBadge,
                                detectedLang = chunk.detectedLang,
                                isStreaming = !chunk.isFinished
                            )
                        } else {
                            msg
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Offline Scholarly AI failed", e)
                _aiError.value = e.localizedMessage ?: "Unable to query local index."
                _aiMessages.value = _aiMessages.value.filterNot { it.id == assistantMsgId }
            } finally {
                _isAiBusy.value = false
            }
        }
    }

    private fun buildFollowUpContextHint(query: String, history: List<ScholarMessage>): String {
        val lower = query.lowercase()
        val words = lower.split(Regex("\\s+")).filter { it.isNotBlank() }
        val anaphoricCues = listOf("this", "it", "that", "more", "further", "elaborate", "explain", "compare", "مزید", "اس", "تفصیل", "المزيد", "بيشتر")
        val needsContext = words.size <= 4 && anaphoricCues.any { cue -> cue in lower }
        if (!needsContext) return ""

        val lastUser = history.lastOrNull { it.isUser }?.text.orEmpty()
        val lastCite = history.lastOrNull { !it.isUser && it.citations.isNotEmpty() }
            ?.citations?.take(2)?.joinToString(" ") { it.label }.orEmpty()
        return "$lastUser $lastCite".trim()
    }

    override fun onCleared() {
        super.onCleared()
        ttsController.release()
        onnxEngine.release()
    }
}
