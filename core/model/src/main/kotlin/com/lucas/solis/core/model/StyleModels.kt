package com.lucas.solis.core.model

/**
 * Available wallpaper backgrounds rendered by Solis Launcher.
 */
enum class WallpaperStyle(val displayName: String) {
    SYSTEM_WALLPAPER("Sistema (Transparente)"),
    NATURE_FOREST("Floresta & Sol"),
    MINIMAL_AMOLED("Obsidian P&B (AMOLED)"),
    COLORFUL_AURORA("Aurora Colorida"),
    CARTOON_SKY("Céu & Colinas HQ"),
    SOPHISTICATED_NOIR("Noir & Champagne"),
}

/**
 * Embedded font families available for Solis Launcher typography.
 */
enum class LauncherFont(val displayName: String) {
    JAKARTA_SANS("Plus Jakarta Sans"),
    QUICKSAND("Quicksand (Orgânica)"),
    SPACE_MONO("Space Mono (Minimal)"),
    FREDOKA("Fredoka (Cartoon)"),
    PLAYFAIR_SERIF("Playfair (Sofisticada)"),
}

/**
 * Visual treatments applied to app icons on the home screen.
 */
enum class IconVisualStyle(val displayName: String) {
    ORIGINAL("Originais"),
    SOFT_NATURE("Cápsula Natureza"),
    MONOCHROME_BW("Monocromático P&B"),
    VIBRANT_POP("Pop Colorido"),
    CARTOON_STICKER("Sticker Cartoon"),
    CHAMPAGNE_LUXE("Champagne Dourado"),
    HIDDEN("Sem ícones (só texto)"),
}

/**
 * Curated visual style suites bundling wallpaper, font, icon style, and color palette.
 */
enum class LauncherStylePreset(
    val displayName: String,
    val subtitle: String,
    val defaultWallpaper: WallpaperStyle,
    val defaultFont: LauncherFont,
    val defaultIconStyle: IconVisualStyle,
) {
    NATURE(
        displayName = "Solis Forest",
        subtitle = "Natureza orgânica, montanhas e sol dourado",
        defaultWallpaper = WallpaperStyle.NATURE_FOREST,
        defaultFont = LauncherFont.QUICKSAND,
        defaultIconStyle = IconVisualStyle.SOFT_NATURE,
    ),
    MINIMAL_BW(
        displayName = "Obsidian Ink",
        subtitle = "Preto puro AMOLED e alto contraste P&B",
        defaultWallpaper = WallpaperStyle.MINIMAL_AMOLED,
        defaultFont = LauncherFont.SPACE_MONO,
        defaultIconStyle = IconVisualStyle.MONOCHROME_BW,
    ),
    COLORFUL(
        displayName = "Solis Pop",
        subtitle = "Degradês vibrantes, cores vivas e energia",
        defaultWallpaper = WallpaperStyle.COLORFUL_AURORA,
        defaultFont = LauncherFont.JAKARTA_SANS,
        defaultIconStyle = IconVisualStyle.VIBRANT_POP,
    ),
    CARTOON(
        displayName = "Toon HQ",
        subtitle = "Visual ilustrado, contornos fortes e divertido",
        defaultWallpaper = WallpaperStyle.CARTOON_SKY,
        defaultFont = LauncherFont.FREDOKA,
        defaultIconStyle = IconVisualStyle.CARTOON_STICKER,
    ),
    SOPHISTICATED(
        displayName = "Editorial Luxe",
        subtitle = "Noir acetinado, tipografia serif e champagne",
        defaultWallpaper = WallpaperStyle.SOPHISTICATED_NOIR,
        defaultFont = LauncherFont.PLAYFAIR_SERIF,
        defaultIconStyle = IconVisualStyle.CHAMPAGNE_LUXE,
    ),
    CLASSIC_SYSTEM(
        displayName = "Clássico Transparente",
        subtitle = "Seu wallpaper do Android com visual limpo",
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
