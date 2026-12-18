package com.lucas.solis.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val SolisDarkColors = darkColorScheme(
    primary = Color(0xFFFFB74D),
    onPrimary = Color(0xFF2B1700),
    secondary = Color(0xFFFFCC80),
    background = Color.Transparent,
    surface = Color(0xD914161A),
    surfaceVariant = Color(0xCC22262E),
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFB8C0CC),
)

private val SolisTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 54.sp,
        fontWeight = FontWeight.Light,
        letterSpacing = (-1.5).sp,
        color = Color.White,
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        color = Color.White,
    ),
    bodyLarge = TextStyle(
        fontSize = 17.sp,
        fontWeight = FontWeight.Normal,
        color = Color.White,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFFD0D5DD),
    ),
)

/**
 * Solis Launcher Material 3 theme optimized for transparent wallpaper backgrounds.
 */
@Composable
fun SolisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SolisDarkColors,
        typography = SolisTypography,
        content = content,
    )
}
