package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DhikrPreset
import com.example.data.UserPreferences
import com.example.domain.HijriDateInfo
import com.example.domain.PrayerAndHijriCalculator
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DigitalTasbihDialog(
    preferences: UserPreferences,
    presets: List<DhikrPreset>,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectPreset: (DhikrPreset) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        DigitalTasbihContent(
            preferences = preferences,
            presets = presets,
            onIncrement = onIncrement,
            onReset = onReset,
            onSelectPreset = onSelectPreset,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun DigitalTasbihContent(
    preferences: UserPreferences,
    presets: List<DhikrPreset>,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectPreset: (DhikrPreset) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val activePreset = remember(presets, preferences.tasbihActiveId) {
        presets.find { it.id == preferences.tasbihActiveId } ?: presets.first()
    }
    val progress by animateFloatAsState(
        targetValue = (preferences.tasbihCount.toFloat() / preferences.tasbihTarget.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(220),
        label = "tasbih_ring"
    )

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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RoyalGold)
                }
                Text(
                    text = "Digital Tasbih & Adhkar",
                    style = MaterialTheme.typography.titleLarge,
                    color = ShimmerGold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onReset, modifier = Modifier.testTag("tasbih_reset_button")) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset Counter", tint = AntiqueBrass)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Preset Selector Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { preset ->
                    val sel = preset.id == activePreset.id
                    FilterChip(
                        selected = sel,
                        onClick = { onSelectPreset(preset) },
                        label = { Text("${preset.transliteration} (${preset.defaultTarget})", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold,
                            selectedLabelColor = MidnightEmerald,
                            containerColor = CardEmerald,
                            labelColor = SoftSageText
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                color = CardEmerald,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.2.dp, DeepGoldMuted),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(listOf(ElevatedEmerald.copy(alpha = 0.55f), CardEmerald, DeepSanctuary))
                        )
                        .mihrabArchWatermark(alpha = 0.14f)
                        .gildedCardOverlay(20.dp)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = activePreset.arabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        color = ShimmerGold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(activePreset.transliteration, color = IvoryParchment, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(activePreset.meaning, color = SoftSageText, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val phaseText = when {
                progress >= 1f -> "✦ Cycle Complete · Barakallahu Fik"
                progress >= 0.66f -> "Final Third · Heartfelt Steadfastness"
                progress >= 0.33f -> "Second Third · Steadfast Presence"
                else -> "Opening Devotion · Remember Allah"
            }
            Surface(
                color = DeepSanctuary,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f))
            ) {
                Text(
                    text = phaseText,
                    color = LuminousGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Radial Haptic Tap Ring with 33 Illuminated Misbaha Beads
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .testTag("tasbih_tap_ring")
                    .clickable {
                        haptic.performHapticFeedback(
                            if (preferences.tasbihCount + 1 >= preferences.tasbihTarget) {
                                HapticFeedbackType.LongPress
                            } else {
                                HapticFeedbackType.TextHandleMove
                            }
                        )
                        onIncrement()
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerGlowRadius = size.minDimension * 0.50f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(RoyalGold.copy(alpha = 0.18f), EmeraldGlow.copy(alpha = 0.09f), Color.Transparent)
                        ),
                        radius = centerGlowRadius
                    )

                    drawCelestialMandala(
                        radius = size.minDimension * 0.49f,
                        color = RoyalGold.copy(alpha = 0.13f)
                    )

                    // Outer 33 amber Misbaha bead tick ring
                    val beadRingRadius = size.minDimension * 0.46f
                    val totalBeads = 33
                    val litBeads = (progress * totalBeads).toInt()
                    for (i in 0 until totalBeads) {
                        val angleRad = (-90.0 + i * (360.0 / totalBeads)) * PI / 180.0
                        val bx = center.x + (beadRingRadius * cos(angleRad)).toFloat()
                        val by = center.y + (beadRingRadius * sin(angleRad)).toFloat()
                        val isLit = i < litBeads
                        drawCircle(
                            color = if (isLit) ShimmerGold else BorderEmerald,
                            radius = if (isLit) 3.4.dp.toPx() else 2.2.dp.toPx(),
                            center = Offset(bx, by)
                        )
                    }

                    val inset = 22.dp.toPx()
                    val stroke = 13.dp.toPx()
                    val diameter = size.minDimension - inset * 2f
                    val topLeft = Offset(inset, inset)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(VelvetEmerald.copy(alpha = 0.52f), DeepSanctuary.copy(alpha = 0.94f))
                        ),
                        radius = diameter * 0.46f
                    )
                    drawArc(
                        color = DeepSanctuary,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = BorderEmerald,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(AntiqueBrass, RoyalGold, ShimmerGold, RoyalGold)),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${preferences.tasbihCount}",
                        color = ShimmerGold,
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "of ${preferences.tasbihTarget} · Tap anywhere",
                        color = AntiqueBrass,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            RoyalOrnamentDivider(modifier = Modifier.padding(bottom = 12.dp))

            Surface(
                color = CardEmerald,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, DeepGoldMuted),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .gildedCardOverlay(16.dp)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Lifetime Dhikr Count", color = SoftSageText, fontSize = 13.sp)
                        Text(
                            text = "Completed Cycles: ${preferences.dhikrSessionCycles}",
                            color = AntiqueBrass,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = "${preferences.tasbihLifetimeTotal}",
                        color = ShimmerGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SacredCalendarAndLunarDialog(
    hijriDate: HijriDateInfo,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val illumination = remember(hijriDate.day) {
        PrayerAndHijriCalculator.getLunarIlluminationFraction(hijriDate.day)
    }
    val phaseLabel = remember(hijriDate.day) {
        PrayerAndHijriCalculator.getLunarPhaseLabel(hijriDate.day)
    }
    val sacredDates = remember(hijriDate) {
        PrayerAndHijriCalculator.getUpcomingSacredDates(hijriDate)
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
                        text = "Lunar Phase & Sacred Calendar",
                        style = MaterialTheme.typography.titleLarge,
                        color = ShimmerGold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = CardEmerald,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, DeepGoldMuted),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .gildedCardOverlay(18.dp)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Canvas(modifier = Modifier.size(64.dp)) {
                            val r = size.minDimension / 2f
                            drawCircle(color = MidnightEmerald, radius = r)
                            drawCircle(color = RoyalGold, radius = r, style = Stroke(width = 2.dp.toPx()))
                            drawCircle(
                                color = LuminousGold.copy(alpha = 0.25f + 0.75f * illumination),
                                radius = r * 0.86f
                            )
                            val shadowOffsetX = if (hijriDate.day <= 15) -r * (1f - illumination) * 1.4f else r * (1f - illumination) * 1.4f
                            if (illumination < 0.94f) {
                                drawCircle(
                                    color = MidnightEmerald,
                                    radius = r * 0.84f,
                                    center = Offset(center.x + shadowOffsetX, center.y)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(hijriDate.formatDisplay(), color = LuminousGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(hijriDate.formatArabic(), fontFamily = AmiriFontFamily, color = RoyalGold, fontSize = 18.sp)
                            Text("$phaseLabel · ${(illumination * 100).toInt()}% Illuminated", color = SoftSageText, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Upcoming Sacred Islamic Milestones", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sacredDates, key = { it.title }) { event ->
                        Surface(
                            color = CardEmerald,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BorderEmerald),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(event.title, color = IvoryParchment, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(event.arabicTitle, fontFamily = AmiriFontFamily, color = RoyalGold, fontSize = 16.sp)
                                    Text(event.significance, color = SoftSageText, fontSize = 12.sp, lineHeight = 17.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Surface(
                                    color = DeepSanctuary,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, DeepGoldMuted)
                                ) {
                                    Text(
                                        text = if (event.daysUntil == 0) "Today" else "${event.daysUntil}d",
                                        color = LuminousGold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
