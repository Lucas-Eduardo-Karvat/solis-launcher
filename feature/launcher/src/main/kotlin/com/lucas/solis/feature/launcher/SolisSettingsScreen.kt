package com.lucas.solis.feature.launcher

import android.Manifest
import android.content.Intent
import android.graphics.drawable.Drawable
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.HomeWidgetSnapshot
import com.lucas.solis.core.model.IconSizeScale
import com.lucas.solis.core.model.IconVisualStyle
import com.lucas.solis.core.model.LauncherFont
import com.lucas.solis.core.model.LauncherPreferences
import com.lucas.solis.core.model.LauncherStylePreset
import com.lucas.solis.core.model.ListAlignment
import com.lucas.solis.core.model.ListDensity
import com.lucas.solis.core.model.TextSizeScale
import com.lucas.solis.core.model.WallpaperStyle
import com.lucas.solis.core.ui.AppIconImage
import com.lucas.solis.core.ui.LocalSolisPalette
import com.lucas.solis.core.ui.StyledAppIcon
import com.lucas.solis.core.ui.WallpaperMiniPreview
import com.lucas.solis.core.ui.resolveSolisPalette
import com.lucas.solis.core.ui.toFontFamily
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import com.lucas.solis.core.ui.R as CoreUiR

private object StudioColors {
    val Bg = Color(0xFF0A0C10)
    val Surface = Color(0xFF131720)
    val SurfaceHigh = Color(0xFF1B2130)
    val Border = Color(0xFF232B3D)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val Accent = Color(0xFFFFB84D)
    val OnAccent = Color(0xFF1F1300)
    val Success = Color(0xFF34D399)
    val Danger = Color(0xFFF87171)
}

private enum class StudioTab(val label: String, val icon: ImageVector) {
    STYLES("Estilos", Icons.Rounded.AutoAwesome),
    APPEARANCE("Aparência", Icons.Rounded.Palette),
    LAYOUT("Layout", Icons.Rounded.Tune),
    APPS("Apps", Icons.Rounded.Apps),
}

/**
 * Professional full-screen Solis Studio experience featuring an interactive phone-mockup
 * slide carousel for visual styles and categorized customization tabs.
 */
