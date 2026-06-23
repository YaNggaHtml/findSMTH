package com.findsmth.util

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalCardGeneratorTest {

    @Test
    fun generatesRussianMugWithPhysicalSkills() {
        val card = LocalCardGenerator.generate(
            labels = listOf(
                ObjectLabel("coffee mug", 0.72f),
                ObjectLabel("cup", 0.2f)
            ),
            locale = "ru",
            photoPath = "/tmp/test.jpg"
        )
        assertEquals("Кружка", card.name)
        assertEquals("Прочность", card.skills[0].name)
        assertEquals("Объём", card.skills[1].name)
    }

    @Test
    fun generatesMugNotSmartphoneWhenPhoneLabelIsWeak() {
        val card = LocalCardGenerator.generate(
            labels = listOf(
                ObjectLabel("coffee mug", 0.68f),
                ObjectLabel("cellular telephone", 0.15f)
            ),
            locale = "ru",
            photoPath = "/tmp/test.jpg"
        )
        assertEquals("Кружка", card.name)
    }

    @Test
    fun generatesEnglishSmartphoneFromImageNetLabel() {
        val card = LocalCardGenerator.generate(
            labels = listOf(
                ObjectLabel("cellular telephone", 0.78f)
            ),
            locale = "en",
            photoPath = "/tmp/test.jpg"
        )
        assertEquals("Smartphone", card.name)
    }

    @Test
    fun generatesBookFromBookJacket() {
        val card = LocalCardGenerator.generate(
            labels = listOf(ObjectLabel("book jacket", 0.65f)),
            locale = "ru",
            photoPath = "/tmp/test.jpg"
        )
        assertEquals("Книга", card.name)
    }
}
