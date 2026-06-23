package com.findsmth.data.repository

import com.findsmth.data.remote.FindSMTHApiClient
import com.findsmth.data.remote.toFeedDiscovery
import com.findsmth.domain.model.FeedDiscovery
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ApiFeedRepository(
    private val apiClient: FindSMTHApiClient,
    private val fallback: DemoFeedRepository
) : FeedRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _discoveries = MutableStateFlow<List<FeedDiscovery>>(emptyList())
    private var loaded = false

    init {
        scope.launch { refresh() }
    }

    override fun getDiscoveries(): Flow<List<FeedDiscovery>> = _discoveries.asStateFlow()

    override suspend fun getDiscoveryById(id: String): FeedDiscovery? =
        _discoveries.value.find { it.id == id } ?: fallback.getDiscoveryById(id)

    suspend fun refresh() {
        if (loaded) return
        loaded = true
        try {
            val response = apiClient.api.feed(limit = 30)
            val items = response.items.map { it.toFeedDiscovery() }
            if (items.isNotEmpty()) {
                _discoveries.value = items
            } else {
                _discoveries.value = fallback.getDiscoveries().first()
            }
        } catch (_: Exception) {
            _discoveries.value = fallback.getDiscoveries().first()
        }
    }
}
