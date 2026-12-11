package org.shiamyanmar.companion.domain.prayer

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import org.shiamyanmar.companion.domain.model.CivilDate
import org.shiamyanmar.companion.domain.model.DailyPrayerSchedule
import org.shiamyanmar.companion.domain.model.HighLatitudeRule
import org.shiamyanmar.companion.domain.model.PolarStatus
import org.shiamyanmar.companion.domain.model.PrayerAvailabilityStatus
import org.shiamyanmar.companion.domain.model.PrayerCalculationConfig
import org.shiamyanmar.companion.domain.model.PrayerLocation
import org.shiamyanmar.companion.domain.model.PrayerName
import org.shiamyanmar.companion.domain.model.PrayerTimeEntry

/**
 * Offline Astronomical Jafari Prayer Time Calculation Engine.
 *
 * Implements the USNO / Jean Meeus low-precision solar ephemeris with iterative time
 * refinement (matching PrayTimes.org reference formulations for Shia Ithna-Ashari /
 * Leva Institute, Qum and University of Tehran presets):
 * - Fajr: solar depression angle below horizon (default 16.0° for Leva Qum)
 * - Sunrise / Sunset: geometric depression 0.8333° + elevation dip (0.0347 * sqrt(elev))
 * - Dhuhr: solar transit (Zawal) + configurable minute offset (default 0 min)
 * - Asr: solar altitude where cot(h) = shadowFactor + tan(|lat - decl|)
 * - Maghrib: eastern redness disappearance depression angle (default 4.0° for Leva Qum)
 * - Isha: astronomical twilight depression angle (default 14.0° for Leva Qum)
 * - Jafari Midnight: midpoint between Sunset and next day's Fajr
 */
class JafariPrayerTimeCalculator {

    private data class SunPosition(
        val declinationDeg: Double,
        val equationOfTimeHours: Double
    )

    private data class ComputedSolarHours(
        val fajr: Double?,
        val sunrise: Double?,
        val dhuhr: Double?,
        val asr: Double?,
        val sunset: Double?,
        val maghrib: Double?,
        val isha: Double?,
        val highLatAdjustedSet: Set<PrayerName>,
        val polarStatus: PolarStatus
    )

