@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tang.prm.domain.model.WebDavConfig
import com.tang.prm.feature.profile.webdav.AutoSyncToggle
import com.tang.prm.feature.profile.webdav.CleanOrphanedImagesButton
import com.tang.prm.feature.profile.webdav.CloudBackupItem
import com.tang.prm.feature.profile.webdav.CloudBackupHeader
import com.tang.prm.feature.profile.webdav.CloudEmptyState
import com.tang.prm.feature.profile.webdav.ConnectionHeroSection
import com.tang.prm.feature.profile.webdav.SyncActionButtons
import com.tang.prm.feature.profile.webdav.SyncProgressBar
import com.tang.prm.feature.profile.webdav.SyncResultBanner
import com.tang.prm.feature.profile.webdav.WebDavConfigPanel
import com.tang.prm.feature.profile.webdav.WebDavConfigPanelActions
import com.tang.prm.feature.profile.webdav.WebDavConfigPanelState
import com.tang.prm.feature.profile.webdav.bannerMessage
import com.tang.prm.feature.profile.webdav.isBannerSuccess
import com.tang.prm.ui.components.AppConfirmDialog
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * WebDAV 同步入口 — 组合 [webdav] 子目录下的组件，仅负责状态管理与事件分发。
 *
 * 子组件职责：
 * - [ConnectionHeroSection]：连接状态 Hero 区
 * - [WebDavConfigPanel]：服务器配置面板（可折叠）
 * - [SyncActionButtons]：上传/恢复按钮
 * - [SyncProgressBar]：同步进度条
 * - [SyncResultBanner]：同步结果横幅
 * - [AutoSyncToggle]：启动时自动同步开关
 * - [CleanOrphanedImagesButton]：清理孤立图片
 * - [CloudBackupHeader]/[CloudEmptyState]/[CloudBackupItem]：云端备份列表
 */
