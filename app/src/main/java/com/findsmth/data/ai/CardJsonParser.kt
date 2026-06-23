package com.findsmth.data.ai

import com.findsmth.data.remote.CardJsonResponse
import com.findsmth.data.remote.CardSkillJson
import com.findsmth.domain.model.CardSkill
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity
import com.findsmth.domain.skill.ObjectSkillCatalog
import com.google.gson.Gson

object CardJsonParser {

    private val gson = Gson()

    fun parseCard(text: String, locale: String, photoPath: String): CollectibleCard {
        val json = extractJson(text)
        val parsed = gson.fromJson(json, CardJsonResponse::class.java)
        val name = sanitizeName(parsed.name.trim(), locale)
        val skills = sanitizeSkills(parsed.skills, locale, name, parsed.type)

        return CollectibleCard(
            name = name,
            description = parsed.description.trim(),
            rarity = Rarity.fromString(parsed.rarity),
            type = parsed.type.trim(),
            cp = parsed.cp.coerceIn(10, 3000),
            attack = parsed.attack.coerceIn(1, 300),
            defense = parsed.defense.coerceIn(1, 300),
            photoPath = photoPath,
            isAiGenerated = true,
            aiNote = sanitizeAiNote(parsed.aiNote?.trim().orEmpty(), locale, name),
            skills = skills
        )
    }

    private fun extractJson(text: String): String {
        val trimmed = text.trim()
        if (trimmed.startsWith("{")) return trimmed
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        if (start >= 0 && end > start) return trimmed.substring(start, end + 1)
        throw CardGenerationException("PARSE_ERROR", "No JSON in response")
    }

    private fun sanitizeSkills(
        raw: List<CardSkillJson>?,
        locale: String,
        objectName: String,
        type: String
    ): List<CardSkill> {
        val parsed = raw.orEmpty()
            .mapNotNull { skill ->
                val name = skill.name.trim()
                if (name.isBlank() || ObjectSkillCatalog.isFluffSkill(name)) null
                else CardSkill(name = name.take(24), value = skill.value.coerceIn(15, 85))
            }
            .distinctBy { it.name.lowercase() }
            .take(2)

        return ObjectSkillCatalog.normalize(parsed, objectName, type, locale)
    }

    private fun sanitizeAiNote(note: String, locale: String, objectName: String): String {
        val trimmed = note.trim().take(80)
        if (trimmed.isNotBlank()) return trimmed
        return if (locale == "en") "Nice $objectName!" else "Крутой $objectName!"
    }

    private fun sanitizeName(name: String, locale: String): String {
        val forbidden = if (locale == "en") {
            listOf("shard", "artifact", "unidentified", "unknown fragment", "mysterious")
        } else {
            listOf("осколок", "артефакт", "неопознан", "неизвестн", "таинствен")
        }
        val lower = name.lowercase()
        if (forbidden.any { lower.contains(it) }) {
            return name.substringAfterLast(" ").ifBlank { name }
        }
        return name
    }
}
