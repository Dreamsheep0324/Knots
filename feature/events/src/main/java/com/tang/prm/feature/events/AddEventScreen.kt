package com.tang.prm.feature.events

import androidx.activity.compose.BackHandler
import com.tang.prm.ui.components.photo.PhotoPickerConfig
import com.tang.prm.ui.components.photo.rememberPhotoPickerLauncher
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tang.prm.domain.model.EventType
import com.tang.prm.ui.components.ContactPickerConfig
import com.tang.prm.ui.components.ContactPickerDialog
import com.tang.prm.ui.components.AppDatePicker
import com.tang.prm.ui.components.DatePickerLabels
import com.tang.prm.ui.components.FormScreenScaffold
import com.tang.prm.ui.components.SectionCard
import com.tang.prm.ui.components.TagSelector
import com.tang.prm.ui.components.TagSelectorCallbacks
import com.tang.prm.ui.components.TagSelectorConfig
import com.tang.prm.ui.components.TagSelectorMode
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tang.prm.ui.theme.InsightPink
import com.tang.prm.ui.theme.SignalAmber
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.getEmotionIcon
import com.tang.prm.ui.theme.getGenericIcon
import com.tang.prm.ui.theme.getWeatherIcon
import com.tang.prm.ui.theme.tokens.LocalBorderToken
import com.tang.prm.ui.theme.tokens.LocalElevationToken
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import com.tang.prm.domain.util.DateUtils

import java.util.Calendar
import com.tang.prm.ui.components.DiscardEditDialog
import com.tang.prm.ui.theme.DialogDefaults
import com.tang.prm.ui.theme.Dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventScreen(
    contactId: Long? = null, eventId: Long? = null,
    navController: NavController, viewModel: AddEventViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val titleFocusRequester = remember { FocusRequester() }
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { titleFocusRequester.requestFocus() }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val isEditMode = eventId != null && eventId > 0

    val photoPicker = rememberPhotoPickerLauncher(
        config = PhotoPickerConfig(maxCount = 10, prefix = "event")
    ) { result ->
        result.localPaths.forEach { viewModel.addPhoto(it) }
    }

    val hasUnsavedChanges = uiState.data.hasUnsavedChanges
    var showExitDialog by remember { mutableStateOf(false) }
    BackHandler(enabled = hasUnsavedChanges) { showExitDialog = true }

    if (showExitDialog) {
        DiscardEditDialog(onDiscard = { showExitDialog = false; navController.popBackStack() }, onDismiss = { showExitDialog = false })
    }

    LaunchedEffect(eventId) { if (eventId != null && eventId > 0) viewModel.loadEvent(eventId) }
    LaunchedEffect(contactId) { if (!isEditMode) contactId?.let { if (it > 0) viewModel.addParticipantById(it) } }
    LaunchedEffect(uiState.data.isSaved) {
        if (uiState.data.isSaved) {
            navController.popBackStack()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.errorMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (showDatePicker) {
        AppDatePicker(
            show = showDatePicker,
            onDismiss = { showDatePicker = false },
            labels = DatePickerLabels(confirmText = "下一步", dismissText = "取消"),
            onDateSelected = {
                viewModel.updateTime(mergeDateAndTime(it, uiState.data.time))
                showTimePicker = true
            }
        )
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState()
        AlertDialog(onDismissRequest = { showTimePicker = false }, containerColor = DialogDefaults.containerColor,
            confirmButton = { TextButton(onClick = {
                val cal = Calendar.getInstance().apply { timeInMillis = uiState.data.time }
                cal.set(Calendar.HOUR_OF_DAY, timePickerState.hour); cal.set(Calendar.MINUTE, timePickerState.minute)
                viewModel.updateTime(cal.timeInMillis); showTimePicker = false
            }) { Text("确定") } },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("取消") } },
            title = { Text("选择时间") },
            text = { Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { TimePicker(state = timePickerState) } })
    }

    if (uiState.dialog.showContactPicker) {
        ContactPickerDialog(
            contacts = uiState.data.availableContacts,
            onDismiss = { viewModel.hideContactPicker() },
            config = ContactPickerConfig(multiSelect = true),
            onContactSelected = { viewModel.addParticipant(it) },
            selectedContacts = uiState.data.participants
        )
    }

    FormScreenScaffold(
        title = if (isEditMode) "编辑事件" else "新建事件",
        onSaveClick = { viewModel.saveEvent() },
        saveEnabled = uiState.data.title.isNotBlank() && uiState.data.type.isNotBlank(),
        onBackClick = { if (hasUnsavedChanges) showExitDialog = true else navController.popBackStack() },
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHostState = snackbarHostState
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.surface),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            item { EventHeaderCard(uiState.data, viewModel, titleFocusRequester) }

            item { WeatherEmotionSelectorCard(uiState.data, viewModel) }

            item { EventFormSections(uiState.data, viewModel, photoPicker, onShowDatePicker = { showDatePicker = it }) }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun EventHeaderCard(
    uiState: AddEventDataState,
    viewModel: AddEventViewModel,
    titleFocusRequester: FocusRequester
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current
    val typography = LocalTypographyToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.card,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline),
        shadowElevation = elevations.card
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::updateTitle,
                modifier = Modifier.fillMaxWidth().focusRequester(titleFocusRequester),
                placeholder = {
                    Text(
                        text = "记录今天的故事...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = Dimens.fontSizeTitle,
                        fontWeight = typography.weightBold
                    )
                },
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = typography.weightBold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                singleLine = true,
                colors = transparentTextFieldColors()
            )
            Spacer(modifier = Modifier.height(6.dp))
            EventHeaderMetadataRow(uiState)
        }
    }
}

