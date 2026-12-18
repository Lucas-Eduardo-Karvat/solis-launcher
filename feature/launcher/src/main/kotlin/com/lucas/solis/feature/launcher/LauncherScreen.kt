package com.lucas.solis.feature.launcher

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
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
import kotlinx.coroutines.launch
import com.lucas.solis.core.ui.R as CoreUiR

/**
 * Main Niagara-inspired home screen for Solis Launcher with custom style suites,
 * compact hidden-by-default A-Z rail, pull-down search, and the dedicated
 * "Solis Launcher" settings entry at the bottom of the app list.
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
    var activeLetter by remember { mutableStateOf<Char?>(null) }

    val safePadding = WindowInsets.safeDrawing.asPaddingValues()
    val railOnRight = prefs.alphabetSide == AlphabetSide.RIGHT
    val centeredList = prefs.listAlignment == ListAlignment.CENTER

    // Pull-down gesture at the top of the app list opens Search
    val pullThresholdPx = with(LocalDensity.current) { 110.dp.toPx() }
    var pullAccumulator by remember { mutableFloatStateOf(0f) }
    val pullToSearchConnection = remember(listState, pullThresholdPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val atTop = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset == 0
                if (source == NestedScrollSource.UserInput && atTop && available.y > 0f) {
                    pullAccumulator += available.y
                    if (pullAccumulator >= pullThresholdPx) {
                        pullAccumulator = 0f
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.onSearchToggle(true)
                    }
                } else if (available.y < 0f) {
                    pullAccumulator = 0f
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                pullAccumulator = 0f
                return Velocity.Zero
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Edge-to-edge wallpaper background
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
                // Top area: Search bar when active, or optional Search button (no Settings gear!)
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
                        IconButton(onClick = { viewModel.onSearchToggle(true) }) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Buscar apps",
                                tint = palette.textPrimary.copy(alpha = 0.85f),
                            )
                        }
                    }
                }

                // Main content area: list + compact A-Z rail
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .nestedScroll(pullToSearchConnection),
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
                                    AppListRow(
                                        label = "Solis Launcher",
                                        packageKey = "com.lucas.solis",
                                        icon = null,
                                        fallbackVectorRes = CoreUiR.drawable.ic_solis_sun,
                                        iconStyle = prefs.iconStyle,
                                        iconSizeDp = prefs.iconSizeScale.sizeDp,
                                        verticalPadding = rowVerticalPad,
                                        centered = centeredList,
                                        onClick = viewModel::onOpenSolisSettings,
                                        onLongClick = viewModel::onOpenSolisSettings,
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = listStartPadding,
                                end = listEndPadding,
                                top = 8.dp,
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
                                            .padding(top = 12.dp, bottom = 28.dp),
                                    )
                                }
                            }

                            if (state.favorites.isNotEmpty()) {
                                item(key = "favorites_header") {
                                    SectionHeader(
                                        title = "Favoritos",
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

                            // Dedicated "Solis Launcher" entry at the very end of the list
                            item(key = "solis_section_header") {
                                SectionHeader(
                                    title = "Solis",
                                    centered = centeredList,
                                    modifier = Modifier.padding(top = 22.dp),
                                )
                            }
                            item(key = "solis_launcher_entry") {
                                AppListRow(
                                    label = "Solis Launcher",
                                    packageKey = "com.lucas.solis",
                                    icon = null,
                                    fallbackVectorRes = CoreUiR.drawable.ic_solis_sun,
                                    iconStyle = prefs.iconStyle,
                                    iconSizeDp = prefs.iconSizeScale.sizeDp,
                                    verticalPadding = rowVerticalPad,
                                    centered = centeredList,
                                    onClick = viewModel::onOpenSolisSettings,
                                    onLongClick = viewModel::onOpenSolisSettings,
                                )
                            }
                        }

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
                    }
                }
            }
        }

        // Full-screen Solis Settings overlay
        AnimatedVisibility(
            visible = state.isSettingsOpen,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 12 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 12 }),
        ) {
            SolisSettingsScreen(
                preferences = prefs,
                favorites = state.favorites,
                hiddenApps = state.hiddenApps,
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
        AppContextMenuDialog(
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

@Composable
private fun SearchBarRow(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalSolisPalette.current
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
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
            IconButton(onClick = onClose) {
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
            focusedBorderColor = if (palette.isCartoon) palette.borderColor else palette.accent,
            unfocusedBorderColor = palette.borderColor,
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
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
                letterSpacing = 1.sp,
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
    verticalPadding: androidx.compose.ui.unit.Dp,
    centered: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val palette = LocalSolisPalette.current
    val textShadow = if (palette.useTextShadow) {
        Shadow(
            color = Color.Black.copy(alpha = 0.55f),
            offset = Offset(0f, 1.5f),
            blurRadius = 6f,
        )
    } else {
        null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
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
            )
            Spacer(modifier = Modifier.width(14.dp))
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

@Composable
private fun AppContextMenuDialog(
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
    val palette = LocalSolisPalette.current
    val dialogShape = RoundedCornerShape(20.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = dialogShape,
        modifier = if (palette.isCartoon) {
            Modifier.border(2.dp, palette.borderColor, dialogShape)
        } else {
            Modifier
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StyledAppIcon(
                    drawable = icon,
                    contentDescription = app.label,
                    iconStyle = if (iconStyle == IconVisualStyle.HIDDEN) IconVisualStyle.ORIGINAL else iconStyle,
                    sizeDp = 34,
                    packageKey = app.packageName,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = app.label,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        text = {
            Column {
                ContextMenuActionRow(
                    icon = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    label = if (isFavorite) "Remover dos favoritos" else "Adicionar aos favoritos",
                    onClick = onToggleFavorite,
                )
                ContextMenuActionRow(
                    icon = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    label = if (isHidden) "Mostrar na lista" else "Ocultar app",
                    onClick = onToggleHidden,
                )
                ContextMenuActionRow(
                    icon = Icons.Rounded.Info,
                    label = "Informações do app",
                    onClick = onAppInfo,
                )
                ContextMenuActionRow(
                    icon = Icons.Rounded.DeleteOutline,
                    label = "Desinstalar",
                    onClick = onUninstall,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = palette.accent)
            }
        },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ContextMenuActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val palette = LocalSolisPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .combinedClickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(text = label, color = palette.textPrimary, fontSize = 15.sp)
    }
}
