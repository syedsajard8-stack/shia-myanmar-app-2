package org.shiamyanmar.companion

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.shiamyanmar.companion.domain.model.AsrMethod
import org.shiamyanmar.companion.domain.model.CivilDate
import org.shiamyanmar.companion.domain.model.HighLatitudeRule
import org.shiamyanmar.companion.domain.model.JafariMethodPreset
import org.shiamyanmar.companion.domain.model.PolarStatus
import org.shiamyanmar.companion.domain.model.PrayerAvailabilityStatus
import org.shiamyanmar.companion.domain.model.PrayerCalculationConfig
import org.shiamyanmar.companion.domain.model.PrayerLocation
import org.shiamyanmar.companion.domain.model.PrayerName
import org.shiamyanmar.companion.domain.model.UserPreferences
import org.shiamyanmar.companion.domain.prayer.CityCatalog
import org.shiamyanmar.companion.domain.prayer.JafariPrayerTimeCalculator

class JafariPrayerTimeCalculatorTest {

    private val calculator = JafariPrayerTimeCalculator()

    private fun epochAt(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        timeZoneId: String
    ): Long {
        return Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            clear()
            set(year, month - 1, day, hour, minute, 0)
        }.timeInMillis
    }

    @Test
    fun yangonEquinox_levaQum_matchesAstronomicalReferenceWithinOneMinute() {
        val yangon = CityCatalog.findById("yangon_mm")
        val config = PrayerCalculationConfig(preset = JafariMethodPreset.LEVA_QUM)
        val now = epochAt(2025, 3, 15, 13, 0, yangon.timeZoneId)

        val schedule = calculator.calculateDay(
            date = CivilDate(2025, 3, 15),
            location = yangon,
            config = config,
            nowEpochMillis = now
        )

        assertEquals(PrayerAvailabilityStatus.AVAILABLE, schedule.availabilityStatus)
        assertEquals(PolarStatus.NORMAL, schedule.polarStatus)
        assertEquals("UTC+06:30", schedule.utcOffsetFormatted)

        val byPrayer = schedule.entries.associateBy { it.prayer }
        assertEquals("05:10", byPrayer[PrayerName.FAJR]?.formattedTime)
        assertEquals("06:13", byPrayer[PrayerName.SUNRISE]?.formattedTime)
        assertEquals("12:14", byPrayer[PrayerName.DHUHR]?.formattedTime)
        assertEquals("15:36", byPrayer[PrayerName.ASR]?.formattedTime)
        assertEquals("18:29", byPrayer[PrayerName.MAGHRIB]?.formattedTime)
        assertEquals("19:10", byPrayer[PrayerName.ISHA]?.formattedTime)

        // Monotonic ordering Fajr < Sunrise < Dhuhr < Asr < Maghrib < Isha
        val epochs = PrayerName.entries.mapNotNull { byPrayer[it]?.epochMillis }
        assertEquals(6, epochs.size)
        for (i in 0 until epochs.lastIndex) {
            assertTrue("Expected chronological order at index $i", epochs[i] < epochs[i + 1])
        }

        // At 13:00 local, next prayer should be Asr
        assertEquals(PrayerName.ASR, schedule.nextPrayer)
        assertEquals("02:36:21", schedule.countdownText)
        assertNotNull(schedule.jafariMidnightFormatted)
    }

    @Test
    fun qumReference_comparesLevaQumAndTehranPresets() {
        val qum = CityCatalog.findById("qum_ir")
        val date = CivilDate(2025, 3, 15)
        val now = epochAt(2025, 3, 15, 4, 0, qum.timeZoneId)

        val levaSchedule = calculator.calculateDay(
            date = date,
            location = qum,
            config = PrayerCalculationConfig(
                preset = JafariMethodPreset.LEVA_QUM,
                fajrAngle = 16.0,
                maghribAngle = 4.0,
                ishaAngle = 14.0
            ),
            nowEpochMillis = now
        )

        val tehranSchedule = calculator.calculateDay(
            date = date,
            location = qum,
            config = PrayerCalculationConfig(
                preset = JafariMethodPreset.TEHRAN,
                fajrAngle = 17.7,
                maghribAngle = 4.5,
                ishaAngle = 14.0
            ),
            nowEpochMillis = now
        )

        val levaMap = levaSchedule.entries.associateBy { it.prayer }
        val tehranMap = tehranSchedule.entries.associateBy { it.prayer }

        assertEquals("05:03", levaMap[PrayerName.FAJR]?.formattedTime)
        assertEquals("06:17", levaMap[PrayerName.SUNRISE]?.formattedTime)
        assertEquals("12:15", levaMap[PrayerName.DHUHR]?.formattedTime)
        assertEquals("15:40", levaMap[PrayerName.ASR]?.formattedTime)
        assertEquals("18:30", levaMap[PrayerName.MAGHRIB]?.formattedTime)
        assertEquals("19:18", levaMap[PrayerName.ISHA]?.formattedTime)

        // Larger 17.7 deg depression yields earlier Fajr; larger 4.5 deg yields later Maghrib
        assertTrue(tehranMap[PrayerName.FAJR]!!.epochMillis!! < levaMap[PrayerName.FAJR]!!.epochMillis!!)
        assertTrue(tehranMap[PrayerName.MAGHRIB]!!.epochMillis!! > levaMap[PrayerName.MAGHRIB]!!.epochMillis!!)
    }

    @Test
    fun asrMethod_hanafiIsStrictlyLaterThanStandard() {
        val yangon = CityCatalog.findById("yangon_mm")
        val date = CivilDate(2025, 3, 15)
        val now = epochAt(2025, 3, 15, 10, 0, yangon.timeZoneId)

        val standard = calculator.calculateDay(
            date = date,
            location = yangon,
            config = PrayerCalculationConfig(asrMethod = AsrMethod.STANDARD),
            nowEpochMillis = now
        )
        val hanafi = calculator.calculateDay(
            date = date,
            location = yangon,
            config = PrayerCalculationConfig(asrMethod = AsrMethod.HANAFI),
            nowEpochMillis = now
        )

        val stdAsr = standard.entries.first { it.prayer == PrayerName.ASR }.epochMillis!!
        val hanafiAsr = hanafi.entries.first { it.prayer == PrayerName.ASR }.epochMillis!!
        assertTrue(hanafiAsr > stdAsr + 20 * 60_000L)
    }

    @Test
    fun postIshaWrap_targetsNextDayFajrWithValidCountdown() {
        val yangon = CityCatalog.findById("yangon_mm")
        val lateNight = epochAt(2025, 3, 15, 22, 0, yangon.timeZoneId)

        val schedule = calculator.calculateDay(
            date = CivilDate(2025, 3, 15),
            location = yangon,
            config = PrayerCalculationConfig(),
            nowEpochMillis = lateNight
        )

        assertEquals(PrayerName.FAJR, schedule.nextPrayer)
        assertNotNull(schedule.nextPrayerEpochMillis)
        assertTrue(schedule.nextPrayerEpochMillis!! > lateNight)
        assertTrue(schedule.countdownText?.startsWith("07:") == true || schedule.countdownText?.startsWith("06:") == true)
    }

    @Test
    fun westernAndPositiveUtcDateBoundary_handlesDstAndEarlyUtcCorrectly() {
        val newYork = CityCatalog.findById("new_york_us")
        val summerSchedule = calculator.calculateDay(
            date = CivilDate(2025, 6, 21),
            location = newYork,
            config = PrayerCalculationConfig(),
            nowEpochMillis = epochAt(2025, 6, 21, 10, 0, newYork.timeZoneId)
        )
        assertEquals("UTC-04:00", summerSchedule.utcOffsetFormatted)
        assertEquals("12:58", summerSchedule.entries.first { it.prayer == PrayerName.DHUHR }.formattedTime)

        val tokyo = PrayerLocation(
            id = "tokyo_jp",
            name = "Tokyo",
            country = "Japan",
            latitude = 35.6762,
            longitude = 139.6503,
            timeZoneId = "Asia/Tokyo"
        )
        val tokyoSchedule = calculator.calculateDay(
            date = CivilDate(2025, 3, 15),
            location = tokyo,
            config = PrayerCalculationConfig(),
            nowEpochMillis = epochAt(2025, 3, 15, 3, 0, tokyo.timeZoneId)
        )
        assertEquals("UTC+09:00", tokyoSchedule.utcOffsetFormatted)
        assertEquals("04:38", tokyoSchedule.entries.first { it.prayer == PrayerName.FAJR }.formattedTime)
        assertEquals(PrayerName.FAJR, tokyoSchedule.nextPrayer)
    }

    @Test
    fun highLatitudeAndPolar_applyNightPortionOrMarkPolarUnavailable() {
        val edinburgh = PrayerLocation(
            id = "edinburgh_gb",
            name = "Edinburgh",
            country = "United Kingdom",
            latitude = 55.9533,
            longitude = -3.1883,
            timeZoneId = "Europe/London"
        )
        val solstice = CivilDate(2025, 6, 21)
        val summerNow = epochAt(2025, 6, 21, 12, 0, edinburgh.timeZoneId)

        val angleAdjusted = calculator.calculateDay(
            date = solstice,
            location = edinburgh,
            config = PrayerCalculationConfig(highLatitudeRule = HighLatitudeRule.ANGLE_BASED),
            nowEpochMillis = summerNow
        )
        assertEquals(PrayerAvailabilityStatus.AVAILABLE, angleAdjusted.availabilityStatus)
        assertEquals(PolarStatus.HIGH_LATITUDE_ADJUSTED, angleAdjusted.polarStatus)
        val adjustedMap = angleAdjusted.entries.associateBy { it.prayer }
        assertNotNull(adjustedMap[PrayerName.FAJR]?.formattedTime)
        assertNotNull(adjustedMap[PrayerName.ISHA]?.formattedTime)
        assertTrue(adjustedMap[PrayerName.FAJR]!!.isHighLatitudeAdjusted)
        assertTrue(adjustedMap[PrayerName.ISHA]!!.isHighLatitudeAdjusted)

        val strictNone = calculator.calculateDay(
            date = solstice,
            location = edinburgh,
            config = PrayerCalculationConfig(highLatitudeRule = HighLatitudeRule.NONE),
            nowEpochMillis = summerNow
        )
        val strictMap = strictNone.entries.associateBy { it.prayer }
        assertNull(strictMap[PrayerName.FAJR]?.formattedTime)
        assertNull(strictMap[PrayerName.ISHA]?.formattedTime)
        assertNotNull(strictMap[PrayerName.DHUHR]?.formattedTime)

        val tromso = CityCatalog.findById("tromso_no")
        val polarDay = calculator.calculateDay(
            date = CivilDate(2025, 6, 21),
            location = tromso,
            config = PrayerCalculationConfig(),
            nowEpochMillis = epochAt(2025, 6, 21, 12, 0, tromso.timeZoneId)
        )
        assertEquals(PrayerAvailabilityStatus.UNAVAILABLE_POLAR, polarDay.availabilityStatus)
        assertEquals(PolarStatus.POLAR_CONTINUOUS_DAY, polarDay.polarStatus)
        assertTrue(polarDay.entries.all { it.formattedTime == null })

        val polarNight = calculator.calculateDay(
            date = CivilDate(2025, 12, 21),
            location = tromso,
            config = PrayerCalculationConfig(),
            nowEpochMillis = epochAt(2025, 12, 21, 12, 0, tromso.timeZoneId)
        )
        assertEquals(PrayerAvailabilityStatus.UNAVAILABLE_POLAR, polarNight.availabilityStatus)
        assertEquals(PolarStatus.POLAR_CONTINUOUS_NIGHT, polarNight.polarStatus)
    }

    @Test
    fun preferencesAndUnavailableLocation_preserveExplicitState() {
        val prefs = UserPreferences(
            jafariPreset = JafariMethodPreset.CUSTOM,
            customFajrAngle = 18.0,
            customMaghribAngle = 5.0,
            customIshaAngle = 15.0,
            asrMethod = AsrMethod.HANAFI
        )
        val config = prefs.toPrayerCalculationConfig()
        assertEquals(18.0, config.fajrAngle, 0.001)
        assertEquals(5.0, config.maghribAngle, 0.001)
        assertEquals(15.0, config.ishaAngle, 0.001)
        assertEquals(AsrMethod.HANAFI, config.asrMethod)

        val unavailable = calculator.buildUnavailableSchedule(
            date = CivilDate(2025, 3, 15),
            location = null,
            timeZoneId = "Asia/Yangon",
            config = config,
            status = PrayerAvailabilityStatus.UNAVAILABLE_GPS_PERMISSION
        )
        assertEquals(PrayerAvailabilityStatus.UNAVAILABLE_GPS_PERMISSION, unavailable.availabilityStatus)
        assertTrue(unavailable.entries.all { it.formattedTime == null })
    }

    @Test
    fun arcticCircleWinter_returnsNullAsrWhenSunBelowGeometricHorizon_andDhuhrOffsetShiftsExactMinutes() {
        val arcticCircleTown = PrayerLocation(
            id = "bodoe_no",
            name = "Bodø",
            country = "Norway",
            latitude = 67.0,
            longitude = 14.4,
            timeZoneId = "Europe/Oslo"
        )
        val winterSchedule = calculator.calculateDay(
            date = CivilDate(2025, 12, 21),
            location = arcticCircleTown,
            config = PrayerCalculationConfig(),
            nowEpochMillis = epochAt(2025, 12, 21, 10, 0, arcticCircleTown.timeZoneId)
        )
        assertEquals(PrayerAvailabilityStatus.AVAILABLE, winterSchedule.availabilityStatus)
        val winterMap = winterSchedule.entries.associateBy { it.prayer }
        assertNotNull(winterMap[PrayerName.SUNRISE]?.formattedTime)
        assertNotNull(winterMap[PrayerName.DHUHR]?.formattedTime)
        assertNull(winterMap[PrayerName.ASR]?.formattedTime)

        val yangon = CityCatalog.findById("yangon_mm")
        val baseYangon = calculator.calculateDay(
            date = CivilDate(2025, 3, 15),
            location = yangon,
            config = PrayerCalculationConfig(dhuhrOffsetMinutes = 0),
            nowEpochMillis = epochAt(2025, 3, 15, 10, 0, yangon.timeZoneId)
        )
        val shiftedYangon = calculator.calculateDay(
            date = CivilDate(2025, 3, 15),
            location = yangon,
            config = PrayerCalculationConfig(dhuhrOffsetMinutes = 5),
            nowEpochMillis = epochAt(2025, 3, 15, 10, 0, yangon.timeZoneId)
        )
        val baseDhuhr = baseYangon.entries.first { it.prayer == PrayerName.DHUHR }.epochMillis!!
        val shiftedDhuhr = shiftedYangon.entries.first { it.prayer == PrayerName.DHUHR }.epochMillis!!
        assertEquals(5 * 60_000L, shiftedDhuhr - baseDhuhr)
        assertEquals("23:42", baseYangon.jafariMidnightFormatted)
    }
}
