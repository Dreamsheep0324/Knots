package com.tang.prm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.tang.prm.domain.repository.SettingsRepository
import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.domain.model.ThemeMode
import com.tang.prm.ui.navigation.TangNavHost
import com.tang.prm.ui.theme.FixedDensityProvider
import com.tang.prm.ui.theme.SkinKnobs
import com.tang.prm.ui.theme.TangTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            // tabletModeEnabled 使用 null 作为 initialValue，避免 DataStore 尚未加载完成时
            // 以 false 渲染手机 UI，待真实值 true 加载后又切换到平板 UI，造成视觉闪烁
            // appearanceSkin 使用 CLASSIC 作为 initialValue，保证旧用户零视觉回归
            val themeMode by settingsRepository.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val skin by settingsRepository.appearanceSkin.collectAsStateWithLifecycle(initialValue = AppearanceSkin.CLASSIC)
            // 皮肤旋钮：DataStore 首发射前为空 map → SkinKnobs.Empty → 工厂用默认旋钮值（冷启动空窗）
            val skinSettings by settingsRepository.skinSettings.collectAsStateWithLifecycle(initialValue = emptyMap())
            val knobs = remember(skinSettings) { SkinKnobs(skinSettings) }
            val tabletModeEnabled by settingsRepository.tabletModeEnabled.collectAsStateWithLifecycle(initialValue = null)

            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            FixedDensityProvider(context = this) {
                TangTheme(darkTheme = darkTheme, skin = skin, knobs = knobs) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        // tabletModeEnabled 尚未加载完成时显示空白背景，避免错误的手机 UI 一闪而过
                        val enabled = tabletModeEnabled
                        if (enabled != null) {
                            TangNavHost(tabletModeEnabled = enabled)
                        }
                    }
                }
            }
        }
    }
}
