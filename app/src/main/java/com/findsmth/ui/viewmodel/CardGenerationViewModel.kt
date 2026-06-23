package com.findsmth.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.findsmth.data.ai.AiEngine
import com.findsmth.data.ai.CardGenerationException
import com.findsmth.data.ai.OnDeviceAiService
import com.findsmth.data.repository.CardRepository
import com.findsmth.data.repository.QuestRepository
import com.findsmth.data.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

data class CardGenerationState(
    val isLoading: Boolean = false,
    val statusMessage: String? = null,
    val savedCardId: Long? = null,
    val error: String? = null,
    val duplicateCardName: String? = null,
    val completedQuestTitle: String? = null
)

class CardGenerationViewModel(
    private val cardRepository: CardRepository,
    private val settingsRepository: SettingsRepository,
    private val questRepository: QuestRepository,
    private val onDeviceAiService: OnDeviceAiService
) : ViewModel() {

    private val _state = MutableStateFlow(CardGenerationState())
    val state: StateFlow<CardGenerationState> = _state.asStateFlow()
    private var generationJob: Job? = null

    fun generateCard(photoPath: String) {
        generationJob?.cancel()
        generationJob = viewModelScope.launch(Dispatchers.IO) {
            _state.value = CardGenerationState(isLoading = true, statusMessage = "SCANNING")

            try {
                withTimeout(180_000) {
                    val locale = settingsRepository.language.first()
                    val apiKey = settingsRepository.apiKey.first()
                    val useCloudAi = settingsRepository.useCloudAi.first()

                    val onStatus: suspend (String) -> Unit = { status ->
                        withContext(Dispatchers.Main) {
                            _state.value = _state.value.copy(statusMessage = status)
                        }
                    }

                    val (labels, card, engine) = onDeviceAiService.scanAndGenerateCard(
                        photoPath = photoPath,
                        locale = locale,
                        apiKey = apiKey,
                        useCloudAi = useCloudAi,
                        onStatus = onStatus
                    )

                    val existingCards = cardRepository.getAllCards().first()
                    if (existingCards.isNotEmpty()) {
                        val duplicateCheck = onDeviceAiService.checkDuplicate(
                            labels = labels,
                            newCard = card,
                            existingCards = existingCards,
                            locale = locale,
                            apiKey = apiKey,
                            photoPath = photoPath,
                            usedCloud = engine == AiEngine.CLOUD_GEMINI,
                            useCloudAi = useCloudAi,
                            onStatus = onStatus
                        )
                        if (duplicateCheck.isDuplicate) {
                            val matched = duplicateCheck.matchedName ?: card.name
                            throw CardGenerationException("DUPLICATE_CARD", matched)
                        }
                    }

                    val id = cardRepository.saveCard(card)
                    val questCompletion = questRepository.onCardSaved(
                        labels = labels,
                        cardId = id,
                        cardName = card.name,
                        locale = locale
                    )
                    _state.value = CardGenerationState(
                        isLoading = false,
                        savedCardId = id,
                        completedQuestTitle = questCompletion?.title
                    )
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) return@launch
                val duplicateName = (e as? CardGenerationException)
                    ?.takeIf { it.code == "DUPLICATE_CARD" }
                    ?.message
                _state.value = CardGenerationState(
                    isLoading = false,
                    error = when (e) {
                        is TimeoutCancellationException -> "TIMEOUT"
                        is CardGenerationException -> e.code
                        else -> "GENERIC"
                    },
                    duplicateCardName = duplicateName
                )
            }
        }
    }
}

class CardGenerationViewModelFactory(
    private val cardRepository: CardRepository,
    private val settingsRepository: SettingsRepository,
    private val questRepository: QuestRepository,
    private val onDeviceAiService: OnDeviceAiService
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CardGenerationViewModel::class.java)) {
            return CardGenerationViewModel(
                cardRepository,
                settingsRepository,
                questRepository,
                onDeviceAiService
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
