package com.lucas.solis.feature.launcher

import android.app.SearchManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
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
import com.lucas.solis.core.model.AlphabetFontSize
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AlphabetWaveIntensity
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.AppNotificationBadge
import com.lucas.solis.core.model.AppShortcutInfo
import com.lucas.solis.core.model.DailyUsageSnapshot
import com.lucas.solis.core.model.FavoriteFolder
import com.lucas.solis.core.model.IconVisualStyle
import com.lucas.solis.core.model.ListAlignment
import com.lucas.solis.core.ui.AppIconCache
import com.lucas.solis.core.ui.LocalSolisPalette
import com.lucas.solis.core.ui.SolisClockHeader
import com.lucas.solis.core.ui.SolisWallpaperBackground
import com.lucas.solis.core.ui.StyledAppIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs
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
 * Computes the negative LazyListState scroll offset that anchors a selected letter section
 * (and its first apps) near the comfortable vertical center thumb zone (~36% down from top),
 * while keeping ★ Favorites anchored cleanly at the top (0).
 */
internal fun computeCenteredAnchorOffsetPx(
    symbol: Char,
    viewportHeightPx: Int,
): Int {
    if (symbol == FAVORITES_STAR || viewportHeightPx <= 0) return 0
    return -(viewportHeightPx * 0.36f).toInt()
}

private data class AlphabetScrollRequest(
    val index: Int,
    val offsetPx: Int,
    val animate: Boolean,
    val seq: Int,
)

