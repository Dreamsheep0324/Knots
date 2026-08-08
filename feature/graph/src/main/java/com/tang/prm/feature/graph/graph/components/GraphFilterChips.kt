@file:OptIn(ExperimentalLayoutApi::class)

package com.tang.prm.feature.graph.graph.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.CustomType
import com.tang.prm.feature.graph.graph.RelationFilter
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.TextGray
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.ui.theme.toComposeColor

/**
 * 关系类型筛选条。
 *
 * - 第一项：全部（高亮 = RelationFilter.All）
 * - 后续：每个关系类型一个 chip，点击切换 ByType 筛选
 * - 末尾：事件节点显示/隐藏开关 chip（图标 + 文案，激活时高亮）
 *
 * 调用方应仅传入"我对人物的标签"（RELATIONSHIP 类别），不传入人物之间的关系类型。
 *
 * @param relationTypes 关系类型列表（来自 custom_types.RELATIONSHIP）
 * @param activeFilter 当前筛选
 * @param showEventNodes 是否显示事件节点
 * @param onSelectFilter 选择筛选
 * @param onToggleEventNodes 事件节点显示/隐藏切换
 */
@Composable
fun GraphFilterChips(
    relationTypes: List<CustomType>,
    activeFilter: RelationFilter,
    showEventNodes: Boolean,
    onSelectFilter: (RelationFilter) -> Unit,
    onToggleEventNodes: () -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilterChip(
            label = "全部",
            selected = activeFilter is RelationFilter.All,
            color = SignalPurple,
            onClick = { onSelectFilter(RelationFilter.All) }
        )
        relationTypes.forEach { type ->
            val selected = (activeFilter as? RelationFilter.ByType)?.typeId == type.id
            FilterChip(
                label = type.name,
                selected = selected,
                color = type.color.toComposeColor(SignalPurple),
                onClick = { onSelectFilter(RelationFilter.ByType(type.id)) }
            )
        }
        // 事件节点显示/隐藏开关
        EventToggleChip(
            showEventNodes = showEventNodes,
            onClick = onToggleEventNodes
        )
    }
}

/**
 * 事件节点显示/隐藏开关 chip。
 *
 * 样式与普通筛选 chip 一致，但左侧用事件图标代替色点。
 * 激活时高亮（紫色），关闭时灰色。
 */
@Composable
private fun EventToggleChip(
    showEventNodes: Boolean,
    onClick: () -> Unit
) {
    val typography = LocalTypographyToken.current
    GraphChipContainer(
        selected = showEventNodes,
        color = if (showEventNodes) SignalPurple else TextGray,
        onClick = onClick
    ) {
        Icon(
            imageVector = Icons.Default.Event,
            contentDescription = null,
            tint = if (showEventNodes) SignalPurple else TextGray,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "事件",
            // Phase3-Custom: 13sp 非标准档位
            fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
            fontWeight = if (showEventNodes) typography.weightSemiBold else typography.weightRegular,
            color = if (showEventNodes) SignalPurple else TextGray
        )
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    GraphChipContainer(
        selected = selected,
        color = color,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(shapes.full)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            // Phase3-Custom: 13sp 非标准档位
            fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
            fontWeight = if (selected) typography.weightSemiBold else typography.weightRegular,
            color = if (selected) color else TextGray
        )
    }
}

/**
 * 关系筛选 chip 公共容器。
 *
 * 提供统一的圆角胶囊外观：选中态用 [color] 高亮（背景半透明 + 实色边框），
 * 未选中态用 outlineVariant 兜底。左侧内容由 [content] slot 注入（图标或色点），
 * 后接 6dp 间距与文案——具体文案与字号由调用方在 [content] 中决定。
 *
 * @param selected 是否选中（决定背景与边框颜色）
 * @param color 选中态主色
 * @param onClick 点击回调
 * @param content chip 内部内容（左侧节点 + 文案）
 */
@Composable
private fun GraphChipContainer(
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    val shapes = LocalShapeToken.current
    val bg = if (selected) color.copy(alpha = 0.18f) else Color.Transparent
    val border = if (selected) color else MaterialTheme.colorScheme.outlineVariant
    Row(
        modifier = Modifier
            .clip(shapes.full)
            .background(bg)
            .border(1.dp, border, shapes.full) // Phase3-Custom: 1.dp 非标准边框档位
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
