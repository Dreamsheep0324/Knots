package com.tang.prm.feature.graph.graph.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.feature.graph.graph.GraphTokens
import com.tang.prm.feature.graph.graph.SelectedEdgeInfo
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.TextGray
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.ui.theme.toComposeColor

/**
 * 选中边的信息卡（事件连线 / 人物关系连线）。
 *
 * 视觉设计：
 * - 白色卡片背景 + 左侧类型色条 + 轻阴影
 * - 头部：两端节点头像 + 中间关系类型胶囊
 * - 备注区（如有）以浅灰卡片展示
 * - 底部操作栏：删除/关闭按钮
 *
 * @param canDelete 是否允许删除该边。虚拟边（id < 0）不允许删除，由调用方根据 [SelectedEdgeInfo.id] 计算。
 */
@Composable
fun EdgeInfoCard(
    info: SelectedEdgeInfo?,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    canDelete: Boolean = true
) {
    AnimatedVisibility(
        visible = info != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        if (info == null) return@AnimatedVisibility
        val elevations = LocalElevationToken.current
        val typeColor = info.relationTypeColor.toComposeColor(SignalPurple)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            // Phase3-Custom: 22dp 非标准档位
            shape = RoundedCornerShape(22.dp), // Phase3-Custom: 22.dp 非标准圆角档位
            color = Color.White,
            // Phase3-Rounded: 10dp→dialog(12dp) 就近映射
            shadowElevation = elevations.dialog,
            tonalElevation = 0.dp
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // 左侧类型色条
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .background(typeColor.copy(alpha = 0.8f))
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    RelationChainVisualization(
                        sourceName = info.sourceName,
                        targetName = info.targetName,
                        relationTypeName = info.relationTypeName,
                        sourceLabel = info.sourceLabel,
                        typeColor = typeColor
                    )
                    EdgeNoteSection(label = info.label)
                    EdgeActionsBar(
                        canDelete = canDelete,
                        onDelete = { onDelete(info.id) },
                        onDismiss = onDismiss
                    )
                }
            }
        }
    }
}

/**
 * 关系链可视化区：源节点头像 → 关系类型胶囊 + 来源标签 → 目标节点头像。
 */
@Composable
private fun RelationChainVisualization(
    sourceName: String,
    targetName: String,
    relationTypeName: String,
    sourceLabel: String,
    typeColor: Color
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // 源节点
        NodeAvatar(name = sourceName, color = typeColor)

        Spacer(modifier = Modifier.width(8.dp))

        // 中间关系类型胶囊 + 来源
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
        ) {
            // 关系类型胶囊（色点 + 文字）
            Row(
                modifier = Modifier
                    // Phase3-Custom: percentage
                    .clip(RoundedCornerShape(50)) // Phase3-Custom: 50 非标准圆角档位
                    .background(typeColor.copy(alpha = 0.1f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(shapes.full)
                        .background(typeColor)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = relationTypeName,
                    fontSize = Dimens.fontSizeSubtitle,
                    fontWeight = typography.weightSemiBold,
                    color = typeColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            // 箭头图标
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = typeColor.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            // 来源标签
            Text(
                text = sourceLabel,
                fontSize = Dimens.fontSizeMicro,
                color = typeColor,
                fontWeight = typography.weightMedium,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // 目标节点
        NodeAvatar(name = targetName, color = typeColor)
    }
}

/**
 * 备注区：浅灰卡片展示备注文本（仅当 label 非空时显示）。
 */
@Composable
private fun EdgeNoteSection(label: String?) {
    if (label.isNullOrBlank()) return
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(shapes.md)
            .background(GraphTokens.CardBackground)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column {
            Text(
                text = "备注",
                fontSize = Dimens.fontSizeMicro,
                fontWeight = typography.weightMedium,
                color = TextGray.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                // Phase3-Custom: 13sp 非标准档位
                fontSize = 13.sp, // Phase3-Custom: 13.sp 非标准字号档位
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                lineHeight = 19.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 底部操作栏：删除按钮（条件显示）+ 关闭按钮。
 */
@Composable
private fun EdgeActionsBar(
    canDelete: Boolean,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (canDelete) {
            EdgeActionButton(
                onClick = onDelete,
                backgroundColor = GraphTokens.DestructiveRedBg,
                icon = Icons.Default.DeleteOutline,
                iconTint = GraphTokens.DestructiveRed,
                text = "删除",
                textColor = GraphTokens.DestructiveRed,
                contentDescription = "删除关系"
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        EdgeActionButton(
            onClick = onDismiss,
            backgroundColor = GraphTokens.CardSurface,
            icon = Icons.Default.Close,
            iconTint = TextGray,
            text = "关闭",
            textColor = TextGray,
            contentDescription = "关闭"
        )
    }
}

/**
 * 操作按钮：圆角胶囊 + 图标 + 文字。
 */
@Composable
private fun EdgeActionButton(
    onClick: () -> Unit,
    backgroundColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    text: String,
    textColor: Color,
    contentDescription: String
) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            // Phase3-Custom: percentage
            .clip(RoundedCornerShape(50)) // Phase3-Custom: 50 非标准圆角档位
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            fontSize = Dimens.fontSizeSubtitle,
            fontWeight = typography.weightMedium,
            color = textColor
        )
    }
}

@Composable
private fun NodeAvatar(
    name: String,
    color: Color
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(shapes.full)
                .background(color.copy(alpha = 0.12f))
                .border(borders.thin, color.copy(alpha = 0.25f), shapes.full),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.take(1),
                fontSize = Dimens.fontSizeTitle,
                fontWeight = typography.weightSemiBold,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            fontSize = Dimens.fontSizeCaption,
            fontWeight = typography.weightMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(64.dp)
        )
    }
}
