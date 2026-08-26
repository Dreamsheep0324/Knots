package com.tang.prm.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.tang.prm.ui.theme.SkinKnobs
import com.tang.prm.ui.theme.skin.KnobDef
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken

/**
 * 按皮肤 Schema 自动渲染旋钮控件（声明式——皮肤零 UI 代码）。
 *
 * - [KnobDef.Flag] → Switch（轨道/拇指色遵循项目 Switch 约定：未开启轨道
 *   outline、thumb onSurfaceVariant，保证未开启态清晰可见）
 * - [KnobDef.Enum] → [SegmentedToggleButton]（label 模式，icon 为 null 走文字分支）
 *
 * Schema 为空（CLASSIC）时整段不渲染——「按皮肤出设置项」的声明式实现。
 */
@Composable
fun SkinKnobSection(
    schema: List<KnobDef>,
    knobs: SkinKnobs,
    onKnobChange: (key: String, value: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (schema.isEmpty()) return
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.thin, MaterialTheme.colorScheme.outline, shapes.card)
    ) {
        schema.forEachIndexed { index, def ->
            when (def) {
                is KnobDef.Flag -> FlagKnobRow(
                    def = def,
                    checked = knobs.flag(def.key, def.default),
                    onCheckedChange = { onKnobChange(def.key, it.toString()) },
                    showDivider = index > 0
                )
                is KnobDef.Enum<*> -> EnumKnobRow(
                    def = def,
                    current = def.currentValue(knobs),   // 泛型内聚解析（KnobDef.Enum.currentValue）
                    onSelect = { option -> onKnobChange(def.key, option.name) },
                    showDivider = index > 0
                )
            }
        }
    }
}

/** 布尔旋钮行（Switch 颜色遵循项目约定，保证未开启态清晰可见） */
@Composable
private fun FlagKnobRow(
    def: KnobDef.Flag,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showDivider: Boolean,
) {
    val spacing = LocalSpacingToken.current
    if (showDivider) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.lg, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(def.title, style = MaterialTheme.typography.bodyMedium)
            def.subtitle?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                uncheckedTrackColor = MaterialTheme.colorScheme.outline,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

/** 枚举旋钮行（SegmentedToggleButton label 模式） */
@Composable
private fun EnumKnobRow(
    def: KnobDef.Enum<*>,
    current: Enum<*>,
    onSelect: (Enum<*>) -> Unit,
    showDivider: Boolean,
) {
    val spacing = LocalSpacingToken.current
    if (showDivider) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.lg, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            def.title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        SegmentedToggleButton(
            // 星投影下元素类型为捕获类型，显式升型到 Enum<*> 统一 T 推断
            // （CapturedType <: Enum<*>，安全向上转型）
            options = def.options.map { SegmentedOption(key = it as Enum<*>, icon = null, label = it.name) },
            selectedKey = current,
            onSelectionChange = onSelect,
            showLabel = true
        )
    }
}