/**
 * Main minimalist one-handed home screen for Solis Launcher:
 * - Clean Favorites-only Home at rest (no search buttons).
 * - Slim ★ + A-Z side rail with a wide, full-height invisible touch strip; ★ Favorites sits
 *   seamlessly as the leading section of the continuous alphabet list rather than a separate tab.
 * - Pure elastic rubber-band pull-and-release search in the center-left zone (stretching the
 *   clock & apps downward with no floating buttons, opening Search + keyboard only on release).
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
    val mainListState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val context = LocalContext.current

    // Gently pre-warm icon bitmaps & accents off the main thread once apps are loaded
    LaunchedEffect(state.visibleApps.size) {
        if (state.visibleApps.isNotEmpty()) {
            delay(300)
            AppIconCache.prewarm(
                context = context,
                packageNames = state.visibleApps.map { it.preferenceKey },
                limit = 64,
            )
            viewModel.refreshDailyUsage()
        }
    }

    // Frame-coalesced scroll request with ergonomic center-screen anchoring
    var pendingScrollRequest by remember { mutableStateOf<AlphabetScrollRequest?>(null) }
    var scrollSeq by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        snapshotFlow { pendingScrollRequest }
            .collectLatest { req ->
                if (req != null) {
                    withFrameNanos { }
                    if (req.animate && abs(mainListState.firstVisibleItemIndex - req.index) <= 14) {
                        mainListState.animateScrollToItem(
                            index = req.index,
                            scrollOffset = req.offsetPx,
                        )
                    } else {
                        mainListState.scrollToItem(
                            index = req.index,
                            scrollOffset = req.offsetPx,
                        )
                    }
                    if (pendingScrollRequest == req) {
                        pendingScrollRequest = null
                    }
                }
            }
    }

    // Return cleanly and smoothly to the true top (0, 0) whenever collapsing back to Favorites Home
    val isScrolledDown by remember {
        derivedStateOf {
            mainListState.firstVisibleItemIndex > 0 || mainListState.firstVisibleItemScrollOffset > 0
        }
    }

    BackHandler(
        enabled = !state.isSettingsOpen &&
            !state.isSearching &&
            state.selectedAppForMenu == null &&
            state.openFolder == null &&
            state.pendingMindfulPauseApp == null &&
            (state.isBrowsingAllApps || isScrolledDown),
    ) {
        viewModel.returnToHomeTop()
    }

    LaunchedEffect(state.isBrowsingAllApps, state.homeResetTick) {
        if (!state.isBrowsingAllApps) {
            pendingScrollRequest = null
            if (mainListState.firstVisibleItemIndex > 0 || mainListState.firstVisibleItemScrollOffset > 0) {
                try {
                    if (mainListState.firstVisibleItemIndex > 10) {
                        mainListState.scrollToItem(4, 0)
                    }
                    mainListState.animateScrollToItem(0, 0)
                } finally {
                    if (mainListState.firstVisibleItemIndex != 0 ||
                        mainListState.firstVisibleItemScrollOffset != 0
                    ) {
                        mainListState.scrollToItem(0, 0)
                    }
                }
            }
        }
    }

    fun copyToClipboard(text: String) {
        val cm = context.getSystemService(ClipboardManager::class.java)
        cm?.setPrimaryClip(ClipData.newPlainText("Solis", text))
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun launchWebSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        val webIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
            putExtra(SearchManager.QUERY, trimmed)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            context.startActivity(webIntent)
            true
        }.getOrDefault(false)
        if (!launched) {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=${Uri.encode(trimmed)}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(browserIntent) }
        }
        viewModel.onSearchToggle(false)
    }

    fun launchPlayStoreSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://search?q=${Uri.encode(trimmed)}"),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            context.startActivity(marketIntent)
            true
        }.getOrDefault(false)
        if (!launched) {
            val fallback = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/search?q=${Uri.encode(trimmed)}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
        }
        viewModel.onSearchToggle(false)
    }

    val safePadding = WindowInsets.safeDrawing.asPaddingValues()
    val railOnRight = prefs.alphabetSide == AlphabetSide.RIGHT
    val centeredList = prefs.listAlignment == ListAlignment.CENTER

    val latestIsSearching by rememberUpdatedState(state.isSearching)
    val latestIsBrowsingAllApps by rememberUpdatedState(state.isBrowsingAllApps)
    val latestRailOnRight by rememberUpdatedState(railOnRight)
    val latestLetterIndexMap by rememberUpdatedState(state.letterToListIndex)

    fun openSearchWithHaptics() {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.onSearchToggle(true)
    }

    // Center-to-left pure elastic rubber-band pull-and-release search (0 recompositions!)
    var containerWidthPx by remember { mutableIntStateOf(1) }
    var containerHeightPx by remember { mutableIntStateOf(1) }
    var lastDownX by remember { mutableFloatStateOf(0f) }
    var gestureStartedAtTop by remember { mutableStateOf(true) }
    var rawPullDragPx by remember { mutableFloatStateOf(0f) }
    var isPullArmed by remember { mutableStateOf(false) }

    // Draw-phase-only stretch value (never read in Composition -> 0 recompositions!)
    val visualStretchPx = remember { mutableFloatStateOf(0f) }
    var reboundTrigger by remember { mutableIntStateOf(0) }

    val armDragDistancePx = with(density) { 145.dp.toPx() }
    val maxVisualStretchPx = with(density) { 136.dp.toPx() }
    val railExclusionPx = with(density) { (ALPHABET_TOUCH_WIDTH + 6.dp).toPx() }

    LaunchedEffect(reboundTrigger) {
        if (reboundTrigger > 0 && visualStretchPx.floatValue > 0.5f) {
            animate(
                initialValue = visualStretchPx.floatValue,
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.60f,
                    stiffness = 420f,
                ),
            ) { value, _ ->
                visualStretchPx.floatValue = value
            }
            visualStretchPx.floatValue = 0f
        }
    }

    fun handlePullRelease() {
        if (rawPullDragPx <= 0f && !isPullArmed && visualStretchPx.floatValue <= 0.5f) return
        val shouldOpenSearch = isPullArmed && !latestIsSearching
        rawPullDragPx = 0f
        isPullArmed = false
        if (shouldOpenSearch) {
            visualStretchPx.floatValue = 0f
            openSearchWithHaptics()
        } else if (visualStretchPx.floatValue > 0.5f) {
            reboundTrigger++
        }
    }

    val pullDownToSearchConnection = remember(
        armDragDistancePx,
        maxVisualStretchPx,
        railExclusionPx,
    ) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (rawPullDragPx > 0f && available.y < 0f) {
                    val consumedY = (-rawPullDragPx).coerceAtLeast(available.y)
                    rawPullDragPx = (rawPullDragPx + available.y).coerceAtLeast(0f)
                    visualStretchPx.floatValue = computeElasticPullStretch(
                        rawDragPx = rawPullDragPx,
                        armDistancePx = armDragDistancePx,
                        maxVisualStretchPx = maxVisualStretchPx,
                    )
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
                val atTop = mainListState.firstVisibleItemIndex == 0 &&
                    mainListState.firstVisibleItemScrollOffset == 0
                val inSearchPullZone = if (latestRailOnRight) {
                    lastDownX < (containerWidthPx - railExclusionPx)
                } else {
                    lastDownX > railExclusionPx
                }

                if (gestureStartedAtTop && atTop && inSearchPullZone) {
                    rawPullDragPx = (rawPullDragPx + available.y)
                        .coerceAtMost(armDragDistancePx * 2.4f)
                    visualStretchPx.floatValue = computeElasticPullStretch(
                        rawDragPx = rawPullDragPx,
                        armDistancePx = armDragDistancePx,
                        maxVisualStretchPx = maxVisualStretchPx,
                    )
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
            customWallpaperVersion = prefs.customWallpaperVersion,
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
                    enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                        expandVertically(
                            animationSpec = tween(180, easing = FastOutSlowInEasing),
                        ) +
                        slideInVertically(
                            animationSpec = tween(180, easing = FastOutSlowInEasing),
                            initialOffsetY = { -it / 4 },
                        ),
                    exit = fadeOut(tween(140, easing = FastOutSlowInEasing)) +
                        shrinkVertically(tween(160, easing = FastOutSlowInEasing)),
                ) {
                    SearchBarRow(
                        query = state.searchQuery,
                        onQueryChange = viewModel::onSearchQueryChange,
                        onSubmit = {
                            if (!viewModel.onSearchSubmit()) {
                                val calc = state.calculatorResult
                                if (calc != null) {
                                    copyToClipboard(calc.formattedValue)
                                } else {
                                    launchWebSearch(state.searchQuery)
                                }
                            }
                        },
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

                // Main content area: unified Home (★ Favorites + continuous A-Z) / Search + ★ A-Z rail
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
                                gestureStartedAtTop = mainListState.firstVisibleItemIndex == 0 &&
                                    mainListState.firstVisibleItemScrollOffset <= 4
                                do {
                                    val event = awaitPointerEvent(PointerEventPass.Final)
                                } while (event.changes.any { it.pressed })
                                handlePullRelease()
                            }
                        }
                        .nestedScroll(pullDownToSearchConnection),
                ) {
                    val listStartPadding = when {
                        centeredList -> 44.dp
                        railOnRight -> 24.dp
                        else -> 48.dp
                    }
                    val listEndPadding = when {
                        centeredList -> 44.dp
                        railOnRight -> 48.dp
                        else -> 24.dp
                    }
                    val rowVerticalPad = prefs.listDensity.verticalPaddingDp.dp
                    val onAppClickRef = remember(viewModel) { viewModel::onAppClick }
                    val onAppLongClickRef = remember(viewModel) { viewModel::onAppLongClick }
                    val onOpenStudioRef = remember(viewModel) { viewModel::onOpenSolisSettings }
                    val onAlarmClickRef = remember(viewModel) { viewModel::onAlarmWidgetClick }
                    val onCalendarClickRef = remember(viewModel) { viewModel::onCalendarWidgetClick }
                    val onWeatherClickRef = remember(viewModel) { { viewModel.refreshWeather(force = true) } }
                    val onMediaPlayPauseRef = remember(viewModel) { viewModel::onMediaPlayPause }
                    val onMediaSkipNextRef = remember(viewModel) { viewModel::onMediaSkipNext }
                    val onMediaAppClickRef = remember(viewModel) { viewModel::onMediaAppClick }

                    // Pure GPU-phase elastic stretch (zero recompositions during drag or spring-back)
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val stretch = if (!latestIsSearching) visualStretchPx.floatValue else 0f
                            if (stretch > 0.5f) {
                                val fraction = (stretch / maxVisualStretchPx).coerceIn(0f, 1f)
                                transformOrigin = TransformOrigin(0.5f, 0f)
                                translationY = stretch
                                scaleY = 1f + fraction * 0.048f
                                scaleX = 1f - fraction * 0.010f
                            }
                        }

                    Crossfade(
                        targetState = state.isSearching,
                        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                        label = "homeSearchTransition",
                    ) { searching ->
                        if (searching) {
                            val trimmedSearch = state.searchQuery.trim()
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = listStartPadding,
                                    end = listEndPadding,
                                    top = 6.dp,
                                    bottom = 36.dp,
                                ),
                            ) {
                                state.calculatorResult?.let { calc ->
                                    item(
                                        key = "search_calculator_card",
                                        contentType = 10,
                                    ) {
                                        CalculatorResultCard(
                                            result = calc,
                                            onCopy = { copyToClipboard(calc.formattedValue) },
                                            modifier = Modifier.padding(bottom = 10.dp),
                                        )
                                    }
                                }

                                items(
                                    items = state.filteredApps,
                                    key = { "search_${it.componentKey}" },
                                    contentType = { HomeListEntry.TYPE_APP_ROW },
                                ) { app ->
                                    AppListRow(
                                        app = app,
                                        iconStyle = prefs.iconStyle,
                                        externalIconPackPackage = prefs.externalIconPackPackage,
                                        iconSizeDp = prefs.iconSizeScale.sizeDp,
                                        verticalPadding = rowVerticalPad,
                                        centered = centeredList,
                                        notificationBadge = if (prefs.showNotificationBadges) {
                                            state.widgets.notificationBadges[app.packageName]
                                        } else {
                                            null
                                        },
                                        onAppClick = onAppClickRef,
                                        onAppLongClick = onAppLongClickRef,
                                    )
                                }

                                if (state.showSolisSettingsInSearch) {
                                    item(
                                        key = "search_solis_settings",
                                        contentType = HomeListEntry.TYPE_SOLIS_ENTRY,
                                    ) {
                                        SolisBottomEntryRow(
                                            iconStyle = prefs.iconStyle,
                                            iconSizeDp = prefs.iconSizeScale.sizeDp,
                                            verticalPadding = rowVerticalPad,
                                            centered = centeredList,
                                            onClick = onOpenStudioRef,
                                        )
                                    }
                                }

                                if (trimmedSearch.isNotEmpty()) {
                                    item(
                                        key = "search_web_action",
                                        contentType = 11,
                                    ) {
                                        SearchExternalActionRow(
                                            icon = Icons.Rounded.Public,
                                            label = "Buscar \"$trimmedSearch\" no Google",
                                            onClick = { launchWebSearch(trimmedSearch) },
                                            modifier = Modifier.padding(top = 8.dp),
                                        )
                                    }
                                    item(
                                        key = "search_store_action",
                                        contentType = 11,
                                    ) {
                                        SearchExternalActionRow(
                                            icon = Icons.Rounded.Shop,
                                            label = "Procurar \"$trimmedSearch\" na Play Store",
                                            onClick = { launchPlayStoreSearch(trimmedSearch) },
                                        )
                                    }
                                }
                            }
                        } else {
                            // Dynamic bottom breathing room allows even the final letters (V/Y/Z)
                            // to anchor comfortably near the vertical center thumb zone!
                            val dynamicBottomPad = if (state.isBrowsingAllApps) {
                                with(density) { (containerHeightPx * 0.44f).toDp() }.coerceIn(180.dp, 360.dp)
                            } else {
                                52.dp
                            }

                            Box(modifier = Modifier.fillMaxSize()) {
                                // Unified continuous list powered by precomputed typed HomeListEntry items
                                LazyColumn(
                                    state = mainListState,
                                    modifier = contentModifier,
                                    contentPadding = PaddingValues(
                                        start = listStartPadding,
                                        end = listEndPadding,
                                        top = if (prefs.showSearchIcon) 8.dp else 32.dp,
                                        bottom = dynamicBottomPad,
                                    ),
                                ) {
                                    items(
                                        items = state.homeEntries,
                                        key = { it.key },
                                        contentType = { it.contentType },
                                    ) { entry ->
                                        when (entry) {
                                            HomeListEntry.Clock -> SolisClockHeader(
                                                use24HourFormat = prefs.use24HourFormat,
                                                horizontalAlignment = if (centeredList) {
                                                    Alignment.CenterHorizontally
                                                } else {
                                                    Alignment.Start
                                                },
                                                showWidgets = prefs.showWidgets,
                                                showCalendarWidget = prefs.showCalendarWidget,
                                                showMediaMiniPlayer = prefs.showMediaMiniPlayer,
                                                widgets = state.widgets,
                                                onAlarmClick = onAlarmClickRef,
                                                onWeatherClick = onWeatherClickRef,
                                                onCalendarClick = onCalendarClickRef,
                                                onMediaPlayPause = onMediaPlayPauseRef,
                                                onMediaSkipNext = onMediaSkipNextRef,
                                                onMediaAppClick = onMediaAppClickRef,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .combinedClickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null,
                                                        onClick = {},
                                                        onLongClick = onOpenStudioRef,
                                                    )
                                                    .padding(top = 8.dp, bottom = 28.dp),
                                            )

                                            HomeListEntry.FavoritesHeader -> FavoritesSectionHeader(
                                                centered = centeredList,
                                                modifier = Modifier.padding(top = 4.dp),
                                            )

                                            is HomeListEntry.FolderRow -> FavoriteFolderRow(
                                                folder = entry.folder,
                                                memberApps = entry.memberApps,
                                                iconStyle = prefs.iconStyle,
                                                iconSizeDp = prefs.iconSizeScale.sizeDp,
                                                verticalPadding = rowVerticalPad,
                                                centered = centeredList,
                                                onOpenFolder = { viewModel.openFolder(entry.folder.id) },
                                            )

                                            is HomeListEntry.AppRow -> AppListRow(
                                                app = entry.app,
                                                iconStyle = prefs.iconStyle,
                                                externalIconPackPackage = prefs.externalIconPackPackage,
                                                iconSizeDp = prefs.iconSizeScale.sizeDp,
                                                verticalPadding = rowVerticalPad,
                                                centered = centeredList,
                                                notificationBadge = if (prefs.showNotificationBadges) {
                                                    state.widgets.notificationBadges[entry.app.packageName]
                                                } else {
                                                    null
                                                },
                                                showNotificationPreview = entry.key.startsWith("fav_"),
                                                onAppClick = onAppClickRef,
                                                onAppLongClick = onAppLongClickRef,
                                                onHorizontalSwipe = if (entry.key.startsWith("fav_")) {
                                                    { onAppLongClickRef(entry.app) }
                                                } else {
                                                    null
                                                },
                                            )

                                            is HomeListEntry.SectionTitle -> SectionHeader(
                                                title = entry.title,
                                                centered = centeredList,
                                                modifier = Modifier.padding(top = entry.topPaddingDp.dp),
                                            )

                                            HomeListEntry.EmptyFavoritesCard -> EmptyFavoritesHintCard(
                                                onOpenStudio = onOpenStudioRef,
                                            )

                                            HomeListEntry.EmptyFavoritesInline -> Text(
                                                text = "Nenhum favorito fixado ainda — segure em um app para fixar",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                                color = palette.textSecondary.copy(alpha = 0.85f),
                                                modifier = Modifier.padding(vertical = 8.dp),
                                            )

                                            HomeListEntry.SolisHeader -> SolisSectionHeader(
                                                centered = centeredList,
                                                modifier = Modifier.padding(top = 24.dp),
                                            )

                                            HomeListEntry.SolisEntry -> SolisBottomEntryRow(
                                                iconStyle = prefs.iconStyle,
                                                iconSizeDp = prefs.iconSizeScale.sizeDp,
                                                verticalPadding = rowVerticalPad,
                                                centered = centeredList,
                                                onClick = onOpenStudioRef,
                                            )

                                            is HomeListEntry.MindfulUsage -> MindfulUsageCard(
                                                snapshot = entry.snapshot,
                                                iconStyle = prefs.iconStyle,
                                                modifier = Modifier.padding(top = 14.dp, bottom = 6.dp),
                                            )

                                            HomeListEntry.BottomSpacer -> Spacer(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(180.dp)
                                                    .combinedClickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null,
                                                        onClick = {},
                                                        onLongClick = onOpenStudioRef,
                                                    ),
                                            )
                                        }
                                    }
                                }

                                // Isolated alphabet rail + bubble scope so scrubbing never recomposes LauncherScreen
                                AlphabetRailOverlay(
                                    letters = state.availableLetters,
                                    alwaysVisible = prefs.alphabetAlwaysVisible,
                                    railOnRight = railOnRight,
                                    fontSize = prefs.alphabetFontSize,
                                    waveIntensity = prefs.alphabetWaveIntensity,
                                    showBubble = prefs.showAlphabetBubble,
                                    hapticsEnabled = prefs.alphabetHapticsEnabled,
                                    containerHeightPx = containerHeightPx,
                                    onSymbolSelected = { symbol, isInitialTouch ->
                                        val targetIndex = latestLetterIndexMap[symbol] ?: 0
                                        val anchorOffset = computeCenteredAnchorOffsetPx(
                                            symbol = symbol,
                                            viewportHeightPx = containerHeightPx,
                                        )
                                        val wasAlreadyBrowsing = latestIsBrowsingAllApps
                                        if (!wasAlreadyBrowsing) {
                                            viewModel.setBrowsingAllApps(true)
                                        }
                                        scrollSeq++
                                        pendingScrollRequest = AlphabetScrollRequest(
                                            index = targetIndex,
                                            offsetPx = anchorOffset,
                                            animate = isInitialTouch && wasAlreadyBrowsing,
                                            seq = scrollSeq,
                                        )
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Full-screen Solis Studio overlay
        AnimatedVisibility(
            visible = state.isSettingsOpen,
            enter = fadeIn(tween(200, easing = FastOutSlowInEasing)) + slideInVertically(
                animationSpec = tween(200, easing = FastOutSlowInEasing),
                initialOffsetY = { it / 16 },
            ),
            exit = fadeOut(tween(160, easing = FastOutSlowInEasing)) + slideOutVertically(
                animationSpec = tween(160, easing = FastOutSlowInEasing),
                targetOffsetY = { it / 16 },
            ),
        ) {
            SolisSettingsScreen(
                preferences = prefs,
                widgets = state.widgets,
                allApps = state.visibleApps,
                sampleApps = sampleAppsForStudio,
                favorites = state.favorites,
                hiddenApps = state.hiddenApps,
                onApplyPreset = viewModel::applyStylePreset,
                onWallpaperChange = viewModel::setWallpaperStyle,
                onCustomWallpaperImported = viewModel::onCustomWallpaperImported,
                onIconStyleChange = viewModel::setIconStyle,
                onExternalIconPackChange = viewModel::setExternalIconPackPackage,
                onFontChange = viewModel::setFontStyle,
                onTextSizeChange = viewModel::setTextSizeScale,
                onIconSizeChange = viewModel::setIconSizeScale,
                onAlphabetAlwaysVisibleChange = viewModel::setAlphabetAlwaysVisible,
                onAlphabetSideChange = viewModel::setAlphabetSide,
                onAlphabetFontSizeChange = viewModel::setAlphabetFontSize,
                onAlphabetWaveIntensityChange = viewModel::setAlphabetWaveIntensity,
                onShowAlphabetBubbleChange = viewModel::setShowAlphabetBubble,
                onAlphabetHapticsChange = viewModel::setAlphabetHapticsEnabled,
                onShowClockChange = viewModel::setShowClock,
                onShowWidgetsChange = viewModel::setShowWidgets,
                onShowCalendarWidgetChange = viewModel::setShowCalendarWidget,
                onRefreshCalendar = viewModel::refreshCalendarEvent,
                onShowMindfulUsageCardChange = viewModel::setShowMindfulUsageCard,
                onMindfulCardPlacementChange = viewModel::setMindfulCardPlacement,
                onOpenUsageAccessSettings = viewModel::openUsageAccessSettings,
                onShowNotificationBadgesChange = viewModel::setShowNotificationBadges,
                onShowMediaMiniPlayerChange = viewModel::setShowMediaMiniPlayer,
                onWeatherUseFixedLocationChange = viewModel::setWeatherUseFixedLocation,
                onSearchWeatherCities = viewModel::searchWeatherCities,
                onSelectWeatherCity = viewModel::setWeatherFixedCity,
                onRefreshWeather = { viewModel.refreshWeather(force = true) },
                onUse24HourChange = viewModel::setUse24HourFormat,
                onShowSearchIconChange = viewModel::setShowSearchIcon,
                onListAlignmentChange = viewModel::setListAlignment,
                onListDensityChange = viewModel::setListDensity,
                onToggleFavorite = viewModel::toggleFavorite,
                onMoveFavorite = viewModel::moveFavorite,
                onSaveFolder = viewModel::saveFavoriteFolder,
                onDeleteFolder = viewModel::deleteFavoriteFolder,
                onExportBackupJson = viewModel::exportBackupJson,
                onImportBackupJson = viewModel::importBackupJson,
                onUnhideApp = viewModel::toggleHidden,
                onResetToDefaults = viewModel::resetCustomizationToDefaults,
                onBack = { viewModel.setSettingsOpen(false) },
            )
        }
    }

    var appToRename by remember { mutableStateOf<AppInfo?>(null) }

    state.selectedAppForMenu?.let { app ->
        val isFav = app.preferenceKey in prefs.favoritePackages
        val isHidden = app.preferenceKey in prefs.hiddenPackages
        val isPaused = app.preferenceKey in prefs.mindfulPausePackages
        AppContextBottomSheet(
            app = app,
            iconStyle = prefs.iconStyle,
            shortcuts = state.selectedAppShortcuts,
            isFavorite = isFav,
            isHidden = isHidden,
            isMindfulPauseEnabled = isPaused,
            onShortcutClick = viewModel::launchShortcut,
            onToggleFavorite = { viewModel.toggleFavorite(app) },
            onToggleHidden = { viewModel.toggleHidden(app) },
            onToggleMindfulPause = { viewModel.toggleMindfulPause(app) },
            onRename = {
                viewModel.dismissAppMenu()
                appToRename = app
            },
            onAppInfo = { viewModel.openAppInfo(app) },
            onUninstall = { viewModel.uninstallApp(app) },
            onDismiss = viewModel::dismissAppMenu,
        )
    }

    appToRename?.let { target ->
        RenameAppDialog(
            app = target,
            hasCustomLabel = target.preferenceKey in prefs.customAppLabels,
            onSave = { newLabel ->
                viewModel.setCustomAppLabel(target, newLabel)
                appToRename = null
            },
            onReset = {
                viewModel.setCustomAppLabel(target, null)
                appToRename = null
            },
            onDismiss = { appToRename = null },
        )
    }

    state.openFolder?.let { (folder, members) ->
        FolderPopupDialog(
            folder = folder,
            memberApps = members,
            iconStyle = prefs.iconStyle,
            onAppClick = { app ->
                viewModel.dismissFolder()
                viewModel.onAppClick(app)
            },
            onAppLongClick = { app ->
                viewModel.dismissFolder()
                viewModel.onAppLongClick(app)
            },
            onDismiss = viewModel::dismissFolder,
        )
    }

    state.pendingMindfulPauseApp?.let { pausedApp ->
        MindfulPauseDialog(
            app = pausedApp,
            iconStyle = prefs.iconStyle,
            onProceed = viewModel::confirmMindfulPauseLaunch,
            onCancel = viewModel::dismissMindfulPause,
        )
    }
}

/**
 * Isolated recomposition scope for the ★ + A-Z rail and floating preview bubble so scrubbing
 * letters never invalidates or recomposes [LauncherScreen] or its [LazyColumn].
 */