@Composable
fun SolisSettingsScreen(
    preferences: LauncherPreferences,
    widgets: HomeWidgetSnapshot,
    sampleApps: List<AppInfo>,
    favorites: List<AppInfo>,
    hiddenApps: List<AppInfo>,
    getAppIcon: (String) -> Drawable?,
    onApplyPreset: (LauncherStylePreset) -> Unit,
    onWallpaperChange: (WallpaperStyle) -> Unit,
    onIconStyleChange: (IconVisualStyle) -> Unit,
    onFontChange: (LauncherFont) -> Unit,
    onTextSizeChange: (TextSizeScale) -> Unit,
    onIconSizeChange: (IconSizeScale) -> Unit,
    onAlphabetAlwaysVisibleChange: (Boolean) -> Unit,
    onAlphabetSideChange: (AlphabetSide) -> Unit,
    onShowClockChange: (Boolean) -> Unit,
    onShowWidgetsChange: (Boolean) -> Unit,
    onRefreshWeather: () -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
    onShowSearchIconChange: (Boolean) -> Unit,
    onListAlignmentChange: (ListAlignment) -> Unit,
    onListDensityChange: (ListDensity) -> Unit,
    onRemoveFavorite: (AppInfo) -> Unit,
    onUnhideApp: (AppInfo) -> Unit,
    onResetToDefaults: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showResetConfirm by remember { mutableStateOf(false) }
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    val safePadding = WindowInsets.safeDrawing.asPaddingValues()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioColors.Bg)
            .padding(top = safePadding.calculateTopPadding()),
    ) {
        // Sleek Studio Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(StudioColors.Surface)
                    .border(1.dp, StudioColors.Border, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Voltar para a tela inicial",
                    tint = StudioColors.TextPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Image(
                painter = painterResource(id = CoreUiR.drawable.ic_solis_sun),
                contentDescription = "Solis",
                modifier = Modifier.size(26.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Solis Studio",
                fontFamily = studioFont,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = StudioColors.TextPrimary,
                modifier = Modifier.weight(1f),
            )

            // Active theme status chip
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(StudioColors.Surface)
                    .border(1.dp, StudioColors.Border, RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(StudioColors.Accent),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = preferences.stylePreset.displayName,
                    fontFamily = studioFont,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = StudioColors.TextSecondary,
                    maxLines = 1,
                )
            }
        }

        // Main Tab Content Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (StudioTab.entries[selectedTabIndex]) {
                StudioTab.STYLES -> StylesSlideTab(
                    preferences = preferences,
                    sampleApps = sampleApps,
                    getAppIcon = getAppIcon,
                    onApplyPreset = onApplyPreset,
                )

                StudioTab.APPEARANCE -> AppearanceStudioTab(
                    preferences = preferences,
                    sampleApps = sampleApps,
                    getAppIcon = getAppIcon,
                    onWallpaperChange = onWallpaperChange,
                    onIconStyleChange = onIconStyleChange,
                    onFontChange = onFontChange,
                    onTextSizeChange = onTextSizeChange,
                    onIconSizeChange = onIconSizeChange,
                )

                StudioTab.LAYOUT -> LayoutStudioTab(
                    preferences = preferences,
                    widgets = widgets,
                    onAlphabetAlwaysVisibleChange = onAlphabetAlwaysVisibleChange,
                    onAlphabetSideChange = onAlphabetSideChange,
                    onShowClockChange = onShowClockChange,
                    onShowWidgetsChange = onShowWidgetsChange,
                    onRefreshWeather = onRefreshWeather,
                    onUse24HourChange = onUse24HourChange,
                    onShowSearchIconChange = onShowSearchIconChange,
                    onListAlignmentChange = onListAlignmentChange,
                    onListDensityChange = onListDensityChange,
                )

                StudioTab.APPS -> AppsSystemStudioTab(
                    favorites = favorites,
                    hiddenApps = hiddenApps,
                    getAppIcon = getAppIcon,
                    onRemoveFavorite = onRemoveFavorite,
                    onUnhideApp = onUnhideApp,
                    onRequestReset = { showResetConfirm = true },
                )
            }
        }

        // Bottom Studio Navigation Bar
        HorizontalDivider(color = StudioColors.Border, thickness = 0.8.dp)
        NavigationBar(
            containerColor = StudioColors.Surface,
            tonalElevation = 0.dp,
        ) {
            StudioTab.entries.forEachIndexed { idx, tab ->
                val selected = idx == selectedTabIndex
                NavigationBarItem(
                    selected = selected,
                    onClick = { selectedTabIndex = idx },
                    icon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            modifier = Modifier.size(22.dp),
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            fontFamily = studioFont,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = StudioColors.OnAccent,
                        selectedTextColor = StudioColors.Accent,
                        indicatorColor = StudioColors.Accent,
                        unselectedIconColor = StudioColors.TextSecondary,
                        unselectedTextColor = StudioColors.TextSecondary,
                    ),
                )
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = StudioColors.Surface,
            title = {
                Text(
                    text = "Restaurar padrões?",
                    fontFamily = studioFont,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.TextPrimary,
                )
            },
            text = {
                Text(
                    text = "O estilo visual, wallpaper, fonte e layout voltarão ao padrão inicial. Seus favoritos e apps ocultos serão mantidos.",
                    fontFamily = studioFont,
                    fontSize = 14.sp,
                    color = StudioColors.TextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetToDefaults()
                    },
                ) {
                    Text("Restaurar", color = StudioColors.Danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancelar", color = StudioColors.TextSecondary)
                }
            },
        )
    }
}

// =================================================================================================
// TAB 1: INTERACTIVE PHONE-MOCKUP SLIDE CAROUSEL ("Estilos")
// =================================================================================================

