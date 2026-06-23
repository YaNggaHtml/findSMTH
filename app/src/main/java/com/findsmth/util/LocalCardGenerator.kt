package com.findsmth.util

import com.findsmth.domain.model.CardSkill
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity
import com.findsmth.domain.skill.ObjectSkillCatalog
import kotlin.math.abs

/**
 * On-device card generation from TensorFlow Lite / ImageNet labels.
 */
object LocalCardGenerator {

    private data class NameRule(
        val hints: List<String>,
        val en: String,
        val ru: String,
        val key: String
    )

    private val nameRules = listOf(
        // ImageNet + everyday objects (specific first)
        NameRule(listOf("coffee mug", "coffee cup", "teacup", "measuring cup"), "Mug", "Кружка", "mug"),
        NameRule(listOf("mug"), "Mug", "Кружка", "mug"),
        NameRule(listOf("cup"), "Mug", "Кружка", "mug"),
        NameRule(listOf("laptop", "notebook computer", "macbook"), "Laptop", "Ноутбук", "laptop"),
        NameRule(listOf("computer keyboard", "typewriter keyboard"), "Keyboard", "Клавиатура", "keyboard"),
        NameRule(listOf("computer mouse"), "Computer Mouse", "Компьютерная мышь", "mouse"),
        NameRule(listOf("headphone", "earphone", "earbud", "headset"), "Headphones", "Наушники", "headphone"),
        NameRule(listOf("microphone"), "Microphone", "Микрофон", "microphone"),
        NameRule(listOf("loudspeaker", "speaker"), "Speaker", "Колонка", "speaker"),
        NameRule(listOf("game controller", "joystick", "gamepad"), "Game Controller", "Геймпад", "controller"),
        NameRule(listOf("tablet", "ipad"), "Tablet", "Планшет", "tablet"),
        NameRule(listOf("monitor", "screen", "desktop computer"), "Monitor", "Монитор", "monitor"),
        NameRule(listOf("reflex camera", "polaroid camera", "camera", "dslr"), "Camera", "Камера", "camera"),
        NameRule(listOf("digital watch", "stopwatch", "wristwatch"), "Watch", "Часы", "watch"),
        NameRule(listOf("wall clock", "analog clock", "digital clock", "clock"), "Clock", "Часы", "clock"),
        NameRule(listOf("beer bottle", "water bottle", "pop bottle", "wine bottle", "pill bottle", "bottle"), "Bottle", "Бутылка", "bottle"),
        NameRule(listOf("goblet", "drinkware", "glass"), "Glass", "Стакан", "glass"),
        NameRule(listOf("comic book", "book jacket", "book", "hardcover", "paperback", "notebook"), "Book", "Книга", "book"),
        NameRule(listOf("fountain pen", "ballpoint", "pen"), "Pen", "Ручка", "pen"),
        NameRule(listOf("pencil", "pencil box", "pencil sharpener"), "Pencil", "Карандаш", "pencil"),
        NameRule(listOf("houseplant", "potted plant", "succulent"), "Houseplant", "Комнатное растение", "plant"),
        NameRule(listOf("plant", "flower"), "Flower", "Цветок", "flower"),
        NameRule(listOf("key"), "Key", "Ключ", "key"),
        NameRule(listOf("wallet", "purse"), "Wallet", "Кошелёк", "wallet"),
        NameRule(listOf("backpack", "sleeping bag", "plastic bag", "handbag", "mailbag"), "Bag", "Сумка", "bag"),
        NameRule(listOf("running shoe", "shoe", "sneaker", "footwear"), "Shoe", "Обувь", "shoe"),
        NameRule(listOf("acoustic guitar", "electric guitar", "guitar"), "Guitar", "Гитара", "guitar"),
        NameRule(listOf("teddy", "figurine", "plush", "toy", "doll", "lego"), "Toy", "Игрушка", "toy"),
        NameRule(listOf("folding chair", "rocking chair", "barber chair", "chair"), "Chair", "Стул", "chair"),
        NameRule(listOf("dining table", "pool table", "desk", "table"), "Table", "Стол", "table"),
        NameRule(listOf("table lamp", "lampshade", "lamp"), "Lamp", "Лампа", "lamp"),
        NameRule(listOf("remote control"), "Remote Control", "Пульт", "remote"),
        NameRule(listOf("scissors"), "Scissors", "Ножницы", "scissors"),
        NameRule(listOf("umbrella"), "Umbrella", "Зонт", "umbrella"),
        NameRule(listOf("sunglasses", "eyewear", "glasses"), "Glasses", "Очки", "glasses"),
        NameRule(listOf("puppy", "dog"), "Dog", "Собака", "dog"),
        NameRule(listOf("kitten", "cat", "tiger cat", "persian cat", "siamese cat"), "Cat", "Кошка", "cat"),
        NameRule(listOf("television", "tv"), "TV", "Телевизор", "tv"),
        NameRule(listOf("refrigerator", "fridge"), "Refrigerator", "Холодильник", "fridge"),
        NameRule(listOf("pillow", "cushion"), "Pillow", "Подушка", "pillow"),
        NameRule(listOf("candle"), "Candle", "Свеча", "candle"),
        NameRule(listOf("wooden spoon", "spoon", "fork", "cutlery"), "Cutlery", "Столовые приборы", "cutlery"),
        NameRule(listOf("plate", "dish"), "Plate", "Тарелка", "plate"),
        NameRule(listOf("sock"), "Sock", "Носок", "sock"),
        NameRule(listOf("cowboy hat", "cap", "hat"), "Hat", "Шапка", "hat"),
        NameRule(listOf("charger", "charging"), "Charger", "Зарядка", "charger"),
        NameRule(listOf("power bank"), "Power Bank", "Повербанк", "powerbank"),
        NameRule(listOf("flashlight", "torch"), "Flashlight", "Фонарик", "flashlight"),
        NameRule(listOf("frying pan", "wok"), "Pan", "Сковорода", "pan"),
        NameRule(listOf("vase"), "Vase", "Ваза", "vase"),
        NameRule(listOf("microwave"), "Microwave", "Микроволновка", "microwave"),
        NameRule(listOf("toaster"), "Toaster", "Тостер", "toaster"),
        NameRule(listOf("hammer"), "Hammer", "Молоток", "hammer"),
        NameRule(listOf("screwdriver"), "Screwdriver", "Отвёртка", "screwdriver"),
        NameRule(listOf("rubber eraser"), "Eraser", "Ластик", "eraser"),
        NameRule(listOf("printer"), "Printer", "Принтер", "printer"),
        NameRule(listOf("bicycle", "mountain bike"), "Bicycle", "Велосипед", "bicycle"),
        NameRule(listOf("orange", "banana", "apple", "lemon", "pineapple", "strawberry"), "Fruit", "Фрукт", "fruit"),
        NameRule(listOf("bowl"), "Bowl", "Миска", "bowl"),
        NameRule(listOf("stapler"), "Stapler", "Степлер", "stapler"),
        NameRule(listOf("binder"), "Folder", "Папка", "folder"),
        NameRule(listOf("mouse", "rodent"), "Mouse", "Мышь", "mouse_animal"),
        // Common ML Kit labels
        NameRule(listOf("drinkware", "tableware", "dishware"), "Tableware", "Посуда", "tableware"),
        NameRule(listOf("flowerpot", "houseplant"), "Houseplant", "Комнатное растение", "plant"),
        NameRule(listOf("couch", "sofa"), "Sofa", "Диван", "sofa"),
        NameRule(listOf("jewellery", "jewelry", "bracelet", "necklace", "ring"), "Jewelry", "Украшение", "jewelry"),
        NameRule(listOf("jeans", "denim", "trousers", "pants"), "Jeans", "Джинсы", "jeans"),
        NameRule(listOf("shirt", "t-shirt", "clothing", "sweater"), "Clothing", "Одежда", "clothing"),
        NameRule(listOf("telephone", "mobile phone"), "Smartphone", "Смартфон", "phone"),
        NameRule(listOf("selfie", "person", "face", "hairstyle", "portrait"), "Portrait", "Портрет", "portrait"),
        NameRule(listOf("food", "dish", "cuisine", "snack", "dessert"), "Food", "Еда", "food"),
        NameRule(listOf("household", "бытов"), "Household Item", "Бытовой предмет", "household"),
        // Phones last — ImageNet: cellular telephone, dial telephone, pay-phone
        NameRule(listOf("smartphone"), "Smartphone", "Смартфон", "phone"),
        NameRule(listOf("cellular telephone", "dial telephone", "pay-phone", "mobile phone", "cell phone", "iphone"), "Smartphone", "Смартфон", "phone"),
        NameRule(listOf("hand-held computer", "ipod"), "Smartphone", "Смартфон", "phone")
    )

