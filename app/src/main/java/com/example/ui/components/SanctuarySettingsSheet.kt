package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.R
import com.example.data.HardwareExecutionProfile
import com.example.data.UserPreferences
import com.example.domain.PrayerAndHijriCalculator
import com.example.ui.theme.*

@Composable
fun SanctuarySettingsDialog(
    preferences: UserPreferences,
    surahsLoadedCount: Int,
    hadithCollectionsCount: Int,
    hardwareProfile: HardwareExecutionProfile = HardwareExecutionProfile(),
    onSetDailyAyahGoal: (Int) -> Unit,
    onBuildExportMarkdown: () -> String,
    onRunAiBenchmark: () -> Unit = {},
    onReopenOnboarding: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        SanctuarySettingsContent(
            preferences = preferences,
            surahsLoadedCount = surahsLoadedCount,
            hadithCollectionsCount = hadithCollectionsCount,
            hardwareProfile = hardwareProfile,
            onSetDailyAyahGoal = onSetDailyAyahGoal,
            onBuildExportMarkdown = onBuildExportMarkdown,
            onRunAiBenchmark = onRunAiBenchmark,
            onReopenOnboarding = onReopenOnboarding,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun SanctuarySettingsContent(
    preferences: UserPreferences,
    surahsLoadedCount: Int,
    hadithCollectionsCount: Int,
    hardwareProfile: HardwareExecutionProfile = HardwareExecutionProfile(),
    onSetDailyAyahGoal: (Int) -> Unit,
    onBuildExportMarkdown: () -> String,
    onRunAiBenchmark: () -> Unit = {},
    onReopenOnboarding: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var showPrivacySection by remember { mutableStateOf(false) }

    // Zero-permission Android Storage Access Framework document exporter (Play Store compliant)
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onBuildExportMarkdown().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                exportStatus = "Scholarly study notes & bookmarks exported successfully."
            }.onFailure { err ->
                exportStatus = "Export failed: ${err.localizedMessage ?: "I/O error"}"
            }
        }
    }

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
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RoyalGold)
                }
                Text(
                    text = "Sanctuary Settings & Privacy",
                    style = MaterialTheme.typography.titleLarge,
                    color = LuminousGold,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // 0. Royal Sanctuary Brand Crest Card
                item {
                    Surface(
                        color = CardEmerald,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.2.dp, DeepGoldMuted),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .gildedCardOverlay(18.dp)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF6F0E2))
                                    .border(2.dp, Brush.linearGradient(listOf(ShimmerGold, RoyalGold, AntiqueBrass)), CircleShape)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_sanctuary_logo),
                                    contentDescription = "Imam Mahdi Civilizition Logo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Imam Mahdi Civilizition",
                                style = MaterialTheme.typography.titleMedium,
                                color = ShimmerGold,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "The World First Muslim United Civilizition.",
                                color = AntiqueBrass,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // 1. Daily Qur'an Khatam Goal
                item {
                    Surface(
                        color = CardEmerald,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderEmerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Daily Qur'an Khatam Goal", color = LuminousGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "Current Goal: ${preferences.dailyAyahGoal} Ayahs / day · Read so far: ${preferences.ayahsReadCount} Ayahs",
                                color = SoftSageText,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(10, 20, 40, 100).forEach { goal ->
                                    FilterChip(
                                        selected = preferences.dailyAyahGoal == goal,
                                        onClick = { onSetDailyAyahGoal(goal) },
                                        label = { Text("$goal/day", fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RoyalGold,
                                            selectedLabelColor = MidnightEmerald
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Scholarly Notes & Bookmarks Export (Zero-Permission SAF)
                item {
                    Surface(
                        color = CardEmerald,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DeepGoldMuted),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Scholar's Desk · Export Study Archive", color = LuminousGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${preferences.bookmarkedAyahKeys.size} Ayahs · ${preferences.ayahNotes.size} Reflections · ${preferences.bookmarkedHadithKeys.size} Hadiths",
                                color = SoftSageText,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { exportLauncher.launch("imam_mahdi_civilizition_notes.md") },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightEmerald),
                                    modifier = Modifier.weight(1f).testTag("export_notes_saf_button")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save .md File", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Imam Mahdi Civilizition Study Archive")
                                            putExtra(Intent.EXTRA_TEXT, onBuildExportMarkdown())
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share Study Archive"))
                                    },
                                    border = BorderStroke(1.dp, RoyalGold),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Share", color = RoyalGold, fontSize = 12.sp)
                                }
                            }
                            exportStatus?.let { msg ->
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(msg, color = LuminousGold, fontSize = 11.sp)
                            }
                        }
                    }
                }

                // 3. On-Device Open-Source AI Engine & Corpus Diagnostics
                item {
                    val activeCity = PrayerAndHijriCalculator.CITY_PRESETS.getOrElse(preferences.cityIndex) {
                        PrayerAndHijriCalculator.CITY_PRESETS[0]
                    }
                    val corpusVectors = hardwareProfile.vectorCorpusCount.takeIf { it > 0 } ?: 6729
                    Surface(
                        color = CardEmerald,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DeepGoldMuted),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_diagnostics_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("On-Device Open-Source AI Engine", color = LuminousGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Surface(
                                    color = DeepSanctuary,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.8.dp, RoyalGold.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "100% OFFLINE",
                                        color = ShimmerGold,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("• Model: TaylorAI/${hardwareProfile.modelName} (${hardwareProfile.modelSizeMb} MB)", color = IvoryParchment, fontSize = 12.sp)
                            Text("• Accelerator: ${hardwareProfile.backend.label} (${hardwareProfile.threadCount} threads · ${hardwareProfile.abi})", color = IvoryParchment, fontSize = 12.sp)
                            Text("• Indexed Vector + FTS4 Passages: $corpusVectors sources", color = SoftSageText, fontSize = 12.sp)
                            Text(
                                text = "• Speed: ONNX ${hardwareProfile.lastInferenceMs} ms · Hybrid RAG ${hardwareProfile.lastRagLatencyMs} ms",
                                color = AntiqueBrass,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("• Bundled Corpora: $surahsLoadedCount/114 Surahs · $hadithCollectionsCount/10 Hadith Books", color = SoftSageText, fontSize = 12.sp)
                            Text("• Prayer Horizon: ${activeCity.name}, ${activeCity.country} (${preferences.fiqhRule.titleEn})", color = SoftSageText, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onRunAiBenchmark,
                                border = BorderStroke(1.dp, RoyalGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("run_ai_benchmark_button")
                            ) {
                                Icon(Icons.Default.Speed, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Run Speed Benchmark", color = RoyalGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 4. Google Play Privacy Policy & Data Safety Disclosure
                item {
                    Surface(
                        color = CardEmerald,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderEmerald),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPrivacySection = !showPrivacySection }
                            .testTag("privacy_policy_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Privacy Policy & Data Safety", color = LuminousGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Icon(
                                    imageVector = if (showPrivacySection) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = RoyalGold
                                )
                            }
                            if (showPrivacySection) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = """
                                    Imam Mahdi Civilizition respects your privacy and complies with Google Play Developer Program policies:
                                    • No Account or Ads: Requires zero sign-in, serves zero ads, and never sells or shares personal data with third-party data brokers.
                                    • On-Device Persistence: Language, Fiqh prayer rule, Tasbih dhikr counts, bookmarks, and personal Ayah notes are stored locally on your device using Android DataStore.
                                    • Minimal Permissions: Never requests broad external storage, contacts, call logs, or background location. Exports use Android's zero-permission Storage Access Framework.
                                    • 100% Offline Open-Source AI: Al-Muhaqqiq al-Dhaki runs completely on-device using bundled quantized ONNX neural weights and local SQLite FTS4 retrieval with zero internet calls or cloud prompt transmission.
                                    """.trimIndent(),
                                    color = SoftSageText,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }

                // 5. Reopen Setup & Version Info
                item {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onReopenOnboarding()
                        },
                        border = BorderStroke(1.dp, RoyalGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Re-run Royal Setup Wizard", color = RoyalGold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Imam Mahdi Civilizition · v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) · imammahdicivilizition.com",
                        color = MutedSageText,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
