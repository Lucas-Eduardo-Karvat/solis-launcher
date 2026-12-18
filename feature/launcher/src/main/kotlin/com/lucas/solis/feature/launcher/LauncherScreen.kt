package com.lucas.solis.feature.launcher

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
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
import androidx.compose.ui.util.lerp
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
 * Main Niagara-inspired home screen for Solis Launcher:
 * - Clean Favorites-only Home by default (no bottom search button).
 * - ★ + A-Z side rail: ★ jumps back to Favorites, letters open & persist All-Apps A-Z.
 * - Elastic pull-down-to-search on the center-to-left area (over icons & names) with auto keyboard.
 * - Silky spring & fade transitions throughout.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.preferences
    val palette = LocalSolisPalette.current
    val favoritesListState = rememberLazyListState()
    val allAppsListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var lastBubbleSymbol by remember { mutableStateOf(FAVORITES_STAR) }
    var pendingAllAppsScrollIndex by remember { mutableStateOf<Int?>(null) }

    // Ensure the very first touch on an A-Z letter scrolls reliably as soon as All-Apps mounts
    LaunchedEffect(state.isBrowsingAllApps, pendingAllAppsScrollIndex) {
        val target = pendingAllAppsScrollIndex
        if (state.isBrowsingAllApps && target != null) {
            allAppsListState.scrollToItem(target)
            pendingAllAppsScrollIndex = null
        }
    }

    val safePadding = WindowInsets.safeDrawing.asPaddingValues()
    val railOnRight = prefs.alphabetSide == AlphabetSide.RIGHT
    val centeredList = prefs.listAlignment == ListAlignment.CENTER

    fun openSearchWithHaptics() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.onSearchToggle(true)
    }

    // Center-to-left elastic pull-down-to-search (keeps the side edge reserved for ★ A-Z rail)
    var containerWidthPx by remember { mutableIntStateOf(1) }
    var lastDownX by remember { mutableFloatStateOf(0f) }
    var rawPullDownPx by remember { mutableFloatStateOf(0f) }
    val pullTriggerPx = with(density) { 82.dp.toPx() }
    val smoothPullDownPx by animateFloatAsState(
        targetValue = rawPullDownPx,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "elasticPullDown",
    )
    val pullProgress = (smoothPullDownPx / pullTriggerPx).coerceIn(0f, 1f)

    val pullDownToSearchConnection = remember(
        state.isSearching,
        state.isBrowsingAllApps,
        railOnRight,
        pullTriggerPx,
    ) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (rawPullDownPx > 0f && available.y < 0f) {
                    val consumedY = (-rawPullDownPx).coerceAtLeast(available.y)
                    rawPullDownPx = (rawPullDownPx + available.y).coerceAtLeast(0f)
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (state.isSearching || source != NestedScrollSource.UserInput || available.y <= 0f) {
                    return Offset.Zero
                }
                val activeList = if (state.isBrowsingAllApps) allAppsListState else favoritesListState
                val atTop = activeList.firstVisibleItemIndex == 0 &&
                    activeList.firstVisibleItemScrollOffset == 0
                val inCenterLeftZone = if (railOnRight) {
                    lastDownX <= containerWidthPx * 0.84f
                } else {
                    lastDownX >= containerWidthPx * 0.16f
                }

                if (atTop && inCenterLeftZone) {
                    rawPullDownPx = (rawPullDownPx + available.y * 0.65f).coerceAtMost(pullTriggerPx * 1.2f)
                    if (rawPullDownPx >= pullTriggerPx) {
                        rawPullDownPx = 0f
                        openSearchWithHaptics()
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                rawPullDownPx = 0f
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                rawPullDownPx = 0f
                return Velocity.Zero
            }
        }
    }

    val sampleAppsForStudio = remember(state.favorites, state.visibleApps) {
        (state.favorites + state.visibleApps).distinctBy { it.packageName }.take(6)
    }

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
                // Smoothly expanding Search Bar (triggered by pulling down over favorites)
                AnimatedVisibility(
                    visible = state.isSearching,
                    enter = fadeIn(tween(200)) +
                        expandVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        ) +
                        slideInVertically(initialOffsetY = { -it / 3 }),
                    exit = fadeOut(tween(150)) + shrinkVertically(tween(180)),
                ) {
                    SearchBarRow(
                        query = state.searchQuery,
                        onQueryChange = viewModel::onSearchQueryChange,
                        onSubmit = viewModel::onSearchSubmit,
                        onClose = { viewModel.onSearchToggle(false) },
                    )
                }

                // Optional top search icon (hidden by default)
                if (!state.isSearching && prefs.showSearchIcon) {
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

                // Main content area: Favorites Home / All-Apps A-Z / Search Results + ★ A-Z rail
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .onGloballyPositioned { coords ->
                            containerWidthPx = coords.size.width.coerceAtLeast(1)
                        }
                        .pointerInput(Unit) {
                            // Observe initial X non-invasively without consuming taps/long-presses/scrolls
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                lastDownX = down.position.x
                            }
                        }
                        .nestedScroll(pullDownToSearchConnection),
                ) {
                    val listStartPadding = when {
                        centeredList -> 36.dp
                        railOnRight -> 24.dp
                        else -> 48.dp
                    }
                    val listEndPadding = when {
                        centeredList -> 36.dp
                        railOnRight -> 48.dp
                        else -> 24.dp
                    }
                    val rowVerticalPad = prefs.listDensity.verticalPaddingDp.dp

                    // Elastic pull-down search indicator floating smoothly from top
                    if (pullProgress > 0.02f && !state.isSearching) {
                        PullDownSearchIndicator(
                            progress = pullProgress,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 12.dp)
                                .graphicsLayer {
                                    translationY = smoothPullDownPx * 0.25f
                                    val s = lerp(0.68f, 1.08f, pullProgress)
                                    scaleX = s
                                    scaleY = s
                                    alpha = pullProgress
                                },
                        )
                    }

                    // Smooth transition between Search Results, Favorites Home, and All-Apps A-Z
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = if (!state.isSearching) smoothPullDownPx * 0.45f else 0f
                        }

                    AnimatedContent(
                        targetState = when {
                            state.isSearching -> HomeContentMode.SEARCH
                            state.isBrowsingAllApps -> HomeContentMode.ALL_APPS
                            else -> HomeContentMode.FAVORITES
                        },
                        transitionSpec = {
                            val enteringDown = targetState == HomeContentMode.ALL_APPS ||
                                targetState == HomeContentMode.SEARCH
                            val enter = fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                                slideInVertically(
                                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                                    initialOffsetY = { if (enteringDown) it / 20 else -it / 20 },
                                )
                            val exit = fadeOut(tween(150, easing = FastOutSlowInEasing))
                            enter.togetherWith(exit)
                        },
                        modifier = contentModifier,
                        label = "homeModeTransition",
                    ) { mode ->
                        when (mode) {
                            HomeContentMode.SEARCH -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = listStartPadding,
                                        end = listEndPadding,
                                        top = 6.dp,
                                        bottom = 36.dp,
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
                                            modifier = Modifier.animateItem(),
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
                                                modifier = Modifier.animateItem(),
                                            )
                                        }
                                    }
                                }
                            }

                            HomeContentMode.FAVORITES -> {
                                LazyColumn(
                                    state = favoritesListState,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = listStartPadding,
                                        end = listEndPadding,
                                        top = if (prefs.showSearchIcon) 8.dp else 32.dp,
                                        bottom = 48.dp,
                                    ),
                                ) {
                                    if (prefs.showClock) {
                                        item(key = "clock_header") {
                                            SolisClockHeader(
                                                use24HourFormat = prefs.use24HourFormat,
                                                horizontalAlignment = if (centeredList) {
                                                    Alignment.CenterHorizontally
                                                } else {
                                                    Alignment.Start
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .combinedClickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null,
                                                        onClick = {},
                                                        onLongClick = viewModel::onOpenSolisSettings,
                                                    )
                                                    .padding(top = 8.dp, bottom = 32.dp),
                                            )
                                        }
                                    }

                                    if (state.favorites.isNotEmpty()) {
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
                                                modifier = Modifier.animateItem(),
                                            )
                                        }
                                    } else {
                                        item(key = "empty_favorites_hint") {
                                            EmptyFavoritesHintCard(
                                                onOpenStudio = viewModel::onOpenSolisSettings,
                                            )
                                        }
                                    }

                                    // Empty space below favorites: long-pressing opens Solis Studio cleanly
                                    item(key = "home_empty_longpress_area") {
                                        Spacer(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(180.dp)
                                                .combinedClickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null,
                                                    onClick = {},
                                                    onLongClick = viewModel::onOpenSolisSettings,
                                                ),
                                        )
                                    }
                                }
                            }

                            HomeContentMode.ALL_APPS -> {
                                LazyColumn(
                                    state = allAppsListState,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = listStartPadding,
                                        end = listEndPadding,
                                        top = 12.dp,
                                        bottom = 52.dp,
                                    ),
                                ) {
                                    // Item 0: subtle "★ Favoritos" pill to return to Favorites Home
                                    item(key = "back_to_favorites_pill") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 12.dp),
                                            contentAlignment = if (centeredList) {
                                                Alignment.Center
                                            } else {
                                                Alignment.CenterStart
                                            },
                                        ) {
                                            val pillShape = RoundedCornerShape(16.dp)
                                            Row(
                                                modifier = Modifier
                                                    .clip(pillShape)
                                                    .background(palette.surface.copy(alpha = 0.56f))
                                                    .border(
                                                        0.8.dp,
                                                        palette.borderColor.copy(alpha = 0.5f),
                                                        pillShape,
                                                    )
                                                    .clickable { viewModel.setBrowsingAllApps(false) }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    tint = palette.accent,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                                Text(
                                                    text = "Favoritos",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                    ),
                                                    color = palette.textPrimary,
                                                )
                                            }
                                        }
                                    }

                                    var currentLetter: Char? = null
                                    for (app in state.visibleApps) {
                                        if (app.indexLetter != currentLetter) {
                                            currentLetter = app.indexLetter
                                            val headerChar = currentLetter
                                            item(key = "header_$headerChar") {
                                                SectionHeader(
                                                    title = headerChar.toString(),
                                                    centered = centeredList,
                                                    modifier = Modifier.padding(top = 14.dp),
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

                                    // Dedicated "Solis Launcher" Studio entry at the very end of the list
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
                            }
                        }
                    }

                    // Compact hidden-by-default ★ + A-Z rail (hidden while searching)
                    if (!state.isSearching) {
                        AlphabetRail(
                            letters = state.availableLetters,
                            activeLetter = activeLetter,
                            alwaysVisible = prefs.alphabetAlwaysVisible,
                            isRightSide = railOnRight,
                            onLetterSelected = { symbol ->
                                activeLetter = symbol
                                lastBubbleSymbol = symbol
                                if (symbol == FAVORITES_STAR) {
                                    pendingAllAppsScrollIndex = null
                                    viewModel.setBrowsingAllApps(false)
                                    scope.launch { favoritesListState.animateScrollToItem(0) }
                                } else {
                                    val targetIndex = state.letterToListIndex[symbol]
                                    if (!state.isBrowsingAllApps) {
                                        pendingAllAppsScrollIndex = targetIndex
                                        viewModel.setBrowsingAllApps(true)
                                    } else if (targetIndex != null) {
                                        scope.launch { allAppsListState.scrollToItem(targetIndex) }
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
                                    end = if (railOnRight) 58.dp else 0.dp,
                                    start = if (railOnRight) 0.dp else 58.dp,
                                ),
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = activeLetter != null,
                                enter = fadeIn(tween(130)) + scaleIn(
                                    initialScale = 0.72f,
                                    animationSpec = spring(
                                        dampingRatio = 0.7f,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                ),
                                exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.80f),
                            ) {
                                AlphabetPreviewBubble(letter = lastBubbleSymbol)
                            }
                        }
                    }
                }
            }
        }

        // Full-screen Solis Studio overlay
        AnimatedVisibility(
            visible = state.isSettingsOpen,
            enter = fadeIn(tween(220)) + slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                initialOffsetY = { it / 12 },
            ),
            exit = fadeOut(tween(170)) + slideOutVertically(targetOffsetY = { it / 12 }),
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

