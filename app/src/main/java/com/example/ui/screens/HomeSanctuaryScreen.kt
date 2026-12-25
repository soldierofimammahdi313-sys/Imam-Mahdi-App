package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.*
import com.example.domain.HijriDateInfo
import com.example.domain.PrayerAndHijriCalculator
import com.example.domain.PrayerSchedule
import com.example.ui.components.DigitalTasbihDialog
import com.example.ui.components.IlluminatedStarMedallion
import com.example.ui.components.PrayerChronometerCard
import com.example.ui.components.RoyalOrnamentDivider
import com.example.ui.components.SacredCalendarAndLunarDialog
import com.example.ui.components.drawEightPointStarOutline
import com.example.ui.components.formatMushafAyahRosette
import com.example.ui.components.gildedCardOverlay
import com.example.ui.components.mihrabArchWatermark
import com.example.ui.components.royalManuscriptBackground
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HomeSanctuaryScreen(
    preferences: UserPreferences,
    schedule: PrayerSchedule,
    hijriDate: HijriDateInfo,
    labels: LocalizedLabels,
    surahs: List<SurahInfo>,
    asmaList: List<AsmaUlHusna>,
    researchArticles: List<ResearchArticle>,
    battleSites: List<BattleSite>,
    quranicDuas: List<QuranicDua>,
    dhikrPresets: List<DhikrPreset>,
    selectedArticleId: String?,
    onClearSelectedArticle: () -> Unit,
    onPlayText: (String, String, String) -> Unit,
    onOpenTab: (Int) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onIncrementTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onSelectDhikrPreset: (DhikrPreset) -> Unit,
    onToggleDailyHabit: (String) -> Unit = {},
    onAskAi: (String, String) -> Unit = { _, _ -> }
) {
    val city = remember(preferences.cityIndex) {
        PrayerAndHijriCalculator.CITY_PRESETS.getOrElse(preferences.cityIndex) {
            PrayerAndHijriCalculator.CITY_PRESETS[0]
        }
    }

    var showDuasDialog by remember { mutableStateOf(false) }
    var showQiblaDialog by remember { mutableStateOf(false) }
    var showAsmaDialog by remember { mutableStateOf(false) }
    var showTasbihDialog by remember { mutableStateOf(false) }
    var showLunarDialog by remember { mutableStateOf(false) }
    var selectedArticle by remember { mutableStateOf<ResearchArticle?>(null) }
    var selectedBattleSite by remember { mutableStateOf<BattleSite?>(null) }
    var articleCategoryFilter by remember { mutableStateOf("All") }

    LaunchedEffect(selectedArticleId, researchArticles) {
        if (selectedArticleId != null) {
            selectedArticle = researchArticles.find { it.id == selectedArticleId }
            onClearSelectedArticle()
        }
    }

    // Daily Ayah derived from day of month across loaded Surahs or fallback to Ayat al-Kursi
    val dailyAyah = remember(surahs, hijriDate.day) {
        val baqarah = surahs.find { it.number == 2 }
        val ayah = baqarah?.ayahs?.getOrNull((hijriDate.day * 7) % (baqarah.ayahs.size.coerceAtLeast(1)))
        ayah ?: AyahEntry(
            globalNumber = 262,
            numberInSurah = 255,
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ",
            english = "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence.",
            urdu = "اللہ کے سوا کوئی معبود نہیں، وہ زندہ ہے، سب کا تھامنے والا ہے۔"
        )
    }

    val articleCategories = remember(researchArticles) {
        listOf("All") + researchArticles.map { it.category }.distinct()
    }
    val filteredArticles = remember(researchArticles, articleCategoryFilter) {
        if (articleCategoryFilter == "All") researchArticles
        else researchArticles.filter { it.category == articleCategoryFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .royalManuscriptBackground(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Royal Sanctuary Hero Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clickable { onOpenSurah(preferences.lastReadSurah) },
                color = CardEmerald,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.2.dp, DeepGoldMuted)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sanctuary_hero_1797913964412),
                        contentDescription = "Imam Mahdi Civilizition Sanctuary Hero",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MidnightEmerald.copy(alpha = 0.20f),
                                        MidnightEmerald.copy(alpha = 0.55f),
                                        MidnightEmerald.copy(alpha = 0.94f)
                                    )
                                )
                            )
                            .gildedCardOverlay(22.dp)
                            .mihrabArchWatermark(alpha = 0.24f)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "﷽",
                            fontFamily = AmiriFontFamily,
                            fontSize = 26.sp,
                            color = ShimmerGold.copy(alpha = 0.85f),
                            modifier = Modifier.align(Alignment.TopEnd)
                        )
                        Column(
                            modifier = Modifier.align(Alignment.BottomStart)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF6F0E2))
                                        .border(1.5.dp, Brush.linearGradient(listOf(ShimmerGold, RoyalGold)), CircleShape)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_sanctuary_logo),
                                        contentDescription = "Imam Mahdi Civilizition Logo",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize().padding(3.dp)
                                    )
                                }
                                Column {
                                    Surface(
                                        color = MidnightEmerald.copy(alpha = 0.78f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, RoyalGold)
                                    ) {
                                        Text(
                                            text = "IMAM MAHDI CIVILIZITION",
                                            color = ShimmerGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.2.sp,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = labels.welcomeHeading,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = IvoryParchment,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Resume Noble Qur'an · Surah ${preferences.lastReadSurah}",
                                    color = LuminousGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = LuminousGold,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Real-Time Prayer Chronometer Card
        item {
            PrayerChronometerCard(
                schedule = schedule,
                city = city,
                fiqhRule = preferences.fiqhRule,
                labels = labels,
                onOpenQibla = { showQiblaDialog = true }
            )
        }

        // 3. Quick Sanctuary Actions Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionPill(
                    icon = Icons.Default.TouchApp,
                    label = "Tasbih (${preferences.tasbihCount}/${preferences.tasbihTarget})",
                    tag = "quick_tasbih_chip",
                    onClick = { showTasbihDialog = true }
                )
                QuickActionPill(
                    icon = Icons.Default.NightsStay,
                    label = "Lunar & Sacred Dates",
                    tag = "quick_lunar_chip",
                    onClick = { showLunarDialog = true }
                )
                QuickActionPill(
                    icon = Icons.Default.VolunteerActivism,
                    label = "Today's Duas",
                    tag = "quick_duas_chip",
                    onClick = { showDuasDialog = true }
                )
                QuickActionPill(
                    icon = Icons.Default.Explore,
                    label = "${labels.qiblaLabel} (${schedule.qiblaBearingDegrees}°)",
                    tag = "quick_qibla_chip",
                    onClick = { showQiblaDialog = true }
                )
                QuickActionPill(
                    icon = Icons.Default.AutoAwesome,
                    label = "99 Names of Allah",
                    tag = "quick_asma_chip",
                    onClick = { showAsmaDialog = true }
                )
                QuickActionPill(
                    icon = Icons.Default.Psychology,
                    label = "Ask AI Scholar",
                    tag = "quick_ai_chip",
                    onClick = { onOpenTab(4) }
                )
            }
        }

        // 3b. Daily Khatam & Dhikr Spiritual Pulse Strip
        item {
            val goal = preferences.dailyAyahGoal.coerceAtLeast(1)
            val progress = (preferences.ayahsReadCount.toFloat() / goal).coerceIn(0f, 1f)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSurah(preferences.lastReadSurah) },
                color = CardEmerald,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderEmerald)
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(listOf(CardEmerald, DeepSanctuary))
                        )
                        .gildedCardOverlay(18.dp)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Qur'an Khatam · ${preferences.ayahsReadCount}/$goal Ayahs",
                            color = ShimmerGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(7.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MidnightEmerald)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progress)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.horizontalGradient(listOf(AntiqueBrass, RoyalGold, ShimmerGold))
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "Bookmarks: ${preferences.bookmarkedAyahKeys.size} Ayahs · Lifetime Dhikr: ${preferences.tasbihLifetimeTotal}",
                            color = SoftSageText,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        color = ElevatedEmerald,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f))
                    ) {
                        IconButton(
                            onClick = { showTasbihDialog = true },
                            modifier = Modifier.testTag("open_tasbih_button")
                        ) {
                            Icon(Icons.Default.RadioButtonChecked, contentDescription = "Open Digital Tasbih", tint = ShimmerGold)
                        }
                    }
                }
            }
        }

        // 3c. Daily Sanctuary Sunnah & Adhkar Practices Checklist
        item {
            DailyPracticesChecklistCard(
                completedHabits = preferences.completedDailyHabits,
                onToggleHabit = onToggleDailyHabit
            )
        }

        // 4. Daily Ayah + Tafsir Insight Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CardEmerald,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.2.dp, DeepGoldMuted)
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(ElevatedEmerald.copy(alpha = 0.55f), CardEmerald, DeepSanctuary)
                            )
                        )
                        .gildedCardOverlay(20.dp)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.WbSunny, contentDescription = null, tint = ShimmerGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "Daily Ayah & Tafsir · Al-Baqarah 2:${dailyAyah.numberInSurah}",
                                color = LuminousGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        IconButton(
                            onClick = { onPlayText("Daily Ayah", dailyAyah.arabic, "ar") },
                            modifier = Modifier.testTag("play_daily_ayah_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Recite Daily Ayah", tint = ShimmerGold)
                        }
                    }
                    RoyalOrnamentDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = dailyAyah.arabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp,
                        lineHeight = 38.sp,
                        color = IvoryParchment,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (dailyAyah.urdu.isNotBlank()) {
                        Text(
                            text = dailyAyah.urdu,
                            fontFamily = UrduFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 27.sp,
                            color = LuminousGold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = dailyAyah.english,
                        color = SoftSageText,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = MidnightEmerald.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderEmerald)
                    ) {
                        Text(
                            text = "Tafsir Reflection: Al-Tabari, Al-Mizan, and Ibn Kathir emphasize that divine sovereignty anchors moral accountability, social justice, and freedom from tyranny across human civilization.",
                            color = AntiqueBrass,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(11.dp)
                        )
                    }
                }
            }
        }

        // 5. 99 Names of Allah Interactive Slider Preview
        if (asmaList.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Asma ul-Husna · 99 Names",
                        style = MaterialTheme.typography.titleMedium,
                        color = LuminousGold,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showAsmaDialog = true }) {
                        Text("View All 99", color = ShimmerGold, fontSize = 12.sp)
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(asmaList.take(20), key = { it.number }) { name ->
                        Surface(
                            modifier = Modifier
                                .width(156.dp)
                                .clickable { showAsmaDialog = true },
                            color = CardEmerald,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DeepGoldMuted)
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(
                                        Brush.verticalGradient(listOf(ElevatedEmerald.copy(alpha = 0.5f), DeepSanctuary))
                                    )
                                    .drawBehind {
                                        drawEightPointStarOutline(
                                            center = Offset(size.width / 2f, size.height * 0.44f),
                                            radius = 34.dp.toPx(),
                                            color = RoyalGold.copy(alpha = 0.14f),
                                            strokeWidth = 1.dp.toPx()
                                        )
                                    }
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = formatMushafAyahRosette(name.number),
                                    color = RoyalGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = name.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 25.sp,
                                    color = ShimmerGold
                                )
                                Text(
                                    text = name.transliteration,
                                    color = IvoryParchment,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = name.meaning,
                                    color = SoftSageText,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Research Articles & Flashcards Carousel with Category Filter
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Scholarly Research & Flashcards",
                    style = MaterialTheme.typography.titleMedium,
                    color = LuminousGold,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    articleCategories.forEach { cat ->
                        val selected = cat == articleCategoryFilter
                        FilterChip(
                            selected = selected,
                            onClick = { articleCategoryFilter = cat },
                            label = { Text(cat, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalGold,
                                selectedLabelColor = MidnightEmerald,
                                containerColor = CardEmerald,
                                labelColor = SoftSageText
                            )
                        )
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredArticles, key = { it.id }) { article ->
                        Surface(
                            modifier = Modifier
                                .width(275.dp)
                                .clickable { selectedArticle = article }
                                .testTag("article_card_${article.id}"),
                            color = CardEmerald,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BorderEmerald)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(article.category, color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("${article.readingMinutes} min", color = MutedSageText, fontSize = 11.sp)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = article.title,
                                    color = IvoryParchment,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = article.excerpt,
                                    color = SoftSageText,
                                    fontSize = 12.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = article.urduSummary,
                                    fontFamily = UrduFontFamily,
                                    color = AntiqueBrass,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Daily 3D Tactical Battlefield Atlas Preview & Campaign Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tactical Historical Battlefield Atlas",
                    style = MaterialTheme.typography.titleMedium,
                    color = LuminousGold,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedBattleSite = battleSites.firstOrNull() },
                    color = CardEmerald,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, DeepGoldMuted)
                ) {
                    Column(modifier = Modifier.gildedCardOverlay(20.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_battlefield_atlas_1797913964831),
                                contentDescription = "Historical Islamic Battlefield Topographic Atlas",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, MidnightEmerald.copy(alpha = 0.88f))
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Interactive Tactical Terrain · Badr · Uhud · Khaybar · Karbala",
                                    color = LuminousGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.align(Alignment.BottomStart)
                                )
                            }
                        }
                        LazyRow(
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(battleSites, key = { it.id }) { site ->
                                Surface(
                                    modifier = Modifier
                                        .clickable { selectedBattleSite = site }
                                        .testTag("battle_chip_${site.id}"),
                                    color = DeepSanctuary,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f))
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                        Text(site.name, color = IvoryParchment, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${site.year} · ${site.place}", color = AntiqueBrass, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTasbihDialog) {
        DigitalTasbihDialog(
            preferences = preferences,
            presets = dhikrPresets,
            onIncrement = onIncrementTasbih,
            onReset = onResetTasbih,
            onSelectPreset = onSelectDhikrPreset,
            onDismiss = { showTasbihDialog = false }
        )
    }

    if (showLunarDialog) {
        SacredCalendarAndLunarDialog(
            hijriDate = hijriDate,
            onDismiss = { showLunarDialog = false }
        )
    }

    if (showDuasDialog) {
        TodaysDuasDialog(
            duas = quranicDuas,
            onPlayText = onPlayText,
            onDismiss = { showDuasDialog = false }
        )
    }

    if (showQiblaDialog) {
        QiblaCompassDialog(
            city = city,
            qiblaBearing = schedule.qiblaBearingDegrees,
            onDismiss = { showQiblaDialog = false }
        )
    }

    if (showAsmaDialog) {
        AsmaUlHusnaDialog(
            asmaList = asmaList,
            onPlayText = onPlayText,
            onAskAi = onAskAi,
            onDismiss = { showAsmaDialog = false }
        )
    }

    selectedArticle?.let { article ->
        ArticleReaderDialog(
            article = article,
            onAskAi = onAskAi,
            onDismiss = { selectedArticle = null }
        )
    }

    selectedBattleSite?.let { site ->
        BattlefieldTacticalDialog(
            site = site,
            onAskAi = onAskAi,
            onDismiss = { selectedBattleSite = null }
        )
    }
}

