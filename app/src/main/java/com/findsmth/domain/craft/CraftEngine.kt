package com.findsmth.domain.craft

import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity

object CraftEngine {

    fun nextRarity(rarity: Rarity): Rarity? = when (rarity) {
        Rarity.COMMON -> Rarity.UNCOMMON
        Rarity.UNCOMMON -> Rarity.RARE
        Rarity.RARE -> Rarity.EPIC
        Rarity.EPIC -> Rarity.LEGENDARY
        Rarity.LEGENDARY -> null
    }

    fun canCraftSelection(cards: List<CollectibleCard>): Boolean {
        if (cards.size != 3) return false
        val rarity = cards.first().rarity
        return cards.all { it.rarity == rarity } && nextRarity(rarity) != null
    }

    fun craftedCardFromTemplate(
        template: CollectibleCard,
        consumedRarity: Rarity,
        crafterNote: String
    ): CollectibleCard {
        val targetRarity = nextRarity(consumedRarity) ?: template.rarity
        return template.copy(
            id = 0,
            rarity = targetRarity,
            isAiGenerated = true,
            aiNote = crafterNote,
            createdAt = System.currentTimeMillis()
        )
    }

    fun syntheticTemplate(
        sourceCards: List<CollectibleCard>,
        targetRarity: Rarity,
        locale: String
    ): CollectibleCard {
        val avgCp = sourceCards.map { it.cp }.average().toInt()
        val avgAtk = sourceCards.map { it.attack }.average().toInt()
        val avgDef = sourceCards.map { it.defense }.average().toInt()
        val boost = 1.25 + targetRarity.ordinal * 0.08
        val name = sourceCards.maxByOrNull { it.cp }?.name.orEmpty()
        return CollectibleCard(
            name = name,
            description = if (locale == "en") {
                "Forged by merging three ${
                    sourceCards.first().rarity.name.lowercase()
                } finds into something greater."
            } else {
                "Создано слиянием трёх находок редкости ${sourceCards.first().rarity.name}."
            },
            rarity = targetRarity,
            type = sourceCards.first().type,
            cp = (avgCp * boost).toInt().coerceIn(50, 3000),
            attack = (avgAtk * boost).toInt().coerceIn(1, 300),
            defense = (avgDef * boost).toInt().coerceIn(1, 300),
            photoPath = sourceCards.first().photoPath,
            isAiGenerated = true,
            skills = sourceCards.flatMap { it.skills }.distinctBy { it.name }.take(2)
        )
    }
}
