package com.findsmth.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObjectRecognizerTest {

    @Test
    fun picksCoffeeMugOverBackground() {
        val labels = listOf(
            ObjectLabel("background", 0.15f),
            ObjectLabel("coffee mug", 0.62f),
            ObjectLabel("cup", 0.28f)
        )
        val best = ObjectRecognizer.pickBestLabel(labels)
        assertEquals("coffee mug", best?.text)
    }

    @Test
    fun picksCoffeeMugOverLowConfidencePhone() {
        val labels = listOf(
            ObjectLabel("coffee mug", 0.58f),
            ObjectLabel("cellular telephone", 0.22f)
        )
        val best = ObjectRecognizer.pickBestLabel(labels)
        assertEquals("coffee mug", best?.text)
    }

    @Test
    fun picksPhoneWhenClearlyPhone() {
        val labels = listOf(
            ObjectLabel("cellular telephone", 0.71f),
            ObjectLabel("screen", 0.18f)
        )
        val best = ObjectRecognizer.pickBestLabel(labels)
        assertEquals("cellular telephone", best?.text)
    }

    @Test
    fun ranksKnownObjectHigherThanGeneric() {
        val labels = listOf(
            ObjectLabel("coffee mug", 0.5f),
            ObjectLabel("web site", 0.55f)
        )
        val mug = labels[0]
        val generic = labels[1]
        assertTrue(ObjectRecognizer.scoreLabel(mug, labels) > ObjectRecognizer.scoreLabel(generic, labels))
    }
}