@Composable
private fun AlphabetRailOverlay(
    letters: List<Char>,
    alwaysVisible: Boolean,
    railOnRight: Boolean,
    fontSize: AlphabetFontSize,
    waveIntensity: AlphabetWaveIntensity,
    showBubble: Boolean,
    hapticsEnabled: Boolean,
    containerHeightPx: Int,
    onSymbolSelected: (symbol: Char, isInitialTouch: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var lastBubbleSymbol by remember { mutableStateOf(FAVORITES_STAR) }
    val sharedWaveYPx = remember { mutableFloatStateOf(0f) }

    val bubbleHalfPx = with(density) { 36.dp.toPx() }
    val bubbleMinTopPx = with(density) { 24.dp.toPx() }
    val bubbleMaxTopPx = (containerHeightPx - bubbleHalfPx * 2f - bubbleMinTopPx)
        .coerceAtLeast(bubbleMinTopPx)
    val bubbleEdgeOffsetDp = (waveIntensity.maxArchDp + 48f).coerceIn(72f, 118f).dp

    Box(modifier = modifier) {
        AlphabetRail(
            letters = letters,
            activeLetter = activeLetter,
            alwaysVisible = alwaysVisible,
            isRightSide = railOnRight,
            fontSize = fontSize,
            waveIntensity = waveIntensity,
            hapticsEnabled = hapticsEnabled,
            sharedWaveYPx = sharedWaveYPx,
            onLetterSelected = { symbol, isInitialTouch ->
                if (symbol != activeLetter) {
                    activeLetter = symbol
                    lastBubbleSymbol = symbol
                    onSymbolSelected(symbol, isInitialTouch)
                }
            },
            onInteractionEnd = { activeLetter = null },
            modifier = Modifier.align(
                if (railOnRight) Alignment.CenterEnd else Alignment.CenterStart,
            ),
        )

        if (showBubble) {
            // Elevated high-contrast indicator gliding beside the active wave crest (GPU-only translationY)
            Box(
                modifier = Modifier
                    .align(if (railOnRight) Alignment.TopEnd else Alignment.TopStart)
                    .padding(
                        end = if (railOnRight) bubbleEdgeOffsetDp else 0.dp,
                        start = if (railOnRight) 0.dp else bubbleEdgeOffsetDp,
                    )
                    .graphicsLayer {
                        val rawTop = sharedWaveYPx.floatValue - bubbleHalfPx
                        translationY = rawTop.coerceIn(bubbleMinTopPx, bubbleMaxTopPx)
                    },
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = activeLetter != null,
                    enter = fadeIn(tween(95)) + scaleIn(
                        initialScale = 0.78f,
                        animationSpec = spring(
                            dampingRatio = 0.72f,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    ),
                    exit = fadeOut(tween(130)) + scaleOut(targetScale = 0.84f),
                ) {
                    AlphabetPreviewBubble(letter = lastBubbleSymbol)
                }
            }
        }
    }
}

/**
 * Trailing ☀ SOLIS section header matching [FavoritesSectionHeader] at the end of the continuous list,
 * grouping Solis Launcher and future Solis companion apps (Tasks, Alarm).
 */
@Composable
private fun SolisSectionHeader(
    centered: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) {
            Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        } else {
            Arrangement.spacedBy(6.dp, Alignment.Start)
        },
    ) {
        Icon(
            imageVector = Icons.Rounded.WbSunny,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = "SOLIS",
            style = MaterialTheme.typography.labelMedium.copy(
                color = palette.accent,
                letterSpacing = 1.4.sp,
            ),
        )
    }
}

