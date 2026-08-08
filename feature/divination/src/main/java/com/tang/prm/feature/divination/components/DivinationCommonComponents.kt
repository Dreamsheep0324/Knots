@file:Suppress("MatchingDeclarationName")

package com.tang.prm.feature.divination.components

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalCoral
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import java.io.File
import java.io.FileOutputStream
import com.tang.prm.engine.divination.model.LiuyaoData

/**
 * 六爻爻记录的统一展示 DTO。由 [com.tang.prm.feature.divination.detail.RecordDetailScreen]
 * 与 [com.tang.prm.feature.divination.liuyao.LiuyaoResultScreen] 在渲染六爻表格时构造。
 */
data class LiuyaoYaoRecord(
    val position: Int,
    val yaoType: String,
    val isChanging: Boolean,
    val sixGod: String,
    val sixRelative: String,
    val najiaDizhi: String,
    val wuxing: String,
    val isWorld: Boolean,
    val isResponse: Boolean,
    val isVoid: Boolean,
    val changedDizhi: String,
    val changedWuxing: String,
    val changedLiuqin: String,
    val changedIsVoid: Boolean
)

/**
 * 将 [LiuyaoData.yaosDetail] 转换为统一展示 DTO [LiuyaoYaoRecord]（A-11：消除 detail/ 与
 * liuyao/ 两处对同一转换逻辑的重复实现）。
 */
fun LiuyaoData.toYaoRecords(): List<LiuyaoYaoRecord> =
    yaosDetail.map { yao ->
        LiuyaoYaoRecord(
            position = yao.position,
            yaoType = yao.yaoType,
            isChanging = yao.isChanging,
            sixGod = yao.sixGod,
            sixRelative = yao.sixRelative,
            najiaDizhi = yao.najiaDizhi,
            wuxing = yao.wuxing,
            isWorld = yao.isWorld,
            isResponse = yao.isResponse,
            isVoid = yao.isVoid,
            changedDizhi = yao.changedYao?.dizhi ?: "",
            changedWuxing = yao.changedYao?.wuxing ?: "",
            changedLiuqin = yao.changedYao?.liuqin ?: "",
            changedIsVoid = yao.changedYao?.isVoid ?: false
        )
    }

/** 爻位名称：1→初，2→二，3→三，4→四，5→五，6→上 */
internal fun positionName(position: Int): String = when (position) {
    1 -> "初"
    2 -> "二"
    3 -> "三"
    4 -> "四"
    5 -> "五"
    6 -> "上"
    else -> position.toString()
}

/**
 * 关系标签：依据生克关系自动着色（生体/比和=绿，克体/泄体=红，其他=琥珀）。
 */
