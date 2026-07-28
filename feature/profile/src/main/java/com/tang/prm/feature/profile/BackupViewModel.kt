package com.tang.prm.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.BackupFileInfo
import com.tang.prm.domain.model.BackupInfo
import com.tang.prm.domain.model.ClearDataResult
import com.tang.prm.domain.model.RestoreResult
import com.tang.prm.domain.repository.BackupRepositoryInterface
import com.tang.prm.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 备份操作状态机 — 仅追踪备份操作的生命周期。
 *
 * 与 [RestoreOpState]/[ClearOpState]/[DeleteOpState] 互不影响，允许多类反馈并行存在。
 */
sealed class BackupOpState {
    data object Idle : BackupOpState()
    data object BackingUp : BackupOpState()
    data class BackupSuccess(val info: BackupInfo) : BackupOpState()
    data class BackupError(val message: String) : BackupOpState()
}

/** 恢复操作状态机 */
sealed class RestoreOpState {
    data object Idle : RestoreOpState()
    data object Restoring : RestoreOpState()
    data object RestoreSuccess : RestoreOpState()
    data class RestoreError(val message: String) : RestoreOpState()
}

/** 清空数据操作状态机 */
sealed class ClearOpState {
    data object Idle : ClearOpState()
    data object Clearing : ClearOpState()
    data object ClearSuccess : ClearOpState()
    data class ClearError(val message: String) : ClearOpState()
}

/** 删除备份文件操作状态机 — 跟踪当前被删除的文件名，便于 UI 显示对应项的删除中态 */
sealed class DeleteOpState {
    data object Idle : DeleteOpState()
    data class Deleting(val fileName: String) : DeleteOpState()
    data class DeleteError(val message: String) : DeleteOpState()
}

data class BackupDataState(
    val backupFiles: List<BackupFileInfo> = emptyList(),
    val hasBackupDir: Boolean = false,
    val backupDirName: String = "",
    val autoBackupEnabled: Boolean = false
)

data class BackupDialogState(
    val backupOp: BackupOpState = BackupOpState.Idle,
    val restoreOp: RestoreOpState = RestoreOpState.Idle,
    val clearOp: ClearOpState = ClearOpState.Idle,
    val deleteOp: DeleteOpState = DeleteOpState.Idle
)

