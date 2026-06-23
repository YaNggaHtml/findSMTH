package com.findsmth.data.ai

import android.graphics.BitmapFactory
import com.findsmth.domain.model.CollectibleCard
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.ImagePart
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class NanoAiService {

    private val model by lazy { Generation.getClient() }

    suspend fun checkStatus(): Int = withContext(Dispatchers.IO) {
        runCatching { model.checkStatus() }.getOrDefault(FeatureStatus.UNAVAILABLE)
    }

    suspend fun isReady(): Boolean = checkStatus() == FeatureStatus.AVAILABLE

    fun downloadModel(): Flow<DownloadStatus> = model.download()

    suspend fun warmup() = withContext(Dispatchers.IO) {
        if (isReady()) {
            runCatching { model.warmup() }
        }
    }

    suspend fun generateCard(
        photoPath: String,
        objectDescription: String,
        primaryHint: String,
        objectName: String,
        locale: String
    ): CollectibleCard = withContext(Dispatchers.IO) {
        if (!isReady()) {
            throw CardGenerationException("NANO_UNAVAILABLE", null)
        }

        val file = File(photoPath)
        if (!file.exists()) throw CardGenerationException("PHOTO_NOT_FOUND", null)

        val bitmap = BitmapFactory.decodeFile(photoPath)
            ?: throw CardGenerationException("PHOTO_NOT_FOUND", null)

        try {
            val prompt = CardPrompts.buildEnrichmentPrompt(
                objectName = objectName,
                objectDescription = objectDescription,
                primaryHint = primaryHint,
                locale = locale
            )
            val response = model.generateContent(
                generateContentRequest(ImagePart(bitmap), TextPart(prompt)) {
                    temperature = 0.35f
                    topK = 32
                    maxOutputTokens = 512
                }
            )
            val text = response.candidates.firstOrNull()?.text.orEmpty()
            if (text.isBlank()) throw CardGenerationException("EMPTY_RESPONSE", null)
            CardJsonParser.parseCard(text, locale, photoPath)
        } finally {
            bitmap.recycle()
        }
    }
}
