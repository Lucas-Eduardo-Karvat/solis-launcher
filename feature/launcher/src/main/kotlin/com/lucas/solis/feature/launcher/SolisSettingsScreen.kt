package com.lucas.solis.feature.launcher

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.lucas.solis.core.model.AlphabetFontSize
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AlphabetWaveIntensity
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.ExternalIconPack
import com.lucas.solis.core.model.FavoriteFolder
import com.lucas.solis.core.model.GeocodedCity
import com.lucas.solis.core.model.HomeWidgetSnapshot
import com.lucas.solis.core.model.IconSizeScale
import com.lucas.solis.core.model.IconVisualStyle
import com.lucas.solis.core.model.LauncherFont
import com.lucas.solis.core.model.LauncherPreferences
import com.lucas.solis.core.model.LauncherStylePreset
import com.lucas.solis.core.model.ListAlignment
import com.lucas.solis.core.model.ListDensity
import com.lucas.solis.core.model.MindfulCardPlacement
import com.lucas.solis.core.model.TextSizeScale
import com.lucas.solis.core.model.WallpaperStyle
import com.lucas.solis.core.ui.ExternalIconPackManager
import com.lucas.solis.core.ui.LocalSolisPalette
import com.lucas.solis.core.ui.StyledAppIcon
import com.lucas.solis.core.ui.WallpaperMiniPreview
import com.lucas.solis.core.ui.importCustomWallpaperFromUri
import com.lucas.solis.core.ui.resolveSolisPalette
import com.lucas.solis.core.ui.toFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import com.lucas.solis.core.ui.R as CoreUiR

private object StudioColors {
    val Bg = Color(0xFF0A0C10)
    val Surface = Color(0xFF131720)
    val SurfaceSubtle = Color(0xFF191F2C)
    val Border = Color(0xFF202737)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val Accent = Color(0xFFFFB84D)
    val OnAccent = Color(0xFF1F1300)
    val Success = Color(0xFF34D399)
    val Danger = Color(0xFFF87171)
}

private enum class StudioTab(val label: String, val icon: ImageVector) {
    STYLES("Estilos", Icons.Rounded.AutoAwesome),
    FAVORITES("Favoritos", Icons.Rounded.Star),
    VISUAL("Visual", Icons.Rounded.Palette),
    SETTINGS("Ajustes", Icons.Rounded.Tune),
}

/**
 * Clean, calm, low-noise Solis Launcher settings studio:
 * - **Estilos**: interactive swipeable phone-mockup slide carousel.
 * - **Favoritos**: 1-tap add/remove/reorder favorite apps with instant search.
 * - **Visual**: uncluttered wallpaper, icons, font, and size controls.
 * - **Ajustes**: grouped minimalist rows for Alphabet customization, Home screen, and System.
 */
