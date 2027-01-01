package com.interlinksudan.thbat2027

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
import com.interlinksudan.thbat2027.ui.components.MoonPhaseCard
import com.interlinksudan.thbat2027.HomeScreen
import com.interlinksudan.thbat2027.domain.islamic.nextIslamicOccasion
import com.interlinksudan.thbat2027.ui.screens.zakat.ZakatCalculatorScreen
import com.interlinksudan.thbat2027.ui.screens.settings.SettingsScreen
import com.interlinksudan.thbat2027.ui.screens.adhan.AdhanScreen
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

private val Khartoum = ZoneId.of("Africa/Khartoum")

internal fun nearestSudaneseCity(latitude: Double, longitude: Double): City =
    SudanCities.nearestCity(latitude, longitude)

internal fun Address.toArabicAreaLabel(): String? {
    val neighborhood = subLocality?.trim()?.takeIf { it.isNotEmpty() }
    val localityName = locality?.trim()?.takeIf { it.isNotEmpty() }
    val subDistrict = subAdminArea?.trim()?.takeIf { it.isNotEmpty() }
    val stateName = adminArea?.trim()?.takeIf { it.isNotEmpty() }
    val primary = neighborhood ?: localityName ?: subDistrict ?: stateName
        ?: featureName?.trim()?.takeIf { it.isNotEmpty() }
        ?: return null
    val secondary = when {
        neighborhood != null && localityName != null -> localityName
        primary != stateName && stateName != null -> stateName
        else -> null
    }
    return listOfNotNull(primary, secondary).distinct().joinToString("، ")
}

internal suspend fun reverseGeocodeArea(context: android.content.Context, latitude: Double, longitude: Double): String? {
    if (!Geocoder.isPresent()) return null
    val geocoder = Geocoder(context, Locale("ar"))
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { continuation ->
            try {
                geocoder.getFromLocation(latitude, longitude, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        if (continuation.isActive) continuation.resume(addresses.firstOrNull()?.toArabicAreaLabel())
                    }
                    override fun onError(errorMessage: String?) {
                        if (continuation.isActive) continuation.resume(null)
                    }
                })
            } catch (_: Exception) {
                if (continuation.isActive) continuation.resume(null)
            }
        }
    } else {
        withContext(Dispatchers.IO) {
            try {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()?.toArabicAreaLabel()
            } catch (_: Exception) {
                null
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    private val adhanScreenRequest = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (intent?.getBooleanExtra(EXTRA_OPEN_ADHAN_SCREEN, false) == true) {
            if (Build.VERSION.SDK_INT >= 27) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            }
            adhanScreenRequest.intValue++
        }
        setContent { ThbatApp(adhanScreenRequest.intValue) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_ADHAN_SCREEN, false)) {
            if (Build.VERSION.SDK_INT >= 27) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            }
            adhanScreenRequest.intValue++
        }
    }

    override fun onResume() {
        super.onResume()
        PrayerAlerts.configure(this, PrayerAlerts.selectedCity(this))
    }

    companion object {
        const val EXTRA_OPEN_ADHAN_SCREEN = "com.interlinksudan.thbat2027.OPEN_ADHAN_SCREEN"
    }
}

