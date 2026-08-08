package com.tang.prm.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.domain.model.HomeOrbitalMode
import com.tang.prm.domain.model.ThemeMode
import com.tang.prm.domain.repository.DegradationReason
import com.tang.prm.ui.components.SegmentedOption
import com.tang.prm.ui.components.SegmentedToggleButton
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.Warning
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun SettingsCard(content: @Composable () -> Unit) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.thin, MaterialTheme.colorScheme.outline, shapes.card)
    ) {
        content()
    }
}

@Composable
internal fun SettingsEntryItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = Dimens.paddingPage, vertical = Dimens.paddingEntryVertical),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.iconEntryBg)
                .background(iconTint.copy(alpha = 0.1f), shapes.entryBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(Dimens.iconEntry)
            )
        }

        Spacer(Modifier.width(Dimens.spacingEntryGap))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = Dimens.fontSizeSubtitle
            )
        }

        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
internal fun ThemeEntryItem(
    currentMode: ThemeMode,
    onClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val (icon, label) = when (currentMode) {
        ThemeMode.LIGHT -> Icons.Default.LightMode to "浅色模式"
        ThemeMode.DARK -> Icons.Default.DarkMode to "深色模式"
        ThemeMode.SYSTEM -> Icons.Default.SettingsBrightness to "跟随系统"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = Dimens.paddingPage, vertical = Dimens.paddingEntryVertical),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.iconEntryBg)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), shapes.entryBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Palette,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(Dimens.iconEntry)
            )
        }

        Spacer(Modifier.width(Dimens.spacingEntryGap))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                "主题",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = Dimens.fontSizeSubtitle
                )
            }
        }

        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
internal fun ThemeModeOption(
    icon: ImageVector,
    title: String,
    description: String,
    mode: ThemeMode,
    currentMode: ThemeMode,
    onModeSelected: (ThemeMode) -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val selected = currentMode == mode

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onModeSelected(mode) }
            .padding(horizontal = Dimens.paddingPage, vertical = Dimens.paddingEntryVertical),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.iconEntryBg)
                .background(
                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant,
                    shapes.entryBg
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Dimens.iconEntry)
            )
        }

        Spacer(Modifier.width(Dimens.spacingEntryGap))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = Dimens.fontSizeSubtitle
            )
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(MaterialTheme.colorScheme.primary, shapes.full),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
internal fun ThemeModeDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.paddingPage)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    )
}

/**
 * 外观皮肤选择项 — 结构与 [ThemeModeOption] 对称，仅作用于 [AppearanceSkin] 维度。
 *
 * 皮肤与明暗模式正交：用户可在任意明暗模式下切换皮肤。
 * 选中态以 primary 色圆点 + 勾选图标标识，与 [ThemeModeOption] 视觉一致。
 */
@Composable
internal fun AppearanceSkinOption(
    icon: ImageVector,
    title: String,
    description: String,
    skin: AppearanceSkin,
    currentSkin: AppearanceSkin,
    onSkinSelected: (AppearanceSkin) -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val selected = currentSkin == skin

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSkinSelected(skin) }
            .padding(horizontal = Dimens.paddingPage, vertical = Dimens.paddingEntryVertical),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.iconEntryBg)
                .background(
                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    shapes.entryBg
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Dimens.iconEntry)
            )
        }

        Spacer(Modifier.width(Dimens.spacingEntryGap))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = Dimens.fontSizeSubtitle
            )
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(MaterialTheme.colorScheme.primary, shapes.full),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
internal fun SettingsToggleItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = Dimens.paddingPage, vertical = Dimens.paddingEntryVertical),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.iconEntryBg)
                .background(iconTint.copy(alpha = 0.1f), shapes.entryBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(Dimens.iconEntry)
            )
        }

        Spacer(Modifier.width(Dimens.spacingEntryGap))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = Dimens.fontSizeSubtitle
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedBorderColor = MaterialTheme.colorScheme.primary,
                uncheckedTrackColor = MaterialTheme.colorScheme.outline,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

/**
 * 首页轨道模式选择项 — 用 [SegmentedToggleButton] 替代 [Switch]，避免二态假设。
 *
 * 当枚举扩展（如新增 GRAPH_VIEW）时，只需在 [orbitalModeOptions] 中追加选项，
 * 不需要修改调用方的二态转换逻辑。
 */
@Composable
internal fun SettingsOrbitalModeItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    currentMode: HomeOrbitalMode,
    onModeChange: (HomeOrbitalMode) -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.paddingPage, vertical = Dimens.paddingEntryVertical),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.iconEntryBg)
                .background(iconTint.copy(alpha = 0.1f), shapes.entryBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(Dimens.iconEntry)
            )
        }

        Spacer(Modifier.width(Dimens.spacingEntryGap))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = Dimens.fontSizeSubtitle
            )
        }

        SegmentedToggleButton(
            options = orbitalModeOptions,
            selectedKey = currentMode,
            onSelectionChange = onModeChange
        )
    }
}

/** 首页轨道模式切换选项 — Radar 同心圆轨道感 / Hub 节点辐射连线感 */
private val orbitalModeOptions = listOf(
    SegmentedOption(
        key = HomeOrbitalMode.ORBITAL,
        icon = Icons.Default.Radar,
        label = "轨道"
    ),
    SegmentedOption(
        key = HomeOrbitalMode.FORCE_GRAPH,
        icon = Icons.Default.Hub,
        label = "力导向"
    )
)

/**
 * 加密存储降级警告卡片。
 *
 * 当 EncryptedSharedPreferences 初始化失败（如系统不支持或密钥被破坏）时，
 * 敏感数据会以明文形式存储，此卡片提示用户该风险。
 */
@Composable
internal fun EncryptionDegradedWarning(reason: DegradationReason) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    val (title, subtitle) = when (reason) {
        DegradationReason.ENCRYPTED_STORAGE_UNAVAILABLE -> "加密存储不可用" to
            "系统加密模块初始化失败，API 密钥等敏感数据暂以明文存储，请注意风险"
        DegradationReason.CERTIFICATE_VALIDATION_DISABLED -> "证书校验已禁用" to
            "WebDAV 启用了信任所有证书，存在中间人攻击风险，请仅在可信网络环境下使用"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(Warning.copy(alpha = 0.12f))
            .border(borders.thin, Warning.copy(alpha = 0.5f), shapes.card)
            .padding(horizontal = Dimens.paddingPage, vertical = Dimens.paddingEntryVertical),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.iconEntryBg)
                .background(Warning.copy(alpha = 0.2f), shapes.entryBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = Warning,
                modifier = Modifier.size(Dimens.iconEntry)
            )
        }

        Spacer(Modifier.width(Dimens.spacingEntryGap))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = Dimens.fontSizeSubtitle
            )
        }
    }
}
