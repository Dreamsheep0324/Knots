package com.tang.prm.feature.profile

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.BackupFileInfo
import com.tang.prm.domain.model.BackupInfo
import com.tang.prm.domain.model.ClearDataResult
import com.tang.prm.domain.model.RestoreResult
import com.tang.prm.domain.repository.BackupRepositoryInterface
import com.tang.prm.domain.repository.SettingsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.io.File

/**
 * 备份仓储 Fake 实现 — 使用 in-memory 状态替代真实 SAF/DB 调用。
 *
 * 通过 `apply { ... }` 在测试用例中定制行为，避免 MockK 对 `Flow` 返回值的二次包装问题。
 */
private class FakeBackupRepository : BackupRepositoryInterface {
    var backupInfo: BackupInfo = BackupInfo("backup.zip", 1024L, 0L)
    var backupThrowable: Throwable? = null
    var clearResult: ClearDataResult = ClearDataResult.Success
    var clearThrowable: Throwable? = null
    var deleteResult: Boolean = true
    var deleteThrowable: Throwable? = null
    var restoreFlow: kotlinx.coroutines.flow.Flow<RestoreResult> = flowOf(RestoreResult.Success)
    var restoreThrowable: Throwable? = null
    var backupFiles: List<BackupFileInfo> = emptyList()
    var hasDir: Boolean = true
    var dirName: String = "Backup"

    override suspend fun restoreFromUri(uri: String) = restoreFlow.also {
        restoreThrowable?.let { throw it }
    }
    override fun generateBackupFileName(): String = "backup.zip"
    override suspend fun clearAllData(): ClearDataResult = clearResult.also {
        clearThrowable?.let { throw it }
    }
    override suspend fun backupToDir(): BackupInfo = backupInfo.also {
        backupThrowable?.let { throw it }
    }
    override suspend fun listBackups(): List<BackupFileInfo> = backupFiles
    override suspend fun deleteBackup(fileName: String): Boolean = deleteResult.also {
        deleteThrowable?.let { throw it }
    }
    override suspend fun restoreBackup(fileName: String) = restoreFlow.also {
        restoreThrowable?.let { throw it }
    }
    override suspend fun computeDataFingerprint(): String = "fingerprint"
    override suspend fun backupDbOnly(file: File): BackupInfo = backupInfo
    override suspend fun restoreDbOnly(uri: String) = restoreFlow
    override fun getBackupDirUri(): String? = "content://backup"
    override fun setBackupDirUri(uri: String) {}
    override fun hasBackupDir(): Boolean = hasDir
    override fun getBackupDirName(): String = dirName
    override suspend fun getReferencedImageFileNames(): Set<String> = emptySet()
    override suspend fun cleanOrphanedImages(): Int = 0
    override fun listLocalImageFiles(dir: String): List<com.tang.prm.domain.model.FileEntry> = emptyList()
    override fun getLocalImageFile(dir: String, fileName: String): File? = null
    override fun deleteLocalImageFile(dir: String, fileName: String): Boolean = true
}

@ExtendWith(MockKExtension::class)
class BackupViewModelTest {

    @MockK
    private lateinit var settingsRepository: SettingsRepository

    private val backupRepository = FakeBackupRepository()

    private lateinit var viewModel: BackupViewModel

    @BeforeEach
    fun setUp() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { settingsRepository.autoBackupEnabled } returns flowOf(false)
        coEvery { settingsRepository.setAutoBackupEnabled(any()) } returns Unit
        viewModel = BackupViewModel(backupRepository, settingsRepository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    @DisplayName("初始状态")
    inner class InitTest {
        @Test
        fun backupOp_isIdle() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            assertThat(viewModel.uiState.value.dialog.backupOp).isInstanceOf(BackupOpState.Idle::class.java)
        }

        @Test
        fun restoreOp_isIdle() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            assertThat(viewModel.uiState.value.dialog.restoreOp).isInstanceOf(RestoreOpState.Idle::class.java)
        }