/**
 * Leading ★ FAVORITOS section header matching the minimalist A-Z [SectionHeader] style
 * when browsing the unified continuous alphabet list.
 */
@Composable
private fun FavoritesSectionHeader(
    centered: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) {
            Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        } else {
            Arrangement.spacedBy(6.dp, Alignment.Start)
        },
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = "FAVORITOS",
            style = MaterialTheme.typography.labelMedium.copy(
                color = palette.accent,
                letterSpacing = 1.4.sp,
            ),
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
        placeholder = { Text("Buscar apps, calcular ou pesquisar...", color = palette.textSecondary) },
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
    app: AppInfo,
    iconStyle: IconVisualStyle,
    iconSizeDp: Int,
    verticalPadding: Dp,
    centered: Boolean,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    externalIconPackPackage: String = "",
    notificationBadge: AppNotificationBadge? = null,
    showNotificationPreview: Boolean = false,
    onHorizontalSwipe: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val swipeThresholdPx = remember(density) { with(density) { 52.dp.toPx() } }
    val textShadow = remember(palette.useTextShadow) {
        if (palette.useTextShadow) {
            Shadow(
                color = Color.Black.copy(alpha = 0.45f),
                offset = Offset(0f, 1.5f),
                blurRadius = 6f,
            )
        } else {
            null
        }
    }
    val clickHandler = remember(app, onAppClick) { { onAppClick(app) } }
    val longClickHandler = remember(app, onAppLongClick) { { onAppLongClick(app) } }
    val swipeModifier = if (onHorizontalSwipe != null) {
        Modifier.pointerInput(app.componentKey, onHorizontalSwipe) {
            var accumulatedDx = 0f
            var fired = false
            detectHorizontalDragGestures(
                onDragStart = {
                    accumulatedDx = 0f
                    fired = false
                },
                onDragEnd = {
                    accumulatedDx = 0f
                    fired = false
                },
                onDragCancel = {
                    accumulatedDx = 0f
                    fired = false
                },
                onHorizontalDrag = { _, dragAmount ->
                    accumulatedDx += dragAmount
                    if (!fired && abs(accumulatedDx) >= swipeThresholdPx) {
                        fired = true
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onHorizontalSwipe()
                    }
                },
            )
        }
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .then(swipeModifier)
            .combinedClickable(
                onClick = clickHandler,
                onLongClick = longClickHandler,
            )
            .padding(vertical = verticalPadding, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
    ) {
        if (iconStyle != IconVisualStyle.HIDDEN || externalIconPackPackage.isNotBlank()) {
            StyledAppIcon(
                contentDescription = app.label,
                iconStyle = iconStyle,
                sizeDp = iconSizeDp,
                packageKey = app.preferenceKey,
                label = app.label,
                externalIconPackPackage = externalIconPackPackage,
            )
            Spacer(modifier = Modifier.width(15.dp))
        }
        Column(modifier = if (centered) Modifier else Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = palette.textPrimary,
                    shadow = textShadow,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val preview = notificationBadge?.previewText
            if (showNotificationPreview && !preview.isNullOrBlank()) {
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 11.5.sp,
                        color = palette.textSecondary.copy(alpha = 0.85f),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (notificationBadge != null && notificationBadge.count > 0 && !centered) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(palette.accent.copy(alpha = 0.22f))
                    .border(0.75.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (notificationBadge.count > 9) "9+" else notificationBadge.count.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.accent,
                )
            }
        }
    }
}

