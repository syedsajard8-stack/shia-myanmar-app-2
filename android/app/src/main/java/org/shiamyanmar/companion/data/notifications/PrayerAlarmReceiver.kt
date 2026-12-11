package org.shiamyanmar.companion.data.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.shiamyanmar.companion.MainActivity
import org.shiamyanmar.companion.R
import org.shiamyanmar.companion.ShiaMyanmarApp
import org.shiamyanmar.companion.domain.model.AzanTone
import org.shiamyanmar.companion.domain.model.PrayerName

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val app = context.applicationContext as? ShiaMyanmarApp ?: return
        val pendingResult = goAsync()

        when (action) {
            PrayerNotificationScheduler.ACTION_PRAYER_ALARM -> {
                val prayerId = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID)
                val locationLabel = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_LOCATION_LABEL).orEmpty()
                val azanEnabled = intent.getBooleanExtra(PrayerNotificationScheduler.EXTRA_AZAN_ENABLED, false)
                val azanToneKey = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_AZAN_TONE)
                    ?: AzanTone.SYSTEM_NOTIFICATION.storageKey

                val prayer = PrayerName.entries.firstOrNull { it.id == prayerId }
                if (prayer != null) {
                    postPrayerNotification(context, prayer, locationLabel)
                    if (azanEnabled) {
                        app.container.azanAudioPlayer.play(AzanTone.fromKey(azanToneKey))
                    }
                }
                CoroutineScope(Dispatchers.Default).launch {
                    try {
                        app.container.prayerTimesRepository.rescheduleNotificationsFromPreferences()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                CoroutineScope(Dispatchers.Default).launch {
                    try {
                        app.container.prayerTimesRepository.rescheduleNotificationsFromPreferences()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            else -> pendingResult.finish()
        }
    }

    private fun postPrayerNotification(
        context: Context,
        prayer: PrayerName,
        locationLabel: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val prayerLabel = when (prayer) {
            PrayerName.FAJR -> context.getString(R.string.prayer_fajr)
            PrayerName.SUNRISE -> context.getString(R.string.prayer_sunrise)
            PrayerName.DHUHR -> context.getString(R.string.prayer_dhuhr)
            PrayerName.ASR -> context.getString(R.string.prayer_asr)
            PrayerName.MAGHRIB -> context.getString(R.string.prayer_maghrib)
            PrayerName.ISHA -> context.getString(R.string.prayer_isha)
        }

        val title = context.getString(R.string.prayer_notif_title, prayerLabel)
        val body = if (locationLabel.isNotBlank()) {
            context.getString(R.string.prayer_notif_body_with_loc, prayerLabel, locationLabel)
        } else {
            context.getString(R.string.prayer_notif_body, prayerLabel)
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            prayer.ordinal,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, PrayerNotificationScheduler.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(3100 + prayer.ordinal, notification)
        }
    }
}
