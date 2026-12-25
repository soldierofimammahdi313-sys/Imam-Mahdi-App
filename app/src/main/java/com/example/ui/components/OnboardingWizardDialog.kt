package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.*
import com.example.ui.theme.*

@Composable
fun OnboardingWizardDialog(
    initialLanguage: String,
    initialFiqh: FiqhPrayerRule,
    initialStorage: StorageMode,
    onComplete: (String, FiqhPrayerRule, StorageMode) -> Unit
) {
    Dialog(
        onDismissRequest = { /* Unskippable first-launch wizard */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        OnboardingWizardContent(
            initialLanguage = initialLanguage,
            initialFiqh = initialFiqh,
            initialStorage = initialStorage,
            onComplete = onComplete
        )
    }
}

@Composable
fun OnboardingWizardContent(
    initialLanguage: String,
    initialFiqh: FiqhPrayerRule,
    initialStorage: StorageMode,
    onComplete: (String, FiqhPrayerRule, StorageMode) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedLanguage by remember { mutableStateOf(initialLanguage) }
    var selectedFiqh by remember { mutableStateOf(initialFiqh) }
    var selectedStorage by remember { mutableStateOf(initialStorage) }
    var showAllLanguages by remember { mutableStateOf(false) }
    var langSearch by remember { mutableStateOf("") }

    val labels = remember(selectedLanguage) { SanctuaryLocalization.labelsFor(selectedLanguage) }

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
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Step Progress Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STEP $step / 4",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalGold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                (1..4).forEach { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (idx <= step) RoyalGold else BorderEmerald)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (step > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF6F0E2))
                            .border(1.2.dp, RoyalGold, CircleShape)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sanctuary_logo),
                            contentDescription = "Imam Mahdi Civilizition Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Imam Mahdi Civilizition",
                        style = MaterialTheme.typography.titleMedium,
                        color = ShimmerGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }

            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                    when (currentStep) {
                        1 -> OnboardingStepWelcome(labels)
                        2 -> OnboardingStepLanguage(
                            selectedCode = selectedLanguage,
                            showAll = showAllLanguages,
                            search = langSearch,
                            onSearchChange = { langSearch = it },
                            onToggleShowAll = { showAllLanguages = !showAllLanguages },
                            onSelect = { selectedLanguage = it }
                        )
                        3 -> OnboardingStepFiqh(
                            selected = selectedFiqh,
                            onSelect = { selectedFiqh = it }
                        )
                        else -> OnboardingStepStorage(
                            selected = selectedStorage,
                            onSelect = { selectedStorage = it }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("onboarding_back_button"),
                        border = BorderStroke(1.dp, BorderEmerald),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftSageText)
                    ) {
                        Text("Back")
                    }
                }
                Button(
                    onClick = {
                        if (step < 4) {
                            step += 1
                        } else {
                            onComplete(selectedLanguage, selectedFiqh, selectedStorage)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("onboarding_next_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalGold,
                        contentColor = MidnightEmerald
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (step < 4) labels.continueAction else labels.enterSanctuary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepWelcome(labels: LocalizedLabels) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            fontFamily = AmiriFontFamily,
            fontSize = 20.sp,
            color = RoyalGold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .size(152.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(RoyalGold.copy(alpha = 0.25f), Color.Transparent)
                        ),
                        radius = size.minDimension * 0.55f
                    )
                    drawCircle(
                        color = RoyalGold.copy(alpha = 0.35f),
                        radius = size.minDimension * 0.48f,
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )
                    )
                    drawCircle(
                        color = RoyalGold.copy(alpha = 0.6f),
                        radius = size.minDimension * 0.43f,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .shadow(24.dp, CircleShape, ambientColor = RoyalGold, spotColor = RoyalGold)
                    .clip(CircleShape)
                    .background(Color(0xFFF6F0E2))
                    .border(2.2.dp, Brush.linearGradient(listOf(ShimmerGold, RoyalGold, AntiqueBrass)), CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sanctuary_logo),
                    contentDescription = "Imam Mahdi Civilizition Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Imam Mahdi Civilizition",
            style = MaterialTheme.typography.headlineMedium,
            color = ShimmerGold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "The World First Muslim United Civilizition.",
            style = MaterialTheme.typography.bodyMedium,
            color = AntiqueBrass,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        RoyalOrnamentDivider()
        Spacer(modifier = Modifier.height(12.dp))

        val pillars = listOf(
            "Noble Qur'an" to "Complete 114 Surahs with Amiri script, Urdu & English translations, word-by-word & recitation.",
            "10 Hadith Compendiums" to "Bukhari, Muslim, Abu Dawud, Tirmidhi, Nasa'i, Ibn Majah, Al-Kafi, Faqih, Tahdhib & Istibsar.",
            "5-School Comparative Fiqh" to "Hanafi, Ja'fari, Shafi'i, Maliki & Hanbali rulings side-by-side with classical citations.",
            "Historical Battlefield Atlas" to "Interactive tactical maps of Badr, Uhud, Khaybar & Karbala grounded in early chronicles.",
            "Free Scholarly AI" to "Unlimited source-grounded research companion without login or daily quotas."
        )

        pillars.forEachIndexed { idx, (title, desc) ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                color = CardEmerald,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, DeepGoldMuted)
            ) {
                Row(
                    modifier = Modifier
                        .gildedCardOverlay(16.dp)
                        .padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IlluminatedStarMedallion(number = idx + 1, size = 38.dp, highlighted = idx == 0)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = LuminousGold, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(desc, color = SoftSageText, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepLanguage(
    selectedCode: String,
    showAll: Boolean,
    search: String,
    onSearchChange: (String) -> Unit,
    onToggleShowAll: () -> Unit,
    onSelect: (String) -> Unit
) {
    val displayed = remember(showAll, search) {
        val base = if (showAll || search.isNotBlank()) {
            SanctuaryLocalization.ALL_160_PLUS_LANGUAGES
        } else {
            SanctuaryLocalization.MAJOR_LANGUAGES
        }
        if (search.isBlank()) base else {
            val q = search.trim().lowercase()
            base.filter {
                it.englishName.lowercase().contains(q) ||
                    it.nativeName.lowercase().contains(q) ||
                    it.code.lowercase().contains(q)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Select Sanctuary Language (160+ Ready)",
            style = MaterialTheme.typography.titleLarge,
            color = LuminousGold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Updates UI labels instantly across the digital civilization.",
            style = MaterialTheme.typography.bodyMedium,
            color = SoftSageText
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = search,
            onValueChange = onSearchChange,
            placeholder = { Text("Search 160+ languages (e.g. Urdu, Arabic, Turkish)...", color = MutedSageText) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search language", tint = RoyalGold) },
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

        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(displayed, key = { it.code }) { lang ->
                val isSelected = lang.code == selectedCode
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(lang.code) }
                        .testTag("lang_card_${lang.code}"),
                    color = if (isSelected) ElevatedEmerald else CardEmerald,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) RoyalGold else BorderEmerald)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = lang.nativeName,
                            color = if (isSelected) LuminousGold else IvoryParchment,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = lang.englishName,
                            color = SoftSageText,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        TextButton(
            onClick = onToggleShowAll,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = if (showAll) "Show 7 Primary Languages" else "Browse All ${SanctuaryLocalization.ALL_160_PLUS_LANGUAGES.size} Languages",
                color = RoyalGold
            )
        }
    }
}

@Composable
private fun OnboardingStepFiqh(
    selected: FiqhPrayerRule,
    onSelect: (FiqhPrayerRule) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Fiqh Jurisprudence & Prayer Rule",
            style = MaterialTheme.typography.titleLarge,
            color = LuminousGold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Configures your Real-Time Prayer Chronometer and juristic calculation formula.",
            style = MaterialTheme.typography.bodyMedium,
            color = SoftSageText
        )
        Spacer(modifier = Modifier.height(14.dp))

        FiqhPrayerRule.entries.forEach { rule ->
            val isSelected = rule == selected
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { onSelect(rule) }
                    .testTag("fiqh_rule_${rule.id}"),
                color = if (isSelected) ElevatedEmerald else CardEmerald,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, if (isSelected) RoyalGold else BorderEmerald)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${rule.titleUr} · ${rule.titleEn}",
                                color = if (isSelected) LuminousGold else IvoryParchment,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = DeepSanctuary,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, DeepGoldMuted)
                            ) {
                                Text(
                                    text = rule.formulaBadge,
                                    color = AntiqueBrass,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = RoyalGold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = rule.description,
                        color = SoftSageText,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepStorage(
    selected: StorageMode,
    onSelect: (StorageMode) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Storage & Download Mode",
            style = MaterialTheme.typography.titleLarge,
            color = LuminousGold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Choose how the Qur'an, Duas, and classical research compendiums are cached locally.",
            style = MaterialTheme.typography.bodyMedium,
            color = SoftSageText
        )
        Spacer(modifier = Modifier.height(14.dp))

        StorageMode.entries.forEachIndexed { idx, mode ->
            val isSelected = mode == selected
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable { onSelect(mode) }
                    .testTag("storage_mode_${mode.id}"),
                color = if (isSelected) ElevatedEmerald else CardEmerald,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, if (isSelected) RoyalGold else BorderEmerald)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = when (idx) {
                            0 -> Icons.Default.Bolt
                            1 -> Icons.Default.DownloadForOffline
                            else -> Icons.AutoMirrored.Filled.MenuBook
                        },
                        contentDescription = mode.title,
                        tint = if (isSelected) RoyalGold else AntiqueBrass,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mode.title,
                            color = if (isSelected) LuminousGold else IvoryParchment,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = mode.subtitle,
                            color = RoyalGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = mode.description,
                            color = SoftSageText,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                    if (isSelected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = RoyalGold)
                    }
                }
            }
        }
    }
}
