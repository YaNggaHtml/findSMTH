package com.findsmth.domain.model

data class FeedDiscovery(
    val id: String,
    val userName: String,
    val userHandle: String,
    val card: CollectibleCard,
    val discoveredAt: Long
)
