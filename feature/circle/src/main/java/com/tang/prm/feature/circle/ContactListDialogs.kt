package com.tang.prm.feature.circle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tang.prm.domain.model.Circle
import com.tang.prm.domain.model.Contact
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.ui.components.ContactAvatar
import com.tang.prm.ui.components.ContactRelationshipBadge
import com.tang.prm.ui.components.BadgeTextStyle
import com.tang.prm.feature.circle.card.TerminalActionButton
import com.tang.prm.domain.constant.CircleConstants
import com.tang.prm.ui.theme.*
import com.tang.prm.ui.theme.Dimens
import com.tang.prm.ui.theme.DialogDefaults
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
internal fun TerminalCircleFormDialog(
    title: String,
    confirmLabel: String,
    initialName: String = "",
    initialDescription: String = "",
    initialWaveform: String = "sine",
    onDismiss: () -> Unit,
    onConfirm: (String, String?, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var description by remember { mutableStateOf(initialDescription) }
    var selectedWaveformIndex by remember {
        mutableStateOf(
            CircleConstants.WaveformTypes.indexOfFirst { it.first == initialWaveform }.coerceAtLeast(0)
        )
    }

    val selectedWaveform = CircleConstants.WaveformTypes[selectedWaveformIndex].first
    val accentColor = MaterialTheme.colorScheme.onSurface
    val typography = LocalTypographyToken.current
    val borders = LocalBorderToken.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(2.dp), // Phase3-Custom: 2dp 非标准圆角档位
            color = DialogDefaults.containerColor,
            border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = typography.weightBold,
                        fontSize = Dimens.fontSizeBody,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(accentColor, CircleShape)
                    )
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(AppStrings.Circle.Dialog.NAME, fontFamily = FontFamily.Monospace, fontSize = Dimens.fontSizeCaption) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(2.dp), // Phase3-Custom: 2dp 非标准圆角档位
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp // Phase3-Custom: 13sp 非标准字号档位
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = {
                        Text(AppStrings.Circle.Dialog.DESCRIPTION, fontFamily = FontFamily.Monospace, fontSize = Dimens.fontSizeCaption)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    shape = RoundedCornerShape(2.dp), // Phase3-Custom: 2dp 非标准圆角档位
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp // Phase3-Custom: 13sp 非标准字号档位
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(Modifier.height(14.dp))
                TerminalWaveformSelector(
                    selectedIndex = selectedWaveformIndex,
                    onSelect = { selectedWaveformIndex = it }
                )

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TerminalActionButton(label = AppStrings.Circle.Dialog.CANCEL, onClick = onDismiss)
                        TerminalActionButton(label = confirmLabel, onClick = {
                            if (name.isNotBlank()) onConfirm(name, description.ifBlank { null }, "#1A1A2E", selectedWaveform)
                        })
                    }
                }
            }
        }
    }
}

@Composable
private fun TerminalWaveformSelector(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    val borders = LocalBorderToken.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            AppStrings.Circle.Dialog.WAVEFORM,
            fontSize = Dimens.fontSizeCaption,
            fontWeight = typography.weightBold,
            color = TerminalTextDim,
            fontFamily = FontFamily.Monospace
        )
        Spacer(Modifier.width(6.dp))
        Text(
            "[${CircleConstants.WaveformTypes[selectedIndex].second}]",
            fontSize = 9.sp, // Phase3-Custom: 9sp 非标准字号档位
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = FontFamily.Monospace
        )
    }
    Spacer(Modifier.height(8.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        items(CircleConstants.WaveformTypes.size, key = { it }) { index ->
            val (waveformKey, waveformLabel) = CircleConstants.WaveformTypes[index]
            val isSelected = index == selectedIndex
            Surface(
                onClick = { onSelect(index) },
                shape = RoundedCornerShape(2.dp), // Phase3-Custom: 2dp 非标准圆角档位
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = motion.alphaFaint)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (isSelected) borders.medium else borders.hairline,
                    color = MaterialTheme.colorScheme.outline
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val waveFillColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                    val waveStrokeColor = MaterialTheme.colorScheme.onSurface
                    val waveStrokeDimColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    Canvas(modifier = Modifier.size(36.dp, 14.dp)) {
                        val w = size.width
                        val h = size.height
                        val cy = h / 2
                        val path = Path()
                        for (x in 0..w.toInt()) {
                            val t = x / w
                            val y = cy + computeWaveform(waveformKey, t, 0f) * (h * 0.38f)
                            if (x == 0) path.moveTo(x.toFloat(), y)
                            else path.lineTo(x.toFloat(), y)
                        }
                        if (isSelected) {
                            drawPath(path, waveFillColor, style = Stroke(width = 4f))
                        }
                        drawPath(path, if (isSelected) waveStrokeColor else waveStrokeDimColor, style = Stroke(width = 1.2f))
                    }
                    Spacer(Modifier.height(1.dp))
                    Text(
                        waveformLabel,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 7.sp, // Phase3-Custom: 7sp 非标准字号档位
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else TerminalTextMuted,
                        fontWeight = if (isSelected) typography.weightBold else typography.weightRegular
                    )
                }
            }
        }
    }
}

