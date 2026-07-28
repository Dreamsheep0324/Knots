package com.tang.prm.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.UpdateResult
import com.tang.prm.domain.repository.UpdateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 应用更新检查 ViewModel — 供 TangNavHost（启动时自动检查）和 AboutScreen（手动检查）共用。
 *
 * 通过 [updateState] StateFlow 暴露检查结果，订阅方可响应式获取状态变化，
 * 替代旧版 callback 模式，避免回调异常导致调用方状态卡死。
 */
@HiltViewModel
class UpdateViewModel @Inject constructor(
    private val updateRepository: UpdateRepository
) : ViewModel() {

    private val _updateState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
    val updateState: StateFlow<UpdateCheckState> = _updateState.asStateFlow()

    fun checkForUpdate(currentVersion: String) {
        // 原子守卫：避免重复调用时启动多个并发 repository 请求，导致状态闪烁
        if (_updateState.value is UpdateCheckState.Checking) return
        viewModelScope.launch {
            _updateState.value = UpdateCheckState.Checking
            try {
                val result = updateRepository.checkForUpdate(currentVersion)
                _updateState.value = when (result) {
                    is UpdateResult.HasUpdate -> UpdateCheckState.HasUpdate(result)
                    is UpdateResult.NoUpdate -> UpdateCheckState.NoUpdate
                    is UpdateResult.Error -> UpdateCheckState.Error(result.message)
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                _updateState.value = UpdateCheckState.Idle
                throw e
            } catch (e: Exception) {
                _updateState.value = UpdateCheckState.Error(e.message ?: "检查更新失败")
            }
        }
    }

    fun resetState() {
        _updateState.value = UpdateCheckState.Idle
    }
}

/** 应用更新检查状态机 */
sealed class UpdateCheckState {
    /** 空闲：尚未检查或已重置 */
    data object Idle : UpdateCheckState()
    /** 正在检查 */
    data object Checking : UpdateCheckState()
    /** 发现新版本 */
    data class HasUpdate(val update: UpdateResult.HasUpdate) : UpdateCheckState()
    /** 已是最新版本 */
    data object NoUpdate : UpdateCheckState()
    /** 检查失败 */
    data class Error(val message: String) : UpdateCheckState()
}
