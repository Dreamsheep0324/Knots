package com.tang.prm.feature.profile

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.domain.model.ThemeMode
import com.tang.prm.domain.repository.DegradationReason
import com.tang.prm.domain.repository.EncryptionStatusProvider
import com.tang.prm.domain.model.HomeOrbitalMode
import com.tang.prm.domain.repository.SettingsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

/** Fake EncryptionStatusProvider，默认非降级模式 */
private class FakeEncryptionStatusProvider(
    private val reason: DegradationReason? = null
) : EncryptionStatusProvider {
    override val degradationReason: kotlinx.coroutines.flow.StateFlow<DegradationReason?> =
        MutableStateFlow(reason)
    override fun markDegraded(reason: DegradationReason) = Unit
}

@ExtendWith(MockKExtension::class)
class SettingsViewModelTest {

    @MockK
    private lateinit var settingsRepository: SettingsRepository

    private lateinit var viewModel: SettingsViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())

        every { settingsRepository.themeMode } returns flowOf(ThemeMode.SYSTEM)
        every { settingsRepository.appearanceSkin } returns flowOf(AppearanceSkin.CLASSIC)
        every { settingsRepository.skinSettings } returns flowOf(emptyMap<String, String>())
        every { settingsRepository.tabletModeEnabled } returns flowOf(false)
        every { settingsRepository.homeOrbitalMode } returns flowOf(HomeOrbitalMode.ORBITAL)
        coEvery { settingsRepository.setThemeMode(any()) } returns Unit
        coEvery { settingsRepository.setAppearanceSkin(any()) } returns Unit
        coEvery { settingsRepository.setSkinSetting(any(), any()) } returns Unit
        coEvery { settingsRepository.setTabletModeEnabled(any()) } returns Unit
        coEvery { settingsRepository.setHomeOrbitalMode(any()) } returns Unit

        viewModel = SettingsViewModel(settingsRepository, FakeEncryptionStatusProvider())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun themeModeReflectsRepository() = runTest {
        viewModel.themeMode.test {
            assertThat(awaitItem()).isEqualTo(ThemeMode.SYSTEM)
        }
    }

    @Test
    fun setThemeModeCallsRepository() = runTest {
        viewModel.setThemeMode(ThemeMode.DARK)
        coVerify { settingsRepository.setThemeMode(ThemeMode.DARK) }
    }

    @Test
    fun appearanceSkinReflectsRepository() = runTest {
        viewModel.appearanceSkin.test {
            assertThat(awaitItem()).isEqualTo(AppearanceSkin.CLASSIC)
        }
    }

    @Test
    fun setAppearanceSkinCallsRepository() = runTest {
        viewModel.setAppearanceSkin(AppearanceSkin.GALLERY)
        coVerify { settingsRepository.setAppearanceSkin(AppearanceSkin.GALLERY) }
    }

    @Test
    fun skinSettingsReflectsRepository() = runTest {
        viewModel.skinSettings.test {
            assertThat(awaitItem()).isEmpty()
        }
    }

    @Test
    fun onKnobChangeCallsRepository() = runTest {
        viewModel.onKnobChange("gallery.demo_screentone", "true")
        coVerify { settingsRepository.setSkinSetting("gallery.demo_screentone", "true") }
    }

    @Test
    fun tabletModeEnabledReflectsRepository() = runTest {
        viewModel.tabletModeEnabled.test {
            assertThat(awaitItem()).isFalse()
        }
    }

    @Test
    fun setTabletModeEnabledCallsRepository() = runTest {
        viewModel.setTabletModeEnabled(true)
        coVerify { settingsRepository.setTabletModeEnabled(true) }
    }

    @Test
    fun homeOrbitalModeReflectsRepository() = runTest {
        viewModel.homeOrbitalMode.test {
            assertThat(awaitItem()).isEqualTo(HomeOrbitalMode.ORBITAL)
        }
    }

    @Test
    fun setHomeOrbitalModeCallsRepository() = runTest {
        viewModel.setHomeOrbitalMode(HomeOrbitalMode.FORCE_GRAPH)
        coVerify { settingsRepository.setHomeOrbitalMode(HomeOrbitalMode.FORCE_GRAPH) }
    }

    @Test
    fun encryptionDegradedReflectsProvider() = runTest {
        val vm = SettingsViewModel(
            settingsRepository,
            FakeEncryptionStatusProvider(reason = DegradationReason.ENCRYPTED_STORAGE_UNAVAILABLE)
        )
        // encryptionDegraded 是 stateIn(WhileSubscribed) 生成的，需要先收集一次才会开始订阅
        backgroundScope.launch { vm.encryptionDegraded.collect { } }
        runCurrent()
        assertThat(vm.encryptionDegraded.value).isTrue()
        assertThat(vm.degradationReason.value).isEqualTo(DegradationReason.ENCRYPTED_STORAGE_UNAVAILABLE)
    }

    @Test
    fun encryptionNotDegradedByDefault() = runTest {
        backgroundScope.launch { viewModel.encryptionDegraded.collect { } }
        runCurrent()
        assertThat(viewModel.encryptionDegraded.value).isFalse()
        assertThat(viewModel.degradationReason.value).isNull()
    }
}
