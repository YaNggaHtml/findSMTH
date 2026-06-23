package com.findsmth.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quest_progress")
data class QuestProgressEntity(
    @PrimaryKey val questId: String,
    val status: String,
    val completedAt: Long? = null,
    val completedCardId: Long? = null
)
