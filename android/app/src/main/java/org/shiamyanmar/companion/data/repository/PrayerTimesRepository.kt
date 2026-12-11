package org.shiamyanmar.companion.data.repository

import java.util.Calendar
import java.util.TimeZone
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import org.shiamyanmar.companion.data.location.DeviceLocationProvider
import org.shiamyanmar.companion.data.location.LocationFetchResult
import org.shiamyanmar.companion.data.notifications.PrayerNotificationScheduler
import org.shiamyanmar.companion.data.preferences.UserPreferencesRepository
import org.shiamyanmar.companion.domain.model.CivilDate
import org.shiamyanmar.companion.domain.model.DailyPrayerSchedule
import org.shiamyanmar.companion.domain.model.LocationMode
import org.shiamyanmar.companion.domain.model.PrayerAvailabilityStatus
import org.shiamyanmar.companion.domain.model.PrayerLocation
import org.shiamyanmar.companion.domain.model.UserPreferences
import org.shiamyanmar.companion.domain.prayer.CityCatalog
import org.shiamyanmar.companion.domain.prayer.JafariPrayerTimeCalculator

class PrayerTimesRepository(
    private val preferencesRepository: UserPreferencesRepository,
    private val calculator: JafariPrayerTimeCalculator,
    private val locationProvider: DeviceLocationProvider,
    private val notificationScheduler: PrayerNotificationScheduler
) {

    fun hasLocationPermission(): Boolean = locationProvider.hasLocationPermission()

    fun getAvailableCities(): List<PrayerLocation> = CityCatalog.cities

    fun observeLiveSchedule(): Flow<DailyPrayerSchedule> {
        val tickerFlow = flow {
            while (true) {
                emit(System.currentTimeMillis())
                delay(1_000L)
            }
        }
        return combine(
            preferencesRepository.preferencesFlow,
            tickerFlow
        ) { prefs, nowMillis ->
            calculateScheduleForPreferences(prefs, nowMillis)
        }
    }

    fun calculateScheduleForPreferences(
        prefs: UserPreferences,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyPrayerSchedule {
        val config = prefs.toPrayerCalculationConfig()
        val resolvedLocation = resolveActiveLocation(prefs)

        if (resolvedLocation == null) {
            val tzId = TimeZone.getDefault().id
            val date = calculator.currentCivilDate(tzId, nowMillis)
            val status = if (prefs.locationMode == LocationMode.DEVICE_GPS && !locationProvider.hasLocationPermission()) {
                PrayerAvailabilityStatus.UNAVAILABLE_GPS_PERMISSION
            } else {
                PrayerAvailabilityStatus.UNAVAILABLE_LOCATION
            }
            return calculator.buildUnavailableSchedule(
                date = date,
                location = null,
                timeZoneId = tzId,
                config = config,
                status = status
            )
        }

        val today = calculator.currentCivilDate(resolvedLocation.timeZoneId, nowMillis)
        return calculator.calculateDay(
            date = today,
            location = resolvedLocation,
            config = config,
            nowEpochMillis = nowMillis
        )
    }

    suspend fun refreshDeviceGpsLocation(): LocationFetchResult {
        val result = locationProvider.fetchCurrentLocation()
        if (result is LocationFetchResult.Success) {
            preferencesRepository.saveGpsLocation(
                latitude = result.latitude,
                longitude = result.longitude,
                label = result.label,
                timeZoneId = result.timeZoneId
            )
            rescheduleNotificationsFromPreferences()
        }
        return result
    }

    suspend fun rescheduleNotificationsFromPreferences() {
        val prefs = preferencesRepository.preferencesFlow.first()
        val nowMillis = System.currentTimeMillis()
        val todaySchedule = calculateScheduleForPreferences(prefs, nowMillis)
        val location = todaySchedule.location
        val tomorrowSchedule = if (location != null && todaySchedule.availabilityStatus == PrayerAvailabilityStatus.AVAILABLE) {
            val tomorrowDate = addOneDay(todaySchedule.date, location.timeZoneId)
            calculator.calculateDay(
                date = tomorrowDate,
                location = location,
                config = prefs.toPrayerCalculationConfig(),
                nowEpochMillis = nowMillis
            )
        } else {
            null
        }

        notificationScheduler.syncDailyAlarms(
            todaySchedule = todaySchedule,
            tomorrowSchedule = tomorrowSchedule,
            notificationsEnabled = prefs.notificationsEnabled,
            azanAudioEnabled = prefs.azanAudioEnabled,
            azanTone = prefs.selectedAzanTone,
            nowEpochMillis = nowMillis
        )
    }

    private fun resolveActiveLocation(prefs: UserPreferences): PrayerLocation? {
        return when (prefs.locationMode) {
            LocationMode.MANUAL_CITY -> CityCatalog.findById(prefs.selectedCityId)
            LocationMode.DEVICE_GPS -> {
                val lat = prefs.gpsLatitude
                val lon = prefs.gpsLongitude
                if (lat != null && lon != null) {
                    CityCatalog.fromGpsCoordinates(
                        latitude = lat,
                        longitude = lon,
                        label = prefs.gpsLocationLabel,
                        timeZoneId = prefs.gpsTimeZoneId ?: TimeZone.getDefault().id
                    )
                } else {
                    null
                }
            }
        }
    }

    private fun addOneDay(date: CivilDate, timeZoneId: String): CivilDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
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
}
