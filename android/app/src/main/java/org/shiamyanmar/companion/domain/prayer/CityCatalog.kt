package org.shiamyanmar.companion.domain.prayer

import org.shiamyanmar.companion.domain.model.LocationSource
import org.shiamyanmar.companion.domain.model.PrayerLocation

/**
 * Offline curated catalog of Myanmar cities and international Shia reference centers.
 */
object CityCatalog {

    val defaultCity = PrayerLocation(
        id = "yangon_mm",
        name = "Yangon",
        country = "Myanmar",
        latitude = 16.8409,
        longitude = 96.1735,
        timeZoneId = "Asia/Yangon"
    )

    val cities: List<PrayerLocation> = listOf(
        defaultCity,
        PrayerLocation(
            id = "mandalay_mm",
            name = "Mandalay",
            country = "Myanmar",
            latitude = 21.9588,
            longitude = 96.0891,
            timeZoneId = "Asia/Yangon"
        ),
        PrayerLocation(
            id = "naypyidaw_mm",
            name = "Naypyidaw",
            country = "Myanmar",
            latitude = 19.7633,
            longitude = 96.0785,
            timeZoneId = "Asia/Yangon"
        ),
        PrayerLocation(
            id = "mawlamyine_mm",
            name = "Mawlamyine",
            country = "Myanmar",
            latitude = 16.4905,
            longitude = 97.6283,
            timeZoneId = "Asia/Yangon"
        ),
        PrayerLocation(
            id = "taunggyi_mm",
            name = "Taunggyi",
            country = "Myanmar",
            latitude = 20.7892,
            longitude = 97.0378,
            timeZoneId = "Asia/Yangon"
        ),
        PrayerLocation(
            id = "pyay_mm",
            name = "Pyay",
            country = "Myanmar",
            latitude = 18.8246,
            longitude = 95.2222,
            timeZoneId = "Asia/Yangon"
        ),
        PrayerLocation(
            id = "bago_mm",
            name = "Bago",
            country = "Myanmar",
            latitude = 17.3352,
            longitude = 96.4814,
            timeZoneId = "Asia/Yangon"
        ),
        PrayerLocation(
            id = "pathein_mm",
            name = "Pathein",
            country = "Myanmar",
            latitude = 16.7792,
            longitude = 94.7321,
            timeZoneId = "Asia/Yangon"
        ),
        PrayerLocation(
            id = "myitkyina_mm",
            name = "Myitkyina",
            country = "Myanmar",
            latitude = 25.3833,
            longitude = 97.4000,
            timeZoneId = "Asia/Yangon"
        ),
        PrayerLocation(
            id = "qum_ir",
            name = "Qum",
            country = "Iran",
            latitude = 34.6416,
            longitude = 50.8746,
            timeZoneId = "Asia/Tehran"
        ),
        PrayerLocation(
            id = "najaf_iq",
            name = "Najaf",
            country = "Iraq",
            latitude = 32.0000,
            longitude = 44.3360,
            timeZoneId = "Asia/Baghdad"
        ),
        PrayerLocation(
            id = "karbala_iq",
            name = "Karbala",
            country = "Iraq",
            latitude = 32.6160,
            longitude = 44.0249,
            timeZoneId = "Asia/Baghdad"
        ),
        PrayerLocation(
            id = "mashhad_ir",
            name = "Mashhad",
            country = "Iran",
            latitude = 36.2605,
            longitude = 59.6168,
            timeZoneId = "Asia/Tehran"
        ),
        PrayerLocation(
            id = "tehran_ir",
            name = "Tehran",
            country = "Iran",
            latitude = 35.6892,
            longitude = 51.3890,
            timeZoneId = "Asia/Tehran"
        ),
        PrayerLocation(
            id = "mecca_sa",
            name = "Mecca",
            country = "Saudi Arabia",
            latitude = 21.4225,
            longitude = 39.8262,
            timeZoneId = "Asia/Riyadh"
        ),
        PrayerLocation(
            id = "medina_sa",
            name = "Medina",
            country = "Saudi Arabia",
            latitude = 24.4672,
            longitude = 39.6111,
            timeZoneId = "Asia/Riyadh"
        ),
        PrayerLocation(
            id = "kuala_lumpur_my",
            name = "Kuala Lumpur",
            country = "Malaysia",
            latitude = 3.1390,
            longitude = 101.6869,
            timeZoneId = "Asia/Kuala_Lumpur"
        ),
        PrayerLocation(
            id = "bangkok_th",
            name = "Bangkok",
            country = "Thailand",
            latitude = 13.7563,
            longitude = 100.5018,
            timeZoneId = "Asia/Bangkok"
        ),
        PrayerLocation(
            id = "london_gb",
            name = "London",
            country = "United Kingdom",
            latitude = 51.5074,
            longitude = -0.1278,
            timeZoneId = "Europe/London"
        ),
        PrayerLocation(
            id = "new_york_us",
            name = "New York",
            country = "United States",
            latitude = 40.7128,
            longitude = -74.0060,
            timeZoneId = "America/New_York"
        ),
        PrayerLocation(
            id = "tromso_no",
            name = "Tromsø",
            country = "Norway",
            latitude = 69.6492,
            longitude = 18.9553,
            timeZoneId = "Europe/Oslo"
        )
    )

    fun findById(id: String): PrayerLocation {
        return cities.firstOrNull { it.id == id } ?: defaultCity
    }

    fun fromGpsCoordinates(
        latitude: Double,
        longitude: Double,
        label: String?,
        timeZoneId: String
    ): PrayerLocation {
        val fallbackName = formatCoordinates(latitude, longitude)
        return PrayerLocation(
            id = "device_gps",
            name = label?.takeIf { it.isNotBlank() } ?: fallbackName,
            country = "",
            latitude = latitude,
            longitude = longitude,
            timeZoneId = timeZoneId,
            source = LocationSource.DEVICE_GPS
        )
    }

    fun formatCoordinates(latitude: Double, longitude: Double): String {
        val latDir = if (latitude >= 0) "N" else "S"
        val lonDir = if (longitude >= 0) "E" else "W"
        return String.format(
            java.util.Locale.US,
            "%.2f°%s, %.2f°%s",
            kotlin.math.abs(latitude),
            latDir,
            kotlin.math.abs(longitude),
            lonDir
        )
    }
}
