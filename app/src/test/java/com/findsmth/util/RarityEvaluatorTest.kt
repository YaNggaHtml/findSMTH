package com.findsmth.util

import com.findsmth.domain.model.Rarity
import org.junit.Assert.assertEquals
import org.junit.Test

class RarityEvaluatorTest {

    @Test
    fun mugIsCommonOrLowUncommon() {
        val rarity = RarityEvaluator.evaluate(
            labels = listOf(ObjectLabel("coffee mug", 0.42f)),
            objectKey = "mug",
            photoPath = "/photos/mug1.jpg"
        )
        assertEquals(Rarity.COMMON, rarity)
    }

    @Test
    fun keyboardIsUncommonOrRare() {
        val rarity = RarityEvaluator.evaluate(
            labels = listOf(
                ObjectLabel("computer keyboard", 0.68f),
                ObjectLabel("space bar", 0.12f)
            ),
            objectKey = "keyboard",
            photoPath = "/photos/kb.jpg"
        )
        assertEquals(Rarity.RARE, rarity)
    }

    @Test
    fun laptopIsRareOrHigher() {
        val rarity = RarityEvaluator.evaluate(
            labels = listOf(ObjectLabel("laptop", 0.72f)),
            objectKey = "laptop",
            photoPath = "/photos/laptop.jpg"
        )
        assertEquals(true, rarity.ordinal >= Rarity.RARE.ordinal)
    }

    @Test
    fun toyIsNotLegendary() {
        val rarity = RarityEvaluator.evaluate(
            labels = listOf(ObjectLabel("toy", 0.55f)),
            objectKey = "toy",
            photoPath = "/photos/toy.jpg"
        )
        assertEquals(true, rarity.ordinal <= Rarity.UNCOMMON.ordinal)
    }

    @Test
    fun guitarCanReachEpic() {
        val rarity = RarityEvaluator.evaluate(
            labels = listOf(
                ObjectLabel("acoustic guitar", 0.78f),
                ObjectLabel("guitar pick", 0.15f)
            ),
            objectKey = "guitar",
            photoPath = "/photos/guitar.jpg"
        )
        assertEquals(true, rarity.ordinal >= Rarity.RARE.ordinal)
    }
}
