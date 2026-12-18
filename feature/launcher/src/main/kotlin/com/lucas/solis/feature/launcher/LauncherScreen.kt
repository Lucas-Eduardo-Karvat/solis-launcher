package com.lucas.solis.feature.launcher

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.IconVisualStyle
import com.lucas.solis.core.model.ListAlignment
import com.lucas.solis.core.ui.LocalSolisPalette
import com.lucas.solis.core.ui.SolisClockHeader
import com.lucas.solis.core.ui.SolisWallpaperBackground
import com.lucas.solis.core.ui.StyledAppIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.lucas.solis.core.ui.R as CoreUiR

/**
 * Main Niagara-inspired home screen for Solis Launcher with 8 bespoke WebP style suites,
 * open-source Lawnicons Anycons engine, compact hidden-by-default A-Z rail,
 * automatic swipe-up-to-search gesture, and the dedicated "Solis Launcher" Studio entry.
 */
@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.preferences
    val palette = LocalSolisPalette.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    var activeLetter by remember { mutableStateOf<Char?>(null) }

    val safePadding = WindowInsets.safeDrawing.asPaddingValues()
    val railOnRight = prefs.alphabetSide == AlphabetSide.RIGHT
    val centeredList = prefs.listAlignment == ListAlignment.CENTER

    fun openSearchWithHaptics() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.onSearchToggle(true)
    }

    // Pull-up overscroll gesture: unconsumed upward pull (at end of list OR anywhere when list fits
    // on one screen in Niagara Favorites-only mode) automatically opens the Search bar & keyboard!
    val upwardPullThresholdPx = with(density) { 75.dp.toPx() }
    var upwardPullAccumulator by remember { mutableFloatStateOf(0f) }
    val pullUpToSearchConnection = remember(upwardPullThresholdPx) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y < 0f) {
                    upwardPullAccumulator += -available.y
                    if (upwardPullAccumulator >= upwardPullThresholdPx) {
                        upwardPullAccumulator = 0f
                        openSearchWithHaptics()
                    }
                } else if (available.y > 0f || consumed.y > 0f) {
                    upwardPullAccumulator = 0f
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                upwardPullAccumulator = 0f
                return Velocity.Zero
            }
        }
    }

    val sampleAppsForStudio = remember(state.favorites, state.visibleApps) {
        (state.favorites + state.visibleApps).distinctBy { it.packageName }.take(6)
    }

    // In pure Niagara Favorites-only mode, show the full A-Z list whenever scrubbing the A-Z rail.
    val showAllAppsOnHome = !prefs.homeFavoritesOnly || activeLetter != null

    Box(modifier = modifier.fillMaxSize()) {
        // Edge-to-edge high-res WebP wallpaper background
        SolisWallpaperBackground(
            wallpaperStyle = prefs.wallpaperStyle,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(safePadding),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top area: Search bar when active, or optional Search button (hidden by default)
                if (state.isSearching) {
                    SearchBarRow(
                        query = state.searchQuery,
                        onQueryChange = viewModel::onSearchQueryChange,
                        onSubmit = viewModel::onSearchSubmit,
                        onClose = { viewModel.onSearchToggle(false) },
                    )
                } else if (prefs.showSearchIcon) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        IconButton(onClick = ::openSearchWithHaptics) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Buscar apps",
                                tint = palette.textPrimary.copy(alpha = 0.85f),
                            )
                        }
                    }
                }

                // Main content area: list + compact A-Z rail + bottom swipe-up-to-search zone
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .nestedScroll(pullUpToSearchConnection),
                ) {
                    val listStartPadding = when {
                        centeredList -> 36.dp
                        railOnRight -> 24.dp
                        else -> 46.dp
                    }
                    val listEndPadding = when {
                        centeredList -> 36.dp
                        railOnRight -> 46.dp
                        else -> 24.dp
                    }
                    val rowVerticalPad = prefs.listDensity.verticalPaddingDp.dp

                    if (state.isSearching && state.searchQuery.isNotBlank()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = listStartPadding,
                                end = listEndPadding,
                                top = 8.dp,
                                bottom = 32.dp,
                            ),
                        ) {
                            items(
                                items = state.filteredApps,
                                key = { "search_${it.componentKey}" },
                            ) { app ->
                                AppListRow(
                                    label = app.label,
                                    packageKey = app.packageName,
                                    icon = viewModel.getAppIcon(app.packageName),
                                    iconStyle = prefs.iconStyle,
                                    iconSizeDp = prefs.iconSizeScale.sizeDp,
                                    verticalPadding = rowVerticalPad,
                                    centered = centeredList,
                                    onClick = { viewModel.onAppClick(app) },
                                    onLongClick = { viewModel.onAppLongClick(app) },
                                )
                            }

                            if (state.showSolisSettingsInSearch) {
                                item(key = "search_solis_settings") {
                                    SolisBottomEntryRow(
                                        iconStyle = prefs.iconStyle,
                                        iconSizeDp = prefs.iconSizeScale.sizeDp,
                                        verticalPadding = rowVerticalPad,
                                        centered = centeredList,
                                        onClick = viewModel::onOpenSolisSettings,
                                    )
                                }
                            }
                        }
                    } else {
                        val clockSwipeThresholdPx = with(density) { 48.dp.toPx() }

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = listStartPadding,
                                end = listEndPadding,
                                top = if (prefs.showSearchIcon) 8.dp else 28.dp,
                                bottom = 84.dp,
                            ),
                        ) {
                            if (prefs.showClock) {
                                item(key = "clock_header") {
                                    var clockDragY by remember { mutableFloatStateOf(0f) }
                                    SolisClockHeader(
                                        use24HourFormat = prefs.use24HourFormat,
                                        horizontalAlignment = if (centeredList) {
                                            Alignment.CenterHorizontally
                                        } else {
                                            Alignment.Start
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .pointerInput(clockSwipeThresholdPx) {
                                                detectVerticalDragGestures(
                                                    onDragStart = { clockDragY = 0f },
                                                    onDragEnd = { clockDragY = 0f },
                                                    onDragCancel = { clockDragY = 0f },
                                                    onVerticalDrag = { _, dragAmount ->
                                                        clockDragY += dragAmount
                                                        if (clockDragY <= -clockSwipeThresholdPx) {
                                                            clockDragY = 0f
                                                            openSearchWithHaptics()
                                                        }
                                                    },
                                                )
                                            }
                                            .padding(top = 8.dp, bottom = 28.dp),
                                    )
                                }
                            }

                            if (state.favorites.isNotEmpty()) {
                                item(key = "favorites_header") {
                                    SectionHeader(
                                        title = "FAVORITOS",
                                        centered = centeredList,
                                    )
                                }
                                items(
                                    items = state.favorites,
                                    key = { "fav_${it.componentKey}" },
                                ) { app ->
                                    AppListRow(
                                        label = app.label,
                                        packageKey = app.packageName,
                                        icon = viewModel.getAppIcon(app.packageName),
                                        iconStyle = prefs.iconStyle,
                                        iconSizeDp = prefs.iconSizeScale.sizeDp,
                                        verticalPadding = rowVerticalPad,
                                        centered = centeredList,
                                        onClick = { viewModel.onAppClick(app) },
                                        onLongClick = { viewModel.onAppLongClick(app) },
                                    )
                                }
                            } else if (!showAllAppsOnHome) {
                                item(key = "suggested_header") {
                                    SectionHeader(
                                        title = "PRINCIPAIS",
                                        centered = centeredList,
                                    )
                                }
                                items(
                                    items = state.visibleApps.take(5),
                                    key = { "sug_${it.componentKey}" },
                                ) { app ->
                                    AppListRow(
                                        label = app.label,
                                        packageKey = app.packageName,
                                        icon = viewModel.getAppIcon(app.packageName),
                                        iconStyle = prefs.iconStyle,
                                        iconSizeDp = prefs.iconSizeScale.sizeDp,
                                        verticalPadding = rowVerticalPad,
                                        centered = centeredList,
                                        onClick = { viewModel.onAppClick(app) },
                                        onLongClick = { viewModel.onAppLongClick(app) },
                                    )
                                }
                            }

                            if (showAllAppsOnHome) {
                                var currentLetter: Char? = null
                                for (app in state.visibleApps) {
                                    if (app.indexLetter != currentLetter) {
                                        currentLetter = app.indexLetter
                                        val headerChar = currentLetter
                                        item(key = "header_$headerChar") {
                                            SectionHeader(
                                                title = headerChar.toString(),
                                                centered = centeredList,
                                                modifier = Modifier.padding(top = 16.dp),
                                            )
                                        }
                                    }
                                    item(key = "app_${app.componentKey}") {
                                        AppListRow(
                                            label = app.label,
                                            packageKey = app.packageName,
                                            icon = viewModel.getAppIcon(app.packageName),
                                            iconStyle = prefs.iconStyle,
                                            iconSizeDp = prefs.iconSizeScale.sizeDp,
                                            verticalPadding = rowVerticalPad,
                                            centered = centeredList,
                                            onClick = { viewModel.onAppClick(app) },
                                            onLongClick = { viewModel.onAppLongClick(app) },
                                        )
                                    }
                                }
                            }

                            // Dedicated "Solis Launcher" Studio entry at the very end of the app list
                            item(key = "solis_section_header") {
                                SectionHeader(
                                    title = "SOLIS",
                                    centered = centeredList,
                                    modifier = Modifier.padding(top = 24.dp),
                                )
                            }
                            item(key = "solis_launcher_entry") {
                                SolisBottomEntryRow(
                                    iconStyle = prefs.iconStyle,
                                    iconSizeDp = prefs.iconSizeScale.sizeDp,
                                    verticalPadding = rowVerticalPad,
                                    centered = centeredList,
                                    onClick = viewModel::onOpenSolisSettings,
                                )
                            }
                        }

                        // Compact hidden-by-default A-Z rail
                        AlphabetRail(
                            letters = state.availableLetters,
                            activeLetter = activeLetter,
                            alwaysVisible = prefs.alphabetAlwaysVisible,
                            onLetterSelected = { letter ->
                                activeLetter = letter
                                val targetIndex = state.letterToListIndex[letter]
                                if (targetIndex != null) {
                                    scope.launch {
                                        listState.scrollToItem(targetIndex)
                                    }
                                }
                            },
                            onInteractionEnd = { activeLetter = null },
                            modifier = Modifier
                                .align(if (railOnRight) Alignment.CenterEnd else Alignment.CenterStart)
                                .padding(horizontal = 4.dp),
                        )

                        Box(
                            modifier = Modifier
                                .align(if (railOnRight) Alignment.CenterEnd else Alignment.CenterStart)
                                .padding(
                                    end = if (railOnRight) 56.dp else 0.dp,
                                    start = if (railOnRight) 0.dp else 56.dp,
                                ),
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = activeLetter != null,
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                activeLetter?.let { letter ->
                                    AlphabetPreviewBubble(letter = letter)
                                }
                            }
                        }

                        // Dedicated bottom swipe-up-to-search gesture strip & subtle Niagara search pill
                        if (!state.isSearching) {
                            BottomSwipeUpSearchZone(
                                onTriggerSearch = ::openSearchWithHaptics,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        // Full-screen Solis Studio overlay
        AnimatedVisibility(
            visible = state.isSettingsOpen,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 10 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 10 }),
        ) {
            SolisSettingsScreen(
                preferences = prefs,
                sampleApps = sampleAppsForStudio,
                favorites = state.favorites,
                hiddenApps = state.hiddenApps,
                getAppIcon = viewModel::getAppIcon,
                onApplyPreset = viewModel::applyStylePreset,
                onWallpaperChange = viewModel::setWallpaperStyle,
                onIconStyleChange = viewModel::setIconStyle,
                onFontChange = viewModel::setFontStyle,
                onTextSizeChange = viewModel::setTextSizeScale,
                onIconSizeChange = viewModel::setIconSizeScale,
                onAlphabetAlwaysVisibleChange = viewModel::setAlphabetAlwaysVisible,
                onAlphabetSideChange = viewModel::setAlphabetSide,
                onShowClockChange = viewModel::setShowClock,
                onUse24HourChange = viewModel::setUse24HourFormat,
                onShowSearchIconChange = viewModel::setShowSearchIcon,
                onHomeFavoritesOnlyChange = viewModel::setHomeFavoritesOnly,
                onListAlignmentChange = viewModel::setListAlignment,
                onListDensityChange = viewModel::setListDensity,
                onRemoveFavorite = viewModel::toggleFavorite,
                onUnhideApp = viewModel::toggleHidden,
                onResetToDefaults = viewModel::resetCustomizationToDefaults,
                onBack = { viewModel.setSettingsOpen(false) },
            )
        }
    }

    state.selectedAppForMenu?.let { app ->
        val isFav = app.packageName in prefs.favoritePackages
        val isHidden = app.packageName in prefs.hiddenPackages
        AppContextBottomSheet(
            app = app,
            icon = viewModel.getAppIcon(app.packageName),
            iconStyle = prefs.iconStyle,
            isFavorite = isFav,
            isHidden = isHidden,
            onToggleFavorite = { viewModel.toggleFavorite(app) },
            onToggleHidden = { viewModel.toggleHidden(app) },
            onAppInfo = { viewModel.openAppInfo(app) },
            onUninstall = { viewModel.uninstallApp(app) },
            onDismiss = viewModel::dismissAppMenu,
        )
    }
}

