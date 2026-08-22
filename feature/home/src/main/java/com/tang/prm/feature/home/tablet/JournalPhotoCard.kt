package com.tang.prm.feature.home.tablet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.components.photo.PhotoPickerConfig
import com.tang.prm.ui.components.photo.rememberPhotoPickerLauncher
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import java.io.File

/**
 * 照片展示卡片：拍立得风格，支持点击更换/添加照片。
 *
 * - 有照片：白色边框 + 居中照片 + 右上角"更换"图标
 * - 无照片：拍立得占位 + 点击添加
 */
@Composable
internal fun JournalPhotoCard(
    photoPath: String?,
    onPhotoPathChange: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current

    val launcher = rememberPhotoPickerLauncher(
        config = PhotoPickerConfig(maxCount = 1, prefix = "home_photo")
    ) { result ->
        val path = result.localPaths.firstOrNull()
        if (path != null) {
            onPhotoPathChange(path)
        }
    }

    AppCard(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(shapes.lg),
            contentAlignment = Alignment.Center
        ) {
            val currentPath = photoPath
            if (currentPath != null) {
                // 拍立得风格 — 照片居中，白色边框，底部留白更宽
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // 照片区域
                    // U-8 修复：clickable 容器加 semantics(mergeDescendants=true) 合并子节点语义，
                    // 读屏点击大块照片区域时作为单一节点播报"更换照片"，避免焦点跳跃
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(shapes.xs)
                            // 硬编码颜色修复：用 surfaceVariant 替代 Color(0xFFF5F5F5)，跟随主题（Phase3-Custom 注释说明）
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { launcher.launch() }
                            .semantics(mergeDescendants = true) {
                                contentDescription = "更换照片"
                            }
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(File(currentPath))
                                .crossfade(true)
                                .build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // 点击更换提示
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(24.dp)
                                .clip(shapes.full)
                                // 硬编码颜色修复：用 onSurface 替代 Color.Black，跟随主题（深色模式自动反色）
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.PhotoCamera,
                                contentDescription = null,
                                // 硬编码颜色修复：用 surface 替代 Color.White，跟随主题
                                tint = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    // 底部留白（拍立得特征）
                    Spacer(modifier = Modifier.height(20.dp))
                }
            } else {
                // 无照片 — 拍立得占位，点击上传
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // 空白照片区域
                    // U-8 修复：clickable 容器加 semantics 合并语义，读屏作为单一节点播报"添加照片"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(shapes.xs)
                            // 硬编码颜色修复：用 surfaceVariant 替代 Color(0xFFF8F8F8)（Phase3-Custom 注释说明）
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = borders.thin,
                                // 硬编码颜色修复：用 outlineVariant 替代 Color(0xFFE8E8E8)（Phase3-Custom 注释说明）
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = shapes.xs
                            )
                            .clickable { launcher.launch() }
                            .semantics(mergeDescendants = true) {
                                contentDescription = "添加照片"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.AddAPhoto,
                                contentDescription = null,
                                // 硬编码颜色修复：用 onSurfaceVariant 替代 Color(0xFFBBBBBB)（Phase3-Custom 注释说明）
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "点击添加照片",
                                fontSize = Dimens.fontSizeSubtitle,
                                // 硬编码颜色修复：用 onSurfaceVariant 替代 Color(0xFFBBBBBB)（Phase3-Custom 注释说明）
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    // 底部留白（拍立得特征）
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
