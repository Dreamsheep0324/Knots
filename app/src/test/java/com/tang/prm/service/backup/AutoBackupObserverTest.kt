package com.tang.prm.service.backup

import com.tang.prm.domain.repository.BackupRepositoryInterface
import com.tang.prm.domain.repository.SettingsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class AutoBackupObserverTest {

    @MockK
    private lateinit var settingsRepository: SettingsRepository

    @MockK
    private lateinit var backupRepository: BackupRepositoryInterface

    private lateinit var observer: AutoBackupObserver

    @Test
    fun initFingerprint_whenEnabled_computesAndStoresFingerprint() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        observer = AutoBackupObserver(settingsRepository, backupRepository, dispatcher)

        coEvery { settingsRepository.autoBackupEnabled } returns flowOf(true)
        coEvery { backupRepository.computeDataFingerprint() } returns "fp_123"

        observer.initFingerprint()

        coVerify { backupRepository.computeDataFingerprint() }
    }

    @Test
    fun initFingerprint_whenDisabled_doesNotCompute() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        observer = AutoBackupObserver(settingsRepository, backupRepository, dispatcher)

        coEvery { settingsRepository.autoBackupEnabled } returns flowOf(false)

        observer.initFingerprint()

        coVerify(exactly = 0) { backupRepository.computeDataFingerprint() }
    }

    @Test
    fun onStart_whenDisabled_doesNotBackup() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        observer = AutoBackupObserver(settingsRepository, backupRepository, dispatcher)

        coEvery { settingsRepository.autoBackupEnabled } returns flowOf(false)

        observer.onStart(mockk())

        coVerify(exactly = 0) { backupRepository.backupToDir() }
    }

    @Test
    fun onStart_whenEnabledButNoBackupDir_doesNotBackup() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        observer = AutoBackupObserver(settingsRepository, backupRepository, dispatcher)

        coEvery { settingsRepository.autoBackupEnabled } returns flowOf(true)
        coEvery { backupRepository.hasBackupDir() } returns false

        observer.onStart(mockk())

        coVerify(exactly = 0) { backupRepository.backupToDir() }
    }

    @Test
    fun onStart_fingerprintChanged_triggersBackup() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        observer = AutoBackupObserver(settingsRepository, backupRepository, dispatcher)

        coEvery { settingsRepository.autoBackupEnabled } returns flowOf(true)
        coEvery { backupRepository.hasBackupDir() } returns true
        coEvery { backupRepository.computeDataFingerprint() } returns "fp_A" andThen "fp_B"
        coEvery { backupRepository.backupToDir() } returns mockk()

        observer.initFingerprint()
        observer.onStart(mockk())

        coVerify { backupRepository.backupToDir() }
    }

    @Test
    fun onStart_fingerprintUnchanged_doesNotBackup() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        observer = AutoBackupObserver(settingsRepository, backupRepository, dispatcher)

        coEvery { settingsRepository.autoBackupEnabled } returns flowOf(true)
        coEvery { backupRepository.hasBackupDir() } returns true
        coEvery { backupRepository.computeDataFingerprint() } returns "fp_same"

        observer.initFingerprint()
        observer.onStart(mockk())

        coVerify(exactly = 0) { backupRepository.backupToDir() }
    }

    @Test
    fun onStart_emptyFingerprint_doesNotBackup() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        observer = AutoBackupObserver(settingsRepository, backupRepository, dispatcher)

        coEvery { settingsRepository.autoBackupEnabled } returns flowOf(true)
        coEvery { backupRepository.hasBackupDir() } returns true
        coEvery { backupRepository.computeDataFingerprint() } returns ""

        observer.initFingerprint()
        observer.onStart(mockk())

        coVerify(exactly = 0) { backupRepository.backupToDir() }
    }
}
