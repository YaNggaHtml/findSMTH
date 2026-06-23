package com.findsmth.data.sync

import com.findsmth.data.local.CardDao
import com.findsmth.data.local.toDomain
import com.findsmth.data.local.toEntity
import com.findsmth.data.remote.FindSMTHApiClient
import com.findsmth.data.remote.toApiDto
import com.findsmth.data.remote.toCollectibleCard
import com.findsmth.data.remote.dto.PublishFeedRequest
import com.findsmth.domain.model.CollectibleCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.UUID

class ApiCloudSync(
    private val cardDao: CardDao,
    private val apiClient: FindSMTHApiClient,
    private val tokenProvider: () -> String?
) : CollectionSync {

    override suspend fun uploadCard(userId: String, card: CollectibleCard) {
        val token = tokenProvider() ?: return
        val syncId = card.syncId.ifBlank { UUID.randomUUID().toString() }
        val withId = card.copy(syncId = syncId)

        withContext(Dispatchers.IO) {
            val auth = apiClient.bearer(token)
            var photoUrl = if (withId.photoPath.startsWith("http")) withId.photoPath else ""

            apiClient.api.upsertCard(auth, syncId, withId.toApiDto(photoUrl))

            val localFile = withId.photoPath.takeIf { it.isNotBlank() && !it.startsWith("http") }
            if (localFile != null) {
                val file = File(localFile)
                if (file.exists()) {
                    val part = MultipartBody.Part.createFormData(
                        "photo",
                        file.name,
                        file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                    )
                    val uploaded = apiClient.api.uploadPhoto(auth, syncId, part)
                    photoUrl = uploaded.photoUrl
                }
            }

            runCatching {
                apiClient.api.publishToFeed(auth, PublishFeedRequest(syncId))
            }
        }
    }

    override suspend fun uploadAll(userId: String) {
        val cards = cardDao.getAllCardsOnce()
        for (entity in cards) {
            val domain = entity.toDomain()
            val syncId = domain.syncId.ifBlank { UUID.randomUUID().toString() }
            if (domain.syncId.isBlank()) {
                cardDao.insert(entity.copy(syncId = syncId))
            }
            uploadCard(userId, domain.copy(syncId = syncId))
        }
    }

    override suspend fun downloadAndMerge(userId: String): Int = withContext(Dispatchers.IO) {
        val token = tokenProvider() ?: return@withContext 0
        val auth = apiClient.bearer(token)
        val remote = apiClient.api.cards(auth).cards
        var merged = 0

        for (dto in remote) {
            val syncId = dto.syncId
            val cloudCard = dto.toCollectibleCard()
            val local = cardDao.getBySyncId(syncId)

            if (local == null) {
                cardDao.insert(cloudCard.toEntity().copy(photoPath = cloudCard.photoPath))
                merged++
            } else {
                val cloudUpdated = dto.updatedAt
                if (cloudUpdated > local.createdAt) {
                    cardDao.insert(
                        cloudCard.toEntity().copy(
                            id = local.id,
                            photoPath = local.photoPath.ifBlank { cloudCard.photoPath },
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
            uploadCard(userId, updated.toDomain())
        }

        merged
    }

    override suspend fun deleteCard(userId: String, syncId: String) {
        val token = tokenProvider() ?: return
        withContext(Dispatchers.IO) {
            apiClient.api.deleteCard(apiClient.bearer(token), syncId)
        }
    }
}
