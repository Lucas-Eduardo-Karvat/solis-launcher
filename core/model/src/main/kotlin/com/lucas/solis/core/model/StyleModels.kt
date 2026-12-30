package com.lucas.solis.core.model

/**
 * High-resolution built-in wallpapers (1080x2400 WebP) plus transparent OS wallpaper mode.
 */
enum class WallpaperStyle(val displayName: String) {
    SOLIS_HORIZON("Horizonte Solar"),
    NATURE_FOREST("Floresta Alpina"),
    MINIMAL_AMOLED("Duna Obsidian"),
    ALABASTER_PAPER("Cerâmica Marfim"),
    COLORFUL_AURORA("Vidro Prisma 3D"),
    CARTOON_SKY("Vale Wanderlust"),
    SOPHISTICATED_NOIR("Mármore Noir"),
    SYSTEM_WALLPAPER("Wallpaper do Sistema"),
}

/**
 * Embedded font families available for Solis Launcher typography.
 */
enum class LauncherFont(
    val displayName: String,
    val shortName: String,
    val styleHint: String,
) {
    JAKARTA_SANS("Plus Jakarta Sans", "Jakarta", "Geométrica moderna e equilibrada"),
    QUICKSAND("Quicksand", "Quicksand", "Orgânica, leve e suave"),
    SPACE_MONO("Space Mono", "Space Mono", "Monoespaçada técnica minimalista"),
    FREDOKA("Fredoka", "Fredoka", "Expressiva e arredondada editorial"),
    PLAYFAIR_SERIF("Playfair Display", "Playfair", "Serifada editorial de alta costura"),
}

/**
 * Niagara Anycons-inspired icon treatments powered by open-source Lawnicons vectors.
 */
enum class IconVisualStyle(val displayName: String) {
    LAWN_LINE("Linear Minimal"),
    NIAGARA_DOTS("Minimal Dots"),
    SOFT_STICKER("Sticker Suave"),
    PASTEL_TONAL("Cápsula Pastel"),
    FROSTED_GLASS("Vidro Fosco"),
    ORIGINAL("Nativos"),
    HIDDEN("Apenas Texto"),
}

/**
 * Eight curated Niagara-inspired visual style suites bundling real high-res wallpapers,
 * embedded typography, and harmonized Anycons-style vector icon treatments.
 */
enum class LauncherStylePreset(
    val displayName: String,
    val categoryTag: String,
    val subtitle: String,
    val defaultWallpaper: WallpaperStyle,
    val defaultFont: LauncherFont,
    val defaultIconStyle: IconVisualStyle,
) {
    SOLIS_HORIZON(
        displayName = "Solar Horizon",
        categoryTag = "Assinatura",
        subtitle = "Eclipse dourado em alta definição com vidro fosco",
        defaultWallpaper = WallpaperStyle.SOLIS_HORIZON,
        defaultFont = LauncherFont.JAKARTA_SANS,
        defaultIconStyle = IconVisualStyle.FROSTED_GLASS,
    ),
    NATURE(
        displayName = "Nordic Pine",
        categoryTag = "Natureza",
        subtitle = "Fotografia alpina enevoada e traços lineares puros",
        defaultWallpaper = WallpaperStyle.NATURE_FOREST,
        defaultFont = LauncherFont.QUICKSAND,
        defaultIconStyle = IconVisualStyle.LAWN_LINE,
    ),
    MINIMAL_BW(
        displayName = "Obsidian Dots",
        categoryTag = "Minimal OLED",
        subtitle = "Duna monocromática OLED com Niagara Minimal Dots",
        defaultWallpaper = WallpaperStyle.MINIMAL_AMOLED,
        defaultFont = LauncherFont.SPACE_MONO,
        defaultIconStyle = IconVisualStyle.NIAGARA_DOTS,
    ),
    ALABASTER_PAPER(
        displayName = "Alabaster Line",
        categoryTag = "Minimal Claro",
        subtitle = "Textura cerâmica marfim e ícones lineares em tinta preta",
        defaultWallpaper = WallpaperStyle.ALABASTER_PAPER,
        defaultFont = LauncherFont.JAKARTA_SANS,
        defaultIconStyle = IconVisualStyle.LAWN_LINE,
    ),
    COLORFUL(
        displayName = "Prism Glass",
        categoryTag = "Colorido 3D",
        subtitle = "Ondas de vidro 3D refratado e cápsulas pastel",
        defaultWallpaper = WallpaperStyle.COLORFUL_AURORA,
        defaultFont = LauncherFont.JAKARTA_SANS,
        defaultIconStyle = IconVisualStyle.PASTEL_TONAL,
    ),
    CARTOON(
        displayName = "Wanderlust",
        categoryTag = "Ilustrado",
        subtitle = "Vale ilustrado ao entardecer com stickers suaves",
        defaultWallpaper = WallpaperStyle.CARTOON_SKY,
        defaultFont = LauncherFont.FREDOKA,
        defaultIconStyle = IconVisualStyle.SOFT_STICKER,
    ),
    SOPHISTICATED(
        displayName = "Atelier Noir",
        categoryTag = "Sofisticado",
        subtitle = "Mármore negro, tipografia serif e traços champagne",
        defaultWallpaper = WallpaperStyle.SOPHISTICATED_NOIR,
        defaultFont = LauncherFont.PLAYFAIR_SERIF,
        defaultIconStyle = IconVisualStyle.LAWN_LINE,
    ),
    CLASSIC_SYSTEM(
        displayName = "Niagara Classic",
        categoryTag = "Sistema",
        subtitle = "Seu papel de parede do Android com transparência pura",
        defaultWallpaper = WallpaperStyle.SYSTEM_WALLPAPER,
        defaultFont = LauncherFont.JAKARTA_SANS,
        defaultIconStyle = IconVisualStyle.ORIGINAL,
    ),
}

enum class ListDensity(val displayName: String, val verticalPaddingDp: Int) {
    COMPACT("Compacto", 6),
    NORMAL("Normal", 10),
    COMFORTABLE("Confortável", 15),
}

enum class ListAlignment(val displayName: String) {
    START("Esquerda"),
    CENTER("Centralizado"),
}

enum class TextSizeScale(val displayName: String, val multiplier: Float) {
    SMALL("Pequeno", 0.90f),
    MEDIUM("Médio", 1.00f),
    LARGE("Grande", 1.15f),
}

enum class IconSizeScale(val displayName: String, val sizeDp: Int) {
    SMALL("Pequeno", 28),
    MEDIUM("Médio", 36),
    LARGE("Grande", 44),
}

enum class AlphabetFontSize(val displayName: String, val sizeSp: Float) {
    SMALL("Pequena", 9.0f),
    MEDIUM("Média", 10.0f),
    LARGE("Grande", 11.5f),
}

enum class AlphabetWaveIntensity(
    val displayName: String,
    val maxArchDp: Float,
    val maxScale: Float,
    val verticalSpreadDp: Float,
) {
    OFF("Sem onda", 0f, 1.0f, 0f),
    SUBTLE("Suave", 32f, 1.45f, 14f),
    NORMAL("Normal", 52f, 1.78f, 24f),
    INTENSE("Intensa", 66f, 1.95f, 30f),
}
