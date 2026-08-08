@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.profile

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.SystemUpdateAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun AboutScreen(
    navController: NavController,
    updateViewModel: UpdateViewModel = hiltViewModel()
) {
    val typography = LocalTypographyToken.current
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val snackbarHostState = remember { SnackbarHostState() }
    val updateState by updateViewModel.updateState.collectAsStateWithLifecycle()
    val isCheckingUpdate = updateState is UpdateCheckState.Checking

    val versionInfo = remember { getVersionInfo(context) }

    // 订阅更新状态：发现新版本直接打开浏览器，其他结果通过 Snackbar 反馈
    LaunchedEffect(updateState) {
        handleUpdateState(
            state = updateState,
            uriHandler = uriHandler,
            snackbarHostState = snackbarHostState,
            onConsume = updateViewModel::resetState
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("关于", fontWeight = typography.weightBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        AboutScreenContent(
            versionName = versionInfo.name,
            versionCode = versionInfo.code,
            isCheckingUpdate = isCheckingUpdate,
            onCheckUpdate = {
                if (isCheckingUpdate) return@AboutScreenContent
                updateViewModel.checkForUpdate(versionInfo.name)
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        )
    }
}

@Composable
private fun AboutScreenContent(
    versionName: String,
    versionCode: Int,
    isCheckingUpdate: Boolean,
    onCheckUpdate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        AppInfoHeader(versionName, versionCode)
        Spacer(Modifier.height(8.dp))
        AboutDescriptionCard()
        UpdateCheckCard(
            versionName = versionName,
            isCheckingUpdate = isCheckingUpdate,
            onCheckUpdate = onCheckUpdate
        )
        Spacer(Modifier.height(32.dp))
        Text(
            "Made with ❤️",
            fontSize = Dimens.fontSizeSubtitle,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun AboutDescriptionCard() {
    AboutCard {
        AboutItem(
            icon = Icons.Default.Info,
            iconTint = MaterialTheme.colorScheme.primary,
            title = "应用说明",
            content = "结绳是一款朋友关系管理软件，帮助你记录和管理与身边每一个人的故事、互动和情感，让每一段关系都被用心对待。"
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        AboutItem(
            icon = Icons.Default.Shield,
            iconTint = Color.Green,
            title = "隐私保护",
            content = "所有数据均存储在本地设备，不会上传到任何服务器。你的关系数据完全由你自己掌控。"
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        AboutItem(
            icon = Icons.Default.Favorite,
            iconTint = Color.Magenta,
            title = "致谢",
            content = "灵感来源于「我是鱼」，感谢原作者的设计灵感。感谢每一位用户的使用和反馈。"
        )
    }
}

private data class VersionInfo(val name: String, val code: Int)

private fun getVersionInfo(context: android.content.Context): VersionInfo {
    val name = runCatching {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        packageInfo.versionName ?: "1.0.0"
    }.getOrDefault("1.0.0")
    val code = runCatching {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode.toInt()
        } else {
            packageInfo.versionCode
        }
    }.getOrDefault(1)
    return VersionInfo(name, code)
}

private suspend fun handleUpdateState(
    state: UpdateCheckState,
    uriHandler: UriHandler,
    snackbarHostState: SnackbarHostState,
    onConsume: () -> Unit
) {
    when (state) {
        is UpdateCheckState.HasUpdate -> {
            try {
                uriHandler.openUri(state.update.releaseUrl)
            } catch (_: Exception) {
                snackbarHostState.showSnackbar("无法打开浏览器，请手动前往 GitHub 查看")
            }
            onConsume()
        }
        is UpdateCheckState.NoUpdate -> {
            snackbarHostState.showSnackbar("已是最新版本")
            onConsume()
        }
        is UpdateCheckState.Error -> {
            snackbarHostState.showSnackbar("检查更新失败：${state.message}")
            onConsume()
        }
        else -> Unit
    }
}

@Composable
private fun AppInfoHeader(versionName: String, versionCode: Int) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(shapes.xl)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = "结绳",
            tint = Color.Unspecified,
            modifier = Modifier.size(56.dp)
        )
    }

    Text(
        "结绳",
        fontSize = typography.h2.fontSize,
        fontWeight = typography.weightBold,
        color = MaterialTheme.colorScheme.onSurface
    )

    Text(
        "v$versionName ($versionCode)",
        fontSize = 13.sp, // Phase3-Custom: 版本号非标准字号 13sp
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Text(
        "用心记录每一段关系",
        fontSize = Dimens.fontSizeBody,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = typography.weightMedium
    )
}

@Composable
private fun UpdateCheckCard(
    versionName: String,
    isCheckingUpdate: Boolean,
    onCheckUpdate: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    AboutCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isCheckingUpdate) { onCheckUpdate() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shapes.entryBg
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCheckingUpdate) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Icon(
                        Icons.Outlined.SystemUpdateAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "检查更新",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = typography.weightSemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "当前版本 v$versionName",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = Dimens.fontSizeSubtitle
                )
            }

            Icon(
                Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}
