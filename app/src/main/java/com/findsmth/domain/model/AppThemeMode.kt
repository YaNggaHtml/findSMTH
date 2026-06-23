package com.findsmth.domain.model

enum class AppThemeMode(val storageKey: String) {
    DARK("dark"),
    LIGHT("light");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: DARK
    }
}