/**
 * Unobtrusive bottom swipe-up gesture strip: dragging upward (or tapping) immediately
 * launches the Search bar and brings up the keyboard.
 */
@Composable
private fun BottomSwipeUpSearchZone(
    onTriggerSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current
    val swipeThresholdPx = with(LocalDensity.current) { 26.dp.toPx() }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .height(54.dp)
            .pointerInput(swipeThresholdPx) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccumulator = 0f },
                    onDragEnd = { dragAccumulator = 0f },
                    onDragCancel = { dragAccumulator = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragAccumulator += dragAmount
                        if (dragAccumulator <= -swipeThresholdPx) {
                            dragAccumulator = 0f
                            onTriggerSearch()
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        val pillShape = RoundedCornerShape(20.dp)
        Row(
            modifier = Modifier
                .clip(pillShape)
                .background(palette.surface.copy(alpha = 0.48f))
                .border(0.75.dp, palette.borderColor.copy(alpha = 0.45f), pillShape)
                .clickable(onClick = onTriggerSearch)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = null,
                tint = palette.textSecondary.copy(alpha = 0.85f),
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = "Buscar",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                color = palette.textSecondary.copy(alpha = 0.90f),
            )
        }
    }
}

@Composable
private fun SolisBottomEntryRow(
    iconStyle: IconVisualStyle,
    iconSizeDp: Int,
    verticalPadding: Dp,
    centered: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalSolisPalette.current
    val textShadow = if (palette.useTextShadow) {
        Shadow(
            color = Color.Black.copy(alpha = 0.45f),
            offset = Offset(0f, 1.5f),
            blurRadius = 6f,
        )
    } else {
        null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = verticalPadding, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (iconStyle != IconVisualStyle.HIDDEN) {
                StyledAppIcon(
                    drawable = null,
                    fallbackVectorRes = CoreUiR.drawable.ic_solis_sun,
                    contentDescription = "Solis Launcher",
                    iconStyle = iconStyle,
                    sizeDp = iconSizeDp,
                    packageKey = "com.lucas.solis",
                    label = "Solis Launcher",
                )
                Spacer(modifier = Modifier.width(15.dp))
            }
            Text(
                text = "Solis Launcher",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Medium,
                    shadow = textShadow,
                ),
            )
        }

        if (!centered) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surface.copy(alpha = 0.55f))
                    .border(0.8.dp, palette.borderColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(start = 9.dp, end = 5.dp, top = 3.dp, bottom = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Estilos",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    color = palette.accent,
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Composable
private fun SearchBarRow(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalSolisPalette.current
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        delay(60)
        keyboardController?.show()
    }

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Buscar app ou Solis...", color = palette.textSecondary) },
        singleLine = true,
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = palette.accent,
            )
        },
        trailingIcon = {
            IconButton(onClick = {
                keyboardController?.hide()
                onClose()
            }) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Fechar busca",
                    tint = palette.textPrimary,
                )
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
        keyboardActions = KeyboardActions(onGo = { onSubmit() }),
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = palette.surface,
            unfocusedContainerColor = palette.surface,
            focusedBorderColor = palette.accent,
            unfocusedBorderColor = palette.borderColor,
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .focusRequester(focusRequester),
    )
}

