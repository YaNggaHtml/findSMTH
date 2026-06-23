package com.findsmth.data.ai

object CardPrompts {

    fun buildEnrichmentPrompt(
        objectName: String,
        objectDescription: String,
        primaryHint: String,
        locale: String
    ): String {
        val languageName = if (locale == "en") "English" else "Russian"
        return """
            The object is ALREADY identified as: $objectName
            Scanner hints: $objectDescription
            Best label: $primaryHint

            Write a collectible card for this EXACT object. Do NOT change the object name.

            Return ONLY JSON:
            {"name":"$objectName","description":"...","rarity":"COMMON|UNCOMMON|RARE|EPIC|LEGENDARY","type":"...","cp":123,"attack":45,"defense":60,"aiNote":"...","skills":[{"name":"...","value":45},{"name":"...","value":30}]}

            Rules:
            - Language: $languageName
            - name MUST be exactly: $objectName
            - description: 2 playful accurate sentences about $objectName
            - rarity: logical for this object
            - aiNote: short sticky-note reaction (3-10 words)
            - skills: 2 physical duel stats for this object, value 15-85
            - FORBIDDEN skills: cuteness, coziness, warmth, comfort, vibe, милота, уют, вайб
        """.trimIndent()
    }

    fun buildCardPrompt(objectDescription: String, primaryHint: String, locale: String): String =
        buildEnrichmentPrompt(primaryHint, objectDescription, primaryHint, locale)
}
