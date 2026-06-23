package com.findsmth.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.findsmth.data.repository.CardRepository
import com.findsmth.data.repository.SettingsRepository
import com.findsmth.data.repository.TradeError
import com.findsmth.data.repository.TradeException
import com.findsmth.data.repository.TradeRepository
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.TradeOffer
import com.findsmth.domain.model.TradePhase
import com.findsmth.domain.model.TradeResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TradeUiState(
    val phase: TradePhase = TradePhase.BROWSE,
    val offers: List<TradeOffer> = emptyList(),
    val isLoadingOffers: Boolean = false,
    val selectedOffer: TradeOffer? = null,
    val selectedCardId: Long? = null,
    val isTrading: Boolean = false,
    val lastResult: TradeResult? = null,
    val error: TradeError? = null
)

class TradeViewModel(
    cardRepository: CardRepository,
    private val tradeRepository: TradeRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val playerCards: StateFlow<List<CollectibleCard>> = cardRepository.getAllCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(TradeUiState())
    val uiState: StateFlow<TradeUiState> = _uiState.asStateFlow()

    init {
        loadOffers()
    }

    fun loadOffers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingOffers = true, error = null) }
            val offers = tradeRepository.getOffers()
            _uiState.update { it.copy(offers = offers, isLoadingOffers = false) }
        }
    }

    fun selectOffer(offer: TradeOffer) {
        _uiState.update {
            it.copy(
                phase = TradePhase.SELECT,
                selectedOffer = offer,
                selectedCardId = null,
                error = null
            )
        }
    }

    fun selectPlayerCard(cardId: Long) {
        _uiState.update { it.copy(selectedCardId = cardId, error = null) }
    }

    fun backToBrowse() {
        _uiState.update {
            it.copy(
                phase = TradePhase.BROWSE,
                selectedOffer = null,
                selectedCardId = null,
                error = null
            )
        }
    }

    fun confirmTrade(onSuccess: (Long) -> Unit) {
        val state = _uiState.value
        val offer = state.selectedOffer ?: return
        val cardId = state.selectedCardId ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isTrading = true, error = null) }
            val locale = settingsRepository.language.first()
            tradeRepository.executeTrade(offer.id, cardId, locale)
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            isTrading = false,
                            phase = TradePhase.SUCCESS,
                            lastResult = result,
                            selectedOffer = null,
                            selectedCardId = null
                        )
                    }
                    loadOffers()
                    onSuccess(result.newCardId)
                }
                .onFailure { e ->
                    val error = (e as? TradeException)?.error ?: TradeError.Failed
                    _uiState.update { it.copy(isTrading = false, error = error) }
                }
        }
    }

    fun resetAfterSuccess() {
        _uiState.update {
            it.copy(phase = TradePhase.BROWSE, lastResult = null)
        }
    }
}

class TradeViewModelFactory(
    private val cardRepository: CardRepository,
    private val tradeRepository: TradeRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TradeViewModel::class.java)) {
            return TradeViewModel(cardRepository, tradeRepository, settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
