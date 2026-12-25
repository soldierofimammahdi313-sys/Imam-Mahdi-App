package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.RecitationState
import com.example.data.*
import com.example.domain.HijriDateInfo
import com.example.domain.PrayerSchedule
import com.example.ui.SanctuaryViewModel
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.ImamMahdiTheme
import com.example.ui.theme.MidnightEmerald

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ImamMahdiTheme {
                val viewModel: SanctuaryViewModel = viewModel()
                SanctuaryAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun SanctuaryAppRoot(viewModel: SanctuaryViewModel) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val schedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
    val hijriDate by viewModel.hijriDate.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val hadithCollections by viewModel.hadithCollections.collectAsStateWithLifecycle()
    val sahifaChapters by viewModel.sahifaChapters.collectAsStateWithLifecycle()
    val asmaList by viewModel.asmaList.collectAsStateWithLifecycle()
    val recitationState by viewModel.recitationState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val isAiBusy by viewModel.isAiBusy.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val hardwareProfile by viewModel.hardwareProfile.collectAsStateWithLifecycle()

    SanctuaryAppScaffold(
        preferences = preferences,
        schedule = schedule,
        hijriDate = hijriDate,
        surahs = surahs,
        hadithCollections = hadithCollections,
        nahjChapters = viewModel.nahjChapters,
        sahifaChapters = sahifaChapters,
        asmaList = asmaList,
        fiqhTopics = viewModel.fiqhTopics,
        battleSites = viewModel.battleSites,
        researchArticles = viewModel.researchArticles,
        quranicDuas = viewModel.quranicDuas,
        dhikrPresets = viewModel.dhikrPresets,
        recitationState = recitationState,
        searchQuery = searchQuery,
        searchResults = searchResults,
        aiMessages = aiMessages,
        isAiBusy = isAiBusy,
        aiError = aiError,
        hardwareProfile = hardwareProfile,
        onToggleOffline = { viewModel.toggleOfflineMode() },
        onSetHijriOffset = { viewModel.setHijriOffset(it) },
        onSetLanguage = { viewModel.setLanguage(it) },
        onSetFiqhRule = { viewModel.setFiqhRule(it) },
        onSetCityIndex = { viewModel.setCityIndex(it) },
        onReopenOnboarding = { viewModel.reopenOnboarding() },
        onCompleteOnboarding = { lang, fiqh, storage -> viewModel.completeOnboarding(lang, fiqh, storage) },
        onUpdateSearchQuery = { viewModel.updateUniversalSearch(it) },
        onPlaySingleText = { title, text, lang -> viewModel.playSingleText(title, text, lang) },
        onPlaySurahRecitation = { surah, idx, lang -> viewModel.playSurahRecitation(surah, idx, lang) },
        onToggleAudioPlayPause = { viewModel.toggleAudioPlayPause() },
        onCycleAudioSpeed = { viewModel.cycleAudioSpeed() },
        onStopAudio = { viewModel.stopAudio() },
        onSetLastReadSurah = { viewModel.setLastReadSurah(it) },
        onToggleAyahBookmark = { s, a -> viewModel.toggleAyahBookmark(s, a) },
        onSaveAyahNote = { s, a, note -> viewModel.saveAyahNote(s, a, note) },
        onIncrementAyahsRead = { viewModel.incrementAyahsRead(it) },
        onToggleDailyHabit = { viewModel.toggleDailyHabit(it) },
        onToggleHadithBookmark = { col, h -> viewModel.toggleHadithBookmark(col, h) },
        onIncrementTasbih = { viewModel.incrementTasbih() },
        onResetTasbih = { viewModel.resetTasbih() },
        onSelectDhikrPreset = { viewModel.selectDhikrPreset(it) },
        onSetDailyAyahGoal = { viewModel.setDailyAyahGoal(it) },
        onBuildExportMarkdown = { viewModel.buildScholarlyExportMarkdown() },
        onSendScholarPrompt = { q, mode -> viewModel.sendScholarPrompt(q, mode) },
        onStopAiStreaming = { viewModel.stopAiStreaming() },
        onClearAiConversation = { viewModel.clearAiConversation() },
        onRunAiBenchmark = { viewModel.runAiBenchmark() }
    )
}

