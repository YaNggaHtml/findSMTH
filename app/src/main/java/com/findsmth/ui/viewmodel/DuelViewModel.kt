package com.findsmth.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.findsmth.data.repository.CardRepository
import com.findsmth.data.repository.DuelRepository
import com.findsmth.data.repository.SettingsRepository
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.DuelMatchResult
import com.findsmth.domain.model.DuelOpponent
import com.findsmth.domain.model.DuelPhase
import com.findsmth.domain.duel.DuelEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DuelUiState(
    val phase: DuelPhase = DuelPhase.LOBBY,
    val playerCards: List<CollectibleCard> = emptyList(),
    val selectedCardIds: Set<Long> = emptySet(),
    val opponent: DuelOpponent? = null,
    val isSearchingOpponent: Boolean = false,
    val currentRoundIndex: Int = 0,
    val revealRound: Boolean = false,
    val matchResult: DuelMatchResult? = null,
    val error: String? = null
)

class DuelViewModel(
    cardRepository: CardRepository,
    private val duelRepository: DuelRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val playerCards: StateFlow<List<CollectibleCard>> = cardRepository.getAllCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(DuelUiState())
    val uiState: StateFlow<DuelUiState> = _uiState.asStateFlow()

    fun startSelecting() {
        _uiState.update {
            it.copy(
                phase = DuelPhase.SELECTING,
                selectedCardIds = emptySet(),
                opponent = null,
                matchResult = null,
                currentRoundIndex = 0,
                revealRound = false,
                error = null
            )
        }
    }

    fun toggleCardSelection(cardId: Long) {
        _uiState.update { state ->
            val selected = state.selectedCardIds.toMutableSet()
            when {
                cardId in selected -> selected.remove(cardId)
                selected.size < 3 -> selected.add(cardId)
                else -> return@update state
            }
            state.copy(selectedCardIds = selected)
        }
    }

    fun confirmSelection() {
        val state = _uiState.value
        if (state.selectedCardIds.size != 3) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSearchingOpponent = true, error = null) }
            try {
                val opponent = duelRepository.findRandomOpponent()
                val deck = playerCards.value.filter { it.id in state.selectedCardIds }
                if (deck.size != 3) {
                    _uiState.update {
                        it.copy(isSearchingOpponent = false, error = "NOT_ENOUGH_CARDS")
                    }
                    return@launch
                }
                val locale = settingsRepository.language.first()
                val result = DuelEngine.resolveMatch(deck, opponent, locale)
                _uiState.update {
                    it.copy(
                        phase = DuelPhase.BATTLING,
                        opponent = opponent,
                        isSearchingOpponent = false,
                        matchResult = result,
                        currentRoundIndex = 0,
                        revealRound = false
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isSearchingOpponent = false, error = "DUEL_ERROR")
                }
            }
        }
    }

    fun revealCurrentRound() {
        _uiState.update { it.copy(revealRound = true) }
    }

    fun nextRound() {
        val state = _uiState.value
        val result = state.matchResult ?: return
        val nextIndex = state.currentRoundIndex + 1
        if (nextIndex >= result.rounds.size) {
            _uiState.update { it.copy(phase = DuelPhase.FINISHED, revealRound = true) }
        } else {
            _uiState.update {
                it.copy(currentRoundIndex = nextIndex, revealRound = false)
            }
        }
    }

    fun resetToLobby() {
        _uiState.value = DuelUiState(phase = DuelPhase.LOBBY)
    }
}

class DuelViewModelFactory(
    private val cardRepository: CardRepository,
    private val duelRepository: DuelRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DuelViewModel::class.java)) {
            return DuelViewModel(cardRepository, duelRepository, settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
