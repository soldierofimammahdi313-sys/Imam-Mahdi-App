package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Draws an atmospheric Midnight Emerald sanctuary backdrop with a celestial golden halo
 * and an Islamic 8-pointed Rub el-Hizb geometric Girih lattice watermark.
 */
fun Modifier.royalManuscriptBackground(): Modifier = this.drawBehind {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(MidnightEmerald, ObsidianSanctuary, MidnightEmerald)
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                RoyalGold.copy(alpha = 0.095f),
                EmeraldGlow.copy(alpha = 0.045f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.5f, size.height * 0.06f),
            radius = size.width * 0.98f
        ),
        center = Offset(size.width * 0.5f, size.height * 0.06f),
        radius = size.width * 0.98f
    )

    val cell = 92.dp.toPx()
    val strokeColor = RoyalGold.copy(alpha = 0.048f)
    val cols = (size.width / cell).toInt() + 2
    val rows = (size.height / cell).toInt() + 2
    for (r in 0..rows) {
        for (c in 0..cols) {
            val cx = c * cell + (if (r % 2 == 1) cell * 0.5f else 0f)
            val cy = r * cell
            drawEightPointStarOutline(
                center = Offset(cx, cy),
                radius = cell * 0.34f,
                color = strokeColor,
                strokeWidth = 0.9.dp.toPx()
            )
            drawCircle(
                color = RoyalGold.copy(alpha = 0.028f),
                radius = cell * 0.14f,
                center = Offset(cx, cy),
                style = Stroke(width = 0.7.dp.toPx())
            )
        }
    }
}

/**
 * Adds top metallic shimmer, recessed double brass framing, and engraved corner filigree brackets
 * reminiscent of Ottoman & Safavid illuminated manuscripts.
 */
fun Modifier.gildedCardOverlay(cornerRadius: Dp = 18.dp): Modifier = this.drawBehind {
    val rPx = cornerRadius.toPx()
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                LuminousGold.copy(alpha = 0.12f),
                EmeraldGlow.copy(alpha = 0.05f),
                Color.Transparent
            )
        ),
        cornerRadius = CornerRadius(rPx, rPx)
    )
    val inset = 4.5.dp.toPx()
    drawRoundRect(
        color = RoyalGold.copy(alpha = 0.18f),
        topLeft = Offset(inset, inset),
        size = Size((size.width - inset * 2f).coerceAtLeast(1f), (size.height - inset * 2f).coerceAtLeast(1f)),
        cornerRadius = CornerRadius((rPx - inset).coerceAtLeast(4f), (rPx - inset).coerceAtLeast(4f)),
        style = Stroke(width = 0.75.dp.toPx())
    )

    // Illuminated manuscript corner filigree dots & L-brackets (scaled safely for compact cards)
    val arm = (size.height * 0.18f).coerceIn(5.dp.toPx(), 12.dp.toPx())
    val cornerInset = (size.height * 0.12f).coerceIn(5.dp.toPx(), 8.dp.toPx())
    val cornerGold = LuminousGold.copy(alpha = 0.42f)
    val sw = 1.1.dp.toPx()

    // Top-left bracket
    drawLine(cornerGold, Offset(cornerInset, cornerInset + arm), Offset(cornerInset, cornerInset), strokeWidth = sw, cap = StrokeCap.Round)
    drawLine(cornerGold, Offset(cornerInset, cornerInset), Offset(cornerInset + arm, cornerInset), strokeWidth = sw, cap = StrokeCap.Round)
    drawCircle(cornerGold, radius = 1.5.dp.toPx(), center = Offset(cornerInset + 3.dp.toPx(), cornerInset + 3.dp.toPx()))

    // Top-right bracket
    drawLine(cornerGold, Offset(size.width - cornerInset - arm, cornerInset), Offset(size.width - cornerInset, cornerInset), strokeWidth = sw, cap = StrokeCap.Round)
    drawLine(cornerGold, Offset(size.width - cornerInset, cornerInset), Offset(size.width - cornerInset, cornerInset + arm), strokeWidth = sw, cap = StrokeCap.Round)
    drawCircle(cornerGold, radius = 1.5.dp.toPx(), center = Offset(size.width - cornerInset - 3.dp.toPx(), cornerInset + 3.dp.toPx()))

    // Bottom-left bracket
    drawLine(cornerGold, Offset(cornerInset, size.height - cornerInset - arm), Offset(cornerInset, size.height - cornerInset), strokeWidth = sw, cap = StrokeCap.Round)
    drawLine(cornerGold, Offset(cornerInset, size.height - cornerInset), Offset(cornerInset + arm, size.height - cornerInset), strokeWidth = sw, cap = StrokeCap.Round)

    // Bottom-right bracket
    drawLine(cornerGold, Offset(size.width - cornerInset - arm, size.height - cornerInset), Offset(size.width - cornerInset, size.height - cornerInset), strokeWidth = sw, cap = StrokeCap.Round)
    drawLine(cornerGold, Offset(size.width - cornerInset, size.height - cornerInset - arm), Offset(size.width - cornerInset, size.height - cornerInset), strokeWidth = sw, cap = StrokeCap.Round)
}

