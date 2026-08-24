package com.tang.prm.domain.repository

import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.domain.model.HomeOrbitalMode
import com.tang.prm.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * 主题设置（R-1 ISP 拆分）。
 *
 * 仅含主题模式相关配置，避免依赖无关的 AI 密钥等敏感配置。
 *
 * [appearanceSkin] 与 [themeMode] 正交：
 * - [themeMode] 仅决定明暗
 * - [appearanceSkin] 决定整套 UI 风格（颜色/形状/字体/动效/elevation/边框/间距）
 */
interface ThemeSettings {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)

    /** UI 外观皮肤（与明暗模式正交，默认 [AppearanceSkin.CLASSIC]） */
    val appearanceSkin: Flow<AppearanceSkin>
    suspend fun setAppearanceSkin(skin: AppearanceSkin)
}

/**
 * AI 配置设置（R-1 ISP 拆分）。
 *
 * 含 API 密钥等敏感信息，仅 AI 相关 ViewModel 应依赖此接口，
 * HomeViewModel 等无关模块不应被迫依赖含密钥的完整接口。
 */
interface AiSettings {
    val aiApiKey: Flow<String>
    suspend fun setAiApiKey(key: String)
    val aiBaseUrl: Flow<String>
    suspend fun setAiBaseUrl(url: String)
    val aiModel: Flow<String>
    suspend fun setAiModel(model: String)
    val aiGender: Flow<String>
    suspend fun setAiGender(gender: String)
    val aiBirthDate: Flow<String>
    suspend fun setAiBirthDate(date: String)
}

/**
 * 备份设置（R-1 ISP 拆分）。
 *
 * M-5 修复：风格统一为 `val`（与其余 4 个子接口一致），去掉 `fun get` 前缀。
 */
interface BackupSettings {
    val autoBackupEnabled: Flow<Boolean>
    suspend fun setAutoBackupEnabled(enabled: Boolean)
}

/**
 * UI 偏好设置（R-1 ISP 拆分）。
 *
 * HomeViewModel 只需依赖此接口即可获取 home 相关偏好，
 * 无需依赖含 AI 密钥的完整 SettingsRepository。
 */
interface UiPreferencesSettings {
    val tabletModeEnabled: Flow<Boolean>
    suspend fun setTabletModeEnabled(enabled: Boolean)

    /** 首页日记装饰卡片照片路径 */
    val homeDecorPhotoPath: Flow<String?>
    suspend fun setHomeDecorPhotoPath(path: String?)

    /** 首页轨道模块显示模式：轨道罗盘 / 力导向图 */
    val homeOrbitalMode: Flow<HomeOrbitalMode>
    suspend fun setHomeOrbitalMode(mode: HomeOrbitalMode)
}

/**
 * 联系人排序设置（R-1 ISP 拆分）。
 *
 * 拖拽排序的手动顺序（联系人 ID 有序列表）。空列表 = 未自定义（按亲密度降序）。
 * ContactsViewModel 只依赖此接口即可读写排序偏好，
 * 无需依赖含 AI 密钥的完整 SettingsRepository。
 */
interface ContactOrderSettings {
    /** 手动排序的联系人 ID 列表；空列表 = 未自定义。已删除联系人的悬空 id 由读取方兜底忽略。 */
    val manualContactOrder: Flow<List<Long>>

    /** 持久化手动顺序；传空列表等价于清除自定义排序。 */
    suspend fun setManualContactOrder(ids: List<Long>)
}

/**
 * 设置聚合接口（R-1 ISP 拆分）。
 *
 * 继承 6 个子接口，data 层 [SettingsRepositoryImpl] 实现此聚合接口，
 * Hilt 绑定不变。ViewModel 可渐进迁移为依赖所需子接口，
 * 如 HomeViewModel 改依赖 [UiPreferencesSettings] 以收窄 AI 密钥暴露面。
 */
interface SettingsRepository : ThemeSettings, AiSettings,
    BackupSettings, UiPreferencesSettings, ContactOrderSettings
