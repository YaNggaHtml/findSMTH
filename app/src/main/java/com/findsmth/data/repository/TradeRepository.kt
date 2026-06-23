package com.findsmth.data.repository

import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.TradeOffer
import com.findsmth.domain.model.TradeResult
import kotlinx.coroutines.flow.first

sealed class TradeError {
    data object NoOffer : TradeError()
    data object CardNotFound : TradeError()
    data object SameCard : TradeError()
    data object Failed : TradeError()
}

class TradeException(val error: TradeError) : Exception()

class TradeRepository(
    private val cardRepository: CardRepository,
    private val feedRepository: FeedRepository
) {

    suspend fun getOffers(): List<TradeOffer> {
        return feedRepository.getDiscoveries().first().map { discovery ->
            TradeOffer(
                id = discovery.id,
                userName = discovery.userName,
                userHandle = discovery.userHandle,
                offeredCard = discovery.card
            )
        }
    }

    suspend fun executeTrade(
        offerId: String,
        playerCardId: Long,
        locale: String
    ): Result<TradeResult> {
        val offers = getOffers()
        val offer = offers.find { it.id == offerId }
            ?: return Result.failure(TradeException(TradeError.NoOffer))

        val givenCard = cardRepository.getCardById(playerCardId)
            ?: return Result.failure(TradeException(TradeError.CardNotFound))

        if (givenCard.name == offer.offeredCard.name &&
            givenCard.photoPath == offer.offeredCard.photoPath
        ) {
            return Result.failure(TradeException(TradeError.SameCard))
        }

        val receivedNote = if (locale == "en") {
            "Traded from @${offer.userHandle}"
        } else {
            "Трейд от @${offer.userHandle}"
        }

        val received = offer.offeredCard.copy(
            id = 0,
            isAiGenerated = true,
            aiNote = receivedNote,
            createdAt = System.currentTimeMillis()
        )

        cardRepository.deleteCards(listOf(playerCardId))
        val newId = cardRepository.saveCard(received)

        return Result.success(
            TradeResult(
                receivedCard = received.copy(id = newId),
                newCardId = newId,
                partnerName = offer.userName,
                partnerHandle = offer.userHandle,
                givenCard = givenCard
            )
        )
    }
}
