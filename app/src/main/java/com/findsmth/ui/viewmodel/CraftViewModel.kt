package com.findsmth.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.findsmth.data.repository.CardRepository
import com.findsmth.data.repository.CraftError
import com.findsmth.data.repository.CraftException
import com.findsmth.data.repository.CraftRepository
import com.findsmth.data.repository.CraftResult
import com.findsmth.data.repository.SettingsRepository
import com.findsmth.domain.craft.CraftEngine
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CraftUiState(
    val selectedCardIds: Set<Long> = emptySet(),
    val filterRarity: Rarity? = null,
    val isCrafting: Boolean = false,
    val lastResult: CraftResult? = null,
    val error: CraftError? = null
)

class CraftViewModel(
    cardRepository: CardRepository,
    private val craftRepository: CraftRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val playerCards: StateFlow<List<CollectibleCard>> = cardRepository.getAllCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(CraftUiState())
    val uiState: StateFlow<CraftUiState> = _uiState.asStateFlow()

    fun setRarityFilter(rarity: Rarity?) {
        _uiState.update { it.copy(filterRarity = rarity, selectedCardIds = emptySet(), error = null) }
    }

    fun toggleCard(card: CollectibleCard) {
        if (CraftEngine.nextRarity(card.rarity) == null) return

        _uiState.update { state ->
            val selected = state.selectedCardIds.toMutableSet()
            when {
                card.id in selected -> selected.remove(card.id)
                selected.size < 3 -> {
                    if (selected.isNotEmpty()) {
                        val first = playerCards.value.find { it.id == selected.first() }
                        if (first != null && first.rarity != card.rarity) {
                            return@update state.copy(error = CraftError.InvalidSelection)
                        }
                    }
                    selected.add(card.id)
                }
                else -> return@update state
            }
            state.copy(selectedCardIds = selected, error = null)
        }
    }

    fun craft(onSuccess: (Long) -> Unit) {
        val ids = _uiState.value.selectedCardIds.toList()
        if (ids.size != 3) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCrafting = true, error = null) }
            val locale = settingsRepository.language.first()
            craftRepository.craft(ids, locale)
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            isCrafting = false,
                            lastResult = result,
                            selectedCardIds = emptySet()
                        )
                    }
                    onSuccess(result.newCardId)
                }
                .onFailure { e ->
                    val error = (e as? CraftException)?.error ?: CraftError.Failed
                    _uiState.update { it.copy(isCrafting = false, error = error) }
                }
        }
    }

    fun clearResult() {
        _uiState.update { it.copy(lastResult = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

class CraftViewModelFactory(
    private val cardRepository: CardRepository,
    private val craftRepository: CraftRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CraftViewModel::class.java)) {
            return CraftViewModel(cardRepository, craftRepository, settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
