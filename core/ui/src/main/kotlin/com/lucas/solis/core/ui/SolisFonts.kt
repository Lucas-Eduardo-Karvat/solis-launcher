package com.lucas.solis.core.ui

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.lucas.solis.core.model.LauncherFont

private val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Light),
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

private val QuicksandFamily = FontFamily(
    Font(R.font.quicksand, FontWeight.Light),
    Font(R.font.quicksand, FontWeight.Normal),
    Font(R.font.quicksand, FontWeight.Medium),
    Font(R.font.quicksand, FontWeight.SemiBold),
    Font(R.font.quicksand, FontWeight.Bold),
)

private val SpaceMonoFamily = FontFamily(
    Font(R.font.space_mono_regular, FontWeight.Light),
    Font(R.font.space_mono_regular, FontWeight.Normal),
    Font(R.font.space_mono_regular, FontWeight.Medium),
    Font(R.font.space_mono_bold, FontWeight.SemiBold),
    Font(R.font.space_mono_bold, FontWeight.Bold),
)

private val FredokaFamily = FontFamily(
    Font(R.font.fredoka, FontWeight.Light),
    Font(R.font.fredoka, FontWeight.Normal),
    Font(R.font.fredoka, FontWeight.Medium),
    Font(R.font.fredoka, FontWeight.SemiBold),
    Font(R.font.fredoka, FontWeight.Bold),
)

private val PlayfairSerifFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Light),
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold),
)

/**
 * Resolves the embedded Compose [FontFamily] for a given [LauncherFont].
 */
fun LauncherFont.toFontFamily(): FontFamily = when (this) {
    LauncherFont.JAKARTA_SANS -> PlusJakartaSansFamily
    LauncherFont.QUICKSAND -> QuicksandFamily
    LauncherFont.SPACE_MONO -> SpaceMonoFamily
    LauncherFont.FREDOKA -> FredokaFamily
    LauncherFont.PLAYFAIR_SERIF -> PlayfairSerifFamily
}