@Composable
private fun SectionHeader(
    title: String,
    centered: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        contentAlignment = if (centered) Alignment.Center else Alignment.CenterStart,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                color = palette.accent,
                letterSpacing = 1.4.sp,
            ),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppListRow(
    label: String,
    packageKey: String,
    icon: Drawable?,
    @DrawableRes fallbackVectorRes: Int? = null,
    iconStyle: IconVisualStyle,
    iconSizeDp: Int,
    verticalPadding: Dp,
    centered: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val palette = LocalSolisPalette.current
    val textShadow = if (palette.useTextShadow) {
        Shadow(
            color = Color.Black.copy(alpha = 0.45f),
            offset = Offset(0f, 1.5f),
            blurRadius = 6f,
        )
    } else {
        null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = verticalPadding, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
    ) {
        if (iconStyle != IconVisualStyle.HIDDEN) {
            StyledAppIcon(
                drawable = icon,
                fallbackVectorRes = fallbackVectorRes,
                contentDescription = label,
                iconStyle = iconStyle,
                sizeDp = iconSizeDp,
                packageKey = packageKey,
                label = label,
            )
            Spacer(modifier = Modifier.width(15.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = palette.textPrimary,
                shadow = textShadow,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Modern Material 3 ModalBottomSheet displayed on long-pressing an application.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppContextBottomSheet(
    app: AppInfo,
    icon: Drawable?,
    iconStyle: IconVisualStyle,
    isFavorite: Boolean,
    isHidden: Boolean,
    onToggleFavorite: () -> Unit,
    onToggleHidden: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = Color(0xFF131720)
    val tileBg = Color(0xFF1B2130)
    val tileBorder = Color(0xFF252E42)
    val accent = Color(0xFFFFB84D)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        contentColor = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StyledAppIcon(
                    drawable = icon,
                    contentDescription = app.label,
                    iconStyle = if (iconStyle == IconVisualStyle.HIDDEN) IconVisualStyle.ORIGINAL else iconStyle,
                    sizeDp = 44,
                    packageKey = app.packageName,
                    label = app.label,
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF8FAFC),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = app.packageName,
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SheetActionTile(
                    icon = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    label = if (isFavorite) "Remover favorito" else "Favoritar",
                    tint = accent,
                    tileBg = tileBg,
                    tileBorder = tileBorder,
                    onClick = onToggleFavorite,
                    modifier = Modifier.weight(1f),
                )
                SheetActionTile(
                    icon = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    label = if (isHidden) "Mostrar na lista" else "Ocultar app",
                    tint = Color(0xFF60A5FA),
                    tileBg = tileBg,
                    tileBorder = tileBorder,
                    onClick = onToggleHidden,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SheetActionTile(
                    icon = Icons.Rounded.Info,
                    label = "Informações",
                    tint = Color(0xFFCBD5E1),
                    tileBg = tileBg,
                    tileBorder = tileBorder,
                    onClick = onAppInfo,
                    modifier = Modifier.weight(1f),
                )
                SheetActionTile(
                    icon = Icons.Rounded.DeleteOutline,
                    label = "Desinstalar",
                    tint = Color(0xFFF87171),
                    tileBg = tileBg,
                    tileBorder = tileBorder,
                    onClick = onUninstall,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SheetActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    tileBg: Color,
    tileBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(tileBg)
            .border(1.dp, tileBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFF8FAFC),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
