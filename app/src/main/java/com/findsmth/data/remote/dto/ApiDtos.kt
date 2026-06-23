package com.findsmth.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AuthRequest(
    val email: String,
    val password: String,
    @SerializedName("displayName") val displayName: String? = null,
    val handle: String? = null
)

data class UserDto(
    val uid: String,
    val email: String,
    @SerializedName("displayName") val displayName: String,
    val handle: String
)

data class AuthResponse(
    val token: String,
    val user: UserDto
)

data class CardSkillDto(
    val name: String,
    val value: Int
)

data class CardDto(
    @SerializedName("syncId") val syncId: String = "",
    val name: String,
    val description: String,
    val rarity: String,
    val type: String,
    val cp: Int,
    val attack: Int,
    val defense: Int,
    @SerializedName("photoUrl") val photoUrl: String = "",
    @SerializedName("photoPath") val photoPath: String = "",
    @SerializedName("createdAt") val createdAt: Long = 0L,
    @SerializedName("updatedAt") val updatedAt: Long = 0L,
    @SerializedName("isAiGenerated") val isAiGenerated: Boolean = false,
    @SerializedName("aiNote") val aiNote: String = "",
    val skills: List<CardSkillDto> = emptyList()
)

data class FeedItemDto(
    val id: String,
    @SerializedName("userName") val userName: String,
    @SerializedName("userHandle") val userHandle: String,
    @SerializedName("discoveredAt") val discoveredAt: Long,
    val card: CardDto
)

data class FeedResponse(
    val items: List<FeedItemDto>,
    @SerializedName("nextCursor") val nextCursor: Long?
)

data class CardsResponse(
    val cards: List<CardDto>
)

data class CardResponse(
    val card: CardDto
)

data class PublishFeedRequest(
    @SerializedName("syncId") val syncId: String
)

data class PublishFeedResponse(
    val id: String,
    @SerializedName("alreadyPublished") val alreadyPublished: Boolean = false
)

data class DuelOpponentDto(
    @SerializedName("displayName") val displayName: String,
    val handle: String,
    val deck: List<CardDto>
)

data class AiGenerateRequest(
    val model: String,
    val prompt: String,
    @SerializedName("imageBase64") val imageBase64: String? = null,
    @SerializedName("mimeType") val mimeType: String = "image/jpeg"
)

data class AiGenerateResponse(
    val text: String
)

data class PhotoUploadResponse(
    @SerializedName("photoUrl") val photoUrl: String,
    @SerializedName("photoPath") val photoPath: String
)
