package com.findsmth.data.repository

import com.findsmth.data.remote.FindSMTHApiClient
import com.findsmth.data.remote.ServerSession
import com.findsmth.data.remote.toDuelOpponent
import com.findsmth.domain.model.CardSkill
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.DuelOpponent
import kotlinx.coroutines.flow.first

class DuelRepository(
    private val feedRepository: FeedRepository,
    private val apiClient: FindSMTHApiClient? = null
) {

    suspend fun findRandomOpponent(): DuelOpponent {
        if (apiClient != null && !ServerSession.token.isNullOrBlank()) {
            val client = apiClient
            runCatching {
                return client.api.duelOpponent(client.bearer(ServerSession.token!!)).toDuelOpponent()
            }
        }

        val discoveries = feedRepository.getDiscoveries().first()
        if (discoveries.isEmpty()) {
            return fallbackOpponent()
        }

        val anchor = discoveries.random()
        val cardPool = discoveries.map { it.card }.distinctBy { it.name }
        val deck = cardPool.shuffled().take(3)
        val paddedDeck = if (deck.size < 3) {
            deck + fallbackCards().take(3 - deck.size)
        } else {
            deck
        }

        return DuelOpponent(
            displayName = anchor.userName,
            handle = anchor.userHandle,
            deck = paddedDeck.take(3)
        )
    }

    private fun fallbackOpponent(): DuelOpponent = DuelOpponent(
        displayName = "Космический бот",
        handle = "duel_bot",
        deck = fallbackCards()
    )

    private fun fallbackCards(): List<CollectibleCard> = listOf(
        CollectibleCard(
            name = "Робот-разведчик",
            description = "Автоматический соперник.",
            rarity = com.findsmth.domain.model.Rarity.UNCOMMON,
            type = "Бот",
            cp = 650,
            attack = 70,
            defense = 85,
            photoPath = "https://picsum.photos/seed/duel-bot-1/480/480",
            isAiGenerated = true,
            aiNote = "Я готов!",
            skills = listOf(CardSkill("Сканирование", 50), CardSkill("Манёвр", 45))
        ),
        CollectibleCard(
            name = "Энерго-щит",
            description = "Защитный модуль.",
            rarity = com.findsmth.domain.model.Rarity.RARE,
            type = "Техника",
            cp = 1200,
            attack = 55,
            defense = 140,
            photoPath = "https://picsum.photos/seed/duel-bot-2/480/480",
            isAiGenerated = true,
            aiNote = "Не пробьёшь!",
            skills = listOf(CardSkill("Блок", 60), CardSkill("Прочность", 55))
        ),
        CollectibleCard(
            name = "Импульсный луч",
            description = "Атакующий модуль.",
            rarity = com.findsmth.domain.model.Rarity.EPIC,
            type = "Оружие",
            cp = 2100,
            attack = 160,
            defense = 70,
            photoPath = "https://picsum.photos/seed/duel-bot-3/480/480",
            isAiGenerated = true,
            aiNote = "Бум!",
            skills = listOf(CardSkill("Импульс", 68), CardSkill("Пробой", 62))
        )
    )
}
