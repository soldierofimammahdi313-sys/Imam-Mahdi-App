package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SanctuaryColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = MidnightEmerald,
    primaryContainer = CardEmerald,
    onPrimaryContainer = LuminousGold,
    secondary = AntiqueBrass,
    onSecondary = MidnightEmerald,
    secondaryContainer = ElevatedEmerald,
    onSecondaryContainer = IvoryParchment,
    tertiary = EmeraldGlow,
    onTertiary = IvoryParchment,
    background = MidnightEmerald,
    onBackground = IvoryParchment,
    surface = DeepSanctuary,
    onSurface = IvoryParchment,
    surfaceVariant = CardEmerald,
    onSurfaceVariant = SoftSageText,
    outline = BorderEmerald,
    outlineVariant = DeepGoldMuted,
    error = CrimsonAlert,
    onError = IvoryParchment
)

private val SanctuaryShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun ImamMahdiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SanctuaryColorScheme,
        typography = SanctuaryTypography,
        shapes = SanctuaryShapes,
        content = content
    )
}
