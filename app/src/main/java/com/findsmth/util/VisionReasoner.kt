package com.findsmth.util

import kotlinx.coroutines.delay

/**
 * Multi-step on-device "thinking" before finalizing labels.
 * Each round narrows candidates — slower but more accurate.
 */
object VisionReasoner {

    private const val THINK_PAUSE_MS = 700L

    /** Conflicting object pairs — if ML Kit and TFLite disagree, penalize the weaker signal. */
    private val conflicts = listOf(
        setOf("phone", "keyboard"),
        setOf("phone", "mouse"),
        setOf("phone", "monitor"),
        setOf("phone", "laptop"),
        setOf("keyboard", "laptop"),
        setOf("mug", "phone"),
        setOf("mug", "bowl"),
        setOf("book", "laptop"),
        setOf("toy", "food"),
        setOf("toy", "fruit")
    )

    suspend fun deliberate(
        photoPath: String,
        onStatus: suspend (String) -> Unit
    ): List<ObjectLabel> {
        // Step 1 — What do I see? (TFLite multi-view scan)
        onStatus("THINK_SEE")
        delay(THINK_PAUSE_MS)
        val tflite = ImageLabeler.analyzeTflite(photoPath)

        // Step 2 — Why is this the main object? (re-score top candidates)
        onStatus("THINK_WHY")
        delay(THINK_PAUSE_MS)
        val candidates = refineWithReasoning(tflite)

        // Step 3 — Cross-check with a second model (ML Kit)
        onStatus("THINK_CHECK")
        delay(THINK_PAUSE_MS)
        val mlKit = ImageLabeler.analyzeMlKit(photoPath)
        val verified = crossVerify(candidates, mlKit)

        // Step 4 — Final decision
        onStatus("THINK_DECIDE")
        delay(THINK_PAUSE_MS)
        val decided = ObjectRecognizer.rankLabels(
            LabelMerger.merge(verified, mlKit.map { it.copy(confidence = it.confidence * 0.5f) })
        ).take(12)

        return decided.ifEmpty { candidates.ifEmpty { mlKit } }
    }

    private fun refineWithReasoning(labels: List<ObjectLabel>): List<ObjectLabel> {
        if (labels.isEmpty()) return emptyList()
        val ranked = ObjectRecognizer.rankLabels(labels)
        val top = ranked.take(6)
        return top.map { label ->
            val score = ObjectRecognizer.scoreLabel(label, labels)
            val boosted = label.copy(confidence = (label.confidence * 0.6f + score * 0.4f).coerceIn(0f, 1f))
            boosted
        }.sortedByDescending { it.confidence }
    }

    private fun crossVerify(tflite: List<ObjectLabel>, mlKit: List<ObjectLabel>): List<ObjectLabel> {
        if (tflite.isEmpty()) return mlKit
        if (mlKit.isEmpty()) return tflite

        val mlKeys = mlKit.take(3).mapNotNull { LocalCardGenerator.canonicalKey(it.text, "en") }.toSet()
        val mlTop = mlKit.first()

        return tflite.map { label ->
            val key = LocalCardGenerator.canonicalKey(label.text, "en")
            var conf = label.confidence
            if (key != null) {
                if (key in mlKeys) conf += 0.20f
                val mlKey = LocalCardGenerator.canonicalKey(mlTop.text, "en")
                if (mlKey != null && areConflicting(key, mlKey)) conf -= 0.30f
            }
            label.copy(confidence = conf.coerceIn(0f, 1f))
        }
    }

    private fun areConflicting(a: String, b: String): Boolean =
        a != b && conflicts.any { a in it && b in it }
}
