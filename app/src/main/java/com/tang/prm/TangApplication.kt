package com.tang.prm

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import dagger.hilt.android.HiltAndroidApp
import androidx.lifecycle.ProcessLifecycleOwner
import com.tang.prm.service.backup.AutoBackupObserver
import com.tang.prm.service.backup.AutoSyncObserver
import java.io.File
import javax.inject.Inject

/**
 * 应用入口。
 *
 * A-2 拆分后职责单一化：仅负责（1）注册前后台观察者、（2）初始化数据指纹、（3）提供 Coil ImageLoader。
 * 自动备份逻辑见 [AutoBackupObserver]，自动云同步逻辑见 [AutoSyncObserver]。
 */
@HiltAndroidApp
class TangApplication : Application(), ImageLoaderFactory {

    @Inject
    lateinit var autoBackupObserver: AutoBackupObserver

    @Inject
    lateinit var autoSyncObserver: AutoSyncObserver

    override fun onCreate() {
        super.onCreate()

        // 注册前后台切换观察者
        ProcessLifecycleOwner.get().lifecycle.addObserver(autoBackupObserver)
        ProcessLifecycleOwner.get().lifecycle.addObserver(autoSyncObserver)

        // 初始化备份指纹基线
        autoBackupObserver.initFingerprint()
    }

    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .crossfade(ImageLoaderDefaults.CROSSFADE_MS)
        .memoryCachePolicy(CachePolicy.ENABLED)
        .memoryCache {
            MemoryCache.Builder(this)
                .maxSizePercent(ImageLoaderDefaults.MEMORY_CACHE_PERCENT)
                .build()
        }
        .diskCachePolicy(CachePolicy.ENABLED)
        .diskCache {
            DiskCache.Builder()
                .directory(File(cacheDir, "image_cache"))
                .maxSizePercent(ImageLoaderDefaults.DISK_CACHE_PERCENT)
                .build()
        }
        .respectCacheHeaders(false)
        .build()

    private object ImageLoaderDefaults {
        const val CROSSFADE_MS = 300
        const val MEMORY_CACHE_PERCENT = 0.15
        const val DISK_CACHE_PERCENT = 0.02
    }
}
