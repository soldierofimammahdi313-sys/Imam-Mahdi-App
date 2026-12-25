package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.RecitationState
import com.example.data.SurahInfo
import com.example.data.UserPreferences
import com.example.ui.components.BismillahSarlawhBanner
import com.example.ui.components.IlluminatedStarMedallion
import com.example.ui.components.SanctuaryBrandSeal
import com.example.ui.components.formatMushafAyahRosette
import com.example.ui.components.gildedCardOverlay
import com.example.ui.components.royalManuscriptBackground
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranScreen(
    surahs: List<SurahInfo>,
    preferences: UserPreferences,
    recitationState: RecitationState,
    deepLinkSurahNumber: Int?,
    onClearDeepLink: () -> Unit,
    onSetLastReadSurah: (Int) -> Unit,
    onToggleBookmark: (Int, Int) -> Unit,
    onSaveAyahNote: (Int, Int, String) -> Unit,
    onIncrementAyahsRead: (Int) -> Unit,
    onPlaySurah: (SurahInfo, Int, String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onCycleSpeed: () -> Unit,
    onStopAudio: () -> Unit,
    onAskAi: (String, String) -> Unit = { _, _ -> }
) {
    var activeSurahNumber by remember { mutableStateOf<Int?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedJuz by remember { mutableIntStateOf(0) } // 0 = All
    var selectedRevelation by remember { mutableStateOf("All") } // All, Makki, Madani
    var quranViewTab by remember { mutableIntStateOf(0) } // 0 = Surahs, 1 = Bookmarks & Notes

    LaunchedEffect(deepLinkSurahNumber, surahs) {
        if (deepLinkSurahNumber != null && surahs.any { it.number == deepLinkSurahNumber }) {
            activeSurahNumber = deepLinkSurahNumber
            onSetLastReadSurah(deepLinkSurahNumber)
            onClearDeepLink()
        }
    }

    val activeSurah = remember(activeSurahNumber, surahs) {
        surahs.find { it.number == activeSurahNumber }
    }

    if (activeSurah != null) {
        BackHandler { activeSurahNumber = null }
        val prevSurah = remember(activeSurah.number, surahs) { surahs.find { it.number == activeSurah.number - 1 } }
        val nextSurah = remember(activeSurah.number, surahs) { surahs.find { it.number == activeSurah.number + 1 } }
        SurahReaderView(
            surah = activeSurah,
            bookmarkedKeys = preferences.bookmarkedAyahKeys,
            ayahNotes = preferences.ayahNotes,
            recitationState = recitationState,
            prevSurah = prevSurah,
            nextSurah = nextSurah,
            onBack = { activeSurahNumber = null },
            onSelectSurah = { num ->
                activeSurahNumber = num
                onSetLastReadSurah(num)
            },
            onToggleBookmark = { ayahNum -> onToggleBookmark(activeSurah.number, ayahNum) },
            onSaveNote = { ayahNum, note -> onSaveAyahNote(activeSurah.number, ayahNum, note) },
            onMarkSurahProgress = { count -> onIncrementAyahsRead(count) },
            onPlayFromAyah = { idx, lang -> onPlaySurah(activeSurah, idx, lang) },
            onTogglePlayPause = onTogglePlayPause,
            onCycleSpeed = onCycleSpeed,
            onStopAudio = onStopAudio,
            onAskAiTafsir = { ayah ->
                onAskAi(
                    "Provide classical comparative Tafsir (Al-Mizan, Ibn Kathir, Al-Tabari) for Surah ${activeSurah.englishName} (${activeSurah.number}:${ayah.numberInSurah}): \"${ayah.english}\"",
                    "Tafsir & Qur'an"
                )
            }
        )
        return
    }

    val filteredSurahs = remember(surahs, searchQuery, selectedJuz, selectedRevelation) {
        val q = searchQuery.trim().lowercase()
        surahs.filter { s ->
            val matchesJuz = selectedJuz == 0 || s.juzStart == selectedJuz
            val matchesRev = selectedRevelation == "All" || s.revelationType.equals(selectedRevelation, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                s.englishName.lowercase().contains(q) ||
                s.englishTranslation.lowercase().contains(q) ||
                s.arabicName.contains(searchQuery.trim()) ||
                s.number.toString() == q
            matchesJuz && matchesRev && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .royalManuscriptBackground()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SanctuaryBrandSeal(size = 40.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "The Noble Qur'an",
                    style = MaterialTheme.typography.titleLarge,
                    color = LuminousGold
                )
                Text(
                    text = "114 Surahs · Arabic, Urdu, English · Khatam ${preferences.ayahsReadCount}/${preferences.dailyAyahGoal}",
                    color = SoftSageText,
                    fontSize = 12.sp
                )
            }
            Text(
                text = "القرآن الكريم",
                fontFamily = AmiriFontFamily,
                color = RoyalGold,
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Mode switcher: Catalog vs Bookmarks & Notes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clickable { quranViewTab = 0 }
                    .testTag("quran_catalog_tab"),
                color = if (quranViewTab == 0) RoyalGold else CardEmerald,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (quranViewTab == 0) RoyalGold else BorderEmerald)
            ) {
                Box(modifier = Modifier.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "All 114 Surahs",
                        color = if (quranViewTab == 0) MidnightEmerald else IvoryParchment,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clickable { quranViewTab = 1 }
                    .testTag("quran_bookmarks_tab"),
                color = if (quranViewTab == 1) RoyalGold else CardEmerald,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (quranViewTab == 1) RoyalGold else BorderEmerald)
            ) {
                Box(modifier = Modifier.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Saved (${preferences.bookmarkedAyahKeys.size}) & Notes (${preferences.ayahNotes.size})",
                        color = if (quranViewTab == 1) MidnightEmerald else IvoryParchment,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (quranViewTab == 1) {
            SavedAyahsAndNotesView(
                surahs = surahs,
                bookmarkedKeys = preferences.bookmarkedAyahKeys,
                ayahNotes = preferences.ayahNotes,
                onOpenSurah = { sNum ->
                    activeSurahNumber = sNum
                    onSetLastReadSurah(sNum)
                }
            )
            return
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "Search Surah (name or 1–114)...",
                    color = MutedSageText,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RoyalGold) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear Search", tint = SoftSageText)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quran_search_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalGold,
                unfocusedBorderColor = RoyalGold.copy(alpha = 0.38f),
                focusedContainerColor = CardEmerald.copy(alpha = 0.72f),
                unfocusedContainerColor = DeepSanctuary.copy(alpha = 0.78f),
                focusedTextColor = IvoryParchment,
                unfocusedTextColor = IvoryParchment
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedJuz == 0 && selectedRevelation == "All",
                onClick = {
                    selectedJuz = 0
                    selectedRevelation = "All"
                },
                label = { Text("All 30 Juz", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RoyalGold,
                    selectedLabelColor = MidnightEmerald,
                    containerColor = CardEmerald,
                    labelColor = SoftSageText
                )
            )
            listOf("Makki", "Madani").forEach { rev ->
                FilterChip(
                    selected = selectedRevelation == rev,
                    onClick = { selectedRevelation = if (selectedRevelation == rev) "All" else rev },
                    label = { Text(rev, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = MidnightEmerald,
                        containerColor = CardEmerald,
                        labelColor = SoftSageText
                    )
                )
            }
            for (juz in 1..30) {
                FilterChip(
                    selected = selectedJuz == juz,
                    onClick = { selectedJuz = juz },
                    label = { Text("Para $juz", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = MidnightEmerald,
                        containerColor = CardEmerald,
                        labelColor = SoftSageText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (surahs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoyalGold)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                activeSurahNumber = surah.number
                                onSetLastReadSurah(surah.number)
                            }
                            .testTag("surah_item_${surah.number}"),
                        color = CardEmerald,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            if (surah.number == preferences.lastReadSurah) 1.3.dp else 1.dp,
                            if (surah.number == preferences.lastReadSurah) RoyalGold else BorderEmerald
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(listOf(ElevatedEmerald.copy(alpha = 0.4f), CardEmerald))
                                )
                                .gildedCardOverlay(16.dp)
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IlluminatedStarMedallion(
                                number = surah.number,
                                size = 44.dp,
                                highlighted = surah.number == preferences.lastReadSurah
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${surah.englishName} · ${surah.englishTranslation}",
                                    color = IvoryParchment,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        color = DeepSanctuary,
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, BorderEmerald)
                                    ) {
                                        Text(
                                            text = surah.revelationType,
                                            color = AntiqueBrass,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = "${surah.numberOfAyahs} Ayahs · Para ${surah.juzStart}",
                                        color = SoftSageText,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Text(
                                text = surah.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                color = LuminousGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedAyahsAndNotesView(
    surahs: List<SurahInfo>,
    bookmarkedKeys: Set<String>,
    ayahNotes: Map<String, String>,
    onOpenSurah: (Int) -> Unit
) {
    val allKeys = remember(bookmarkedKeys, ayahNotes) {
        (bookmarkedKeys + ayahNotes.keys).distinct().sorted()
    }
    if (allKeys.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = DeepGoldMuted, modifier = Modifier.size(44.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No bookmarked Ayahs or study notes yet. Tap the bookmark or note icon inside any Surah to save reflections.",
                    color = SoftSageText,
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp
                )
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            items(allKeys, key = { it }) { key ->
                val parts = key.split(":")
                val sNum = parts.getOrNull(0)?.toIntOrNull() ?: 1
                val aNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
                val surah = surahs.find { it.number == sNum }
                val ayah = surah?.ayahs?.find { it.numberInSurah == aNum }
                val note = ayahNotes[key]

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSurah(sNum) },
                    color = CardEmerald,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderEmerald)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${surah?.englishName ?: "Surah $sNum"} ($key)",
                            color = RoyalGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        if (ayah != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ayah.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                color = IvoryParchment,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(ayah.english, color = SoftSageText, fontSize = 12.sp)
                        }
                        if (!note.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = DeepSanctuary,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, DeepGoldMuted)
                            ) {
                                Text(
                                    text = "Note: $note",
                                    color = LuminousGold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurahReaderView(
    surah: SurahInfo,
    bookmarkedKeys: Set<String>,
    ayahNotes: Map<String, String>,
    recitationState: RecitationState,
    prevSurah: SurahInfo?,
    nextSurah: SurahInfo?,
    onBack: () -> Unit,
    onSelectSurah: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onSaveNote: (Int, String) -> Unit,
    onMarkSurahProgress: (Int) -> Unit,
    onPlayFromAyah: (Int, String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onCycleSpeed: () -> Unit,
    onStopAudio: () -> Unit,
    onAskAiTafsir: (com.example.data.AyahEntry) -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var showUrdu by remember { mutableStateOf(true) }
    var showEnglish by remember { mutableStateOf(true) }
    var wordByWordMode by remember { mutableStateOf(false) }
    var arabicFontSize by remember { mutableFloatStateOf(24f) }
    var noteTargetAyah by remember { mutableStateOf<Int?>(null) }
    var noteDraft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .royalManuscriptBackground()
    ) {
        Surface(color = DeepSanctuary, tonalElevation = 2.dp) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("surah_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Surahs", tint = RoyalGold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${surah.number}. ${surah.englishName}",
                            color = LuminousGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "${surah.revelationType} · ${surah.numberOfAyahs} Ayahs",
                            color = SoftSageText,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = surah.arabicName,
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        color = RoyalGold
                    )
                    IconButton(onClick = { onPlayFromAyah(0, "ar") }) {
                        Icon(Icons.Default.PlayCircle, contentDescription = "Recite Surah", tint = RoyalGold)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = showUrdu,
                        onClick = { showUrdu = !showUrdu },
                        label = { Text("اردو Urdu", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold,
                            selectedLabelColor = MidnightEmerald
                        )
                    )
                    FilterChip(
                        selected = showEnglish,
                        onClick = { showEnglish = !showEnglish },
                        label = { Text("English", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold,
                            selectedLabelColor = MidnightEmerald
                        )
                    )
                    FilterChip(
                        selected = wordByWordMode,
                        onClick = { wordByWordMode = !wordByWordMode },
                        label = { Text("Word-by-Word", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold,
                            selectedLabelColor = MidnightEmerald
                        )
                    )
                    AssistChip(
                        onClick = { onMarkSurahProgress(5) },
                        label = { Text("+5 Ayahs Khatam", fontSize = 11.sp, color = LuminousGold) },
                        border = BorderStroke(1.dp, DeepGoldMuted)
                    )
                    IconButton(onClick = { arabicFontSize = (arabicFontSize - 2f).coerceAtLeast(18f) }) {
                        Icon(Icons.Default.TextDecrease, contentDescription = "Decrease Arabic Size", tint = AntiqueBrass)
                    }
                    IconButton(onClick = { arabicFontSize = (arabicFontSize + 2f).coerceAtMost(36f) }) {
                        Icon(Icons.Default.TextIncrease, contentDescription = "Increase Arabic Size", tint = RoyalGold)
                    }
                }

                if (surah.ayahs.size > 20) {
                    Spacer(modifier = Modifier.height(4.dp))
                    val total = surah.ayahs.size
                    val jumpTargets = listOf(0, total / 4, total / 2, (total * 3) / 4, total - 1).distinct()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Jump:", color = AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        jumpTargets.forEach { targetIdx ->
                            val ayahNum = surah.ayahs.getOrNull(targetIdx)?.numberInSurah ?: (targetIdx + 1)
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        scope.launch { listState.animateScrollToItem(targetIdx) }
                                    },
                                color = CardEmerald,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, DeepGoldMuted.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = "Ayah $ayahNum",
                                    color = LuminousGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (surah.number != 1 && surah.number != 9) {
                item {
                    BismillahSarlawhBanner()
                }
            }

            itemsIndexed(surah.ayahs, key = { _, a -> a.numberInSurah }) { index, ayah ->
                val key = "${surah.number}:${ayah.numberInSurah}"
                val isBookmarked = key in bookmarkedKeys
                val savedNote = ayahNotes[key]
                val isReciting = recitationState.isPlaying && recitationState.activeAyahIndex == ayah.numberInSurah
                Surface(
                    color = if (isReciting) ElevatedEmerald else CardEmerald,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(if (isReciting) 1.4.dp else 1.dp, if (isReciting) ShimmerGold else DeepGoldMuted.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    listOf(ElevatedEmerald.copy(alpha = 0.38f), CardEmerald, DeepSanctuary)
                                )
                            )
                            .gildedCardOverlay(18.dp)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IlluminatedStarMedallion(
                                    number = ayah.numberInSurah,
                                    size = 34.dp,
                                    highlighted = isReciting
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = MidnightEmerald.copy(alpha = 0.85f),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.65f))
                                ) {
                                    Text(
                                        text = key,
                                        color = ShimmerGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = { onAskAiTafsir(ayah) }) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "Ask AI Tafsir", tint = ShimmerGold)
                                }
                                IconButton(onClick = { onPlayFromAyah(index, "ar") }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Recite Ayah", tint = RoyalGold)
                                }
                                IconButton(onClick = {
                                    noteTargetAyah = ayah.numberInSurah
                                    noteDraft = savedNote.orEmpty()
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.EditNote,
                                        contentDescription = "Add Study Note",
                                        tint = if (!savedNote.isNullOrBlank()) RoyalGold else SoftSageText
                                    )
                                }
                                IconButton(onClick = {
                                    val shareBody = "${surah.englishName} ($key)\n\n${ayah.arabic}\n\n${ayah.urdu}\n\n${ayah.english}\n— Imam Mahdi Civilizition"
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareBody)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Ayah"))
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "Share Ayah", tint = AntiqueBrass)
                                }
                                IconButton(onClick = { onToggleBookmark(ayah.numberInSurah) }) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Bookmark Ayah",
                                        tint = if (isBookmarked) RoyalGold else SoftSageText
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (wordByWordMode) {
                            val words = ayah.arabic.split(Regex("\\s+")).filter { it.isNotBlank() }
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                words.forEachIndexed { wIdx, w ->
                                    Surface(
                                        color = DeepSanctuary,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, BorderEmerald)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = w,
                                                fontFamily = AmiriFontFamily,
                                                fontSize = (arabicFontSize - 2f).sp,
                                                color = IvoryParchment
                                            )
                                            Text(
                                                text = "Word ${wIdx + 1}",
                                                color = AntiqueBrass,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = ayah.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = arabicFontSize.sp,
                                lineHeight = (arabicFontSize * 1.65f).sp,
                                color = IvoryParchment,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (showUrdu && ayah.urdu.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = ayah.urdu,
                                fontFamily = UrduFontFamily,
                                fontSize = 15.sp,
                                lineHeight = 27.sp,
                                color = LuminousGold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (showEnglish && ayah.english.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = ayah.english,
                                color = SoftSageText,
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                        }

                        if (!savedNote.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = DeepSanctuary,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, DeepGoldMuted),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Scholar Note: $savedNote",
                                    color = LuminousGold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (prevSurah != null || nextSurah != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (prevSurah != null) {
                            OutlinedButton(
                                onClick = { onSelectSurah(prevSurah.number) },
                                border = BorderStroke(1.dp, DeepGoldMuted),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("← ${prevSurah.number}. ${prevSurah.englishName}", color = LuminousGold, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                        if (nextSurah != null) {
                            Button(
                                onClick = { onSelectSurah(nextSurah.number) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightEmerald),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("${nextSurah.number}. ${nextSurah.englishName} →", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        if (recitationState.currentTitle.isNotBlank()) {
            Surface(
                color = DeepSanctuary,
                border = BorderStroke(1.dp, RoyalGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onTogglePlayPause, modifier = Modifier.testTag("audio_play_pause_button")) {
                        Icon(
                            imageVector = if (recitationState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play or Pause",
                            tint = RoyalGold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(recitationState.currentTitle, color = LuminousGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        if (recitationState.activeAyahIndex > 0) {
                            Text("Reciting Ayah ${recitationState.activeAyahIndex}", color = SoftSageText, fontSize = 11.sp)
                        }
                    }
                    TextButton(onClick = onCycleSpeed, modifier = Modifier.testTag("audio_speed_button")) {
                        Text("${recitationState.playbackSpeed}x", color = RoyalGold, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onStopAudio, modifier = Modifier.testTag("audio_stop_button")) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop Audio", tint = SoftSageText)
                    }
                }
            }
        }
    }

    noteTargetAyah?.let { ayahNum ->
        AlertDialog(
            onDismissRequest = { noteTargetAyah = null },
            containerColor = DeepSanctuary,
            titleContentColor = LuminousGold,
            title = { Text("Reflection Note · ${surah.englishName} (${surah.number}:$ayahNum)") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    placeholder = { Text("Write tafsir reflection or study citation...", color = MutedSageText) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = BorderEmerald,
                        focusedTextColor = IvoryParchment,
                        unfocusedTextColor = IvoryParchment
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveNote(ayahNum, noteDraft)
                    noteTargetAyah = null
                }) {
                    Text("Save Note", color = RoyalGold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { noteTargetAyah = null }) {
                    Text("Cancel", color = SoftSageText)
                }
            }
        )
    }
}
