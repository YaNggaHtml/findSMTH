package com.findsmth.domain.skill

import com.findsmth.domain.model.CardSkill
import com.findsmth.util.LocalCardGenerator

/**
 * Fight-relevant skills per object type. Replaces fluffy AI skills (cuteness, coziness, etc.).
 */
object ObjectSkillCatalog {

    private data class SkillPair(
        val en1: String,
        val ru1: String,
        val base1: Int,
        val en2: String,
        val ru2: String,
        val base2: Int
    )

    private val byKey: Map<String, SkillPair> = mapOf(
        "mug" to SkillPair("Durability", "Прочность", 48, "Capacity", "Объём", 44),
        "glass" to SkillPair("Hardness", "Твёрдость", 42, "Weight", "Вес", 40),
        "bottle" to SkillPair("Seal", "Герметичность", 46, "Volume", "Объём", 44),
        "bowl" to SkillPair("Depth", "Глубина", 44, "Durability", "Прочность", 42),
        "plate" to SkillPair("Flatness", "Плоскость", 43, "Durability", "Прочность", 45),
        "cutlery" to SkillPair("Sharpness", "Острота", 44, "Grip", "Хват", 42),
        "pan" to SkillPair("Heat", "Нагрев", 50, "Weight", "Вес", 46),
        "tableware" to SkillPair("Durability", "Прочность", 44, "Balance", "Баланс", 42),
        "remote" to SkillPair("Range", "Дальность", 50, "Signal", "Сигнал", 46),
        "phone" to SkillPair("Speed", "Скорость", 54, "Signal", "Связь", 48),
        "laptop" to SkillPair("Processing", "Мощность", 52, "Battery", "Батарея", 46),
        "keyboard" to SkillPair("Typing", "Печать", 50, "Endurance", "Износостойкость", 44),
        "mouse" to SkillPair("Precision", "Точность", 52, "Speed", "Скорость", 48),
        "monitor" to SkillPair("Brightness", "Яркость", 48, "Resolution", "Чёткость", 50),
        "headphone" to SkillPair("Isolation", "Изоляция", 48, "Bass", "Низы", 46),
        "microphone" to SkillPair("Clarity", "Чистота", 50, "Volume", "Громкость", 48),
        "speaker" to SkillPair("Volume", "Громкость", 52, "Range", "Охват", 46),
        "controller" to SkillPair("Reaction", "Реакция", 52, "Grip", "Хват", 46),
        "tablet" to SkillPair("Touch", "Сенсор", 48, "Portability", "Портативность", 44),
        "camera" to SkillPair("Focus", "Фокус", 54, "Zoom", "Зум", 48),
        "watch" to SkillPair("Timing", "Тайминг", 50, "Endurance", "Ход", 44),
        "clock" to SkillPair("Timing", "Тайминг", 50, "Precision", "Точность", 46),
        "book" to SkillPair("Knowledge", "Знание", 50, "Weight", "Вес", 44),
        "pen" to SkillPair("Ink", "Чернила", 46, "Precision", "Точность", 50),
        "pencil" to SkillPair("Graphite", "Графит", 44, "Precision", "Точность", 48),
        "eraser" to SkillPair("Friction", "Трение", 46, "Clean", "Чистота", 42),
        "scissors" to SkillPair("Sharpness", "Острота", 52, "Cut", "Рез", 48),
        "stapler" to SkillPair("Clamp", "Сжатие", 48, "Force", "Сила", 44),
        "folder" to SkillPair("Storage", "Хранение", 44, "Rigidity", "Жёсткость", 42),
        "plant" to SkillPair("Growth", "Рост", 48, "Oxygen", "Кислород", 44),
        "flower" to SkillPair("Pollen", "Пыльца", 44, "Scent", "Аромат", 42),
        "key" to SkillPair("Precision", "Точность", 50, "Hardness", "Твёрдость", 46),
        "lamp" to SkillPair("Brightness", "Яркость", 52, "Reach", "Охват", 44),
        "toy" to SkillPair("Mobility", "Подвижность", 46, "Durability", "Прочность", 44),
        "glasses" to SkillPair("Focus", "Фокус", 50, "Protection", "Защита", 46),
        "guitar" to SkillPair("Rhythm", "Ритм", 52, "Resonance", "Резонанс", 48),
        "chair" to SkillPair("Support", "Опора", 48, "Stability", "Устойчивость", 46),
        "table" to SkillPair("Surface", "Площадь", 50, "Stability", "Устойчивость", 48),
        "tv" to SkillPair("Display", "Экран", 50, "Volume", "Громкость", 46),
        "fridge" to SkillPair("Cooling", "Охлаждение", 52, "Capacity", "Объём", 48),
        "flashlight" to SkillPair("Beam", "Луч", 50, "Battery", "Батарея", 44),
        "hammer" to SkillPair("Impact", "Удар", 54, "Weight", "Вес", 50),
        "screwdriver" to SkillPair("Torque", "Крутящий момент", 48, "Grip", "Хват", 44),
        "bicycle" to SkillPair("Speed", "Скорость", 52, "Endurance", "Выносливость", 48),
        "fruit" to SkillPair("Juice", "Сок", 44, "Weight", "Вес", 40),
        "food" to SkillPair("Energy", "Энергия", 46, "Mass", "Масса", 42),
        "umbrella" to SkillPair("Cover", "Покрытие", 48, "Wind", "Ветер", 44),
        "bag" to SkillPair("Capacity", "Вместимость", 48, "Durability", "Прочность", 44),
        "wallet" to SkillPair("Storage", "Хранение", 44, "Slim", "Компактность", 42),
        "shoe" to SkillPair("Grip", "Сцепление", 48, "Speed", "Скорость", 46),
        "dog" to SkillPair("Bite", "Укус", 50, "Loyalty", "Верность", 46),
        "cat" to SkillPair("Agility", "Ловкость", 52, "Claws", "Когти", 48),
        "portrait" to SkillPair("Charisma", "Харизма", 48, "Focus", "Внимание", 44),
        "household" to SkillPair("Utility", "Полезность", 44, "Durability", "Прочность", 42)
    )

