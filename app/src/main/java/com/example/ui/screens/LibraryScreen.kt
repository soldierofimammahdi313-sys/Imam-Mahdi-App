package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClassicChapter
import com.example.data.HadithCollection
import com.example.ui.components.SanctuaryBrandSeal
import com.example.ui.components.gildedCardOverlay
import com.example.ui.components.mihrabArchWatermark
import com.example.ui.components.royalManuscriptBackground
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(
    hadithCollections: List<HadithCollection>,
    nahjChapters: List<ClassicChapter>,
    sahifaChapters: List<ClassicChapter>,
    bookmarkedHadithKeys: Set<String>,
    deepLinkCollectionId: String?,
    onClearDeepLink: () -> Unit,
    onToggleHadithBookmark: (String, String) -> Unit,
    onPlayText: (String, String, String) -> Unit,
    onAskAi: (String, String) -> Unit = { _, _ -> }
) {
    var activeSection by remember { mutableIntStateOf(0) } // 0 = Hadith, 1 = Classics, 2 = Saved Citations
    var selectedCollection by remember { mutableStateOf<HadithCollection?>(null) }
    var activeClassicBook by remember { mutableStateOf("nahj") }
    var traditionFilter by remember { mutableStateOf("All") }

    LaunchedEffect(deepLinkCollectionId, hadithCollections, nahjChapters, sahifaChapters) {
        if (deepLinkCollectionId != null) {
            when {
                deepLinkCollectionId.startsWith("nahj") || nahjChapters.any { it.id == deepLinkCollectionId } -> {
                    selectedCollection = null
                    activeSection = 1
                    activeClassicBook = "nahj"
                }
                deepLinkCollectionId.startsWith("sahifa") || sahifaChapters.any { it.id == deepLinkCollectionId } -> {
                    selectedCollection = null
                    activeSection = 1
                    activeClassicBook = "sahifa"
                }
                else -> {
                    val found = hadithCollections.find { it.id == deepLinkCollectionId }
                    if (found != null) {
                        activeSection = 0
                        selectedCollection = found
                    }
                }
            }
            onClearDeepLink()
        }
    }

    selectedCollection?.let { col ->
        BackHandler { selectedCollection = null }
        HadithCollectionReader(
            collection = col,
            bookmarkedHadithKeys = bookmarkedHadithKeys,
            onBack = { selectedCollection = null },
            onToggleBookmark = { hNum -> onToggleHadithBookmark(col.id, hNum) },
            onPlayText = onPlayText,
            onAskAi = { h ->
                onAskAi(
                    "Verify the isnad, classical scholarly commentary, and meaning of ${col.name} (${h.book} #${h.number}): \"${h.text}\"",
                    "Hadith Verification"
                )
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .royalManuscriptBackground()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Surface(
            color = CardEmerald,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.2.dp, DeepGoldMuted),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_library_bayt_hikma_1797960050116),
                    contentDescription = "Bayt al-Hikma Illuminated Library",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MidnightEmerald.copy(alpha = 0.92f),
                                    DeepSanctuary.copy(alpha = 0.78f),
                                    MidnightEmerald.copy(alpha = 0.56f)
                                )
                            )
                        )
                        .mihrabArchWatermark(alpha = 0.22f)
                        .gildedCardOverlay(20.dp)
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SanctuaryBrandSeal(size = 40.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "ARCHIVAL SANCTUARY",
                                color = AntiqueBrass,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Bayt al-Hikma Library",
                                style = MaterialTheme.typography.titleMedium,
                                color = ShimmerGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "10 Canonical Hadith Compendiums & Classical Masterpieces",
                                color = IvoryParchment.copy(alpha = 0.9f),
                                fontSize = 10.5.sp,
                                maxLines = 2
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MidnightEmerald.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = "بيت الحكمة",
                                fontFamily = AmiriFontFamily,
                                color = ShimmerGold,
                                fontSize = 20.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                0 to "10 Hadith Books",
                1 to "Nahj & Sahifa",
                2 to "Saved (${bookmarkedHadithKeys.size})"
            ).forEach { (idx, label) ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable { activeSection = idx }
                        .testTag("library_tab_$idx"),
                    color = if (activeSection == idx) RoyalGold else CardEmerald,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (activeSection == idx) RoyalGold else BorderEmerald)
                ) {
                    Box(modifier = Modifier.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            color = if (activeSection == idx) MidnightEmerald else IvoryParchment,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (activeSection) {
            0 -> {
                if (hadithCollections.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = RoyalGold)
                    }
                } else {
                    val filteredCols = remember(hadithCollections, traditionFilter) {
                        when (traditionFilter) {
                            "Sunni" -> hadithCollections.filter {
                                !it.tradition.contains("Ja'fari", ignoreCase = true) &&
                                    !it.tradition.contains("Shia", ignoreCase = true) &&
                                    !it.tradition.contains("Ahl", ignoreCase = true)
                            }
                            "Ja'fari" -> hadithCollections.filter {
                                it.tradition.contains("Ja'fari", ignoreCase = true) ||
                                    it.tradition.contains("Shia", ignoreCase = true) ||
                                    it.tradition.contains("Ahl", ignoreCase = true)
                            }
                            else -> hadithCollections
                        }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "All" to "All 10 Compendiums",
                                    "Sunni" to "Sihah & Sunan (6)",
                                    "Ja'fari" to "Kutub al-Arba'ah (4)"
                                ).forEach { (key, label) ->
                                    FilterChip(
                                        selected = traditionFilter == key,
                                        onClick = { traditionFilter = key },
                                        label = { Text(label, fontSize = 11.sp, maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RoyalGold,
                                            selectedLabelColor = MidnightEmerald,
                                            containerColor = CardEmerald,
                                            labelColor = SoftSageText
                                        )
                                    )
                                }
                            }
                        }

                        items(filteredCols, key = { it.id }) { col ->
                            val isShiaTradition = col.tradition.contains("Ja'fari", ignoreCase = true) ||
                                col.tradition.contains("Shia", ignoreCase = true) ||
                                col.tradition.contains("Ahl", ignoreCase = true)
                            val spineColor = if (isShiaTradition) RoyalGold else TealJewel

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedCollection = col }
                                    .testTag("hadith_col_${col.id}"),
                                color = CardEmerald,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, DeepGoldMuted.copy(alpha = 0.78f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(ElevatedEmerald.copy(alpha = 0.48f), CardEmerald, DeepSanctuary)
                                            )
                                        )
                                        .gildedCardOverlay(18.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(5.dp)
                                            .fillMaxHeight()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(spineColor, spineColor.copy(alpha = 0.45f))
                                                )
                                            )
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = DeepSanctuary,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, spineColor.copy(alpha = 0.7f))
                                            ) {
                                                Text(
                                                    text = col.tradition,
                                                    color = if (isShiaTradition) ShimmerGold else IvoryParchment,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            Text(
                                                text = col.arabic,
                                                fontFamily = AmiriFontFamily,
                                                color = LuminousGold,
                                                fontSize = 20.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(col.name, color = IvoryParchment, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(col.subtitle, color = SoftSageText, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${col.count} · ${col.hadiths.size} curated narrations",
                                                color = AntiqueBrass,
                                                fontSize = 11.sp,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                color = VelvetEmerald.copy(alpha = 0.7f),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(0.8.dp, RoyalGold.copy(alpha = 0.55f))
                                            ) {
                                                Text(
                                                    text = "Open Compendium ›",
                                                    color = ShimmerGold,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                ClassicsMasterpieceReader(
                    activeClassicBook = activeClassicBook,
                    onSelectBook = { activeClassicBook = it },
                    nahjChapters = nahjChapters,
                    sahifaChapters = sahifaChapters,
                    onPlayText = onPlayText
                )
            }
            2 -> {
                SavedHadithCitationsView(
                    collections = hadithCollections,
                    bookmarkedKeys = bookmarkedHadithKeys,
                    onOpenCollection = { col -> selectedCollection = col }
                )
            }
        }
    }
}

@Composable
private fun SavedHadithCitationsView(
    collections: List<HadithCollection>,
    bookmarkedKeys: Set<String>,
    onOpenCollection: (HadithCollection) -> Unit
) {
    if (bookmarkedKeys.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No saved Hadith citations yet. Open any Hadith book and tap Bookmark to build your scholar desk.",
                color = SoftSageText,
                textAlign = TextAlign.Center,
                fontSize = 13.sp,
                modifier = Modifier.padding(24.dp)
            )
        }
        return
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        items(bookmarkedKeys.sorted(), key = { it }) { key ->
            val parts = key.split(":", limit = 2)
            val col = collections.find { it.id == parts.getOrNull(0) }
            val hadith = col?.hadiths?.find { it.number == parts.getOrNull(1) }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { col?.let(onOpenCollection) },
                color = CardEmerald,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderEmerald)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("${col?.name ?: parts.getOrNull(0)} · #${parts.getOrNull(1)}", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (hadith != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        if (hadith.arabic.isNotBlank()) {
                            Text(
                                text = hadith.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                color = LuminousGold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Text(hadith.text, color = IvoryParchment, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun HadithCollectionReader(
    collection: HadithCollection,
    bookmarkedHadithKeys: Set<String>,
    onBack: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onPlayText: (String, String, String) -> Unit,
    onAskAi: (com.example.data.HadithItem) -> Unit
) {
    val context = LocalContext.current
    var selectedBookFilter by remember(collection.id) { mutableStateOf("All") }
    var searchFilter by remember(collection.id) { mutableStateOf("") }
    val books = remember(collection) { listOf("All") + collection.chapters.distinct() }
    val filteredHadiths = remember(collection, selectedBookFilter, searchFilter) {
        val q = searchFilter.trim().lowercase()
        collection.hadiths.filter { h ->
            val matchBook = selectedBookFilter == "All" || h.book == selectedBookFilter
            val matchQuery = q.isEmpty() || h.text.lowercase().contains(q) || h.arabic.contains(searchFilter.trim()) || h.number.contains(q)
            matchBook && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightEmerald)
    ) {
        Surface(color = DeepSanctuary) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("hadith_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Library", tint = RoyalGold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(collection.name, color = LuminousGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(collection.subtitle, color = SoftSageText, fontSize = 11.sp)
                    }
                    Text(collection.arabic, fontFamily = AmiriFontFamily, color = RoyalGold, fontSize = 20.sp)
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = searchFilter,
                    onValueChange = { searchFilter = it },
                    placeholder = { Text("Filter narrations inside ${collection.name}...", color = MutedSageText, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RoyalGold) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = BorderEmerald,
                        focusedTextColor = IvoryParchment,
                        unfocusedTextColor = IvoryParchment
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    books.forEach { bk ->
                        FilterChip(
                            selected = selectedBookFilter == bk,
                            onClick = { selectedBookFilter = bk },
                            label = { Text(bk, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalGold,
                                selectedLabelColor = MidnightEmerald
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredHadiths) { h ->
                val isBookmarked = "${collection.id}:${h.number}" in bookmarkedHadithKeys
                Surface(
                    color = CardEmerald,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${h.book} · Hadith #${h.number}", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Row {
                                IconButton(onClick = { onAskAi(h) }) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "Verify Hadith with AI", tint = ShimmerGold)
                                }
                                IconButton(onClick = { onPlayText("${collection.name} #${h.number}", h.arabic.ifBlank { h.text }, if (h.arabic.isNotBlank()) "ar" else "en") }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to Hadith", tint = RoyalGold)
                                }
                                IconButton(onClick = {
                                    val shareBody = "${collection.name} (${h.book} #${h.number})\n\n${h.arabic}\n\n${h.text}\n— Imam Mahdi Civilizition"
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareBody)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Hadith"))
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "Share Hadith", tint = AntiqueBrass)
                                }
                                IconButton(onClick = { onToggleBookmark(h.number) }) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Bookmark Hadith",
                                        tint = if (isBookmarked) RoyalGold else SoftSageText
                                    )
                                }
                            }
                        }
                        if (h.arabic.isNotBlank()) {
                            Text(
                                text = h.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 33.sp,
                                color = LuminousGold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Text(
                            text = h.text,
                            color = IvoryParchment,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassicsMasterpieceReader(
    activeClassicBook: String,
    onSelectBook: (String) -> Unit,
    nahjChapters: List<ClassicChapter>,
    sahifaChapters: List<ClassicChapter>,
    onPlayText: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    val chapters = if (activeClassicBook == "nahj") nahjChapters else sahifaChapters
    var selectedChapterIdx by remember(activeClassicBook) { mutableIntStateOf(0) }
    var fontScale by remember { mutableFloatStateOf(1.0f) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val currentChapter = chapters.getOrNull(selectedChapterIdx) ?: chapters.firstOrNull()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = DeepSanctuary) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (activeClassicBook == "nahj") "Nahj al-Balagha Chapters" else "Sahifa Sajjadiyya Supplications",
                        color = LuminousGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(chapters.indices.toList()) { idx ->
                            val ch = chapters[idx]
                            val sel = idx == selectedChapterIdx
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedChapterIdx = idx
                                        scope.launch { drawerState.close() }
                                    },
                                color = if (sel) RoyalGold else CardEmerald,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "${ch.number}. ${ch.title}",
                                    color = if (sel) MidnightEmerald else IvoryParchment,
                                    fontSize = 12.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = activeClassicBook == "nahj",
                    onClick = { onSelectBook("nahj") },
                    label = { Text("Nahj al-Balagha", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = MidnightEmerald
                    )
                )
                FilterChip(
                    selected = activeClassicBook == "sahifa",
                    onClick = { onSelectBook("sahifa") },
                    label = { Text("Sahifa Sajjadiyya", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = MidnightEmerald
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { scope.launch { drawerState.open() } }, modifier = Modifier.testTag("classics_drawer_button")) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Chapters Drawer", tint = RoyalGold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Academic Zoom: ${(fontScale * 100).toInt()}%", color = AntiqueBrass, fontSize = 11.sp)
                Row {
                    IconButton(onClick = { fontScale = (fontScale - 0.1f).coerceAtLeast(0.85f) }) {
                        Icon(Icons.Default.TextDecrease, contentDescription = "Zoom Out", tint = SoftSageText)
                    }
                    IconButton(onClick = { fontScale = (fontScale + 0.1f).coerceAtMost(1.5f) }) {
                        Icon(Icons.Default.TextIncrease, contentDescription = "Zoom In", tint = RoyalGold)
                    }
                }
            }

            if (currentChapter != null) {
                Surface(
                    color = CardEmerald,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BorderEmerald),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${currentChapter.category} · #${currentChapter.number}",
                                color = RoyalGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        val shareBody = "${currentChapter.title}\n\n${currentChapter.arabicText}\n\n${currentChapter.translation}\n— Imam Mahdi Civilizition"
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareBody)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share Classical Excerpt"))
                                    }
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share Chapter", tint = AntiqueBrass)
                                }
                                IconButton(
                                    onClick = {
                                        onPlayText(
                                            currentChapter.title,
                                            currentChapter.arabicText.ifBlank { currentChapter.translation },
                                            if (currentChapter.arabicText.isNotBlank()) "ar" else "en"
                                        )
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Recite Chapter", tint = RoyalGold)
                                }
                            }
                        }
                        Text(
                            text = currentChapter.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = LuminousGold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (currentChapter.arabicText.isNotBlank()) {
                            Text(
                                text = currentChapter.arabicText,
                                fontFamily = AmiriFontFamily,
                                fontSize = (22f * fontScale).sp,
                                lineHeight = (36f * fontScale).sp,
                                color = IvoryParchment,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = BorderEmerald)
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                        Text(
                            text = currentChapter.translation,
                            color = SoftSageText,
                            fontSize = (14f * fontScale).sp,
                            lineHeight = (22f * fontScale).sp
                        )
                    }
                }
            }
        }
    }
}
