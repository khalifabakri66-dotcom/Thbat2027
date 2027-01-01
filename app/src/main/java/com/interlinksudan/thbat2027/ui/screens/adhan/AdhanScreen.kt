package com.interlinksudan.thbat2027.ui.screens.adhan

import com.interlinksudan.thbat2027.R

import android.Manifest
import android.location.Address
import android.location.Geocoder
import android.location.LocationManager
import android.media.MediaPlayer
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.graphicsLayer
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import android.widget.VideoView
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.data.SudanCities
import com.interlinksudan.thbat2027.prayer.PrayerCalculator
import com.interlinksudan.thbat2027.prayer.MoonPhaseCalculator
import com.interlinksudan.thbat2027.notifications.PrayerAlerts
import com.interlinksudan.thbat2027.weather.WeatherCard
import com.interlinksudan.thbat2027.ui.theme.*
import com.interlinksudan.thbat2027.ui.components.HomeSectionIcon
import com.interlinksudan.thbat2027.ui.components.SectionCard
import com.interlinksudan.thbat2027.domain.islamic.nextIslamicOccasion
import com.interlinksudan.thbat2027.ui.screens.zakat.ZakatCalculatorScreen
import com.interlinksudan.thbat2027.ui.screens.settings.SettingsScreen
import com.batoulapps.adhan.Prayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import java.time.LocalDate
import java.time.Month
import java.time.Period
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.TextStyle as DateTextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.cos
import com.interlinksudan.thbat2027.*

