package org.shiamyanmar.companion.domain.model

import org.shiamyanmar.companion.core.localization.AppLanguage

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val arabicFontSizeSp: Float = 24f,
    val hijriAdjustmentDays: Int = 0,
    val notificationsEnabled: Boolean = true,
    val preferredCity: String = "Yangon, Myanmar",
    val locationMode: LocationMode = LocationMode.MANUAL_CITY,
    val selectedCityId: String = "yangon_mm",
    val gpsLatitude: Double? = null,
    val gpsLongitude: Double? = null,
    val gpsLocationLabel: String? = null,
    val gpsTimeZoneId: String? = null,
    val jafariPreset: JafariMethodPreset = JafariMethodPreset.LEVA_QUM,
    val customFajrAngle: Double = 16.0,
    val customMaghribAngle: Double = 4.0,
    val customIshaAngle: Double = 14.0,
    val dhuhrOffsetMinutes: Int = 0,
    val asrMethod: AsrMethod = AsrMethod.STANDARD,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
    val azanAudioEnabled: Boolean = false,
    val selectedAzanTone: AzanTone = AzanTone.SYSTEM_NOTIFICATION
) {
    fun toPrayerCalculationConfig(): PrayerCalculationConfig {
        val (fajr, maghrib, isha) = when (jafariPreset) {
            JafariMethodPreset.LEVA_QUM -> Triple(
                JafariMethodPreset.LEVA_QUM.defaultFajrAngle,
                JafariMethodPreset.LEVA_QUM.defaultMaghribAngle,
                JafariMethodPreset.LEVA_QUM.defaultIshaAngle
            )
            JafariMethodPreset.TEHRAN -> Triple(
                JafariMethodPreset.TEHRAN.defaultFajrAngle,
                JafariMethodPreset.TEHRAN.defaultMaghribAngle,
                JafariMethodPreset.TEHRAN.defaultIshaAngle
            )
            JafariMethodPreset.CUSTOM -> Triple(
                customFajrAngle,
                customMaghribAngle,
                customIshaAngle
            )
        }
        return PrayerCalculationConfig(
            preset = jafariPreset,
            fajrAngle = fajr,
            maghribAngle = maghrib,
            ishaAngle = isha,
            dhuhrOffsetMinutes = dhuhrOffsetMinutes,
            asrMethod = asrMethod,
            highLatitudeRule = highLatitudeRule
        )
    }
}
