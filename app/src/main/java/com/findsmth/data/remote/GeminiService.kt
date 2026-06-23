package com.findsmth.data.remote

import com.findsmth.domain.model.CollectibleCard
import com.findsmth.util.LocalCardGenerator
import com.findsmth.util.ObjectLabel
import com.findsmth.util.RarityEvaluator
import com.findsmth.domain.model.CardSkill
import com.findsmth.domain.model.Rarity
import com.findsmth.domain.skill.ObjectSkillCatalog
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class GeminiService {

    private val gson = Gson()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val models = listOf(
        "gemini-2.5-flash",
        "gemini-2.0-flash",
        "gemini-2.0-flash-lite"
    )

    suspend fun testConnection(apiKey: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            callApi(
                model = "gemini-2.5-flash",
                apiKey = apiKey,
                prompt = "Reply with one word: OK"
            )
        }
    }

    suspend fun generateCard(
        apiKey: String,
        objectDescription: String,
        primaryHint: String,
        imageBase64: String,
        locale: String,
        photoPath: String,
        onStep: suspend (String) -> Unit = {}
    ): CollectibleCard = withContext(Dispatchers.IO) {
        generateCardWithReasoning(
            apiKey = apiKey,
            objectDescription = objectDescription,
            primaryHint = primaryHint,
            imageBase64 = imageBase64,
            locale = locale,
            photoPath = photoPath,
            onStep = onStep
        )
    }

    /**
     * Multi-step chain-of-thought: observe → explain → verify → create card.
     * Slower but significantly more accurate than a single prompt.
     */
    private suspend fun generateCardWithReasoning(
        apiKey: String,
        objectDescription: String,
        primaryHint: String,
        imageBase64: String,
        locale: String,
        photoPath: String,
        onStep: suspend (String) -> Unit
    ): CollectibleCard = withContext(Dispatchers.IO) {
        val languageName = if (locale == "en") "English" else "Russian"
        val model = models.first()

        // Step 1 — What do you see?
        onStep("THINK_SEE")
        val observePrompt = """
            Look carefully at the PHOTO. Scanner hints: $objectDescription
            List every distinct real-world object you can identify.
            Return ONLY JSON in $languageName:
            {"objects":[{"name":"simple object name","confidence":0.0-1.0,"detail":"one visible trait"}],"scene":"brief scene description"}
            Rules: use everyday names (Coffee mug, Keyboard, Book). No fantasy words. Be specific.
        """.trimIndent()
        val observeJson = extractJson(callApi(model, apiKey, observePrompt, imageBase64))
        val observation = gson.fromJson(observeJson, ObserveJson::class.java)

        // Step 2 — Why is this the main object?
        onStep("THINK_WHY")
        val objectsSummary = observation.objects.orEmpty().joinToString("; ") {
            "${it.name} (${(it.confidence * 100).toInt()}%): ${it.detail}"
        }
        val whyPrompt = """
            PHOTO analysis so far:
            Scene: ${observation.scene}
            Objects seen: $objectsSummary
            Scanner top hint: $primaryHint

            Which ONE object is the MAIN subject of this photo? Explain WHY.
            Reject alternatives that are background or wrong.
            Return ONLY JSON in $languageName:
            {"primary":"object name","reason":"why this is the main object","rejected":[{"name":"...","why":"..."}]}
        """.trimIndent()
        val whyJson = extractJson(callApi(model, apiKey, whyPrompt, imageBase64))
        val decision = gson.fromJson(whyJson, WhyJson::class.java)

        // Step 3 — Verify the choice
        onStep("THINK_CHECK")
        val verifyPrompt = """
            You chose "${decision.primary}" because: ${decision.reason}
            Look at the PHOTO again. Is this correct?
            Return ONLY JSON in $languageName:
            {"confirmed":true|false,"object":"final object name","evidence":"visible proof in photo","correction":"if not confirmed, what is it instead"}
        """.trimIndent()
        val verifyJson = extractJson(callApi(model, apiKey, verifyPrompt, imageBase64))
        val verification = gson.fromJson(verifyJson, VerifyJson::class.java)

        val finalObject = when {
            verification.confirmed -> verification.objectName.ifBlank { decision.primary }
            verification.correction.isNotBlank() -> verification.correction
            else -> decision.primary
        }

        // Step 4 — Create the card
        onStep("THINK_DECIDE")
        val card = generateCardFromContext(
            apiKey = apiKey,
            imageBase64 = imageBase64,
            locale = locale,
            photoPath = photoPath,
            finalObject = finalObject,
            reasoning = buildString {
                append("Scene: ${observation.scene}. ")
                append("Reason: ${decision.reason}. ")
                append("Evidence: ${verification.evidence}")
            }
        )
        card
    }

    private suspend fun generateCardFromContext(
        apiKey: String,
        imageBase64: String,
        locale: String,
        photoPath: String,
        finalObject: String,
        reasoning: String
    ): CollectibleCard {
        val languageName = if (locale == "en") "English" else "Russian"
        val forbidden = if (locale == "en") {
            "shard, artifact, entity, unidentified, ancient relic, mysterious fragment"
        } else {
            "осколок, артефакт, сущность, неопознанный, древняя реликвия, тайный осколок"
        }

        val prompt = """
            The verified object in the PHOTO is: $finalObject
            AI reasoning: $reasoning

            Create a collectible card for this REAL object.
            Return ONLY JSON:
            {"name":"...","description":"...","rarity":"COMMON|UNCOMMON|RARE|EPIC|LEGENDARY","type":"...","cp":123,"attack":45,"defense":60,"aiNote":"...","skills":[{"name":"...","value":45},{"name":"...","value":30}]}

            name: simple everyday name in $languageName, must be "$finalObject" or its direct translation
            FORBIDDEN in name: $forbidden
            description: 2 accurate sentences in $languageName, playful tone
            rarity: (ignored — computed locally from object type)
            aiNote: short excited reaction in $languageName (3-10 words)
            skills: exactly 2 PHYSICAL duel stats for this object in $languageName, values 15-85
            FORBIDDEN skills: cuteness, coziness, warmth, comfort, vibe, charm, magic, милота, уют, вайб
            Examples: mug → Durability+Capacity; phone → Speed+Signal; book → Knowledge+Weight
        """.trimIndent()

        var lastError: GeminiException? = null
        for (model in models) {
            try {
                val text = callApi(model, apiKey, prompt, imageBase64)
                val json = extractJson(text)
                val parsed = gson.fromJson(json, CardJsonResponse::class.java)
                val name = sanitizeName(parsed.name.trim().ifBlank { finalObject }, locale)
                val skills = sanitizeSkills(parsed.skills, locale, name, parsed.type)
                val objectKey = LocalCardGenerator.canonicalKey(name, locale)
                    ?: LocalCardGenerator.canonicalKey(finalObject, locale)
                val rarity = RarityEvaluator.evaluate(
                    labels = listOf(ObjectLabel(finalObject, 0.85f)),
                    objectKey = objectKey,
                    photoPath = photoPath
                )
                return CollectibleCard(
                    name = name,
                    description = parsed.description.trim(),
                    rarity = rarity,
                    type = parsed.type.trim(),
                    cp = parsed.cp.coerceIn(10, 3000),
                    attack = parsed.attack.coerceIn(1, 300),
                    defense = parsed.defense.coerceIn(1, 300),
                    photoPath = photoPath,
                    isAiGenerated = true,
                    aiNote = sanitizeAiNote(parsed.aiNote?.trim().orEmpty(), locale, name),
                    skills = skills
                )
            } catch (e: GeminiException) {
                lastError = e
                if (e.code in listOf("QUOTA_EXCEEDED", "API_ERROR", "SERVER_ERROR") && model != models.last()) {
                    continue
                }
                throw e
            }
        }
        throw lastError ?: GeminiException("API_ERROR", "All models failed")
    }

    suspend fun checkForDuplicate(
        apiKey: String,
        imageBase64: String,
        newCard: CollectibleCard,
        existingCards: List<CollectibleCard>,
        objectDescription: String,
        primaryHint: String,
        locale: String
    ): DuplicateCheckResult = withContext(Dispatchers.IO) {
        if (existingCards.isEmpty()) return@withContext DuplicateCheckResult(false, null)

        val languageName = if (locale == "en") "English" else "Russian"
        val collectionJson = existingCards.take(40).joinToString(separator = "\n") { card ->
            "- name: ${card.name}; type: ${card.type}; description: ${card.description.take(120)}"
        }

        val prompt = """
            You are a duplicate detector for a collectible card game.

            The player photographed a NEW object. Scanner hints: $objectDescription
            Most likely object: $primaryHint

            NEW card candidate:
            - name: ${newCard.name}
            - type: ${newCard.type}
            - description: ${newCard.description}

            Player's EXISTING collection ($languageName):
            $collectionJson

            Look at the PHOTO and decide: is this NEW object essentially the SAME kind of item
            as any card already in the collection?

            Rules:
            - isDuplicate = true if the player already has this object type (e.g. second coffee mug, second smartphone, second identical plant species)
            - isDuplicate = false if it is a clearly different object (e.g. mug vs book, rose vs cactus, iPhone vs keyboard)
            - Minor photo differences do NOT matter — same real-world object category = duplicate
            - matchedName = name of the existing collection card that matches (or null if not duplicate)

            Return ONLY JSON:
            {"isDuplicate":true|false,"matchedName":"..."}
        """.trimIndent()

        val text = callApi("gemini-2.5-flash", apiKey, prompt, imageBase64)
        val json = extractJson(text)
        val parsed = gson.fromJson(json, DuplicateCheckJson::class.java)
        DuplicateCheckResult(
            isDuplicate = parsed.isDuplicate,
            matchedName = parsed.matchedName?.trim()?.takeIf { it.isNotBlank() }
        )
    }

    private fun sanitizeSkills(
        raw: List<CardSkillJson>?,
        locale: String,
        objectName: String,
        type: String
    ): List<CardSkill> {
        val parsed = raw.orEmpty()
            .mapNotNull { skill ->
                val name = skill.name.trim()
                if (name.isBlank() || ObjectSkillCatalog.isFluffSkill(name)) null
                else CardSkill(name = name.take(24), value = skill.value.coerceIn(15, 85))
            }
            .distinctBy { it.name.lowercase() }
            .take(2)

        return ObjectSkillCatalog.normalize(parsed, objectName, type, locale)
    }

    private fun sanitizeAiNote(note: String, locale: String, objectName: String): String {
        val trimmed = note.trim().take(80)
        if (trimmed.isNotBlank()) return trimmed
        return if (locale == "en") {
            "Nice $objectName!"
        } else {
            "Крутой $objectName!"
        }
    }

    private fun sanitizeName(name: String, locale: String): String {
        val forbidden = if (locale == "en") {
            listOf("shard", "artifact", "unidentified", "unknown fragment", "mysterious")
        } else {
            listOf("осколок", "артефакт", "неопознан", "неизвестн", "таинствен")
        }
        val lower = name.lowercase()
        if (forbidden.any { lower.contains(it) }) {
            return name.substringAfterLast(" ").ifBlank { name }
        }
        return name
    }

    private fun callApi(
        model: String,
        apiKey: String,
        prompt: String,
        imageBase64: String? = null
    ): String {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"

        val parts = JsonArray().apply {
            add(JsonObject().apply { addProperty("text", prompt) })
            if (!imageBase64.isNullOrBlank()) {
                add(JsonObject().apply {
                    add("inline_data", JsonObject().apply {
                        addProperty("mime_type", "image/jpeg")
                        addProperty("data", imageBase64)
                    })
                })
            }
        }

        val bodyJson = JsonObject().apply {
            add("contents", JsonArray().apply {
                add(JsonObject().apply { add("parts", parts) })
            })
            add("generationConfig", JsonObject().apply {
                addProperty("responseMimeType", "application/json")
            })
        }

        val request = Request.Builder()
            .url(url)
            .post(bodyJson.toString().toRequestBody(jsonMediaType))
            .header("Content-Type", "application/json")
            .build()

        val response = try {
            client.newCall(request).execute()
        } catch (e: IOException) {
            throw GeminiException("NETWORK", e.message ?: "Network error")
        }

        val body = response.body?.string().orEmpty()
        if (!response.isSuccessful) {
            throw parseHttpError(response.code, body)
        }

        val root = JsonParser.parseString(body).asJsonObject
        val text = root.getAsJsonArray("candidates")
            ?.firstOrNull()?.asJsonObject
            ?.getAsJsonObject("content")
            ?.getAsJsonArray("parts")
            ?.firstOrNull()?.asJsonObject
            ?.get("text")?.asString

        if (text.isNullOrBlank()) {
            throw GeminiException("EMPTY_RESPONSE", "No text in Gemini response")
        }
        return text
    }

    private fun parseHttpError(code: Int, body: String): GeminiException {
        val message = runCatching {
            gson.fromJson(body, GeminiErrorResponse::class.java).error?.message
        }.getOrNull().orEmpty()

        val errorCode = when {
            code == 429 || message.contains("quota", ignoreCase = true) -> "QUOTA_EXCEEDED"
            code == 403 || code == 401 || message.contains("API key", ignoreCase = true) -> "INVALID_API_KEY"
            code in 500..599 -> "SERVER_ERROR"
            else -> "API_ERROR"
        }
        return GeminiException(errorCode, message.ifBlank { "HTTP $code" })
    }

    private fun extractJson(text: String): String {
        val trimmed = text.trim()
        if (trimmed.startsWith("{")) return trimmed
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        if (start >= 0 && end > start) return trimmed.substring(start, end + 1)
        throw GeminiException("PARSE_ERROR", "No JSON in response")
    }
}

class GeminiException(val code: String, detail: String?) : Exception(detail)

data class DuplicateCheckResult(
    val isDuplicate: Boolean,
    val matchedName: String?
)
