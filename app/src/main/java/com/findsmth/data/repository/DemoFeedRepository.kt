package com.findsmth.data.repository

import com.findsmth.domain.model.CardSkill
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.FeedDiscovery
import com.findsmth.domain.model.Rarity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class DemoFeedRepository : FeedRepository {

    private val discoveries = listOf(
        discovery(
            id = "1",
            userName = "Алексей",
            userHandle = "cosmos_hunter",
            name = "Кружка",
            description = "Керамическая кружка с потёртой ручкой. Идеальна для утреннего кофе в космосе.",
            rarity = Rarity.COMMON,
            type = "Посуда",
            cp = 420,
            attack = 45,
            defense = 120,
            imageSeed = "mug",
            hoursAgo = 1,
            aiNote = "Классная кружка!",
            skills = listOf(CardSkill("Прочность", 48), CardSkill("Объём", 44))
        ),
        discovery(
            id = "2",
            userName = "Мария",
            userHandle = "star_walker",
            name = "Винтажный ключ",
            description = "Старинный латунный ключ. Кажется, он открывает что-то важное.",
            rarity = Rarity.RARE,
            type = "Артефакт",
            cp = 1840,
            attack = 95,
            defense = 160,
            imageSeed = "key",
            hoursAgo = 3,
            aiNote = "Вот это тайна!",
            skills = listOf(CardSkill("Точность", 50), CardSkill("Твёрдость", 46))
        ),
        discovery(
            id = "3",
            userName = "Дмитрий",
            userHandle = "nebula_kid",
            name = "Книга",
            description = "Потрётая книга с закладкой на середине. Пахнет старыми страницами.",
            rarity = Rarity.UNCOMMON,
            type = "Знание",
            cp = 780,
            attack = 60,
            defense = 90,
            imageSeed = "book",
            hoursAgo = 5,
            skills = listOf(CardSkill("Знание", 50), CardSkill("Вес", 44))
        ),
        discovery(
            id = "4",
            userName = "Анна",
            userHandle = "lunar_finder",
            name = "Наушники",
            description = "Беспроводные наушники с мягкими амбушюрами. Звук чистый, как звёздная тишина.",
            rarity = Rarity.UNCOMMON,
            type = "Техника",
            cp = 920,
            attack = 70,
            defense = 110,
            imageSeed = "headphones",
            hoursAgo = 8,
            skills = listOf(CardSkill("Изоляция", 48), CardSkill("Низы", 46))
        ),
        discovery(
            id = "5",
            userName = "Игорь",
            userHandle = "void_collector",
            name = "Наручные часы",
            description = "Механические часы с потрескавшимся стеклом. Всё ещё идут точно.",
            rarity = Rarity.EPIC,
            type = "Время",
            cp = 2650,
            attack = 140,
            defense = 200,
            imageSeed = "watch",
            hoursAgo = 12
        ),
        discovery(
            id = "6",
            userName = "София",
            userHandle = "orbit_scout",
            name = "Фикус",
            description = "Зелёное растение в белом горшке. Добавляет жизни любому уголку.",
            rarity = Rarity.COMMON,
            type = "Природа",
            cp = 510,
            attack = 35,
            defense = 150,
            imageSeed = "plant",
            hoursAgo = 18
        ),
        discovery(
            id = "7",
            userName = "Максим",
            userHandle = "pixel_hunter",
            name = "Геймпад",
            description = "Игровой контроллер с потёртыми стиками. Видно, что им много играли.",
            rarity = Rarity.RARE,
            type = "Игры",
            cp = 1560,
            attack = 180,
            defense = 95,
            imageSeed = "gamepad",
            hoursAgo = 24,
            skills = listOf(CardSkill("Реакция", 62), CardSkill("Точность", 55))
        ),
        discovery(
            id = "8",
            userName = "Елена",
            userHandle = "stardust_queen",
            name = "Зеркало",
            description = "Овальное зеркало в деревянной раме. Отражает свет как лунная поверхность.",
            rarity = Rarity.UNCOMMON,
            type = "Декор",
            cp = 690,
            attack = 50,
            defense = 130,
            imageSeed = "mirror",
            hoursAgo = 36
        ),
        discovery(
            id = "9",
            userName = "Павел",
            userHandle = "comet_rider",
            name = "Велозамок",
            description = "Надёжный металлический замок. Защищает транспорт лучше любого щита.",
            rarity = Rarity.COMMON,
            type = "Защита",
            cp = 380,
            attack = 30,
            defense = 180,
            imageSeed = "lock",
            hoursAgo = 48
        ),
        discovery(
            id = "10",
            userName = "Катя",
            userHandle = "galaxy_snap",
            name = "Рыжий кот",
            description = "Пушистый рыжий кот с золотистыми глазами. Легендарная находка дня!",
            rarity = Rarity.LEGENDARY,
            type = "Животное",
            cp = 3200,
            attack = 220,
            defense = 180,
            imageSeed = "cat",
            hoursAgo = 52,
            aiNote = "Котик — топ находка!",
            skills = listOf(CardSkill("Ловкость", 52), CardSkill("Когти", 48))
        ),
        discovery(
            id = "11",
            userName = "Nikita",
            userHandle = "orbit_lens",
            name = "Camera",
            description = "Compact mirrorless camera with a scratched lens cap. Still shoots sharp frames.",
            rarity = Rarity.EPIC,
            type = "Tech",
            cp = 2410,
            attack = 160,
            defense = 140,
            imageSeed = "camera",
            hoursAgo = 60
        ),
        discovery(
            id = "12",
            userName = "Юля",
            userHandle = "moonlight_snap",
            name = "Свеча",
            description = "Восковая свеча в стеклянном стакане. Мягкий свет для ночных открытий.",
            rarity = Rarity.COMMON,
            type = "Уют",
            cp = 290,
            attack = 20,
            defense = 60,
            imageSeed = "candle",
            hoursAgo = 72
        )
    )

    override fun getDiscoveries(): Flow<List<FeedDiscovery>> = flowOf(discoveries)

    override suspend fun getDiscoveryById(id: String): FeedDiscovery? =
        discoveries.find { it.id == id }

    private fun discovery(
        id: String,
        userName: String,
        userHandle: String,
        name: String,
        description: String,
        rarity: Rarity,
        type: String,
        cp: Int,
        attack: Int,
        defense: Int,
        imageSeed: String,
        hoursAgo: Int,
        aiNote: String = "Крутой $name!",
        skills: List<CardSkill> = listOf(
            CardSkill("Хватка", 40),
            CardSkill("Удар", 36)
        )
    ): FeedDiscovery {
        val now = System.currentTimeMillis()
        return FeedDiscovery(
            id = id,
            userName = userName,
            userHandle = userHandle,
            card = CollectibleCard(
                id = id.hashCode().toLong(),
                name = name,
                description = description,
                rarity = rarity,
                type = type,
                cp = cp,
                attack = attack,
                defense = defense,
                photoPath = imageUrl(imageSeed),
                createdAt = now - hoursAgo * 60L * 60L * 1000L,
                isAiGenerated = true,
                aiNote = aiNote,
                skills = skills
            ),
            discoveredAt = now - hoursAgo * 60L * 60L * 1000L
        )
    }

    private fun imageUrl(seed: String): String =
        "https://picsum.photos/seed/findsmth-$seed/480/480"
}
