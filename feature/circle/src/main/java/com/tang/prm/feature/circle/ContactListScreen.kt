@file:OptIn(ExperimentalMaterial3Api::class)

package com.tang.prm.feature.circle

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tang.prm.ui.animation.primitives.staggeredAppear
import com.tang.prm.ui.components.EmptyState
import com.tang.prm.feature.circle.card.FullscreenCardOverlay
import com.tang.prm.feature.circle.card.TerminalDossier
import com.tang.prm.ui.navigation.ContactDetailRoute
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.ui.theme.*
import com.tang.prm.ui.theme.tokens.LocalTypographyToken

@Composable
fun ContactListScreen(
    navController: NavController,
    viewModel: ContactListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            ContactListTopBar(
                isSearchActive = searchState.isActive,
                onBack = { navController.popBackStack() },
                onToggleSearch = viewModel::toggleSearch,
                onCreate = viewModel::showCreateDialog
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        ContactListContent(
            padding = padding,
            uiState = uiState,
            isSearchActive = searchState.isActive,
            searchQuery = searchState.query,
            callbacks = ContactListCallbacks(
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onExpandCircle = viewModel::toggleCircleExpand,
                onSelectMember = viewModel::selectMember,
                onAddMember = viewModel::showAddMemberDialog,
                onEditCircle = viewModel::showEditDialog,
                onDeleteCircle = viewModel::showDeleteConfirm,
                onCreate = viewModel::showCreateDialog
            )
        )
    }

    ContactListDialogs(uiState.dialog, viewModel)

    ContactListFullscreenCard(uiState, viewModel, navController)
}

internal data class ContactListCallbacks(
    val onSearchQueryChange: (String) -> Unit,
    val onExpandCircle: (Long) -> Unit,
    val onSelectMember: (Long, Long?) -> Unit,
    val onAddMember: (Long) -> Unit,
    val onEditCircle: (com.tang.prm.domain.model.Circle) -> Unit,
    val onDeleteCircle: (Long) -> Unit,
    val onCreate: () -> Unit
)

@Composable
private fun ContactListTopBar(
    isSearchActive: Boolean,
    onBack: () -> Unit,
    onToggleSearch: () -> Unit,
    onCreate: () -> Unit
) {
    val typography = LocalTypographyToken.current
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SignalPurple)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    AppStrings.Circle.Screen.TITLE,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = typography.weightBold,
                    fontSize = 20.sp, // Phase3-Custom: 硬编码字号（= typography.h3 档位值，语义未收编）
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = AppStrings.Circle.Screen.BACK,
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        actions = {
            IconButton(onClick = onToggleSearch) {
                Icon(
                    if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = AppStrings.Circle.Screen.SEARCH,
                    tint = TerminalTextDim
                )
            }
            IconButton(onClick = onCreate) {
                Icon(Icons.Default.Add, contentDescription = AppStrings.Circle.Screen.CREATE, tint = SignalPurple)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
}

@Composable
private fun ContactListContent(
    padding: PaddingValues,
    uiState: ContactListUiState,
    isSearchActive: Boolean,
    searchQuery: String,
    callbacks: ContactListCallbacks
) {
    val appearKey = remember { Any() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        TerminalGridBackground()

        Column(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(visible = isSearchActive) {
                TerminalSearchBar(
                    query = searchQuery,
                    onQueryChange = callbacks.onSearchQueryChange
                )
            }

            if (uiState.data.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    TerminalLoading()
                }
            } else if (uiState.data.circles.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Group,
                    title = AppStrings.Circle.Screen.EMPTY_TITLE,
                    actionLabel = AppStrings.Circle.Screen.EMPTY_ACTION,
                    onAction = callbacks.onCreate
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TerminalStatsPanel(
                            circles = uiState.data.circles,
                            contacts = uiState.data.contacts
                        )
                    }

                    itemsIndexed(
                        items = uiState.data.sortedCircles,
                        key = { _, hologramCircle -> hologramCircle.circle.id }
                    ) { index, hologramCircle ->
                        TerminalDossier(
                            hologramCircle = hologramCircle,
                            isExpanded = uiState.expandedCircleId == hologramCircle.circle.id,
                            onExpand = { callbacks.onExpandCircle(hologramCircle.circle.id) },
                            onSelectMember = { contactId ->
                                callbacks.onSelectMember(hologramCircle.circle.id, contactId)
                            },
                            onAddMember = { callbacks.onAddMember(hologramCircle.circle.id) },
                            onEditCircle = { callbacks.onEditCircle(hologramCircle.circle) },
                            onDeleteCircle = { callbacks.onDeleteCircle(hologramCircle.circle.id) },
                            modifier = Modifier.staggeredAppear(index = minOf(index, 15), triggerKey = appearKey)
                        )
                    }
                    item { Spacer(Modifier.height(96.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ContactListDialogs(
    dialogState: ContactListDialogState,
    viewModel: ContactListViewModel
) {
    if (dialogState.showCreate) {
        TerminalCreateDialog(
            onDismiss = { viewModel.hideCreateDialog() },
            onCreate = { name, desc, color, waveform -> viewModel.createCircle(name, desc, color, waveform) }
        )
    }

    dialogState.showEdit?.let { circle ->
        TerminalEditDialog(
            circle = circle,
            onDismiss = { viewModel.hideEditDialog() },
            onSave = { name, desc, color, waveform -> viewModel.updateCircle(circle, name, desc, color, waveform) }
        )
    }

    dialogState.showAddMember?.let { state ->
        TerminalAddMemberDialog(
            availableContacts = state.availableContacts,
            onDismiss = { viewModel.hideAddMemberDialog() },
            onAdd = { contactId -> viewModel.addMemberToCircle(state.circleId, contactId) }
        )
    }

    dialogState.showDeleteConfirm?.let { circleId ->
        TerminalDeleteDialog(
            onDismiss = { viewModel.hideDeleteConfirm() },
            onConfirm = { viewModel.deleteCircle(circleId) }
        )
    }
}

@Composable
private fun ContactListFullscreenCard(
    uiState: ContactListUiState,
    viewModel: ContactListViewModel,
    navController: NavController
) {
    val selectedCircleId = uiState.selectedCircleId
    val selectedContactId = uiState.selectedContactId
    val selectedHologram = selectedCircleId?.let { id ->
        uiState.data.circles.find { it.circle.id == id }
    }
    val selectedMember = selectedHologram?.members?.find { it.id == selectedContactId }
    val selectedWaveform = selectedHologram?.circle?.waveform ?: "sine"

    if (selectedHologram != null && selectedMember != null) {
        val circleId = selectedHologram.circle.id
        FullscreenCardOverlay(
            contact = selectedMember,
            waveformType = selectedWaveform,
            isFlipped = uiState.flippedCardId == selectedMember.id,
            onFlip = { viewModel.toggleCardFlip(selectedMember.id) },
            onClose = { viewModel.selectMember(circleId, null) },
            onRemove = {
                viewModel.removeMemberFromCircle(circleId, selectedMember.id)
                viewModel.selectMember(circleId, null)
            },
            onContactClick = {
                navController.navigate(ContactDetailRoute(selectedMember.id))
            }
        )
    }
}