@Composable
internal fun RelationTag(relation: String) {
    val shapes = LocalShapeToken.current
    val (bgColor, textColor) = when {
        relation.contains("生体") || relation.contains("比和") -> Pair(SignalGreen.copy(alpha = 0.15f), SignalGreen)
        relation.contains("克体") || relation.contains("泄体") -> Pair(SignalCoral.copy(alpha = 0.15f), SignalCoral)
        else -> Pair(SignalAmber.copy(alpha = 0.15f), SignalAmber)
    }
    Surface(
        shape = shapes.xs,
        color = bgColor
    ) {
        Text(
            text = relation,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            color = textColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

/**
 * 信息标签：圆角小色块，用于卦象摘要（宫位、变卦、互卦等）。
 */
@Composable
internal fun InfoTag(text: String, color: Color) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    Surface(
        shape = shapes.xs,
        color = color.copy(alpha = 0.12f)
    ) {
        Text(
            text = text,
            fontFamily = FontFamily.Monospace,
            fontSize = Dimens.fontSizeMicro,
            fontWeight = typography.weightMedium,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * 信息行：左标签（48dp）+ 右值，用于卦象详情列表。
 */
@Composable
internal fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = Dimens.fontSizeCaption,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(48.dp)
        )
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = Dimens.fontSizeCaption,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/** 表格表头单元格。 */
@Composable
internal fun RowScope.TableHeaderCell(text: String, weight: Float) {
    val typography = LocalTypographyToken.current
    Text(
        text = text,
        fontFamily = FontFamily.Monospace,
        fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
        fontWeight = typography.weightBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.weight(weight),
        textAlign = TextAlign.Center
    )
}

/** 表格数据单元格。 */
@Composable
internal fun RowScope.TableCell(
    text: String,
    weight: Float,
    color: Color
) {
    Text(
        text = text,
        fontFamily = FontFamily.Monospace,
        fontSize = Dimens.fontSizeMicro,
        color = color,
        modifier = Modifier.weight(weight),
        textAlign = TextAlign.Center
    )
}

/** 三步进度指示器（圆点 + 横线） */
@Composable
internal fun StepIndicator(currentStep: Int, totalSteps: Int = 3) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (step in 1..totalSteps) {
            val isActive = step == currentStep
            val isCompleted = step < currentStep
            val color = when {
                isActive -> MaterialTheme.colorScheme.onSurface
                isCompleted -> MaterialTheme.colorScheme.onSurface
                else -> MaterialTheme.colorScheme.outline
            }
            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(color))
            if (step < totalSteps) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(modifier = Modifier.width(16.dp).height(1.dp).background(
                    if (isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                ))
                Spacer(modifier = Modifier.width(4.dp))
            }
        }
    }
}

/** 结果页底部导航栏：重新起卦 + 分享 */
@Composable
internal fun ResultBottomBar(
    onReset: () -> Unit,
    onShare: () -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onReset,
            modifier = Modifier
                .weight(1f)
                .height(44.dp),
            shape = shapes.entryBg,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = androidx.compose.foundation.BorderStroke(borders.thin, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = "← 重新起卦",
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeCaption
            )
        }

        OutlinedButton(
            onClick = onShare,
            modifier = Modifier
                .weight(1f)
                .height(44.dp),
            shape = shapes.entryBg,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.onSurface,
                contentColor = MaterialTheme.colorScheme.surface
            ),
            border = androidx.compose.foundation.BorderStroke(borders.thin, MaterialTheme.colorScheme.onSurface)
        ) {
            Text(
                text = "分享 →",
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeCaption
            )
        }
    }
}

/** 截取当前 Activity 的屏幕并分享 */
internal fun shareScreenCapture(activity: Activity) {
    val decorView = activity.window.decorView
    val bitmap = Bitmap.createBitmap(decorView.width, decorView.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    decorView.draw(canvas)

    val file = File(activity.cacheDir, "divination_share.png")
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    bitmap.recycle()

    val uri: Uri = FileProvider.getUriForFile(activity, "${activity.packageName}.fileprovider", file)
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    activity.startActivity(Intent.createChooser(shareIntent, "分享卦象"))
}

/**
 * 方法选择卡：选择占卜方式 / 起卦方式时复用。
 * - [icon] 由调用方以 `@Composable` lambda 传入，可以是 `Text`（如"梅"/"☰"）或 `Icon`（ImageVector）。
 * - [verticalPadding] 用于调整卡片的纵向呼吸感（首页 2 卡片用 24dp，梅花 4 卡片用 20dp）。
 */
@Composable
internal fun MethodCard(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    name: String,
    desc: String,
    selected: Boolean,
    onClick: () -> Unit,
    verticalPadding: androidx.compose.ui.unit.Dp = 20.dp
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
    val contentColor = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current

    Surface(
        modifier = modifier.clickable { onClick() },
        shape = shapes.card,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.medium, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = verticalPadding, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            icon()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = name,
                fontSize = 15.sp, // Phase3-Custom: 15sp 非标准字号档位
                fontWeight = typography.weightSemiBold,
                color = contentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = desc,
                fontSize = Dimens.fontSizeCaption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
