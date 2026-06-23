package com.findsmth.data.remote

import com.findsmth.data.remote.dto.CardDto
import com.findsmth.data.remote.dto.CardSkillDto
import com.findsmth.data.remote.dto.FeedItemDto
import com.findsmth.data.remote.dto.UserDto
import com.findsmth.domain.model.CardSkill
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.domain.model.DuelOpponent
import com.findsmth.domain.model.FeedDiscovery
import com.findsmth.domain.model.Rarity
import com.findsmth.domain.model.User
import com.findsmth.domain.model.AuthProvider
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class FindSMTHApiClient(
    baseUrl: String,
    private val tokenProvider: () -> String?
) {
    private val normalizedBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

    private val authInterceptor = Interceptor { chain ->
        val token = tokenProvider()
        val request = if (!token.isNullOrBlank()) {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        chain.proceed(request)
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(logging)
        .build()

    val api: FindSMTHApi = Retrofit.Builder()
        .baseUrl(normalizedBase)
        .client(http)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(FindSMTHApi::class.java)

    fun bearer(token: String): String = "Bearer $token"
}

fun CardDto.toCollectibleCard(localId: Long = 0L, localPhotoPath: String = ""): CollectibleCard {
    val path = when {
        localPhotoPath.isNotBlank() -> localPhotoPath
        photoPath.isNotBlank() -> photoPath
        photoUrl.isNotBlank() -> photoUrl
        else -> ""
    }
    return CollectibleCard(
        id = localId,
        syncId = syncId,
        name = name,
        description = description,
        rarity = Rarity.fromString(rarity),
        type = type,
        cp = cp,
        attack = attack,
        defense = defense,
        photoPath = path,
        createdAt = createdAt,
        isAiGenerated = isAiGenerated,
        aiNote = aiNote,
        skills = skills.map { CardSkill(it.name, it.value) }
    )
}

fun UserDto.toServerUser() = User(
    uid = uid,
    email = email,
    displayName = displayName,
    provider = AuthProvider.LOCAL
)

fun CollectibleCard.toApiDto(photoUrl: String = ""): CardDto {
    val remotePhoto = photoUrl.ifBlank {
        if (photoPath.startsWith("http")) photoPath else ""
    }
    return CardDto(
        syncId = syncId,
        name = name,
        description = description,
        rarity = rarity.name,
        type = type,
        cp = cp,
        attack = attack,
        defense = defense,
        photoUrl = remotePhoto,
        photoPath = remotePhoto,
        createdAt = createdAt,
        isAiGenerated = isAiGenerated,
        aiNote = aiNote,
        skills = skills.map { CardSkillDto(it.name, it.value) }
    )
}

private object ApiMappers {
    fun FeedItemDto.toDiscovery(): FeedDiscovery = FeedDiscovery(
        id = id,
        userName = userName,
        userHandle = userHandle,
        card = card.toCollectibleCard(localId = id.hashCode().toLong()),
        discoveredAt = discoveredAt
    )

    fun com.findsmth.data.remote.dto.DuelOpponentDto.toOpponent(): DuelOpponent =
        DuelOpponent(
            displayName = displayName,
            handle = handle,
            deck = deck.mapIndexed { index, dto ->
                dto.toCollectibleCard(localId = (handle.hashCode() + index).toLong())
            }
        )
}

fun FeedItemDto.toFeedDiscovery(): FeedDiscovery = with(ApiMappers) { toDiscovery() }

fun com.findsmth.data.remote.dto.DuelOpponentDto.toDuelOpponent(): DuelOpponent =
    with(ApiMappers) { toOpponent() }
