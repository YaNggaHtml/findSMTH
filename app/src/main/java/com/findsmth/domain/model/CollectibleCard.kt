package com.findsmth.domain.model

enum class Rarity {
    COMMON,
    UNCOMMON,
    RARE,
    EPIC,
    LEGENDARY;

    companion object {
        fun fromString(value: String): Rarity {
            return entries.find { it.name.equals(value.trim(), ignoreCase = true) } ?: COMMON
        }
    }
}

data class CollectibleCard(
    val id: Long = 0,
    val syncId: String = "",
    val name: String,
    val description: String,
    val rarity: Rarity,
    val type: String,
    val cp: Int,
    val attack: Int,
    val defense: Int,
    val photoPath: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isAiGenerated: Boolean = false,
    val aiNote: String = "",
    val skills: List<CardSkill> = emptyList()
)