@Composable
private fun EventHeaderMetadataRow(uiState: AddEventDataState) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.CalendarToday,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = DateUtils.formatMonthDayWeekday(uiState.time),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (uiState.weather.isNotBlank()) {
            Spacer(modifier = Modifier.width(10.dp))
            HeaderMetaTag(
                icon = getWeatherIcon(uiState.weather),
                tint = resolveWeatherColor(uiState.weather),
                text = uiState.weather
            )
        }
        if (uiState.emotion.isNotBlank()) {
            Spacer(modifier = Modifier.width(10.dp))
            HeaderMetaTag(
                icon = getEmotionIcon(uiState.emotion),
                tint = resolveEmotionColor(uiState.emotion),
                text = uiState.emotion
            )
        }
    }
}

@Composable
private fun HeaderMetaTag(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    tint: Color,
    text: String
) {
    if (icon != null) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
    }
    Spacer(modifier = Modifier.width(3.dp))
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun WeatherEmotionSelectorCard(
    uiState: AddEventDataState,
    viewModel: AddEventViewModel
) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val elevations = LocalElevationToken.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.card,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline),
        shadowElevation = elevations.card
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            WeatherSelector(
                items = uiState.weathers,
                selectedItem = uiState.weather,
                onSelect = { viewModel.updateWeather(it) }
            )
            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(20.dp))
            EmotionSelector(
                items = uiState.emotions,
                selectedItem = uiState.emotion,
                onSelect = { viewModel.updateEmotion(it) }
            )
        }
    }
}

@Composable
private fun EventFormSections(
    uiState: AddEventDataState,
    viewModel: AddEventViewModel,
    photoPicker: com.tang.prm.ui.components.photo.ManagedPhotoPickerLauncher,
    onShowDatePicker: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EventTypeSection(uiState, viewModel)
        TimeAndLocationSection(uiState, viewModel, onShowDatePicker)
        ParticipantsSection(uiState, viewModel)
        if (uiState.type == EventType.CONVERSATION.name) {
            ConversationSummarySection(uiState, viewModel)
        }
        DescriptionSection(uiState, viewModel)
        PhotosSection(uiState, viewModel, photoPicker)
        RemarksSection(uiState, viewModel)
    }
}

@Composable
private fun EventTypeSection(uiState: AddEventDataState, viewModel: AddEventViewModel) {
    SectionCard(title = "事件类型", icon = Icons.AutoMirrored.Filled.Label, iconTint = SignalPurple) {
        TagSelector(
            config = TagSelectorConfig(
                mode = TagSelectorMode.SINGLE, title = null, showHeader = false, showAddButton = true,
                showIconPicker = true
            ),
            availableItems = uiState.eventTypes, selectedItems = listOf(uiState.type),
            callbacks = TagSelectorCallbacks(
                onSelectionChange = { viewModel.updateType(it.firstOrNull() ?: EventType.MEETUP.name) },
                onAddItem = { name, color, icon -> viewModel.addEventType(name, color, icon) },
                onDeleteItem = { viewModel.deleteEventType(it) },
                iconResolver = { name -> uiState.eventTypes.find { it.name == name }?.icon?.let { getGenericIcon(it) } }
            )
        )
    }
}

