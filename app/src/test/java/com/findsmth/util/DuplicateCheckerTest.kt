package com.findsmth.util

import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DuplicateCheckerTest {

    private fun card(name: String) = CollectibleCard(
        name = name,
        description = "test",
        rarity = Rarity.COMMON,
        type = "test",
        cp = 100,
        attack = 10,
        defense = 10,
        photoPath = "/tmp/x.jpg"
    )

    @Test
    fun blocksSameResolvedName() {
        val existing = listOf(card("Кружка"))
        val newCard = card("Кружка")
        val labels = listOf(ObjectLabel("coffee mug", 0.7f))
        val result = DuplicateChecker.check(labels, newCard, existing, "ru")
        assertTrue(result.isDuplicate)
    }

    @Test
    fun allowsDifferentObjects() {
        val existing = listOf(card("Смартфон"))
        val newCard = card("Книга")
        val labels = listOf(ObjectLabel("book jacket", 0.8f))
        val result = DuplicateChecker.check(labels, newCard, existing, "ru")
        assertFalse(result.isDuplicate)
    }

    @Test
    fun allowsMugAfterSmartphone() {
        val existing = listOf(card("Смартфон"))
        val newCard = card("Кружка")
        val labels = listOf(ObjectLabel("coffee mug", 0.72f))
        val result = DuplicateChecker.check(labels, newCard, existing, "ru")
        assertFalse(result.isDuplicate)
    }
}
