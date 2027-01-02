package com.interlinksudan.thbat2027.data.adhan

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import com.interlinksudan.thbat2027.R

data class AdhanPreviewState(
    val available: Boolean = false,
    val durationMs: Int = 0,
    val positionMs: Int = 0,
    val isPlaying: Boolean = false,
    val message: String = ""
)

interface AdhanPreviewDataSource {
    fun load(uri: String?, onCompletion: () -> Unit, onError: (String) -> Unit): AdhanPreviewState
    fun toggle(): AdhanPreviewState
    fun pause(): AdhanPreviewState
    fun stopAndReset(): AdhanPreviewState
    fun seekTo(positionMs: Int): AdhanPreviewState
    fun snapshot(): AdhanPreviewState
    fun release()
}

/** Owns the preview player lifecycle; UI only sends playback commands. */
class AdhanPreviewController(context: Context) : AdhanPreviewDataSource {
    private val appContext = context.applicationContext
    private var player: MediaPlayer? = null
    private var completion: (() -> Unit)? = null
    private var error: ((String) -> Unit)? = null

    override fun load(uri: String?, onCompletion: () -> Unit, onError: (String) -> Unit): AdhanPreviewState {
        release()
        val created = runCatching {
            if (uri.isNullOrBlank()) MediaPlayer.create(appContext, R.raw.adhan)
            else MediaPlayer.create(appContext, Uri.parse(uri))
        }.getOrNull()
        if (created == null) {
            onError("تعذّر تحميل ملف الصوت. تحقق من الملف أو استعد الصوت الافتراضي.")
            return AdhanPreviewState(message = "تعذّر تحميل ملف الصوت. تحقق من الملف أو استعد الصوت الافتراضي.")
        }
        player = created
        completion = onCompletion
        error = onError
        created.setOnCompletionListener {
            runCatching { it.seekTo(0) }
            onCompletion()
        }
        created.setOnErrorListener { _, _, _ ->
            onError("تعذّر تشغيل ملف الصوت المحدد.")
            true
        }
        return AdhanPreviewState(
            available = true,
            durationMs = created.duration.coerceAtLeast(0)
        )
    }

    override fun toggle(): AdhanPreviewState {
        val current = player ?: return AdhanPreviewState(message = "ملف الصوت غير جاهز.")
        return runCatching {
            if (current.isPlaying) current.pause()
            else {
                if (current.currentPosition >= current.duration) current.seekTo(0)
                current.start()
            }
            snapshot()
        }.getOrElse {
            error?.invoke("تعذّر تشغيل الصوت.")
            snapshot().copy(isPlaying = false, message = "تعذّر تشغيل الصوت.")
        }
    }

    override fun pause(): AdhanPreviewState {
        runCatching { player?.pause() }
        return snapshot()
    }

    override fun stopAndReset(): AdhanPreviewState {
        runCatching { player?.pause(); player?.seekTo(0) }
        return snapshot().copy(positionMs = 0, isPlaying = false)
    }

    override fun seekTo(positionMs: Int): AdhanPreviewState {
        runCatching { player?.seekTo(positionMs.coerceIn(0, player?.duration ?: 0)) }
        return snapshot()
    }

    override fun snapshot(): AdhanPreviewState {
        val current = player ?: return AdhanPreviewState()
        return runCatching {
            AdhanPreviewState(
                available = true,
                durationMs = current.duration.coerceAtLeast(0),
                positionMs = current.currentPosition.coerceAtLeast(0),
                isPlaying = current.isPlaying
            )
        }.getOrDefault(AdhanPreviewState())
    }

    override fun release() {
        val old = player
        player = null
        runCatching { old?.stop() }
        runCatching { old?.release() }
    }
}