data class BackupUiState(
    val data: BackupDataState = BackupDataState(),
    val dialog: BackupDialogState = BackupDialogState()
)

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val backupRepository: BackupRepositoryInterface,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    // 操作状态拆为 4 个独立 StateFlow，与 WebDavSyncViewModel 多流风格对齐。
    // 同一时刻允许备份成功 + 删除错误 等并存反馈，避免互相覆盖。
    private val _backupOp = MutableStateFlow<BackupOpState>(BackupOpState.Idle)
    private val _restoreOp = MutableStateFlow<RestoreOpState>(RestoreOpState.Idle)
    private val _clearOp = MutableStateFlow<ClearOpState>(ClearOpState.Idle)
    private val _deleteOp = MutableStateFlow<DeleteOpState>(DeleteOpState.Idle)

    private val _backupFiles = MutableStateFlow<List<BackupFileInfo>>(emptyList())
    private val _hasBackupDir = MutableStateFlow(false)
    private val _backupDirName = MutableStateFlow("")
    private val _autoBackupEnabled = MutableStateFlow(false)

    val uiState: StateFlow<BackupUiState> = combine(
        _backupFiles,
        _hasBackupDir,
        _backupDirName,
        _autoBackupEnabled
    ) { backupFiles, hasBackupDir, backupDirName, autoBackupEnabled ->
        BackupDataState(
            backupFiles = backupFiles,
            hasBackupDir = hasBackupDir,
            backupDirName = backupDirName,
            autoBackupEnabled = autoBackupEnabled
        )
    }.combine(
        combine(_backupOp, _restoreOp, _clearOp, _deleteOp) { backupOp, restoreOp, clearOp, deleteOp ->
            BackupDialogState(
                backupOp = backupOp,
                restoreOp = restoreOp,
                clearOp = clearOp,
                deleteOp = deleteOp
            )
        }
    ) { data, dialog ->
        BackupUiState(data = data, dialog = dialog)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BackupUiState())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            _hasBackupDir.value = backupRepository.hasBackupDir()
            _backupDirName.value = backupRepository.getBackupDirName()
        }
        viewModelScope.launch {
            settingsRepository.autoBackupEnabled.collect { _autoBackupEnabled.value = it }
        }
        viewModelScope.launch { loadBackupFiles() }
    }

    fun setBackupDir(uriString: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                backupRepository.setBackupDirUri(uriString)
                _hasBackupDir.value = backupRepository.hasBackupDir()
                _backupDirName.value = backupRepository.getBackupDirName()
                loadBackupFiles()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                // 设置失败时保持原状，由 UI 层根据 hasBackupDir 判断
            }
        }
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            try {
                settingsRepository.setAutoBackupEnabled(enabled)
                // 不再乐观更新：等 settingsRepository.autoBackupEnabled 流回传后由 collect 同步
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                // 写入失败，UI 层不会收到变更，状态保持原值
            }
        }
    }

    fun createBackup() {
        viewModelScope.launch {
            _backupOp.value = BackupOpState.BackingUp
            try {
                val info = backupRepository.backupToDir()
                loadBackupFiles()
                _backupOp.value = BackupOpState.BackupSuccess(info)
                // #7 修复：终态自动归位下沉到 ViewModel，避免 Screen 端 LaunchedEffect 与配置变更冲突
                delayAndResetBackupOp()
            } catch (e: kotlinx.coroutines.CancellationException) {
                _backupOp.value = BackupOpState.Idle
                throw e
            } catch (e: Exception) {
                _backupOp.value = BackupOpState.BackupError(e.message ?: "备份失败")
                delayAndResetBackupOp()
            }
        }
    }

    fun restoreFromLocal(fileName: String) {
        viewModelScope.launch {
            _restoreOp.value = RestoreOpState.Restoring
            try {
                backupRepository.restoreBackup(fileName).collect { result ->
                    _restoreOp.value = when (result) {
                        is RestoreResult.Success -> RestoreOpState.RestoreSuccess
                        is RestoreResult.Error -> RestoreOpState.RestoreError(result.message)
                        is RestoreResult.FatalError -> RestoreOpState.RestoreError(result.message)
                    }
                    if (_restoreOp.value is RestoreOpState.RestoreSuccess ||
                        _restoreOp.value is RestoreOpState.RestoreError
                    ) {
                        delayAndResetRestoreOp()
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                _restoreOp.value = RestoreOpState.Idle
                throw e
            } catch (e: Exception) {
                _restoreOp.value = RestoreOpState.RestoreError(e.message ?: "恢复失败")
                delayAndResetRestoreOp()
            }
        }
    }

    fun restoreFromUri(uriString: String) {
        viewModelScope.launch {
            _restoreOp.value = RestoreOpState.Restoring
            try {
                backupRepository.restoreFromUri(uriString).collect { result ->
                    _restoreOp.value = when (result) {
                        is RestoreResult.Success -> RestoreOpState.RestoreSuccess
                        is RestoreResult.Error -> RestoreOpState.RestoreError(result.message)
                        is RestoreResult.FatalError -> RestoreOpState.RestoreError(result.message)
                    }
                    if (_restoreOp.value is RestoreOpState.RestoreSuccess ||
                        _restoreOp.value is RestoreOpState.RestoreError
                    ) {
                        delayAndResetRestoreOp()
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                _restoreOp.value = RestoreOpState.Idle
                throw e
            } catch (e: Exception) {
                _restoreOp.value = RestoreOpState.RestoreError(e.message ?: "恢复失败")
                delayAndResetRestoreOp()
            }
        }
    }

    fun deleteBackupFile(fileName: String) {
        viewModelScope.launch {
            _deleteOp.value = DeleteOpState.Deleting(fileName)
            try {
                backupRepository.deleteBackup(fileName)
                loadBackupFiles()
                _deleteOp.value = DeleteOpState.Idle
            } catch (e: kotlinx.coroutines.CancellationException) {
                _deleteOp.value = DeleteOpState.Idle
                throw e
            } catch (e: Exception) {
                // #1 修复：删除失败用独立的 DeleteError 状态，不再复用 BackupError（修复原 UX bug：错误显示在备份区域）
                _deleteOp.value = DeleteOpState.DeleteError(e.message ?: "删除失败")
                delayAndResetDeleteOp()
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            _clearOp.value = ClearOpState.Clearing
            try {
                when (val result = backupRepository.clearAllData()) {
                    is ClearDataResult.Success -> _clearOp.value = ClearOpState.ClearSuccess
                    is ClearDataResult.Error -> _clearOp.value = ClearOpState.ClearError(result.message)
                }
                delayAndResetClearOp()
            } catch (e: kotlinx.coroutines.CancellationException) {
                _clearOp.value = ClearOpState.Idle
                throw e
            } catch (e: Exception) {
                _clearOp.value = ClearOpState.ClearError(e.message ?: "清空失败")
                delayAndResetClearOp()
            }
        }
    }

    fun resetBackupOpState() {
        _backupOp.value = BackupOpState.Idle
    }

    fun resetRestoreOpState() {
        _restoreOp.value = RestoreOpState.Idle
    }

    fun resetClearOpState() {
        _clearOp.value = ClearOpState.Idle
    }

    fun resetDeleteOpState() {
        _deleteOp.value = DeleteOpState.Idle
    }

    /**
     * 终态自动归位：操作完成（成功或失败）3 秒后自动回到 Idle，
     * 避免用户停留过久看到陈旧的"成功/失败"提示。
     *
     * 与原 scheduleAutoReset 不同，每个操作流各自延迟归位，
     * 不会因为另一类操作的状态变化重启计时。
     */
    private suspend fun delayAndResetBackupOp() {
        kotlinx.coroutines.delay(AUTO_RESET_DELAY_MS)
        _backupOp.value = BackupOpState.Idle
    }

    private suspend fun delayAndResetRestoreOp() {
        kotlinx.coroutines.delay(AUTO_RESET_DELAY_MS)
        _restoreOp.value = RestoreOpState.Idle
    }

    private suspend fun delayAndResetClearOp() {
        kotlinx.coroutines.delay(AUTO_RESET_DELAY_MS)
        _clearOp.value = ClearOpState.Idle
    }

    private suspend fun delayAndResetDeleteOp() {
        kotlinx.coroutines.delay(AUTO_RESET_DELAY_MS)
        _deleteOp.value = DeleteOpState.Idle
    }

    private suspend fun loadBackupFiles() {
        _backupFiles.value = backupRepository.listBackups()
    }

    private companion object {
        /** 终态自动归位延迟（毫秒）：与原 BackupScreen LaunchedEffect 中的 3000ms 保持一致 */
        const val AUTO_RESET_DELAY_MS = 3000L
    }
}
