@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.TabletAndroid
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.domain.model.HomeOrbitalMode
import com.tang.prm.domain.model.ThemeMode
import com.tang.prm.ui.components.SimpleSectionLabel
import com.tang.prm.ui.components.SkinKnobSection
import com.tang.prm.ui.components.SkinTileRow
import com.tang.prm.ui.navigation.AboutRoute
import com.tang.prm.ui.navigation.AiConfigRoute
import com.tang.prm.ui.navigation.BackupRestoreRoute
import com.tang.prm.ui.navigation.ThemeSettingsRoute
import com.tang.prm.ui.navigation.WebDavSyncRoute
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.Success
import com.tang.prm.ui.theme.SkinKnobs
import com.tang.prm.ui.theme.skin.knobSchema
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val typography = LocalTypographyToken.current
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val tabletModeEnabled by viewModel.tabletModeEnabled.collectAsStateWithLifecycle()
    val homeOrbitalMode by viewModel.homeOrbitalMode.collectAsStateWithLifecycle()
    val degradationReason by viewModel.degradationReason.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置", fontWeight = typography.weightBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            degradationReason?.let { reason ->
                item { EncryptionDegradedWarning(reason) }
            }
            settingsAppearanceSection(
                themeMode = themeMode,
                onThemeClick = { navController.navigate(ThemeSettingsRoute) },
                tabletModeEnabled = tabletModeEnabled,
                onTabletModeChange = { viewModel.setTabletModeEnabled(it) },
                homeOrbitalMode = homeOrbitalMode,
                onHomeOrbitalModeChange = { viewModel.setHomeOrbitalMode(it) }
            )
            settingsAiSection(onAiConfigClick = { navController.navigate(AiConfigRoute) })
            settingsDataSection(
                onBackupClick = { navController.navigate(BackupRestoreRoute) },
                onWebDavClick = { navController.navigate(WebDavSyncRoute) }
            )
            settingsOtherSection(onAboutClick = { navController.navigate(AboutRoute) })
        }
    }
}

private fun LazyListScope.settingsAppearanceSection(
    themeMode: ThemeMode,
    onThemeClick: () -> Unit,
    tabletModeEnabled: Boolean,
    onTabletModeChange: (Boolean) -> Unit,
    homeOrbitalMode: HomeOrbitalMode,
    onHomeOrbitalModeChange: (HomeOrbitalMode) -> Unit
) {
    item { SimpleSectionLabel("外观") }
    item {
        SettingsCard {
            ThemeEntryItem(
                currentMode = themeMode,
                onClick = onThemeClick
            )
            SettingsToggleItem(
                icon = Icons.Default.TabletAndroid,
                iconTint = SignalPurple,
                title = "平板模式",
                subtitle = "在大屏设备上启用侧边栏与双栏布局",
                checked = tabletModeEnabled,
                onCheckedChange = onTabletModeChange
            )
            SettingsOrbitalModeItem(
                icon = Icons.Default.AccountTree,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "首页力导向图",
                subtitle = "用关系图谱替代首页轨道罗盘",
                currentMode = homeOrbitalMode,
                onModeChange = onHomeOrbitalModeChange
            )
        }
    }
}

private fun LazyListScope.settingsAiSection(onAiConfigClick: () -> Unit) {
    item { SimpleSectionLabel("AI配置") }
    item {
        SettingsCard {
            SettingsEntryItem(
                icon = Icons.Default.SmartToy,
                iconTint = Success,
                title = "AI配置",
                subtitle = "API密钥、地址与模型设置",
                onClick = onAiConfigClick
            )
        }
    }
}

private fun LazyListScope.settingsDataSection(
    onBackupClick: () -> Unit,
    onWebDavClick: () -> Unit
) {
    item { SimpleSectionLabel("数据") }
    item {
        SettingsCard {
            SettingsEntryItem(
                icon = Icons.Default.CloudUpload,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "数据备份与恢复",
                subtitle = "导出或恢复应用数据",
                onClick = onBackupClick
            )
            SettingsEntryItem(
                icon = Icons.Default.CloudSync,
                iconTint = SignalGreen,
                title = "WebDAV 同步",
                subtitle = "通过 WebDAV 同步数据到云端",
                onClick = onWebDavClick
            )
        }
    }
}

private fun LazyListScope.settingsOtherSection(onAboutClick: () -> Unit) {
    item { SimpleSectionLabel("其他") }
    item {
        SettingsCard {
            SettingsEntryItem(
                icon = Icons.Default.Info,
                iconTint = SignalPurple,
                title = "关于",
                subtitle = "版本信息与应用说明",
                onClick = onAboutClick
            )
        }
    }
}

@Composable
fun ThemeScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val typography = LocalTypographyToken.current
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val appearanceSkin by viewModel.appearanceSkin.collectAsStateWithLifecycle()
    val skinSettings by viewModel.skinSettings.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("主题", fontWeight = typography.weightBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Dimens.paddingCard)
                .verticalScroll(rememberScrollState())
        ) {
            ThemeModeSection(
                currentMode = themeMode,
                onModeSelected = { viewModel.setThemeMode(it) }
            )
            Spacer(Modifier.height(Dimens.spacingXxl))
            AppearanceSkinSection(
                currentSkin = appearanceSkin,
                knobs = SkinKnobs(skinSettings),
                onSkinSelected = { viewModel.setAppearanceSkin(it) },
                onKnobChange = { key, value -> viewModel.onKnobChange(key, value) }
            )
        }
    }
}

/** 明暗模式分组（浅色/深色/跟随系统） */
@Composable
private fun ThemeModeSection(
    currentMode: ThemeMode,
    onModeSelected: (ThemeMode) -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    SimpleSectionLabel("明暗模式")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.thin, MaterialTheme.colorScheme.outline, shapes.card)
    ) {
        ThemeModeOption(
            icon = Icons.Default.LightMode,
            title = "浅色模式",
            description = "始终使用浅色主题",
            mode = ThemeMode.LIGHT,
            currentMode = currentMode,
            onModeSelected = onModeSelected
        )
        ThemeModeDivider()
        ThemeModeOption(
            icon = Icons.Default.DarkMode,
            title = "深色模式",
            description = "始终使用深色主题",
            mode = ThemeMode.DARK,
            currentMode = currentMode,
            onModeSelected = onModeSelected
        )
        ThemeModeDivider()
        ThemeModeOption(
            icon = Icons.Default.SettingsBrightness,
            title = "跟随系统",
            description = "根据系统设置自动切换",
            mode = ThemeMode.SYSTEM,
            currentMode = currentMode,
            onModeSelected = onModeSelected
        )
    }
}

/** 外观风格分组（皮肤瓦片行 + 按皮肤出旋钮），与明暗模式正交 */
@Composable
private fun AppearanceSkinSection(
    currentSkin: AppearanceSkin,
    knobs: SkinKnobs,
    onSkinSelected: (AppearanceSkin) -> Unit,
    onKnobChange: (key: String, value: String) -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val spacing = LocalSpacingToken.current
    SimpleSectionLabel("外观风格")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.thin, MaterialTheme.colorScheme.outline, shapes.card)
    ) {
        SkinTileRow(
            selected = currentSkin,
            onSelect = onSkinSelected,
            modifier = Modifier.padding(spacing.lg)
        )
        // 声明式旋钮区：CLASSIC 空 Schema → 不渲染（按皮肤出设置项）
        SkinKnobSection(
            schema = currentSkin.knobSchema,
            knobs = knobs,
            onKnobChange = onKnobChange
        )
    }
}
