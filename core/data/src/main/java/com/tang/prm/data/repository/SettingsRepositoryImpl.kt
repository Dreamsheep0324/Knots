package com.tang.prm.data.repository

import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.tang.prm.domain.model.AppearanceSkin
import com.tang.prm.domain.model.ThemeMode
import com.tang.prm.domain.model.HomeOrbitalMode
import com.tang.prm.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val encryptedPrefs: SharedPreferences
) : SettingsRepository {

    companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_APPEARANCE_SKIN = stringPreferencesKey("appearance_skin")
        val KEY_AI_GENDER = stringPreferencesKey("ai_gender")
        val KEY_AI_BIRTH_DATE = stringPreferencesKey("ai_birth_date")
        val KEY_AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
        val KEY_TABLET_MODE_ENABLED = booleanPreferencesKey("tablet_mode_enabled")
        val KEY_HOME_DECOR_PHOTO_PATH = stringPreferencesKey("home_decor_photo_path")
        val KEY_HOME_ORBITAL_MODE = stringPreferencesKey("home_orbital_mode")

        // 手动排序的联系人 ID 有序列表。Preferences DataStore 无 List 键类型且 stringSetKey 无序，
        // 故用 stringKey + 逗号连接的有序序列化（联系人数量百级，序列化开销可忽略）。
        val KEY_MANUAL_CONTACT_ORDER = stringPreferencesKey("manual_contact_order")

        // 皮肤旋钮 KV（JSON 序列化的 Map<String, String>，单键整体读写）。
        // 单键设计：旋钮变更只重写一个 DataStore 条目，Flow 天然发射完整快照，
        // 无需多键合并；旋钮量级（个位数）下 JSON 开销可忽略。
        val KEY_SKIN_SETTINGS = stringPreferencesKey("skin_settings")

        // AI 配置在 EncryptedSharedPreferences 中的偏好名（存储位置索引，非凭据本体——
        // 凭据值由 EncryptedSharedPreferences 加密保护）。值为已落盘的持久化键，不可变更。
        private const val ENC_PREF_NAME_AI = "ai_api_key"
        private const val ENC_PREF_NAME_BASE_URL = "ai_base_url"
        private const val ENC_PREF_NAME_MODEL = "ai_model"
    }

    override val themeMode: Flow<ThemeMode> = dataStore.data.map { prefs ->
        val name = prefs[KEY_THEME_MODE] ?: ThemeMode.SYSTEM.name
        runCatching { ThemeMode.valueOf(name) }.getOrDefault(ThemeMode.SYSTEM)
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.name
        }
    }

    /**
     * 外观皮肤 Flow。
     *
     * 旧用户无存储值时默认 [AppearanceSkin.CLASSIC]，确保零视觉回归。
     * 经 [AppearanceSkin.fromName] 解析：当前枚举名 → 历史改名映射 → CLASSIC 兜底，
     * 皮肤改名后存量持久值无缝迁移（机制见枚举 KDoc）。
     */
    override val appearanceSkin: Flow<AppearanceSkin> = dataStore.data.map { prefs ->
        AppearanceSkin.fromName(prefs[KEY_APPEARANCE_SKIN])
    }

    override suspend fun setAppearanceSkin(skin: AppearanceSkin) {
        dataStore.edit { prefs ->
            prefs[KEY_APPEARANCE_SKIN] = skin.name
        }
    }

    override val aiApiKey: Flow<String> = encryptedPrefsFlow(ENC_PREF_NAME_AI, "")

    override suspend fun setAiApiKey(key: String) {
        withContext(Dispatchers.IO) {
            encryptedPrefs.edit().putString(ENC_PREF_NAME_AI, key).apply()
        }
    }

    override val aiBaseUrl: Flow<String> = encryptedPrefsFlow(ENC_PREF_NAME_BASE_URL, "https://api.deepseek.com")

    override suspend fun setAiBaseUrl(url: String) {
        withContext(Dispatchers.IO) {
            encryptedPrefs.edit().putString(ENC_PREF_NAME_BASE_URL, url).apply()
        }
    }

    override val aiModel: Flow<String> = encryptedPrefsFlow(ENC_PREF_NAME_MODEL, "deepseek-v4-flash")

    override suspend fun setAiModel(model: String) {
        withContext(Dispatchers.IO) {
            encryptedPrefs.edit().putString(ENC_PREF_NAME_MODEL, model).apply()
        }
    }

    override val aiGender: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_AI_GENDER] ?: "男"
    }

    override suspend fun setAiGender(gender: String) {
        dataStore.edit { prefs ->
            prefs[KEY_AI_GENDER] = gender
        }
    }

    override val aiBirthDate: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_AI_BIRTH_DATE] ?: ""
    }

    override suspend fun setAiBirthDate(date: String) {
        dataStore.edit { prefs ->
            prefs[KEY_AI_BIRTH_DATE] = date
        }
    }

    override val autoBackupEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_AUTO_BACKUP_ENABLED] ?: false
    }

    override suspend fun setAutoBackupEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_AUTO_BACKUP_ENABLED] = enabled
        }
    }

    override val tabletModeEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_TABLET_MODE_ENABLED] ?: false
    }

    override suspend fun setTabletModeEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_TABLET_MODE_ENABLED] = enabled
        }
    }

    override val homeDecorPhotoPath: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_HOME_DECOR_PHOTO_PATH]
    }

    override suspend fun setHomeDecorPhotoPath(path: String?) {
        dataStore.edit { prefs ->
            if (path == null) prefs.remove(KEY_HOME_DECOR_PHOTO_PATH)
            else prefs[KEY_HOME_DECOR_PHOTO_PATH] = path
        }
    }

    override val homeOrbitalMode: Flow<HomeOrbitalMode> = dataStore.data.map { prefs ->
        val name = prefs[KEY_HOME_ORBITAL_MODE] ?: HomeOrbitalMode.ORBITAL.name
        runCatching { HomeOrbitalMode.valueOf(name) }.getOrDefault(HomeOrbitalMode.ORBITAL)
    }

    override suspend fun setHomeOrbitalMode(mode: HomeOrbitalMode) {
        dataStore.edit { prefs ->
            prefs[KEY_HOME_ORBITAL_MODE] = mode.name
        }
    }

    /** "1,2,3" → [1, 2, 3]；空串/缺失 → 空列表（未自定义）。非法段由 toLongOrNull 丢弃。 */
    override val manualContactOrder: Flow<List<Long>> = dataStore.data.map { prefs ->
        prefs[KEY_MANUAL_CONTACT_ORDER]
            ?.split(",")
            ?.mapNotNull(String::toLongOrNull)
            .orEmpty()
    }

    override suspend fun setManualContactOrder(ids: List<Long>) {
        dataStore.edit { prefs ->
            if (ids.isEmpty()) prefs.remove(KEY_MANUAL_CONTACT_ORDER)
            else prefs[KEY_MANUAL_CONTACT_ORDER] = ids.joinToString(",")
        }
    }

    override val skinSettings: Flow<Map<String, String>> = dataStore.data.map { prefs ->
        prefs[KEY_SKIN_SETTINGS]?.let(::decodeSkinSettings) ?: emptyMap()
    }

    override suspend fun setSkinSetting(key: String, value: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_SKIN_SETTINGS]?.let(::decodeSkinSettings) ?: emptyMap()
            prefs[KEY_SKIN_SETTINGS] = encodeSkinSettings(current + (key to value))
        }
    }

    override suspend fun clearSkinSettings(skin: AppearanceSkin) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_SKIN_SETTINGS]?.let(::decodeSkinSettings) ?: emptyMap()
            val prefix = "${skin.name}."
            val retained = current.filterKeys { !it.startsWith(prefix) }
            if (retained.isEmpty()) prefs.remove(KEY_SKIN_SETTINGS)
            else prefs[KEY_SKIN_SETTINGS] = encodeSkinSettings(retained)
        }
    }

    private fun encryptedPrefsFlow(key: String, defaultValue: String): Flow<String> = callbackFlow {
        trySend(encryptedPrefs.getString(key, defaultValue) ?: defaultValue)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, changedKey ->
            if (changedKey == key) {
                trySend(encryptedPrefs.getString(key, defaultValue) ?: defaultValue)
            }
        }
        encryptedPrefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { encryptedPrefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }.flowOn(Dispatchers.IO)
}

/** 皮肤旋钮 JSON 编码（internal 供 SettingsRepositoryImplTest 直接覆盖边界）。 */
internal fun encodeSkinSettings(settings: Map<String, String>): String =
    JSONObject(settings).toString()

/** 皮肤旋钮 JSON 解码：脏数据整体丢弃回空 map（旋钮是纯偏好，无保守弃损价值）。 */
internal fun decodeSkinSettings(raw: String): Map<String, String> = runCatching {
    JSONObject(raw).let { json -> buildMap { json.keys().forEach { k -> put(k, json.optString(k)) } } }
}.getOrDefault(emptyMap())
