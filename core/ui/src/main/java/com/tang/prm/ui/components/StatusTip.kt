package com.tang.prm.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 状态提示条 — 用于成功/失败/警告等终态反馈。
 *
 * 替代 `:feature:profile/BackupComponents.SuccessTip/ErrorTip` 与
 * `:feature:profile/webdav/WebDavSyncComponents.SyncResultBanner` 的重复实现。
 *
 * @param message 提示文案；为 null 时不渲染（便于在 `state.message?.let { StatusTip(it, ...) }` 中使用）
 * @param tint 提示色（图标 + 文字）
 * @param containerTint 背景色，默认为 [tint] 的 12% 透明度
 * @param icon 自定义图标，默认成功=[Check]，失败=[Warning]
 */
@Composable
fun StatusTip(
    message: String,
    tint: Color,
    modifier: Modifier = Modifier,
    containerTint: Color = tint.copy(alpha = 0.12f),
    icon: ImageVector = if (tint == Color.Unspecified) Icons.Default.Warning else Icons.Default.Check
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = containerTint
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(message, color = tint, fontSize = 13.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
        }
    }
}

/**
 * 成功提示条 — 使用 [MaterialTheme.colorScheme.primary] 作为主色。
 */
@Composable
fun SuccessTip(
    message: String,
    modifier: Modifier = Modifier
) {
    val color = MaterialTheme.colorScheme.primary
    StatusTip(
        message = message,
        tint = color,
        containerTint = MaterialTheme.colorScheme.primaryContainer,
        icon = Icons.Default.Check,
        modifier = modifier
    )
}

/**
 * 错误提示条 — 使用 [MaterialTheme.colorScheme.error] 作为主色。
 */
@Composable
fun ErrorTip(
    message: String,
    modifier: Modifier = Modifier
) {
    val errorColor = MaterialTheme.colorScheme.error
    StatusTip(
        message = message,
        tint = errorColor,
        containerTint = MaterialTheme.colorScheme.errorContainer,
        icon = Icons.Default.Warning,
        modifier = modifier
    )
}
