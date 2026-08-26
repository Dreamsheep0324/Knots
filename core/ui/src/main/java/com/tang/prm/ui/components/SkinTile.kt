package com.tang.prm.ui.components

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalSpacingToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 皮肤选择瓦片（框架 chrome + 皮肤内容分发）。
 *
 * ## 协议分工
 * - **框架（本文件）**：瓦片布局、选中态、可点击性。选中态样式读当前
 *   LocalXxx Token——**chrome 跟随当前激活皮肤**（选择器即皮肤系统现场演示）；
 * - **皮肤（[skinTileContent] 分支）**：预览内容 = 迷你 UI 模拟卡，风格即皮肤缩影。
 *
 * 新增皮肤：在 [skinTileContent] 追加分支（SOP 第 5 步）。
 */
@Composable
fun SkinTile(
    skin: AppearanceSkin,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current
    val spacing = LocalSpacingToken.current

    Column(
        modifier = modifier
            .shadow(if (selected) elevations.card else elevations.none, shapes.card)
            .clip(shapes.card)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = if (selected) borders.medium else borders.thin,
                color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline,
                shape = shapes.card
            )
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(96.dp)) {
            SkinTileContent(skin = skin)
            if (selected) {
                // 选中徽标：chrome 语义（对勾），样式读当前皮肤 Token
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(spacing.xs)
                        .size(22.dp)
                        .background(MaterialTheme.colorScheme.primary, shapes.full)
                        .border(borders.thin, MaterialTheme.colorScheme.surface, shapes.full),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Column(modifier = Modifier.padding(spacing.lg)) {
            Text(
                skin.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = LocalTypographyToken.current.weightSemiBold
            )
            Text(
                skinTileDescription(skin),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** 瓦片行（皮肤入口列表——框架布局，皮肤内容经 [SkinTileContent] 分发） */
@Composable
fun SkinTileRow(
    selected: AppearanceSkin,
    onSelect: (AppearanceSkin) -> Unit,
    modifier: Modifier = Modifier,
    skins: List<AppearanceSkin> = AppearanceSkin.entries.toList(),
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(LocalSpacingToken.current.sm)
    ) {
        skins.forEach { skin ->
            SkinTile(
                skin = skin,
                selected = skin == selected,
                onClick = { onSelect(skin) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** 皮肤预览内容分发（皮肤内容分支——新增皮肤的追加点） */
@Composable
private fun SkinTileContent(skin: AppearanceSkin) {
    when (skin) {
        AppearanceSkin.CLASSIC -> ClassicSkinTilePreview()
        // 载具：GALLERY 预览视觉 = Classic 占位（真实皮肤设计时替换为专属预览）
        AppearanceSkin.GALLERY -> ClassicSkinTilePreview()
    }
}

/**
 * Classic 迷你模拟卡：头像圆点 + 文本条 + 强调条的组合缩影（全部读 Token /
 * colorScheme，零硬编码——本文件在守门扫描范围内）。
 */
@Composable
private fun ClassicSkinTilePreview() {
    val spacing = LocalSpacingToken.current
    val shapes = LocalShapeToken.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(spacing.lg)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 头像缩影：primary 圆点
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(MaterialTheme.colorScheme.primary, shapes.full)
            )
            Spacer(Modifier.width(spacing.sm))
            Column {
                // 标题条：onSurface 较粗短条
                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .height(8.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                )
                Spacer(Modifier.height(spacing.xs))
                // 副标题条：onSurfaceVariant 细长条
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(6.dp)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                )
            }
        }
        // 强调徽标缩影：右下角 primary 小方块
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(16.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
        )
    }
}

private fun skinTileDescription(skin: AppearanceSkin): String = when (skin) {
    AppearanceSkin.CLASSIC -> "默认外观"
    AppearanceSkin.GALLERY -> "框架载具（占位）"
}