    fun fallbackLabels(photoPath: String, locale: String): List<ObjectLabel> {
        val text = if (locale == "en") "household item" else "бытовой предмет"
        return listOf(ObjectLabel(text = text, confidence = 0.28f))
    }

    fun canonicalKey(text: String, locale: String): String? {
        val lower = text.lowercase()
        for (rule in nameRules) {
            if (lower == rule.en.lowercase() || lower == rule.ru.lowercase()) return rule.key
            if (rule.hints.any { hint -> labelMatchesHint(lower, hint) }) return rule.key
        }
        return null
    }

    fun displayName(key: String, locale: String): String {
        val rule = nameRules.firstOrNull { it.key == key }
        return if (locale == "en") rule?.en ?: formatName(key) else rule?.ru ?: formatName(key)
    }

    fun hintForKey(key: String, locale: String): String? {
        val rule = nameRules.firstOrNull { it.key == key } ?: return null
        return if (locale == "en") "Find: ${rule.en}" else "Найди: ${rule.ru.lowercase()}"
    }

    private fun matchNameRule(labelText: String): NameRule? {
        val lower = labelText.lowercase().trim()
        return nameRules.firstOrNull { rule ->
            rule.hints.any { hint -> labelMatchesHint(lower, hint) }
        }
    }

    private fun labelMatchesHint(labelLower: String, hint: String): Boolean {
        if (hint.contains(" ")) return labelLower.contains(hint)
        return labelLower == hint ||
            Regex("\\b${Regex.escape(hint)}\\b").containsMatchIn(labelLower)
    }

