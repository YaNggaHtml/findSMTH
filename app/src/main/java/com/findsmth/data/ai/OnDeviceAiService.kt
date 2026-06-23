package com.findsmth.data.ai

import com.findsmth.data.remote.GeminiException
import com.findsmth.data.remote.GeminiService
import com.findsmth.domain.model.CollectibleCard
import com.findsmth.util.DuplicateCheckResult
import com.findsmth.util.DuplicateChecker
import com.findsmth.util.ImageLabeler
import com.findsmth.util.ImageUtils
import com.findsmth.util.LocalCardGenerator
import com.findsmth.util.ObjectLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CardGenerationException(val code: String, detail: String? = null) : Exception(detail)

enum class AiEngine {
    CLOUD_GEMINI,
    GEMINI_NANO,
    TFLITE_SCANNER
}

typealias GenerationStatusCallback = suspend (String) -> Unit

/**
 * Cloud Gemini when user opts in with their API key.
 * Offline scanner uses multi-step deliberation before answering.
 */
class OnDeviceAiService(
    private val geminiService: GeminiService,
    private val nanoAiService: NanoAiService
) {

    suspend fun willUseNano(): Boolean = nanoAiService.isReady()

    suspend fun nanoStatus(): Int = nanoAiService.checkStatus()

    suspend fun scanAndGenerateCard(
        photoPath: String,
        locale: String,
        apiKey: String,
        useCloudAi: Boolean,
        onStatus: GenerationStatusCallback = {}
    ): Triple<List<ObjectLabel>, CollectibleCard, AiEngine> = withContext(Dispatchers.IO) {
        val key = apiKey.trim()

        if (useCloudAi && key.length >= 20) {
            try {
                return@withContext generateViaCloud(photoPath, locale, key, onStatus)
            } catch (e: GeminiException) {
                when (e.code) {
                    "INVALID_API_KEY" -> throw CardGenerationException("INVALID_API_KEY", e.message)
                    "NETWORK" -> throw CardGenerationException("NETWORK", e.message)
                    "QUOTA_EXCEEDED" -> throw CardGenerationException("QUOTA_EXCEEDED", e.message)
                    else -> throw CardGenerationException(
                        if (e.code == "EMPTY_RESPONSE" || e.code == "PARSE_ERROR") "API_ERROR" else e.code,
                        e.message
                    )
                }
            }
        }

        generateViaOffline(photoPath, locale, onStatus)
    }

    suspend fun checkDuplicate(
        labels: List<ObjectLabel>,
        newCard: CollectibleCard,
        existingCards: List<CollectibleCard>,
        locale: String,
        apiKey: String,
        photoPath: String,
        usedCloud: Boolean,
        useCloudAi: Boolean,
        onStatus: GenerationStatusCallback = {}
    ): DuplicateCheckResult = withContext(Dispatchers.IO) {
        if (existingCards.isEmpty()) return@withContext DuplicateCheckResult(false, null)

        onStatus("DUPLICATE_CHECK")

        if (usedCloud && useCloudAi && apiKey.trim().length >= 20) {
            try {
                val imageBase64 = ImageUtils.imageToBase64(photoPath)
                val cloud = geminiService.checkForDuplicate(
                    apiKey = apiKey.trim(),
                    imageBase64 = imageBase64,
                    newCard = newCard,
                    existingCards = existingCards,
                    objectDescription = ImageLabeler.labelsToDescription(labels),
                    primaryHint = ImageLabeler.primaryHint(labels),
                    locale = locale
                )
                return@withContext DuplicateCheckResult(cloud.isDuplicate, cloud.matchedName)
            } catch (_: Exception) {
                // Local fallback for duplicate check only
            }
        }

        DuplicateChecker.check(labels, newCard, existingCards, locale)
    }

    private suspend fun generateViaCloud(
        photoPath: String,
        locale: String,
        apiKey: String,
        onStatus: GenerationStatusCallback
    ): Triple<List<ObjectLabel>, CollectibleCard, AiEngine> {
        onStatus("SCANNING")
        val hints = runCatching { ImageLabeler.analyzeTflite(photoPath) }.getOrDefault(emptyList())

        val imageBase64 = ImageUtils.imageToBase64(photoPath)
        val card = geminiService.generateCard(
            apiKey = apiKey,
            objectDescription = ImageLabeler.labelsToDescription(hints),
            primaryHint = ImageLabeler.primaryHint(hints).ifBlank { "object in photo" },
            imageBase64 = imageBase64,
            locale = locale,
            photoPath = photoPath,
            onStep = onStatus
        )
        val labels = hints.ifEmpty { listOf(ObjectLabel(card.name, 0.95f)) }
        return Triple(labels, card, AiEngine.CLOUD_GEMINI)
    }

    private suspend fun generateViaOffline(
        photoPath: String,
        locale: String,
        onStatus: GenerationStatusCallback
    ): Triple<List<ObjectLabel>, CollectibleCard, AiEngine> {
        val labels = try {
            ImageLabeler.deliberateLabels(photoPath, onStatus)
        } catch (e: IllegalStateException) {
            if (e.message?.contains("PHOTO_NOT_FOUND", ignoreCase = true) == true ||
                e.message?.contains("Cannot decode", ignoreCase = true) == true
            ) {
                throw CardGenerationException("PHOTO_NOT_FOUND", e.message)
            }
            LocalCardGenerator.fallbackLabels(photoPath, locale)
        } catch (_: Exception) {
            LocalCardGenerator.fallbackLabels(photoPath, locale)
        }.ifEmpty { LocalCardGenerator.fallbackLabels(photoPath, locale) }

        onStatus("GENERATING")
        val scanResult = ImageLabeler.labelsToDescription(labels)
        val primaryHint = ImageLabeler.primaryHint(labels)
        val baseCard = LocalCardGenerator.generate(labels, locale, photoPath)

        if (nanoAiService.isReady()) {
            onStatus("NANO_EVALUATING")
            try {
                val aiCard = nanoAiService.generateCard(
                    photoPath = photoPath,
                    objectDescription = scanResult,
                    primaryHint = primaryHint,
                    objectName = baseCard.name,
                    locale = locale
                )
                val enriched = CardEnricher.enrichFromAi(baseCard, aiCard, locale)
                return Triple(labels, enriched, AiEngine.GEMINI_NANO)
            } catch (_: Exception) {
                // Offline card is fine
            }
        }

        return Triple(labels, baseCard, AiEngine.TFLITE_SCANNER)
    }
}
