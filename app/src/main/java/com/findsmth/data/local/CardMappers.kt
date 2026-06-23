package com.findsmth.data.local

import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.Rarity

fun CardEntity.toDomain(): CollectibleCard = CollectibleCard(
    id = id,
    syncId = syncId,
    name = name,
    description = description,
    rarity = Rarity.fromString(rarity),
    type = type,
    cp = cp,
    attack = attack,
    defense = defense,
    photoPath = photoPath,
    createdAt = createdAt,
    isAiGenerated = isAiGenerated,
    aiNote = aiNote,
    skills = skillsFromJson(skillsJson)
)

fun CollectibleCard.toEntity(): CardEntity = CardEntity(
    id = id,
    syncId = syncId,
    name = name,
    description = description,
    rarity = rarity.name,
    type = type,
    cp = cp,
    attack = attack,
    defense = defense,
    photoPath = photoPath,
    createdAt = createdAt,
    isAiGenerated = isAiGenerated,
    aiNote = aiNote,
    skillsJson = skillsToJson(skills)
)