    fun generate(
        labels: List<ObjectLabel>,
        locale: String,
        photoPath: String
    ): CollectibleCard {
        val isEn = locale == "en"
        val rule = bestRule(labels)
        val rarity = RarityEvaluator.evaluate(labels, rule?.key, photoPath)
        val name = resolveName(labels, locale, rule)
        val type = categoryForKey(rule?.key, isEn) ?: mapType(labels, locale)
        val cp = cpForRarity(rarity, labels)
        val attack = statForRarity(rarity, labels, isAttack = true)
        val defense = statForRarity(rarity, labels, isAttack = false)
        val description = buildDescription(labels, name, type, rarity, locale)
        val aiNote = buildAiNote(name, rarity, locale)
        val skills = buildSkills(name, type, locale, labels)

        return CollectibleCard(
            name = name,
            description = description,
            rarity = rarity,
            type = type,
            cp = cp,
            attack = attack,
            defense = defense,
            photoPath = photoPath,
            isAiGenerated = true,
            aiNote = aiNote,
            skills = skills
        )
    }

    private fun bestRule(labels: List<ObjectLabel>): NameRule? =
        ObjectRecognizer.rankLabels(labels).firstNotNullOfOrNull { matchNameRule(it.text) }

    private fun resolveName(labels: List<ObjectLabel>, locale: String, rule: NameRule?): String {
        val isEn = locale == "en"
        if (rule != null) return if (isEn) rule.en else rule.ru

        val best = ObjectRecognizer.pickBestLabel(labels)
        val source = best?.text ?: labels.firstOrNull()?.text.orEmpty()

        if (source.isBlank()) return if (isEn) "Object" else "Предмет"
        return formatName(source)
    }

