package org.shiamyanmar.companion.domain.model

import org.shiamyanmar.companion.core.localization.AppLanguage

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val arabicFontSizeSp: Float = 24f,
    val hijriAdjustmentDays: Int = 0,
    val notificationsEnabled: Boolean = true,
    val preferredCity: String = "Yangon, Myanmar"
)
