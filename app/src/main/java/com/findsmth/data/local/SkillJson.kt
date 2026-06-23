package com.findsmth.data.local

import com.findsmth.domain.model.CardSkill
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private val gson = Gson()
private val skillListType = object : TypeToken<List<CardSkill>>() {}.type

fun skillsToJson(skills: List<CardSkill>): String = gson.toJson(skills)

fun skillsFromJson(json: String): List<CardSkill> {
    if (json.isBlank() || json == "[]") return emptyList()
    return runCatching {
        gson.fromJson<List<CardSkill>>(json, skillListType)
    }.getOrDefault(emptyList())
        .map { CardSkill(name = it.name.trim(), value = it.value.coerceIn(1, 100)) }
        .filter { it.name.isNotBlank() }
        .take(2)
}
