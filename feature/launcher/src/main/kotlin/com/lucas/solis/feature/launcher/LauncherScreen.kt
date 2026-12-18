package com.lucas.solis.feature.launcher

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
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
import kotlin.math.exp
import com.lucas.solis.core.ui.R as CoreUiR

private const val PULL_DISARM_HYSTERESIS_RATIO = 0.82f

/**
 * Exponential rubber-band stretch curve: responsive initially, then progressively stiffer
 * toward [maxVisualStretchPx] so the user visibly feels the end of the elastic stretch.
 */
internal fun computeElasticPullStretch(
    rawDragPx: Float,
    armDistancePx: Float,
    maxVisualStretchPx: Float,
): Float {
    if (rawDragPx <= 0f) return 0f
    val normalized = rawDragPx / armDistancePx.coerceAtLeast(1f)
    return maxVisualStretchPx * (1f - exp(-normalized * 1.25f))
}

/**
 * Normalized tension progress where 1.0f indicates the full armed stretch point.
 */
internal fun computePullProgress(
    rawDragPx: Float,
    armDistancePx: Float,
): Float = (rawDragPx / armDistancePx.coerceAtLeast(1f)).coerceIn(0f, 1.35f)

/**
 * Hysteresis state machine for the pull-and-release search trigger:
 * arms once [rawDragPx] reaches [armDistancePx], and only disarms if pulled back below
 * 82% of [armDistancePx] while still holding the finger down.
 */
internal fun updatePullArmedState(
    currentlyArmed: Boolean,
    rawDragPx: Float,
    armDistancePx: Float,
): Boolean {
    val safeArm = armDistancePx.coerceAtLeast(1f)
    return if (currentlyArmed) {
        rawDragPx >= safeArm * PULL_DISARM_HYSTERESIS_RATIO
    } else {
        rawDragPx >= safeArm
    }
}

