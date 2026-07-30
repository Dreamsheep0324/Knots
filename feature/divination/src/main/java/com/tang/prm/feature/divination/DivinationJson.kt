package com.tang.prm.feature.divination

import android.util.Log
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * 占卜模块共享的 Json 实例。
 *
 * - [ignoreUnknownKeys]：schema 演进后旧记录中缺失的字段不会导致解码失败
 * - [encodeDefaults]：确保所有字段（含默认值）都被序列化，避免回填时丢字段
 */
internal val DivinationJson: Json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

private const val TAG = "DivinationJson"

/**
 * 安全解码：失败时记录日志并返回 null，便于排查 schema 演进问题。
 */
internal inline fun <reified T> decodeDivinationRecord(json: String): T? =
    try {
        DivinationJson.decodeFromString<T>(json)
    } catch (e: SerializationException) {
        Log.w(TAG, "解码失败：${T::class.simpleName}", e)
        null
    } catch (e: IllegalArgumentException) {
        Log.w(TAG, "JSON 格式非法：${T::class.simpleName}", e)
        null
    }