    /** Deterministic category from the resolved object key (no fragile substring scan). */
    private fun categoryForKey(key: String?, isEn: Boolean): String? = when (key) {
        "laptop", "keyboard", "mouse", "monitor", "tv", "phone", "tablet", "printer",
        "charger", "powerbank", "camera", "headphone", "microphone", "speaker",
        "controller", "remote", "flashlight", "fridge", "microwave", "toaster" ->
            if (isEn) "Electronics" else "Электроника"

        "mug", "glass", "bottle", "plate", "bowl", "cutlery", "pan", "tableware" ->
            if (isEn) "Kitchenware" else "Посуда"

        "fruit", "food" ->
            if (isEn) "Food & Drink" else "Еда и напитки"

        "book", "pen", "pencil", "eraser", "stapler", "folder", "scissors" ->
            if (isEn) "Stationery" else "Канцелярия"

        "plant", "flower" ->
            if (isEn) "Nature" else "Природа"

        "dog", "cat", "mouse_animal" ->
            if (isEn) "Animals" else "Животные"

        "chair", "table", "lamp", "sofa", "pillow", "vase", "candle", "clock", "watch" ->
            if (isEn) "Furniture & Decor" else "Мебель и декор"

        "shoe", "bag", "wallet", "hat", "glasses", "sock", "jeans", "clothing", "jewelry" ->
            if (isEn) "Clothing" else "Одежда"

        "toy", "guitar" ->
            if (isEn) "Entertainment" else "Развлечения"

        "hammer", "screwdriver", "key", "umbrella" ->
            if (isEn) "Tools" else "Инструменты"

        "bicycle" ->
            if (isEn) "Sports" else "Спорт"

        "portrait" ->
            if (isEn) "People" else "Люди"

        else -> null
    }

    private fun buildDescription(
        labels: List<ObjectLabel>,
        name: String,
        type: String,
        rarity: Rarity,
        locale: String
    ): String {
        val detail = labels.take(3).joinToString(", ") { it.text }
        val confidence = ((labels.firstOrNull()?.confidence ?: 0.5f) * 100).toInt()
        return if (locale == "en") {
            "On-device scanner spotted a $name ($type) with ${confidence}% confidence. " +
                rarityReasonEn(rarity, labels) +
                if (detail.isNotBlank()) " Detected traits: $detail." else ""
        } else {
            "Локальный сканер распознал: $name ($type) с уверенностью ${confidence}%. " +
                rarityReasonRu(rarity, labels) +
                if (detail.isNotBlank()) " Признаки: $detail." else ""
        }
    }

    private fun buildAiNote(name: String, rarity: Rarity, locale: String): String {
        val pool = if (locale == "en") {
            when (rarity) {
                Rarity.LEGENDARY -> listOf("Jackpot find!", "This is legendary!", "Wow, a trophy!")
                Rarity.EPIC -> listOf("Epic catch!", "Rare vibe!", "Love this one!")
                Rarity.RARE -> listOf("Nice $name!", "Solid find!", "Pretty cool!")
                Rarity.UNCOMMON -> listOf("Good eye!", "Neat $name!", "Not bad at all!")
                Rarity.COMMON -> listOf("Everyday hero!", "Classic $name!", "Still counts!")
            }
        } else {
            when (rarity) {
                Rarity.LEGENDARY -> listOf("Джекпот!", "Легендарная находка!", "Вот это трофей!")
                Rarity.EPIC -> listOf("Эпичная штука!", "Редкая вещь!", "Обожаю такое!")
                Rarity.RARE -> listOf("Крутой $name!", "Отличная находка!", "Класс!")
                Rarity.UNCOMMON -> listOf("Хороший глаз!", "Заметный $name!", "Неплохо!")
                Rarity.COMMON -> listOf("Бытовой герой!", "Классика — $name!", "Тоже считается!")
            }
        }
        return pool[abs(name.hashCode()) % pool.size]
    }

