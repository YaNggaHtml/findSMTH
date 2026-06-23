package com.findsmth.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.findsmth.data.repository.FeedRepository
import com.findsmth.domain.model.FeedDiscovery
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.viewModelScope

class FeedViewModel(
    feedRepository: FeedRepository
) : ViewModel() {

    val discoveries: StateFlow<List<FeedDiscovery>> = feedRepository.getDiscoveries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

class FeedViewModelFactory(
    private val feedRepository: FeedRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FeedViewModel::class.java)) {
            return FeedViewModel(feedRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
