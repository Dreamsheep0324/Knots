package com.tang.prm.feature.remember.anniversary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tang.prm.ui.components.DeleteConfirmDialog
import com.tang.prm.ui.navigation.EditAnniversaryRoute
import com.tang.prm.ui.navigation.ContactDetailRoute
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnniversaryDetailScreen(
    anniversaryId: Long,
    navController: NavController,
    viewModel: AnniversaryDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(anniversaryId) {
        viewModel.loadAnniversary(anniversaryId)
    }

    if (showDeleteDialog) {
        DeleteConfirmDialog(
            title = AppStrings.Remember.Dialog.DELETE_TITLE,
            message = AppStrings.Remember.Dialog.DELETE_MESSAGE,
            onConfirm = {
                viewModel.deleteAnniversary()
                showDeleteDialog = false
                navController.popBackStack()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppStrings.Remember.Detail.BACK)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        uiState.anniversary?.let {
                            navController.navigate(EditAnniversaryRoute(it.id))
                        }
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = AppStrings.Remember.Detail.EDIT)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = AppStrings.Remember.Detail.DELETE, tint = Color.Red)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        AnniversaryDetailBody(
            uiState = uiState,
            showActionsInBody = false,
            onEdit = {
                uiState.anniversary?.let {
                    navController.navigate(EditAnniversaryRoute(it.id))
                }
            },
            onDelete = { showDeleteDialog = true },
            onContactClick = { contactId ->
                navController.navigate(ContactDetailRoute(contactId))
            },
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun AnniversaryDetailBody(
    uiState: AnniversaryDetailUiState,
    showActionsInBody: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onContactClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    uiState.anniversary?.let { anniversary ->
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showActionsInBody) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = AppStrings.Remember.Detail.EDIT,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = AppStrings.Remember.Detail.DELETE,
                                tint = Color.Red
                            )
                        }
                    }
                }
            }

            item {
                AnniversaryHeader(anniversary = anniversary)
            }

            val contactId = anniversary.contactId
            val contactName = anniversary.contactName
            if (contactId != null && contactId > 0 && contactName != null) {
                item {
                    ContactCard(
                        contactName = contactName,
                        contactAvatar = anniversary.contactAvatar,
                        onClick = { onContactClick(contactId) }
                    )
                }
            }

            item {
                DateInfoSection(anniversary = anniversary)
            }

            if (!anniversary.remarks.isNullOrBlank()) {
                item {
                    RemarksSection(remarks = anniversary.remarks ?: "")
                }
            }
        }
    } ?: run {
        if (uiState.isLoading) {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
