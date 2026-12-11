package org.shiamyanmar.companion.data.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import org.shiamyanmar.companion.domain.model.AzanTone

/**
 * Offline Azan audio playback architecture.
 * Uses Android AudioAttributes + MediaPlayer with configurable tone sources,
 * keeping playback strictly offline and gracefully handling silent or absent assets.
 */
class AzanAudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null

    fun isPlaying(): Boolean = runCatching { mediaPlayer?.isPlaying == true }.getOrDefault(false)

    fun play(tone: AzanTone, onCompleted: () -> Unit = {}) {
        stop()
        if (tone == AzanTone.SILENT_VISUAL) {
            onCompleted()
            return
        }

        val uri: Uri? = when (tone) {
            AzanTone.SYSTEM_NOTIFICATION ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            AzanTone.SYSTEM_ALARM_CHIME ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            AzanTone.SILENT_VISUAL -> null
        }

        if (uri == null) {
            onCompleted()
            return
        }

        runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(
                            if (tone == AzanTone.SYSTEM_ALARM_CHIME) {
                                AudioAttributes.USAGE_ALARM
                            } else {
                                AudioAttributes.USAGE_NOTIFICATION
                            }
                        )
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                setOnCompletionListener {
                    stop()
                    onCompleted()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    onCompleted()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
        }.onFailure {
            stop()
            onCompleted()
        }
    }

    fun stop() {
        runCatching {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                release()
            }
        }
        mediaPlayer = null
    }
}
