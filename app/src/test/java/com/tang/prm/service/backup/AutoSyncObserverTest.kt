package com.tang.prm.service.backup

import com.tang.prm.domain.model.SyncResult
import com.tang.prm.domain.model.WebDavConfig
import com.tang.prm.domain.repository.WebDavRepository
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
class AutoSyncObserverTest {

    @MockK
    private lateinit var webDavRepository: WebDavRepository

    @Test
    fun onStart_autoSyncDisabled_doesNotSync() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val observer = AutoSyncObserver(webDavRepository, dispatcher)

        val config = webDavConfig(autoSyncOnLaunch = false)
        coEvery { webDavRepository.getConfig() } returns flowOf(config)

        observer.onStart(mockk())

        coVerify(exactly = 0) { webDavRepository.uploadBackup() }
    }

    @Test
    fun onStart_blankServerUrl_doesNotSync() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val observer = AutoSyncObserver(webDavRepository, dispatcher)

        val config = webDavConfig(serverUrl = "", autoSyncOnLaunch = true)
        coEvery { webDavRepository.getConfig() } returns flowOf(config)

        observer.onStart(mockk())

        coVerify(exactly = 0) { webDavRepository.uploadBackup() }
    }

    @Test
    fun onStart_blankUsername_doesNotSync() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val observer = AutoSyncObserver(webDavRepository, dispatcher)

        val config = webDavConfig(username = "", autoSyncOnLaunch = true)
        coEvery { webDavRepository.getConfig() } returns flowOf(config)

        observer.onStart(mockk())

        coVerify(exactly = 0) { webDavRepository.uploadBackup() }
    }

    @Test
    fun onStart_recentlySynced_doesNotSync() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val observer = AutoSyncObserver(webDavRepository, dispatcher)

        val now = System.currentTimeMillis()
        val config = webDavConfig(
            autoSyncOnLaunch = true,
            lastSyncTime = now - 10 * 60 * 1000  // 10 分钟前，不足 30 分钟
        )
        coEvery { webDavRepository.getConfig() } returns flowOf(config)

        observer.onStart(mockk())

        coVerify(exactly = 0) { webDavRepository.uploadBackup() }
    }

    @Test
    fun onStart_allConditionsMet_triggersSync() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val observer = AutoSyncObserver(webDavRepository, dispatcher)

        val longAgo = System.currentTimeMillis() - 60 * 60 * 1000  // 1 小时前
        val config = webDavConfig(
            autoSyncOnLaunch = true,
            lastSyncTime = longAgo
        )
        coEvery { webDavRepository.getConfig() } returns flowOf(config)
        coEvery { webDavRepository.uploadBackup() } returns flowOf(SyncResult.UploadSuccess("backup.zip"))

        observer.onStart(mockk())

        coVerify { webDavRepository.uploadBackup() }
    }

    private fun webDavConfig(
        autoSyncOnLaunch: Boolean = false,
        serverUrl: String = "https://dav.example.com",
        username: String = "user",
        lastSyncTime: Long = 0L
    ) = WebDavConfig(
        serverUrl = serverUrl,
        username = username,
        password = "",
        autoSyncOnLaunch = autoSyncOnLaunch,
        lastSyncTime = lastSyncTime
    )
}