/**
 * Draws a subtle pointed Islamic Mihrab arch outline along the upper portion of a featured container.
 */
fun Modifier.mihrabArchWatermark(alpha: Float = 0.14f): Modifier = this.drawBehind {
    val archWidth = size.width * 0.74f
    val left = (size.width - archWidth) / 2f
    val right = left + archWidth
    val apexY = 10.dp.toPx()
    val shoulderY = (size.height * 0.36f).coerceAtMost(78.dp.toPx())
    val bottomY = size.height - 10.dp.toPx()

    val archPath = Path().apply {
        moveTo(left, bottomY)
        lineTo(left, shoulderY)
        quadraticTo(left + archWidth * 0.12f, apexY + 12.dp.toPx(), size.width * 0.5f, apexY)
        quadraticTo(right - archWidth * 0.12f, apexY + 12.dp.toPx(), right, shoulderY)
        lineTo(right, bottomY)
    }
    drawPath(
        path = archPath,
        color = RoyalGold.copy(alpha = alpha),
        style = Stroke(width = 1.dp.toPx())
    )
    drawCircle(
        color = LuminousGold.copy(alpha = alpha * 1.4f),
        radius = 2.5.dp.toPx(),
        center = Offset(size.width * 0.5f, apexY)
    )
}

fun DrawScope.drawEightPointStarOutline(
    center: Offset,
    radius: Float,
    color: Color,
    strokeWidth: Float,
    fillColor: Color? = null
) {
    val side = radius * 1.38f
    val topLeft = Offset(center.x - side / 2f, center.y - side / 2f)
    val rectSize = Size(side, side)
    if (fillColor != null) {
        drawRect(color = fillColor, topLeft = topLeft, size = rectSize)
        rotate(degrees = 45f, pivot = center) {
            drawRect(color = fillColor, topLeft = topLeft, size = rectSize)
        }
    }
    drawRect(color = color, topLeft = topLeft, size = rectSize, style = Stroke(width = strokeWidth))
    rotate(degrees = 45f, pivot = center) {
        drawRect(color = color, topLeft = topLeft, size = rectSize, style = Stroke(width = strokeWidth))
    }
}

/**
 * Illuminated Islamic 8-pointed Rub el-Hizb medallion badge for Surah numbers & pillars.
 */
@Composable
fun IlluminatedStarMedallion(
    number: Int,
    size: Dp = 44.dp,
    highlighted: Boolean = false
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = min(this.size.width, this.size.height) * 0.42f
            drawEightPointStarOutline(
                center = center,
                radius = r,
                color = if (highlighted) ShimmerGold else RoyalGold.copy(alpha = 0.88f),
                strokeWidth = if (highlighted) 1.6.dp.toPx() else 1.15.dp.toPx(),
                fillColor = if (highlighted) ElevatedEmerald else DeepSanctuary
            )
            drawCircle(
                color = RoyalGold.copy(alpha = 0.42f),
                radius = r * 0.68f,
                style = Stroke(width = 0.85.dp.toPx())
            )
        }
        Text(
            text = number.toString(),
            color = if (highlighted) ShimmerGold else LuminousGold,
            fontWeight = FontWeight.Bold,
            fontSize = if (number >= 100) 11.sp else 12.sp
        )
    }
}

