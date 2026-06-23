package com.findsmth.domain.model

enum class QuestStatus {
    ACTIVE,
    COMPLETED
}

data class Quest(
    val id: String,
    val targetKey: String,
    val title: String,
    val hint: String,
    val status: QuestStatus,
    val completedAt: Long? = null,
    val completedCardId: Long? = null,
    val sortOrder: Int = 0
)

data class QuestCompletion(
    val questId: String,
    val title: String
)
