package com.findsmth.data.ai

import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.skill.ObjectSkillCatalog

/**
 * Scanner decides WHAT the object is. Nano/LLM may enrich flavor text and fix weak scanner names.
 */
object CardEnricher {

    private val mysteryTokens = listOf(
        "загадоч", "mystery", "unknown", "неизвест", "неопознан", "object", "предмет"
    )

    fun enrichFromAi(base: CollectibleCard, aiCard: CollectibleCard, locale: String): CollectibleCard {
        val description = aiCard.description.trim()
        val aiNote = aiCard.aiNote.trim()
        val aiName = aiCard.name.trim()
        val useAiName = aiName.isNotBlank() &&
            !isMysteryName(aiName) &&
            (isMysteryName(base.name) || base.name.length <= 3)

        return base.copy(
            name = if (useAiName) aiName else base.name,
            type = aiCard.type.trim().takeIf { it.isNotBlank() } ?: base.type,
            description = description.takeIf { isGoodDescription(it, base.name) } ?: base.description,
            aiNote = aiNote.takeIf { it.isNotBlank() && !it.equals(base.aiNote, ignoreCase = true) }
                ?: base.aiNote,
            skills = ObjectSkillCatalog.normalize(
                aiCard.skills.takeIf { it.isNotEmpty() } ?: base.skills,
                if (useAiName) aiName else base.name,
                aiCard.type.trim().takeIf { it.isNotBlank() } ?: base.type,
                locale
            ),
            isAiGenerated = true
        )
    }

    private fun isMysteryName(name: String): Boolean {
        val lower = name.lowercase().trim()
        if (lower.isBlank()) return true
        return mysteryTokens.any { lower.contains(it) }
    }

    private fun isGoodDescription(text: String, objectName: String): Boolean {
        if (text.length < 16) return false
        val lower = text.lowercase()
        val forbidden = listOf("json", "error", "cannot", "не могу", "ошибка", "shard", "осколок")
        if (forbidden.any { lower.contains(it) }) return false
        return true
    }
}
