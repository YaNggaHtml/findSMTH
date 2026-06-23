package com.findsmth.data.sync

import com.findsmth.domain.model.CollectibleCard

interface CollectionSync {
    suspend fun uploadCard(userId: String, card: CollectibleCard)
    suspend fun uploadAll(userId: String)
    suspend fun downloadAndMerge(userId: String): Int
    suspend fun deleteCard(userId: String, syncId: String)
}
