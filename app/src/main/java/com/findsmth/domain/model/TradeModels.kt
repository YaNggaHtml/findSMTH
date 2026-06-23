package com.findsmth.domain.model

data class TradeOffer(
    val id: String,
    val userName: String,
    val userHandle: String,
    val offeredCard: CollectibleCard
)

data class TradeResult(
    val receivedCard: CollectibleCard,
    val newCardId: Long,
    val partnerName: String,
    val partnerHandle: String,
    val givenCard: CollectibleCard
)

enum class TradePhase {
    BROWSE,
    SELECT,
    SUCCESS
}
