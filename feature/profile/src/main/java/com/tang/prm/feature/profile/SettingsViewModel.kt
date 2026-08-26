package com.tang.prm.feature.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.repository.DegradationReason
import com.tang.prm.domain.repository.EncryptionStatusProvider
import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.domain.model.HomeOrbitalMode
import com.tang.prm.domain.repository.SettingsRepository
import com.tang.prm.domain.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 设置 ViewModel — 仅负责外观相关设置（主题、皮肤、平板模式、首页力导向图）。
 *
 * AI 配置已迁移至 [AiConfigViewModel]，加密状态由 [EncryptionStatusProvider] 响应式提供。
 * 该类不再注入 AiRepository，避免职责过载。
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    // A-2 修复：注入 EncryptionStatusProvider 替代 domain 层全局单例
    encryptionStatusProvider: EncryptionStatusProvider
) : ViewModel() {

    /**
     * 加密降级原因（null 表示正常）。
     *
     * UI 根据 [DegradationReason] 显示对应文案：
     * - [DegradationReason.ENCRYPTED_STORAGE_UNAVAILABLE]：EncryptedSharedPreferences 初始化失败
     * - [DegradationReason.CERTIFICATE_VALIDATION_DISABLED]：trustAllCertificates 启用，存在 MITM 风险
     */
    val degradationReason: StateFlow<DegradationReason?> = encryptionStatusProvider.degradationReason

    /** 兼容旧 UI 的布尔视图 */
    val encryptionDegraded: StateFlow<Boolean> = encryptionStatusProvider.degradationReason
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    fun setThemeMode(mode: ThemeMode) {
        launchWithErrorHandling { settingsRepository.setThemeMode(mode) }
    }

    /** UI 外观皮肤（与明暗模式正交） */
    val appearanceSkin: StateFlow<AppearanceSkin> = settingsRepository.appearanceSkin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppearanceSkin.CLASSIC)

    fun setAppearanceSkin(skin: AppearanceSkin) {
        launchWithErrorHandling { settingsRepository.setAppearanceSkin(skin) }
    }

    /** 皮肤旋钮快照（供设置页 SkinKnobSection 读取当前值） */
    val skinSettings: StateFlow<Map<String, String>> = settingsRepository.skinSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    /** 旋钮变更（皮肤框架回路：写仓库 → Flow 回显 → TangTheme 重组——无乐观更新） */
    fun onKnobChange(key: String, value: String) {
        launchWithErrorHandling { settingsRepository.setSkinSetting(key, value) }
    }

    val tabletModeEnabled: StateFlow<Boolean> = settingsRepository.tabletModeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setTabletModeEnabled(enabled: Boolean) {
        launchWithErrorHandling { settingsRepository.setTabletModeEnabled(enabled) }
    }

    /** 首页轨道模块显示模式：轨道罗盘 / 力导向图 */
    val homeOrbitalMode: StateFlow<HomeOrbitalMode> = settingsRepository.homeOrbitalMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeOrbitalMode.ORBITAL)

    fun setHomeOrbitalMode(mode: HomeOrbitalMode) {
        launchWithErrorHandling { settingsRepository.setHomeOrbitalMode(mode) }
    }

    private fun launchWithErrorHandling(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.e(TAG, "操作失败", e)
            }
        }
    }

    private companion object {
        const val TAG = "SettingsViewModel"
    }
}
