package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.domain.HijriDateInfo
import com.example.domain.PrayerAndHijriCalculator
import com.example.ui.theme.*

@Composable
fun RoyalHeaderAndAlmanac(
    preferences: UserPreferences,
    hijriDate: HijriDateInfo,
    labels: LocalizedLabels,
    onOpenSearch: () -> Unit,
    onToggleOffline: () -> Unit,
    onUpdateHijriOffset: (Int) -> Unit,
    onUpdateLanguage: (String) -> Unit,
    onUpdateFiqh: (FiqhPrayerRule) -> Unit,
    onUpdateCity: (Int) -> Unit,
    onReopenOnboarding: () -> Unit,
    onOpenSettings: () -> Unit = {}
) {
    var showQuickSwitcher by remember { mutableStateOf(false) }
    var showHijriAdjuster by remember { mutableStateOf(false) }

    val activeLang = remember(preferences.languageCode) {
        SanctuaryLocalization.getLanguage(preferences.languageCode)
    }

    Surface(
        color = DeepSanctuary,
        tonalElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(MidnightEmerald, DeepSanctuary)
                        )
                    )
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                // Top Row: Emblem + Brand + Offline, Search & Settings icons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(10.dp, CircleShape, ambientColor = RoyalGold, spotColor = RoyalGold)
                            .clip(CircleShape)
                            .background(Color(0xFFF6F0E2))
                            .border(1.5.dp, Brush.linearGradient(listOf(ShimmerGold, RoyalGold, AntiqueBrass)), CircleShape)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sanctuary_logo),
                            contentDescription = "Imam Mahdi Civilizition Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Imam Mahdi Civilizition",
                            style = MaterialTheme.typography.titleMedium,
                            color = ShimmerGold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "The World First Muslim United Civilizition.",
                            color = AntiqueBrass,
                            fontSize = 8.8.sp,
                            letterSpacing = (-0.15).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onToggleOffline,
                        modifier = Modifier.testTag("offline_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (preferences.offlineModeActive) Icons.Default.CloudOff else Icons.Default.CloudDone,
                            contentDescription = "Toggle Offline Mode",
                            tint = if (preferences.offlineModeActive) LuminousGold else SoftSageText
                        )
                    }

                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("universal_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Universal Search",
                            tint = LuminousGold
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Sanctuary Settings",
                            tint = AntiqueBrass
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Second Row: Hijri Date Pill + Active Language & Fiqh Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable { showHijriAdjuster = true }
                            .testTag("hijri_date_pill"),
                        color = CardEmerald.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderEmerald)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.NightsStay,
                                contentDescription = "Hijri Calendar",
                                tint = LuminousGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = hijriDate.formatDisplay(),
                                color = IvoryParchment,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (preferences.hijriOffsetDays != 0) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "(${if (preferences.hijriOffsetDays > 0) "+${preferences.hijriOffsetDays}" else preferences.hijriOffsetDays}d)",
                                    color = RoyalGold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable { showQuickSwitcher = true }
                            .testTag("lang_fiqh_pill"),
                        color = ElevatedEmerald.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DeepGoldMuted)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${activeLang.nativeName} · ${preferences.fiqhRule.titleUr}",
                                color = LuminousGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Quick Switcher",
                                tint = LuminousGold,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.2.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                RoyalGold.copy(alpha = 0.65f),
                                LuminousGold,
                                RoyalGold.copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }

    if (showHijriAdjuster) {
        AlertDialog(
            onDismissRequest = { showHijriAdjuster = false },
            containerColor = DeepSanctuary,
            titleContentColor = LuminousGold,
            textContentColor = IvoryParchment,
            title = { Text("Regional Moon Sighting Offset") },
            text = {
                Column {
                    Text(
                        text = "${hijriDate.formatDisplay()}  ·  ${hijriDate.formatArabic()}",
                        color = RoyalGold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Adjust crescent sighting offset (-2 to +2 days) to synchronize with your local Ru'yat al-Hilal horizon.",
                        color = SoftSageText,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (-2..2).forEach { offset ->
                            val selected = preferences.hijriOffsetDays == offset
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clickable { onUpdateHijriOffset(offset) },
                                color = if (selected) RoyalGold else CardEmerald,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (selected) RoyalGold else BorderEmerald)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (offset > 0) "+$offset" else "$offset",
                                        color = if (selected) MidnightEmerald else IvoryParchment,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHijriAdjuster = false }) {
                    Text("Done", color = RoyalGold)
                }
            }
        )
    }

    if (showQuickSwitcher) {
        QuickSwitcherDialog(
            preferences = preferences,
            onDismiss = { showQuickSwitcher = false },
            onSelectLanguage = onUpdateLanguage,
            onSelectFiqh = onUpdateFiqh,
            onSelectCity = onUpdateCity,
            onReopenOnboarding = {
                showQuickSwitcher = false
                onReopenOnboarding()
            }
        )
    }
}

