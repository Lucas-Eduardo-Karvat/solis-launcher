package com.lucas.solis.core.model

/**
 * Curated wallpaper backgrounds rendered by Solis Launcher.
 */
enum class WallpaperStyle(val displayName: String) {
    SOLIS_HORIZON("Horizonte Solar"),
    NATURE_FOREST("Vale Alpino"),
    MINIMAL_AMOLED("Obsidian OLED"),
    ALABASTER_PAPER("Papel Marfim"),
    COLORFUL_AURORA("Seda Cromática"),
    CARTOON_SKY("Pop Brutal"),
    SOPHISTICATED_NOIR("Atelier Noir"),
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
    FREDOKA("Fredoka", "Fredoka", "Expressiva e arredondada pop"),
    PLAYFAIR_SERIF("Playfair Display", "Playfair", "Serifada editorial de alta costura"),
}

/**
 * Visual treatments applied to app icons on the home screen.
 */
enum class IconVisualStyle(val displayName: String) {
    ORIGINAL("Nativos"),
    FROSTED_GLASS("Vidro Fosco"),
    SOFT_NATURE("Glifo Sálvia"),
    MONOCHROME_BW("Glifo Branco"),
    INK_OUTLINE("Glifo Tinta Preta"),
    VIBRANT_POP("Pastel Neon"),
    CARTOON_STICKER("Tecla Pop 3D"),
    CHAMPAGNE_LUXE("Glifo Champagne"),
    HIDDEN("Apenas Texto"),
}

/**
 * Eight curated, art-directed visual style suites bundling wallpaper, font, icon pack, and palette.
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
        subtitle = "Crepúsculo índigo, eclipse dourado e vidro fosco",
        defaultWallpaper = WallpaperStyle.SOLIS_HORIZON,
        defaultFont = LauncherFont.JAKARTA_SANS,
        defaultIconStyle = IconVisualStyle.FROSTED_GLASS,
    ),
    NATURE(
        displayName = "Nordic Pine",
        categoryTag = "Natureza",
        subtitle = "Vale alpino enevoado em tons sálvia e luz matinal",
        defaultWallpaper = WallpaperStyle.NATURE_FOREST,
        defaultFont = LauncherFont.QUICKSAND,
        defaultIconStyle = IconVisualStyle.SOFT_NATURE,
    ),
    MINIMAL_BW(
        displayName = "Obsidian Mono",
        categoryTag = "Minimal Escuro",
        subtitle = "Preto puro OLED, matriz de pontos e precisão P&B",
        defaultWallpaper = WallpaperStyle.MINIMAL_AMOLED,
        defaultFont = LauncherFont.SPACE_MONO,
        defaultIconStyle = IconVisualStyle.MONOCHROME_BW,
    ),
    ALABASTER_PAPER(
        displayName = "Alabaster Ink",
        categoryTag = "Minimal Claro",
        subtitle = "Tinta preta editorial sobre papel marfim minimalista",
        defaultWallpaper = WallpaperStyle.ALABASTER_PAPER,
        defaultFont = LauncherFont.JAKARTA_SANS,
        defaultIconStyle = IconVisualStyle.INK_OUTLINE,
    ),
    COLORFUL(
        displayName = "Prism Silk",
        categoryTag = "Colorido",
        subtitle = "Ondas de seda cromática com glifos pastel luminosos",
        defaultWallpaper = WallpaperStyle.COLORFUL_AURORA,
        defaultFont = LauncherFont.JAKARTA_SANS,
        defaultIconStyle = IconVisualStyle.VIBRANT_POP,
    ),
    CARTOON(
        displayName = "Pop Brutal",
        categoryTag = "Pop-Art & Toon",
        subtitle = "Neo-brutalismo ilustrado, meio-tom e teclas táteis 3D",
        defaultWallpaper = WallpaperStyle.CARTOON_SKY,
        defaultFont = LauncherFont.FREDOKA,
        defaultIconStyle = IconVisualStyle.CARTOON_STICKER,
    ),
    SOPHISTICATED(
        displayName = "Atelier Noir",
        categoryTag = "Sofisticado",
        subtitle = "Ônix acetinado, relojoaria fina e dourado champagne",
        defaultWallpaper = WallpaperStyle.SOPHISTICATED_NOIR,
        defaultFont = LauncherFont.PLAYFAIR_SERIF,
        defaultIconStyle = IconVisualStyle.CHAMPAGNE_LUXE,
    ),
    CLASSIC_SYSTEM(
        displayName = "Solis Transparente",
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
