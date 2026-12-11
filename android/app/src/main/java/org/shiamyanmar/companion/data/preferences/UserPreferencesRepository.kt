package org.shiamyanmar.companion.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.shiamyanmar.companion.core.localization.AppLanguage
import org.shiamyanmar.companion.domain.model.AppThemeMode
import org.shiamyanmar.companion.domain.model.AsrMethod
import org.shiamyanmar.companion.domain.model.AzanTone
import org.shiamyanmar.companion.domain.model.HighLatitudeRule
import org.shiamyanmar.companion.domain.model.JafariMethodPreset
import org.shiamyanmar.companion.domain.model.LocationMode
import org.shiamyanmar.companion.domain.model.PrayerLocation
import org.shiamyanmar.companion.domain.model.UserPreferences

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shia_myanmar_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size_sp")
        val HIJRI_ADJUSTMENT = intPreferencesKey("hijri_adjustment_days")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val PREFERRED_CITY = stringPreferencesKey("preferred_city")
        val LOCATION_MODE = stringPreferencesKey("location_mode")
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val GPS_LATITUDE = doublePreferencesKey("gps_latitude")
        val GPS_LONGITUDE = doublePreferencesKey("gps_longitude")
        val GPS_LABEL = stringPreferencesKey("gps_location_label")
        val GPS_TIMEZONE_ID = stringPreferencesKey("gps_timezone_id")
        val JAFARI_PRESET = stringPreferencesKey("jafari_preset")
        val CUSTOM_FAJR_ANGLE = doublePreferencesKey("custom_fajr_angle")
        val CUSTOM_MAGHRIB_ANGLE = doublePreferencesKey("custom_maghrib_angle")
        val CUSTOM_ISHA_ANGLE = doublePreferencesKey("custom_isha_angle")
        val DHUHR_OFFSET_MINUTES = intPreferencesKey("dhuhr_offset_minutes")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val HIGH_LATITUDE_RULE = stringPreferencesKey("high_latitude_rule")
        val AZAN_AUDIO_ENABLED = booleanPreferencesKey("azan_audio_enabled")
        val AZAN_TONE = stringPreferencesKey("azan_tone")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code),
            themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: AppThemeMode.LIGHT.storageKey),
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 24f,
            hijriAdjustmentDays = prefs[Keys.HIJRI_ADJUSTMENT] ?: 0,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            preferredCity = prefs[Keys.PREFERRED_CITY] ?: "Yangon, Myanmar",
            locationMode = LocationMode.fromKey(prefs[Keys.LOCATION_MODE] ?: LocationMode.MANUAL_CITY.storageKey),
            selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: "yangon_mm",
            gpsLatitude = prefs[Keys.GPS_LATITUDE],
            gpsLongitude = prefs[Keys.GPS_LONGITUDE],
            gpsLocationLabel = prefs[Keys.GPS_LABEL],
            gpsTimeZoneId = prefs[Keys.GPS_TIMEZONE_ID],
            jafariPreset = JafariMethodPreset.fromKey(prefs[Keys.JAFARI_PRESET] ?: JafariMethodPreset.LEVA_QUM.storageKey),
            customFajrAngle = prefs[Keys.CUSTOM_FAJR_ANGLE] ?: 16.0,
            customMaghribAngle = prefs[Keys.CUSTOM_MAGHRIB_ANGLE] ?: 4.0,
            customIshaAngle = prefs[Keys.CUSTOM_ISHA_ANGLE] ?: 14.0,
            dhuhrOffsetMinutes = prefs[Keys.DHUHR_OFFSET_MINUTES] ?: 0,
            asrMethod = AsrMethod.fromKey(prefs[Keys.ASR_METHOD] ?: AsrMethod.STANDARD.storageKey),
            highLatitudeRule = HighLatitudeRule.fromKey(
                prefs[Keys.HIGH_LATITUDE_RULE] ?: HighLatitudeRule.ANGLE_BASED.storageKey
            ),
            azanAudioEnabled = prefs[Keys.AZAN_AUDIO_ENABLED] ?: false,
            selectedAzanTone = AzanTone.fromKey(prefs[Keys.AZAN_TONE] ?: AzanTone.SYSTEM_NOTIFICATION.storageKey)
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = themeMode.storageKey }
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(16f, 40f) }
    }

    suspend fun setHijriAdjustment(days: Int) {
        context.dataStore.edit { it[Keys.HIJRI_ADJUSTMENT] = days.coerceIn(-2, 2) }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setPreferredCity(city: String) {
        context.dataStore.edit { it[Keys.PREFERRED_CITY] = city }
    }

    suspend fun selectManualCity(location: PrayerLocation) {
        context.dataStore.edit {
            it[Keys.LOCATION_MODE] = LocationMode.MANUAL_CITY.storageKey
            it[Keys.SELECTED_CITY_ID] = location.id
            it[Keys.PREFERRED_CITY] = location.displayTitle
        }
    }

    suspend fun setLocationMode(mode: LocationMode) {
        context.dataStore.edit {
            it[Keys.LOCATION_MODE] = mode.storageKey
        }
    }

    suspend fun saveGpsLocation(
        latitude: Double,
        longitude: Double,
        label: String,
        timeZoneId: String
    ) {
        context.dataStore.edit {
            it[Keys.LOCATION_MODE] = LocationMode.DEVICE_GPS.storageKey
            it[Keys.GPS_LATITUDE] = latitude
            it[Keys.GPS_LONGITUDE] = longitude
            it[Keys.GPS_LABEL] = label
            it[Keys.GPS_TIMEZONE_ID] = timeZoneId
            it[Keys.PREFERRED_CITY] = label
        }
    }

    suspend fun setJafariPreset(preset: JafariMethodPreset) {
        context.dataStore.edit {
            it[Keys.JAFARI_PRESET] = preset.storageKey
        }
    }

    suspend fun setCustomJafariAngles(
        fajrAngle: Double,
        maghribAngle: Double,
        ishaAngle: Double,
        dhuhrOffsetMinutes: Int
    ) {
        context.dataStore.edit {
            it[Keys.JAFARI_PRESET] = JafariMethodPreset.CUSTOM.storageKey
            it[Keys.CUSTOM_FAJR_ANGLE] = fajrAngle.coerceIn(12.0, 20.0)
            it[Keys.CUSTOM_MAGHRIB_ANGLE] = maghribAngle.coerceIn(0.0, 6.0)
            it[Keys.CUSTOM_ISHA_ANGLE] = ishaAngle.coerceIn(12.0, 20.0)
            it[Keys.DHUHR_OFFSET_MINUTES] = dhuhrOffsetMinutes.coerceIn(0, 15)
        }
    }

    suspend fun setAsrMethod(asrMethod: AsrMethod) {
        context.dataStore.edit {
            it[Keys.ASR_METHOD] = asrMethod.storageKey
        }
    }

    suspend fun setHighLatitudeRule(rule: HighLatitudeRule) {
        context.dataStore.edit {
            it[Keys.HIGH_LATITUDE_RULE] = rule.storageKey
        }
    }

    suspend fun setAzanAudioEnabled(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.AZAN_AUDIO_ENABLED] = enabled
        }
    }

    suspend fun setSelectedAzanTone(tone: AzanTone) {
        context.dataStore.edit {
            it[Keys.AZAN_TONE] = tone.storageKey
        }
    }
}
