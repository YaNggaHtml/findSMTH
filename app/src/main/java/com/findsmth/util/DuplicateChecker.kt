package com.findsmth.util

import com.findsmth.domain.model.CollectibleCard

data class DuplicateCheckResult(
    val isDuplicate: Boolean,
    val matchedName: String?
)

object DuplicateChecker {

    /**
     * Duplicate = same resolved card name or same object category key.
     * Raw ML Kit labels are NOT used (they often contain ghost "Mobile phone").
     */
    fun check(
        labels: List<ObjectLabel>,
        newCard: CollectibleCard,
        existingCards: List<CollectibleCard>,
        locale: String
    ): DuplicateCheckResult {
        if (existingCards.isEmpty()) return DuplicateCheckResult(false, null)

        val newNameNorm = normalize(newCard.name)
        val newKey = LocalCardGenerator.canonicalKey(newCard.name, locale)

        for (existing in existingCards) {
            val existingNameNorm = normalize(existing.name)
            if (newNameNorm.isNotBlank() && newNameNorm == existingNameNorm) {
                return DuplicateCheckResult(true, existing.name)
            }

            val existingKey = LocalCardGenerator.canonicalKey(existing.name, locale)
            if (newKey != null && newKey == existingKey) {
                return DuplicateCheckResult(true, existing.name)
            }
        }

        return DuplicateCheckResult(false, null)
    }

    private fun normalize(text: String): String =
        text.lowercase()
            .replace(Regex("[^a-zа-яё0-9\\s-]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
}
