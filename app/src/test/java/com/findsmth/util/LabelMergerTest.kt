package com.findsmth.util

import org.junit.Assert.assertEquals
import org.junit.Test

class LabelMergerTest {

    @Test
    fun keepsHighestConfidencePerLabel() {
        val merged = LabelMerger.merge(
            listOf(ObjectLabel("coffee mug", 0.5f)),
            listOf(ObjectLabel("coffee mug", 0.72f))
        )
        assertEquals("coffee mug", merged.first().text)
        assertEquals(0.72f, merged.first().confidence, 0.001f)
    }
}