@Composable
fun SanctuaryAppScaffold(
    preferences: UserPreferences,
    schedule: PrayerSchedule,
    hijriDate: HijriDateInfo,
    surahs: List<SurahInfo>,
    hadithCollections: List<HadithCollection>,
    nahjChapters: List<ClassicChapter>,
    sahifaChapters: List<ClassicChapter>,
    asmaList: List<AsmaUlHusna>,
    fiqhTopics: List<FiqhTopic>,
    battleSites: List<BattleSite>,
    researchArticles: List<ResearchArticle>,
    quranicDuas: List<QuranicDua>,
    dhikrPresets: List<DhikrPreset>,
    recitationState: RecitationState,
    searchQuery: String,
    searchResults: List<UniversalSearchResult>,
    aiMessages: List<ScholarMessage>,
    isAiBusy: Boolean,
    aiError: String?,
    hardwareProfile: HardwareExecutionProfile = HardwareExecutionProfile(),
    initialSelectedTab: Int = 0,
    onToggleOffline: () -> Unit = {},
    onSetHijriOffset: (Int) -> Unit = {},
    onSetLanguage: (String) -> Unit = {},
    onSetFiqhRule: (FiqhPrayerRule) -> Unit = {},
    onSetCityIndex: (Int) -> Unit = {},
    onReopenOnboarding: () -> Unit = {},
    onCompleteOnboarding: (String, FiqhPrayerRule, StorageMode) -> Unit = { _, _, _ -> },
    onUpdateSearchQuery: (String) -> Unit = {},
    onPlaySingleText: (String, String, String) -> Unit = { _, _, _ -> },
    onPlaySurahRecitation: (SurahInfo, Int, String) -> Unit = { _, _, _ -> },
    onToggleAudioPlayPause: () -> Unit = {},
    onCycleAudioSpeed: () -> Unit = {},
    onStopAudio: () -> Unit = {},
    onSetLastReadSurah: (Int) -> Unit = {},
    onToggleAyahBookmark: (Int, Int) -> Unit = { _, _ -> },
    onSaveAyahNote: (Int, Int, String) -> Unit = { _, _, _ -> },
    onIncrementAyahsRead: (Int) -> Unit = {},
    onToggleDailyHabit: (String) -> Unit = {},
    onToggleHadithBookmark: (String, String) -> Unit = { _, _ -> },
    onIncrementTasbih: () -> Unit = {},
    onResetTasbih: () -> Unit = {},
    onSelectDhikrPreset: (DhikrPreset) -> Unit = {},
    onSetDailyAyahGoal: (Int) -> Unit = {},
    onBuildExportMarkdown: () -> String = { "" },
    onSendScholarPrompt: (String, String) -> Unit = { _, _ -> },
    onStopAiStreaming: () -> Unit = {},
    onClearAiConversation: () -> Unit = {},
    onRunAiBenchmark: () -> Unit = {}
) {
    val labels = remember(preferences.languageCode) {
        SanctuaryLocalization.labelsFor(preferences.languageCode)
    }

    var selectedTab by remember { mutableIntStateOf(initialSelectedTab) }
    var showUniversalSearch by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    var deepLinkSurahNumber by remember { mutableStateOf<Int?>(null) }
    var deepLinkFiqhTopicId by remember { mutableStateOf<String?>(null) }
    var deepLinkHadithColId by remember { mutableStateOf<String?>(null) }
    var deepLinkArticleId by remember { mutableStateOf<String?>(null) }

    if (selectedTab != 0) {
        BackHandler { selectedTab = 0 }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MidnightEmerald,
            topBar = {
                Column {
                    RoyalHeaderAndAlmanac(
                        preferences = preferences,
                        hijriDate = hijriDate,
                        labels = labels,
                        onOpenSearch = { showUniversalSearch = true },
                        onToggleOffline = onToggleOffline,
                        onUpdateHijriOffset = onSetHijriOffset,
                        onUpdateLanguage = onSetLanguage,
                        onUpdateFiqh = onSetFiqhRule,
                        onUpdateCity = onSetCityIndex,
                        onReopenOnboarding = onReopenOnboarding,
                        onOpenSettings = { showSettings = true }
                    )
                    OfflineModeFloatingBanner(
                        visible = preferences.offlineModeActive,
                        text = labels.offlineBanner
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    SanctuaryBottomBar(
                        selectedTab = selectedTab,
                        labels = labels,
                        onSelectTab = { selectedTab = it }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    SanctuaryNavigationRail(
                        selectedTab = selectedTab,
                        labels = labels,
                        onSelectTab = { selectedTab = it }
                    )
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                    ) {
                        val openAiWithPrompt: (String, String) -> Unit = { prompt, mode ->
                            selectedTab = 4
                            onSendScholarPrompt(prompt, mode)
                        }

                        when (selectedTab) {
                            0 -> HomeSanctuaryScreen(
                                preferences = preferences,
                                schedule = schedule,
                                hijriDate = hijriDate,
                                labels = labels,
                                surahs = surahs,
                                asmaList = asmaList,
                                researchArticles = researchArticles,
                                battleSites = battleSites,
                                quranicDuas = quranicDuas,
                                dhikrPresets = dhikrPresets,
                                selectedArticleId = deepLinkArticleId,
                                onClearSelectedArticle = { deepLinkArticleId = null },
                                onPlayText = onPlaySingleText,
                                onOpenTab = { selectedTab = it },
                                onOpenSurah = { surahNum ->
                                    deepLinkSurahNumber = surahNum
                                    selectedTab = 1
                                },
                                onIncrementTasbih = onIncrementTasbih,
                                onResetTasbih = onResetTasbih,
                                onSelectDhikrPreset = onSelectDhikrPreset,
                                onToggleDailyHabit = onToggleDailyHabit,
                                onAskAi = openAiWithPrompt
                            )
                            1 -> QuranScreen(
                                surahs = surahs,
                                preferences = preferences,
                                recitationState = recitationState,
                                deepLinkSurahNumber = deepLinkSurahNumber,
                                onClearDeepLink = { deepLinkSurahNumber = null },
                                onSetLastReadSurah = onSetLastReadSurah,
                                onToggleBookmark = onToggleAyahBookmark,
                                onSaveAyahNote = onSaveAyahNote,
                                onIncrementAyahsRead = onIncrementAyahsRead,
                                onPlaySurah = onPlaySurahRecitation,
                                onTogglePlayPause = onToggleAudioPlayPause,
                                onCycleSpeed = onCycleAudioSpeed,
                                onStopAudio = onStopAudio,
                                onAskAi = openAiWithPrompt
                            )
                            2 -> ComparativeFiqhScreen(
                                topics = fiqhTopics,
                                deepLinkTopicId = deepLinkFiqhTopicId,
                                onClearDeepLink = { deepLinkFiqhTopicId = null },
                                onAskAi = openAiWithPrompt
                            )
                            3 -> LibraryScreen(
                                hadithCollections = hadithCollections,
                                nahjChapters = nahjChapters,
                                sahifaChapters = sahifaChapters,
                                bookmarkedHadithKeys = preferences.bookmarkedHadithKeys,
                                deepLinkCollectionId = deepLinkHadithColId,
                                onClearDeepLink = { deepLinkHadithColId = null },
                                onToggleHadithBookmark = onToggleHadithBookmark,
                                onPlayText = onPlaySingleText,
                                onAskAi = openAiWithPrompt
                            )
                            4 -> ScholarAiScreen(
                                messages = aiMessages,
                                isBusy = isAiBusy,
                                errorMessage = aiError,
                                hardwareProfile = hardwareProfile,
                                onSendMessage = onSendScholarPrompt,
                                onStopStreaming = onStopAiStreaming,
                                onClearConversation = onClearAiConversation,
                                onPlayText = onPlaySingleText,
                                onCitationClick = { cite ->
                                    when (cite.targetTab) {
                                        1 -> deepLinkSurahNumber = cite.targetId.toIntOrNull()
                                        2 -> deepLinkFiqhTopicId = cite.targetId
                                        3 -> deepLinkHadithColId = cite.targetId
                                        0 -> if (cite.targetId.isNotBlank()) deepLinkArticleId = cite.targetId
                                    }
                                    selectedTab = cite.targetTab
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (!preferences.onboardingCompleted) {
        OnboardingWizardDialog(
            initialLanguage = preferences.languageCode,
            initialFiqh = preferences.fiqhRule,
            initialStorage = preferences.storageMode,
            onComplete = onCompleteOnboarding
        )
    }

    if (showSettings) {
        SanctuarySettingsDialog(
            preferences = preferences,
            surahsLoadedCount = surahs.size,
            hadithCollectionsCount = hadithCollections.size,
            hardwareProfile = hardwareProfile,
            onSetDailyAyahGoal = onSetDailyAyahGoal,
            onBuildExportMarkdown = onBuildExportMarkdown,
            onRunAiBenchmark = onRunAiBenchmark,
            onReopenOnboarding = onReopenOnboarding,
            onDismiss = { showSettings = false }
        )
    }

    if (showUniversalSearch) {
        UniversalSearchModal(
            query = searchQuery,
            results = searchResults,
            labels = labels,
            onQueryChange = onUpdateSearchQuery,
            onSelectResult = { hit ->
                showUniversalSearch = false
                when (hit.targetTab) {
                    1 -> deepLinkSurahNumber = hit.targetId.toIntOrNull()
                    2 -> deepLinkFiqhTopicId = hit.targetId
                    3 -> deepLinkHadithColId = hit.targetId
                    0 -> if (hit.targetId.isNotBlank()) deepLinkArticleId = hit.targetId
                }
                selectedTab = hit.targetTab
            },
            onAskAi = { prompt ->
                showUniversalSearch = false
                selectedTab = 4
                onSendScholarPrompt(prompt, "General Scholar")
            },
            onDismiss = { showUniversalSearch = false }
        )
    }
}