/**
 * Main Niagara-inspired home screen for Solis Launcher:
 * - Clean Favorites-only Home by default (no bottom search button).
 * - Wide, full-vertical ★ + A-Z side rail: ★ jumps back to Favorites, letters open All-Apps A-Z.
 * - True elastic rubber-band pull-and-release search in the center-left zone (only opens search
 *   when released at full stretch) with auto keyboard.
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
    var activeRailTouchYPx by remember { mutableFloatStateOf(0f) }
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

    val latestIsSearching by rememberUpdatedState(state.isSearching)
    val latestIsBrowsingAllApps by rememberUpdatedState(state.isBrowsingAllApps)
    val latestRailOnRight by rememberUpdatedState(railOnRight)

    fun openSearchWithHaptics() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.onSearchToggle(true)
    }

    // Center-to-left elastic rubber-band pull-and-release search (excludes the wide 80dp alphabet zone)
    var containerWidthPx by remember { mutableIntStateOf(1) }
    var containerHeightPx by remember { mutableIntStateOf(1) }
    var lastDownX by remember { mutableFloatStateOf(0f) }
    var gestureStartedAtTop by remember { mutableStateOf(true) }
    var isPointerDown by remember { mutableStateOf(false) }
    var rawPullDragPx by remember { mutableFloatStateOf(0f) }
    var isPullArmed by remember { mutableStateOf(false) }

    val armDragDistancePx = with(density) { 145.dp.toPx() }
    val maxVisualStretchPx = with(density) { 136.dp.toPx() }
    val railExclusionPx = with(density) { (ALPHABET_TOUCH_WIDTH + 6.dp).toPx() }

    val targetStretchPx = if (state.isSearching) {
        0f
    } else {
        computeElasticPullStretch(
            rawDragPx = rawPullDragPx,
            armDistancePx = armDragDistancePx,
            maxVisualStretchPx = maxVisualStretchPx,
        )
    }
    val pullProgress = if (state.isSearching) {
        0f
    } else {
        computePullProgress(rawPullDragPx, armDragDistancePx)
    }

    // Two-phase spring: tight responsive tracking while dragging, bouncy rubber-band rebound on release
    val animatedStretchPx by animateFloatAsState(
        targetValue = targetStretchPx,
        animationSpec = if (isPointerDown && rawPullDragPx > 0f) {
            spring(
                dampingRatio = 0.86f,
                stiffness = Spring.StiffnessHigh,
            )
        } else {
            spring(
                dampingRatio = 0.56f,
                stiffness = 380f,
            )
        },
        label = "elasticPullStretch",
    )

    fun handlePullRelease() {
        if (rawPullDragPx <= 0f && !isPullArmed) return
        val shouldOpenSearch = isPullArmed && !latestIsSearching
        rawPullDragPx = 0f
        isPullArmed = false
        if (shouldOpenSearch) {
            openSearchWithHaptics()
        }
    }

    val pullDownToSearchConnection = remember(
        armDragDistancePx,
        railExclusionPx,
    ) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (rawPullDragPx > 0f && available.y < 0f) {
                    val consumedY = (-rawPullDragPx).coerceAtLeast(available.y)
                    rawPullDragPx = (rawPullDragPx + available.y).coerceAtLeast(0f)
                    val nextArmed = updatePullArmedState(
                        currentlyArmed = isPullArmed,
                        rawDragPx = rawPullDragPx,
                        armDistancePx = armDragDistancePx,
                    )
                    if (!nextArmed && isPullArmed) {
                        isPullArmed = false
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (latestIsSearching || source != NestedScrollSource.UserInput || available.y <= 0f) {
                    return Offset.Zero
                }
                val activeList = if (latestIsBrowsingAllApps) allAppsListState else favoritesListState
                val atTop = activeList.firstVisibleItemIndex == 0 &&
                    activeList.firstVisibleItemScrollOffset == 0
                val inSearchPullZone = if (latestRailOnRight) {
                    lastDownX < (containerWidthPx - railExclusionPx)
                } else {
                    lastDownX > railExclusionPx
                }

                if (gestureStartedAtTop && atTop && inSearchPullZone) {
                    rawPullDragPx = (rawPullDragPx + available.y)
                        .coerceAtMost(armDragDistancePx * 2.4f)
                    val nextArmed = updatePullArmedState(
                        currentlyArmed = isPullArmed,
                        rawDragPx = rawPullDragPx,
                        armDistancePx = armDragDistancePx,
                    )
                    if (nextArmed && !isPullArmed) {
                        isPullArmed = true
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    // Consume overscroll so native LazyColumn edge-stretch does not fight our rubber band
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                handlePullRelease()
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                handlePullRelease()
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
                            containerHeightPx = coords.size.height.coerceAtLeast(1)
                        }
                        .pointerInput(Unit) {
                            // Observe touch-down zone, top-of-list status, and true finger release
                            // non-invasively without consuming taps, long-presses, or scrolling
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                lastDownX = down.position.x
                                isPointerDown = true
                                val activeList = if (latestIsBrowsingAllApps) {
                                    allAppsListState
                                } else {
                                    favoritesListState
                                }
                                gestureStartedAtTop = activeList.firstVisibleItemIndex == 0 &&
                                    activeList.firstVisibleItemScrollOffset <= 4
                                do {
                                    val event = awaitPointerEvent(PointerEventPass.Final)
                                } while (event.changes.any { it.pressed })
                                isPointerDown = false
                                handlePullRelease()
                            }
                        }
                        .nestedScroll(pullDownToSearchConnection),
                ) {
                    val listStartPadding = when {
                        centeredList -> 42.dp
                        railOnRight -> 24.dp
                        else -> 62.dp
                    }
                    val listEndPadding = when {
                        centeredList -> 42.dp
                        railOnRight -> 62.dp
                        else -> 24.dp
                    }
                    val rowVerticalPad = prefs.listDensity.verticalPaddingDp.dp

                    // Elastic rubber-band tether + morphing search capsule descending from top
                    if (animatedStretchPx > 2f && !state.isSearching) {
                        ElasticPullSearchIndicator(
                            rawProgress = pullProgress,
                            stretchPx = animatedStretchPx,
                            maxStretchPx = maxVisualStretchPx,
                            isArmed = isPullArmed,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    }

                    // Smooth transition between Search Results, Favorites Home, and All-Apps A-Z
                    val stretchFraction = (animatedStretchPx / maxVisualStretchPx).coerceIn(0f, 1f)
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            translationY = if (!state.isSearching) animatedStretchPx * 0.82f else 0f
                            scaleY = if (!state.isSearching) 1f + stretchFraction * 0.045f else 1f
                            scaleX = if (!state.isSearching) 1f - stretchFraction * 0.012f else 1f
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

                    // Wide, full-vertical hidden-by-default ★ + A-Z rail (hidden while searching)
                    if (!state.isSearching) {
                        AlphabetRail(
                            letters = state.availableLetters,
                            activeLetter = activeLetter,
                            alwaysVisible = prefs.alphabetAlwaysVisible,
                            isRightSide = railOnRight,
                            onLetterSelected = { symbol, touchYPx ->
                                activeRailTouchYPx = touchYPx
                                if (symbol != activeLetter) {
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
                                }
                            },
                            onInteractionEnd = { activeLetter = null },
                            modifier = Modifier.align(
                                if (railOnRight) Alignment.CenterEnd else Alignment.CenterStart,
                            ),
                        )

                        val bubbleRadiusPx = with(density) { 34.dp.toPx() }
                        val minBubbleTopPx = with(density) { 16.dp.toPx() }
                        val maxBubbleTopPx = (containerHeightPx - bubbleRadiusPx * 2f - minBubbleTopPx)
                            .coerceAtLeast(minBubbleTopPx)
                        val targetBubbleTopPx = (activeRailTouchYPx - bubbleRadiusPx)
                            .coerceIn(minBubbleTopPx, maxBubbleTopPx)
                        val smoothBubbleTopPx by animateFloatAsState(
                            targetValue = targetBubbleTopPx,
                            animationSpec = spring(
                                dampingRatio = 0.82f,
                                stiffness = Spring.StiffnessMedium,
                            ),
                            label = "alphabetBubbleY",
                        )

                        Box(
                            modifier = Modifier
                                .align(if (railOnRight) Alignment.TopEnd else Alignment.TopStart)
                                .padding(
                                    end = if (railOnRight) 68.dp else 0.dp,
                                    start = if (railOnRight) 0.dp else 68.dp,
                                )
                                .graphicsLayer {
                                    translationY = smoothBubbleTopPx
                                },
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = activeLetter != null,
                                enter = fadeIn(tween(110)) + scaleIn(
                                    initialScale = 0.72f,
                                    animationSpec = spring(
                                        dampingRatio = 0.68f,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                ),
                                exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.80f),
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
 * Elastic rubber-band tether + morphing Search capsule descending from the top edge
 * as the user stretches downward. Arms visually with an accent glow + spring pop once
 * stretched to full tension ("Solte para pesquisar").
 */
