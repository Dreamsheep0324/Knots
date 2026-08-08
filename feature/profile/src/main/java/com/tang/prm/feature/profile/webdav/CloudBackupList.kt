package com.tang.prm.feature.profile.webdav

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.CloudBackupVersion
import com.tang.prm.domain.util.FileSizeUtils
import com.tang.prm.ui.theme.AnniversaryHoliday
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun CloudBackupHeader(onRefresh: () -> Unit) {
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "云端备份",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = typography.weightSemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        IconButton(onClick = onRefresh, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Default.Refresh,
                contentDescription = "刷新",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun CloudEmptyState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Cloud,
            contentDescription = null,
            modifier = Modifier.size(44.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "暂无云端备份",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
        Text(
            "点击上方「上传」创建第一份备份",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
            fontSize = Dimens.fontSizeSubtitle
        )
    }
}

@Composable
internal fun CloudBackupItem(
    version: CloudBackupVersion,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
    isRestoring: Boolean
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp)) // Phase3-Custom: 云端备份项非标准圆角 14dp
            .background(MaterialTheme.colorScheme.surface)
            .border(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(14.dp)) // Phase3-Custom: 同上
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(10.dp).background(AnniversaryHoliday.copy(alpha = 0.6f), shapes.full))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    version.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = typography.weightSemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (version.isIncremental) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(SignalSky.copy(alpha = 0.15f), shapes.xs)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            "增量",
                            style = MaterialTheme.typography.labelSmall,
                            color = SignalSky,
                            fontSize = Dimens.fontSizeMicro,
                            fontWeight = typography.weightSemiBold
                        )
                    }
                }
            }
            val info = buildString {
                append(FileSizeUtils.formatFileSize(version.fileSize))
                append(" · ")
                append(version.lastModified)
                if (version.imageCount > 0) {
                    append(" · ")
                    append("${version.imageCount} 张图片")
                }
            }
            Text(
                info,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = Dimens.fontSizeCaption
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
            IconButton(onClick = onRestore, enabled = !isRestoring, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Default.Restore,
                    contentDescription = "恢复",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDelete, enabled = !isRestoring, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "删除",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
            }
        }
    }
}