@Composable
fun SolisSettingsScreen(
    preferences: LauncherPreferences,
    widgets: HomeWidgetSnapshot,
    allApps: List<AppInfo>,
    sampleApps: List<AppInfo>,
    favorites: List<AppInfo>,
    hiddenApps: List<AppInfo>,
    onApplyPreset: (LauncherStylePreset) -> Unit,
    onWallpaperChange: (WallpaperStyle) -> Unit,
    onCustomWallpaperImported: () -> Unit,
    onIconStyleChange: (IconVisualStyle) -> Unit,
    onExternalIconPackChange: (String) -> Unit,
    onFontChange: (LauncherFont) -> Unit,
    onTextSizeChange: (TextSizeScale) -> Unit,
    onIconSizeChange: (IconSizeScale) -> Unit,
    onAlphabetAlwaysVisibleChange: (Boolean) -> Unit,
    onAlphabetSideChange: (AlphabetSide) -> Unit,
    onAlphabetFontSizeChange: (AlphabetFontSize) -> Unit,
    onAlphabetWaveIntensityChange: (AlphabetWaveIntensity) -> Unit,
    onShowAlphabetBubbleChange: (Boolean) -> Unit,
    onAlphabetHapticsChange: (Boolean) -> Unit,
    onShowClockChange: (Boolean) -> Unit,
    onShowWidgetsChange: (Boolean) -> Unit,
    onShowCalendarWidgetChange: (Boolean) -> Unit,
    onRefreshCalendar: () -> Unit,
    onShowMindfulUsageCardChange: (Boolean) -> Unit,
    onMindfulCardPlacementChange: (MindfulCardPlacement) -> Unit,
    onOpenUsageAccessSettings: () -> Unit,
    onShowNotificationBadgesChange: (Boolean) -> Unit,
    onShowMediaMiniPlayerChange: (Boolean) -> Unit,
    onWeatherUseFixedLocationChange: (Boolean) -> Unit,
    onSearchWeatherCities: suspend (String) -> List<GeocodedCity>,
    onSelectWeatherCity: (GeocodedCity) -> Unit,
    onRefreshWeather: () -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
    onShowSearchIconChange: (Boolean) -> Unit,
    onListAlignmentChange: (ListAlignment) -> Unit,
    onListDensityChange: (ListDensity) -> Unit,
    onToggleFavorite: (AppInfo) -> Unit,
    onMoveFavorite: (AppInfo, Boolean) -> Unit,
    onSaveFolder: (FavoriteFolder) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onExportBackupJson: () -> String,
    onImportBackupJson: suspend (String) -> Boolean,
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
        // Minimal clean top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Voltar",
                    tint = StudioColors.TextPrimary,
                )
            }
            Text(
                text = "Solis",
                fontFamily = studioFont,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = StudioColors.TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = StudioTab.entries[selectedTabIndex].label,
                fontFamily = studioFont,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = StudioColors.TextSecondary,
                modifier = Modifier.padding(end = 12.dp),
            )
        }

        // Tab content
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (StudioTab.entries[selectedTabIndex]) {
                StudioTab.STYLES -> StylesSlideTab(
                    preferences = preferences,
                    sampleApps = sampleApps,
                    onApplyPreset = onApplyPreset,
                )

                StudioTab.FAVORITES -> FavoritesManagerTab(
                    allApps = allApps,
                    favorites = favorites,
                    folders = preferences.favoriteFolders,
                    hiddenApps = hiddenApps,
                    iconStyle = preferences.iconStyle,
                    onToggleFavorite = onToggleFavorite,
                    onMoveFavorite = onMoveFavorite,
                    onSaveFolder = onSaveFolder,
                    onDeleteFolder = onDeleteFolder,
                    onUnhideApp = onUnhideApp,
                )

                StudioTab.VISUAL -> VisualStudioTab(
                    preferences = preferences,
                    sampleApps = sampleApps,
                    onWallpaperChange = onWallpaperChange,
                    onCustomWallpaperImported = onCustomWallpaperImported,
                    onIconStyleChange = onIconStyleChange,
                    onExternalIconPackChange = onExternalIconPackChange,
                    onFontChange = onFontChange,
                    onTextSizeChange = onTextSizeChange,
                    onIconSizeChange = onIconSizeChange,
                )

                StudioTab.SETTINGS -> SettingsStudioTab(
                    preferences = preferences,
                    widgets = widgets,
                    onAlphabetAlwaysVisibleChange = onAlphabetAlwaysVisibleChange,
                    onAlphabetSideChange = onAlphabetSideChange,
                    onAlphabetFontSizeChange = onAlphabetFontSizeChange,
                    onAlphabetWaveIntensityChange = onAlphabetWaveIntensityChange,
                    onShowAlphabetBubbleChange = onShowAlphabetBubbleChange,
                    onAlphabetHapticsChange = onAlphabetHapticsChange,
                    onShowClockChange = onShowClockChange,
                    onShowWidgetsChange = onShowWidgetsChange,
                    onShowCalendarWidgetChange = onShowCalendarWidgetChange,
                    onRefreshCalendar = onRefreshCalendar,
                    onShowMindfulUsageCardChange = onShowMindfulUsageCardChange,
                    onMindfulCardPlacementChange = onMindfulCardPlacementChange,
                    onOpenUsageAccessSettings = onOpenUsageAccessSettings,
                    onShowNotificationBadgesChange = onShowNotificationBadgesChange,
                    onShowMediaMiniPlayerChange = onShowMediaMiniPlayerChange,
                    onWeatherUseFixedLocationChange = onWeatherUseFixedLocationChange,
                    onSearchWeatherCities = onSearchWeatherCities,
                    onSelectWeatherCity = onSelectWeatherCity,
                    onRefreshWeather = onRefreshWeather,
                    onUse24HourChange = onUse24HourChange,
                    onShowSearchIconChange = onShowSearchIconChange,
                    onListAlignmentChange = onListAlignmentChange,
                    onListDensityChange = onListDensityChange,
                    onExportBackupJson = onExportBackupJson,
                    onImportBackupJson = onImportBackupJson,
                    onRequestReset = { showResetConfirm = true },
                )
            }
        }

        // Clean 4-tab bottom navigation
        HorizontalDivider(color = StudioColors.Border, thickness = 0.75.dp)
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
                            modifier = Modifier.size(21.dp),
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            fontFamily = studioFont,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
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
                    text = "Estilo, wallpaper, alfabeto e layout voltam ao padrão. Seus favoritos continuam salvos.",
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
// TAB 1: ESTILOS (Interactive Phone-Mockup Slide Carousel — preserved & decluttered)
// =================================================================================================

@Composable
private fun StylesSlideTab(
    preferences: LauncherPreferences,
    sampleApps: List<AppInfo>,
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
            .padding(top = 6.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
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
                        alpha = lerp(0.52f, 1.0f, 1f - pageOffset)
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

        // Slide indicator dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            presets.forEachIndexed { idx, _ ->
                val selected = idx == pagerState.currentPage
                val width by animateDpAsState(
                    targetValue = if (selected) 20.dp else 6.dp,
                    animationSpec = tween(200),
                    label = "dotWidth",
                )
                val color by animateColorAsState(
                    targetValue = if (selected) StudioColors.Accent else Color(0xFF334155),
                    animationSpec = tween(200),
                    label = "dotColor",
                )
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(color)
                        .clickable { scope.launch { pagerState.animateScrollToPage(idx) } },
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = currentPreset.displayName,
                fontFamily = studioFont,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = StudioColors.TextPrimary,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = currentPreset.subtitle,
                fontFamily = studioFont,
                fontSize = 13.sp,
                color = StudioColors.TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (isCurrentApplied) {
                OutlinedButton(
                    onClick = {},
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioColors.Success.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = StudioColors.Success.copy(alpha = 0.10f),
                        contentColor = StudioColors.Success,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Estilo ativo",
                        fontFamily = studioFont,
                        fontSize = 14.5.sp,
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
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioColors.Accent,
                        contentColor = StudioColors.OnAccent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text(
                        text = "Aplicar ${currentPreset.displayName}",
                        fontFamily = studioFont,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioColors.OnAccent,
                    )
                }
            }
        }
    }
}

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
    val outerShape = RoundedCornerShape(28.dp)
    val screenShape = RoundedCornerShape(23.dp)
    val frameBorder = if (isApplied) StudioColors.Accent else Color(0xFF283144)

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
                .border(if (isApplied) 2.dp else 1.2.dp, frameBorder, outerShape)
                .clickable(onClick = onClick)
                .padding(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(screenShape),
            ) {
                WallpaperMiniPreview(
                    wallpaperStyle = preset.defaultWallpaper,
                    modifier = Modifier.fillMaxSize(),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 14.dp, end = 22.dp, top = 28.dp, bottom = 14.dp),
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
                }

                // Subtle borderless ★ A-Z ☀ preview along right edge
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    listOf("★", "A", "G", "S", "☀").forEach { symbol ->
                        Text(
                            text = symbol,
                            fontSize = if (symbol == "★" || symbol == "☀") 7.sp else 6.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (symbol == "★" || symbol == "☀") {
                                previewPalette.accent
                            } else {
                                previewPalette.textPrimary.copy(alpha = 0.72f)
                            },
                        )
                    }
                }

                if (isApplied) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 10.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(StudioColors.Accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Ativo",
                            tint = StudioColors.OnAccent,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
        }
    }
}