@Composable
private fun DailyPracticesChecklistCard(
    completedHabits: Set<String>,
    onToggleHabit: (String) -> Unit
) {
    val habits = remember {
        listOf(
            "fajr_sanctuary" to "Fajr & Morning Adhkar",
            "ayat_kursi" to "Ayat al-Kursi Shield",
            "tasbih_zahra" to "Tasbih Fatima (34·33·33)",
            "surah_mulk" to "Surah al-Mulk Nightly",
            "sadaqah_kindness" to "Daily Sadaqah / Mercy"
        )
    }
    val completedCount = habits.count { it.first in completedHabits }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CardEmerald,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, DeepGoldMuted.copy(alpha = 0.78f))
    ) {
        Column(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(ElevatedEmerald.copy(alpha = 0.38f), DeepSanctuary)))
                .gildedCardOverlay(18.dp)
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Sanctuary Practices · عباداتِ یومیہ",
                    color = LuminousGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Surface(
                    color = DeepSanctuary,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "$completedCount / ${habits.size} Done",
                        color = ShimmerGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                habits.forEach { (id, label) ->
                    val done = id in completedHabits
                    FilterChip(
                        selected = done,
                        onClick = { onToggleHabit(id) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (done) MidnightEmerald else RoyalGold
                            )
                        },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold,
                            selectedLabelColor = MidnightEmerald,
                            containerColor = DeepSanctuary,
                            labelColor = IvoryParchment
                        ),
                        modifier = Modifier.testTag("habit_chip_$id")
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(tag),
        color = CardEmerald,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DeepGoldMuted.copy(alpha = 0.75f))
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(listOf(ElevatedEmerald.copy(alpha = 0.7f), CardEmerald))
                )
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(RoyalGold.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = ShimmerGold, modifier = Modifier.size(14.dp))
            }
            Spacer(modifier = Modifier.width(7.dp))
            Text(label, color = IvoryParchment, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TodaysDuasDialog(
    duas: List<QuranicDua>,
    onPlayText: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .royalManuscriptBackground(),
            color = Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RoyalGold)
                    }
                    Text(
                        text = "Today's Qur'anic Fortress Duas",
                        style = MaterialTheme.typography.titleLarge,
                        color = ShimmerGold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(duas, key = { it.id }) { dua ->
                        Surface(
                            color = CardEmerald,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, DeepGoldMuted)
                        ) {
                            Column(
                                modifier = Modifier
                                    .gildedCardOverlay(18.dp)
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${dua.theme} · ${dua.surahName} (${dua.surah}:${dua.ayah})", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { onPlayText(dua.theme, dua.arabic, "ar") }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Recite Dua", tint = RoyalGold)
                                    }
                                }
                                Text(
                                    text = dua.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 22.sp,
                                    lineHeight = 36.sp,
                                    color = IvoryParchment,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(dua.transliteration, color = AntiqueBrass, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(dua.meaningEn, color = SoftSageText, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = dua.meaningUr,
                                    fontFamily = UrduFontFamily,
                                    color = LuminousGold,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaCompassDialog(
    city: CityPreset,
    qiblaBearing: Int,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sensorManager != null && rotationSensor != null) {
            hasSensor = true
            val listener = object : SensorEventListener {
                private val rawMatrix = FloatArray(9)
                private val remappedMatrix = FloatArray(9)
                private val orientation = FloatArray(3)
                override fun onSensorChanged(event: SensorEvent) {
                    SensorManager.getRotationMatrixFromVector(rawMatrix, event.values)
                    val displayRotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                    val (axisX, axisY) = when (displayRotation) {
                        Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                        Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                        Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                        else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                    }
                    SensorManager.remapCoordinateSystem(rawMatrix, axisX, axisY, remappedMatrix)
                    SensorManager.getOrientation(remappedMatrix, orientation)
                    val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                    deviceAzimuth = ((deg + 360f) % 360f)
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sensorManager.unregisterListener(listener) }
        } else {
            onDispose {}
        }
    }

    val needleAngle = ((qiblaBearing - deviceAzimuth) + 360f) % 360f

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = DeepSanctuary,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, RoyalGold)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Qibla Compass",
                    style = MaterialTheme.typography.titleLarge,
                    color = LuminousGold
                )
                Text(
                    text = "${city.name} → Kaaba (${qiblaBearing}° from True North)",
                    color = SoftSageText,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier.size(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f - 10.dp.toPx()
                        drawCircle(
                            color = MidnightEmerald,
                            radius = radius
                        )
                        drawCircle(
                            color = RoyalGold,
                            radius = radius,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        // Cardinal ticks
                        for (deg in 0 until 360 step 30) {
                            val rad = Math.toRadians((deg - deviceAzimuth - 90).toDouble())
                            val inner = radius - if (deg % 90 == 0) 14.dp.toPx() else 7.dp.toPx()
                            drawLine(
                                color = if (deg == 0) LuminousGold else BorderEmerald,
                                start = Offset(
                                    center.x + (inner * cos(rad)).toFloat(),
                                    center.y + (inner * sin(rad)).toFloat()
                                ),
                                end = Offset(
                                    center.x + (radius * cos(rad)).toFloat(),
                                    center.y + (radius * sin(rad)).toFloat()
                                ),
                                strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx()
                            )
                        }
                        // Qibla Needle rotated relative to North
                        rotate(degrees = needleAngle, pivot = center) {
                            val arrowPath = Path().apply {
                                moveTo(center.x, center.y - radius + 18.dp.toPx())
                                lineTo(center.x - 10.dp.toPx(), center.y + 12.dp.toPx())
                                lineTo(center.x, center.y + 2.dp.toPx())
                                lineTo(center.x + 10.dp.toPx(), center.y + 12.dp.toPx())
                                close()
                            }
                            drawPath(arrowPath, color = RoyalGold)
                        }
                        drawCircle(color = LuminousGold, radius = 6.dp.toPx())
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (hasSensor) {
                        "Live Magnetometer Heading: ${deviceAzimuth.roundToInt()}° · Align gold spearhead toward Kaaba."
                    } else {
                        "Great-Circle Spherical Bearing: ${qiblaBearing}° clockwise from True North."
                    },
                    color = AntiqueBrass,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close Compass", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AsmaUlHusnaDialog(
    asmaList: List<AsmaUlHusna>,
    onPlayText: (String, String, String) -> Unit,
    onAskAi: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var searchName by remember { mutableStateOf("") }
    val filteredNames = remember(asmaList, searchName) {
        val q = searchName.trim().lowercase()
        if (q.isEmpty()) asmaList
        else asmaList.filter {
            it.transliteration.lowercase().contains(q) ||
                it.meaning.lowercase().contains(q) ||
                it.arabic.contains(searchName.trim()) ||
                it.number.toString() == q
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .royalManuscriptBackground(),
            color = Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RoyalGold)
                    }
                    Text(
                        text = "99 Beautiful Names of Allah",
                        style = MaterialTheme.typography.titleLarge,
                        color = ShimmerGold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchName,
                    onValueChange = { searchName = it },
                    placeholder = { Text("Search 99 Names (transliteration or meaning)...", color = MutedSageText, fontSize = 12.sp, maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RoyalGold) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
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
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredNames, key = { it.number }) { item ->
                        Surface(
                            color = CardEmerald,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DeepGoldMuted.copy(alpha = 0.75f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .gildedCardOverlay(16.dp)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IlluminatedStarMedallion(number = item.number, size = 38.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.transliteration, color = IvoryParchment, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(item.meaning, color = SoftSageText, fontSize = 12.sp)
                                }
                                Text(
                                    text = item.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 24.sp,
                                    color = ShimmerGold
                                )
                                IconButton(onClick = { onPlayText(item.transliteration, item.arabic, "ar") }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Recite Name", tint = RoyalGold)
                                }
                                IconButton(onClick = {
                                    onDismiss()
                                    onAskAi("Explain the spiritual significance and Qur'anic appearances of Allah's Name ${item.transliteration} (${item.arabic}) meaning \"${item.meaning}\".", "Tafsir & Qur'an")
                                }) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "Reflect with AI", tint = ShimmerGold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArticleReaderDialog(
    article: ResearchArticle,
    onAskAi: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .royalManuscriptBackground(),
            color = Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RoyalGold)
                    }
                    Text(article.category, color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ShimmerGold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = CardEmerald,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DeepGoldMuted),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = article.urduSummary,
                        fontFamily = UrduFontFamily,
                        fontSize = 16.sp,
                        lineHeight = 28.sp,
                        color = LuminousGold,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .gildedCardOverlay(14.dp)
                            .padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = article.body,
                    color = IvoryParchment,
                    fontSize = 15.sp,
                    lineHeight = 24.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("Primary Academic Citations", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                article.citations.forEach { cite ->
                    Text("• $cite", color = SoftSageText, fontSize = 12.sp, modifier = Modifier.padding(vertical = 2.dp))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onDismiss()
                        onAskAi("Deepen my historical & scholarly analysis on: ${article.title}", "History & Seerah")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Explore Further with AI Scholar", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun BattlefieldTacticalDialog(
    site: BattleSite,
    onAskAi: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var selectedMarker by remember(site.id) { mutableStateOf(site.markers.firstOrNull()) }
    var battlePhase by remember(site.id) { mutableIntStateOf(0) } // 0=Deployment, 1=Engagement, 2=Resolution

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .royalManuscriptBackground(),
            color = Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RoyalGold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(site.name, style = MaterialTheme.typography.titleLarge, color = ShimmerGold)
                        Text("${site.year} · ${site.place}", color = AntiqueBrass, fontSize = 12.sp)
                    }
                    Text(site.arabic, fontFamily = AmiriFontFamily, fontSize = 20.sp, color = RoyalGold)
                }

                // Multi-Phase Simulator Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("1. Deployment", "2. Engagement", "3. Outcome").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = battlePhase == idx,
                            onClick = { battlePhase = idx },
                            label = { Text(label, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalGold,
                                selectedLabelColor = MidnightEmerald,
                                containerColor = CardEmerald,
                                labelColor = SoftSageText
                            )
                        )
                    }
                }

                // Interactive Tactical Terrain Canvas with Topographic Relief, Compass Rose & Maneuver Vectors
                Surface(
                    color = DeepSanctuary,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, RoyalGold)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(265.dp)
                    ) {
                        val widthPx = maxWidth
                        val heightPx = maxHeight

                        val shiftedMarkers = remember(site.markers, battlePhase) {
                            site.markers.map { m ->
                                val dx = when (battlePhase) {
                                    1 -> if (m.isAllied) 0.06f else -0.08f
                                    2 -> if (m.isAllied) 0.10f else 0.08f
                                    else -> 0f
                                }
                                val dy = when (battlePhase) {
                                    1 -> if (m.isAllied) 0.04f else -0.05f
                                    2 -> if (m.isAllied) -0.04f else 0.06f
                                    else -> 0f
                                }
                                m.copy(
                                    xFraction = (m.xFraction + dx).coerceIn(0.12f, 0.88f),
                                    yFraction = (m.yFraction + dy).coerceIn(0.15f, 0.85f)
                                )
                            }
                        }

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Topographic elevation radial gradient
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(VelvetEmerald.copy(alpha = 0.45f), MidnightEmerald),
                                    center = Offset(size.width * 0.45f, size.height * 0.5f),
                                    radius = size.width * 0.72f
                                )
                            )
                            val gridCols = 8
                            val gridRows = 5
                            for (c in 1 until gridCols) {
                                val x = size.width * c / gridCols
                                drawLine(BorderEmerald.copy(alpha = 0.42f), Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                            }
                            for (r in 1 until gridRows) {
                                val y = size.height * r / gridRows
                                drawLine(BorderEmerald.copy(alpha = 0.42f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                            }
                            // Contoured ridge elevation bands
                            for (i in 1..4) {
                                drawOval(
                                    color = DeepGoldMuted.copy(alpha = 0.28f),
                                    topLeft = Offset(size.width * (0.1f * i), size.height * (0.08f * i)),
                                    size = androidx.compose.ui.geometry.Size(size.width * (0.8f - 0.12f * i), size.height * (0.7f - 0.1f * i)),
                                    style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            // Directional Cartographic Compass Rose in top-right corner
                            val roseCenter = Offset(size.width - 26.dp.toPx(), 26.dp.toPx())
                            drawCircle(color = MidnightEmerald.copy(alpha = 0.75f), radius = 16.dp.toPx(), center = roseCenter)
                            drawCircle(color = RoyalGold.copy(alpha = 0.7f), radius = 16.dp.toPx(), center = roseCenter, style = Stroke(1.dp.toPx()))
                            drawEightPointStarOutline(center = roseCenter, radius = 9.dp.toPx(), color = ShimmerGold, strokeWidth = 1.dp.toPx())

                            // Force maneuver paths with midpoint pulse markers
                            if (shiftedMarkers.size >= 2) {
                                val pts = shiftedMarkers.map { Offset(it.xFraction * size.width, it.yFraction * size.height) }
                                for (i in 0 until pts.lastIndex) {
                                    drawLine(
                                        color = RoyalGold.copy(alpha = 0.65f),
                                        start = pts[i],
                                        end = pts[i + 1],
                                        strokeWidth = 2.2.dp.toPx()
                                    )
                                    val mid = Offset((pts[i].x + pts[i + 1].x) / 2f, (pts[i].y + pts[i + 1].y) / 2f)
                                    drawCircle(color = ShimmerGold.copy(alpha = 0.75f), radius = 3.dp.toPx(), center = mid)
                                }
                            }
                        }

                        shiftedMarkers.forEach { marker ->
                            val isSelected = selectedMarker?.label == marker.label
                            val pinColor = if (marker.isAllied) RoyalGold else CrimsonAlert
                            Surface(
                                modifier = Modifier
                                    .offset(
                                        x = (widthPx * marker.xFraction) - 24.dp,
                                        y = (heightPx * marker.yFraction) - 24.dp
                                    )
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedMarker = marker },
                                color = if (isSelected) pinColor else MidnightEmerald,
                                shape = CircleShape,
                                border = BorderStroke(2.dp, pinColor)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = marker.label.take(14),
                                        color = if (isSelected) MidnightEmerald else IvoryParchment,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                site.phaseNotes.getOrNull(battlePhase)?.let { phaseNote ->
                    Surface(
                        color = CardEmerald,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DeepGoldMuted),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = phaseNote,
                            color = LuminousGold,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier
                                .gildedCardOverlay(14.dp)
                                .padding(12.dp)
                        )
                    }
                }

                selectedMarker?.let { m ->
                    Surface(
                        color = ElevatedEmerald,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (m.isAllied) RoyalGold else CrimsonAlert),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${m.label} (${if (m.isAllied) "Muslim / Prophetic / Ahl al-Bayt Position" else "Opposing Force"})",
                                color = LuminousGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(m.role, color = IvoryParchment, fontSize = 12.sp)
                        }
                    }
                }

                BattleDetailRow("Terrain", site.terrain)
                BattleDetailRow("Commanders", site.commanders)
                BattleDetailRow("Forces", "Muslim: ${site.muslimStrength} | Opposing: ${site.opponentStrength}")
                BattleDetailRow("Strategic Analysis", site.strategicAnalysis)
                BattleDetailRow("Historical Outcome", site.outcome)
                BattleDetailRow("Civilizational Lesson", site.lesson)
                Button(
                    onClick = {
                        onDismiss()
                        onAskAi("Provide a chronological classical chronicle analysis of ${site.name} (${site.year}) citing Al-Tabari, Ibn Hisham, and Al-Irshad.", "History & Seerah")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Analyze ${site.name} with AI Historian", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Text("Source: ${site.sourceNote}", color = AntiqueBrass, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun BattleDetailRow(title: String, body: String) {
    Surface(
        color = CardEmerald,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderEmerald),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(3.dp))
            Text(body, color = IvoryParchment, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}
