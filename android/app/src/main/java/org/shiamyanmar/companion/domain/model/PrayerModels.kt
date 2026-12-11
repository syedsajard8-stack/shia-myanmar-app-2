package org.shiamyanmar.companion.domain.model

enum class PrayerName(val id: String, val isNotificationEligible: Boolean) {
    FAJR("fajr", true),
    SUNRISE("sunrise", false),
    DHUHR("dhuhr", true),
    ASR("asr", true),
    MAGHRIB("maghrib", true),
    ISHA("isha", true)
}

enum class JafariMethodPreset(
    val storageKey: String,
    val defaultFajrAngle: Double,
    val defaultMaghribAngle: Double,
    val defaultIshaAngle: Double
) {
    LEVA_QUM(
        storageKey = "leva_qum",
        defaultFajrAngle = 16.0,
        defaultMaghribAngle = 4.0,
        defaultIshaAngle = 14.0
    ),
    TEHRAN(
        storageKey = "tehran",
        defaultFajrAngle = 17.7,
        defaultMaghribAngle = 4.5,
        defaultIshaAngle = 14.0
    ),
    CUSTOM(
        storageKey = "custom",
        defaultFajrAngle = 16.0,
        defaultMaghribAngle = 4.0,
        defaultIshaAngle = 14.0
    );

    companion object {
        fun fromKey(key: String): JafariMethodPreset {
            return entries.firstOrNull { it.storageKey == key } ?: LEVA_QUM
        }
    }
}

enum class AsrMethod(
    val storageKey: String,
    val shadowFactor: Double
) {
    STANDARD("standard", 1.0),
    HANAFI("hanafi", 2.0);

    companion object {
        fun fromKey(key: String): AsrMethod {
            return entries.firstOrNull { it.storageKey == key } ?: STANDARD
        }
    }
}

enum class HighLatitudeRule(val storageKey: String) {
    ANGLE_BASED("angle_based"),
    NIGHT_MIDDLE("night_middle"),
    ONE_SEVENTH("one_seventh"),
    NONE("none");

    companion object {
        fun fromKey(key: String): HighLatitudeRule {
            return entries.firstOrNull { it.storageKey == key } ?: ANGLE_BASED
        }
    }
}

enum class LocationMode(val storageKey: String) {
    MANUAL_CITY("manual_city"),
    DEVICE_GPS("device_gps");

    companion object {
        fun fromKey(key: String): LocationMode {
            return entries.firstOrNull { it.storageKey == key } ?: MANUAL_CITY
        }
    }
}

enum class LocationSource {
    PRESET_CITY,
    DEVICE_GPS
}

enum class AzanTone(val storageKey: String) {
    SYSTEM_NOTIFICATION("system_notification"),
    SYSTEM_ALARM_CHIME("system_alarm_chime"),
    SILENT_VISUAL("silent_visual");

    companion object {
        fun fromKey(key: String): AzanTone {
            return entries.firstOrNull { it.storageKey == key } ?: SYSTEM_NOTIFICATION
        }
    }
}

data class PrayerCalculationConfig(
    val preset: JafariMethodPreset = JafariMethodPreset.LEVA_QUM,
    val fajrAngle: Double = 16.0,
    val maghribAngle: Double = 4.0,
    val ishaAngle: Double = 14.0,
    val dhuhrOffsetMinutes: Int = 0,
    val asrMethod: AsrMethod = AsrMethod.STANDARD,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED
)

data class PrayerLocation(
    val id: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val elevationMeters: Double = 0.0,
    val source: LocationSource = LocationSource.PRESET_CITY
) {
    val displayTitle: String
        get() = if (country.isBlank()) name else "$name, $country"
}

enum class PolarStatus {
    NORMAL,
    HIGH_LATITUDE_ADJUSTED,
    POLAR_CONTINUOUS_DAY,
    POLAR_CONTINUOUS_NIGHT
}

enum class PrayerAvailabilityStatus {
    AVAILABLE,
    UNAVAILABLE_GPS_PERMISSION,
    UNAVAILABLE_LOCATION,
    UNAVAILABLE_POLAR
}

data class PrayerTimeEntry(
    val prayer: PrayerName,
    val epochMillis: Long?,
    val formattedTime: String?,
    val isNext: Boolean = false,
    val isHighLatitudeAdjusted: Boolean = false
)

data class CivilDate(
    val year: Int,
    val month: Int,
    val day: Int
)

data class DailyPrayerSchedule(
    val date: CivilDate,
    val formattedGregorianDate: String,
    val location: PrayerLocation?,
    val timeZoneId: String,
    val utcOffsetFormatted: String,
    val config: PrayerCalculationConfig,
    val availabilityStatus: PrayerAvailabilityStatus,
    val polarStatus: PolarStatus,
    val entries: List<PrayerTimeEntry>,
    val sunsetFormatted: String? = null,
    val jafariMidnightFormatted: String? = null,
    val nextPrayer: PrayerName? = null,
    val nextPrayerFormattedTime: String? = null,
    val nextPrayerEpochMillis: Long? = null,
    val countdownText: String? = null
)
