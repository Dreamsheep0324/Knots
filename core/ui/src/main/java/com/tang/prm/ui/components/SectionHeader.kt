package com.tang.prm.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken

/**
 * 简洁区块标题行：标题 + 可选操作按钮（SpaceBetween 布局）。
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null
) {
    val typography = LocalTypographyToken.current
    val spacing = LocalSpacingToken.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.lg, vertical = spacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = typography.weightMedium
        )
        action?.invoke()
    }
}

/**
 * 表单/详情区块标题：圆形图标背景 + 标签文本。
 * 图标背景使用 `motion.alphaFaint` 透明度（LocalMotionToken）。
 */
@Composable
fun FormSectionLabel(
    icon: ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val motion = LocalMotionToken.current
    val typography = LocalTypographyToken.current
    val spacing = LocalSpacingToken.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.iconBadgeBg)
                .background(color.copy(alpha = motion.alphaFaint), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(Dimens.iconBadge))
        }
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = typography.weightBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * 终端风格区块标题：Monospace 字体 + 渐变分隔线。
 * 适用于占卜记录等场景。
 */
@Composable
fun TerminalSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val typography = LocalTypographyToken.current
    val spacing = LocalSpacingToken.current
    val borders = LocalBorderToken.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
            fontWeight = typography.weightBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(spacing.sm))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(borders.hairline)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        )
    }
}

/**
 * 简单区块标签：primary 色标题文本。
 * 适用于设置/备份等页面的分区标题。
 */
@Composable
fun SimpleSectionLabel(
    title: String,
    modifier: Modifier = Modifier
) {
    val typography = LocalTypographyToken.current
    val spacing = LocalSpacingToken.current
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = typography.weightMedium,
        modifier = modifier.padding(vertical = spacing.sm)
    )
}
