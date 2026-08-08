package com.tang.prm.feature.profile.webdav

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.WebDavConfig
import com.tang.prm.feature.profile.ConnectionState
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 连接状态 Hero 区 — 显示当前 WebDAV 连接状态、服务器地址与错误信息。
 */
@Composable
internal fun ConnectionHeroSection(state: ConnectionState, config: WebDavConfig) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    val hero = ConnectionHeroStyle.from(state)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(hero.backgroundGradient), shapes.xl)
            .border(borders.thin, hero.tint.copy(alpha = 0.2f), shapes.xl)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(hero.tint.copy(alpha = 0.15f), shapes.full),
                contentAlignment = Alignment.Center
            ) {
                if (state is ConnectionState.Testing) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp, color = hero.tint)
                } else {
                    Icon(hero.icon, contentDescription = null, modifier = Modifier.size(28.dp), tint = hero.tint)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(hero.label, style = MaterialTheme.typography.titleMedium, fontWeight = typography.weightBold, color = hero.tint)
                if (state is ConnectionState.Success && config.serverUrl.isNotBlank()) {
                    Text(
                        config.serverUrl.removeSuffix("/").takeLast(30),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                if (state is ConnectionState.Error) {
                    Text(
                        state.message,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * 连接状态 Hero 的视觉属性 — 替代原 Tuple4，提供命名字段以增强可读性。
 */
private data class ConnectionHeroStyle(
    val icon: ImageVector,
    val label: String,
    val tint: Color,
    val backgroundGradient: List<Color>
) {
    companion object {
        @Composable
        fun from(state: ConnectionState): ConnectionHeroStyle = when (state) {
            is ConnectionState.Success -> ConnectionHeroStyle(
                icon = Icons.Default.CloudDone,
                label = "已连接",
                tint = SignalGreen,
                backgroundGradient = listOf(SignalGreen.copy(alpha = 0.15f), SignalGreen.copy(alpha = 0.05f))
            )
            is ConnectionState.Testing -> ConnectionHeroStyle(
                icon = Icons.Default.CloudSync,
                label = "正在连接...",
                tint = MaterialTheme.colorScheme.primary,
                backgroundGradient = listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.03f)
                )
            )
            is ConnectionState.Error -> ConnectionHeroStyle(
                icon = Icons.Default.CloudOff,
                label = "连接失败",
                tint = MaterialTheme.colorScheme.error,
                backgroundGradient = listOf(
                    MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    MaterialTheme.colorScheme.error.copy(alpha = 0.03f)
                )
            )
            is ConnectionState.Unconfigured -> ConnectionHeroStyle(
                icon = Icons.Default.Cloud,
                label = "未配置",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                backgroundGradient = listOf(
                    MaterialTheme.colorScheme.surfaceVariant,
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            )
            is ConnectionState.Disconnected -> ConnectionHeroStyle(
                icon = Icons.Default.Cloud,
                label = "未连接",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                backgroundGradient = listOf(
                    MaterialTheme.colorScheme.surfaceVariant,
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            )
        }
    }
}