@Composable
private fun ThbatApp(adhanScreenRequest: Int) {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("thbat_preferences", 0) }
    var city by remember { mutableStateOf(PrayerAlerts.selectedCity(context)) }
    var showSettings by remember { mutableStateOf(false) }
    var showAdhanDetails by remember { mutableStateOf(adhanScreenRequest > 0) }
    BackHandler(enabled = showSettings && !showAdhanDetails) { showSettings = false }
    LaunchedEffect(showAdhanDetails) {
        if (Build.VERSION.SDK_INT >= 27) {
            (context as? ComponentActivity)?.setShowWhenLocked(showAdhanDetails)
            (context as? ComponentActivity)?.setTurnScreenOn(showAdhanDetails)
        }
        val activity = context as? ComponentActivity
        val window = activity?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            if (showAdhanDetails) {
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    LaunchedEffect(adhanScreenRequest) {
        if (adhanScreenRequest > 0) {
            showSettings = false
            showAdhanDetails = true
        }
    }
    var dark by remember { mutableStateOf(preferences.getBoolean("dark_mode", true)) }
    var selectedFontName by remember { mutableStateOf(preferences.getString("app_font", "kufi") ?: "kufi") }
    val selectedFont = fontFamilyFor(selectedFontName)
    var appFontScale by remember {
        mutableFloatStateOf(preferences.getFloat("app_font_scale", 1.0f).coerceIn(0.8f, 1.4f))
    }
    var statusNotificationsEnabled by remember { mutableStateOf(PrayerAlerts.isStatusEnabled(context)) }

    // First-run permission sequence: notifications first, then foreground location.
    // Each prompt is attempted once; later retries remain available from Settings.
    val firstRunLocationClient = remember(context) {
        LocationServices.getFusedLocationProviderClient(context)
    }
    val firstRunScope = rememberCoroutineScope()

    fun resolveFirstRunLocation() {
        val fineGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!fineGranted && !coarseGranted) return

        val request = CurrentLocationRequest.Builder()
            .setPriority(
                if (fineGranted) Priority.PRIORITY_HIGH_ACCURACY
                else Priority.PRIORITY_BALANCED_POWER_ACCURACY
            )
            .setMaxUpdateAgeMillis(10_000L)
            .setDurationMillis(20_000L)
            .build()
        val token = CancellationTokenSource()
        firstRunLocationClient.getCurrentLocation(request, token.token)
            .addOnSuccessListener { location ->
                if (location != null) {
                    firstRunScope.launch {
                        val areaLabel = reverseGeocodeArea(
                            context, location.latitude, location.longitude
                        )
                        val nearest = nearestSudaneseCity(
                            location.latitude, location.longitude
                        ).copy(
                            isDeviceLocation = true,
                            deviceAreaLabel = areaLabel
                        )
                        PrayerAlerts.saveDeviceLocation(
                            context, nearest, location.latitude, location.longitude
                        )
                        city = PrayerAlerts.selectedCity(context)
                    }
                }
            }
    }

    val firstRunLocationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        preferences.edit().putBoolean("first_run_location_processed", true).apply()
        if (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            resolveFirstRunLocation()
        }
    }

    fun requestFirstRunLocationPermission() {
        if (preferences.getBoolean("first_run_location_processed", false)) return
        val fineGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) {
            preferences.edit().putBoolean("first_run_location_processed", true).apply()
            resolveFirstRunLocation()
        } else if (!preferences.getBoolean("first_run_location_prompted", false)) {
            preferences.edit().putBoolean("first_run_location_prompted", true).apply()
            firstRunLocationPermission.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    val firstRunNotificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        statusNotificationsEnabled = granted
        PrayerAlerts.setStatusEnabled(context, granted)
        PrayerAlerts.configure(context, city)
        requestFirstRunLocationPermission()
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
            !preferences.getBoolean("first_run_notifications_prompted", false)
        ) {
            preferences.edit().putBoolean("first_run_notifications_prompted", true).apply()
            firstRunNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            requestFirstRunLocationPermission()
        }
    }

    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        statusNotificationsEnabled = granted
        PrayerAlerts.setStatusEnabled(context, granted)
        PrayerAlerts.configure(context, city)
    }
    LaunchedEffect(city, statusNotificationsEnabled) {
        PrayerAlerts.configure(context, city)
    }
    val background = if (dark) Deep else Ivory
    val foreground = if (dark) Ivory else Ink

    MaterialTheme(
        colorScheme = if (dark) thbatDarkColors() else thbatLightColors(),
        typography = thbatTypography(selectedFont)
    ) {
        val systemDensity = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = systemDensity.density,
                fontScale = systemDensity.fontScale * appFontScale
            )
        ) {
        ProvideTextStyle(value = TextStyle(fontFamily = selectedFont)) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                Modifier.fillMaxSize().background(background)
                    .then(if (showAdhanDetails) Modifier else Modifier.windowInsetsPadding(WindowInsets.safeDrawing))
            ) {
                if (!showAdhanDetails) Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (showSettings) "الإعدادات" else "ثبات",
                        modifier = Modifier.weight(1f),
                        color = foreground, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (showSettings) {
                        TextButton(onClick = { showSettings = false }) {
                            Text("رجوع", color = Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (showSettings) SettingsScreen(
                        city = city,
                        onCity = { selected -> PrayerAlerts.saveCity(context, selected); city = selected },
                        onDeviceLocation = { nearest, latitude, longitude ->
                            PrayerAlerts.saveDeviceLocation(context, nearest, latitude, longitude)
                            city = PrayerAlerts.selectedCity(context)
                        },
                        dark = dark,
                        onDark = { value -> dark = value; preferences.edit().putBoolean("dark_mode", value).apply() },
                        selectedFontName = selectedFontName,
                        onFontSelected = { value ->
                            selectedFontName = value
                            preferences.edit().putString("app_font", value).apply()
                            PrayerAlerts.configure(context, city)
                        },
                        fontScale = appFontScale,
                        onFontScale = { value ->
                            appFontScale = value.coerceIn(0.8f, 1.4f)
                            preferences.edit().putFloat("app_font_scale", appFontScale).apply()
                        },
                        foreground = foreground,
                        statusNotificationsEnabled = statusNotificationsEnabled,
                        onStatusNotifications = { enabled ->
                            if (enabled && Build.VERSION.SDK_INT >= 33 &&
                                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                statusNotificationsEnabled = enabled
                                PrayerAlerts.setStatusEnabled(context, enabled)
                                PrayerAlerts.configure(context, city)
                            }
                        }
                    ) else if (showAdhanDetails) AdhanScreen(city, dark, foreground, playAudioOnVideoFailure = true) {
                        PrayerAlerts.stopAdhan(context)
                        showAdhanDetails = false
                    }
                    else HomeScreen(
                        city = city,
                        dark = dark,
                        foreground = foreground,
                        onAdhanDetails = { showAdhanDetails = true },
                        onSettings = { showSettings = true }
                    )
                }
                // الإعدادات جزء من بطاقات الرئيسية، ولا يوجد شريط تنقل سفلي أو زر إعدادات ثابت.
            }
        }
        }
        }
    }
}