    private fun buildSkills(
        name: String,
        type: String,
        locale: String,
        labels: List<ObjectLabel>
    ): List<CardSkill> {
        val bonus = ((labels.firstOrNull()?.confidence ?: 0.5f) * 10).toInt()
        val rule = bestRule(labels)
        return ObjectSkillCatalog.skillsForKey(rule?.key, locale, bonus)
    }

    private fun cpForRarity(rarity: Rarity, labels: List<ObjectLabel>): Int {
        val base = when (rarity) {
            Rarity.COMMON -> 120
            Rarity.UNCOMMON -> 450
            Rarity.RARE -> 1100
            Rarity.EPIC -> 1900
            Rarity.LEGENDARY -> 2700
        }
        val confidenceBonus = ((labels.firstOrNull()?.confidence ?: 0.5f) * 200).toInt()
        return (base + confidenceBonus).coerceIn(10, 3000)
    }

    private fun statForRarity(rarity: Rarity, labels: List<ObjectLabel>, isAttack: Boolean): Int {
        val base = when (rarity) {
            Rarity.COMMON -> 40
            Rarity.UNCOMMON -> 80
            Rarity.RARE -> 130
            Rarity.EPIC -> 190
            Rarity.LEGENDARY -> 250
        }
        val mod = if (isAttack) 15 else 10
        val labelBonus = labels.take(2).sumOf { (it.confidence * mod).toInt() }
        return (base + labelBonus).coerceIn(1, 300)
    }

    private fun formatName(label: String): String =
        label.split(" ").joinToString(" ") { word ->
            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }

    private fun rarityReasonRu(rarity: Rarity, labels: List<ObjectLabel>): String = when (rarity) {
        Rarity.COMMON -> "Бытовая вещь — встречается в каждом доме."
        Rarity.UNCOMMON -> "Заметная находка — не у всех под рукой."
        Rarity.RARE -> "Ценный или редкий в быту предмет."
        Rarity.EPIC -> "Выдающаяся вещь — попадается нечасто."
        Rarity.LEGENDARY -> "Трофейная находка — настоящая редкость!"
    }

    private fun rarityReasonEn(rarity: Rarity, labels: List<ObjectLabel>): String = when (rarity) {
        Rarity.COMMON -> "An everyday item — found in almost every home."
        Rarity.UNCOMMON -> "A notable find — not everyone has one handy."
        Rarity.RARE -> "A valuable or uncommon item in daily life."
        Rarity.EPIC -> "An outstanding object — rarely spotted."
        Rarity.LEGENDARY -> "A trophy find — truly exceptional!"
    }

    private fun mapType(labels: List<ObjectLabel>, locale: String): String {
        val lower = labels.joinToString(" ") { it.text }.lowercase()
        val isEn = locale == "en"
        return when {
            lower.contains("food") || lower.contains("fruit") || lower.contains("drink") ||
                lower.contains("coffee") || lower.contains("cup") || lower.contains("mug") ->
                if (isEn) "Food & Drink" else "Еда и напитки"
            lower.contains("phone") || lower.contains("computer") || lower.contains("laptop") ||
                lower.contains("electronic") || lower.contains("screen") || lower.contains("tablet") ->
                if (isEn) "Electronics" else "Электроника"
            lower.contains("plant") || lower.contains("flower") || lower.contains("tree") ||
                lower.contains("animal") || lower.contains("dog") || lower.contains("cat") ->
                if (isEn) "Nature" else "Природа"
            lower.contains("book") || lower.contains("paper") || lower.contains("pen") ->
                if (isEn) "Stationery" else "Канцелярия"
            lower.contains("chair") || lower.contains("table") || lower.contains("furniture") ->
                if (isEn) "Furniture" else "Мебель"
            lower.contains("clothing") || lower.contains("shoe") || lower.contains("bag") ->
                if (isEn) "Clothing" else "Одежда"
            lower.contains("toy") || lower.contains("game") ->
                if (isEn) "Entertainment" else "Развлечения"
            else -> if (isEn) "Object" else "Предмет"
        }
    }
}
