package com.findsmth.domain.quest

data class QuestDefinition(
    val id: String,
    val targetKey: String,
    val hintEn: String,
    val hintRu: String,
    val sortOrder: Int
)

object QuestCatalog {
    val defaults: List<QuestDefinition> = listOf(
        QuestDefinition("find_remote", "remote", "Point the camera at a TV remote", "Сфотографируй пульт от телевизора", 0),
        QuestDefinition("find_mug", "mug", "Find a mug or cup", "Найди кружку или чашку", 1),
        QuestDefinition("find_book", "book", "Scan any book", "Сфотографируй книгу", 2),
        QuestDefinition("find_phone", "phone", "Find a smartphone", "Найди смартфон", 3),
        QuestDefinition("find_keyboard", "keyboard", "Find a computer keyboard", "Найди клавиатуру", 4),
        QuestDefinition("find_lamp", "lamp", "Find a table lamp", "Найди настольную лампу", 5),
        QuestDefinition("find_key", "key", "Find a key", "Найди ключ", 6),
        QuestDefinition("find_headphone", "headphone", "Find headphones", "Найди наушники", 7),
        QuestDefinition("find_scissors", "scissors", "Find scissors", "Найди ножницы", 8),
        QuestDefinition("find_clock", "clock", "Find a clock or watch", "Найди часы", 9),
        QuestDefinition("find_bottle", "bottle", "Find a bottle", "Найди бутылку", 10),
        QuestDefinition("find_toy", "toy", "Find a toy", "Найди игрушку", 11),
        QuestDefinition("find_plant", "plant", "Find a houseplant", "Найди комнатное растение", 12),
        QuestDefinition("find_glasses", "glasses", "Find glasses", "Найди очки", 13),
        QuestDefinition("find_pen", "pen", "Find a pen or pencil", "Найди ручку или карандаш", 14)
    )

    fun byId(id: String): QuestDefinition? = defaults.firstOrNull { it.id == id }

    fun byTargetKey(key: String): QuestDefinition? = defaults.firstOrNull { it.targetKey == key }
}
