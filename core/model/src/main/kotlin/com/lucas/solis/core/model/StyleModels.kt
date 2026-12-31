package com.lucas.solis.core.model

/**
 * High-resolution built-in wallpapers (1080x2400 WebP), gallery photo mode, and transparent OS wallpaper.
 */
enum class WallpaperStyle(val displayName: String) {
    SOLIS_HORIZON("Horizonte Solar"),
    NATURE_FOREST("Floresta Alpina"),
    WEBB_COSMOS("Nebulosa Carina"),
    WEBB_PILLARS("Pilares Cósmicos"),
    GREEN_MEADOW("Campos Verdes"),
    CALM_OCEAN("Oceano Sereno"),
    CONCRETE_ARCH("Concreto Minimal"),
    MINIMAL_AMOLED("Duna Obsidian"),
    ALABASTER_PAPER("Cerâmica Marfim"),
    COLORFUL_AURORA("Vidro Prisma 3D"),
    CARTOON_SKY("Vale Wanderlust"),
    SOPHISTICATED_NOIR("Mármore Noir"),
    CUSTOM_GALLERY("Da Galeria"),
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
 * Cohesive Solis vector icon treatments powered by open-source Lawnicons vectors.
 */
enum class IconVisualStyle(val displayName: String) {
    LAWN_LINE("Linear Minimal"),
    SOLIS_DOTS("Solis Dots"),
    SOLIS_GOLD("Âmbar Solis"),
    SOFT_STICKER("Sticker Suave"),
    PASTEL_TONAL("Cápsula Pastel"),
    FROSTED_GLASS("Vidro Fosco"),
    ORIGINAL("Nativos"),
    HIDDEN("Apenas Texto"),
}

/**
 * Twelve curated Solis visual style suites bundling high-resolution wallpapers,
 * embedded typography, and harmonized vector icon treatments.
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
    WEBB_COSMOS(
        displayName = "Webb Cosmos",
        categoryTag = "Espaço JWST",
        subtitle = "Falésias Cósmicas do James Webb com vidro fosco",
        defaultWallpaper = WallpaperStyle.WEBB_COSMOS,
        defaultFont = LauncherFont.JAKARTA_SANS,
        defaultIconStyle = IconVisualStyle.FROSTED_GLASS,
    ),
    GREEN_FIELDS(
        displayName = "Campos Serenos",
        categoryTag = "Campos",
        subtitle = "Prado verde aberto sob céu limpo e traços lineares",
        defaultWallpaper = WallpaperStyle.GREEN_MEADOW,
        defaultFont = LauncherFont.QUICKSAND,
        defaultIconStyle = IconVisualStyle.LAWN_LINE,
    ),
    TWILIGHT_OCEAN(
        displayName = "Maré Serena",
        categoryTag = "Oceano",
        subtitle = "Horizonte oceânico ao crepúsculo com cápsulas pastel",
        defaultWallpaper = WallpaperStyle.CALM_OCEAN,
        defaultFont = LauncherFont.JAKARTA_SANS,
        defaultIconStyle = IconVisualStyle.PASTEL_TONAL,
    ),
    CONCRETE_MINIMAL(
        displayName = "Brutalismo Suave",
        categoryTag = "Arquitetura",
        subtitle = "Curvas de concreto minimalista e tipografia técnica",
        defaultWallpaper = WallpaperStyle.CONCRETE_ARCH,
        defaultFont = LauncherFont.SPACE_MONO,
        defaultIconStyle = IconVisualStyle.LAWN_LINE,
    ),
    MINIMAL_BW(
        displayName = "Obsidian Dots",
        categoryTag = "Minimal OLED",
        subtitle = "Duna monocromática OLED com Solis Dots",
        defaultWallpaper = WallpaperStyle.MINIMAL_AMOLED,
        defaultFont = LauncherFont.SPACE_MONO,
        defaultIconStyle = IconVisualStyle.SOLIS_DOTS,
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
        subtitle = "Mármore negro, tipografia serif e âmbar dourado",
        defaultWallpaper = WallpaperStyle.SOPHISTICATED_NOIR,
        defaultFont = LauncherFont.PLAYFAIR_SERIF,
        defaultIconStyle = IconVisualStyle.SOLIS_GOLD,
    ),
    CLASSIC_SYSTEM(
        displayName = "Solis Pure",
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
