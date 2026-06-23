package com.findsmth.data.repository

import com.findsmth.domain.craft.CraftEngine
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity
import kotlinx.coroutines.flow.first

data class CraftResult(
    val card: CollectibleCard,
    val newCardId: Long,
    val templateOwner: String,
    val fromRarity: Rarity,
    val toRarity: Rarity
)

sealed class CraftError {
    data object InvalidSelection : CraftError()
    data object MaxRarity : CraftError()
    data object CardsNotFound : CraftError()
    data object Failed : CraftError()
}

class CraftRepository(
    private val cardRepository: CardRepository,
    private val feedRepository: FeedRepository
) {

    suspend fun craft(cardIds: List<Long>, locale: String): Result<CraftResult> {
        if (cardIds.size != 3) {
            return Result.failure(CraftException(CraftError.InvalidSelection))
        }

        val cards = cardIds.mapNotNull { cardRepository.getCardById(it) }
        if (cards.size != 3) {
            return Result.failure(CraftException(CraftError.CardsNotFound))
        }

        if (!CraftEngine.canCraftSelection(cards)) {
            val error = if (CraftEngine.nextRarity(cards.first().rarity) == null &&
                cards.map { it.rarity }.distinct().size == 1
            ) {
                CraftError.MaxRarity
            } else {
                CraftError.InvalidSelection
            }
            return Result.failure(CraftException(error))
        }

        val fromRarity = cards.first().rarity
        val toRarity = CraftEngine.nextRarity(fromRarity)!!
        val discoveries = feedRepository.getDiscoveries().first()
        val pool = discoveries.filter { it.card.rarity == toRarity }

        val templateDiscovery = pool.randomOrNull()
        val templateOwner = templateDiscovery?.userName ?: "Космос"
        val templateCard = templateDiscovery?.card
            ?: CraftEngine.syntheticTemplate(cards, toRarity, locale)

        val crafterNote = if (locale == "en") {
            "Crafted from 3 cards!"
        } else {
            "Скрафчено из 3 карточек!"
        }

        val crafted = CraftEngine.craftedCardFromTemplate(
            template = templateCard,
            consumedRarity = fromRarity,
            crafterNote = crafterNote
        )

        cardRepository.deleteCards(cardIds)
        val newId = cardRepository.saveCard(crafted)

        return Result.success(
            CraftResult(
                card = crafted.copy(id = newId),
                newCardId = newId,
                templateOwner = templateOwner,
                fromRarity = fromRarity,
                toRarity = toRarity
            )
        )
    }
}

class CraftException(val error: CraftError) : Exception()
