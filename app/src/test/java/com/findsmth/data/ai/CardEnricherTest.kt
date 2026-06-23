package com.findsmth.data.ai

import com.findsmth.domain.model.CardSkill
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity
import org.junit.Assert.assertEquals
import org.junit.Test

class CardEnricherTest {

    @Test
    fun replacesMysteryScannerNameWithAiName() {
        val base = sampleCard(name = "Загадочный предмет")
        val ai = sampleCard(
            name = "Кружка",
            description = "A warm ceramic mug perfect for morning coffee.",
            aiNote = "Класс!"
        )
        val result = CardEnricher.enrichFromAi(base, ai, "ru")
        assertEquals("Кружка", result.name)
    }

    @Test
    fun keepsScannerNameWhenAiReturnsDifferentName() {
        val base = sampleCard(name = "Кружка")
        val ai = sampleCard(
            name = "Mystery shard",
            description = "A warm ceramic mug perfect for morning coffee.",
            aiNote = "Обожаю!"
        )
        val result = CardEnricher.enrichFromAi(base, ai, "ru")
        assertEquals("Кружка", result.name)
        assertEquals("Обожаю!", result.aiNote)
    }

    private fun sampleCard(
        name: String,
        description: String = "Base description",
        aiNote: String = "Note"
    ) = CollectibleCard(
        name = name,
        description = description,
        rarity = Rarity.COMMON,
        type = "Test",
        cp = 100,
        attack = 40,
        defense = 40,
        photoPath = "/tmp/x.jpg",
        aiNote = aiNote,
        skills = listOf(CardSkill("A", 30), CardSkill("B", 30))
    )
}
