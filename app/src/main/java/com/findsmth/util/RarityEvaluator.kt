package com.findsmth.util

import com.findsmth.domain.model.Rarity
import kotlin.math.roundToInt

/**
 * Scores rarity from object type + recognition quality.
 * Everyday items stay COMMON/UNCOMMON; valuable or distinctive items climb higher.
 */
object RarityEvaluator {

    /** Base scarcity score per resolved object key (before confidence bonuses). */
    private val objectBaseScore = mapOf(
        // COMMON — everywhere at home
        "mug" to 10, "glass" to 12, "bottle" to 11, "book" to 14, "pen" to 9, "pencil" to 9,
        "plate" to 10, "bowl" to 10, "cutlery" to 9, "sock" to 8, "hat" to 12,
        "chair" to 13, "table" to 13, "pillow" to 11, "eraser" to 8, "folder" to 10,
        "stapler" to 10, "household" to 8, "food" to 12, "fruit" to 11, "tableware" to 11,

        // UNCOMMON — useful, recognizable, not exotic
        "keyboard" to 30, "mouse" to 28, "phone" to 32, "remote" to 26, "lamp" to 27,
        "toy" to 29, "scissors" to 25, "umbrella" to 28, "bag" to 27, "shoe" to 26,
        "clock" to 30, "plant" to 34, "flower" to 33, "key" to 28, "wallet" to 30,
        "candle" to 27, "pan" to 24, "vase" to 32, "glasses" to 29, "clothing" to 28,
        "jeans" to 30, "flashlight" to 31, "charger" to 33, "portrait" to 26,

        // RARE — pricier or more distinctive
        "headphone" to 48, "speaker" to 45, "microphone" to 50, "tablet" to 52,
        "monitor" to 48, "camera" to 55, "watch" to 54, "laptop" to 56,
        "controller" to 47, "printer" to 49, "toaster" to 42, "microwave" to 44,
        "powerbank" to 46, "guitar" to 58, "bicycle" to 60, "cat" to 45, "dog" to 45,
        "sofa" to 40, "tv" to 48, "hammer" to 38, "screwdriver" to 36,

        // EPIC — big / valuable / special
        "fridge" to 68, "jewelry" to 72, "mouse_animal" to 50
    )

    fun evaluate(
        labels: List<ObjectLabel>,
        objectKey: String?,
        photoPath: String
    ): Rarity {
        if (labels.isEmpty()) return Rarity.COMMON

        val ranked = ObjectRecognizer.rankLabels(labels)
        val best = ObjectRecognizer.pickBestLabel(ranked) ?: return Rarity.COMMON
        val confidence = best.confidence.coerceIn(0f, 1f)

        val key = objectKey ?: LocalCardGenerator.canonicalKey(best.text, "en")
        var score = objectBaseScore[key] ?: estimateFromLabel(best.text)

        // Recognition confidence: clear photo pushes tier up slightly
        score += (confidence * 20f).roundToInt()

        // Clarity: top label clearly ahead of alternatives (need a real runner-up)
        val secondConf = ranked.getOrNull(1)?.confidence ?: 0f
        val gap = confidence - secondConf
        score += when {
            secondConf < 0.10f -> 0
            gap >= 0.20f -> 8
            gap >= 0.10f -> 4
            gap < 0.04f -> -5
            else -> 0
        }

        // Multiple strong signals = more trustworthy identification
        val strongLabels = ranked.count { it.confidence >= 0.35f }
        if (strongLabels >= 4) score += 5
        else if (strongLabels >= 2) score += 2

        // Tiny per-photo variance so two mugs aren't always identical tier
        score += photoVariance(photoPath)

        return scoreToRarity(score.coerceIn(0, 99))
    }

    private fun estimateFromLabel(label: String): Int {
        val lower = label.lowercase()
        return when {
            lower.contains("laptop") || lower.contains("camera") || lower.contains("guitar") -> 52
            lower.contains("phone") || lower.contains("keyboard") || lower.contains("watch") -> 32
            lower.contains("mug") || lower.contains("cup") || lower.contains("book") -> 12
            lower.contains("toy") || lower.contains("plant") -> 30
            else -> 18
        }
    }

    private fun photoVariance(photoPath: String): Int {
        val h = photoPath.hashCode()
        return ((h and 0x7fffffff) % 7) - 3
    }

    private fun scoreToRarity(score: Int): Rarity = when {
        score >= 76 -> Rarity.LEGENDARY
        score >= 59 -> Rarity.EPIC
        score >= 41 -> Rarity.RARE
        score >= 22 -> Rarity.UNCOMMON
        else -> Rarity.COMMON
    }
}