@Composable
private fun TimeAndLocationSection(
    uiState: AddEventDataState,
    viewModel: AddEventViewModel,
    onShowDatePicker: (Boolean) -> Unit
) {
    val typography = LocalTypographyToken.current
    SectionCard(title = "时间和地点", icon = Icons.Default.CalendarToday, iconTint = MaterialTheme.colorScheme.primary) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onShowDatePicker(true) }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = DateUtils.formatMonthDayWeekdayTime(uiState.time),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = typography.weightMedium
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
        }
        HorizontalDivider(
            color = MaterialTheme.colorScheme.surfaceVariant,
            thickness = 1.dp,
            modifier = Modifier.padding(vertical = 6.dp)
        )
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = uiState.location,
                onValueChange = viewModel::updateLocation,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "添加地点...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                singleLine = true,
                colors = transparentTextFieldColors()
            )
        }
    }
}

@Composable
private fun ParticipantsSection(uiState: AddEventDataState, viewModel: AddEventViewModel) {
    SectionCard(title = "参与人物", icon = Icons.Default.People, iconTint = SignalGreen) {
        if (uiState.participants.isEmpty()) {
            AddParticipantButton(onClick = { viewModel.showContactPicker() })
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(uiState.participants, key = { it.id }) { contact ->
                    PolaroidContact(contact = contact, onRemove = { viewModel.removeParticipant(contact) })
                }
                item { PolaroidAddButton(onClick = { viewModel.showContactPicker() }) }
            }
        }
    }
}

@Composable
private fun AddParticipantButton(onClick: () -> Unit) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    Surface(
        modifier = Modifier.fillMaxWidth().clip(shapes.entryBg).clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = shapes.entryBg,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf))
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.PersonAdd,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "添加参与人物",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ConversationSummarySection(uiState: AddEventDataState, viewModel: AddEventViewModel) {
    SectionCard(title = "对话摘要", icon = Icons.AutoMirrored.Filled.Chat, iconTint = SignalSky) {
        LinedPaperField(
            value = uiState.conversationSummary,
            onValueChange = viewModel::updateConversationSummary,
            placeholder = "记录本次对话的重要内容...",
            minLines = 3
        )
    }
}

@Composable
private fun DescriptionSection(uiState: AddEventDataState, viewModel: AddEventViewModel) {
    SectionCard(title = "文字描述", icon = Icons.Default.Edit, iconTint = MaterialTheme.colorScheme.primary) {
        LinedPaperField(value = uiState.description, onValueChange = viewModel::updateDescription, placeholder = "描述这次事件...", minLines = 4)
    }
}

@Composable
private fun PhotosSection(
    uiState: AddEventDataState,
    viewModel: AddEventViewModel,
    photoPicker: com.tang.prm.ui.components.photo.ManagedPhotoPickerLauncher
) {
    SectionCard(title = "照片", icon = Icons.Default.AddPhotoAlternate, iconTint = SignalAmber) {
        if (uiState.photos.isEmpty()) {
            AddPhotosButton(onClick = { photoPicker.launch() })
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(uiState.photos, key = { idx, _ -> idx }) { idx, photo ->
                    EditablePolaroidPhoto(
                        photoUri = photo,
                        rotation = if (idx % 2 == 0) -1.5f else 1.5f,
                        onRemove = { viewModel.removePhotoAt(idx) }
                    )
                }
                item { PolaroidPhotoAddButton(onClick = { photoPicker.launch() }) }
            }
        }
    }
}

@Composable
private fun AddPhotosButton(onClick: () -> Unit) {
    val shapes = LocalShapeToken.current
    val borders = LocalBorderToken.current
    val motion = LocalMotionToken.current
    Surface(
        modifier = Modifier.fillMaxWidth().clip(shapes.entryBg).clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = shapes.entryBg,
        border = BorderStroke(borders.thin, MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf))
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AddPhotoAlternate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "添加事件照片",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun RemarksSection(uiState: AddEventDataState, viewModel: AddEventViewModel) {
    SectionCard(title = "个人感悟", icon = Icons.Default.AutoAwesome, iconTint = InsightPink) {
        LinedPaperField(value = uiState.remarks, onValueChange = viewModel::updateRemarks, placeholder = "写下你的感受...", minLines = 3)
    }
}

/**
 * 合并日期和时间：取 [dateMillis] 的年月日 + [timeMillis] 的时分秒，返回合并后的时间戳。
 * 用于日期选择器：用户选中新日期后，保留原有时间的时分。
 */
private fun mergeDateAndTime(dateMillis: Long, timeMillis: Long): Long {
    val timeCal = Calendar.getInstance().apply { timeInMillis = timeMillis }
    return Calendar.getInstance().apply {
        timeInMillis = dateMillis
        set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
        set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
        set(Calendar.SECOND, timeCal.get(Calendar.SECOND))
        set(Calendar.MILLISECOND, timeCal.get(Calendar.MILLISECOND))
    }.timeInMillis
}