    fun calculateDay(
        date: CivilDate,
        location: PrayerLocation,
        config: PrayerCalculationConfig,
        nowEpochMillis: Long = System.currentTimeMillis()
    ): DailyPrayerSchedule {
        val timeZone = TimeZone.getTimeZone(location.timeZoneId)
        val utcOffsetHours = resolveNoonOffsetHours(date, timeZone)
        val utcOffsetFormatted = formatUtcOffset(utcOffsetHours)
        val gregorianLabel = formatCivilDate(date, timeZone)

        val todayHours = computeSolarHours(
            date = date,
            latitude = location.latitude,
            longitude = location.longitude,
            utcOffsetHours = utcOffsetHours,
            elevationMeters = location.elevationMeters,
            config = config
        )

        if (todayHours.polarStatus == PolarStatus.POLAR_CONTINUOUS_DAY ||
            todayHours.polarStatus == PolarStatus.POLAR_CONTINUOUS_NIGHT
        ) {
            val emptyEntries = PrayerName.entries.map { prayer ->
                PrayerTimeEntry(
                    prayer = prayer,
                    epochMillis = null,
                    formattedTime = null,
                    isNext = false,
                    isHighLatitudeAdjusted = false
                )
            }
            return DailyPrayerSchedule(
                date = date,
                formattedGregorianDate = gregorianLabel,
                location = location,
                timeZoneId = timeZone.id,
                utcOffsetFormatted = utcOffsetFormatted,
                config = config,
                availabilityStatus = PrayerAvailabilityStatus.UNAVAILABLE_POLAR,
                polarStatus = todayHours.polarStatus,
                entries = emptyEntries
            )
        }

        val tomorrowDate = nextCivilDate(date, timeZone)
        val tomorrowOffsetHours = resolveNoonOffsetHours(tomorrowDate, timeZone)
        val tomorrowHours = computeSolarHours(
            date = tomorrowDate,
            latitude = location.latitude,
            longitude = location.longitude,
            utcOffsetHours = tomorrowOffsetHours,
            elevationMeters = location.elevationMeters,
            config = config
        )

        fun toEpoch(localHours: Double?, day: CivilDate, tzOffsetHours: Double): Long? {
            localHours ?: return null
            return localHoursToEpochMillis(day, localHours, tzOffsetHours, timeZone)
        }

        val sunsetEpoch = toEpoch(todayHours.sunset, date, utcOffsetHours)
        val tomorrowFajrEpoch = toEpoch(tomorrowHours.fajr, tomorrowDate, tomorrowOffsetHours)

        val jafariMidnightEpoch = if (sunsetEpoch != null && tomorrowFajrEpoch != null && tomorrowFajrEpoch > sunsetEpoch) {
            sunsetEpoch + (tomorrowFajrEpoch - sunsetEpoch) / 2L
        } else {
            null
        }

        val rawMap = mapOf(
            PrayerName.FAJR to toEpoch(todayHours.fajr, date, utcOffsetHours),
            PrayerName.SUNRISE to toEpoch(todayHours.sunrise, date, utcOffsetHours),
            PrayerName.DHUHR to toEpoch(todayHours.dhuhr, date, utcOffsetHours),
            PrayerName.ASR to toEpoch(todayHours.asr, date, utcOffsetHours),
            PrayerName.MAGHRIB to toEpoch(todayHours.maghrib, date, utcOffsetHours),
            PrayerName.ISHA to toEpoch(todayHours.isha, date, utcOffsetHours)
        )

        // Identify next prayer: first upcoming prayer today, otherwise tomorrow's Fajr
        val nextToday = PrayerName.entries.firstOrNull { prayer ->
            val epoch = rawMap[prayer]
            epoch != null && epoch > nowEpochMillis
        }

        val (nextPrayer, nextEpoch) = if (nextToday != null) {
            nextToday to rawMap[nextToday]
        } else {
            if (tomorrowFajrEpoch != null && tomorrowFajrEpoch > nowEpochMillis) {
                PrayerName.FAJR to tomorrowFajrEpoch
            } else {
                null to null
            }
        }

        val entries = PrayerName.entries.map { prayer ->
            val epoch = rawMap[prayer]
            PrayerTimeEntry(
                prayer = prayer,
                epochMillis = epoch,
                formattedTime = epoch?.let { formatTime(it, timeZone) },
                isNext = (prayer == nextToday),
                isHighLatitudeAdjusted = prayer in todayHours.highLatAdjustedSet
            )
        }

        val nextFormatted = nextEpoch?.let { formatTime(it, timeZone) }
        val countdown = nextEpoch?.let { formatCountdown(it - nowEpochMillis) }

        return DailyPrayerSchedule(
            date = date,
            formattedGregorianDate = gregorianLabel,
            location = location,
            timeZoneId = timeZone.id,
            utcOffsetFormatted = utcOffsetFormatted,
            config = config,
            availabilityStatus = PrayerAvailabilityStatus.AVAILABLE,
            polarStatus = todayHours.polarStatus,
            entries = entries,
            sunsetFormatted = sunsetEpoch?.let { formatTime(it, timeZone) },
            jafariMidnightFormatted = jafariMidnightEpoch?.let { formatTime(it, timeZone) },
            nextPrayer = nextPrayer,
            nextPrayerFormattedTime = nextFormatted,
            nextPrayerEpochMillis = nextEpoch,
            countdownText = countdown
        )
    }

    fun buildUnavailableSchedule(
        date: CivilDate,
        location: PrayerLocation?,
        timeZoneId: String,
        config: PrayerCalculationConfig,
        status: PrayerAvailabilityStatus
    ): DailyPrayerSchedule {
        val timeZone = TimeZone.getTimeZone(timeZoneId)
        val utcOffsetHours = resolveNoonOffsetHours(date, timeZone)
        val entries = PrayerName.entries.map { prayer ->
            PrayerTimeEntry(prayer = prayer, epochMillis = null, formattedTime = null)
        }
        return DailyPrayerSchedule(
            date = date,
            formattedGregorianDate = formatCivilDate(date, timeZone),
            location = location,
            timeZoneId = timeZone.id,
            utcOffsetFormatted = formatUtcOffset(utcOffsetHours),
            config = config,
            availabilityStatus = status,
            polarStatus = PolarStatus.NORMAL,
            entries = entries
        )
    }

