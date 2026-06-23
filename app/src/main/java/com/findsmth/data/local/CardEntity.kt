package com.findsmth.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val syncId: String = "",
    val name: String,
    val description: String,
    val rarity: String,
    val type: String,
    val cp: Int,
    val attack: Int,
    val defense: Int,
    val photoPath: String,
    val createdAt: Long,
    val isAiGenerated: Boolean = false,
    val aiNote: String = "",
    val skillsJson: String = "[]"
)
