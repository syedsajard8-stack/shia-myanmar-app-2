package org.shiamyanmar.companion.core.localization

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val isRtl: Boolean
) {
    BURMESE(
        code = "my",
        nativeLabel = "မြန်မာ (Burmese)",
        isRtl = false
    ),
    ENGLISH(
        code = "en",
        nativeLabel = "English",
        isRtl = false
    ),
    ARABIC(
        code = "ar",
        nativeLabel = "العربية (Arabic)",
        isRtl = true
    );

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}