    private val defaultPair = SkillPair("Strike", "Удар", 42, "Guard", "Защита", 40)

    private val fluffTokens = setOf(
        "милот", "уют", "тепло", "вайб", "очарован", "сладост", "магия", "аура",
        "счаст", "любов", "ностальг", "ласк",
        "cute", "cuteness", "cozy", "coziness", "warmth", "comfort", "vibe",
        "charm", "sweet", "magic", "aura", "happiness", "love", "nostalgia", "adorable"
    )

    fun isFluffSkill(name: String): Boolean {
        val lower = name.lowercase()
        return fluffTokens.any { lower.contains(it) }
    }

    fun resolveKey(name: String, type: String, locale: String): String? {
        LocalCardGenerator.canonicalKey(name, locale)?.let { return it }
        LocalCardGenerator.canonicalKey(type, locale)?.let { return it }
        val combined = "$name $type".lowercase()
        return byKey.keys.firstOrNull { key ->
            combined.contains(key) ||
                LocalCardGenerator.displayName(key, locale).lowercase().let { display ->
                    display.isNotBlank() && combined.contains(display)
                }
        }
    }

    fun skillsFor(
        name: String,
        type: String,
        locale: String,
        confidenceBonus: Int = 0
    ): List<CardSkill> = skillsForKey(resolveKey(name, type, locale), locale, confidenceBonus)

    fun skillsForKey(key: String?, locale: String, confidenceBonus: Int = 0): List<CardSkill> {
        val pair = key?.let { byKey[it] } ?: defaultPair
        val isEn = locale == "en"
        return listOf(
            CardSkill(
                name = if (isEn) pair.en1 else pair.ru1,
                value = (pair.base1 + confidenceBonus).coerceIn(15, 85)
            ),
            CardSkill(
                name = if (isEn) pair.en2 else pair.ru2,
                value = (pair.base2 + confidenceBonus).coerceIn(15, 85)
            )
        )
    }

    fun normalize(
        existing: List<CardSkill>,
        name: String,
        type: String,
        locale: String
    ): List<CardSkill> {
        val key = resolveKey(name, type, locale)
        val catalog = skillsForKey(key, locale)
        if (key != null) return catalog

        val cleaned = existing
            .filterNot { isFluffSkill(it.name) }
            .distinctBy { it.name.lowercase() }
            .take(2)
        if (cleaned.size >= 2) return cleaned

        val fallback = catalog.toMutableList()
        for (skill in cleaned) {
            if (fallback.none { it.name.equals(skill.name, ignoreCase = true) }) {
                fallback[0] = skill.copy(value = skill.value.coerceIn(15, 85))
            }
        }
        return fallback.take(2)
    }
}
