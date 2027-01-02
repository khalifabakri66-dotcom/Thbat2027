package com.interlinksudan.thbat2027.notifications

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.interlinksudan.thbat2027.MainActivity
import com.interlinksudan.thbat2027.R

class AdhanPlaybackService : Service() {
    private var player: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var pausedForFocus = false
    private val audioAttributes: AudioAttributes by lazy {
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
    }
    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> stopSelf()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                player?.let { current ->
                    runCatching { if (current.isPlaying) current.pause() }
                    pausedForFocus = true
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK ->
                runCatching { player?.setVolume(0.2f, 0.2f) }
            AudioManager.AUDIOFOCUS_GAIN -> {
                runCatching { player?.setVolume(1f, 1f) }
                if (pausedForFocus) {
                    pausedForFocus = false
                    runCatching { player?.start() }
                }
            }
        }
    }

    private fun abandonAudioFocus() {
        audioFocusRequest?.let { request -> audioManager?.abandonAudioFocusRequest(request) }
        audioFocusRequest = null
        audioManager = null
        pausedForFocus = false
    }

    companion object {
        const val ACTION_STOP = "com.interlinksudan.thbat2027.STOP_ADHAN"
        const val ACTION_PREVIEW = "com.interlinksudan.thbat2027.PREVIEW_ADHAN"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            player?.let { current ->
                runCatching { if (current.isPlaying) current.stop() }
                runCatching { current.release() }
            }
            player = null
            abandonAudioFocus()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf(startId)
            return START_NOT_STICKY
        }
        val isPreview = intent?.action == ACTION_PREVIEW
        val prayerName = intent?.getStringExtra(PrayerAlerts.EXTRA_PRAYER_NAME)
        if (!isPreview && !PrayerAlerts.isAdhanEnabled(this) &&
            (prayerName == null ||
                (!PrayerAlerts.isPrayerAdhanEnabled(this, prayerName) &&
                    !PrayerAlerts.shouldPlayDefaultVideoAudio(this, prayerName)))
        ) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        PrayerAlerts.createChannels(this)
        val openApp = Intent(this, MainActivity::class.java).apply {
            setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val contentIntent = PendingIntent.getActivity(this, PrayerAlerts.PLAYBACK_ID, openApp, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stopIntent = Intent(this, AdhanPlaybackService::class.java).setAction(ACTION_STOP)
        val stopPendingIntent = PendingIntent.getService(this, PrayerAlerts.PLAYBACK_ID + 1, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(this, PrayerAlerts.PLAYBACK_CHANNEL)
            .setSmallIcon(R.drawable.ic_status_thbat)
            .setCustomContentView(PrayerAlerts.messageViews(this, "ثبات", "جاري تشغيل الأذان", "إيقاف الأذان", stopPendingIntent))
            .setCustomBigContentView(PrayerAlerts.messageViews(this, "ثبات", "جاري تشغيل الأذان", "إيقاف الأذان", stopPendingIntent))
            .setContentIntent(contentIntent)
            .addAction(android.R.drawable.ic_media_pause, "إيقاف الأذان", stopPendingIntent)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
        startForeground(PrayerAlerts.PLAYBACK_ID, notification)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(audioAttributes)
            .setOnAudioFocusChangeListener(audioFocusListener)
            .setWillPauseWhenDucked(true)
            .build()
        audioFocusRequest = focusRequest
        if (audioManager?.requestAudioFocus(focusRequest) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            abandonAudioFocus()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf(startId)
            return START_NOT_STICKY
        }
        player?.let { old ->
            runCatching { if (old.isPlaying) old.stop() }
            runCatching { old.release() }
        }
        val customUri = PrayerAlerts.adhanAudioUri(this)?.let(Uri::parse)
        fun startCandidate(candidate: MediaPlayer?): Boolean {
            if (candidate == null) return false
            return runCatching {
                candidate.setAudioAttributes(audioAttributes)
                candidate.setOnCompletionListener { stopSelf() }
                candidate.setOnErrorListener { _, _, _ -> stopSelf(); true }
                candidate.start()
            }.isSuccess
        }

        val customPlayer = customUri?.let { uri ->
            runCatching { MediaPlayer.create(this, uri) }.getOrNull()
        }
        if (startCandidate(customPlayer)) {
            player = customPlayer
        } else {
            runCatching { customPlayer?.release() }
            val fallbackPlayer = runCatching { MediaPlayer.create(this, R.raw.adhan) }.getOrNull()
            if (startCandidate(fallbackPlayer)) {
                player = fallbackPlayer
            } else {
                runCatching { fallbackPlayer?.release() }
                player = null
            }
        }
        if (player == null) stopSelf()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        player?.let { current ->
            runCatching { if (current.isPlaying) current.stop() }
            runCatching { current.release() }
        }
        player = null
        abandonAudioFocus()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