/**
 * Modern Material 3 ModalBottomSheet displayed on long-pressing an application.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppContextBottomSheet(
    app: AppInfo,
    iconStyle: IconVisualStyle,
    shortcuts: List<AppShortcutInfo>,
    isFavorite: Boolean,
    isHidden: Boolean,
    isMindfulPauseEnabled: Boolean,
    onShortcutClick: (AppShortcutInfo) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleHidden: () -> Unit,
    onToggleMindfulPause: () -> Unit,
    onRename: () -> Unit,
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
                    contentDescription = app.label,
                    iconStyle = if (iconStyle == IconVisualStyle.HIDDEN) IconVisualStyle.ORIGINAL else iconStyle,
                    sizeDp = 44,
                    packageKey = app.preferenceKey,
                    label = app.label,
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (app.isWorkProfile) "${app.label} (Trabalho)" else app.label,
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

            if (shortcuts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    shortcuts.forEach { shortcut ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(tileBg)
                                .border(0.8.dp, tileBorder, RoundedCornerShape(14.dp))
                                .clickable { onShortcutClick(shortcut) }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = shortcut.label,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFF8FAFC),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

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
                    icon = Icons.Rounded.HourglassTop,
                    label = if (isMindfulPauseEnabled) "Remover pausa 2s" else "Pausa consciente",
                    tint = if (isMindfulPauseEnabled) Color(0xFF34D399) else Color(0xFFA78BFA),
                    tileBg = tileBg,
                    tileBorder = tileBorder,
                    onClick = onToggleMindfulPause,
                    modifier = Modifier.weight(1f),
                )
                SheetActionTile(
                    icon = Icons.Rounded.Info,
                    label = "Informações",
                    tint = Color(0xFFCBD5E1),
                    tileBg = tileBg,
                    tileBorder = tileBorder,
                    onClick = onAppInfo,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SheetActionTile(
                    icon = Icons.Rounded.Edit,
                    label = "Renomear",
                    tint = Color(0xFF38BDF8),
                    tileBg = tileBg,
                    tileBorder = tileBorder,
                    onClick = onRename,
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
private fun FavoriteFolderRow(
    folder: FavoriteFolder,
    memberApps: List<AppInfo>,
    iconStyle: IconVisualStyle,
    iconSizeDp: Int,
    verticalPadding: Dp,
    centered: Boolean,
    onOpenFolder: () -> Unit,
) {
    val palette = LocalSolisPalette.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val swipeThresholdPx = remember(density) { with(density) { 52.dp.toPx() } }
    val textShadow = remember(palette.useTextShadow) {
        if (palette.useTextShadow) {
            Shadow(
                color = Color.Black.copy(alpha = 0.45f),
                offset = Offset(0f, 1.5f),
                blurRadius = 6f,
            )
        } else {
            null
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .pointerInput(folder.id) {
                var dx = 0f
                var fired = false
                detectHorizontalDragGestures(
                    onDragStart = {
                        dx = 0f
                        fired = false
                    },
                    onHorizontalDrag = { _, delta ->
                        dx += delta
                        if (!fired && abs(dx) >= swipeThresholdPx) {
                            fired = true
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenFolder()
                        }
                    },
                )
            }
            .clickable(onClick = onOpenFolder)
            .padding(vertical = verticalPadding, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
    ) {
        if (iconStyle != IconVisualStyle.HIDDEN) {
            val shape = RoundedCornerShape(percent = 34)
            Box(
                modifier = Modifier
                    .size(iconSizeDp.dp)
                    .clip(shape)
                    .background(palette.surface.copy(alpha = 0.65f))
                    .border(0.9.dp, palette.accent.copy(alpha = 0.48f), shape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = folder.name,
                    tint = palette.accent,
                    modifier = Modifier.size((iconSizeDp * 0.56f).dp),
                )
            }
            Spacer(modifier = Modifier.width(15.dp))
        }
        Column(modifier = if (centered) Modifier else Modifier.weight(1f)) {
            Text(
                text = folder.name,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Medium,
                    shadow = textShadow,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${memberApps.size} apps",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 11.5.sp,
                    color = palette.textSecondary.copy(alpha = 0.80f),
                ),
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderPopupDialog(
    folder: FavoriteFolder,
    memberApps: List<AppInfo>,
    iconStyle: IconVisualStyle,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xF0131720),
        titleContentColor = Color(0xFFF8FAFC),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = Color(0xFFFFB84D),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = folder.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(memberApps, key = { "folder_member_${it.componentKey}" }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = { onAppClick(app) },
                                onLongClick = { onAppLongClick(app) },
                            )
                            .padding(horizontal = 8.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StyledAppIcon(
                            contentDescription = app.label,
                            iconStyle = if (iconStyle == IconVisualStyle.HIDDEN) IconVisualStyle.ORIGINAL else iconStyle,
                            sizeDp = 32,
                            packageKey = app.preferenceKey,
                            label = app.label,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = app.label,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFF8FAFC),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = Color(0xFF94A3B8))
            }
        },
    )
}

@Composable
private fun RenameAppDialog(
    app: AppInfo,
    hasCustomLabel: Boolean,
    onSave: (String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember(app) { mutableStateOf(app.label) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF131720),
        titleContentColor = Color(0xFFF8FAFC),
        title = {
            Text(
                text = "Renomear app",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    placeholder = { Text("Novo nome...", color = Color(0xFF94A3B8)) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF0A0C10),
                        unfocusedContainerColor = Color(0xFF0A0C10),
                        focusedBorderColor = Color(0xFFFFB84D),
                        unfocusedBorderColor = Color(0xFF202737),
                        focusedTextColor = Color(0xFFF8FAFC),
                        unfocusedTextColor = Color(0xFFF8FAFC),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (hasCustomLabel) {
                    TextButton(onClick = onReset) {
                        Text("Restaurar nome original", color = Color(0xFFFFB84D))
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color(0xFF94A3B8))
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(text) },
                enabled = text.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFB84D),
                    contentColor = Color(0xFF1F1300),
                ),
            ) {
                Text("Salvar")
            }
        },
    )
}

/**
 * Horizontal rectangular Mindful Usage card displaying today's total screen time
 * and Top 3 apps with smooth animated horizontal progress bars.
 */