@Composable
fun OfflineModeFloatingBanner(visible: Boolean, text: String) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 5.dp)
        ) {
            Surface(
                color = CardEmerald,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.65f)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(DeepSanctuary, ElevatedEmerald.copy(alpha = 0.85f), DeepSanctuary)
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Offline Mode",
                        tint = ShimmerGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = text,
                        color = LuminousGold,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickSwitcherDialog(
    preferences: UserPreferences,
    onDismiss: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectFiqh: (FiqhPrayerRule) -> Unit,
    onSelectCity: (Int) -> Unit,
    onReopenOnboarding: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSanctuary,
        titleContentColor = LuminousGold,
        title = { Text("Sanctuary Quick Switcher") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("Primary Language", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SanctuaryLocalization.MAJOR_LANGUAGES.take(4).forEach { lang ->
                            val sel = preferences.languageCode == lang.code
                            FilterChip(
                                selected = sel,
                                onClick = { onSelectLanguage(lang.code) },
                                label = { Text(lang.nativeName, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalGold,
                                    selectedLabelColor = MidnightEmerald
                                )
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SanctuaryLocalization.MAJOR_LANGUAGES.drop(4).forEach { lang ->
                            val sel = preferences.languageCode == lang.code
                            FilterChip(
                                selected = sel,
                                onClick = { onSelectLanguage(lang.code) },
                                label = { Text(lang.nativeName, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalGold,
                                    selectedLabelColor = MidnightEmerald
                                )
                            )
                        }
                    }
                }

                item {
                    HorizontalDivider(color = BorderEmerald)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Prayer Fiqh Rule", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                items(FiqhPrayerRule.entries) { rule ->
                    val sel = preferences.fiqhRule == rule
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectFiqh(rule) },
                        color = if (sel) ElevatedEmerald else CardEmerald,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (sel) RoyalGold else BorderEmerald)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${rule.titleUr} · ${rule.titleEn}", color = IvoryParchment, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(rule.formulaBadge, color = SoftSageText, fontSize = 11.sp)
                            }
                            if (sel) Icon(Icons.Default.Check, contentDescription = "Selected", tint = RoyalGold)
                        }
                    }
                }

                item {
                    HorizontalDivider(color = BorderEmerald)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Prayer Location", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                items(PrayerAndHijriCalculator.CITY_PRESETS.indices.toList()) { idx ->
                    val city = PrayerAndHijriCalculator.CITY_PRESETS[idx]
                    val sel = preferences.cityIndex == idx
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectCity(idx) },
                        color = if (sel) ElevatedEmerald else CardEmerald,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (sel) RoyalGold else BorderEmerald)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${city.name}, ${city.country}",
                                color = if (sel) LuminousGold else IvoryParchment,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (sel) Icon(Icons.Default.LocationOn, contentDescription = "Active City", tint = RoyalGold, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = onReopenOnboarding,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, RoyalGold)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Launch Royal Setup Wizard", color = RoyalGold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = RoyalGold)
            }
        }
    )
}
