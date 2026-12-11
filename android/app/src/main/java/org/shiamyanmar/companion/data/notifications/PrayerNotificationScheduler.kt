package org.shiamyanmar.companion.data.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.shiamyanmar.companion.domain.model.AzanTone
import org.shiamyanmar.companion.domain.model.DailyPrayerSchedule
import org.shiamyanmar.companion.domain.model.PrayerAvailabilityStatus
import org.shiamyanmar.companion.domain.model.PrayerName

class PrayerNotificationScheduler(private val context: Context) {

    fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Jafari Prayer Times",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts and optional Azan chime for daily Jafari prayer times"
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun syncDailyAlarms(
        todaySchedule: DailyPrayerSchedule,
        tomorrowSchedule: DailyPrayerSchedule?,
        notificationsEnabled: Boolean,
        azanAudioEnabled: Boolean,
        azanTone: AzanTone,
        nowEpochMillis: Long = System.currentTimeMillis()
    ) {
        ensureNotificationChannel()
        cancelAllAlarms()

        if (!notificationsEnabled) return
        if (todaySchedule.availabilityStatus != PrayerAvailabilityStatus.AVAILABLE) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val candidateEntries = buildList {
            todaySchedule.entries
                .filter { it.prayer.isNotificationEligible && (it.epochMillis ?: 0L) > nowEpochMillis }
                .forEach { entry ->
                    add(entry.prayer to entry.epochMillis!! to (todaySchedule.location?.displayTitle ?: ""))
                }
            if (tomorrowSchedule != null && tomorrowSchedule.availabilityStatus == PrayerAvailabilityStatus.AVAILABLE) {
                val tomorrowFajr = tomorrowSchedule.entries.firstOrNull {
                    it.prayer == PrayerName.FAJR && (it.epochMillis ?: 0L) > nowEpochMillis
                }
                if (tomorrowFajr?.epochMillis != null) {
                    add(
                        (PrayerName.FAJR to tomorrowFajr.epochMillis) to
                            (tomorrowSchedule.location?.displayTitle ?: "")
                    )
                }
            }
        }

        // Schedule next upcoming prayer alarms cleanly by unique request code per prayer
        val scheduledPrayers = mutableSetOf<PrayerName>()
        for ((prayerPair, locationLabel) in candidateEntries) {
            val (prayer, triggerAtMillis) = prayerPair
            if (!scheduledPrayers.add(prayer)) continue

            val pendingIntent = buildPendingIntent(
                prayer = prayer,
                locationLabel = locationLabel,
                azanAudioEnabled = azanAudioEnabled,
                azanTone = azanTone,
                flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            scheduleCompat(alarmManager, triggerAtMillis, pendingIntent)
        }
    }

    fun cancelAllAlarms() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        PrayerName.entries.filter { it.isNotificationEligible }.forEach { prayer ->
            val pendingIntent = buildPendingIntent(
                prayer = prayer,
                locationLabel = "",
                azanAudioEnabled = false,
                azanTone = AzanTone.SYSTEM_NOTIFICATION,
                flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }

    private fun scheduleCompat(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent?
    ) {
        pendingIntent ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                try {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } catch (_: SecurityException) {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun buildPendingIntent(
        prayer: PrayerName,
        locationLabel: String,
        azanAudioEnabled: Boolean,
        azanTone: AzanTone,
        flags: Int
    ): PendingIntent? {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_PRAYER_ALARM
            putExtra(EXTRA_PRAYER_ID, prayer.id)
            putExtra(EXTRA_LOCATION_LABEL, locationLabel)
            putExtra(EXTRA_AZAN_ENABLED, azanAudioEnabled)
            putExtra(EXTRA_AZAN_TONE, azanTone.storageKey)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BASE + prayer.ordinal,
            intent,
            flags
        )
    }

    companion object {
        const val CHANNEL_ID = "shia_myanmar_prayer_channel"
        const val ACTION_PRAYER_ALARM = "org.shiamyanmar.companion.ACTION_PRAYER_ALARM"
        const val EXTRA_PRAYER_ID = "extra_prayer_id"
        const val EXTRA_LOCATION_LABEL = "extra_location_label"
        const val EXTRA_AZAN_ENABLED = "extra_azan_enabled"
        const val EXTRA_AZAN_TONE = "extra_azan_tone"
        private const val REQUEST_CODE_BASE = 2100
    }
}
