package com.tang.prm.service.backup

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.tang.prm.di.IoDispatcher
import com.tang.prm.domain.model.SyncResult
import com.tang.prm.domain.repository.WebDavRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 自动云同步观察者。
 *
 * 监听应用前后台切换，在回到前台时若用户开启了"启动时自动同步"且 WebDAV 已配置，
 * 触发云端增量上传同步。
 *
 * 节流：距上次同步超过 [MIN_INTERVAL_MS] 才触发，避免频繁回到前台导致过多网络请求。
 */
@Singleton
class AutoSyncObserver @Inject constructor(
    private val webDavRepository: WebDavRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) : DefaultLifecycleObserver {

    private val scope = CoroutineScope(SupervisorJob() + dispatcher)

    override fun onStart(owner: LifecycleOwner) {
        checkAutoCloudSync()
    }

    private fun checkAutoCloudSync() {
        scope.launch {
            try {
                val config = webDavRepository.getConfig().first()
                if (!config.autoSyncOnLaunch) return@launch
                if (config.serverUrl.isBlank() || config.username.isBlank()) return@launch
                // 节流：距上次同步不足 30 分钟则跳过
                val elapsed = System.currentTimeMillis() - config.lastSyncTime
                if (elapsed < MIN_INTERVAL_MS) return@launch

                webDavRepository.uploadBackup().collect { result ->
                    // 静默收集，仅在错误时记日志
                    if (result is SyncResult.Error) {
                        Log.w("AutoSyncObserver", "自动云同步失败：${result.message}")
                    }
                }
            } catch (e: Exception) {
                Log.w("AutoSyncObserver", "自动云同步检查失败", e)
            }
        }
    }

    companion object {
        /** 自动云同步最小间隔（30 分钟），避免频繁回到前台触发过多网络请求 */
        private const val MIN_INTERVAL_MS = 30L * 60 * 1000
    }
}
