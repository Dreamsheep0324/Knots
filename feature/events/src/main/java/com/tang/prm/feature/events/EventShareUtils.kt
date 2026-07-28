package com.tang.prm.feature.events

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.model.EventType
import com.tang.prm.domain.util.DateUtils

/**
 * feature/events 的分享工具集。
 *
 * 将非 UI 的平台逻辑（Intent 构造、URI 处理）从 Composable 文件中剥离，
 * 保持 `EventDetailComponents.kt` 等文件只承担 UI 职责。
 */

/**
 * 调用系统分享面板分享事件。
 *
 * 文本内容包含：标题、描述、类型、地点、天气、情绪、时间、参与者、备注。
 * 当事件包含照片且首张照片为 content URI 时，附加为图片流（type 切换为 image 类型）；
 * 否则仅分享纯文本。
 *
 * @param context 用于启动分享 Intent 的 Context
 * @param event 待分享的事件
 */
internal fun shareEvent(context: Context, event: Event) {
    val shareText = buildShareText(event)
    val shareIntent = buildShareIntent(shareText, event)
    context.startActivity(Intent.createChooser(shareIntent, "分享事件"))
}

/**
 * 构造事件分享文本：标题、描述、类型、地点、天气、情绪、时间、参与者、备注。
 */
private fun buildShareText(event: Event): String {
    val sb = StringBuilder()

    event.title.let { if (it.isNotBlank()) sb.appendLine(it) }
    event.description?.let { if (it.isNotBlank()) sb.appendLine(it) }

    sb.appendLine()

    appendEventMetadata(sb, event)

    sb.appendLine()
    sb.append("📅 ${DateUtils.formatDateTime(event.time)}")

    if (event.participants.isNotEmpty()) {
        sb.appendLine()
        sb.append("👥 ${event.participants.joinToString("、") { it.name }}")
    }

    event.remarks?.let { if (it.isNotBlank()) sb.appendLine().appendLine().append("✨ $it") }

    sb.appendLine().append("— 来自 YU")

    return sb.toString().trim()
}

/**
 * 追加事件元信息（类型、地点、天气、情绪）到分享文本。
 */
private fun appendEventMetadata(sb: StringBuilder, event: Event) {
    if (event.type != EventType.OTHER || event.customTypeName != null) {
        sb.append("🏷️ ${event.typeDisplayName}  ")
    }
    event.location?.let { if (it.isNotBlank()) sb.append("📍 $it  ") }
    event.weather?.let { if (it.isNotBlank()) sb.append("🌤️ $it  ") }
    event.emotion?.let { if (it.isNotBlank()) sb.append("💭 $it  ") }
}

/**
 * 构造分享 Intent：默认纯文本，若事件包含 content URI 的照片则切换为图片流。
 */
private fun buildShareIntent(shareText: String, event: Event): Intent {
    return Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareText)
        type = "text/plain"

        if (event.photos.isNotEmpty()) {
            tryAttachPhoto(this, event.photos.first())
        }
    }
}

/**
 * 尝试将首张照片作为图片流附加到 Intent。
 *
 * 仅当 URI scheme 为 `content` 时附加，并切换 Intent type 为图片类型，
 * 同时授予读取 URI 权限。任何异常都视为不可附加，仅分享文本。
 */
private fun tryAttachPhoto(intent: Intent, photoUri: String) {
    try {
        val uri = photoUri.toUri()
        if (uri.scheme == "content") {
            intent.putExtra(Intent.EXTRA_STREAM, uri)
            intent.type = "image/*"
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    } catch (e: Exception) {
        Log.w("shareEvent", "无法附加照片到分享 Intent，仅分享文本", e)
    }
}
