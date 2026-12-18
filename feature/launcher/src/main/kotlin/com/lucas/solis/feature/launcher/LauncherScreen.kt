package com.lucas.solis.feature.launcher

import android.content.Intent
import android.graphics.drawable.Drawable
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.ui.AppIconImage
import com.lucas.solis.core.ui.SolisClockHeader
import kotlinx.coroutines.launch

/**
 * Main Niagara-inspired home screen for Solis Launcher.
 */
@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var activeLetter by remember { mutableStateOf<Char?>(null) }

    val safePadding = WindowInsets.safeDrawing.asPaddingValues()
    val railOnRight = state.preferences.alphabetSide == AlphabetSide.RIGHT

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(safePadding),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: search field when active, otherwise subtle Search & Settings actions
            if (state.isSearching) {
                SearchBarRow(
                    query = state.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    onSubmit = viewModel::onSearchSubmit,
                    onClose = { viewModel.onSearchToggle(false) },
                )
            } else {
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
                            tint = Color.White.copy(alpha = 0.85f),
                        )
                    }
                    IconButton(onClick = { viewModel.setSettingsOpen(true) }) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Configurações do Solis",
                            tint = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            // Main content area: list + A-Z rail
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val listStartPadding = if (railOnRight) 24.dp else 48.dp
                val listEndPadding = if (railOnRight) 48.dp else 24.dp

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
                                app = app,
                                showIcon = state.preferences.showAppIcons,
                                icon = viewModel.getAppIcon(app.packageName),
                                onClick = { viewModel.onAppClick(app) },
                                onLongClick = { viewModel.onAppLongClick(app) },
                            )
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
                        item(key = "clock_header") {
                            SolisClockHeader(
                                modifier = Modifier.padding(top = 12.dp, bottom = 28.dp),
                            )
                        }

                        if (state.favorites.isNotEmpty()) {
                            item(key = "favorites_header") {
                                SectionHeader(title = "Favoritos")
                            }
                            items(
                                items = state.favorites,
                                key = { "fav_${it.componentKey}" },
                            ) { app ->
                                AppListRow(
                                    app = app,
                                    showIcon = state.preferences.showAppIcons,
                                    icon = viewModel.getAppIcon(app.packageName),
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
                                        modifier = Modifier.padding(top = 16.dp),
                                    )
                                }
                            }
                            item(key = "app_${app.componentKey}") {
                                AppListRow(
                                    app = app,
                                    showIcon = state.preferences.showAppIcons,
                                    icon = viewModel.getAppIcon(app.packageName),
                                    onClick = { viewModel.onAppClick(app) },
                                    onLongClick = { viewModel.onAppLongClick(app) },
                                )
                            }
                        }
                    }

                    AlphabetRail(
                        letters = state.availableLetters,
                        activeLetter = activeLetter,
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

    state.selectedAppForMenu?.let { app ->
        val isFav = app.packageName in state.preferences.favoritePackages
        val isHidden = app.packageName in state.preferences.hiddenPackages
        AppContextMenuDialog(
            app = app,
            icon = viewModel.getAppIcon(app.packageName),
            isFavorite = isFav,
            isHidden = isHidden,
            onToggleFavorite = { viewModel.toggleFavorite(app) },
            onToggleHidden = { viewModel.toggleHidden(app) },
            onAppInfo = { viewModel.openAppInfo(app) },
            onUninstall = { viewModel.uninstallApp(app) },
            onDismiss = viewModel::dismissAppMenu,
        )
    }

    if (state.isSettingsOpen) {
        SolisSettingsDialog(
            alphabetSide = state.preferences.alphabetSide,
            showAppIcons = state.preferences.showAppIcons,
            hiddenApps = state.hiddenApps,
            onAlphabetSideChange = viewModel::setAlphabetSide,
            onShowAppIconsChange = viewModel::setShowAppIcons,
            onUnhideApp = viewModel::toggleHidden,
            onDismiss = { viewModel.setSettingsOpen(false) },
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
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Buscar app...") },
        singleLine = true,
        leadingIcon = {
            Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
        },
        trailingIcon = {
            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Rounded.Close, contentDescription = "Fechar busca")
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
        keyboardActions = KeyboardActions(onGo = { onSubmit() }),
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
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
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp,
        ),
        modifier = modifier.padding(vertical = 6.dp),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppListRow(
    app: AppInfo,
    showIcon: Boolean,
    icon: Drawable?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val textShadow = Shadow(
        color = Color.Black.copy(alpha = 0.55f),
        offset = Offset(0f, 1.5f),
        blurRadius = 6f,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showIcon) {
            AppIconImage(
                drawable = icon,
                contentDescription = app.label,
                modifier = Modifier.size(34.dp),
            )
            Spacer(modifier = Modifier.width(14.dp))
        }
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodyLarge.copy(shadow = textShadow),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AppContextMenuDialog(
    app: AppInfo,
    icon: Drawable?,
    isFavorite: Boolean,
    isHidden: Boolean,
    onToggleFavorite: () -> Unit,
    onToggleHidden: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconImage(
                    drawable = icon,
                    contentDescription = app.label,
                    modifier = Modifier.size(32.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = app.label,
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
                Text("Fechar")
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
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(text = label, color = Color.White, fontSize = 15.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SolisSettingsDialog(
    alphabetSide: AlphabetSide,
    showAppIcons: Boolean,
    hiddenApps: List<AppInfo>,
    onAlphabetSideChange: (AlphabetSide) -> Unit,
    onShowAppIconsChange: (Boolean) -> Unit,
    onUnhideApp: (AppInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Solis Launcher") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Lado da barra A–Z",
                    style = MaterialTheme.typography.labelMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onAlphabetSideChange(AlphabetSide.LEFT) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "Esquerda",
                            fontWeight = if (alphabetSide == AlphabetSide.LEFT) FontWeight.Bold else FontWeight.Normal,
                            color = if (alphabetSide == AlphabetSide.LEFT) MaterialTheme.colorScheme.primary else Color.White,
                        )
                    }
                    OutlinedButton(
                        onClick = { onAlphabetSideChange(AlphabetSide.RIGHT) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "Direita",
                            fontWeight = if (alphabetSide == AlphabetSide.RIGHT) FontWeight.Bold else FontWeight.Normal,
                            color = if (alphabetSide == AlphabetSide.RIGHT) MaterialTheme.colorScheme.primary else Color.White,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Mostrar ícones dos apps", color = Color.White)
                    Switch(
                        checked = showAppIcons,
                        onCheckedChange = onShowAppIconsChange,
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                OutlinedButton(
                    onClick = {
                        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Definir como Launcher padrão")
                }

                if (hiddenApps.isNotEmpty()) {
                    Text(
                        text = "Apps ocultos (toque para reexibir)",
                        style = MaterialTheme.typography.labelMedium,
                    )
                    hiddenApps.take(5).forEach { hidden ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .combinedClickable(onClick = { onUnhideApp(hidden) })
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(hidden.label, color = Color.White, fontSize = 14.sp)
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = "Reexibir",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        },
    )
}