@Composable
private fun ElasticPullSearchIndicator(
    rawProgress: Float,
    stretchPx: Float,
    maxStretchPx: Float,
    isArmed: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current
    val density = LocalDensity.current

    val visualFraction = (stretchPx / maxStretchPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val clampedProgress = rawProgress.coerceIn(0f, 1f)
    val stretchDp = with(density) { stretchPx.toDp() }
    val stemHeight = (stretchDp * 0.36f).coerceIn(0.dp, 46.dp)
    val stemWidth = lerp(8.5f, 3.2f, visualFraction).dp

    val containerColor by animateColorAsState(
        targetValue = if (isArmed) palette.accent else palette.surface.copy(alpha = 0.88f),
        animationSpec = tween(durationMillis = 160),
        label = "elasticCapsuleBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isArmed) palette.accent else palette.borderColor.copy(alpha = 0.72f),
        animationSpec = tween(durationMillis = 160),
        label = "elasticCapsuleBorder",
    )
    val iconColor by animateColorAsState(
        targetValue = if (isArmed) palette.onAccent else palette.accent,
        animationSpec = tween(durationMillis = 160),
        label = "elasticCapsuleIcon",
    )
    val labelColor by animateColorAsState(
        targetValue = if (isArmed) palette.onAccent else palette.textPrimary,
        animationSpec = tween(durationMillis = 160),
        label = "elasticCapsuleText",
    )
    val armedPopScale by animateFloatAsState(
        targetValue = if (isArmed) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = 0.50f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "elasticArmedPop",
    )

    val haloAlpha by animateFloatAsState(
        targetValue = if (isArmed) 0.24f else 0f,
        animationSpec = tween(durationMillis = 150),
        label = "elasticHaloAlpha",
    )
    val capsuleAlpha = (visualFraction * 2.2f).coerceIn(0f, 1f)
    val showLabel = clampedProgress >= 0.24f || isArmed
    val pillShape = RoundedCornerShape(26.dp)

    Column(
        modifier = modifier.graphicsLayer { alpha = capsuleAlpha },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Elastic vertical tether elongating from top edge and thinning under tension
        if (stemHeight > 1.dp) {
            Box(
                modifier = Modifier
                    .width(stemWidth)
                    .height(stemHeight)
                    .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                (if (isArmed) palette.accent else palette.borderColor)
                                    .copy(alpha = lerp(0.28f, 0.88f, visualFraction)),
                            ),
                        ),
                    ),
            )
        }

        // Subtle glowing halo + morphing elastic capsule
        Box(
            modifier = Modifier
                .graphicsLayer {
                    val baseScale = lerp(0.76f, 1f, visualFraction) * armedPopScale
                    scaleX = baseScale
                    scaleY = baseScale * (1f + visualFraction * 0.04f)
                }
                .clip(RoundedCornerShape(30.dp))
                .background(palette.accent.copy(alpha = haloAlpha))
                .padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .height(lerp(42f, 48f, visualFraction).dp)
                    .clip(pillShape)
                    .background(containerColor)
                    .border(
                        width = if (isArmed) 1.5.dp else 1.dp,
                        color = borderColor,
                        shape = pillShape,
                    )
                    .padding(horizontal = if (showLabel) 18.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Box(
                    modifier = Modifier.size(26.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val ringTrack = palette.borderColor.copy(alpha = 0.35f)
                    val ringProgressColor = if (isArmed) palette.onAccent else palette.accent
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 2.2.dp.toPx()
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                        drawArc(
                            color = ringTrack,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = ringProgressColor,
                            startAngle = -90f,
                            sweepAngle = 360f * clampedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer {
                                rotationZ = lerp(-28f, 0f, clampedProgress)
                            },
                    )
                }

                if (showLabel) {
                    Text(
                        text = if (isArmed) "Solte para buscar" else "Puxe para buscar",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = if (isArmed) FontWeight.Bold else FontWeight.SemiBold,
                        ),
                        color = labelColor,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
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
            text = "Deslize na borda lateral para navegar pelo alfabeto ★ A–Z ou puxe até esticar e solte para buscar. Segure em qualquer app para fixá-lo nos favoritos.",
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
