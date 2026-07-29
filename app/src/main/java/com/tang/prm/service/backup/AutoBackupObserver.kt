package com.tang.prm.service.backup

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.tang.prm.di.IoDispatcher
import com.tang.prm.domain.repository.BackupRepositoryInterface
import com.tang.prm.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 自动备份观察者。
 *
 * 监听应用前后台切换，在回到前台时检查数据指纹是否变化，变化则触发增量备份。
 *
 * 线程安全：
 * - [lastFingerprint] 标记 `@Volatile` 保证跨协程可见性（B-2 修复）。
 * - [backupMutex] 保护读-改-写竞态：多个 onStart 回调可能并发触发 checkAutoBackup，
 *   无锁会导致两个协程同时读到旧指纹、同时判断"已变化"、同时执行 backupToDir（B-3 修复）。
 */
@Singleton
class AutoBackupObserver @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val backupRepository: BackupRepositoryInterface,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) : DefaultLifecycleObserver {

    private val scope = CoroutineScope(SupervisorJob() + dispatcher)

    @Volatile
    private var lastFingerprint = ""

    private val backupMutex = Mutex()

    override fun onStart(owner: LifecycleOwner) {
        checkAutoBackup()
    }

    /**
     * 初始化数据指纹。应在 Application.onCreate 中调用一次，
     * 使首次回到前台的增量判断有基线可比。
     */
    fun initFingerprint() {
        scope.launch {
            try {
                val enabled = settingsRepository.autoBackupEnabled.first()
                if (enabled) {
                    lastFingerprint = backupRepository.computeDataFingerprint()
                }
            } catch (e: Exception) {
                Log.e("AutoBackupObserver", "初始化数据指纹失败，首次回到前台将触发全量备份", e)
            }
        }
    }

    private fun checkAutoBackup() {
        scope.launch {
            try {
                val enabled = settingsRepository.autoBackupEnabled.first()
                if (!enabled) return@launch
                if (!backupRepository.hasBackupDir()) return@launch

                backupMutex.withLock {
                    val currentFingerprint = backupRepository.computeDataFingerprint()
                    if (currentFingerprint != lastFingerprint && currentFingerprint.isNotEmpty()) {
                        lastFingerprint = currentFingerprint
                        backupRepository.backupToDir()
                    }
                }
            } catch (e: Exception) {
                Log.w("AutoBackupObserver", "自动备份检查失败", e)
            }
        }
    }
}
