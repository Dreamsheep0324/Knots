package com.tang.prm.feature.subscription.subscription

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.SubscriptionCycle
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.ui.components.AppCard
import com.tang.prm.ui.components.AppDatePicker
import com.tang.prm.ui.components.DiscardEditDialog
import com.tang.prm.ui.components.FormSectionLabel
import com.tang.prm.ui.components.FormScreenScaffold
import com.tang.prm.ui.components.TagSelector
import com.tang.prm.ui.components.TagSelectorCallbacks
import com.tang.prm.ui.components.TagSelectorConfig
import com.tang.prm.ui.components.TagSelectorMode
import com.tang.prm.ui.theme.SceneOrange
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalPurple
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.TextSlate
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddSubscriptionScreen(
    subscriptionId: Long,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddSubscriptionViewModel = hiltViewModel()
) {
    val shapes = LocalShapeToken.current
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showExitDialog by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(subscriptionId) {
        if (subscriptionId > 0) viewModel.initForEdit(subscriptionId)
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    BackHandler(enabled = uiState.hasUnsavedChanges) { showExitDialog = true }

    if (showExitDialog) {
        DiscardEditDialog(
            onDiscard = { showExitDialog = false; onBack() },
            onDismiss = { showExitDialog = false }
        )
    }

    if (showStartDatePicker) {
        AppDatePicker(
            show = true,
            onDismiss = { showStartDatePicker = false },
            onDateSelected = { viewModel.updateStartDate(it); showStartDatePicker = false },
            initialDate = uiState.startDate
        )
    }

    FormScreenScaffold(
        title = if (uiState.isEdit) AppStrings.Subscription.Form.EDIT_TITLE else AppStrings.Subscription.Form.ADD_TITLE,
        onSaveClick = { viewModel.saveSubscription() },
        saveEnabled = uiState.name.isNotBlank() && uiState.price.isNotBlank(),
        onBackClick = { if (uiState.hasUnsavedChanges) showExitDialog = true else onBack() }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.surface),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 名称
            item {
                SubscriptionFormSection(
                    icon = Icons.Default.CreditCard,
                    iconColor = SignalSky,
                    title = AppStrings.Subscription.Form.NAME_LABEL
                ) {
                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = viewModel::updateName,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                AppStrings.Subscription.Form.NAME_PLACEHOLDER,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
                            )
                        },
                        singleLine = true,
                        shape = shapes.md,
                        colors = textFieldColors()
                    )
                }
            }

            // 分类
            item {
                SubscriptionFormSection(
                    icon = Icons.Default.Style,
                    iconColor = SignalPurple,
                    title = AppStrings.Subscription.Form.CATEGORY_LABEL
                ) {
                    TagSelector(
                        config = TagSelectorConfig(
                            mode = TagSelectorMode.SINGLE,
                            showHeader = false,
                            showIconPicker = false,
                            emptyText = AppStrings.Subscription.Form.CATEGORY_EMPTY
                        ),
                        availableItems = uiState.categoryOptions,
                        selectedItems = listOfNotNull(uiState.category),
                        callbacks = TagSelectorCallbacks(
                            onSelectionChange = { viewModel.updateCategory(it.firstOrNull()) },
                            onAddItem = { name, color, icon -> viewModel.addCustomType(name, color, icon) },
                            onDeleteItem = { viewModel.deleteCustomType(it) }
                        )
                    )
                }
            }

            // 价格与周期
            item {
                SubscriptionFormSection(
                    icon = Icons.Default.Payments,
                    iconColor = SignalGreen,
                    title = AppStrings.Subscription.Form.PRICE_SECTION
                ) {
                    // 价格输入
                    OutlinedTextField(
                        value = uiState.price,
                        onValueChange = viewModel::updatePrice,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                AppStrings.Subscription.Form.PRICE_PLACEHOLDER,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        leadingIcon = {
                            Text(
                                formatCurrencySymbol(uiState.currency),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = typography.weightBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        },
                        shape = shapes.md,
                        colors = textFieldColors()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    // 周期选择
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubscriptionCycle.entries.forEach { cycle ->
                            FilterChip(
                                selected = uiState.cycle == cycle,
                                onClick = { viewModel.updateCycle(cycle) },
                                label = { Text(cycle.displayName) }
                            )
                        }
                    }
                }
            }

            // 日期
            item {
                SubscriptionFormSection(
                    icon = Icons.Default.CalendarToday,
                    iconColor = SceneOrange,
                    title = AppStrings.Subscription.Form.DATE_SECTION
                ) {
                    // 开始日期 - 可点击选择
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shapes.md)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .clickable { showStartDatePicker = true }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(AppStrings.Subscription.Form.START_DATE_LABEL, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(formatTimestamp(uiState.startDate), style = MaterialTheme.typography.bodyMedium, fontWeight = typography.weightMedium)
                        }
                        Text(AppStrings.Subscription.Form.PICK_HINT, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    // 下次扣费 - 自动计算，只读展示
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(AppStrings.Subscription.Form.NEXT_BILLING_LABEL, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(formatTimestamp(uiState.nextBillingDate), style = MaterialTheme.typography.bodyMedium, fontWeight = typography.weightMedium)
                        }
                        Text(AppStrings.Subscription.Form.AUTO_CALCULATED, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                    }
                }
            }

            // 备注
            item {
                SubscriptionFormSection(
                    icon = Icons.Default.EditNote,
                    iconColor = TextSlate,
                    title = AppStrings.Subscription.Form.NOTES_LABEL
                ) {
                    OutlinedTextField(
                        value = uiState.notes,
                        onValueChange = viewModel::updateNotes,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                        placeholder = { Text(AppStrings.Subscription.Form.NOTES_PLACEHOLDER, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaHalf)) },
                        maxLines = 5,
                        shape = shapes.md,
                        colors = textFieldColors()
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun SubscriptionFormSection(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    content: @Composable () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            FormSectionLabel(icon = icon, label = title, color = iconColor)
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun textFieldColors(): androidx.compose.material3.TextFieldColors {
    val motion = LocalMotionToken.current
    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = motion.alphaVisible),
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = motion.alphaHalf),
        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    )
}

private fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0L) return "—"
    return DateUtils.formatYearMonthDayChineseFull(timestamp)
}
