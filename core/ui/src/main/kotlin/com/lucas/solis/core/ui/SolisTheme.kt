package com.lucas.solis.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lucas.solis.core.model.LauncherPreferences
import com.lucas.solis.core.model.LauncherStylePreset
import com.lucas.solis.core.model.WallpaperStyle

@Immutable
data class SolisStylePalette(
    val accent: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val borderColor: Color,
    val useDarkText: Boolean,
    val useTextShadow: Boolean,
    val isCartoon: Boolean,
)

private val DefaultSolisPalette = SolisStylePalette(
    accent = Color(0xFFFFB74D),
    onAccent = Color(0xFF2B1700),
    textPrimary = Color.White,
    textSecondary = Color(0xFFD0D5DD),
    surface = Color(0xE014161A),
    surfaceVariant = Color(0xCC22262E),
    borderColor = Color(0x33FFFFFF),
    useDarkText = false,
    useTextShadow = true,
    isCartoon = false,
)

val LocalSolisPalette = staticCompositionLocalOf { DefaultSolisPalette }

/**
 * Resolves a high-contrast [SolisStylePalette] combining the selected style preset and active wallpaper.
 */
fun resolveSolisPalette(
    preset: LauncherStylePreset,
    wallpaper: WallpaperStyle,
): SolisStylePalette {
    val base = when (preset) {
        LauncherStylePreset.NATURE -> SolisStylePalette(
            accent = Color(0xFFE9C46A),
            onAccent = Color(0xFF1D2A1A),
            textPrimary = Color(0xFFF4F7F2),
            textSecondary = Color(0xFFC5D6C8),
            surface = Color(0xEB13241B),
            surfaceVariant = Color(0xD91E3529),
            borderColor = Color(0x4DE9C46A),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.MINIMAL_BW -> SolisStylePalette(
            accent = Color(0xFFFFFFFF),
            onAccent = Color(0xFF000000),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFA3A3A3),
            surface = Color(0xF50A0A0A),
            surfaceVariant = Color(0xE6181818),
            borderColor = Color(0x40FFFFFF),
            useDarkText = false,
            useTextShadow = false,
            isCartoon = false,
        )

        LauncherStylePreset.COLORFUL -> SolisStylePalette(
            accent = Color(0xFFFF6B8B),
            onAccent = Color(0xFF240812),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFE0D4FC),
            surface = Color(0xEB1B142E),
            surfaceVariant = Color(0xD92A2045),
            borderColor = Color(0x4DFF6B8B),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.CARTOON -> SolisStylePalette(
            accent = Color(0xFFFF595E),
            onAccent = Color(0xFFFFFFFF),
            textPrimary = Color(0xFF18181B),
            textSecondary = Color(0xFF3F3F46),
            surface = Color(0xFAFFFBEB),
            surfaceVariant = Color(0xFFFDE68A),
            borderColor = Color(0xFF18181B),
            useDarkText = true,
            useTextShadow = false,
            isCartoon = true,
        )

        LauncherStylePreset.SOPHISTICATED -> SolisStylePalette(
            accent = Color(0xFFD4AF37),
            onAccent = Color(0xFF1A1405),
            textPrimary = Color(0xFFF5F0E6),
            textSecondary = Color(0xFFBFB8A8),
            surface = Color(0xF212141C),
            surfaceVariant = Color(0xE61C202B),
            borderColor = Color(0x55D4AF37),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.CLASSIC_SYSTEM -> DefaultSolisPalette
    }

    // Legibility safety overrides when mixing bright Cartoon Sky with dark presets (or vice versa)
    return when {
        wallpaper == WallpaperStyle.CARTOON_SKY -> base.copy(
            textPrimary = Color(0xFF18181B),
            textSecondary = Color(0xFF3F3F46),
            surface = Color(0xFAFFFBEB),
            surfaceVariant = Color(0xFFFDE68A),
            borderColor = Color(0xFF18181B),
            accent = if (base.accent == Color.White) Color(0xFF18181B) else base.accent,
            onAccent = if (base.accent == Color.White) Color.White else base.onAccent,
            useDarkText = true,
            useTextShadow = false,
        )

        base.useDarkText && wallpaper != WallpaperStyle.CARTOON_SKY -> base.copy(
            textPrimary = Color.White,
            textSecondary = Color(0xFFD4D4D8),
            surface = Color(0xEB18181B),
            surfaceVariant = Color(0xD927272A),
            borderColor = Color(0xFFFACC15),
            useDarkText = false,
            useTextShadow = wallpaper != WallpaperStyle.MINIMAL_AMOLED,
        )

        wallpaper == WallpaperStyle.MINIMAL_AMOLED -> base.copy(useTextShadow = false)
        else -> base
    }
}

/**
 * Solis Launcher Material 3 theme driven by [LauncherPreferences].
 */
@Composable
fun SolisTheme(
    preferences: LauncherPreferences = LauncherPreferences(),
    content: @Composable () -> Unit,
) {
    val palette = resolveSolisPalette(
        preset = preferences.stylePreset,
        wallpaper = preferences.wallpaperStyle,
    )
    val fontFamily = preferences.fontStyle.toFontFamily()
    val scale = preferences.textSizeScale.multiplier

    val colorScheme = if (palette.useDarkText) {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accent,
            background = Color.Transparent,
            surface = palette.surface,
            surfaceVariant = palette.surfaceVariant,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
        )
    } else {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accent,
            background = Color.Transparent,
            surface = palette.surface,
            surfaceVariant = palette.surfaceVariant,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
        )
    }

    val typography = Typography(
        displayLarge = TextStyle(
            fontFamily = fontFamily,
            fontSize = (54f * scale).sp,
            fontWeight = if (palette.isCartoon) FontWeight.Bold else FontWeight.Light,
            letterSpacing = (-1.2).sp,
            color = palette.textPrimary,
        ),
        headlineSmall = TextStyle(
            fontFamily = fontFamily,
            fontSize = (22f * scale).sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary,
        ),
        titleMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = (18f * scale).sp,
            fontWeight = FontWeight.Medium,
            color = palette.textPrimary,
        ),
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontSize = (17f * scale).sp,
            fontWeight = if (palette.isCartoon) FontWeight.Medium else FontWeight.Normal,
            color = palette.textPrimary,
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = (14f * scale).sp,
            fontWeight = FontWeight.Normal,
            color = palette.textSecondary,
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily,
            fontSize = (12f * scale).sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary,
        ),
    )

    CompositionLocalProvider(LocalSolisPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
