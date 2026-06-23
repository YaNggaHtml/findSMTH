package com.findsmth.data.repository

import com.findsmth.domain.model.FeedDiscovery
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    fun getDiscoveries(): Flow<List<FeedDiscovery>>
    suspend fun getDiscoveryById(id: String): FeedDiscovery?
}
