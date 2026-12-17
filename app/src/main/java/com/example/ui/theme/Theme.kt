package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class GoldSemanticColors(
    val karat24: Color,
    val karat22: Color,
    val karat21: Color,
    val karat18: Color,
    val bullish: Color,
    val bearish: Color,
    val heroBannerScrim: Color,
    val isDark: Boolean
)

val LocalGoldColors = staticCompositionLocalOf {
    GoldSemanticColors(
        karat24 = Karat24ColorDark,
        karat22 = Karat22ColorDark,
        karat21 = Karat21ColorDark,
        karat18 = Karat18ColorDark,
        bullish = BullishGreenDark,
        bearish = BearishRedDark,
        heroBannerScrim = Color(0xCC100E0B),
        isDark = true
    )
}

private val HashmatDarkColorScheme = darkColorScheme(
    primary = SovereignGold,
    onPrimary = SovereignGoldDarkText,
    primaryContainer = SovereignGoldContainer,
    onPrimaryContainer = SovereignGoldOnContainer,
    secondary = WarmAmberAlloy,
    onSecondary = WarmAmberDarkText,
    secondaryContainer = WarmAmberContainer,
    onSecondaryContainer = WarmAmberOnContainer,
    tertiary = BullishGreenDark,
    onTertiary = Color(0xFF002112),
    error = BearishRedDark,
    onError = Color(0xFF330606),
    background = ObsidianBg,
    onBackground = WarmIvoryText,
    surface = ObsidianSurface,
    onSurface = WarmIvoryText,
    surfaceVariant = ObsidianSurfaceMid,
    onSurfaceVariant = ChampagneMutedText,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurfaceMid,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = Color(0xFF3A3022),
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant
)

private val HashmatLightColorScheme = lightColorScheme(
    primary = BurnishedGold,
    onPrimary = Color.White,
    primaryContainer = BurnishedGoldContainer,
    onPrimaryContainer = BurnishedGoldOnContainer,
    secondary = BronzeAlloy,
    onSecondary = Color.White,
    secondaryContainer = BronzeContainer,
    onSecondaryContainer = BronzeOnContainer,
    tertiary = BullishGreenLight,
    onTertiary = Color.White,
    error = BearishRedLight,
    onError = Color.White,
    background = IvoryBg,
    onBackground = BronzeInkText,
    surface = IvorySurface,
    onSurface = BronzeInkText,
    surfaceVariant = IvorySurfaceMid,
    onSurfaceVariant = BronzeMutedText,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = IvorySurfaceLow,
    surfaceContainer = IvorySurfaceMid,
    surfaceContainerHigh = IvorySurfaceHigh,
    surfaceContainerHighest = Color(0xFFD9C9AD),
    outline = IvoryOutline,
    outlineVariant = IvoryOutlineVariant
)

val HashmatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HashmatJewelersTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) HashmatDarkColorScheme else HashmatLightColorScheme
    val goldSemanticColors = if (darkTheme) {
        GoldSemanticColors(
            karat24 = Karat24ColorDark,
            karat22 = Karat22ColorDark,
            karat21 = Karat21ColorDark,
            karat18 = Karat18ColorDark,
            bullish = BullishGreenDark,
            bearish = BearishRedDark,
            heroBannerScrim = Color(0xD9100E0B),
            isDark = true
        )
    } else {
        GoldSemanticColors(
            karat24 = Karat24ColorLight,
            karat22 = Karat22ColorLight,
            karat21 = Karat21ColorLight,
            karat18 = Karat18ColorLight,
            bullish = BullishGreenLight,
            bearish = BearishRedLight,
            heroBannerScrim = Color(0xBF1E1912),
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalGoldColors provides goldSemanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HashmatTypography,
            shapes = HashmatShapes,
            content = content
        )
    }
}
