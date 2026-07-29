package com.tang.prm.feature.gifts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tang.prm.domain.model.AppStrings
import com.tang.prm.domain.model.Gift
import com.tang.prm.domain.model.GiftType
import com.tang.prm.domain.model.SourceTypes
import com.tang.prm.domain.repository.GiftRepository
import com.tang.prm.domain.usecase.FavoriteToggleUseCase
import com.tang.prm.domain.usecase.GiftRecord
import com.tang.prm.domain.usecase.ObserveGiftListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GiftsDataState(
    val allGifts: List<GiftRecord> = emptyList(),
    val displayList: List<GiftRecord> = emptyList(),
    val selectedContactId: Long? = null,
    val selectedGiftType: GiftType? = null,
    val availableContacts: List<com.tang.prm.domain.model.Contact> = emptyList(),
    val isLoading: Boolean = false,
    val favoriteGiftIds: Set<Long> = emptySet()
)

data class GiftsDialogState(
    val photoSaveErrorCount: Int = 0
)

data class GiftsUiState(
    val data: GiftsDataState = GiftsDataState(),
    val dialog: GiftsDialogState = GiftsDialogState()
)

@HiltViewModel
class GiftsViewModel @Inject constructor(
    private val giftRepository: GiftRepository,
    private val favoriteToggleUseCase: FavoriteToggleUseCase,
    private val observeGiftListUseCase: ObserveGiftListUseCase
) : ViewModel() {

    private val _selectedContactId = MutableStateFlow<Long?>(null)
    private val _selectedGiftType = MutableStateFlow<GiftType?>(null)
    private val _dialogState = MutableStateFlow(GiftsDialogState())

    val uiState: StateFlow<GiftsUiState> = combine(
        observeGiftListUseCase(),
        _selectedContactId,
        _selectedGiftType
    ) { aggregate, contactId, giftType ->
        val filtered = aggregate.gifts
            .filter { contactId?.let { id -> id == it.contactId } ?: true }
            .filter { giftType?.let { type -> type == it.giftType } ?: true }
        GiftsDataState(
            allGifts = aggregate.gifts,
            displayList = filtered,
            selectedContactId = contactId,
            selectedGiftType = giftType,
            availableContacts = aggregate.availableContacts,
            isLoading = false,
            favoriteGiftIds = aggregate.favoriteGiftIds
        )
    }.combine(_dialogState) { data, dialog ->
        GiftsUiState(data = data, dialog = dialog)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GiftsUiState())

    fun updateGiftTypeFilter(type: GiftType?) {
        _selectedGiftType.value = type
    }

    fun filterByContact(contactId: Long?) {
        _selectedContactId.value = contactId
    }

    fun clearContactFilter() {
        _selectedContactId.value = null
    }

    fun addGift(gift: GiftRecord) {
        viewModelScope.launch {
            val result = giftRepository.saveGiftWithPhotos(gift.gift, gift.gift.photos)
            if (result.failedPhotoCount > 0) {
                _dialogState.value = _dialogState.value.copy(photoSaveErrorCount = result.failedPhotoCount)
            }
        }
    }

    fun clearPhotoSaveError() {
        _dialogState.value = _dialogState.value.copy(photoSaveErrorCount = 0)
    }

    fun deleteGift(giftId: Long) {
        viewModelScope.launch {
            giftRepository.deleteGiftById(giftId)
        }
    }

    fun updateGift(gift: GiftRecord) {
        viewModelScope.launch {
            giftRepository.updateGift(gift.gift.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun getGiftFlow(giftId: Long): Flow<Gift?> = giftRepository.getGiftById(giftId)

    fun toggleFavorite(giftId: Long, giftName: String, contactName: String) {
        viewModelScope.launch {
            try {
                favoriteToggleUseCase(
                    type = SourceTypes.GIFT,
                    sourceId = giftId,
                    title = giftName,
                    description = AppStrings.Gift.Favorite.DESCRIPTION_TEMPLATE.format(contactName)
                )
            } catch (e: Exception) {
                // Error handling - favoriteIds will auto-correct from the flow
            }
        }
    }
}
