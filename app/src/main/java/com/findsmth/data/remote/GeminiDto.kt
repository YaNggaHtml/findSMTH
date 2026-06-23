package com.findsmth.data.remote

import com.google.gson.annotations.SerializedName

data class GeminiRequest(
    val contents: List<GeminiContent>,
    @SerializedName("generationConfig") val generationConfig: GenerationConfig? = null
)

data class GenerationConfig(
    @SerializedName("responseMimeType") val responseMimeType: String = "application/json"
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String? = null,
    @SerializedName("inline_data") val inlineData: GeminiInlineData? = null
)

data class GeminiInlineData(
    @SerializedName("mime_type") val mimeType: String,
    val data: String
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    val content: GeminiContent?
)

data class GeminiErrorResponse(
    val error: GeminiErrorDetail?
)

data class GeminiErrorDetail(
    val code: Int?,
    val message: String?,
    val status: String?
)

data class CardSkillJson(
    val name: String,
    val value: Int
)

data class CardJsonResponse(
    val name: String,
    val description: String,
    val rarity: String,
    val type: String,
    val cp: Int,
    val attack: Int,
    val defense: Int,
    val aiNote: String? = null,
    val skills: List<CardSkillJson>? = null
)

data class DuplicateCheckJson(
    @SerializedName("isDuplicate") val isDuplicate: Boolean = false,
    @SerializedName("matchedName") val matchedName: String? = null
)

data class ObserveJson(
    val objects: List<ObserveObjectJson>? = null,
    val scene: String = ""
)

data class ObserveObjectJson(
    val name: String = "",
    val confidence: Double = 0.0,
    val detail: String = ""
)

data class WhyJson(
    val primary: String = "",
    val reason: String = "",
    val rejected: List<RejectedObjectJson>? = null
)

data class RejectedObjectJson(
    val name: String = "",
    val why: String = ""
)

data class VerifyJson(
    val confirmed: Boolean = true,
    @SerializedName("object") val objectName: String = "",
    val evidence: String = "",
    val correction: String = ""
)
