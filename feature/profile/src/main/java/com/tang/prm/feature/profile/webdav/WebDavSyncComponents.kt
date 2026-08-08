package com.tang.prm.feature.profile.webdav

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.feature.profile.SyncState
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 同步操作按钮组 — 上传与恢复。
 */
@Composable
internal fun SyncActionButtons(
    onUpload: () -> Unit,
    onDownload: () -> Unit,
    uploadState: Triple<Boolean, Boolean, Boolean>,
    downloadState: Triple<Boolean, Boolean, Boolean>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SyncActionButton(
            modifier = Modifier.weight(1f),
            icon = Icons.Default.CloudUpload,
            label = "上传",
            description = "备份到云端",
            tint = SignalSky,
            isLoading = uploadState.first,
            isSuccess = uploadState.second,
            onClick = onUpload
        )
        SyncActionButton(
            modifier = Modifier.weight(1f),
            icon = Icons.Default.CloudSync,
            label = "恢复",
            description = "从云端下载",
            tint = SignalGreen,
            isLoading = downloadState.first,
            isSuccess = downloadState.second,
            onClick = onDownload
        )
    }
}

@Composable
private fun SyncActionButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    description: String,
    tint: Color,
    isLoading: Boolean,
    isSuccess: Boolean,
    onClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    val bgColor = when {
        isSuccess -> SignalGreen.copy(alpha = 0.12f)
        isLoading -> tint.copy(alpha = 0.08f)
        else -> MaterialTheme.colorScheme.surface
    }

    Column(
        modifier = modifier
            .clip(shapes.card)
            .background(bgColor)
            .border(borders.thin, tint.copy(alpha = 0.2f), shapes.card)
            .clickable(enabled = !isLoading) { onClick() }
            .padding(vertical = 20.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(tint.copy(alpha = 0.12f), shapes.full),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp, color = tint)
            } else if (isSuccess) {
                Icon(Icons.Default.Check, contentDescription = null, tint = SignalGreen, modifier = Modifier.size(24.dp))
            } else {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = typography.weightBold,
            color = if (isSuccess) SignalGreen else MaterialTheme.colorScheme.onSurface)
        Text(
            if (isLoading) "进行中..." else description,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = Dimens.fontSizeCaption
        )
    }
}

/**
 * 同步结果横幅 — 显示成功/失败消息。
 */
@Composable
internal fun SyncResultBanner(message: String, isSuccess: Boolean) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val tint = if (isSuccess) SignalGreen else MaterialTheme.colorScheme.error
    val bgColor = if (isSuccess) SignalGreen.copy(alpha = 0.1f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)

    Surface(modifier = Modifier.fillMaxWidth(), shape = shapes.md, color = bgColor) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (isSuccess) Icons.Default.Check else Icons.Default.CloudOff,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = tint
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(message, color = tint, fontSize = 13.sp, // Phase3-Custom: 横幅非标准字号 13sp
                fontWeight = typography.weightMedium)
        }
    }
}

/**
 * 同步进度条 — 显示当前阶段、百分比与详情。
 */
@Composable
internal fun SyncProgressBar(phase: String, current: Int, total: Int, detail: String, tint: Color) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    val percent = if (total > 0) (current * 100 / total).coerceIn(0, 100) else 0
    val animatedProgress by animateFloatAsState(
        targetValue = percent / 100f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 300f), // Phase3-Custom: 进度条自定义弹簧参数
        label = "sync_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp)) // Phase3-Custom: 进度条卡片非标准圆角 14dp
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.thin, tint.copy(alpha = 0.3f), RoundedCornerShape(14.dp)) // Phase3-Custom: 同上
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "$phase $percent%",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = typography.weightSemiBold,
                color = tint
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)), // Phase3-Custom: 进度条圆角非标准 3dp
            color = tint,
            trackColor = tint.copy(alpha = 0.15f),
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            detail,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = Dimens.fontSizeCaption
        )
    }
}

/**
 * 清理孤立图片按钮 — 显示清理进度与结果。
 */
@Composable
internal fun CleanOrphanedImagesButton(
    onClean: () -> Unit,
    isCleaning: Boolean,
    cleanCount: Int?,
    onDismiss: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.thin, MaterialTheme.colorScheme.outline, shapes.card)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isCleaning) { onClean() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (cleanCount != null && cleanCount > 0) SignalGreen.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        shapes.entryBg
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCleaning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Icon(
                        Icons.Default.CleaningServices,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = if (cleanCount != null && cleanCount > 0) SignalGreen else MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("清理无用图片", style = MaterialTheme.typography.bodyMedium, fontWeight = typography.weightSemiBold)
                Text(
                    if (isCleaning) "正在清理..."
                    else if (cleanCount != null) "已清理 $cleanCount 张孤立图片"
                    else "删除裁剪残留等未被引用的图片文件",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = Dimens.fontSizeSubtitle
                )
            }
            if (cleanCount != null && !isCleaning) {
                TextButton(onClick = onDismiss) {
                    Text("关闭", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = Dimens.fontSizeSubtitle)
                }
            }
        }
    }
}

/**
 * 自动同步开关 — 启动时自动下载云端最新数据。
 */
@Composable
internal fun AutoSyncToggle(
    autoSyncOnLaunch: Boolean,
    onToggle: (Boolean) -> Unit,
    lastSyncTime: Long,
    lastSyncDirection: String
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.thin, MaterialTheme.colorScheme.outline, shapes.card)
    ) {
        AutoSyncToggleHeader(
            autoSyncOnLaunch = autoSyncOnLaunch,
            onToggle = onToggle
        )
        if (lastSyncTime > 0) {
            LastSyncInfoRow(lastSyncTime, lastSyncDirection)
        }
    }
}

@Composable
private fun AutoSyncToggleHeader(
    autoSyncOnLaunch: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!autoSyncOnLaunch) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    if (autoSyncOnLaunch) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    shapes.entryBg
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.CloudSync,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = if (autoSyncOnLaunch) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("启动时自动同步", style = MaterialTheme.typography.bodyMedium, fontWeight = typography.weightSemiBold)
            Text(
                "打开应用时自动下载云端最新数据",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = Dimens.fontSizeSubtitle
            )
        }
        androidx.compose.material3.Switch(
            checked = autoSyncOnLaunch,
            onCheckedChange = onToggle,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = Color.White,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Composable
private fun LastSyncInfoRow(lastSyncTime: Long, lastSyncDirection: String) {
    val direction = if (lastSyncDirection == "upload") "上传" else "下载"
    val timeStr = DateUtils.formatDateTimeHyphen(lastSyncTime)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.CloudSync,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            "上次同步：$timeStr ($direction)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 同步状态对应的横幅消息（用于 [SyncState] 终态展示）。
 */
internal val SyncState.bannerMessage: String?
    get() = when (this) {
        is SyncState.UploadSuccess -> "上传成功 · 新增 $uploadedImages 张 · 跳过 $skippedImages 张"
        is SyncState.DownloadSuccess -> "恢复成功 · 下载 $downloadedImages 张 · 跳过 $skippedImages 张"
        is SyncState.PartialSuccess -> "部分成功 · 成功 $succeeded 张 · 失败 $failed 张 · 跳过 $skipped 张"
        is SyncState.Error -> message
        else -> null
    }

/**
 * 同步状态对应的横幅成功标志。
 */
internal val SyncState.isBannerSuccess: Boolean
    get() = this !is SyncState.Error