    fun currentCivilDate(
        timeZoneId: String,
        nowEpochMillis: Long = System.currentTimeMillis()
    ): CivilDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            timeInMillis = nowEpochMillis
        }
        return CivilDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatCountdown(diffMillis: Long): String {
        val safeSeconds = max(0L, diffMillis / 1000L)
        val hours = safeSeconds / 3600L
        val minutes = (safeSeconds % 3600L) / 60L
        val seconds = safeSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun computeSolarHours(
        date: CivilDate,
        latitude: Double,
        longitude: Double,
        utcOffsetHours: Double,
        elevationMeters: Double,
        config: PrayerCalculationConfig
    ): ComputedSolarHours {
        val clampedLat = latitude.coerceIn(-89.999, 89.999)
        val jd0 = julianDate(date.year, date.month, date.day) - utcOffsetHours / 24.0

        var fajr: Double? = 5.0
        var sunrise: Double? = 6.0
        var dhuhr: Double? = 12.0
        var asr: Double? = 13.0
        var sunset: Double? = 18.0
        var maghrib: Double? = 18.0
        var isha: Double? = 18.0

        val horizonAngle = 0.8333 + 0.0347 * sqrt(max(0.0, elevationMeters))

        fun midDay(localHourGuess: Double): Double {
            val pos = sunPosition(jd0 + localHourGuess / 24.0)
            return fixHour(12.0 + utcOffsetHours - longitude / 15.0 - pos.equationOfTimeHours)
        }

        fun sunAngleTime(depressionDeg: Double, localHourGuess: Double, beforeNoon: Boolean): Double? {
            val pos = sunPosition(jd0 + localHourGuess / 24.0)
            val noon = fixHour(12.0 + utcOffsetHours - longitude / 15.0 - pos.equationOfTimeHours)
            val numerator = -sinDeg(depressionDeg) - sinDeg(clampedLat) * sinDeg(pos.declinationDeg)
            val denominator = cosDeg(clampedLat) * cosDeg(pos.declinationDeg)
            if (abs(denominator) < 1e-12) return null
            val cosH = numerator / denominator
            if (cosH < -1.0 || cosH > 1.0) return null
            val hourAngle = acosDeg(cosH) / 15.0
            return if (beforeNoon) noon - hourAngle else noon + hourAngle
        }

        fun computeAsrTime(localHourGuess: Double): Double? {
            val pos = sunPosition(jd0 + localHourGuess / 24.0)
            val zenithDiffDeg = abs(clampedLat - pos.declinationDeg)
            if (zenithDiffDeg >= 90.0) return null
            val altitudeDeg = acotDeg(config.asrMethod.shadowFactor + tanDeg(zenithDiffDeg))
            return sunAngleTime(-altitudeDeg, localHourGuess, beforeNoon = false)
        }

        // Two refinement iterations
        repeat(2) {
            fajr = sunAngleTime(config.fajrAngle, fajr ?: 5.0, beforeNoon = true)
            sunrise = sunAngleTime(horizonAngle, sunrise ?: 6.0, beforeNoon = true)
            dhuhr = midDay(dhuhr ?: 12.0) + config.dhuhrOffsetMinutes / 60.0
            asr = computeAsrTime(asr ?: 13.0)
            sunset = sunAngleTime(horizonAngle, sunset ?: 18.0, beforeNoon = false)
            maghrib = sunAngleTime(config.maghribAngle, maghrib ?: 18.0, beforeNoon = false)
            isha = sunAngleTime(config.ishaAngle, isha ?: 18.0, beforeNoon = false)
        }

        // Check true polar day / polar night (no sunrise or sunset)
        if (sunrise == null || sunset == null) {
            val noonPos = sunPosition(jd0 + 0.5)
            val isContinuousDay = (clampedLat >= 0.0 && noonPos.declinationDeg >= 0.0) ||
                (clampedLat < 0.0 && noonPos.declinationDeg < 0.0)
            return ComputedSolarHours(
                fajr = null,
                sunrise = null,
                dhuhr = null,
                asr = null,
                sunset = null,
                maghrib = null,
                isha = null,
                highLatAdjustedSet = emptySet(),
                polarStatus = if (isContinuousDay) {
                    PolarStatus.POLAR_CONTINUOUS_DAY
                } else {
                    PolarStatus.POLAR_CONTINUOUS_NIGHT
                }
            )
        }

        val sr = sunrise!!
        val ss = sunset!!
        val nightDuration = positiveMod(sr - ss, 24.0)
        val adjustedSet = mutableSetOf<PrayerName>()

        fun nightPortion(angle: Double): Double? {
            return when (config.highLatitudeRule) {
                HighLatitudeRule.NIGHT_MIDDLE -> nightDuration * 0.5
                HighLatitudeRule.ONE_SEVENTH -> nightDuration / 7.0
                HighLatitudeRule.ANGLE_BASED -> nightDuration * (angle / 60.0)
                HighLatitudeRule.NONE -> null
            }
        }

        // Apply high-latitude night-portion rules if twilight angles never occur or invert
        if (fajr == null || positiveMod(sr - fajr!!, 24.0) > nightDuration) {
            val portion = nightPortion(config.fajrAngle)
            fajr = portion?.let { sr - it }
            if (fajr != null) adjustedSet.add(PrayerName.FAJR)
        }

        if (maghrib == null || positiveMod(maghrib!! - ss, 24.0) > nightDuration) {
            val portion = nightPortion(config.maghribAngle)
            maghrib = portion?.let { ss + it }
            if (maghrib != null) adjustedSet.add(PrayerName.MAGHRIB)
        }

        if (isha == null || positiveMod(isha!! - ss, 24.0) > nightDuration) {
            val portion = nightPortion(config.ishaAngle)
            isha = portion?.let { ss + it }
            if (isha != null) adjustedSet.add(PrayerName.ISHA)
        }

        val polarStatus = if (adjustedSet.isNotEmpty() || fajr == null || maghrib == null || isha == null) {
            PolarStatus.HIGH_LATITUDE_ADJUSTED
        } else {
            PolarStatus.NORMAL
        }

        return ComputedSolarHours(
            fajr = fajr,
            sunrise = sr,
            dhuhr = dhuhr,
            asr = asr,
            sunset = ss,
            maghrib = maghrib,
            isha = isha,
            highLatAdjustedSet = adjustedSet,
            polarStatus = polarStatus
        )
    }

    private fun resolveNoonOffsetHours(date: CivilDate, timeZone: TimeZone): Double {
        val noonCal = Calendar.getInstance(timeZone).apply {
            clear()
            set(date.year, date.month - 1, date.day, 12, 0, 0)
        }
        return timeZone.getOffset(noonCal.timeInMillis) / 3_600_000.0
    }

    private fun localHoursToEpochMillis(
        date: CivilDate,
        localHours: Double,
        noonOffsetHours: Double,
        timeZone: TimeZone
    ): Long {
        val noonCal = Calendar.getInstance(timeZone).apply {
            clear()
            set(date.year, date.month - 1, date.day, 12, 0, 0)
        }
        val approxEpoch = noonCal.timeInMillis + ((localHours - 12.0) * 3_600_000.0).roundToLong()
        val actualOffsetHours = timeZone.getOffset(approxEpoch) / 3_600_000.0
        val dstDeltaMillis = ((noonOffsetHours - actualOffsetHours) * 3_600_000.0).roundToLong()
        return approxEpoch + dstDeltaMillis
    }

    private fun nextCivilDate(date: CivilDate, timeZone: TimeZone): CivilDate {
        val cal = Calendar.getInstance(timeZone).apply {
            clear()
            set(date.year, date.month - 1, date.day, 12, 0, 0)
            add(Calendar.DAY_OF_MONTH, 1)
        }
        return CivilDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun formatCivilDate(date: CivilDate, timeZone: TimeZone): String {
        val cal = Calendar.getInstance(timeZone).apply {
            clear()
            set(date.year, date.month - 1, date.day, 12, 0, 0)
        }
        val fmt = SimpleDateFormat("EEE, d MMM yyyy", Locale.ENGLISH).apply {
            this.timeZone = timeZone
        }
        return fmt.format(Date(cal.timeInMillis))
    }

    private fun formatTime(epochMillis: Long, timeZone: TimeZone): String {
        // Round to nearest minute cleanly for display consistency
        val roundedEpoch = ((epochMillis + 30_000L) / 60_000L) * 60_000L
        val fmt = SimpleDateFormat("HH:mm", Locale.US).apply {
            this.timeZone = timeZone
        }
        return fmt.format(Date(roundedEpoch))
    }

    private fun formatUtcOffset(offsetHours: Double): String {
        val totalMinutes = (offsetHours * 60.0).roundToLong().toInt()
        val sign = if (totalMinutes >= 0) "+" else "-"
        val absMinutes = abs(totalMinutes)
        val h = absMinutes / 60
        val m = absMinutes % 60
        return String.format(Locale.US, "UTC%s%02d:%02d", sign, h, m)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): SunPosition {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = fixHour(atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0)
        // Signed difference modulo 24 prevents 24h wrap artifacts around vernal equinox
        val eqt = positiveMod(q / 15.0 - ra + 12.0, 24.0) - 12.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        return SunPosition(declinationDeg = decl, equationOfTimeHours = eqt)
    }

    private fun fixAngle(deg: Double): Double = positiveMod(deg, 360.0)
    private fun fixHour(hours: Double): Double = positiveMod(hours, 24.0)

    private fun positiveMod(value: Double, mod: Double): Double {
        val r = value % mod
        return if (r < 0.0) r + mod else r
    }

    private fun sinDeg(deg: Double): Double = sin(Math.toRadians(deg))
    private fun cosDeg(deg: Double): Double = cos(Math.toRadians(deg))
    private fun tanDeg(deg: Double): Double = tan(Math.toRadians(deg))
    private fun asinDeg(x: Double): Double = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double): Double = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun atan2Deg(y: Double, x: Double): Double = Math.toDegrees(atan2(y, x))
    private fun acotDeg(x: Double): Double = Math.toDegrees(atan(1.0 / x))
}