// =================================================================================================
// TAB 2: FAVORITOS (Dead-simple 1-tap Add / Remove / Reorder + Hidden Apps)
// =================================================================================================

@Composable
private fun FavoritesManagerTab(
    allApps: List<AppInfo>,
    favorites: List<AppInfo>,
    folders: List<FavoriteFolder>,
    hiddenApps: List<AppInfo>,
    iconStyle: IconVisualStyle,
    onToggleFavorite: (AppInfo) -> Unit,
    onMoveFavorite: (AppInfo, Boolean) -> Unit,
    onSaveFolder: (FavoriteFolder) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onUnhideApp: (AppInfo) -> Unit,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    val haptics = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }
    var editingFolder by remember { mutableStateOf<FavoriteFolder?>(null) }
    var creatingNewFolder by remember { mutableStateOf(false) }

    val favoritePackages = remember(favorites) { favorites.mapTo(HashSet()) { it.preferenceKey } }
    val trimmed = query.trim()

    val nonFavoriteApps = remember(allApps, favoritePackages, trimmed) {
        allApps.filter { app ->
            app.preferenceKey !in favoritePackages &&
                (trimmed.isEmpty() || app.label.contains(trimmed, ignoreCase = true))
        }
    }
    val filteredFavorites = remember(favorites, trimmed) {
        if (trimmed.isEmpty()) favorites else favorites.filter { it.label.contains(trimmed, ignoreCase = true) }
    }
    val effectiveIconStyle = if (iconStyle == IconVisualStyle.HIDDEN) IconVisualStyle.ORIGINAL else iconStyle

    Column(modifier = Modifier.fillMaxSize()) {
        // Instant search box
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(
                    text = "Buscar app para favoritar...",
                    fontFamily = studioFont,
                    fontSize = 14.sp,
                    color = StudioColors.TextSecondary,
                )
            },
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = StudioColors.TextSecondary,
                    modifier = Modifier.size(19.dp),
                )
            },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { query = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Limpar",
                            tint = StudioColors.TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            } else {
                null
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = StudioColors.Surface,
                unfocusedContainerColor = StudioColors.Surface,
                focusedBorderColor = StudioColors.Accent.copy(alpha = 0.7f),
                unfocusedBorderColor = StudioColors.Border,
                focusedTextColor = StudioColors.TextPrimary,
                unfocusedTextColor = StudioColors.TextPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (trimmed.isEmpty()) {
                item(key = "folders_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionLabel(
                            text = "PASTAS NA TELA INICIAL (${folders.size})",
                            modifier = Modifier.weight(1f),
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioColors.Accent.copy(alpha = 0.16f))
                                .clickable { creatingNewFolder = true }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CreateNewFolder,
                                contentDescription = null,
                                tint = StudioColors.Accent,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Nova pasta",
                                fontFamily = studioFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = StudioColors.Accent,
                            )
                        }
                    }
                }

                items(folders, key = { "studio_folder_${it.id}" }) { folder ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioColors.Surface)
                            .clickable { editingFolder = folder }
                            .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = null,
                            tint = StudioColors.Accent,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = folder.name,
                                fontFamily = studioFont,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = StudioColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${folder.memberKeys.size} apps • toque para editar",
                                fontFamily = studioFont,
                                fontSize = 11.5.sp,
                                color = StudioColors.TextSecondary,
                            )
                        }
                        IconButton(
                            onClick = { onDeleteFolder(folder.id) },
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Excluir pasta",
                                tint = StudioColors.Danger,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }

                item(key = "folders_spacer") {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            item(key = "fav_header") {
                SectionLabel("FAVORITOS NA TELA INICIAL (${favorites.size})")
            }

            if (filteredFavorites.isEmpty()) {
                item(key = "fav_empty") {
                    Text(
                        text = if (trimmed.isEmpty()) {
                            "Toque em qualquer app abaixo para fixá-lo nos favoritos."
                        } else {
                            "Nenhum favorito encontrado para \"$trimmed\"."
                        },
                        fontFamily = studioFont,
                        fontSize = 13.sp,
                        color = StudioColors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                    )
                }
            } else {
                itemsIndexed(
                    items = filteredFavorites,
                    key = { _, app -> "pinned_${app.componentKey}" },
                ) { index, app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioColors.Surface)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleFavorite(app)
                            }
                            .padding(start = 12.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StyledAppIcon(
                            contentDescription = app.label,
                            iconStyle = effectiveIconStyle,
                            sizeDp = 30,
                            packageKey = app.packageName,
                            label = app.label,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = app.label,
                            fontFamily = studioFont,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = StudioColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (trimmed.isEmpty() && filteredFavorites.size > 1) {
                            IconButton(
                                onClick = { onMoveFavorite(app, true) },
                                enabled = index > 0,
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = "Subir",
                                    tint = if (index > 0) StudioColors.TextSecondary else StudioColors.Border,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            IconButton(
                                onClick = { onMoveFavorite(app, false) },
                                enabled = index < filteredFavorites.lastIndex,
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Descer",
                                    tint = if (index < filteredFavorites.lastIndex) StudioColors.TextSecondary else StudioColors.Border,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleFavorite(app)
                            },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Remover dos favoritos",
                                tint = StudioColors.Accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            item(key = "all_apps_header") {
                Spacer(modifier = Modifier.height(14.dp))
                SectionLabel("TOQUE PARA ADICIONAR (${nonFavoriteApps.size})")
            }

            items(
                items = nonFavoriteApps,
                key = { "pick_${it.componentKey}" },
            ) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleFavorite(app)
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StyledAppIcon(
                        contentDescription = app.label,
                        iconStyle = effectiveIconStyle,
                        sizeDp = 30,
                        packageKey = app.packageName,
                        label = app.label,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = app.label,
                        fontFamily = studioFont,
                        fontSize = 14.5.sp,
                        color = StudioColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.StarOutline,
                        contentDescription = "Favoritar",
                        tint = StudioColors.TextSecondary.copy(alpha = 0.65f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            if (hiddenApps.isNotEmpty() && trimmed.isEmpty()) {
                item(key = "hidden_header") {
                    Spacer(modifier = Modifier.height(16.dp))
                    SectionLabel("APPS OCULTOS (${hiddenApps.size})")
                }
                items(
                    items = hiddenApps,
                    key = { "hidden_${it.componentKey}" },
                ) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioColors.Surface)
                            .clickable { onUnhideApp(app) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StyledAppIcon(
                            contentDescription = app.label,
                            iconStyle = effectiveIconStyle,
                            sizeDp = 28,
                            packageKey = app.packageName,
                            label = app.label,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = app.label,
                            fontFamily = studioFont,
                            fontSize = 14.sp,
                            color = StudioColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = "Mostrar",
                            tint = StudioColors.Accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Mostrar",
                            fontFamily = studioFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StudioColors.Accent,
                        )
                    }
                }
            }

            item(key = "fav_bottom_pad") {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    val folderBeingEdited = editingFolder ?: if (creatingNewFolder) {
        FavoriteFolder(
            id = "folder_${System.currentTimeMillis()}",
            name = "",
            memberKeys = emptyList(),
        )
    } else {
        null
    }

    if (folderBeingEdited != null) {
        FolderEditorDialog(
            initial = folderBeingEdited,
            allApps = allApps,
            iconStyle = effectiveIconStyle,
            onSave = { updated ->
                onSaveFolder(updated)
                editingFolder = null
                creatingNewFolder = false
            },
            onDismiss = {
                editingFolder = null
                creatingNewFolder = false
            },
        )
    }
}

@Composable
private fun FolderEditorDialog(
    initial: FavoriteFolder,
    allApps: List<AppInfo>,
    iconStyle: IconVisualStyle,
    onSave: (FavoriteFolder) -> Unit,
    onDismiss: () -> Unit,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    var name by remember(initial) { mutableStateOf(initial.name) }
    var selectedKeys by remember(initial) { mutableStateOf(initial.memberKeys.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioColors.Surface,
        titleContentColor = StudioColors.TextPrimary,
        title = {
            Text(
                text = if (initial.name.isBlank()) "Nova pasta nos favoritos" else "Editar pasta",
                fontFamily = studioFont,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Nome da pasta (ex: Bancos)", color = StudioColors.TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioColors.Bg,
                        unfocusedContainerColor = StudioColors.Bg,
                        focusedBorderColor = StudioColors.Accent,
                        unfocusedBorderColor = StudioColors.Border,
                        focusedTextColor = StudioColors.TextPrimary,
                        unfocusedTextColor = StudioColors.TextPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = "Escolha os apps (${selectedKeys.size} selecionados):",
                    fontFamily = studioFont,
                    fontSize = 12.sp,
                    color = StudioColors.TextSecondary,
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(StudioColors.Bg)
                        .border(0.75.dp, StudioColors.Border, RoundedCornerShape(12.dp)),
                    contentPadding = PaddingValues(6.dp),
                ) {
                    items(allApps, key = { "fpick_${it.componentKey}" }) { app ->
                        val checked = app.preferenceKey in selectedKeys
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedKeys = if (checked) {
                                        selectedKeys - app.preferenceKey
                                    } else {
                                        selectedKeys + app.preferenceKey
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StyledAppIcon(
                                contentDescription = null,
                                iconStyle = iconStyle,
                                sizeDp = 24,
                                packageKey = app.preferenceKey,
                                label = app.label,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = app.label,
                                fontFamily = studioFont,
                                fontSize = 13.5.sp,
                                color = StudioColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Add,
                                contentDescription = null,
                                tint = if (checked) StudioColors.Accent else StudioColors.TextSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = StudioColors.TextSecondary)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val orderedMembers = allApps
                        .map { it.preferenceKey }
                        .filter { it in selectedKeys }
                    onSave(
                        initial.copy(
                            name = name.trim(),
                            memberKeys = orderedMembers,
                        ),
                    )
                },
                enabled = name.trim().isNotEmpty() && selectedKeys.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioColors.Accent,
                    contentColor = StudioColors.OnAccent,
                ),
            ) {
                Text("Salvar")
            }
        },
    )
}

// =================================================================================================
// TAB 3: VISUAL (Uncluttered Wallpaper, Icons, Font, and Proportions)
// =================================================================================================

@Composable
private fun VisualStudioTab(
    preferences: LauncherPreferences,
    sampleApps: List<AppInfo>,
    onWallpaperChange: (WallpaperStyle) -> Unit,
    onCustomWallpaperImported: () -> Unit,
    onIconStyleChange: (IconVisualStyle) -> Unit,
    onExternalIconPackChange: (String) -> Unit,
    onFontChange: (LauncherFont) -> Unit,
    onTextSizeChange: (TextSizeScale) -> Unit,
    onIconSizeChange: (IconSizeScale) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    val previewIconApps = remember(sampleApps) { sampleApps.take(2) }
    var installedIconPacks by remember { mutableStateOf<List<ExternalIconPack>>(emptyList()) }
    LaunchedEffect(Unit) {
        installedIconPacks = ExternalIconPackManager.discoverIconPacks(context)
    }
    val darkPreviewPalette = remember {
        resolveSolisPalette(LauncherStylePreset.SOLIS_HORIZON, WallpaperStyle.SOLIS_HORIZON)
    }
    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val imported = importCustomWallpaperFromUri(context, uri)
                if (imported) {
                    onCustomWallpaperImported()
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Wallpapers
        item(key = "visual_wallpapers") {
            Column {
                SectionLabel("WALLPAPER", modifier = Modifier.padding(horizontal = 18.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(WallpaperStyle.entries, key = { it.name }) { style ->
                        val selected = preferences.wallpaperStyle == style
                        Column(
                            modifier = Modifier
                                .width(82.dp)
                                .clickable {
                                    if (style == WallpaperStyle.CUSTOM_GALLERY) {
                                        galleryPicker.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly,
                                            ),
                                        )
                                    } else {
                                        onWallpaperChange(style)
                                    }
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(82.dp)
                                    .height(116.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) StudioColors.Accent else StudioColors.Border,
                                        shape = RoundedCornerShape(14.dp),
                                    ),
                            ) {
                                WallpaperMiniPreview(
                                    wallpaperStyle = style,
                                    customWallpaperVersion = preferences.customWallpaperVersion,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(5.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(StudioColors.Accent),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = StudioColors.OnAccent,
                                            modifier = Modifier.size(12.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(5.dp))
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

        // Icon Styles
        item(key = "visual_icons") {
            Column {
                SectionLabel("ÍCONES", modifier = Modifier.padding(horizontal = 18.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(IconVisualStyle.entries, key = { it.name }) { style ->
                        val selected = preferences.externalIconPackPackage.isBlank() && preferences.iconStyle == style
                        val cardShape = RoundedCornerShape(14.dp)

                        Column(
                            modifier = Modifier
                                .width(104.dp)
                                .clickable { onIconStyleChange(style) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CompositionLocalProvider(LocalSolisPalette provides darkPreviewPalette) {
                                Box(
                                    modifier = Modifier
                                        .width(104.dp)
                                        .height(68.dp)
                                        .clip(cardShape)
                                        .background(StudioColors.Surface)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) StudioColors.Accent else StudioColors.Border,
                                            shape = cardShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (style == IconVisualStyle.HIDDEN) {
                                        Text(
                                            text = "Aa",
                                            fontFamily = studioFont,
                                            fontSize = 20.sp,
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
                                                        sizeDp = 30,
                                                        packageKey = app.packageName,
                                                        label = app.label,
                                                    )
                                                }
                                            } else {
                                                StyledAppIcon(
                                                    fallbackVectorRes = CoreUiR.drawable.ic_solis_sun,
                                                    contentDescription = null,
                                                    iconStyle = style,
                                                    sizeDp = 30,
                                                    packageKey = "com.lucas.solis",
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(5.dp))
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

                    items(installedIconPacks, key = { "pack_${it.packageName}" }) { pack ->
                        val selected = preferences.externalIconPackPackage == pack.packageName
                        val cardShape = RoundedCornerShape(14.dp)
                        Column(
                            modifier = Modifier
                                .width(104.dp)
                                .clickable { onExternalIconPackChange(pack.packageName) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(104.dp)
                                    .height(68.dp)
                                    .clip(cardShape)
                                    .background(StudioColors.Surface)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) StudioColors.Accent else StudioColors.Border,
                                        shape = cardShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    previewIconApps.forEach { app ->
                                        StyledAppIcon(
                                            contentDescription = null,
                                            iconStyle = IconVisualStyle.ORIGINAL,
                                            externalIconPackPackage = pack.packageName,
                                            sizeDp = 30,
                                            packageKey = app.preferenceKey,
                                            label = app.label,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = pack.label,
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
                if (installedIconPacks.isEmpty()) {
                    Text(
                        text = "Pacotes de ícones instalados da Play Store aparecem automaticamente aqui.",
                        fontFamily = studioFont,
                        fontSize = 11.5.sp,
                        color = StudioColors.TextSecondary.copy(alpha = 0.75f),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Fonts
        item(key = "visual_fonts") {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                SectionLabel("FONTE")
                CleanGroupBox {
                    LauncherFont.entries.forEachIndexed { idx, font ->
                        val selected = preferences.fontStyle == font
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onFontChange(font) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Aa",
                                fontFamily = font.toFontFamily(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) StudioColors.Accent else StudioColors.TextSecondary,
                                modifier = Modifier.width(38.dp),
                            )
                            Text(
                                text = font.displayName,
                                fontFamily = font.toFontFamily(),
                                fontSize = 14.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = StudioColors.TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selecionada",
                                    tint = StudioColors.Accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        if (idx < LauncherFont.entries.lastIndex) {
                            GroupDivider()
                        }
                    }
                }
            }
        }

        // Sizes
        item(key = "visual_sizes") {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                SectionLabel("TAMANHOS")
                CleanGroupBox {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        LabeledSegmentedControl(
                            label = "Texto dos apps",
                            options = TextSizeScale.entries,
                            selected = preferences.textSizeScale,
                            labelOf = { it.displayName },
                            onSelect = onTextSizeChange,
                        )
                        LabeledSegmentedControl(
                            label = "Tamanho dos ícones",
                            options = IconSizeScale.entries,
                            selected = preferences.iconSizeScale,
                            labelOf = { it.displayName },
                            onSelect = onIconSizeChange,
                        )
                    }
                }
            }
        }
    }
}

// =================================================================================================
// TAB 4: AJUSTES (Clean grouped Alphabet customization + Home + System)
// =================================================================================================

@Composable
private fun SettingsStudioTab(
    preferences: LauncherPreferences,
    widgets: HomeWidgetSnapshot,
    onAlphabetAlwaysVisibleChange: (Boolean) -> Unit,
    onAlphabetSideChange: (AlphabetSide) -> Unit,
    onAlphabetFontSizeChange: (AlphabetFontSize) -> Unit,
    onAlphabetWaveIntensityChange: (AlphabetWaveIntensity) -> Unit,
    onShowAlphabetBubbleChange: (Boolean) -> Unit,
    onAlphabetHapticsChange: (Boolean) -> Unit,
    onShowClockChange: (Boolean) -> Unit,
    onShowWidgetsChange: (Boolean) -> Unit,
    onShowCalendarWidgetChange: (Boolean) -> Unit,
    onRefreshCalendar: () -> Unit,
    onShowMindfulUsageCardChange: (Boolean) -> Unit,
    onMindfulCardPlacementChange: (MindfulCardPlacement) -> Unit,
    onOpenUsageAccessSettings: () -> Unit,
    onShowNotificationBadgesChange: (Boolean) -> Unit,
    onShowMediaMiniPlayerChange: (Boolean) -> Unit,
    onWeatherUseFixedLocationChange: (Boolean) -> Unit,
    onSearchWeatherCities: suspend (String) -> List<GeocodedCity>,
    onSelectWeatherCity: (GeocodedCity) -> Unit,
    onRefreshWeather: () -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
    onShowSearchIconChange: (Boolean) -> Unit,
    onListAlignmentChange: (ListAlignment) -> Unit,
    onListDensityChange: (ListDensity) -> Unit,
    onExportBackupJson: () -> String,
    onImportBackupJson: suspend (String) -> Boolean,
    onRequestReset: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    var showCityPicker by remember { mutableStateOf(false) }
    var backupStatusMessage by remember { mutableStateOf<String?>(null) }
    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            val saved = runCatching {
                val json = onExportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                true
            }.getOrDefault(false)
            backupStatusMessage = if (saved) "Backup exportado com sucesso!" else "Falha ao exportar backup."
        }
    }
    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                val ok = raw != null && onImportBackupJson(raw)
                backupStatusMessage = if (ok) "Backup restaurado com sucesso!" else "Arquivo de backup inválido."
            }
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onRefreshWeather()
    }
    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onRefreshCalendar()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Alphabet Customization
        item(key = "settings_alphabet") {
            Column {
                SectionLabel("BARRA ALFABÉTICA")
                CleanGroupBox {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        LabeledSegmentedControl(
                            label = "Lado da barra",
                            options = listOf(AlphabetSide.LEFT, AlphabetSide.RIGHT),
                            selected = preferences.alphabetSide,
                            labelOf = { if (it == AlphabetSide.LEFT) "Esquerda" else "Direita" },
                            onSelect = onAlphabetSideChange,
                        )
                        LabeledSegmentedControl(
                            label = "Tamanho das letras",
                            options = AlphabetFontSize.entries,
                            selected = preferences.alphabetFontSize,
                            labelOf = { it.displayName },
                            onSelect = onAlphabetFontSizeChange,
                        )
                        LabeledSegmentedControl(
                            label = "Efeito de onda",
                            options = AlphabetWaveIntensity.entries,
                            selected = preferences.alphabetWaveIntensity,
                            labelOf = { it.displayName },
                            onSelect = onAlphabetWaveIntensityChange,
                        )
                    }
                    GroupDivider()
                    CleanSwitchRow(
                        title = "Sempre visível",
                        checked = preferences.alphabetAlwaysVisible,
                        onCheckedChange = onAlphabetAlwaysVisibleChange,
                    )
                    GroupDivider()
                    CleanSwitchRow(
                        title = "Bolha flutuante da letra",
                        checked = preferences.showAlphabetBubble,
                        onCheckedChange = onShowAlphabetBubbleChange,
                    )
                    GroupDivider()
                    CleanSwitchRow(
                        title = "Vibração ao trocar de letra",
                        checked = preferences.alphabetHapticsEnabled,
                        onCheckedChange = onAlphabetHapticsChange,
                    )
                }
            }
        }

        // Home Screen & Widgets
        item(key = "settings_home") {
            Column {
                SectionLabel("TELA INICIAL")
                CleanGroupBox {
                    CleanSwitchRow(
                        title = "Relógio e data",
                        checked = preferences.showClock,
                        onCheckedChange = onShowClockChange,
                    )
                    if (preferences.showClock) {
                        GroupDivider()
                        CleanSwitchRow(
                            title = "Formato 24 horas",
                            checked = preferences.use24HourFormat,
                            onCheckedChange = onUse24HourChange,
                        )
                        GroupDivider()
                        CleanSwitchRow(
                            title = "Clima e próximo alarme",
                            subtitle = when {
                                preferences.weatherUseFixedLocation && preferences.weatherCityName.isNotBlank() ->
                                    "Cidade fixa: ${preferences.weatherCityName} (0% GPS)"
                                preferences.weatherUseFixedLocation ->
                                    "Defina sua cidade fixa abaixo (0% GPS)"
                                widgets.hasLocationPermission ->
                                    "Localização automática ativa"
                                else ->
                                    "Alarme ativo • clima opcional"
                            },
                            checked = preferences.showWidgets,
                            onCheckedChange = onShowWidgetsChange,
                        )
                        if (preferences.showWidgets) {
                            GroupDivider()
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                LabeledSegmentedControl(
                                    label = "Localização do clima",
                                    options = listOf(true, false),
                                    selected = preferences.weatherUseFixedLocation,
                                    labelOf = { if (it) "Cidade fixa (0% GPS)" else "Automática" },
                                    onSelect = onWeatherUseFixedLocationChange,
                                )
                            }
                            if (preferences.weatherUseFixedLocation) {
                                val cityDisplay = if (preferences.weatherCityName.isNotBlank()) {
                                    val tempSuffix = widgets.weather?.let { " · ${it.temperatureCelsius}°" }.orEmpty()
                                    "${preferences.weatherCityName}$tempSuffix"
                                } else {
                                    "Escolher cidade..."
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showCityPicker = true }
                                        .padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = StudioColors.Accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Cidade",
                                        fontFamily = studioFont,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = StudioColors.TextPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = cityDisplay,
                                        fontFamily = studioFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = StudioColors.Accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = StudioColors.Accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            } else if (!widgets.hasLocationPermission) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            locationPermissionLauncher.launch(
                                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                            )
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Permitir localização aproximada (sem GPS)",
                                        fontFamily = studioFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = StudioColors.Accent,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = StudioColors.Accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            GroupDivider()
                            CleanSwitchRow(
                                title = "Agenda de hoje",
                                subtitle = if (widgets.hasCalendarPermission) {
                                    "Mostra próximo compromisso abaixo da data"
                                } else {
                                    "Opcional • exibe próximo evento de hoje"
                                },
                                checked = preferences.showCalendarWidget,
                                onCheckedChange = onShowCalendarWidgetChange,
                            )
                            if (preferences.showCalendarWidget && !widgets.hasCalendarPermission) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            calendarPermissionLauncher.launch(
                                                Manifest.permission.READ_CALENDAR,
                                            )
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Ativar permissão de Agenda",
                                        fontFamily = studioFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = StudioColors.Accent,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = StudioColors.Accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                    GroupDivider()
                    CleanSwitchRow(
                        title = "Botão de lupa no topo",
                        subtitle = "Puxar para baixo já abre a busca",
                        checked = preferences.showSearchIcon,
                        onCheckedChange = onShowSearchIconChange,
                    )
                    GroupDivider()
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        LabeledSegmentedControl(
                            label = "Alinhamento",
                            options = ListAlignment.entries,
                            selected = preferences.listAlignment,
                            labelOf = { it.displayName },
                            onSelect = onListAlignmentChange,
                        )
                        LabeledSegmentedControl(
                            label = "Espaçamento",
                            options = ListDensity.entries,
                            selected = preferences.listDensity,
                            labelOf = { it.displayName },
                            onSelect = onListDensityChange,
                        )
                    }
                }
            }
        }

        // Mindful Usage (Bem-estar Digital)
        item(key = "settings_mindful") {
            Column {
                SectionLabel("USO CONSCIENTE")
                CleanGroupBox {
                    CleanSwitchRow(
                        title = "Card de uso diário (Top 3 apps)",
                        subtitle = if (widgets.hasUsagePermission) {
                            "Ativo • mostra total do dia com barrinhas animadas"
                        } else {
                            "Opcional • requer acesso ao uso do Android"
                        },
                        checked = preferences.showMindfulUsageCard,
                        onCheckedChange = onShowMindfulUsageCardChange,
                    )
                    if (preferences.showMindfulUsageCard) {
                        GroupDivider()
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LabeledSegmentedControl(
                                label = "Onde exibir o card",
                                options = MindfulCardPlacement.entries,
                                selected = preferences.mindfulCardPlacement,
                                labelOf = { it.displayName },
                                onSelect = onMindfulCardPlacementChange,
                            )
                        }
                        if (!widgets.hasUsagePermission) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenUsageAccessSettings)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Conceder Acesso ao Uso no Android",
                                    fontFamily = studioFont,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = StudioColors.Accent,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = StudioColors.Accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Notifications & Media Mini-Player
        item(key = "settings_notifications_media") {
            Column {
                SectionLabel("NOTIFICAÇÕES E MÍDIA")
                CleanGroupBox {
                    CleanSwitchRow(
                        title = "Badges e prévia nos favoritos",
                        subtitle = if (widgets.hasNotificationPermission) {
                            "100% local • mostra contagem e prévia discreta"
                        } else {
                            "Opcional • requer acesso a notificações"
                        },
                        checked = preferences.showNotificationBadges,
                        onCheckedChange = onShowNotificationBadgesChange,
                    )
                    GroupDivider()
                    CleanSwitchRow(
                        title = "Mini-player de mídia sob o relógio",
                        subtitle = "Controles rápidos de música quando tocando",
                        checked = preferences.showMediaMiniPlayer,
                        onCheckedChange = onShowMediaMiniPlayerChange,
                    )
                    if ((preferences.showNotificationBadges || preferences.showMediaMiniPlayer) &&
                        !widgets.hasNotificationPermission
                    ) {
                        GroupDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    runCatching { context.startActivity(intent) }
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Ativar Acesso a Notificações no Android",
                                fontFamily = studioFont,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = StudioColors.Accent,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = StudioColors.Accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // System & Backup
        item(key = "settings_system") {
            Column {
                SectionLabel("SISTEMA & BACKUP")
                CleanGroupBox {
                    CleanActionRow(
                        icon = Icons.Rounded.Home,
                        title = "Definir como Launcher padrão",
                        tint = StudioColors.Accent,
                        onClick = {
                            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(intent) }
                        },
                    )
                    GroupDivider()
                    CleanActionRow(
                        icon = Icons.Rounded.Upload,
                        title = "Exportar backup (.json)",
                        tint = StudioColors.Accent,
                        onClick = { exportBackupLauncher.launch("solis-launcher-backup.json") },
                    )
                    GroupDivider()
                    CleanActionRow(
                        icon = Icons.Rounded.Download,
                        title = "Restaurar backup (.json)",
                        tint = StudioColors.Success,
                        onClick = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                    )
                    if (backupStatusMessage != null) {
                        Text(
                            text = backupStatusMessage.orEmpty(),
                            fontFamily = studioFont,
                            fontSize = 12.sp,
                            color = StudioColors.Accent,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                    GroupDivider()
                    CleanActionRow(
                        icon = Icons.Rounded.RestartAlt,
                        title = "Restaurar padrões",
                        tint = StudioColors.Danger,
                        onClick = onRequestReset,
                    )
                }
            }
        }

        item(key = "settings_bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showCityPicker) {
        WeatherCityPickerDialog(
            initialCityName = preferences.weatherCityName,
            onSearchCities = onSearchWeatherCities,
            onSelectCity = { city ->
                onSelectWeatherCity(city)
                showCityPicker = false
            },
            onDismiss = { showCityPicker = false },
        )
    }
}

@Composable
private fun WeatherCityPickerDialog(
    initialCityName: String,
    onSearchCities: suspend (String) -> List<GeocodedCity>,
    onSelectCity: (GeocodedCity) -> Unit,
    onDismiss: () -> Unit,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    val focusRequester = remember { FocusRequester() }
    var query by remember { mutableStateOf(initialCityName) }
    var results by remember { mutableStateOf<List<GeocodedCity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var hasSearched by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(80)
        runCatching { focusRequester.requestFocus() }
    }

    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            results = emptyList()
            isLoading = false
            hasSearched = false
            return@LaunchedEffect
        }
        isLoading = true
        delay(320)
        results = onSearchCities(trimmed)
        isLoading = false
        hasSearched = true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioColors.Surface,
        titleContentColor = StudioColors.TextPrimary,
        textContentColor = StudioColors.TextSecondary,
        title = {
            Text(
                text = "Cidade fixa para o clima",
                fontFamily = studioFont,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Busca oficial via Open-Meteo — zero uso de GPS ou permissão de localização.",
                    fontFamily = studioFont,
                    fontSize = 12.5.sp,
                    color = StudioColors.TextSecondary,
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = "Digite sua cidade (ex: Curitiba)...",
                            fontFamily = studioFont,
                            fontSize = 13.5.sp,
                            color = StudioColors.TextSecondary,
                        )
                    },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = StudioColors.Accent,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpar",
                                    tint = StudioColors.TextSecondary,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    } else {
                        null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = StudioColors.Bg,
                        unfocusedContainerColor = StudioColors.Bg,
                        focusedBorderColor = StudioColors.Accent,
                        unfocusedBorderColor = StudioColors.Border,
                        focusedTextColor = StudioColors.TextPrimary,
                        unfocusedTextColor = StudioColors.TextPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )

                when {
                    isLoading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                color = StudioColors.Accent,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Buscando cidades...",
                                fontFamily = studioFont,
                                fontSize = 13.sp,
                                color = StudioColors.TextSecondary,
                            )
                        }
                    }
                    results.isNotEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(StudioColors.Bg)
                                .border(0.75.dp, StudioColors.Border, RoundedCornerShape(12.dp)),
                        ) {
                            results.forEachIndexed { idx, city ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectCity(city) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = StudioColors.Accent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = city.name,
                                            fontFamily = studioFont,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = StudioColors.TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (city.adminRegion.isNotBlank()) {
                                            Text(
                                                text = city.adminRegion,
                                                fontFamily = studioFont,
                                                fontSize = 12.sp,
                                                color = StudioColors.TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                                if (idx < results.lastIndex) {
                                    GroupDivider()
                                }
                            }
                        }
                    }
                    hasSearched -> {
                        Text(
                            text = "Nenhuma cidade encontrada. Verifique o nome ou sua conexão.",
                            fontFamily = studioFont,
                            fontSize = 12.5.sp,
                            color = StudioColors.TextSecondary,
                            modifier = Modifier.padding(vertical = 6.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = StudioColors.TextSecondary)
            }
        },
    )
}

// =================================================================================================
// MINIMALIST REUSABLE PRIMITIVES (Low visual noise)
// =================================================================================================

@Composable
private fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    Text(
        text = text,
        fontFamily = studioFont,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.1.sp,
        color = StudioColors.TextSecondary,
        modifier = modifier.padding(start = 4.dp, bottom = 8.dp),
    )
}

@Composable
private fun CleanGroupBox(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(StudioColors.Surface)
            .border(0.75.dp, StudioColors.Border, shape),
        content = content,
    )
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(
        color = StudioColors.Border,
        thickness = 0.75.dp,
        modifier = Modifier.padding(horizontal = 14.dp),
    )
}

@Composable
private fun CleanSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                fontFamily = studioFont,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                color = StudioColors.TextPrimary,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontFamily = studioFont,
                    fontSize = 12.sp,
                    color = StudioColors.TextSecondary,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = StudioColors.OnAccent,
                checkedTrackColor = StudioColors.Accent,
                uncheckedThumbColor = StudioColors.TextSecondary,
                uncheckedTrackColor = StudioColors.SurfaceSubtle,
                uncheckedBorderColor = StudioColors.Border,
            ),
        )
    }
}

@Composable
private fun CleanActionRow(
    icon: ImageVector,
    title: String,
    tint: Color,
    onClick: () -> Unit,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(19.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontFamily = studioFont,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Medium,
            color = if (tint == StudioColors.Danger) StudioColors.Danger else StudioColors.TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = StudioColors.TextSecondary,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun <T> LabeledSegmentedControl(
    label: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
) {
    val studioFont = remember { LauncherFont.JAKARTA_SANS.toFontFamily() }
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(
            text = label,
            fontFamily = studioFont,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = StudioColors.TextSecondary,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioColors.Bg)
                .border(0.75.dp, StudioColors.Border, RoundedCornerShape(12.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isSelected) StudioColors.Accent else Color.Transparent)
                        .clickable { onSelect(option) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = labelOf(option),
                        fontFamily = studioFont,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) StudioColors.OnAccent else StudioColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
