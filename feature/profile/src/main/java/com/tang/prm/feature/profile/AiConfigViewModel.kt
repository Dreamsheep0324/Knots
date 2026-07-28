package com.tang.prm.feature.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.AiConfigDefaults
import com.tang.prm.domain.repository.AiRepository
import com.tang.prm.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class TestConnectionState {
    data object Idle : TestConnectionState()
    data object Testing : TestConnectionState()
    data class Success(val message: String) : TestConnectionState()
    data class Error(val message: String) : TestConnectionState()
}

/**
 * AI 配置 ViewModel — 仅负责 AI API 密钥、Base URL、模型选择与连接测试。
 *
 * 从原 [SettingsViewModel] 拆分，遵循单一职责原则：
 * - [SettingsViewModel]：外观设置（主题、平板模式、首页力导向图）
 * - [AiConfigViewModel]：AI 配置（API 密钥、Base URL、模型）
 *
 * 两者的依赖（SettingsRepository、AiRepository）通过 Hilt 注入，
 * 互不共享可变状态，可独立测试与演进。
 */
@HiltViewModel
class AiConfigViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    val aiApiKey: StateFlow<String> = settingsRepository.aiApiKey
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val aiBaseUrl: StateFlow<String> = settingsRepository.aiBaseUrl
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AiConfigDefaults.DEFAULT_BASE_URL)

    val aiModel: StateFlow<String> = settingsRepository.aiModel
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AiConfigDefaults.DEFAULT_MODEL_ID)

    private val _testState = MutableStateFlow<TestConnectionState>(TestConnectionState.Idle)
    val testState: StateFlow<TestConnectionState> = _testState.asStateFlow()

    fun setAiApiKey(key: String) {
        launchWithErrorHandling { settingsRepository.setAiApiKey(key) }
    }

    fun setAiBaseUrl(url: String) {
        launchWithErrorHandling { settingsRepository.setAiBaseUrl(url) }
    }

    fun setAiModel(model: String) {
        launchWithErrorHandling { settingsRepository.setAiModel(model) }
    }

    fun testConnection() {
        viewModelScope.launch {
            _testState.value = TestConnectionState.Testing
            try {
                val result = aiRepository.testConnection()
                _testState.value = result.fold(
                    onSuccess = { TestConnectionState.Success(it) },
                    onFailure = { TestConnectionState.Error(it.message ?: "未知错误") }
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                _testState.value = TestConnectionState.Idle
                throw e
            } catch (e: Exception) {
                _testState.value = TestConnectionState.Error(e.message ?: "未知错误")
            }
        }
    }

    fun resetTestState() {
        _testState.value = TestConnectionState.Idle
    }

    private fun launchWithErrorHandling(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.e(TAG, "AI 配置操作失败", e)
            }
        }
    }

    private companion object {
        const val TAG = "AiConfigViewModel"
    }
}
