package com.findsmth.data.sync

import com.findsmth.data.local.CardDao
import com.findsmth.data.local.CardEntity
import com.findsmth.data.local.skillsFromJson
import com.findsmth.data.local.skillsToJson
import com.findsmth.data.local.toDomain
import com.findsmth.data.local.toEntity
import com.findsmth.domain.model.CollectibleCard
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CollectionCloudSync(
    private val cardDao: CardDao,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : CollectionSync {

    private fun cardsCollection(uid: String) =
        firestore.collection("users").document(uid).collection("cards")

    override suspend fun uploadCard(uid: String, card: CollectibleCard) {
        val syncId = card.syncId.ifBlank { UUID.randomUUID().toString() }
        val payload = cardToMap(card.copy(syncId = syncId))
        cardsCollection(uid).document(syncId).set(payload, SetOptions.merge()).await()
    }

    override suspend fun uploadAll(uid: String) {
        val cards = cardDao.getAllCardsOnce()
        for (entity in cards) {
            val domain = entity.toDomain()
            val syncId = domain.syncId.ifBlank { UUID.randomUUID().toString() }
            if (domain.syncId.isBlank()) {
                cardDao.insert(entity.copy(syncId = syncId))
            }
            cardsCollection(uid).document(syncId).set(cardToMap(domain.copy(syncId = syncId)), SetOptions.merge()).await()
        }
    }

    override suspend fun downloadAndMerge(uid: String): Int {
        val snapshot = cardsCollection(uid).get().await()
        var merged = 0

        for (doc in snapshot.documents) {
            val syncId = doc.id
            val cloudCard = mapToCard(syncId, doc.data ?: continue) ?: continue
            val local = cardDao.getBySyncId(syncId)

            if (local == null) {
                cardDao.insert(cloudCard.toEntity().copy(photoPath = ""))
                merged++
            } else {
                val cloudUpdatedAt = doc.getLong("updatedAt") ?: cloudCard.createdAt
                if (cloudUpdatedAt > local.createdAt) {
                    cardDao.insert(
                        cloudCard.toEntity().copy(
                            id = local.id,
                            photoPath = local.photoPath,
                            createdAt = local.createdAt
                        )
                    )
                    merged++
                }
            }
        }

        val localCards = cardDao.getAllCardsOnce()
        for (entity in localCards) {
            if (entity.syncId.isNotBlank()) continue
            val syncId = UUID.randomUUID().toString()
            val updated = entity.copy(syncId = syncId)
            cardDao.insert(updated)
            cardsCollection(uid).document(syncId)
                .set(cardToMap(updated.toDomain()), SetOptions.merge())
                .await()
        }

        return merged
    }

    override suspend fun deleteCard(uid: String, syncId: String) {
        if (syncId.isBlank()) return
        cardsCollection(uid).document(syncId).delete().await()
    }

    private fun cardToMap(card: CollectibleCard): Map<String, Any> = mapOf(
        "name" to card.name,
        "description" to card.description,
        "rarity" to card.rarity.name,
        "type" to card.type,
        "cp" to card.cp,
        "attack" to card.attack,
        "defense" to card.defense,
        "createdAt" to card.createdAt,
        "isAiGenerated" to card.isAiGenerated,
        "aiNote" to card.aiNote,
        "skillsJson" to skillsToJson(card.skills),
        "updatedAt" to System.currentTimeMillis()
    )

    private fun mapToCard(syncId: String, data: Map<String, Any>): CollectibleCard? {
        val name = data["name"] as? String ?: return null
        return CollectibleCard(
            syncId = syncId,
            name = name,
            description = data["description"] as? String ?: "",
            rarity = com.findsmth.domain.model.Rarity.fromString(data["rarity"] as? String ?: "COMMON"),
            type = data["type"] as? String ?: "",
            cp = (data["cp"] as? Number)?.toInt() ?: 0,
            attack = (data["attack"] as? Number)?.toInt() ?: 0,
            defense = (data["defense"] as? Number)?.toInt() ?: 0,
            photoPath = "",
            createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
            isAiGenerated = data["isAiGenerated"] as? Boolean ?: false,
            aiNote = data["aiNote"] as? String ?: "",
            skills = skillsFromJson(data["skillsJson"] as? String ?: "[]")
        )
    }
}
