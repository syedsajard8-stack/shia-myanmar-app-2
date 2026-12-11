package org.shiamyanmar.companion.domain.model

enum class AppThemeMode(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String): AppThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: LIGHT
    }
}