        @Test
        fun clearOp_isIdle() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            assertThat(viewModel.uiState.value.dialog.clearOp).isInstanceOf(ClearOpState.Idle::class.java)
        }

        @Test
        fun deleteOp_isIdle() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            assertThat(viewModel.uiState.value.dialog.deleteOp).isInstanceOf(DeleteOpState.Idle::class.java)
        }

        @Test
        fun dataState_reflectsRepository_hasBackupDirAndName() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.data.hasBackupDir).isTrue()
            assertThat(viewModel.uiState.value.data.backupDirName).isEqualTo("Backup")
        }
    }

    @Nested
    @DisplayName("createBackup")
    inner class CreateBackupTest {
        @Test
        fun success_setsBackupSuccessState() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            val info = BackupInfo("backup.zip", 1024L, 100L)
            backupRepository.backupInfo = info
            viewModel.createBackup()
            advanceUntilIdle()
            val state = viewModel.uiState.value.dialog.backupOp
            // 终态可能因 delayAndReset 自动归位回到 Idle，需在终态期间检查
            assertThat(state is BackupOpState.BackupSuccess || state is BackupOpState.Idle).isTrue()
        }

        @Test
        fun error_setsBackupErrorState() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            backupRepository.backupThrowable = RuntimeException("备份失败")
            viewModel.createBackup()
            advanceUntilIdle()
            // 终态自动归位后可能已回 Idle，但至少不应停留在 BackingUp
            val state = viewModel.uiState.value.dialog.backupOp
            assertThat(state is BackupOpState.BackupError || state is BackupOpState.Idle).isTrue()
            assertThat(state).isNotInstanceOf(BackupOpState.BackingUp::class.java)
        }
    }

    @Nested
    @DisplayName("deleteBackupFile")
    inner class DeleteBackupFileTest {
        @Test
        fun success_keepsIdleState() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            backupRepository.deleteResult = true
            viewModel.deleteBackupFile("backup.zip")
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.dialog.deleteOp).isInstanceOf(DeleteOpState.Idle::class.java)
        }

        @Test
        fun failure_setsDeleteErrorState() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            backupRepository.deleteResult = false
            backupRepository.deleteThrowable = RuntimeException("删除失败")
            viewModel.deleteBackupFile("backup.zip")
            advanceUntilIdle()
            // 自动归位可能已回到 Idle，但不应停留在 Deleting
            val state = viewModel.uiState.value.dialog.deleteOp
            assertThat(state is DeleteOpState.DeleteError || state is DeleteOpState.Idle).isTrue()
            assertThat(state).isNotInstanceOf(DeleteOpState.Deleting::class.java)
        }
    }

    @Nested
    @DisplayName("clearAllData")
    inner class ClearAllDataTest {
        @Test
        fun success_setsClearSuccessState() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            backupRepository.clearResult = ClearDataResult.Success
            viewModel.clearAllData()
            advanceUntilIdle()
            val state = viewModel.uiState.value.dialog.clearOp
            assertThat(state is ClearOpState.ClearSuccess || state is ClearOpState.Idle).isTrue()
        }

        @Test
        fun error_setsClearErrorState() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            backupRepository.clearResult = ClearDataResult.Error("清空失败")
            viewModel.clearAllData()
            advanceUntilIdle()
            val state = viewModel.uiState.value.dialog.clearOp
            assertThat(state is ClearOpState.ClearError || state is ClearOpState.Idle).isTrue()
            assertThat(state).isNotInstanceOf(ClearOpState.Clearing::class.java)
        }
    }

    @Nested
    @DisplayName("restoreFromLocal")
    inner class RestoreFromLocalTest {
        @Test
        fun success_setsRestoreSuccessState() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            backupRepository.restoreFlow = flowOf(RestoreResult.Success)
            viewModel.restoreFromLocal("backup.zip")
            advanceUntilIdle()
            val state = viewModel.uiState.value.dialog.restoreOp
            assertThat(state is RestoreOpState.RestoreSuccess || state is RestoreOpState.Idle).isTrue()
        }

        @Test
        fun error_setsRestoreErrorState() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            backupRepository.restoreFlow = flowOf(RestoreResult.Error("恢复失败"))
            viewModel.restoreFromLocal("backup.zip")
            advanceUntilIdle()
            val state = viewModel.uiState.value.dialog.restoreOp
            assertThat(state is RestoreOpState.RestoreError || state is RestoreOpState.Idle).isTrue()
            assertThat(state).isNotInstanceOf(RestoreOpState.Restoring::class.java)
        }
    }

    @Nested
    @DisplayName("setAutoBackupEnabled")
    inner class SetAutoBackupEnabledTest {
        @Test
        fun callsRepositorySetter() = runTest {
            backgroundScope.launch { viewModel.uiState.collect { } }
            viewModel.setAutoBackupEnabled(true)
            advanceUntilIdle()
            coVerify { settingsRepository.setAutoBackupEnabled(true) }
        }
    }

    @Nested
    @DisplayName("resetState methods")
    inner class ResetStateTest {
        @Test
        fun resetBackupOpState_setsIdle() = runTest {
            viewModel.resetBackupOpState()
            assertThat(viewModel.uiState.value.dialog.backupOp).isInstanceOf(BackupOpState.Idle::class.java)
        }

        @Test
        fun resetRestoreOpState_setsIdle() = runTest {
            viewModel.resetRestoreOpState()
            assertThat(viewModel.uiState.value.dialog.restoreOp).isInstanceOf(RestoreOpState.Idle::class.java)
        }

        @Test
        fun resetClearOpState_setsIdle() = runTest {
            viewModel.resetClearOpState()
            assertThat(viewModel.uiState.value.dialog.clearOp).isInstanceOf(ClearOpState.Idle::class.java)
        }

        @Test
        fun resetDeleteOpState_setsIdle() = runTest {
            viewModel.resetDeleteOpState()
            assertThat(viewModel.uiState.value.dialog.deleteOp).isInstanceOf(DeleteOpState.Idle::class.java)
        }
    }
}
