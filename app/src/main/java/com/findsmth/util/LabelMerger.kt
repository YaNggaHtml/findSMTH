package com.findsmth.util

/**
 * Merges label lists from multiple inference passes (e.g. original + flipped photo).
 */
object LabelMerger {

  /**
   * Test-Time Augmentation: averages confidences across multiple inference passes
   * (different crops / flips). Labels absent from a pass count as 0 — this rewards
   * predictions that stay strong across views, improving accuracy.
   */
  fun average(lists: List<List<ObjectLabel>>): List<ObjectLabel> {
    if (lists.isEmpty()) return emptyList()
    val sum = LinkedHashMap<String, Float>()
    for (list in lists) {
      for (label in list) {
        sum[label.text] = (sum[label.text] ?: 0f) + label.confidence
      }
    }
    val passes = lists.size
    return sum.entries
      .map { ObjectLabel(text = it.key, confidence = it.value / passes) }
      .sortedByDescending { it.confidence }
  }

  fun merge(vararg labelLists: List<ObjectLabel>): List<ObjectLabel> {
    val bestByName = linkedMapOf<String, ObjectLabel>()
    for (list in labelLists) {
      for (label in list) {
        val key = label.text.lowercase()
        val existing = bestByName[key]
        if (existing == null || label.confidence > existing.confidence) {
          bestByName[key] = label
        }
      }
    }
    return bestByName.values.sortedByDescending { it.confidence }
  }
}