@Composable
private fun StylesSlideTab(
    preferences: LauncherPreferences,
    sampleApps: List<AppInfo>,
    getAppIcon: (String) -> Drawable?,
    onApplyPreset: (LauncherStylePreset) -> Unit,
) {
    val presets = LauncherStylePreset.entries
    val initialPage = remember { presets.indexOf(preferences.stylePreset).coerceAtLeast(0) }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { presets.size })
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }

    val currentPreset = presets[pagerState.currentPage]
    val isCurrentApplied = preferences.stylePreset == currentPreset &&
        preferences.wallpaperStyle == currentPreset.defaultWallpaper &&
        preferences.fontStyle == currentPreset.defaultFont &&
        preferences.iconStyle == currentPreset.defaultIconStyle

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Deslize pelos slides para pré-visualizar",
            fontFamily = studioFont,
            fontSize = 12.sp,
            color = StudioColors.TextSecondary,
            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp),
        )

        // Interactive Slide Carousel with GPU-only parallax scale (zero recompositions on swipe)
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 64.dp),
            pageSpacing = 14.dp,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { page ->
            val preset = presets[page]
            val slideApplied = preferences.stylePreset == preset &&
                preferences.wallpaperStyle == preset.defaultWallpaper &&
                preferences.fontStyle == preset.defaultFont &&
                preferences.iconStyle == preset.defaultIconStyle

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                            .absoluteValue
                            .coerceIn(0f, 1f)
                        val scale = lerp(0.88f, 1.0f, 1f - pageOffset)
                        scaleX = scale
                        scaleY = scale
                        alpha = lerp(0.55f, 1.0f, 1f - pageOffset)
                    },
                contentAlignment = Alignment.Center,
            ) {
                PhoneMockupSlide(
                    preset = preset,
                    sampleApps = sampleApps,
                    isApplied = slideApplied,
                    onClick = {
                        if (page != pagerState.currentPage) {
                            scope.launch { pagerState.animateScrollToPage(page) }
                        }
                    },
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(0.49f),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Animated elongating slide indicator dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            presets.forEachIndexed { idx, _ ->
                val selected = idx == pagerState.currentPage
                val width by animateDpAsState(
                    targetValue = if (selected) 22.dp else 6.dp,
                    animationSpec = tween(220),
                    label = "dotWidth",
                )
                val color by animateColorAsState(
                    targetValue = if (selected) StudioColors.Accent else Color(0xFF334155),
                    animationSpec = tween(220),
                    label = "dotColor",
                )
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(color)
                        .clickable {
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        },
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Style Details & Primary CTA Footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(StudioColors.SurfaceHigh)
                        .border(1.dp, StudioColors.Border, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = currentPreset.categoryTag.uppercase(),
                        fontFamily = studioFont,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = StudioColors.Accent,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = currentPreset.displayName,
                    fontFamily = studioFont,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioColors.TextPrimary,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = currentPreset.subtitle,
                fontFamily = studioFont,
                fontSize = 13.sp,
                color = StudioColors.TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 3 compact spec pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SpecMetaChip(currentPreset.defaultFont.shortName)
                SpecMetaChip(currentPreset.defaultIconStyle.displayName)
                SpecMetaChip(currentPreset.defaultWallpaper.displayName)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary Apply CTA Button
            if (isCurrentApplied) {
                OutlinedButton(
                    onClick = {},
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, StudioColors.Success.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = StudioColors.Success.copy(alpha = 0.12f),
                        contentColor = StudioColors.Success,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Estilo Ativo na Tela Inicial",
                        fontFamily = studioFont,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StudioColors.Success,
                    )
                }
            } else {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onApplyPreset(currentPreset)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioColors.Accent,
                        contentColor = StudioColors.OnAccent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Text(
                        text = "Aplicar ${currentPreset.displayName}",
                        fontFamily = studioFont,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.OnAccent,
                    )
                }
            }
        }
    }
}

/**
 * Realistic miniature Android smartphone preview rendering a complete [LauncherStylePreset] live.
 */