private enum class HomeContentMode {
    FAVORITES,
    ALL_APPS,
    SEARCH,
}

/**
 * Frosted elastic search badge descending smoothly from the top as the user pulls down.
 */
@Composable
private fun PullDownSearchIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current
    val ready = progress >= 0.85f
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (ready) palette.accent else palette.surface.copy(alpha = 0.84f))
            .border(
                width = 1.dp,
                color = if (ready) palette.accent else palette.borderColor.copy(alpha = 0.6f),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = if (ready) palette.onAccent else palette.accent,
            modifier = Modifier.size(22.dp),
        )
    }
}

/**
 * Clean translucent onboarding card shown on Home only when the user has not pinned any favorites yet.
 */
@Composable
private fun EmptyFavoritesHintCard(
    onOpenStudio: () -> Unit,
) {
    val palette = LocalSolisPalette.current
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface.copy(alpha = 0.56f))
            .border(0.8.dp, palette.borderColor.copy(alpha = 0.45f), shape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Seus Favoritos aparecem aqui",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.textPrimary,
            )
        }
        Text(
            text = "Deslize na borda lateral para abrir o alfabeto A–Z ou puxe para baixo aqui para buscar. Segure em qualquer app para fixá-lo nos favoritos.",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                lineHeight = 19.sp,
            ),
            color = palette.textSecondary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(palette.accent.copy(alpha = 0.16f))
                .border(0.8.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenStudio)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = "Abrir Solis Studio",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.accent,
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
    modifier: Modifier = Modifier,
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
        modifier = modifier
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
    modifier: Modifier = Modifier,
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
        modifier = modifier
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
