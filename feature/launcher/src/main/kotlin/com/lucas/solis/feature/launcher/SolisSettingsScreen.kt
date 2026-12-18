package com.lucas.solis.feature.launcher

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.IconSizeScale
import com.lucas.solis.core.model.IconVisualStyle
import com.lucas.solis.core.model.LauncherFont
import com.lucas.solis.core.model.LauncherPreferences
import com.lucas.solis.core.model.LauncherStylePreset
import com.lucas.solis.core.model.ListAlignment
import com.lucas.solis.core.model.ListDensity
import com.lucas.solis.core.model.TextSizeScale
import com.lucas.solis.core.model.WallpaperStyle
import com.lucas.solis.core.ui.LocalSolisPalette
import com.lucas.solis.core.ui.StyledAppIcon
import com.lucas.solis.core.ui.WallpaperMiniPreview
import com.lucas.solis.core.ui.resolveSolisPalette
import com.lucas.solis.core.ui.toFontFamily
import com.lucas.solis.core.ui.R as CoreUiR

/**
 * Full-screen Solis Launcher customization and configuration experience,
 * opened via the dedicated "Solis Launcher" entry at the end of the app list.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SolisSettingsScreen(
    preferences: LauncherPreferences,
    favorites: List<AppInfo>,
    hiddenApps: List<AppInfo>,
    onApplyPreset: (LauncherStylePreset) -> Unit,
    onWallpaperChange: (WallpaperStyle) -> Unit,
    onIconStyleChange: (IconVisualStyle) -> Unit,
    onFontChange: (LauncherFont) -> Unit,
    onTextSizeChange: (TextSizeScale) -> Unit,
    onIconSizeChange: (IconSizeScale) -> Unit,
    onAlphabetAlwaysVisibleChange: (Boolean) -> Unit,
    onAlphabetSideChange: (AlphabetSide) -> Unit,
    onShowClockChange: (Boolean) -> Unit,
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
    val context = LocalContext.current
    val palette = LocalSolisPalette.current
    val safePadding = WindowInsets.safeDrawing.asPaddingValues()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.surface.copy(alpha = 0.96f))
            .padding(safePadding),
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Voltar",
                    tint = palette.textPrimary,
                )
            }
            Image(
                painter = painterResource(id = CoreUiR.drawable.ic_solis_sun),
                contentDescription = "Solis Launcher",
                modifier = Modifier.size(30.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Solis Launcher",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                )
                Text(
                    text = "Estilos, aparência e configurações",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                )
            }
        }

        HorizontalDivider(color = palette.borderColor.copy(alpha = 0.35f))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // 1. Style Suites Grid (6 Complete Presets)
            item(key = "section_presets") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSectionTitle(
                        title = "Estilos Completos",
                        subtitle = "Cada estilo muda wallpaper, fonte, ícones e paleta de uma vez",
                    )
                    val presetPairs = LauncherStylePreset.entries.chunked(2)
                    presetPairs.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { preset ->
                                StylePresetCard(
                                    preset = preset,
                                    selected = preferences.stylePreset == preset &&
                                        preferences.wallpaperStyle == preset.defaultWallpaper &&
                                        preferences.fontStyle == preset.defaultFont &&
                                        preferences.iconStyle == preset.defaultIconStyle,
                                    onClick = { onApplyPreset(preset) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 2. Mix & Match Visual Customization
            item(key = "section_appearance") {
                SettingsCard {
                    SettingsSectionTitle(
                        title = "Personalize do seu jeito",
                        subtitle = "Misture livremente wallpaper, ícones, fontes e tamanhos",
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    SubSettingLabel("Wallpaper")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        WallpaperStyle.entries.forEach { style ->
                            SelectablePill(
                                label = style.displayName,
                                selected = preferences.wallpaperStyle == style,
                                onClick = { onWallpaperChange(style) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    SubSettingLabel("Estilo dos Ícones")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IconVisualStyle.entries.forEach { style ->
                            SelectablePill(
                                label = style.displayName,
                                selected = preferences.iconStyle == style,
                                onClick = { onIconStyleChange(style) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    SubSettingLabel("Fonte")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LauncherFont.entries.forEach { font ->
                            SelectablePill(
                                label = font.displayName,
                                selected = preferences.fontStyle == font,
                                customFont = font,
                                onClick = { onFontChange(font) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    SubSettingLabel("Tamanho do Texto")
                    SegmentedOptionRow(
                        options = TextSizeScale.entries,
                        selected = preferences.textSizeScale,
                        labelProvider = { it.displayName },
                        onSelect = onTextSizeChange,
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    SubSettingLabel("Tamanho dos Ícones")
                    SegmentedOptionRow(
                        options = IconSizeScale.entries,
                        selected = preferences.iconSizeScale,
                        labelProvider = { it.displayName },
                        onSelect = onIconSizeChange,
                    )
                }
            }

            // 3. Alphabet Rail Section
            item(key = "section_alphabet") {
                SettingsCard {
                    SettingsSectionTitle(
                        title = "Barra Alfabética (A–Z)",
                        subtitle = "Controle como e onde o índice rápido aparece",
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SwitchSettingRow(
                        title = "Alfabeto sempre visível",
                        subtitle = "Oculto por padrão — deslize o dedo na borda lateral para revelar",
                        checked = preferences.alphabetAlwaysVisible,
                        onCheckedChange = onAlphabetAlwaysVisibleChange,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SubSettingLabel("Lado da barra lateral")
                    SegmentedOptionRow(
                        options = listOf(AlphabetSide.LEFT, AlphabetSide.RIGHT),
                        selected = preferences.alphabetSide,
                        labelProvider = { if (it == AlphabetSide.LEFT) "Esquerda" else "Direita" },
                        onSelect = onAlphabetSideChange,
                    )
                }
            }

            // 4. Home Screen & Layout
            item(key = "section_layout") {
                SettingsCard {
                    SettingsSectionTitle(
                        title = "Tela Inicial & Layout",
                        subtitle = "Ajuste relógio, busca, alinhamento e espaçamento",
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SwitchSettingRow(
                        title = "Mostrar relógio e data",
                        subtitle = "Exibe o cabeçalho no topo da tela inicial",
                        checked = preferences.showClock,
                        onCheckedChange = onShowClockChange,
                    )
                    if (preferences.showClock) {
                        SwitchSettingRow(
                            title = "Formato 24 horas",
                            subtitle = "Alterna entre 24h (22:45) e 12h (10:45 PM)",
                            checked = preferences.use24HourFormat,
                            onCheckedChange = onUse24HourChange,
                        )
                    }
                    SwitchSettingRow(
                        title = "Botão de busca no topo",
                        subtitle = "Você também pode puxar a lista para baixo no topo para buscar",
                        checked = preferences.showSearchIcon,
                        onCheckedChange = onShowSearchIconChange,
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    SubSettingLabel("Alinhamento da lista")
                    SegmentedOptionRow(
                        options = ListAlignment.entries,
                        selected = preferences.listAlignment,
                        labelProvider = { it.displayName },
                        onSelect = onListAlignmentChange,
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    SubSettingLabel("Espaçamento da lista")
                    SegmentedOptionRow(
                        options = ListDensity.entries,
                        selected = preferences.listDensity,
                        labelProvider = { it.displayName },
                        onSelect = onListDensityChange,
                    )
                }
            }

            // 5. Favorites & Hidden Apps Management
            if (favorites.isNotEmpty() || hiddenApps.isNotEmpty()) {
                item(key = "section_apps") {
                    SettingsCard {
                        SettingsSectionTitle(
                            title = "Favoritos & Apps Ocultos",
                            subtitle = "Toque para gerenciar rapidamente",
                        )

                        if (favorites.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            SubSettingLabel("Favoritos (${favorites.size}) — toque para remover")
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                favorites.forEach { app ->
                                    AppQuickManageRow(
                                        label = app.label,
                                        icon = Icons.Rounded.Star,
                                        actionLabel = "Remover",
                                        onClick = { onRemoveFavorite(app) },
                                    )
                                }
                            }
                        }

                        if (hiddenApps.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            SubSettingLabel("Apps ocultos (${hiddenApps.size}) — toque para reexibir")
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                hiddenApps.forEach { app ->
                                    AppQuickManageRow(
                                        label = app.label,
                                        icon = Icons.Rounded.Visibility,
                                        actionLabel = "Reexibir",
                                        onClick = { onUnhideApp(app) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. System Actions
            item(key = "section_system") {
                SettingsCard {
                    SettingsSectionTitle(
                        title = "Sistema",
                        subtitle = "Configurações do Android e restauração",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Definir como Launcher padrão")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onResetToDefaults,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Restaurar visual e layout padrão")
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StylePresetCard(
    preset: LauncherStylePreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePalette = LocalSolisPalette.current
    val previewPalette = resolveSolisPalette(preset, preset.defaultWallpaper)
    val cardShape = RoundedCornerShape(16.dp)
    val borderColor = if (selected) activePalette.accent else activePalette.borderColor.copy(alpha = 0.45f)
    val borderWidth = if (selected || activePalette.isCartoon) 2.dp else 1.dp

    Column(
        modifier = modifier
            .clip(cardShape)
            .background(activePalette.surfaceVariant.copy(alpha = 0.7f))
            .border(borderWidth, borderColor, cardShape)
            .clickable(onClick = onClick),
    ) {
        // Live mini-preview of wallpaper + font sample + Solis icon style
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp),
        ) {
            WallpaperMiniPreview(
                wallpaperStyle = preset.defaultWallpaper,
                modifier = Modifier.fillMaxSize(),
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                StyledAppIcon(
                    drawable = null,
                    fallbackVectorRes = CoreUiR.drawable.ic_solis_sun,
                    contentDescription = null,
                    iconStyle = preset.defaultIconStyle,
                    sizeDp = 30,
                    packageKey = preset.name,
                )
                Text(
                    text = "Aa",
                    fontFamily = preset.defaultFont.toFontFamily(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = previewPalette.textPrimary,
                )
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(activePalette.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selecionado",
                        tint = activePalette.onAccent,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = preset.displayName,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = activePalette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = preset.subtitle,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = activePalette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SettingsCard(
    content: @Composable () -> Unit,
) {
    val palette = LocalSolisPalette.current
    val shape = RoundedCornerShape(18.dp)
    val borderW = if (palette.isCartoon) 2.dp else 1.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surfaceVariant.copy(alpha = 0.58f))
            .border(borderW, palette.borderColor.copy(alpha = if (palette.isCartoon) 1f else 0.35f), shape)
            .padding(16.dp),
    ) {
        content()
    }
}

@Composable
private fun SettingsSectionTitle(
    title: String,
    subtitle: String,
) {
    val palette = LocalSolisPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.accent,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = palette.textSecondary,
        )
    }
}

@Composable
private fun SubSettingLabel(text: String) {
    val palette = LocalSolisPalette.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = palette.textPrimary.copy(alpha = 0.88f),
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    customFont: LauncherFont? = null,
    onClick: () -> Unit,
) {
    val palette = LocalSolisPalette.current
    val shape = RoundedCornerShape(12.dp)
    val bg = if (selected) palette.accent else palette.surface.copy(alpha = 0.72f)
    val fg = if (selected) palette.onAccent else palette.textPrimary
    val borderCol = if (selected) palette.accent else palette.borderColor.copy(alpha = 0.45f)

    Box(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .border(if (palette.isCartoon) 1.5.dp else 1.dp, borderCol, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            fontFamily = customFont?.toFontFamily() ?: MaterialTheme.typography.bodyMedium.fontFamily,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
        )
    }
}

@Composable
private fun <T> SegmentedOptionRow(
    options: List<T>,
    selected: T,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit,
) {
    val palette = LocalSolisPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val shape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (isSelected) palette.accent else palette.surface.copy(alpha = 0.72f))
                    .border(
                        width = if (palette.isCartoon) 1.5.dp else 1.dp,
                        color = if (isSelected) palette.accent else palette.borderColor.copy(alpha = 0.45f),
                        shape = shape,
                    )
                    .clickable { onSelect(option) }
                    .padding(vertical = 9.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = labelProvider(option),
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) palette.onAccent else palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SwitchSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalSolisPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium),
                color = palette.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = palette.textSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun AppQuickManageRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    actionLabel: String,
    onClick: () -> Unit,
) {
    val palette = LocalSolisPalette.current
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface.copy(alpha = 0.72f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = palette.accent,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = icon,
                contentDescription = actionLabel,
                tint = palette.accent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