/**
 * Compact astronomical astrolabe rosette seal used for AI Scholar & Observatory headers.
 */
@Composable
fun AstrolabeObservatorySeal(modifier: Modifier = Modifier, size: Dp = 42.dp) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension * 0.44f
        drawCircle(
            brush = Brush.radialGradient(listOf(RoyalGold.copy(alpha = 0.25f), Color.Transparent)),
            radius = r * 1.15f
        )
        drawCircle(color = RoyalGold.copy(alpha = 0.8f), radius = r, style = Stroke(width = 1.2.dp.toPx()))
        drawCircle(
            color = AntiqueBrass.copy(alpha = 0.6f),
            radius = r * 0.72f,
            style = Stroke(width = 0.9.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)))
        )
        drawEightPointStarOutline(
            center = center,
            radius = r * 0.45f,
            color = ShimmerGold,
            strokeWidth = 1.dp.toPx()
        )
    }
}

/**
 * Tapering gilded hairline divider with a centered Islamic 8-pointed star seal.
 */
@Composable
fun RoyalOrnamentDivider(
    modifier: Modifier = Modifier,
    title: String? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, RoyalGold.copy(alpha = 0.7f))
                        )
                    )
            )
            Canvas(
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .size(16.dp)
            ) {
                drawEightPointStarOutline(
                    center = center,
                    radius = this.size.minDimension * 0.42f,
                    color = LuminousGold,
                    strokeWidth = 1.1.dp.toPx(),
                    fillColor = DeepSanctuary
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(RoyalGold.copy(alpha = 0.7f), Color.Transparent)
                        )
                    )
            )
        }
        if (!title.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                color = AntiqueBrass,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Illuminated Mushaf Sarlawh (opening headpiece) with Mihrab arch framing and Bismillah calligraphy.
 */
@Composable
fun BismillahSarlawhBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CardEmerald,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, DeepGoldMuted)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(VelvetEmerald.copy(alpha = 0.78f), CardEmerald, DeepSanctuary)
                    )
                )
                .mihrabArchWatermark(alpha = 0.16f)
                .gildedCardOverlay(20.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    fontFamily = AmiriFontFamily,
                    fontSize = 27.sp,
                    color = ShimmerGold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "In the Name of Allah, the Most Compassionate, the Most Merciful",
                    color = AntiqueBrass,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Draws a subtle geometric mandala rosette used behind Tasbih or Observatory centerpieces.
 */
fun DrawScope.drawCelestialMandala(radius: Float, color: Color) {
    val petals = 12
    for (i in 0 until petals) {
        val rad = (i * (360.0 / petals)) * PI / 180.0
        val px = center.x + (radius * 0.52f * cos(rad)).toFloat()
        val py = center.y + (radius * 0.52f * sin(rad)).toFloat()
        drawCircle(
            color = color,
            radius = radius * 0.42f,
            center = Offset(px, py),
            style = Stroke(width = 0.7.dp.toPx())
        )
    }
}

/**
 * Formats Western digits into ornamental Arabic-Indic digits with clean classical diamond marker.
 */
fun formatMushafAyahRosette(number: Int): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    val converted = number.toString().map { ch ->
        if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
    }.joinToString("")
    return "۞ $converted"
}

/**
 * Unified gold-rimmed medallion displaying the Imam Mahdi Civilizition sanctuary emblem.
 */
@Composable
fun SanctuaryBrandSeal(
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    val pad = (size * 0.06f).coerceAtLeast(2.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFF6F0E2))
            .border(
                width = if (size >= 64.dp) 2.dp else 1.4.dp,
                brush = Brush.linearGradient(listOf(ShimmerGold, RoyalGold, AntiqueBrass)),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_sanctuary_logo),
            contentDescription = "Imam Mahdi Civilizition Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
        )
    }
}
