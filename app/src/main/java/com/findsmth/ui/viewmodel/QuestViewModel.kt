package com.findsmth.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.findsmth.data.repository.QuestRepository
import com.findsmth.data.repository.SettingsRepository
import com.findsmth.domain.model.Quest
import com.findsmth.domain.model.QuestStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuestUiState(
    val quests: List<Quest> = emptyList(),
    val activeCount: Int = 0,
    val completedCount: Int = 0
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class QuestViewModel(
    private val questRepository: QuestRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            questRepository.ensureInitialized()
        }
    }

    val uiState: StateFlow<QuestUiState> = settingsRepository.language
        .flatMapLatest { locale -> questRepository.observeQuests(locale) }
        .map { quests ->
            QuestUiState(
                quests = quests,
                activeCount = quests.count { it.status == QuestStatus.ACTIVE },
                completedCount = quests.count { it.status == QuestStatus.COMPLETED }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuestUiState())
}

class QuestViewModelFactory(
    private val questRepository: QuestRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuestViewModel::class.java)) {
            return QuestViewModel(questRepository, settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
