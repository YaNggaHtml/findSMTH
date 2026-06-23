package com.findsmth.util

/**
 * Ranks TensorFlow Lite / ImageNet labels — prefers specific object names over generic scene tags.
 */
object ObjectRecognizer {

  private val weakGeneric = setOf(
    "background", "web site", "envelope", "packet", "shopping cart", "menu",
    "bookcase", "bookshop", "toyshop", "shoe shop", "restaurant", "library",
    "mosque", "church", "palace", "monastery", "cinema", "theater",
    "street sign", "traffic light", "scoreboard", "crossword", "jigsaw puzzle",
    "mailbag", "packet",
    // ML Kit broad / non-object labels
    "font", "rectangle", "technology", "gadget", "material property", "product",
    "electronic device", "pattern", "design", "close-up", "photograph",
    "photography", "still life photography", "macro photography", "circle",
    "line", "space", "room", "wall", "floor", "art", "metal", "plastic", "wood",
    "azure", "magenta", "peripheral", "output device", "input device"
  )

  /** Phone labels — only trust when clearly dominant. */
  private val phoneLabels = setOf(
    "cellular telephone", "dial telephone", "pay-phone", "hand-held computer", "iPod"
  )

  fun rankLabels(labels: List<ObjectLabel>): List<ObjectLabel> =
    labels.sortedByDescending { scoreLabel(it, labels) }

  fun pickBestLabel(labels: List<ObjectLabel>): ObjectLabel? =
    rankLabels(labels).firstOrNull() ?: labels.maxByOrNull { it.confidence }

  fun scoreLabel(label: ObjectLabel, allLabels: List<ObjectLabel> = emptyList()): Float {
    val lower = label.text.lowercase().trim()
    var score = label.confidence

    if (lower in weakGeneric) score -= 0.35f

    if (lower in phoneLabels) {
      val competitor = allLabels.firstOrNull { other ->
        other !== label &&
          other.text.lowercase() !in phoneLabels &&
          other.confidence >= label.confidence - 0.12f
      }
      if (competitor != null || label.confidence < 0.25f) {
        score -= 0.4f
      }
    }

    if (LocalCardGenerator.canonicalKey(label.text, "en") != null) {
      score += 0.35f
    }

    val wordCount = lower.split(" ", "-", "'").count { it.isNotBlank() }
    if (wordCount >= 2) score += 0.1f

    return score
  }

  fun isCameraNoise(lowerLabel: String): Boolean = false
}
