package com.tang.prm.feature.divination

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 用户档案 ViewModel：管理 AI 解读所需的用户信息（性别、生日、API 密钥状态）。
 *
 * 从 [AiViewModel] 拆出（Q-7），使 AiViewModel 仅关注解读流程，
 * 用户信息的管理与持久化由本 ViewModel 负责。
 */
@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val apiKeyConfigured: StateFlow<Boolean> = settingsRepository.aiApiKey
        .map { it.isNotBlank() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val savedGender: StateFlow<String> = settingsRepository.aiGender
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "男")

    val savedBirthDate: StateFlow<String> = settingsRepository.aiBirthDate
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    fun refreshApiKeyStatus() {
        viewModelScope.launch {
            // 触发 StateFlow 重新读取最新值
            settingsRepository.aiApiKey.first()
        }
    }

    fun saveGender(gender: String) {
        viewModelScope.launch {
            settingsRepository.setAiGender(gender)
        }
    }

    fun saveBirthDate(date: String) {
        viewModelScope.launch {
            settingsRepository.setAiBirthDate(date)
        }
    }
}
