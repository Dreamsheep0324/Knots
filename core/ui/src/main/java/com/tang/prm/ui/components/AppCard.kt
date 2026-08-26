package com.tang.prm.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.tang.prm.ui.theme.decor.applyDecor
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken

/**
 * 统一卡片容器。
 *
 * 阶段 2 Token 化：shape / border / elevation 默认值改为读 [LocalShapeToken] /
 * [LocalBorderToken] / [LocalElevationToken]，不同皮肤自动适配。
 *
 * 皮肤框架：接入装饰能力（applyDecor）——decor Off 时直返原 modifier（零开销），
 * 网点能力开时卡片呈现淡半调点阵（覆盖式：经 drawWithContent 画在 Surface 背景与内容之上）。
 *
 * 向后兼容：显式传参（如 `shape = RoundedCornerShape(20.dp)`、`border = BorderStroke(...)`） // Phase3-Skip: KDoc 文档示例，非实际代码
 * 覆盖默认 Token 值，现有调用点零改动即可工作；皮肤切换时未传参的调用点自动跟随皮肤风格。
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    shape: Shape = LocalShapeToken.current.card,
    color: Color = MaterialTheme.colorScheme.surface,
    border: BorderStroke = BorderStroke(LocalBorderToken.current.thin, MaterialTheme.colorScheme.outline),
    shadowElevation: Dp = LocalElevationToken.current.card,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    // 两分支共用加工后的 modifier——可点击卡与静态卡装饰一致
    val decorated = modifier.applyDecor()
    if (onClick != null) {
        Surface(
            modifier = decorated.clickable(onClick = onClick),
            shape = shape,
            color = color,
            border = border,
            shadowElevation = shadowElevation
        ) { content() }
    } else {
        Surface(
            modifier = decorated,
            shape = shape,
            color = color,
            border = border,
            shadowElevation = shadowElevation
        ) { content() }
    }
}
