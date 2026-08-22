package com.tang.prm.ui.components.photo

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.tang.prm.domain.model.ImageStorageSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class PhotoPickerConfig(
    val maxCount: Int = 1,
    val prefix: String = "img"
)

data class PhotoPickerResult(
    val localPaths: List<String>,
    val failedCount: Int = 0
)

class ManagedPhotoPickerLauncher(private val onLaunch: () -> Unit) {
    fun launch() = onLaunch()
}

@Composable
fun rememberPhotoPickerLauncher(
    config: PhotoPickerConfig,
    onResult: (PhotoPickerResult) -> Unit
): ManagedPhotoPickerLauncher {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val multiPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri> ->
        scope.launch {
            val result = processUris(context, uris, config.prefix)
            onResult(result)
        }
    }

    val singlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = processUris(context, listOf(uri), config.prefix)
                onResult(result)
            }
        }
    }

    return remember(config) {
        ManagedPhotoPickerLauncher(
            onLaunch = {
                if (config.maxCount == 1) {
                    singlePickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } else {
                    multiPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            }
        )
    }
}

// ARCH-1（core:ui 审查）：目录名与扩展名规则与 core:data 的 ImageFileManager 共用 domain 单一真相源
private const val IMAGES_DIR = ImageStorageSpec.IMAGES_DIR

private suspend fun processUris(
    context: Context,
    uris: List<Uri>,
    prefix: String
): PhotoPickerResult = withContext(Dispatchers.IO) {
    val dir = File(context.filesDir, IMAGES_DIR)
    if (!dir.exists()) dir.mkdirs()
    var failedCount = 0
    val localPaths = uris.mapNotNull { uri ->
        try {
            // BUG-1 修复：按 MIME 选择扩展名（原硬编码 .jpg 是 data 层 UTIL-Q-1 修复未传导的同款 bug，
            // PNG/WEBP/GIF/HEIC 经 UI 选图被误存 .jpg）
            val ext = ImageStorageSpec.extensionFor(context.contentResolver.getType(uri))
            val fileName = "${prefix}_${UUID.randomUUID()}.$ext"
            val file = File(dir, fileName)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                FileOutputStream(file).use { out -> stream.copyTo(out) }
            } ?: run { failedCount++; return@mapNotNull null }
            file.absolutePath
        } catch (_: Exception) {
            failedCount++
            null
        }
    }
    PhotoPickerResult(localPaths = localPaths, failedCount = failedCount)
}