@Composable
internal fun AdhanScreen(
    city: City,
    dark: Boolean,
    foreground: Color,
    playAudioOnVideoFailure: Boolean,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    BackHandler(enabled = true) { onClose() }
    val screenMediaUri = remember(context) { PrayerAlerts.adhanScreenMediaUri(context) }?.let(Uri::parse)
    val screenMediaType = remember(context) { PrayerAlerts.adhanScreenMediaType(context) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var videoView by remember(screenMediaUri) { mutableStateOf<VideoView?>(null) }
    var videoPrepared by remember(screenMediaUri) { mutableStateOf(false) }
    var videoFailed by remember(screenMediaUri) { mutableStateOf(false) }
    val currentVideoView by rememberUpdatedState(videoView)
    val currentVideoPrepared by rememberUpdatedState(videoPrepared)
    var animationTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(screenMediaUri, videoFailed) {
        if (screenMediaUri == null || screenMediaType != "video" || videoFailed) {
            while (true) {
                animationTick++
                delay(80)
            }
        }
    }

    DisposableEffect(lifecycleOwner, screenMediaUri, screenMediaType, videoFailed) {
        // The default animated scene owns its bundled adhan soundtrack. If a user
        // selected a video, VideoView plays that video's own audio track instead.
        // Stop the background fallback service before starting the in-screen track
        // so the same adhan is never heard twice.
        PrayerAlerts.stopAdhan(context)
        val useBundledSoundtrack = screenMediaUri == null ||
            (videoFailed && playAudioOnVideoFailure)
        val soundtrack = if (useBundledSoundtrack) {
            runCatching { MediaPlayer.create(context, R.raw.adhan) }.getOrNull()
        } else null
        var resumeSoundtrack = false
        var focusHeld = false
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
        val audioAttributes = android.media.AudioAttributes.Builder()
            .setUsage(android.media.AudioAttributes.USAGE_ALARM)
            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val focusListener = android.media.AudioManager.OnAudioFocusChangeListener { change ->
            when (change) {
                android.media.AudioManager.AUDIOFOCUS_LOSS -> {
                    runCatching { if (soundtrack?.isPlaying == true) soundtrack.pause() }
                    resumeSoundtrack = false
                }
                android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                    runCatching { if (soundtrack?.isPlaying == true) soundtrack.pause() }
                    resumeSoundtrack = true
                }
                android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK ->
                    runCatching { soundtrack?.setVolume(.2f, .2f) }
                android.media.AudioManager.AUDIOFOCUS_GAIN -> {
                    runCatching { soundtrack?.setVolume(1f, 1f) }
                    if (resumeSoundtrack) {
                        runCatching { soundtrack?.start() }
                        resumeSoundtrack = false
                    }
                }
            }
        }
        val focusRequest = android.media.AudioFocusRequest.Builder(
            android.media.AudioManager.AUDIOFOCUS_GAIN
        )
            .setAudioAttributes(audioAttributes)
            .setOnAudioFocusChangeListener(focusListener)
            .setWillPauseWhenDucked(true)
            .build()
        soundtrack?.let { player ->
            runCatching { player.setAudioAttributes(audioAttributes) }
            focusHeld = audioManager.requestAudioFocus(focusRequest) ==
                android.media.AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            if (focusHeld) {
                runCatching { player.start() }
                player.setOnCompletionListener {
                    if (focusHeld) {
                        audioManager.abandonAudioFocusRequest(focusRequest)
                        focusHeld = false
                    }
                }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    currentVideoView?.pause()
                    if (runCatching { soundtrack?.isPlaying == true }.getOrDefault(false)) {
                        runCatching { soundtrack?.pause() }
                        resumeSoundtrack = true
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (currentVideoPrepared) currentVideoView?.start()
                    if (resumeSoundtrack) {
                        runCatching { soundtrack?.start() }
                        resumeSoundtrack = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            videoView?.stopPlayback()
            videoView = null
            videoPrepared = false
            runCatching { soundtrack?.stop() }
            runCatching { soundtrack?.release() }
            if (focusHeld) {
                runCatching { audioManager.abandonAudioFocusRequest(focusRequest) }
                focusHeld = false
            }
        }
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF092B24), Color(0xFF031B17)))
        )
    ) {
        if (screenMediaUri != null && screenMediaType == "video" && !videoFailed) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { view ->
                    VideoView(view).apply {
                        videoView = this
                        setVideoURI(screenMediaUri)
                        setOnPreparedListener { player ->
                            player.isLooping = true
                            player.setVolume(1f, 1f)
                            videoPrepared = true
                            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) start()
                        }
                        setOnErrorListener { _, _, _ ->
                            videoPrepared = false
                            videoFailed = true
                            // The lifecycle effect below switches a live alert to the
                            // bundled soundtrack. Keep settings previews silent on failure.
                            true
                        }
                    }
                },
                update = { videoView = it },
                onRelease = { released ->
                    released.stopPlayback()
                    if (videoView === released) videoView = null
                    videoPrepared = false
                }
            )
        } else {
            // Redesigned procedural adhan scene: a luminous mihrab, crescent,
            // layered mosque silhouette and restrained moving light. No bitmap art.
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val gold = Color(0xFFD9B968)
                val cream = Color(0xFFFFF4D6)
                val deep = Color(0xFF06251F)
                val centerX = w * .5f
                val horizon = h * .76f
                val phase = (animationTick % 180) / 180f
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xFF174E40), Color(0xFF092F27), deep)
                    )
                )
                drawCircle(
                    Brush.radialGradient(
                        listOf(gold.copy(alpha = .18f + phase * .05f), Color.Transparent)
                    ),
                    w * .56f,
                    Offset(centerX, h * .43f)
                )

                val outerArch = Path().apply {
                    moveTo(w * .14f, h * .78f)
                    lineTo(w * .14f, h * .42f)
                    cubicTo(w * .14f, h * .18f, w * .34f, h * .08f, centerX, h * .08f)
                    cubicTo(w * .66f, h * .08f, w * .86f, h * .18f, w * .86f, h * .42f)
                    lineTo(w * .86f, h * .78f)
                }
                val innerArch = Path().apply {
                    moveTo(w * .21f, h * .78f)
                    lineTo(w * .21f, h * .43f)
                    cubicTo(w * .21f, h * .23f, w * .37f, h * .15f, centerX, h * .15f)
                    cubicTo(w * .63f, h * .15f, w * .79f, h * .23f, w * .79f, h * .43f)
                    lineTo(w * .79f, h * .78f)
                }
                drawPath(outerArch, gold.copy(alpha = .12f), style = Stroke(2.dp.toPx()))
                drawPath(innerArch, gold.copy(alpha = .28f), style = Stroke(1.dp.toPx()))

                // Crescent and a softly breathing halo.
                val moonCenter = Offset(w * .77f, h * .20f)
                drawCircle(gold.copy(alpha = .10f + phase * .05f), w * .105f, moonCenter)
                drawCircle(cream, w * .055f, moonCenter)
                drawCircle(Color(0xFF174E40), w * .050f, Offset(moonCenter.x + w * .024f, moonCenter.y - h * .012f))

                for (i in 0..42) {
                    val x = ((i * 97f) % w)
                    val y = ((i * 139f) % (h * .58f))
                    val twinkle = .22f + ((animationTick + i * 5) % 18) / 28f
                    drawCircle(cream.copy(alpha = twinkle), (1.1f + (i % 3) * .35f).dp.toPx(), Offset(x, y))
                }
                val lightX = w * (.20f + phase * .60f)
                drawCircle(cream.copy(alpha = .72f), 2.dp.toPx(), Offset(lightX, h * .31f))

                // Distant minarets and central dome.
                val mosque = Path().apply {
                    moveTo(0f, horizon)
                    lineTo(w * .13f, horizon)
                    lineTo(w * .13f, h * .48f)
                    lineTo(w * .16f, h * .44f)
                    lineTo(w * .19f, h * .48f)
                    lineTo(w * .19f, horizon)
                    lineTo(w * .31f, horizon)
                    lineTo(w * .31f, h * .61f)
                    quadraticTo(centerX, h * .43f, w * .69f, h * .61f)
                    lineTo(w * .69f, horizon)
                    lineTo(w * .81f, horizon)
                    lineTo(w * .81f, h * .49f)
                    lineTo(w * .84f, h * .45f)
                    lineTo(w * .87f, h * .49f)
                    lineTo(w * .87f, horizon)
                    lineTo(w, horizon)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(mosque, Color(0xFF041D18).copy(alpha = .94f))
                drawLine(gold.copy(alpha = .62f), Offset(0f, horizon), Offset(w, horizon), 1.5.dp.toPx())

                // A fine illuminated doorway grounds the mihrab composition.
                drawRoundRect(
                    gold.copy(alpha = .25f),
                    topLeft = Offset(centerX - w * .105f, h * .56f),
                    size = androidx.compose.ui.geometry.Size(w * .21f, h * .20f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * .105f, w * .105f),
                    style = Stroke(1.dp.toPx())
                )
            }
            Column(
                Modifier.align(Alignment.TopCenter).padding(top = 54.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "حان وقت الصلاة",
                    color = Color(0xFFFFF4D6),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "حيّ على الصلاة",
                    color = Color(0xFFD9B968),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Button(
            onClick = onClose,
            modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 28.dp, vertical = 36.dp)
                .fillMaxWidth(.88f).heightIn(min = 58.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFC6A45A),
                contentColor = Color(0xFF072720)
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("إيقاف الأذان وإغلاق الشاشة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}


