package com.tang.prm.feature.people.contacts

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tang.prm.ui.components.AppDatePicker
import com.tang.prm.ui.components.DiscardEditDialog
import com.tang.prm.ui.components.FormScreenScaffold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddContactScreen(
    navController: NavController,
    onPickAvatar: (() -> Unit)? = null,
    viewModel: AddContactViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }
    var showKnowingDatePicker by remember { mutableStateOf(false) }
    val nameFocusRequester = remember { FocusRequester() }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { nameFocusRequester.requestFocus() }

    var showExitDialog by remember { mutableStateOf(false) }
    BackHandler(enabled = uiState.formStatus.hasUnsavedChanges) { showExitDialog = true }

    LaunchedEffect(uiState.formStatus.isSaved) {
        if (uiState.formStatus.isSaved) {
            navController.popBackStack()
        }
    }

    if (showExitDialog) {
        DiscardEditDialog(onDiscard = { showExitDialog = false; navController.popBackStack() }, onDismiss = { showExitDialog = false })
    }

    if (showDatePicker) {
        AppDatePicker(
            show = showDatePicker,
            onDismiss = { showDatePicker = false },
            onDateSelected = { millis -> viewModel.updateBirthday(millis) }
        )
    }

    if (showKnowingDatePicker) {
        AppDatePicker(
            show = showKnowingDatePicker,
            onDismiss = { showKnowingDatePicker = false },
            onDateSelected = { millis -> viewModel.updateKnowingDate(millis) }
        )
    }

    FormScreenScaffold(
        title = if (uiState.basicInfo.isEditing) "编辑人物" else "新建人物",
        onSaveClick = { viewModel.saveContact() },
        saveEnabled = uiState.basicInfo.name.isNotBlank(),
        onBackClick = { if (uiState.formStatus.hasUnsavedChanges) showExitDialog = true else navController.popBackStack() },
        snackbarHostState = snackbarHostState
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { AddContactProfileHeader(avatar = uiState.basicInfo.avatar, onAvatarClick = { onPickAvatar?.invoke() }) }
            item { BasicInfoSection(uiState, viewModel, nameFocusRequester) }
            item { RelationshipSection(uiState, viewModel) }
            item { PersonRelationSection(uiState, viewModel) }
            item {
                ImportantDatesSection(
                    uiState = uiState,
                    onPickBirthday = { showDatePicker = true },
                    onPickKnowingDate = { showKnowingDatePicker = true }
                )
            }
            item { ContactInfoSection(uiState, viewModel) }
            item { LocationSection(uiState, viewModel) }
            item { PersonalFeaturesSection(uiState, viewModel) }
            item { NotesSection(uiState, viewModel) }
            item { IntimacySection(uiState, viewModel) }
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}
