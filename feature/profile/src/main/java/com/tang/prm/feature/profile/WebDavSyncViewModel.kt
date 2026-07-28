package com.tang.prm.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.CloudBackupVersion
import com.tang.prm.domain.model.ConnectionTestResult
import com.tang.prm.domain.model.SyncResult
import com.tang.prm.domain.model.WebDavConfig
import com.tang.prm.domain.repository.ImageOrphanCleaner
import com.tang.prm.domain.repository.WebDavRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.util.Log
import javax.inject.Inject

data class WebDavDataState(
    val config: WebDavConfig = WebDavConfig(),
    val cloudVersions: List<CloudBackupVersion> = emptyList()
)
data class WebDavDialogState(
    val connectionState: ConnectionState = ConnectionState.Unconfigured,
    val syncState: SyncState = SyncState.Idle,
    val cleanResult: CleanResult? = null
)
data class WebDavUiState(
    val data: WebDavDataState = WebDavDataState(),
    val dialog: WebDavDialogState = WebDavDialogState()
)

@HiltViewModel
class WebDavSyncViewModel @Inject constructor(
    private val webDavRepository: WebDavRepository,
    // A-9 修复：本 ViewModel 只用 cleanOrphanedImages，依赖 ImageOrphanCleaner 子接口而非聚合接口
    private val imageOrphanCleaner: ImageOrphanCleaner
) : ViewModel() {

    private val _cloudVersions = MutableStateFlow<List<CloudBackupVersion>>(emptyList())

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Unconfigured)

    private val _cleanResult = MutableStateFlow<CleanResult?>(null)

    val uiState: StateFlow<WebDavUiState> = combine(
        webDavRepository.getConfig(),
        _cloudVersions,
        combine(_syncState, _connectionState, _cleanResult) { sync, conn, clean ->
            Triple(sync, conn, clean)
        }
    ) { config, cloudVersions, dialogTriple ->
        val (syncState, connectionState, cleanResult) = dialogTriple
        WebDavUiState(
            data = WebDavDataState(config = config, cloudVersions = cloudVersions),
            dialog = WebDavDialogState(
                connectionState = connectionState,
                syncState = syncState,
                cleanResult = cleanResult
            )
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WebDavUiState())

    fun updateConfig(config: WebDavConfig) {
        viewModelScope.launch {
            webDavRepository.saveConfig(config)
        }
    }

    fun testConnection() {
        viewModelScope.launch {
            _connectionState.value = ConnectionState.Testing
            try {
                val result = webDavRepository.testConnection()
                _connectionState.value = when (result) {
                    is ConnectionTestResult.Success -> ConnectionState.Success
                    is ConnectionTestResult.Error -> ConnectionState.Error(result.message)
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                _connectionState.value = ConnectionState.Disconnected
                throw e
            } catch (e: Exception) {
                Log.e("WebDavSyncVM", "连接测试失败", e)
                _connectionState.value = ConnectionState.Error("连接失败：${e.message}")
            }
        }
    }

    fun uploadBackup() {
        // B-7/A-3 修复：ViewModel 层 Idle 守卫，与仓库层 Mutex 构成双层防护
        if (_syncState.value !is SyncState.Idle) return
        viewModelScope.launch {
            _syncState.value = SyncState.Uploading("准备中", 0, 0, "准备上传...")
            try {
                webDavRepository.uploadBackup().collect { result ->
                    val newState = when (result) {
                        is SyncResult.UploadProgress -> SyncState.Uploading(result.phase, result.current, result.total, result.detail)
                        is SyncResult.UploadSuccess -> {
                            refreshCloudVersions()
                            SyncState.UploadSuccess(result.fileName, result.uploadedImages, result.skippedImages)
                        }
                        is SyncResult.DownloadProgress -> SyncState.Idle
                        is SyncResult.DownloadSuccess -> SyncState.Idle
                        is SyncResult.PartialSuccess -> SyncState.Idle
                        is SyncResult.Error -> SyncState.Error(result.message)
                    }
                    _syncState.value = newState
                    // 终态自动归位（下沉到 ViewModel，避免 Screen 层 LaunchedEffect 在状态波动时重启计时）
                    if (newState.isTerminal()) delayAndResetSyncState()
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                _syncState.value = SyncState.Idle
                throw e
            } catch (e: Exception) {
                Log.e("WebDavSyncVM", "上传失败", e)
                _syncState.value = SyncState.Error("上传失败：${e.message}")
                delayAndResetSyncState()
            }
        }
    }

    fun downloadBackup(fileName: String) {
        // B-7/A-3 修复：ViewModel 层 Idle 守卫，与仓库层 Mutex 构成双层防护
        if (_syncState.value !is SyncState.Idle) return
        viewModelScope.launch {
            _syncState.value = SyncState.Downloading("准备中", 0, 0, "准备下载...")
            try {
                webDavRepository.downloadBackup(fileName).collect { result ->
                    val newState = when (result) {
                        is SyncResult.UploadProgress -> SyncState.Idle
                        is SyncResult.DownloadProgress -> SyncState.Downloading(result.phase, result.current, result.total, result.detail)
                        is SyncResult.DownloadSuccess -> SyncState.DownloadSuccess(result.fileName, result.downloadedImages, result.skippedImages)
                        is SyncResult.PartialSuccess -> SyncState.PartialSuccess(result.fileName, result.succeeded, result.failed, result.skipped)
                        is SyncResult.UploadSuccess -> SyncState.Idle
                        is SyncResult.Error -> SyncState.Error(result.message)
                    }
                    _syncState.value = newState
                    // 终态自动归位（下沉到 ViewModel）
                    if (newState.isTerminal()) delayAndResetSyncState()
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                _syncState.value = SyncState.Idle
                throw e
            } catch (e: Exception) {
                Log.e("WebDavSyncVM", "下载失败", e)
                _syncState.value = SyncState.Error("下载失败：${e.message}")
                delayAndResetSyncState()
            }
        }
    }

    fun deleteRemoteBackup(fileName: String) {
        viewModelScope.launch {
            try {
                val success = webDavRepository.deleteRemoteBackup(fileName)
                if (success) {
                    _cloudVersions.value = _cloudVersions.value.filter { it.fileName != fileName }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("WebDavSyncVM", "删除云端备份失败", e)
            }
        }
    }

    fun refreshCloudVersions() {
        viewModelScope.launch {
            try {
                val versions = webDavRepository.listRemoteBackups()
                _cloudVersions.value = versions
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                // B-16 修复：listRemoteBackups 现在会抛出网络异常而非伪装空数据
                Log.e("WebDavSyncVM", "刷新云端版本失败", e)
            }
        }
    }

    fun resetSyncState() {
        _syncState.value = SyncState.Idle
    }

    /**
     * 终态自动归位（与 BackupViewModel.delayAndResetXxxOp 模式一致）。
     * 调用方在进入终态后 await 本函数；不会因 Screen 层 LaunchedEffect 监听状态变化而重启计时。
     */
    private suspend fun delayAndResetSyncState() {
        kotlinx.coroutines.delay(AUTO_RESET_DELAY_MS)
        _syncState.value = SyncState.Idle
    }

    private suspend fun delayAndResetCleanResult() {
        kotlinx.coroutines.delay(AUTO_RESET_DELAY_MS)
        _cleanResult.value = null
    }

    fun cleanOrphanedImages() {
        viewModelScope.launch {
            _cleanResult.value = CleanResult.Cleaning
            try {
                val count = imageOrphanCleaner.cleanOrphanedImages()
                _cleanResult.value = CleanResult.Done(count)
                delayAndResetCleanResult()
            } catch (e: kotlinx.coroutines.CancellationException) {
                _cleanResult.value = null
                throw e
            } catch (e: Exception) {
                Log.e("WebDavSyncVM", "清理孤立图片失败", e)
                _cleanResult.value = CleanResult.Done(0)
                delayAndResetCleanResult()
            }
        }
    }

    fun resetCleanResult() {
        _cleanResult.value = null
    }

    init {
        viewModelScope.launch {
            // 持续监听配置变化，配置被外部修改（如另一处保存）时自动重新测试连接
            webDavRepository.getConfig().collect { savedConfig ->
                if (savedConfig.serverUrl.isNotBlank() && savedConfig.username.isNotBlank()) {
                    // 仅在未配置/已断开状态下触发自动测试，避免打断用户正在进行的操作
                    if (_connectionState.value is ConnectionState.Unconfigured ||
                        _connectionState.value is ConnectionState.Disconnected) {
                        _connectionState.value = ConnectionState.Testing
                        try {
                            val result = webDavRepository.testConnection()
                            _connectionState.value = when (result) {
                                is ConnectionTestResult.Success -> ConnectionState.Success
                                is ConnectionTestResult.Error -> ConnectionState.Error(result.message)
                            }
                            if (result is ConnectionTestResult.Success) {
                                try {
                                    _cloudVersions.value = webDavRepository.listRemoteBackups()
                                } catch (e: kotlinx.coroutines.CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    Log.e("WebDavSyncVM", "获取云端版本失败", e)
                                }
                            }
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            _connectionState.value = ConnectionState.Disconnected
                            throw e
                        } catch (e: Exception) {
                            Log.e("WebDavSyncVM", "初始连接测试失败", e)
                            _connectionState.value = ConnectionState.Error("连接失败：${e.message}")
                        }
                    }
                } else {
                    _connectionState.value = ConnectionState.Unconfigured
                }
            }
        }
    }

    companion object {
        // 与 BackupViewModel.AUTO_RESET_DELAY_MS 一致，避免常量分散
        private const val AUTO_RESET_DELAY_MS = 3000L
    }
}

sealed class SyncState {
    data object Idle : SyncState()
    data class Uploading(val phase: String, val current: Int, val total: Int, val detail: String) : SyncState() {
        val percent: Int get() = if (total > 0) (current * 100 / total).coerceIn(0, 100) else 0
    }
    data class Downloading(val phase: String, val current: Int, val total: Int, val detail: String) : SyncState() {
        val percent: Int get() = if (total > 0) (current * 100 / total).coerceIn(0, 100) else 0
    }
    data class UploadSuccess(val fileName: String, val uploadedImages: Int = 0, val skippedImages: Int = 0) : SyncState()
    data class DownloadSuccess(val fileName: String, val downloadedImages: Int = 0, val skippedImages: Int = 0) : SyncState()
    /** 部分成功：核心数据已完成，但部分图片同步失败 */
    data class PartialSuccess(val fileName: String, val succeeded: Int, val failed: Int, val skipped: Int) : SyncState()
    data class Error(val message: String) : SyncState()
}

sealed class ConnectionState {
    /** 服务器地址或用户名为空，尚未配置 */
    data object Unconfigured : ConnectionState()
    /** 已配置但未连接/未测试，或已断开 */
    data object Disconnected : ConnectionState()
    data object Testing : ConnectionState()
    data object Success : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}

sealed class CleanResult {
    data object Cleaning : CleanResult()
    data class Done(val count: Int) : CleanResult()
}

/**
 * 终态判断：UploadSuccess / DownloadSuccess / PartialSuccess / Error 视为终态，
 * 触发 [WebDavSyncViewModel.delayAndResetSyncState] 自动归位。
 * Idle 与进行中状态（Uploading/Downloading）不触发。
 */
private fun SyncState.isTerminal(): Boolean = when (this) {
    is SyncState.UploadSuccess, is SyncState.DownloadSuccess,
    is SyncState.PartialSuccess, is SyncState.Error -> true
    else -> false
}
