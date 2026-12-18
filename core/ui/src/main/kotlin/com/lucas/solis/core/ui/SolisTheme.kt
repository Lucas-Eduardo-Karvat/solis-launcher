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
    accent = Color(0xFFFFB84D),
    onAccent = Color(0xFF2B1700),
    textPrimary = Color.White,
    textSecondary = Color(0xFFD0D5DD),
    surface = Color(0xE6131720),
    surfaceVariant = Color(0xCC1E2430),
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
        LauncherStylePreset.SOLIS_HORIZON -> SolisStylePalette(
            accent = Color(0xFFFBBF24),
            onAccent = Color(0xFF1F1300),
            textPrimary = Color(0xFFFFFDF9),
            textSecondary = Color(0xFFCBBCC9),
            surface = Color(0xEB111626),
            surfaceVariant = Color(0xD91D2338),
            borderColor = Color(0x4DFBBF24),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.NATURE -> SolisStylePalette(
            accent = Color(0xFFE9C46A),
            onAccent = Color(0xFF15241E),
            textPrimary = Color(0xFFEDF3F0),
            textSecondary = Color(0xFFA7C1B8),
            surface = Color(0xEB11221D),
            surfaceVariant = Color(0xD91B332C),
            borderColor = Color(0x4D8BB3A5),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.MINIMAL_BW -> SolisStylePalette(
            accent = Color(0xFFFFFFFF),
            onAccent = Color(0xFF000000),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFF8E8E93),
            surface = Color(0xF50B0B0D),
            surfaceVariant = Color(0xEB18181B),
            borderColor = Color(0x38FFFFFF),
            useDarkText = false,
            useTextShadow = false,
            isCartoon = false,
        )

        LauncherStylePreset.ALABASTER_PAPER -> SolisStylePalette(
            accent = Color(0xFF141414),
            onAccent = Color(0xFFF6F4EE),
            textPrimary = Color(0xFF141414),
            textSecondary = Color(0xFF57534E),
            surface = Color(0xF5F2EFE7),
            surfaceVariant = Color(0xFFE6E2D7),
            borderColor = Color(0x38141414),
            useDarkText = true,
            useTextShadow = false,
            isCartoon = false,
        )

        LauncherStylePreset.COLORFUL -> SolisStylePalette(
            accent = Color(0xFFFF7597),
            onAccent = Color(0xFF240812),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFD8D0F5),
            surface = Color(0xEB151026),
            surfaceVariant = Color(0xD9231B3D),
            borderColor = Color(0x4DFF7597),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.CARTOON -> SolisStylePalette(
            accent = Color(0xFFFF595E),
            onAccent = Color(0xFFFFFFFF),
            textPrimary = Color(0xFF18181B),
            textSecondary = Color(0xFF4B4B52),
            surface = Color(0xFAFFFDF5),
            surfaceVariant = Color(0xFFFFF1C1),
            borderColor = Color(0xFF18181B),
            useDarkText = true,
            useTextShadow = false,
            isCartoon = true,
        )

        LauncherStylePreset.SOPHISTICATED -> SolisStylePalette(
            accent = Color(0xFFD4AF37),
            onAccent = Color(0xFF1A1405),
            textPrimary = Color(0xFFF5F1E8),
            textSecondary = Color(0xFFA8A194),
            surface = Color(0xF2101219),
            surfaceVariant = Color(0xE6191D28),
            borderColor = Color(0x55C9A85C),
            useDarkText = false,
            useTextShadow = false,
            isCartoon = false,
        )

        LauncherStylePreset.CLASSIC_SYSTEM -> DefaultSolisPalette
    }

    val isLightWallpaper = wallpaper == WallpaperStyle.CARTOON_SKY ||
        wallpaper == WallpaperStyle.ALABASTER_PAPER

    val isScenicOrTransparent = wallpaper == WallpaperStyle.SYSTEM_WALLPAPER ||
        wallpaper == WallpaperStyle.NATURE_FOREST ||
        wallpaper == WallpaperStyle.SOLIS_HORIZON ||
        wallpaper == WallpaperStyle.COLORFUL_AURORA

    return when {
        isLightWallpaper -> base.copy(
            textPrimary = if (wallpaper == WallpaperStyle.ALABASTER_PAPER) Color(0xFF141414) else Color(0xFF18181B),
            textSecondary = if (wallpaper == WallpaperStyle.ALABASTER_PAPER) Color(0xFF57534E) else Color(0xFF4B4B52),
            surface = if (wallpaper == WallpaperStyle.ALABASTER_PAPER) Color(0xF5F2EFE7) else Color(0xFAFFFDF5),
            surfaceVariant = if (wallpaper == WallpaperStyle.ALABASTER_PAPER) Color(0xFFE6E2D7) else Color(0xFFFFF1C1),
            borderColor = if (wallpaper == WallpaperStyle.CARTOON_SKY) Color(0xFF18181B) else Color(0x38141414),
            accent = if (base.accent == Color.White) Color(0xFF141414) else base.accent,
            onAccent = if (base.accent == Color.White) Color.White else base.onAccent,
            useDarkText = true,
            useTextShadow = false,
        )

        base.useDarkText && !isLightWallpaper -> base.copy(
            textPrimary = Color.White,
            textSecondary = Color(0xFFD4D4D8),
            surface = Color(0xEB141720),
            surfaceVariant = Color(0xD9202634),
            borderColor = Color(0x38FFFFFF),
            accent = if (base.accent == Color(0xFF141414)) Color.White else base.accent,
            onAccent = if (base.accent == Color(0xFF141414)) Color.Black else base.onAccent,
            useDarkText = false,
            useTextShadow = isScenicOrTransparent,
        )

        else -> base.copy(useTextShadow = isScenicOrTransparent)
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
            fontSize = (56f * scale).sp,
            fontWeight = if (palette.isCartoon) FontWeight.SemiBold else FontWeight.Light,
            letterSpacing = (-1.5).sp,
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
            fontSize = (17f * scale).sp,
            fontWeight = FontWeight.Medium,
            color = palette.textPrimary,
        ),
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontSize = (16.5f * scale).sp,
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
