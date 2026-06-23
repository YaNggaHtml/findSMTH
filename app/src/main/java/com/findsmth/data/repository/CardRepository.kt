package com.findsmth.data.repository

import com.findsmth.BuildConfig
import com.findsmth.data.local.CardDao
import com.findsmth.data.local.toDomain
import com.findsmth.data.local.toEntity
import com.findsmth.data.sync.CollectionSync
import com.findsmth.domain.model.CollectibleCard
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class CardRepository(
    private val cardDao: CardDao,
    private val cloudSync: CollectionSync?,
    private val serverUidProvider: (() -> String?)? = null
) {

    fun getAllCards(): Flow<List<CollectibleCard>> =
        cardDao.getAllCards().map { entities -> entities.map { it.toDomain() } }

    suspend fun getCardById(id: Long): CollectibleCard? =
        cardDao.getCardById(id)?.toDomain()

    suspend fun saveCard(card: CollectibleCard): Long {
        val withSyncId = if (card.syncId.isBlank()) {
            card.copy(syncId = UUID.randomUUID().toString())
        } else {
            card
        }
        val id = cardDao.insert(withSyncId.toEntity())
        val saved = withSyncId.copy(id = id)
        uploadIfSignedIn(saved)
        return id
    }

    suspend fun deleteCards(ids: List<Long>) {
        if (ids.isEmpty()) return
        val sync = cloudSync
        val uid = resolveUid()
        if (sync != null && uid != null) {
            for (id in ids) {
                val card = cardDao.getCardById(id)?.toDomain()
                if (card != null && card.syncId.isNotBlank()) {
                    sync.deleteCard(uid, card.syncId)
                }
            }
        }
        cardDao.deleteByIds(ids)
    }

    private suspend fun uploadIfSignedIn(card: CollectibleCard) {
        val sync = cloudSync ?: return
        val uid = resolveUid() ?: return
        sync.uploadCard(uid, card)
    }

    private fun resolveUid(): String? {
        serverUidProvider?.invoke()?.let { return it }
        if (BuildConfig.FIREBASE_ENABLED) {
            return FirebaseAuth.getInstance().currentUser?.uid
        }
        return null
    }
}