@Composable
internal fun TerminalCreateDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String?, String, String) -> Unit
) {
    TerminalCircleFormDialog(
        title = AppStrings.Circle.Dialog.CREATE_TITLE,
        confirmLabel = AppStrings.Circle.Dialog.CREATE,
        onDismiss = onDismiss,
        onConfirm = onCreate
    )
}

@Composable
internal fun TerminalEditDialog(
    circle: Circle,
    onDismiss: () -> Unit,
    onSave: (String, String?, String, String) -> Unit
) {
    TerminalCircleFormDialog(
        title = AppStrings.Circle.Dialog.EDIT_TITLE,
        confirmLabel = AppStrings.Circle.Dialog.SAVE,
        initialName = circle.name,
        initialDescription = circle.description ?: "",
        initialWaveform = circle.waveform,
        onDismiss = onDismiss,
        onConfirm = onSave
    )
}

@Composable
internal fun TerminalAddMemberDialog(
    availableContacts: List<Contact>,
    onDismiss: () -> Unit,
    onAdd: (Long) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = if (search.isBlank()) availableContacts else availableContacts.filter { it.name.contains(search, ignoreCase = true) }

    Dialog(onDismissRequest = onDismiss) {
        val typography = LocalTypographyToken.current
        val borders = LocalBorderToken.current
        Surface(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.75f),
            shape = RoundedCornerShape(2.dp), // Phase3-Custom: 2dp 非标准圆角档位
            color = DialogDefaults.containerColor,
            border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(Dimens.paddingCard)) {
                Text(
                    AppStrings.Circle.Dialog.ADD_MEMBER_TITLE,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = typography.weightBold,
                    fontSize = Dimens.fontSizeBody,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = {
                        Text(
                            AppStrings.Circle.Search.CONTACT_PLACEHOLDER,
                            fontFamily = FontFamily.Monospace,
                            color = TerminalTextMuted
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(2.dp), // Phase3-Custom: 2dp 非标准圆角档位
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TerminalTextDim) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SignalPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                Spacer(Modifier.height(12.dp))
                if (filtered.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(AppStrings.Circle.Dialog.EMPTY, color = TerminalTextMuted, fontFamily = FontFamily.Monospace)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(filtered, key = { it.id }) { contact ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAdd(contact.id) }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            MaterialTheme.colorScheme.surface,
                                            RoundedCornerShape(2.dp) // Phase3-Custom: 2dp 非标准圆角档位
                                        )
                                        .border(
                                            borders.thin,
                                            MaterialTheme.colorScheme.outline,
                                            RoundedCornerShape(2.dp) // Phase3-Custom: 2dp 非标准圆角档位
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ContactAvatar(contact.avatar, contact.name, 32.dp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        contact.name,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = typography.weightMedium,
                                        fontSize = 13.sp, // Phase3-Custom: 13sp 非标准字号档位
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    ContactRelationshipBadge(
                                        relationship = contact.relationship,
                                        color = TerminalTextDim,
                                        style = BadgeTextStyle(fontSize = Dimens.fontSizeMicro)
                                    )
                                }
                                Text(
                                    "[+]",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = Dimens.fontSizeBody,
                                    color = SignalPurple,
                                    fontWeight = typography.weightBold
                                )
                            }
                            TerminalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TerminalDeleteDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        val typography = LocalTypographyToken.current
        val borders = LocalBorderToken.current
        val motion = LocalMotionToken.current
        Surface(
            shape = RoundedCornerShape(2.dp), // Phase3-Custom: 2dp 非标准圆角档位
            color = DialogDefaults.containerColor,
            border = BorderStroke(borders.thin, Error.copy(alpha = motion.alphaVisible))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    AppStrings.Circle.Dialog.DELETE_TITLE,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = typography.weightBold,
                    fontSize = Dimens.fontSizeBody,
                    color = Error
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    AppStrings.Circle.Dialog.DELETE_DESC,
                    fontFamily = FontFamily.Monospace,
                    color = TerminalTextDim,
                    fontSize = Dimens.fontSizeSubtitle
                )
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TerminalActionButton(label = AppStrings.Circle.Dialog.CANCEL, onClick = onDismiss)
                    TerminalActionButton(label = AppStrings.Circle.Dialog.CONFIRM, onClick = onConfirm)
                }
            }
        }
    }
}
