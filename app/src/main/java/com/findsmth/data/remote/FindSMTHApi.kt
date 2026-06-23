package com.findsmth.data.remote

import com.findsmth.data.remote.dto.AiGenerateRequest
import com.findsmth.data.remote.dto.AiGenerateResponse
import com.findsmth.data.remote.dto.AuthRequest
import com.findsmth.data.remote.dto.AuthResponse
import com.findsmth.data.remote.dto.CardDto
import com.findsmth.data.remote.dto.CardResponse
import com.findsmth.data.remote.dto.CardsResponse
import com.findsmth.data.remote.dto.DuelOpponentDto
import com.findsmth.data.remote.dto.FeedResponse
import com.findsmth.data.remote.dto.PhotoUploadResponse
import com.findsmth.data.remote.dto.PublishFeedRequest
import com.findsmth.data.remote.dto.PublishFeedResponse
import com.findsmth.data.remote.dto.UserDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface FindSMTHApi {

    @GET("health")
    suspend fun health(): Map<String, Any>

    @POST("v1/auth/register")
    suspend fun register(@Body body: AuthRequest): AuthResponse

    @POST("v1/auth/login")
    suspend fun login(@Body body: AuthRequest): AuthResponse

    @GET("v1/auth/me")
    suspend fun me(@Header("Authorization") authorization: String): Map<String, UserDto>

    @GET("v1/feed")
    suspend fun feed(
        @Query("limit") limit: Int = 20,
        @Query("cursor") cursor: Long? = null
    ): FeedResponse

    @POST("v1/feed")
    suspend fun publishToFeed(
        @Header("Authorization") authorization: String,
        @Body body: PublishFeedRequest
    ): PublishFeedResponse

    @GET("v1/cards")
    suspend fun cards(@Header("Authorization") authorization: String): CardsResponse

    @PUT("v1/cards/{syncId}")
    suspend fun upsertCard(
        @Header("Authorization") authorization: String,
        @Path("syncId") syncId: String,
        @Body body: CardDto
    ): CardResponse

    @DELETE("v1/cards/{syncId}")
    suspend fun deleteCard(
        @Header("Authorization") authorization: String,
        @Path("syncId") syncId: String
    )

    @Multipart
    @POST("v1/cards/{syncId}/photo")
    suspend fun uploadPhoto(
        @Header("Authorization") authorization: String,
        @Path("syncId") syncId: String,
        @Part photo: MultipartBody.Part
    ): PhotoUploadResponse

    @GET("v1/duels/opponent")
    suspend fun duelOpponent(
        @Header("Authorization") authorization: String
    ): DuelOpponentDto

    @POST("v1/ai/generate-content")
    suspend fun generateContent(
        @Header("Authorization") authorization: String,
        @Body body: AiGenerateRequest
    ): AiGenerateResponse
}
