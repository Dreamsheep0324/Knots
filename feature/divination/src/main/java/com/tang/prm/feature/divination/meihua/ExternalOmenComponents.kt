package com.tang.prm.feature.divination.meihua

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.engine.divination.data.ExternalOmenData
import com.tang.prm.engine.divination.data.ExternalOmenOption
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SelectedSummary(selections: Map<String, ExternalOmenOption>) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.entryBg,
        color = SignalGreen.copy(alpha = 0.06f),
        border = BorderStroke(borders.hairline, SignalGreen.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "已选 ${selections.size}",
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeCaption,
                fontWeight = typography.weightBold,
                color = SignalGreen
            )
            Spacer(modifier = Modifier.width(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                selections.entries.sortedBy {
                    ExternalOmenData.priority.indexOf(it.key)
                }.forEach { (key, option) ->
                    val categoryLabel = ExternalOmenData.categories.find { it.key == key }?.label ?: ""
                    Surface(
                        shape = shapes.xs,
                        color = SignalGreen.copy(alpha = 0.1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = categoryLabel,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
                                color = SignalGreen.copy(alpha = 0.6f)
                            )
                            Text(
                                text = option.name,
                                fontFamily = FontFamily.Monospace,
                                fontSize = Dimens.fontSizeMicro,
                                fontWeight = typography.weightMedium,
                                color = SignalGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CategoryCard(
    category: ExternalOmenData.OmenCategory,
    selected: ExternalOmenOption?,
    onSelect: (ExternalOmenOption) -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.entryBg,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            borders.hairline,
            if (selected != null) SignalGreen.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = category.label,
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeSubtitle,
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (selected != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(3.dp), // Phase3-Custom: 3dp 非标准圆角档位
                        color = SignalGreen.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = selected.trigramName,
                            fontFamily = FontFamily.Monospace,
                            fontSize = Dimens.fontSizeMicro,
                            fontWeight = typography.weightMedium,
                            color = SignalGreen,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (selected == null) {
                    Text(
                        text = "未选",
                        fontFamily = FontFamily.Monospace,
                        fontSize = Dimens.fontSizeMicro,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val columns = 4
            category.options.chunked(columns).forEachIndexed { rowIndex, rowItems ->
                if (rowIndex > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowItems.forEach { option ->
                        val isSelected = selected?.name == option.name
                        OptionChip(
                            option = option,
                            isSelected = isSelected,
                            onClick = { onSelect(option) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
internal fun OptionChip(
    option: ExternalOmenOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp)) // Phase3-Custom: 6dp 非标准圆角档位
            .clickable { onClick() },
        shape = RoundedCornerShape(6.dp), // Phase3-Custom: 6dp 非标准圆角档位
        color = if (isSelected) SignalGreen.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
        border = BorderStroke(
            borders.thin,
            if (isSelected) SignalGreen.copy(alpha = 0.4f) else Color.Transparent
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = option.name,
                fontFamily = FontFamily.Monospace,
                fontSize = Dimens.fontSizeCaption,
                fontWeight = if (isSelected) typography.weightBold else typography.weightRegular,
                color = if (isSelected) SignalGreen else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = option.displayName,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp, // Phase3-Custom: 8sp 非标准字号档位
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (isSelected) SignalGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
internal fun CountSection(
    count: String,
    onCountChange: (String) -> Unit
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.entryBg,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.hairline, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "数量",
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeSubtitle,
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "用于定动爻",
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeMicro,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            OutlinedTextField(
                value = count,
                onValueChange = onCountChange,
                placeholder = {
                    Text(
                        text = "正整数",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp // Phase3-Custom: 13sp 非标准字号档位
                    )
                },
                modifier = Modifier.width(96.dp),
                shape = shapes.sm,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = Dimens.fontSizeBody,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SignalGreen.copy(alpha = 0.5f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                )
            )
        }
    }
}
