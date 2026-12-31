package com.lucas.solis.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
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
    val iconLineTint: Color,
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
    iconLineTint = Color(0xFFF8FAFC),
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
            textSecondary = Color(0xFFD2C4D0),
            iconLineTint = Color(0xFFFFF8EB),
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
            textPrimary = Color(0xFFF3F7F4),
            textSecondary = Color(0xFFB5CBC2),
            iconLineTint = Color(0xFFEBF3EF),
            surface = Color(0xEB11221D),
            surfaceVariant = Color(0xD91B332C),
            borderColor = Color(0x4D8BB3A5),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.WEBB_COSMOS -> SolisStylePalette(
            accent = Color(0xFFF5A962),
            onAccent = Color(0xFF1B1006),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFFC5D2E8),
            iconLineTint = Color(0xFFFDF5EB),
            surface = Color(0xEB0B1220),
            surfaceVariant = Color(0xD9142038),
            borderColor = Color(0x4DF5A962),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.GREEN_FIELDS -> SolisStylePalette(
            accent = Color(0xFFA7F3D0),
            onAccent = Color(0xFF0A241A),
            textPrimary = Color(0xFFF4FAF6),
            textSecondary = Color(0xFFC4DDD0),
            iconLineTint = Color(0xFFF2FAF5),
            surface = Color(0xEB0F221A),
            surfaceVariant = Color(0xD9183327),
            borderColor = Color(0x4D6EE7B7),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.TWILIGHT_OCEAN -> SolisStylePalette(
            accent = Color(0xFFF9A8D4),
            onAccent = Color(0xFF280B1C),
            textPrimary = Color(0xFFFFF8FC),
            textSecondary = Color(0xFFD8CBE6),
            iconLineTint = Color(0xFFFFF5FA),
            surface = Color(0xEB15182B),
            surfaceVariant = Color(0xD9222642),
            borderColor = Color(0x4DF9A8D4),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.CONCRETE_MINIMAL -> SolisStylePalette(
            accent = Color(0xFFE5E7EB),
            onAccent = Color(0xFF111318),
            textPrimary = Color(0xFFF9FAFB),
            textSecondary = Color(0xFFCBD5E1),
            iconLineTint = Color(0xFFF3F4F6),
            surface = Color(0xF015181E),
            surfaceVariant = Color(0xE021262F),
            borderColor = Color(0x42D1D5DB),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.MINIMAL_BW -> SolisStylePalette(
            accent = Color(0xFFFFFFFF),
            onAccent = Color(0xFF000000),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFF9CA3AF),
            iconLineTint = Color(0xFFFFFFFF),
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
            iconLineTint = Color(0xFF141414),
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
            textSecondary = Color(0xFFDCD5F8),
            iconLineTint = Color(0xFFFFFFFF),
            surface = Color(0xEB151026),
            surfaceVariant = Color(0xD9231B3D),
            borderColor = Color(0x4DFF7597),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.CARTOON -> SolisStylePalette(
            accent = Color(0xFFFFB74D),
            onAccent = Color(0xFF2B1700),
            textPrimary = Color(0xFFFFFBF2),
            textSecondary = Color(0xFFEBD6C3),
            iconLineTint = Color(0xFFFFFBF2),
            surface = Color(0xEB231629),
            surfaceVariant = Color(0xD933203A),
            borderColor = Color(0x4DFFB74D),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.SOPHISTICATED -> SolisStylePalette(
            accent = Color(0xFFD4AF37),
            onAccent = Color(0xFF1A1405),
            textPrimary = Color(0xFFF5F1E8),
            textSecondary = Color(0xFFB5AE9F),
            iconLineTint = Color(0xFFE6C97A),
            surface = Color(0xF2101219),
            surfaceVariant = Color(0xE6191D28),
            borderColor = Color(0x55C9A85C),
            useDarkText = false,
            useTextShadow = true,
            isCartoon = false,
        )

        LauncherStylePreset.CLASSIC_SYSTEM -> DefaultSolisPalette
    }

    val isLightWallpaper = wallpaper == WallpaperStyle.ALABASTER_PAPER

    return when {
        isLightWallpaper -> base.copy(
            textPrimary = Color(0xFF141414),
            textSecondary = Color(0xFF57534E),
            iconLineTint = Color(0xFF141414),
            surface = Color(0xF5F2EFE7),
            surfaceVariant = Color(0xFFE6E2D7),
            borderColor = Color(0x38141414),
            accent = if (base.accent == Color.White) Color(0xFF141414) else base.accent,
            onAccent = if (base.accent == Color.White) Color.White else base.onAccent,
            useDarkText = true,
            useTextShadow = false,
        )

        base.useDarkText && !isLightWallpaper -> base.copy(
            textPrimary = Color.White,
            textSecondary = Color(0xFFD4D4D8),
            iconLineTint = Color.White,
            surface = Color(0xEB141720),
            surfaceVariant = Color(0xD9202634),
            borderColor = Color(0x38FFFFFF),
            accent = if (base.accent == Color(0xFF141414)) Color.White else base.accent,
            onAccent = if (base.accent == Color(0xFF141414)) Color.Black else base.onAccent,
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
    val palette = remember(preferences.stylePreset, preferences.wallpaperStyle) {
        resolveSolisPalette(
            preset = preferences.stylePreset,
            wallpaper = preferences.wallpaperStyle,
        )
    }
    val fontFamily = remember(preferences.fontStyle) { preferences.fontStyle.toFontFamily() }
    val scale = preferences.textSizeScale.multiplier

    val colorScheme = remember(palette) {
        if (palette.useDarkText) {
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
    }

    val typography = remember(fontFamily, scale, palette.textPrimary, palette.textSecondary) {
        Typography(
            displayLarge = TextStyle(
                fontFamily = fontFamily,
                fontSize = (56f * scale).sp,
                fontWeight = FontWeight.Light,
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
                fontWeight = FontWeight.Normal,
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
    }

    CompositionLocalProvider(LocalSolisPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
