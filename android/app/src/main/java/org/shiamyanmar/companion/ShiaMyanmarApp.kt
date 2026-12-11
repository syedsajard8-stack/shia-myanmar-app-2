package org.shiamyanmar.companion

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.shiamyanmar.companion.data.local.ShiaMyanmarDatabase
import org.shiamyanmar.companion.data.location.DeviceLocationProvider
import org.shiamyanmar.companion.data.notifications.AzanAudioPlayer
import org.shiamyanmar.companion.data.notifications.PrayerNotificationScheduler
import org.shiamyanmar.companion.data.preferences.UserPreferencesRepository
import org.shiamyanmar.companion.data.repository.DemoFoundationRepository
import org.shiamyanmar.companion.data.repository.PrayerTimesRepository
import org.shiamyanmar.companion.domain.prayer.JafariPrayerTimeCalculator

class AppContainer(application: Application) {
    val database: ShiaMyanmarDatabase by lazy {
        ShiaMyanmarDatabase.getInstance(application)
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(application)
    }

    val demoFoundationRepository: DemoFoundationRepository by lazy {
        DemoFoundationRepository()
    }

    val prayerTimeCalculator: JafariPrayerTimeCalculator by lazy {
        JafariPrayerTimeCalculator()
    }

    val deviceLocationProvider: DeviceLocationProvider by lazy {
        DeviceLocationProvider(application)
    }

    val prayerNotificationScheduler: PrayerNotificationScheduler by lazy {
        PrayerNotificationScheduler(application)
    }

    val azanAudioPlayer: AzanAudioPlayer by lazy {
        AzanAudioPlayer(application)
    }

    val prayerTimesRepository: PrayerTimesRepository by lazy {
        PrayerTimesRepository(
            preferencesRepository = userPreferencesRepository,
            calculator = prayerTimeCalculator,
            locationProvider = deviceLocationProvider,
            notificationScheduler = prayerNotificationScheduler
        )
    }
}

class ShiaMyanmarApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.prayerNotificationScheduler.ensureNotificationChannel()
        appScope.launch {
            runCatching {
                container.prayerTimesRepository.rescheduleNotificationsFromPreferences()
            }
        }
    }
}
