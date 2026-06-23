package com.findsmth.domain.duel

import com.findsmth.domain.model.CardSkill
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.DuelOpponent
import com.findsmth.domain.model.Rarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DuelEngineTest {

    @Test
    fun resolveMatchComparesSkillsHeadToHead() {
        val playerDeck = listOf(
            sampleCard("Кружка", listOf(CardSkill("Прочность", 60), CardSkill("Объём", 55))),
            sampleCard("Книга", listOf(CardSkill("Знание", 50), CardSkill("Вес", 40))),
            sampleCard("Ключ", listOf(CardSkill("Точность", 48), CardSkill("Твёрдость", 46)))
        )
        val opponent = DuelOpponent(
            displayName = "Bot",
            handle = "bot",
            deck = listOf(
                sampleCard("Кружка", listOf(CardSkill("Милота", 70), CardSkill("Уют", 44))),
                sampleCard("Книга", listOf(CardSkill("Знание", 45), CardSkill("Вес", 42))),
                sampleCard("Телефон", listOf(CardSkill("Скорость", 55), CardSkill("Связь", 50)))
            )
        )

        val result = DuelEngine.resolveMatch(playerDeck, opponent, "ru")
        val round = result.rounds.first()

        assertTrue(round.skillMatchups.isNotEmpty())
        assertTrue(round.skillVerdict.contains("против", ignoreCase = true))
        assertEquals("Прочность", round.playerCard.skills[0].name)
        assertFalse(round.playerCard.skills.any { it.name == "Милота" })
    }

    private fun sampleCard(name: String, skills: List<CardSkill>) = CollectibleCard(
        name = name,
        description = "Test",
        rarity = Rarity.COMMON,
        type = "Test",
        cp = 200,
        attack = 50,
        defense = 50,
        photoPath = "/tmp/x.jpg",
        skills = skills
    )
}