@Composable
fun WebDavSyncScreen(
    navController: NavController,
    viewModel: WebDavSyncViewModel = hiltViewModel()
) {
    val typography = LocalTypographyToken.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val config = uiState.data.config
    val cloudVersions = uiState.data.cloudVersions
    val syncState = uiState.dialog.syncState
    val connectionState = uiState.dialog.connectionState
    val cleanResult = uiState.dialog.cleanResult

    var serverUrl by remember(config.serverUrl) { mutableStateOf(config.serverUrl) }
    var username by remember(config.username) { mutableStateOf(config.username) }
    var password by remember(config.password) { mutableStateOf(config.password) }
    var remotePath by remember(config.remotePath) { mutableStateOf(config.remotePath) }
    var autoSyncOnLaunch by remember(config.autoSyncOnLaunch) { mutableStateOf(config.autoSyncOnLaunch) }
    var trustAllCertificates by remember(config.trustAllCertificates) { mutableStateOf(config.trustAllCertificates) }
    var passwordVisible by remember { mutableStateOf(false) }
    var configExpanded by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf<String?>(null) }

    val isConnected = connectionState is ConnectionState.Success

    // 检测本地输入是否与已保存配置存在差异
    val hasUnsavedChanges = serverUrl != config.serverUrl ||
        username != config.username ||
        password != config.password ||
        remotePath != config.remotePath ||
        autoSyncOnLaunch != config.autoSyncOnLaunch ||
        trustAllCertificates != config.trustAllCertificates

    fun saveConfig() {
        viewModel.updateConfig(
            WebDavConfig(
                serverUrl = serverUrl, username = username, password = password,
                remotePath = remotePath, autoSyncOnLaunch = autoSyncOnLaunch,
                lastSyncTime = config.lastSyncTime, lastSyncDirection = config.lastSyncDirection,
                trustAllCertificates = trustAllCertificates
            )
        )
    }

    // 终态自动归位已下沉到 WebDavSyncViewModel.delayAndResetSyncState，
    // 避免 syncState 在 3 秒内多次变化时 LaunchedEffect 重启计时导致终态提示永久停留。

    showRestoreDialog?.let { fileName ->
        AppConfirmDialog(
            title = "确认恢复", text = "恢复数据将覆盖当前所有数据，此操作不可撤销。\n\n恢复后应用将自动重启。",
            confirmLabel = "确认恢复", isDestructive = true,
            onConfirm = { viewModel.downloadBackup(fileName); showRestoreDialog = null },
            onDismiss = { showRestoreDialog = null }
        )
    }

    showDeleteDialog?.let { fileName ->
        AppConfirmDialog(
            title = "确认删除", text = "确定删除云端备份？此操作不可撤销。",
            confirmLabel = "确认删除", isDestructive = true,
            onConfirm = { viewModel.deleteRemoteBackup(fileName); showDeleteDialog = null },
            onDismiss = { showDeleteDialog = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WebDAV 同步", fontWeight = typography.weightBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { ConnectionHeroSection(connectionState, config) }

            item {
                WebDavConfigPanel(
                    state = WebDavConfigPanelState(
                        expanded = configExpanded,
                        serverUrl = serverUrl,
                        username = username,
                        password = password,
                        remotePath = remotePath,
                        trustAllCertificates = trustAllCertificates,
                        passwordVisible = passwordVisible,
                        isTesting = connectionState is ConnectionState.Testing,
                        isConnected = isConnected,
                        hasUnsavedChanges = hasUnsavedChanges
                    ),
                    actions = WebDavConfigPanelActions(
                        onToggle = { configExpanded = !configExpanded },
                        onServerUrlChange = { serverUrl = it },
                        onUsernameChange = { username = it },
                        onPasswordChange = { password = it },
                        onRemotePathChange = { remotePath = it },
                        onTrustAllCertificatesChange = { trustAllCertificates = it },
                        onPasswordToggle = { passwordVisible = !passwordVisible },
                        onTestConnection = { viewModel.testConnection() },
                        onSave = { saveConfig() }
                    )
                )
            }

            item {
                SyncActionButtons(
                    onUpload = { viewModel.uploadBackup() },
                    onDownload = {
                        val latest = cloudVersions.firstOrNull()
                        if (latest != null) showRestoreDialog = latest.fileName
                    },
                    uploadState = Triple(
                        syncState is SyncState.Uploading,
                        syncState is SyncState.UploadSuccess,
                        syncState is SyncState.Error
                    ),
                    downloadState = Triple(
                        syncState is SyncState.Downloading,
                        syncState is SyncState.DownloadSuccess,
                        false
                    )
                )
            }

            // 上传进度条
            if (syncState is SyncState.Uploading) {
                item {
                    SyncProgressBar(
                        phase = syncState.phase, current = syncState.current,
                        total = syncState.total, detail = syncState.detail, tint = SignalSky
                    )
                }
            }

            // 下载进度条
            if (syncState is SyncState.Downloading) {
                item {
                    SyncProgressBar(
                        phase = syncState.phase, current = syncState.current,
                        total = syncState.total, detail = syncState.detail, tint = SignalGreen
                    )
                }
            }

            // 同步结果横幅（统一处理 UploadSuccess/DownloadSuccess/PartialSuccess/Error）
            syncState.bannerMessage?.let { message ->
                item { SyncResultBanner(message, isSuccess = syncState.isBannerSuccess) }
            }

            item {
                AutoSyncToggle(
                    autoSyncOnLaunch = autoSyncOnLaunch, onToggle = { autoSyncOnLaunch = it },
                    lastSyncTime = config.lastSyncTime, lastSyncDirection = config.lastSyncDirection
                )
            }

            item {
                CleanOrphanedImagesButton(
                    onClean = { viewModel.cleanOrphanedImages() },
                    isCleaning = cleanResult is CleanResult.Cleaning,
                    cleanCount = if (cleanResult is CleanResult.Done) cleanResult.count else null,
                    onDismiss = { viewModel.resetCleanResult() }
                )
            }

            item { CloudBackupHeader(onRefresh = { viewModel.refreshCloudVersions() }) }

            if (cloudVersions.isEmpty()) {
                item { CloudEmptyState() }
            } else {
                items(cloudVersions, key = { it.fileName }) { version ->
                    CloudBackupItem(
                        version = version,
                        onRestore = { showRestoreDialog = version.fileName },
                        onDelete = { showDeleteDialog = version.fileName },
                        isRestoring = syncState is SyncState.Downloading
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