@Composable
private fun MindfulUsageCard(
    snapshot: DailyUsageSnapshot,
    iconStyle: IconVisualStyle,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current
    val shape = RoundedCornerShape(18.dp)
    var animatedIn by remember { mutableStateOf(false) }

    LaunchedEffect(snapshot.totalMillis) {
        animatedIn = true
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface.copy(alpha = 0.62f))
            .border(0.8.dp, palette.borderColor.copy(alpha = 0.45f), shape)
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.SelfImprovement,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "USO HOJE",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                ),
                color = palette.textSecondary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = snapshot.formattedTotal,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.accent,
            )
        }

        snapshot.topApps.forEachIndexed { idx, entry ->
            val targetFraction = if (animatedIn) entry.fillFraction else 0f
            val animatedFill by animateFloatAsState(
                targetValue = targetFraction,
                animationSpec = tween(
                    durationMillis = 580 + idx * 110,
                    easing = FastOutSlowInEasing,
                ),
                label = "usageBar_$idx",
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (iconStyle != IconVisualStyle.HIDDEN) {
                        StyledAppIcon(
                            contentDescription = null,
                            iconStyle = iconStyle,
                            sizeDp = 18,
                            packageKey = entry.packageName,
                            label = entry.label,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = entry.formattedDuration,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                        color = palette.textSecondary,
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(palette.textSecondary.copy(alpha = 0.16f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFill.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                palette.accent.copy(
                                    alpha = when (idx) {
                                        0 -> 0.95f
                                        1 -> 0.72f
                                        else -> 0.50f
                                    },
                                ),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun MindfulPauseDialog(
    app: AppInfo,
    iconStyle: IconVisualStyle,
    onProceed: () -> Unit,
    onCancel: () -> Unit,
) {
    var ready by remember(app) { mutableStateOf(false) }
    var progressTarget by remember(app) { mutableFloatStateOf(0f) }
    val progress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 2_000, easing = FastOutSlowInEasing),
        label = "mindfulPauseBar",
    )

    LaunchedEffect(app) {
        progressTarget = 1f
        delay(2_000)
        ready = true
    }

    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = Color(0xFF131720),
        titleContentColor = Color(0xFFF8FAFC),
        textContentColor = Color(0xFF94A3B8),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StyledAppIcon(
                    contentDescription = app.label,
                    iconStyle = if (iconStyle == IconVisualStyle.HIDDEN) IconVisualStyle.ORIGINAL else iconStyle,
                    sizeDp = 32,
                    packageKey = app.preferenceKey,
                    label = app.label,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Abrir ${app.label}?",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (ready) {
                        "Se precisar mesmo agora, toque para continuar."
                    } else {
                        "Respire fundo por um instante..."
                    },
                    fontSize = 13.5.sp,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFF202737)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color(0xFFFFB84D)),
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Voltar", color = Color(0xFF94A3B8))
            }
        },
        confirmButton = {
            Button(
                onClick = onProceed,
                enabled = ready,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFB84D),
                    contentColor = Color(0xFF1F1300),
                ),
            ) {
                Text("Abrir")
            }
        },
    )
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

@Composable
private fun CalculatorResultCard(
    result: CalculatorResult,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current
    var copied by remember(result) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500)
            copied = false
        }
    }

    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface.copy(alpha = 0.72f))
            .border(0.9.dp, palette.accent.copy(alpha = 0.45f), shape)
            .clickable {
                onCopy()
                copied = true
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Calculate,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = result.expression,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "= ${result.formattedValue}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                contentDescription = if (copied) "Copiado" else "Copiar resultado",
                tint = palette.accent,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = if (copied) "Copiado" else "Copiar",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                color = palette.accent,
            )
        }
    }
}

@Composable
private fun SearchExternalActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSolisPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accent.copy(alpha = 0.88f),
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = palette.textSecondary.copy(alpha = 0.65f),
            modifier = Modifier.size(18.dp),
        )
    }
}
