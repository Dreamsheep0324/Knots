@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.divination.detail

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.tang.prm.domain.divination.model.DivinationRecord
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalSpacingToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

/**
 * 占卜记录详情页（Q-8：渲染逻辑与数据提取分离）。
 *
 * 数据准备由 [DivinationRecord.toDetailState] 纯函数完成，本 Composable 仅负责
 * 从 [RecordDetailState] 渲染 TopAppBar + 滚动内容区（Header/Guaci/体用/关系/爻表/Footer）。
 */
@Composable
fun RecordDetailScreen(
    record: DivinationRecord,
    onBack: () -> Unit,
    onDelete: () -> Unit
) {
    val state = remember(record.id) { record.toDetailState() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    if (dragAmount > 50f) onBack()
                }
            }
    ) {
        RecordDetailTopBar(onBack = onBack)
        RecordDetailContent(state = state, onDelete = onDelete)
    }
}

@Composable
private fun RecordDetailContent(
    state: RecordDetailState,
    onDelete: () -> Unit
) {
    val methodColor = if (state.isMeihua) SignalGreen else MaterialTheme.colorScheme.onSurface
    val spacing = LocalSpacingToken.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.lg)
            .verticalScroll(rememberScrollState())
    ) {
        RecordDetailHeader(
            originalName = state.originalName,
            description = state.description,
            isMeihua = state.isMeihua,
            methodLabel = state.methodLabel,
            methodColor = methodColor,
            calculationMethod = state.calculationMethod,
            palaceName = state.palaceName,
            palaceWuxing = state.palaceWuxing,
            changedName = state.changedName,
            interName = state.interName,
            voidBranches = state.voidBranches,
            ganzhiStr = state.ganzhiStr,
            season = state.season,
            tiSeasonState = state.tiSeasonState,
            yongSeasonState = state.yongSeasonState,
            movingYaoName = state.movingYaoName,
            movingYaoDesc = state.movingYaoDesc,
            changingYaos = state.changingYaos,
            dateStr = state.dateStr
        )

        GuaciSection(
            description = state.description,
            guaciMeaning = state.guaciMeaning,
            hexagramMeaning = state.hexagramMeaning,
            isMeihua = state.isMeihua,
            changingYaos = state.changingYaos
        )

        if (state.isMeihua) MeihuaDetailSections(state)
        if (!state.isMeihua) LiuyaoDetailSections(state)

        RecordDetailFooter(aiAnalysis = state.aiAnalysis, onDelete = onDelete)
    }
}

@Composable
private fun MeihuaDetailSections(state: RecordDetailState) {
    if (state.tiGuaName.isNotEmpty()) {
        MeihuaTiYongSection(
            tiGuaName = state.tiGuaName,
            tiGuaElement = state.tiGuaElement,
            tiGuaNature = state.tiGuaNature,
            tiSeasonState = state.tiSeasonState,
            yongGuaName = state.yongGuaName,
            yongGuaElement = state.yongGuaElement,
            yongGuaNature = state.yongGuaNature,
            yongSeasonState = state.yongSeasonState,
            tiYongRelation = state.tiYongRelation,
            interName = state.interName,
            inter1Relation = state.inter1Relation,
            inter2Relation = state.inter2Relation,
            changedName = state.changedName,
            changedRelation = state.changedRelation
        )
    }
    if (state.tiYongRelation.isNotEmpty()) {
        MeihuaRelationsSection(
            tiYongRelation = state.tiYongRelation,
            yongGuaName = state.yongGuaName,
            lowerName = state.lowerName,
            upperName = state.upperName,
            inter1Relation = state.inter1Relation,
            inter2Relation = state.inter2Relation,
            changedName = state.changedName,
            changedRelation = state.changedRelation
        )
    }
}

@Composable
private fun LiuyaoDetailSections(state: RecordDetailState) {
    if (state.yaosDetail.isNotEmpty()) {
        LiuyaoTableSection(yaosDetail = state.yaosDetail)
        LiuyaoYaoDetailSection(
            yaosDetail = state.yaosDetail,
            specialPattern = state.specialPattern,
            specialAdvice = state.specialAdvice,
            isChaotic = state.isChaotic,
            chaoticReason = state.chaoticReason
        )
    }
}

@Composable
private fun RecordDetailTopBar(onBack: () -> Unit) {
    val typography = LocalTypographyToken.current
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = "记录详情",
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeTitle,
                fontWeight = typography.weightMedium
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        actions = { Spacer(modifier = Modifier.width(48.dp)) },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.Transparent
        )
    )
}