@Composable
private fun PhoneMockupSlide(
    preset: LauncherStylePreset,
    sampleApps: List<AppInfo>,
    isApplied: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPalette = remember(preset) { resolveSolisPalette(preset, preset.defaultWallpaper) }
    val previewFont = remember(preset.defaultFont) { preset.defaultFont.toFontFamily() }
    val outerShape = RoundedCornerShape(30.dp)
    val screenShape = RoundedCornerShape(25.dp)

    val frameBorder = if (isApplied) StudioColors.Accent else Color(0xFF2E384E)
    val previewRows = remember(sampleApps) {
        if (sampleApps.isNotEmpty()) {
            sampleApps.take(4)
        } else {
            listOf(
                AppInfo("preview.cal", "", "Agenda"),
                AppInfo("preview.cam", "", "Câmera"),
                AppInfo("preview.msg", "", "Mensagens"),
                AppInfo("preview.web", "", "Navegador"),
            )
        }
    }

    CompositionLocalProvider(LocalSolisPalette provides previewPalette) {
        Box(
            modifier = modifier
                .clip(outerShape)
                .background(Color(0xFF06080C))
                .border(if (isApplied) 2.2.dp else 1.5.dp, frameBorder, outerShape)
                .clickable(onClick = onClick)
                .padding(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(screenShape),
            ) {
                // 1. Live High-Res WebP Wallpaper Artwork
                WallpaperMiniPreview(
                    wallpaperStyle = preset.defaultWallpaper,
                    modifier = Modifier.fillMaxSize(),
                )

                // 2. Miniature Phone Status Bar & Punch-hole Camera
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "22:45",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = previewPalette.textPrimary.copy(alpha = 0.78f),
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF080A0F)),
                    )
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(previewPalette.textPrimary.copy(alpha = 0.65f)),
                    )
                }

                // 3. Miniature Niagara-style Home Screen Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 14.dp, end = 22.dp, top = 32.dp, bottom = 14.dp),
                ) {
                    Text(
                        text = "22:45",
                        fontFamily = previewFont,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-0.8).sp,
                        color = previewPalette.textPrimary,
                    )
                    Text(
                        text = "Qui, 17 de dez",
                        fontFamily = previewFont,
                        fontSize = 9.5.sp,
                        color = previewPalette.textSecondary,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        previewRows.forEach { app ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (preset.defaultIconStyle != IconVisualStyle.HIDDEN) {
                                    StyledAppIcon(
                                        contentDescription = null,
                                        iconStyle = preset.defaultIconStyle,
                                        sizeDp = 21,
                                        packageKey = app.packageName,
                                        label = app.label,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = app.label,
                                    fontFamily = previewFont,
                                    fontSize = 10.5.sp,
                                    color = previewPalette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Miniature bottom swipe-up search hint
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(42.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(previewPalette.textPrimary.copy(alpha = 0.35f)),
                    )
                }

                // 4. Miniature Compact ★ + A-Z Rail Hint on the Right Edge
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 5.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(previewPalette.surface.copy(alpha = 0.45f))
                        .padding(horizontal = 3.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    listOf("★", "A", "C", "G", "S").forEach { symbol ->
                        Text(
                            text = symbol,
                            fontSize = if (symbol == "★") 7.sp else 6.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (symbol == "★") {
                                previewPalette.accent
                            } else {
                                previewPalette.textPrimary.copy(alpha = 0.72f)
                            },
                        )
                    }
                }

                // 5. Applied check badge
                if (isApplied) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 24.dp, end = 8.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(StudioColors.Accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Ativo",
                            tint = StudioColors.OnAccent,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecMetaChip(text: String) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(StudioColors.Surface)
            .border(1.dp, StudioColors.Border, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            fontFamily = studioFont,
            fontSize = 10.5.sp,
            color = StudioColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// =================================================================================================
// TAB 2: VISUAL APPEARANCE MIX & MATCH STUDIO ("Aparência")
// =================================================================================================

@Composable
private fun AppearanceStudioTab(
    preferences: LauncherPreferences,
    sampleApps: List<AppInfo>,
    getAppIcon: (String) -> Drawable?,
    onWallpaperChange: (WallpaperStyle) -> Unit,
    onIconStyleChange: (IconVisualStyle) -> Unit,
    onFontChange: (LauncherFont) -> Unit,
    onTextSizeChange: (TextSizeScale) -> Unit,
    onIconSizeChange: (IconSizeScale) -> Unit,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    val previewIconApps = remember(sampleApps) { sampleApps.take(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // Visual Wallpaper Gallery
        item(key = "gallery_wallpapers") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Wallpapers",
                    subtitle = "Escolha um fundo vetorial ou use o wallpaper do seu Android",
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(WallpaperStyle.entries, key = { it.name }) { style ->
                        val selected = preferences.wallpaperStyle == style
                        Column(
                            modifier = Modifier
                                .width(88.dp)
                                .clickable { onWallpaperChange(style) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(88.dp)
                                    .height(126.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (selected) 2.2.dp else 1.dp,
                                        color = if (selected) StudioColors.Accent else StudioColors.Border,
                                        shape = RoundedCornerShape(16.dp),
                                    ),
                            ) {
                                WallpaperMiniPreview(
                                    wallpaperStyle = style,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(StudioColors.Accent),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = StudioColors.OnAccent,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = style.displayName,
                                fontFamily = studioFont,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) StudioColors.Accent else StudioColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Visual Icon Styles Gallery
        item(key = "gallery_icons") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Estilo de Ícones (Anycons)",
                    subtitle = "Pacote vetorial Lawnicons embutido: traços puros, dots, stickers, pastel ou nativos",
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
                val darkPreviewPalette = remember {
                    resolveSolisPalette(LauncherStylePreset.SOLIS_HORIZON, WallpaperStyle.SOLIS_HORIZON)
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(IconVisualStyle.entries, key = { it.name }) { style ->
                        val selected = preferences.iconStyle == style
                        val cardShape = RoundedCornerShape(16.dp)

                        Column(
                            modifier = Modifier
                                .width(114.dp)
                                .clickable { onIconStyleChange(style) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CompositionLocalProvider(LocalSolisPalette provides darkPreviewPalette) {
                                Box(
                                    modifier = Modifier
                                        .width(114.dp)
                                        .height(78.dp)
                                        .clip(cardShape)
                                        .background(StudioColors.Surface)
                                        .border(
                                            width = if (selected) 2.2.dp else 1.dp,
                                            color = if (selected) StudioColors.Accent else StudioColors.Border,
                                            shape = cardShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (style == IconVisualStyle.HIDDEN) {
                                        Text(
                                            text = "Aa",
                                            fontFamily = studioFont,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = StudioColors.TextPrimary,
                                        )
                                    } else {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            if (previewIconApps.isNotEmpty()) {
                                                previewIconApps.forEach { app ->
                                                    StyledAppIcon(
                                                        contentDescription = null,
                                                        iconStyle = style,
                                                        sizeDp = 34,
                                                        packageKey = app.packageName,
                                                        label = app.label,
                                                    )
                                                }
                                            } else {
                                                StyledAppIcon(
                                                    drawable = null,
                                                    fallbackVectorRes = CoreUiR.drawable.ic_solis_sun,
                                                    contentDescription = null,
                                                    iconStyle = style,
                                                    sizeDp = 34,
                                                    packageKey = "com.lucas.solis",
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = style.displayName,
                                fontFamily = studioFont,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) StudioColors.Accent else StudioColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Typography Cards
        item(key = "gallery_fonts") {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StudioSectionHeader(
                    title = "Tipografia",
                    subtitle = "Fontes reais embarcadas no Solis Launcher",
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LauncherFont.entries.forEach { font ->
                        val selected = preferences.fontStyle == font
                        val shape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(if (selected) StudioColors.SurfaceHigh else StudioColors.Surface)
                                .border(
                                    width = if (selected) 1.6.dp else 1.dp,
                                    color = if (selected) StudioColors.Accent else StudioColors.Border,
                                    shape = shape,
                                )
                                .clickable { onFontChange(font) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "22:45",
                                fontFamily = font.toFontFamily(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) StudioColors.Accent else StudioColors.TextPrimary,
                                modifier = Modifier.width(68.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = font.displayName,
                                    fontFamily = font.toFontFamily(),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StudioColors.TextPrimary,
                                )
                                Text(
                                    text = font.styleHint,
                                    fontFamily = studioFont,
                                    fontSize = 11.5.sp,
                                    color = StudioColors.TextSecondary,
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selecionada",
                                    tint = StudioColors.Accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Scale Controls
        item(key = "section_scales") {
            StudioCard(modifier = Modifier.padding(horizontal = 18.dp)) {
                StudioSectionHeader(
                    title = "Proporções",
                    subtitle = "Ajuste o tamanho do texto e dos ícones",
                )
                Spacer(modifier = Modifier.height(14.dp))
                StudioSubLabel("Tamanho do texto")
                StudioSegmentedRow(
                    options = TextSizeScale.entries,
                    selected = preferences.textSizeScale,
                    labelOf = { it.displayName },
                    onSelect = onTextSizeChange,
                )
                Spacer(modifier = Modifier.height(14.dp))
                StudioSubLabel("Tamanho dos ícones")
                StudioSegmentedRow(
                    options = IconSizeScale.entries,
                    selected = preferences.iconSizeScale,
                    labelOf = { it.displayName },
                    onSelect = onIconSizeChange,
                )
            }
        }
    }
}

// =================================================================================================
// TAB 3: LAYOUT & GESTURES ("Layout")
// =================================================================================================

@Composable
private fun LayoutStudioTab(
    preferences: LauncherPreferences,
    widgets: HomeWidgetSnapshot,
    onAlphabetAlwaysVisibleChange: (Boolean) -> Unit,
    onAlphabetSideChange: (AlphabetSide) -> Unit,
    onShowClockChange: (Boolean) -> Unit,
    onShowWidgetsChange: (Boolean) -> Unit,
    onRefreshWeather: () -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
    onShowSearchIconChange: (Boolean) -> Unit,
    onListAlignmentChange: (ListAlignment) -> Unit,
    onListDensityChange: (ListDensity) -> Unit,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onRefreshWeather()
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Alphabet A-Z Card
        item(key = "layout_alphabet") {
            StudioCard {
                StudioCardTitleRow(
                    icon = Icons.Rounded.SortByAlpha,
                    title = "Barra Alfabética A–Z",
                    subtitle = "Navegação rápida com uma mão na borda lateral",
                )
                Spacer(modifier = Modifier.height(12.dp))
                StudioSwitchRow(
                    title = "Alfabeto sempre visível",
                    subtitle = "Quando oculto, basta deslizar o dedo na borda para revelar",
                    checked = preferences.alphabetAlwaysVisible,
                    onCheckedChange = onAlphabetAlwaysVisibleChange,
                )
                Spacer(modifier = Modifier.height(12.dp))
                StudioSubLabel("Lado da barra")
                StudioSegmentedRow(
                    options = listOf(AlphabetSide.LEFT, AlphabetSide.RIGHT),
                    selected = preferences.alphabetSide,
                    labelOf = { if (it == AlphabetSide.LEFT) "Esquerda" else "Direita" },
                    onSelect = onAlphabetSideChange,
                )
            }
        }

        // Clock & Date Card
        item(key = "layout_clock") {
            StudioCard {
                StudioCardTitleRow(
                    icon = Icons.Rounded.Schedule,
                    title = "Relógio & Data",
                    subtitle = "Cabeçalho minimalista no topo da tela inicial",
                )
                Spacer(modifier = Modifier.height(10.dp))
                StudioSwitchRow(
                    title = "Mostrar relógio e data",
                    subtitle = "Exibe a hora atual e o dia acima dos favoritos",
                    checked = preferences.showClock,
                    onCheckedChange = onShowClockChange,
                )
                if (preferences.showClock) {
                    HorizontalDivider(
                        color = StudioColors.Border,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                    StudioSwitchRow(
                        title = "Formato 24 horas",
                        subtitle = "Exibe 22:45 em vez de 10:45 PM",
                        checked = preferences.use24HourFormat,
                        onCheckedChange = onUse24HourChange,
                    )
                    HorizontalDivider(
                        color = StudioColors.Border,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                    StudioSwitchRow(
                        title = "Clima e próximo alarme",
                        subtitle = "Linha discreta abaixo da data (oculta automaticamente se indisponível)",
                        checked = preferences.showWidgets,
                        onCheckedChange = onShowWidgetsChange,
                    )
                    if (preferences.showWidgets && !widgets.hasLocationPermission) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(StudioColors.SurfaceHigh)
                                .border(1.dp, StudioColors.Border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Localização aproximada (opcional) para exibir o clima sem GPS ativo",
                                fontFamily = studioFont,
                                fontSize = 11.5.sp,
                                color = StudioColors.TextSecondary,
                                modifier = Modifier.weight(1f).padding(end = 10.dp),
                            )
                            Text(
                                text = "Ativar clima",
                                fontFamily = studioFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StudioColors.Accent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(StudioColors.Accent.copy(alpha = 0.14f))
                                    .clickable {
                                        locationPermissionLauncher.launch(
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // Search & Gestures Card
        item(key = "layout_search") {
            StudioCard {
                StudioCardTitleRow(
                    icon = Icons.Rounded.Search,
                    title = "Busca & Navegação Niagara",
                    subtitle = "Puxe para baixo sobre os favoritos para buscar • Deslize na borda A–Z (★ volta aos favoritos)",
                )
                Spacer(modifier = Modifier.height(10.dp))
                StudioSwitchRow(
                    title = "Mostrar lupa discreta no topo",
                    subtitle = "Opcional — puxar para baixo sobre os apps já abre a busca automaticamente",
                    checked = preferences.showSearchIcon,
                    onCheckedChange = onShowSearchIconChange,
                )
            }
        }

        // List Alignment & Density Card
        item(key = "layout_list") {
            StudioCard {
                StudioCardTitleRow(
                    icon = Icons.Rounded.ViewAgenda,
                    title = "Lista de Aplicativos",
                    subtitle = "Alinhamento visual e conforto de toque",
                )
                Spacer(modifier = Modifier.height(14.dp))
                StudioSubLabel("Alinhamento")
                StudioSegmentedRow(
                    options = ListAlignment.entries,
                    selected = preferences.listAlignment,
                    labelOf = { it.displayName },
                    onSelect = onListAlignmentChange,
                )
                Spacer(modifier = Modifier.height(14.dp))
                StudioSubLabel("Densidade / Espaçamento")
                StudioSegmentedRow(
                    options = ListDensity.entries,
                    selected = preferences.listDensity,
                    labelOf = { it.displayName },
                    onSelect = onListDensityChange,
                )
            }
        }
    }
}

// =================================================================================================
// TAB 4: APPS & SYSTEM ("Apps")
// =================================================================================================

@Composable
private fun AppsSystemStudioTab(
    favorites: List<AppInfo>,
    hiddenApps: List<AppInfo>,
    getAppIcon: (String) -> Drawable?,
    onRemoveFavorite: (AppInfo) -> Unit,
    onUnhideApp: (AppInfo) -> Unit,
    onRequestReset: () -> Unit,
) {
    val context = LocalContext.current
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Default Home Launcher Hero Card
        item(key = "apps_default_launcher") {
            val shape = RoundedCornerShape(20.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1E2235), Color(0xFF141822)),
                        ),
                    )
                    .border(1.dp, StudioColors.Accent.copy(alpha = 0.4f), shape)
                    .padding(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = CoreUiR.drawable.ic_solis_sun),
                        contentDescription = null,
                        modifier = Modifier.size(34.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Tela Inicial Padrão",
                            fontFamily = studioFont,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = StudioColors.TextPrimary,
                        )
                        Text(
                            text = "Use o Solis sempre que tocar no botão Home",
                            fontFamily = studioFont,
                            fontSize = 12.sp,
                            color = StudioColors.TextSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioColors.Accent,
                        contentColor = StudioColors.OnAccent,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Definir como Launcher Padrão",
                        fontFamily = studioFont,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.OnAccent,
                    )
                }
            }
        }

        // Favorites Management
        item(key = "apps_favorites") {
            StudioCard {
                StudioCardTitleRow(
                    icon = Icons.Rounded.Star,
                    title = "Favoritos (${favorites.size})",
                    subtitle = "Fixados no topo da tela inicial",
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (favorites.isEmpty()) {
                    Text(
                        text = "Nenhum favorito ainda. Pressione e segure qualquer app na tela inicial para fixá-lo no topo.",
                        fontFamily = studioFont,
                        fontSize = 13.sp,
                        color = StudioColors.TextSecondary,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        favorites.forEach { app ->
                            ManagedAppRow(
                                app = app,
                                icon = getAppIcon(app.packageName),
                                actionIcon = Icons.Rounded.Close,
                                actionLabel = "Remover",
                                onAction = { onRemoveFavorite(app) },
                            )
                        }
                    }
                }
            }
        }

        // Hidden Apps Management
        item(key = "apps_hidden") {
            StudioCard {
                StudioCardTitleRow(
                    icon = Icons.Rounded.Visibility,
                    title = "Apps Ocultos (${hiddenApps.size})",
                    subtitle = "Escondidos da lista principal, mas acessíveis pela busca",
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (hiddenApps.isEmpty()) {
                    Text(
                        text = "Nenhum app oculto no momento.",
                        fontFamily = studioFont,
                        fontSize = 13.sp,
                        color = StudioColors.TextSecondary,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        hiddenApps.forEach { app ->
                            ManagedAppRow(
                                app = app,
                                icon = getAppIcon(app.packageName),
                                actionIcon = Icons.Rounded.Visibility,
                                actionLabel = "Reexibir",
                                onAction = { onUnhideApp(app) },
                            )
                        }
                    }
                }
            }
        }

        // Reset Visual Defaults
        item(key = "apps_reset") {
            StudioCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onRequestReset),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioColors.Danger.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = StudioColors.Danger,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Restaurar visual padrão",
                            fontFamily = studioFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StudioColors.Danger,
                        )
                        Text(
                            text = "Redefine estilo, fonte, ícones e layout (mantém favoritos)",
                            fontFamily = studioFont,
                            fontSize = 12.sp,
                            color = StudioColors.TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

// =================================================================================================
// SHARED STUDIO UI PRIMITIVES
// =================================================================================================

@Composable
private fun StudioCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(StudioColors.Surface)
            .border(1.dp, StudioColors.Border, shape)
            .padding(16.dp),
    ) {
        content()
    }
}

@Composable
private fun StudioSectionHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            fontFamily = studioFont,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = StudioColors.TextPrimary,
        )
        Text(
            text = subtitle,
            fontFamily = studioFont,
            fontSize = 12.sp,
            color = StudioColors.TextSecondary,
        )
    }
}

@Composable
private fun StudioCardTitleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(StudioColors.SurfaceHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = StudioColors.Accent,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontFamily = studioFont,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = StudioColors.TextPrimary,
            )
            Text(
                text = subtitle,
                fontFamily = studioFont,
                fontSize = 12.sp,
                color = StudioColors.TextSecondary,
            )
        }
    }
}

@Composable
private fun StudioSubLabel(text: String) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    Text(
        text = text,
        fontFamily = studioFont,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = StudioColors.TextSecondary,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun <T> StudioSegmentedRow(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(StudioColors.Bg)
            .border(1.dp, StudioColors.Border, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) StudioColors.Accent else Color.Transparent)
                    .clickable { onSelect(option) }
                    .padding(vertical = 9.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = labelOf(option),
                    fontFamily = studioFont,
                    fontSize = 12.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) StudioColors.OnAccent else StudioColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun StudioSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                fontFamily = studioFont,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = StudioColors.TextPrimary,
            )
            Text(
                text = subtitle,
                fontFamily = studioFont,
                fontSize = 12.sp,
                color = StudioColors.TextSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = StudioColors.OnAccent,
                checkedTrackColor = StudioColors.Accent,
                uncheckedThumbColor = StudioColors.TextSecondary,
                uncheckedTrackColor = StudioColors.SurfaceHigh,
                uncheckedBorderColor = StudioColors.Border,
            ),
        )
    }
}

@Composable
private fun ManagedAppRow(
    app: AppInfo,
    icon: Drawable?,
    actionIcon: ImageVector,
    actionLabel: String,
    onAction: () -> Unit,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(StudioColors.SurfaceHigh)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconImage(
            packageKey = app.packageName,
            contentDescription = app.label,
            modifier = Modifier.size(30.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = app.label,
            fontFamily = studioFont,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = StudioColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(StudioColors.Surface)
                .clickable(onClick = onAction)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = actionIcon,
                contentDescription = actionLabel,
                tint = StudioColors.Accent,
                modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = actionLabel,
                fontFamily = studioFont,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = StudioColors.Accent,
            )
        }
    }
}
