package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CityPreset
import com.example.data.FiqhPrayerRule
import com.example.data.LocalizedLabels
import com.example.domain.PrayerSchedule
import com.example.ui.theme.*

@Composable
fun PrayerChronometerCard(
    schedule: PrayerSchedule,
    city: CityPreset,
    fiqhRule: FiqhPrayerRule,
    labels: LocalizedLabels,
    onOpenQibla: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CardEmerald,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.2.dp, DeepGoldMuted)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(VelvetEmerald.copy(alpha = 0.65f), CardEmerald, DeepSanctuary)
                    )
                )
                .drawBehind {
                    // Subtle astronomical astrolabe arcs behind chronometer
                    val arcCenter = Offset(size.width * 0.88f, size.height * 0.15f)
                    listOf(0.42f, 0.66f, 0.90f).forEachIndexed { i, factor ->
                        drawCircle(
                            color = RoyalGold.copy(alpha = 0.08f - i * 0.02f),
                            radius = size.width * factor * 0.55f,
                            center = arcCenter,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
                .gildedCardOverlay(22.dp)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "${city.name} · ${city.country}",
                        color = IvoryParchment,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = MidnightEmerald.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, DeepGoldMuted)
                    ) {
                        Text(
                            text = "${fiqhRule.titleEn} · ${fiqhRule.formulaBadge}",
                            color = LuminousGold,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                FilledTonalButton(
                    onClick = onOpenQibla,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = ElevatedEmerald,
                        contentColor = ShimmerGold
                    ),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Explore, contentDescription = "Qibla Compass", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("${schedule.qiblaBearingDegrees}° Qibla", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Next Prayer Countdown Banner with radiant obsidian-gold trim + live interval progress bar
            Surface(
                color = MidnightEmerald.copy(alpha = 0.8f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(MidnightEmerald.copy(alpha = 0.9f), DeepSanctuary.copy(alpha = 0.75f))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = RoyalGold.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = "Next Prayer",
                                    tint = ShimmerGold,
                                    modifier = Modifier.padding(6.dp).size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${labels.nextPrayerLabel}: ${schedule.nextPrayer.nameEn} (${schedule.nextPrayer.nameAr})",
                                    color = LuminousGold,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Starts at ${schedule.nextPrayer.formattedTime}",
                                    color = SoftSageText,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Text(
                            text = schedule.countdownText,
                            color = ShimmerGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(DeepSanctuary)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(schedule.intervalProgressFraction.coerceIn(0.03f, 1f))
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(AntiqueBrass, RoyalGold, ShimmerGold))
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 6 Prayer Times Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                schedule.prayers.forEach { entry ->
                    val isActive = entry.id == schedule.activePrayerId
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            if (isActive) 1.4.dp else 1.dp,
                            if (isActive) ShimmerGold else BorderEmerald
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isActive) {
                                        Brush.verticalGradient(listOf(ShimmerGold, RoyalGold, AntiqueBrass))
                                    } else {
                                        Brush.verticalGradient(listOf(DeepSanctuary, MidnightEmerald))
                                    }
                                )
                                .padding(vertical = 9.dp, horizontal = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = entry.nameEn,
                                color = if (isActive) MidnightEmerald else SoftSageText,
                                fontSize = 10.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = entry.formattedTime.replace(" AM", "a").replace(" PM", "p"),
                                color = if (isActive) MidnightEmerald else IvoryParchment,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
