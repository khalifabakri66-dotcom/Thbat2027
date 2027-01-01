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

private val Emerald = Color(0xFF0B3B32)
private val Deep = Color(0xFF072720)
private val Gold = Color(0xFFC6A45A)
private val Ivory = Color(0xFFF5F0E4)
private val Ink = Color(0xFF173B32)
private val Khartoum = ZoneId.of("Africa/Khartoum")

/**
 * ثوابت الألوان والخطوط المعتمدة للتطبيق.
 * تُستخدم أدوار Material 3 بدلاً من اختيار ألوان مستقلة لكل مكوّن.
 */
private fun thbatDarkColors() = darkColorScheme(
    primary = Gold,
    onPrimary = Deep,
    primaryContainer = Color(0xFF315A4F),
    onPrimaryContainer = Color(0xFFE0F0E6),
    inversePrimary = Color(0xFF725A24),
    secondary = Color(0xFFB9CBBF),
    onSecondary = Color(0xFF20372F),
    secondaryContainer = Color(0xFF354E43),
    onSecondaryContainer = Color(0xFFD5E7DA),
    tertiary = Color(0xFFD8B56C),
    onTertiary = Color(0xFF382A08),
    tertiaryContainer = Color(0xFF57451D),
    onTertiaryContainer = Color(0xFFF5E2B7),
    background = Deep,
    onBackground = Ivory,
    surface = Emerald,
    onSurface = Ivory,
    surfaceVariant = Color(0xFF24483F),
    onSurfaceVariant = Color(0xFFC2D0C7),
    inverseSurface = Ivory,
    inverseOnSurface = Deep,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF8FA69A),
    outlineVariant = Color(0xFF405A50),
    scrim = Color(0x99000000),
    surfaceTint = Gold
)

private fun thbatLightColors() = lightColorScheme(
    primary = Emerald,
    onPrimary = Ivory,
    primaryContainer = Color(0xFFD5E8DC),
    onPrimaryContainer = Color(0xFF123B31),
    inversePrimary = Color(0xFFB9CBBF),
    secondary = Color(0xFF526B60),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE8DF),
    onSecondaryContainer = Color(0xFF263F35),
    tertiary = Color(0xFF8C6B2C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3E2BD),
    onTertiaryContainer = Color(0xFF332506),
    background = Ivory,
    onBackground = Ink,
    surface = Color(0xFFFFFCF5),
    onSurface = Ink,
    surfaceVariant = Color(0xFFE8E2D6),
    onSurfaceVariant = Color(0xFF53675E),
    inverseSurface = Color(0xFF293D35),
    inverseOnSurface = Color(0xFFF5F0E4),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF7A887F),
    outlineVariant = Color(0xFFC4CEC5),
    scrim = Color(0x66000000),
    surfaceTint = Emerald
)

/** مقياس نصي موحّد مستند إلى أدوار Material 3 ومضبوط لقراءة العربية. */
private fun thbatTypography(font: FontFamily) = Typography(
    displayLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = 0.sp),
    displayMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 0.sp),
    displaySmall = TextStyle(fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.sp),
    headlineLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.sp),
    headlineMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = 0.sp),
    headlineSmall = TextStyle(fontFamily = font, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp, letterSpacing = 0.sp),
    titleLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 26.sp, letterSpacing = 0.sp),
    titleMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.sp),
    titleSmall = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
    bodyLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 26.sp, letterSpacing = 0.sp),
    bodyMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
    bodySmall = TextStyle(fontFamily = font, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
    labelLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
    labelMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
    labelSmall = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.sp)
)
private val Kufi = FontFamily(Font(R.font.noto_kufi_arabic, FontWeight.Normal))
private val Amiri = FontFamily(Font(R.font.amiri_regular, FontWeight.Normal))
private val Katibeh = FontFamily(Font(R.font.katibeh_regular, FontWeight.Normal))

private fun fontFamilyFor(name: String): FontFamily = when (name) {
    "amiri", "naskh" -> Amiri // Migrate the previous Naskh choice to the classical Amiri Naskh face.
    "katibeh" -> Katibeh
    else -> Kufi
}

private fun fontLabelFor(name: String): String = when (name) {
    "amiri", "naskh" -> "أميري (نسخ)"
    "katibeh" -> "كتيبة (نسخ وثلث)"
    else -> "الكوفي"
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


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    city: City,
    dark: Boolean,
    foreground: Color,
    onAdhanDetails: () -> Unit,
    onSettings: () -> Unit
) {
    val context = LocalContext.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    var manualTimesRevision by remember { mutableIntStateOf(0) }
    val schedule = remember(city, now / 60_000L, manualTimesRevision) { PrayerCalculator.calculate(city, context = context) }
    val today = LocalDate.now(Khartoum)
    val maghribMillis = schedule.moments.first { it.prayer == Prayer.MAGHRIB }.time.time
    val shariaDate = PrayerCalculator.shariaDate(today, now, maghribMillis)
    val hijri = HijrahDate.from(shariaDate)
    val dateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ar")).withDecimalStyle(DecimalStyle.STANDARD)
    val dayName = shariaDate.dayOfWeek.getDisplayName(DateTextStyle.FULL, Locale.forLanguageTag("ar"))
    val remaining = (schedule.next.time.time - now).coerceAtLeast(0L)
    val h = remaining / 3_600_000L
    val m = (remaining / 60_000L) % 60L
    val s = (remaining / 1000L) % 60L
    val previous = schedule.moments.filter { it.prayer != Prayer.SUNRISE && it.time.before(schedule.next.time) }.lastOrNull()?.time
    val interval = if (previous == null) 6 * 60 * 60 * 1000L else (schedule.next.time.time - previous.time).coerceAtLeast(1L)
    val progress = (1f - remaining.toFloat() / interval.toFloat()).coerceIn(0f, 1f)
    val occasion = remember(shariaDate) { nextIslamicOccasion(shariaDate) }
    val occasionHijri = HijrahDate.from(occasion.second)
    val occasionTargetMillis = remember(occasion, city) {
        PrayerCalculator.calculateForDate(city, occasion.second.minusDays(1), context)
            .first { it.prayer == Prayer.MAGHRIB }.time.time
    }
    val occasionRemaining = (occasionTargetMillis - now).coerceAtLeast(0L)
    val occasionPeriod = Period.between(today, occasion.second).let { if (it.isNegative) Period.ZERO else it }
    val occasionMonths = occasionPeriod.toTotalMonths()
    val occasionDays = occasionPeriod.days.toLong()
    val occasionHours = (occasionRemaining % 86_400_000L) / 3_600_000L
    val previousRamadan = remember(occasionHijri) {
        LocalDate.from(HijrahDate.of(occasionHijri.get(java.time.temporal.ChronoField.YEAR) - 1, 9, 1))
    }
    val occasionPeriodStart = remember(previousRamadan, city) {
        PrayerCalculator.calculateForDate(city, previousRamadan.minusDays(1), context)
            .first { it.prayer == Prayer.MAGHRIB }.time.time
    }
    val occasionProgress = ((now - occasionPeriodStart).toFloat() /
        (occasionTargetMillis - occasionPeriodStart).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val gold = Color(0xFFD9B968)
    val cream = Color(0xFFFFF8E8)
    val ink = Color(0xFF123B30)

    val nextFriday = remember(shariaDate) { shariaDate.with(TemporalAdjusters.next(DayOfWeek.FRIDAY)) }
    val fridayTargetMillis = remember(nextFriday, city) {
        PrayerCalculator.calculateForDate(city, nextFriday.minusDays(1), context)
            .first { it.prayer == Prayer.MAGHRIB }.time.time
    }
    val fridayRemaining = (fridayTargetMillis - now).coerceAtLeast(0L)
    val fridayDays = fridayRemaining / 86_400_000L
    val fridayHours = (fridayRemaining % 86_400_000L) / 3_600_000L
    val fridayMinutes = (fridayRemaining % 3_600_000L) / 60_000L
    val fridayPeriodStart = remember(nextFriday, city) {
        PrayerCalculator.calculateForDate(city, nextFriday.minusWeeks(1).minusDays(1), context)
            .first { it.prayer == Prayer.MAGHRIB }.time.time
    }
    val fridayProgress = ((now - fridayPeriodStart).toFloat() /
        (fridayTargetMillis - fridayPeriodStart).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

    val preferences = remember(context) { context.getSharedPreferences("thbat_preferences", 0) }
    var birthdayDate by remember(context) {
        mutableStateOf(preferences.getString("birthday_date", null)?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        })
    }
    var birthdayDay by remember(birthdayDate) { mutableIntStateOf(birthdayDate?.dayOfMonth ?: today.dayOfMonth) }
    var birthdayMonth by remember(birthdayDate) { mutableStateOf(birthdayDate?.month ?: today.month) }
    var birthdayYear by remember(birthdayDate) { mutableIntStateOf(birthdayDate?.year ?: today.year) }
    var birthdayDayMenu by remember { mutableStateOf(false) }
    var birthdayMonthMenu by remember { mutableStateOf(false) }
    var birthdayYearMenu by remember { mutableStateOf(false) }
    var birthdayConfirmTarget by remember { mutableStateOf<String?>(null) }
    val validBirthday = LocalDate.of(birthdayYear, birthdayMonth, birthdayDay.coerceAtMost(birthdayMonth.length(java.time.Year.isLeap(birthdayYear.toLong()))))
    val nextBirthday = remember(validBirthday, today) {
        val candidate = LocalDate.of(today.year, validBirthday.month,
            validBirthday.dayOfMonth.coerceAtMost(validBirthday.month.length(java.time.Year.isLeap(today.year.toLong()))))
        if (candidate.isAfter(today)) candidate else LocalDate.of(today.year + 1, validBirthday.month,
            validBirthday.dayOfMonth.coerceAtMost(validBirthday.month.length(java.time.Year.isLeap((today.year + 1).toLong()))))
    }
    val birthdayTargetMillis = nextBirthday.atStartOfDay(Khartoum).toInstant().toEpochMilli()
    val previousBirthday = nextBirthday.minusYears(1)
    val birthdayPeriodStart = previousBirthday.atStartOfDay(Khartoum).toInstant().toEpochMilli()
    val birthdayProgress = if (birthdayDate == null) 0f else
        ((now - birthdayPeriodStart).toFloat() /
            (birthdayTargetMillis - birthdayPeriodStart).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val birthdayRemaining = (birthdayTargetMillis - now).coerceAtLeast(0L)
    val birthdayMonths = ChronoUnit.MONTHS.between(today, nextBirthday).coerceAtLeast(0L)
    val birthdayDays = ChronoUnit.DAYS.between(today.plusMonths(birthdayMonths), nextBirthday).coerceAtLeast(0L)
    val birthdayHours = (birthdayRemaining % 86_400_000L) / 3_600_000L
    val birthdayHijri = HijrahDate.from(validBirthday)
    val currentAge = if (birthdayDate != null && !validBirthday.isAfter(today)) {
        Period.between(validBirthday, today)
    } else null
    fun saveBirthday(day: Int = birthdayDay, month: Month = birthdayMonth, year: Int = birthdayYear) {
        val selected = LocalDate.of(year, month, day.coerceAtMost(month.length(java.time.Year.isLeap(year.toLong()))))
        birthdayDate = selected
        preferences.edit().putString("birthday_date", selected.toString()).apply()
    }
    var prayerTimePickerTarget by remember { mutableStateOf<com.interlinksudan.thbat2027.prayer.PrayerMoment?>(null) }
    var pendingPrayerEdit by remember { mutableStateOf<com.interlinksudan.thbat2027.prayer.PrayerMoment?>(null) }
    var pendingPrayerTime by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val todayPrayerMoments = remember(city, shariaDate, manualTimesRevision) {
        PrayerCalculator.calculateForDate(city, shariaDate, context)
    }

    Column(Modifier.fillMaxSize().background(if (dark) Deep else Color(0xFFF0E7D3))) {
    val defaultHomeCardOrder = listOf("prayer", "prayer_times", "occasion", "moon", "weather", "friday", "birthday")
    var homeCardOrder by remember(context) {
        val saved = preferences.getString("home_card_order", null)
        val restored = saved?.split(",")?.filter { it in defaultHomeCardOrder }?.distinct().orEmpty()
        mutableStateOf(restored + defaultHomeCardOrder.filterNot { it in restored })
    }
    val homeListState = rememberLazyListState()
    val reorderableHomeState = rememberReorderableLazyListState(homeListState) { from, to ->
        homeCardOrder = homeCardOrder.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
        preferences.edit().putString("home_card_order", homeCardOrder.joinToString(",")).apply()
    }

        // Secondary information cards: compact, balanced, and less decorative than the primary cards.
        val fridayHijri = HijrahDate.from(nextFriday)
        val fridayCard: @Composable (Modifier) -> Unit = { cardModifier ->
            Column(cardModifier
                .background(Brush.linearGradient(listOf(Color(0xFF14513F), Color(0xFF092E25))), RoundedCornerShape(18.dp))
                .drawBehind {
                    drawRoundRect(gold.copy(alpha = .85f), style = Stroke(.8.dp.toPx()),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()))
                }.padding(horizontal = 10.dp, vertical = 12.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(Modifier.size(15.dp)) {
                        val stroke = 1.5.dp.toPx()
                        drawRoundRect(gold, topLeft = Offset(size.width * .12f, size.height * .16f),
                            size = androidx.compose.ui.geometry.Size(size.width * .76f, size.height * .76f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
                            style = Stroke(stroke))
                        drawLine(gold, Offset(size.width * .30f, size.height * .08f),
                            Offset(size.width * .30f, size.height * .30f), stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        drawLine(gold, Offset(size.width * .70f, size.height * .08f),
                            Offset(size.width * .70f, size.height * .30f), stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        drawLine(gold, Offset(size.width * .14f, size.height * .40f),
                            Offset(size.width * .86f, size.height * .40f), stroke)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("الجمعة القادمة", color = gold, fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1)
                }
                Spacer(Modifier.height(9.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("التاريخ الهجري", color = cream.copy(alpha = .78f), fontSize = 12.sp)
                    Text(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US).format(fridayHijri) + " هـ",
                        color = gold, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr))
                }
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("التاريخ الميلادي", color = cream.copy(alpha = .78f), fontSize = 12.sp)
                    Text(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US).format(nextFriday) + " م",
                        color = cream, fontSize = 12.sp, textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr))
                }
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = gold.copy(alpha = .25f), thickness = .6.dp)
                Spacer(Modifier.height(8.dp))
                Text("متبقي", Modifier.fillMaxWidth(), color = cream.copy(alpha = .8f),
                    fontSize = 12.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(3.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("الأيام المتبقية", color = cream.copy(alpha = .8f), fontSize = 12.sp)
                    Text("$fridayDays يوم", color = gold, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr))
                }
                Text("$fridayHours ساعة • $fridayMinutes دقيقة", Modifier.fillMaxWidth(),
                    color = cream, fontSize = 12.sp, textAlign = TextAlign.Start, maxLines = 1,
                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl))
                Spacer(Modifier.height(9.dp))
                Box(Modifier.fillMaxWidth().height(5.dp)
                    .background(Color.White.copy(alpha = .16f), RoundedCornerShape(50))) {
                    Box(Modifier.fillMaxWidth(fridayProgress).fillMaxHeight()
                        .background(gold, RoundedCornerShape(50)))
                }
            }
        }

        // Birthday card keeps all date controls and countdown while using the secondary-card visual weight.
        val birthdayCard: @Composable (Modifier) -> Unit = { cardModifier ->
            Column(cardModifier
                .background(Brush.linearGradient(listOf(Color(0xFF14513F), Color(0xFF092E25))), RoundedCornerShape(18.dp))
                .drawBehind {
                    drawRoundRect(gold.copy(alpha = .85f), style = Stroke(.8.dp.toPx()),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()))
                }.padding(horizontal = 9.dp, vertical = 11.dp)) {
                Text("عيد ميلادي", Modifier.fillMaxWidth(), color = gold, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("الميلادي", color = cream.copy(alpha = .78f), fontSize = 12.sp)
                    Text(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US).format(validBirthday) + " م",
                        color = gold, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start, maxLines = 1,
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr))
                }
                Spacer(Modifier.height(7.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(.85f)) {
                        OutlinedButton(onClick = { birthdayConfirmTarget = "اليوم" },
                            modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 1.dp)) {
                            Text("$birthdayDay", color = cream, fontSize = 12.sp, maxLines = 1)
                        }
                        DropdownMenu(expanded = birthdayDayMenu, onDismissRequest = { birthdayDayMenu = false }) {
                            (1..birthdayMonth.length(java.time.Year.isLeap(birthdayYear.toLong()))).forEach { day ->
                                DropdownMenuItem(text = { Text(day.toString()) }, onClick = {
                                    birthdayDay = day; birthdayDayMenu = false; saveBirthday(day = day)
                                })
                            }
                        }
                    }
                    Box(Modifier.weight(1.35f)) {
                        OutlinedButton(onClick = { birthdayConfirmTarget = "الشهر" },
                            modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 1.dp)) {
                            Text(birthdayMonth.getDisplayName(DateTextStyle.SHORT, Locale.forLanguageTag("ar")),
                                color = cream, fontSize = 12.sp, maxLines = 1)
                        }
                        DropdownMenu(expanded = birthdayMonthMenu, onDismissRequest = { birthdayMonthMenu = false }) {
                            Month.values().forEach { month ->
                                DropdownMenuItem(text = { Text(month.getDisplayName(DateTextStyle.FULL, Locale.forLanguageTag("ar"))) },
                                    onClick = {
                                        birthdayMonth = month
                                        birthdayDay = birthdayDay.coerceAtMost(month.length(java.time.Year.isLeap(birthdayYear.toLong())))
                                        birthdayMonthMenu = false
                                        saveBirthday()
                                    })
                            }
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        OutlinedButton(onClick = { birthdayConfirmTarget = "السنة" },
                            modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 1.dp)) {
                            Text(birthdayYear.toString(), color = cream, fontSize = 12.sp, maxLines = 1)
                        }
                        DropdownMenu(expanded = birthdayYearMenu, onDismissRequest = { birthdayYearMenu = false },
                            modifier = Modifier.heightIn(max = 300.dp)) {
                            (today.year downTo 1920).forEach { year ->
                                DropdownMenuItem(text = { Text(year.toString()) }, onClick = {
                                    birthdayYear = year
                                    birthdayDay = birthdayDay.coerceAtMost(birthdayMonth.length(java.time.Year.isLeap(year.toLong())))
                                    birthdayYearMenu = false
                                    saveBirthday()
                                })
                            }
                        }
                    }
                }
                Spacer(Modifier.height(7.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("الهجري", color = cream.copy(alpha = .78f), fontSize = 12.sp)
                    Text(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US).format(birthdayHijri) + " هـ",
                        color = cream.copy(alpha = .9f), fontSize = 12.sp,
                        textAlign = TextAlign.Start, maxLines = 1,
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr))
                }
                Spacer(Modifier.height(7.dp))
                HorizontalDivider(color = gold.copy(alpha = .25f), thickness = .6.dp)
                Spacer(Modifier.height(9.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("العمر الحالي", color = cream.copy(alpha = .82f), fontSize = 12.sp)
                    Text(
                        currentAge?.let { "${it.years} سنة • ${it.months} شهر • ${it.days} يوم" }
                            ?: if (birthdayDate == null) "حدد تاريخ ميلادك" else "تحقق من تاريخ الميلاد",
                        color = gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl)
                    )
                }
            }
        }

        val renderHomeCard: @Composable (String) -> Unit = { cardKey ->
            when (cardKey) {
                "prayer" -> {
        // Hero prayer panel adapts its surface and contrast to the selected app theme.
        val prayerCardText = if (dark) cream else ink
        val prayerCardAccent = if (dark) gold else Color(0xFF8C6B2C)
        val prayerCardMuted = if (dark) prayerCardMuted else ink.copy(alpha = .72f)
        val prayerCardBackground = if (dark) {
            Brush.linearGradient(listOf(Color(0xFF14513F), Color(0xFF092E25)))
        } else {
            Brush.linearGradient(listOf(Color(0xFFFFFCF5), Color(0xFFEFE7D8)))
        }
        Box(Modifier.fillMaxWidth().clickable { onAdhanDetails() }.background(prayerCardBackground, RoundedCornerShape(27.dp))
            .drawBehind {
                drawRoundRect(prayerCardAccent, style = Stroke(1.25.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(27.dp.toPx()))
                drawRoundRect(prayerCardAccent.copy(alpha = .34f), topLeft = Offset(5.dp.toPx(), 5.dp.toPx()), size = androidx.compose.ui.geometry.Size(size.width - 10.dp.toPx(), size.height - 10.dp.toPx()), style = Stroke(.7.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(23.dp.toPx()))
                val arch = Path().apply { moveTo(size.width * .16f, size.height * .78f); lineTo(size.width * .16f, size.height * .38f); quadraticTo(size.width * .5f, -size.height * .22f, size.width * .84f, size.height * .38f); lineTo(size.width * .84f, size.height * .78f) }
                drawPath(arch, prayerCardAccent.copy(alpha = .13f), style = Stroke(1.dp.toPx()))
                for (i in 0..6) drawCircle(prayerCardAccent.copy(alpha = .12f), 2.dp.toPx(), Offset(size.width * (.16f + i * .113f), size.height * .14f))
            }.padding(14.dp)) {
            Column(Modifier.fillMaxWidth()) {
                // اسم المنطقة في أعلى يمين البطاقة، والتاريخ الهجري في الجهة المقابلة.
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Canvas(Modifier.size(15.dp)) {
                            val cx = size.width / 2f
                            val pin = Path().apply {
                                moveTo(cx, size.height * .96f)
                                cubicTo(size.width * .42f, size.height * .72f, size.width * .12f, size.height * .43f, size.width * .12f, size.height * .30f)
                                cubicTo(size.width * .12f, -size.height * .02f, size.width * .88f, -size.height * .02f, size.width * .88f, size.height * .30f)
                                cubicTo(size.width * .88f, size.height * .43f, size.width * .58f, size.height * .72f, cx, size.height * .96f)
                                close()
                            }
                            drawPath(pin, prayerCardAccent)
                            drawCircle(if (dark) Color(0xFF124B3D) else Color(0xFFFFFCF5), size.width * .13f, Offset(cx, size.height * .30f))
                        }
                        Spacer(Modifier.width(5.dp))
                        Text(city.locationLabel, color = prayerCardText, fontSize = 13.sp,
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.End, maxLines = 1)
                    }
                    Text(
                        DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ar"))
                            .withDecimalStyle(DecimalStyle.STANDARD).format(hijri) + " هـ",
                        color = prayerCardAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl)
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(dayName, Modifier.fillMaxWidth(), color = prayerCardMuted,
                    fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.End)
                Spacer(Modifier.height(9.dp))
                // فاصل بصري يتوسطه عنوان الصلاة القادمة.
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(Modifier.weight(1f), color = prayerCardAccent.copy(alpha = .55f), thickness = 1.dp)
                        Spacer(Modifier.width(9.dp))
                        HorizontalDivider(Modifier.weight(1f), color = prayerCardAccent.copy(alpha = .55f), thickness = 1.dp)
                    }
                    Text(
                        "الصلاة القادمة",
                        Modifier.background(if (dark) Color(0xFF17483C) else Color(0xFFE8E2D6)).padding(horizontal = 9.dp),
                        color = prayerCardAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(9.dp))
                // اسم الصلاة يميناً ووقتها إلى أقصى اليسار.
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(schedule.next.name, color = prayerCardText, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                    Text(PrayerCalculator.formatTime(schedule.next.time), color = prayerCardText.copy(alpha = .95f), fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr))
                }
                Spacer(Modifier.height(12.dp))
                // العداد في منتصف البطاقة.
                Text(
                    String.format(Locale.US, "%02d:%02d:%02d", h, m, s),
                    Modifier.fillMaxWidth(),
                    color = prayerCardAccent, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMedium.copy(textDirection = TextDirection.Ltr)
                )
                Spacer(Modifier.height(3.dp))
                Text("متبقي على الأذان", Modifier.fillMaxWidth(), color = prayerCardText.copy(alpha = .78f),
                    fontSize = 12.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(9.dp))
                Box(Modifier.fillMaxWidth().height(6.dp).background((if (dark) Color.White else ink).copy(alpha = .16f), RoundedCornerShape(50))) {
                    Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(Brush.horizontalGradient(listOf(Color(0xFFB18A3E), prayerCardAccent, Color(0xFFF6E2A5))), RoundedCornerShape(50)))
                }
            }
        }

                }
                "prayer_times" -> {
                    // Daily prayer times only. Six real entries fit a balanced 3-column × 2-row grid.
                    Column(
                        Modifier.fillMaxWidth()
                            .background(
                                if (dark) Brush.verticalGradient(listOf(Color(0xFF14513F), Color(0xFF092E25)))
                                else Brush.verticalGradient(listOf(Color(0xFFFFF8E8), Color(0xFFEFE3C9))),
                                RoundedCornerShape(20.dp)
                            )
                            .drawBehind {
                                drawRoundRect(
                                    Color(0xFFC6A45A),
                                    style = Stroke(1.dp.toPx()),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx())
                                )
                            }
                            .padding(horizontal = 11.dp, vertical = 12.dp)
                    ) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("مواقيت الصلاة", color = if (dark) cream else ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Box(Modifier.align(Alignment.CenterStart).size(7.dp).background(gold, RoundedCornerShape(50)))
                            Box(Modifier.align(Alignment.CenterEnd).size(7.dp).background(gold, RoundedCornerShape(50)))
                        }
                        Spacer(Modifier.height(11.dp))
                        todayPrayerMoments.chunked(3).forEachIndexed { rowIndex, rowMoments ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowMoments.forEach { item ->
                                    val isNextPrayer = item.prayer == schedule.next.prayer
                                    val isSunrise = item.prayer == Prayer.SUNRISE
                                    Column(
                                        Modifier.weight(1f)
                                            .height(70.dp)
                                            .background(
                                                when {
                                                    isNextPrayer -> if (dark) Color(0xFFE8DDBF) else Color(0xFF103D32)
                                                    dark && isSunrise -> Color(0xFF17483C)
                                                    dark -> Color(0xFF103D32)
                                                    isSunrise -> Color(0xFFE8DDBF)
                                                    else -> Color(0xFFFFF8E8)
                                                },
                                                RoundedCornerShape(12.dp)
                                            )
                                            .then(
                                                if (isNextPrayer) Modifier.drawBehind {
                                                    drawRoundRect(
                                                        Color(0xFFC6A45A),
                                                        style = Stroke(1.5.dp.toPx()),
                                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
                                                    )
                                                } else Modifier
                                            )
                                            .clickable {
                                                if (!isSunrise) prayerTimePickerTarget = item
                                            }
                                            .padding(horizontal = 3.dp, vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            item.name,
                                            color = if (isNextPrayer) { if (dark) ink else cream } else if (dark) cream else ink,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(5.dp))
                                        Text(
                                            PrayerCalculator.formatTime(item.time) +
                                                if (!isSunrise && PrayerCalculator.hasActiveManualTime(context, item.prayer)) " •" else "",
                                            color = if (isNextPrayer) { if (dark) Color(0xFF805B19) else Color(0xFFD9B968) } else if (dark) Color(0xFFD9B968) else Color(0xFF805B19),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)
                                        )
                                    }
                                }
                                repeat((3 - rowMoments.size).coerceAtLeast(0)) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                            if (rowIndex < todayPrayerMoments.chunked(3).lastIndex) {
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }
                "occasion" -> {
                    Column(
                        Modifier.fillMaxWidth()
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF17634D), Color(0xFF082B23))),
                                RoundedCornerShape(23.dp)
                            )
                            .drawBehind {
                                drawRoundRect(
                                    gold.copy(alpha = .9f),
                                    style = Stroke(1.dp.toPx()),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(23.dp.toPx())
                                )
                                val y = size.height * .13f
                                listOf(.16f, .84f).forEach { x ->
                                    drawLine(gold.copy(alpha = .72f), Offset(size.width * x, 0f), Offset(size.width * x, y), 1.dp.toPx())
                                    drawCircle(gold, 4.dp.toPx(), Offset(size.width * x, y + 4.dp.toPx()), style = Stroke(1.dp.toPx()))
                                }
                                drawCircle(gold, 12.dp.toPx(), Offset(size.width * .88f, size.height * .72f))
                                drawCircle(Color(0xFF124B3D), 10.dp.toPx(), Offset(size.width * .92f, size.height * .68f))
                            }
                            .padding(15.dp)
                    ) {
                        Text("المناسبة القادمة", Modifier.fillMaxWidth(), color = gold, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(9.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(occasion.first, color = cream, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                            Text(dateFormat.format(occasionHijri) + " هـ", color = gold, fontSize = 12.sp,
                                fontWeight = FontWeight.Bold, textAlign = TextAlign.Start,
                                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl))
                        }
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(color = gold.copy(alpha = .3f), thickness = .7.dp)
                        Spacer(Modifier.height(11.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("يوم المناسبة بالتقويم الميلادي", color = cream.copy(alpha = .88f), fontSize = 12.sp)
                            Text(dateFormat.format(occasion.second) + " م", color = cream, fontSize = 12.sp,
                                fontWeight = FontWeight.Bold, textAlign = TextAlign.Start,
                                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl))
                        }
                        Spacer(Modifier.height(11.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("متبقي", color = cream.copy(alpha = .88f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text(buildString {
                                if (occasionMonths > 0) append("$occasionMonths شهر")
                                if (occasionDays > 0) { if (isNotEmpty()) append(" و "); append("$occasionDays يوم") }
                                if (occasionHours > 0 || isEmpty()) { if (isNotEmpty()) append(" و "); append("$occasionHours ساعة") }
                            }, color = gold, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Start,
                                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl))
                        }
                        Spacer(Modifier.height(13.dp))
                        Box(Modifier.fillMaxWidth().height(7.dp).background(Color.White.copy(alpha = .18f), RoundedCornerShape(50))) {
                            Box(Modifier.fillMaxWidth(occasionProgress).fillMaxHeight()
                                .background(Brush.horizontalGradient(listOf(Color(0xFFB18A3E), gold, Color(0xFFF6E2A5))), RoundedCornerShape(50)))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("قد يختلف الموعد بحسب رؤية الهلال.", Modifier.fillMaxWidth(),
                            color = cream.copy(alpha = .72f), fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
                "moon" -> {
                    val moonPhase = remember(now / 60_000L) { MoonPhaseCalculator.calculate(now) }
                    MoonPhaseCard(
                        phaseName = moonPhase.name,
                        illumination = moonPhase.illumination,
                        waxing = moonPhase.waxing,
                        fraction = moonPhase.fraction,
                        dark = dark
                    )
                }
                "weather" -> WeatherCard(city, dark, now)
                "friday" -> fridayCard(Modifier.fillMaxWidth())
                "birthday" -> birthdayCard(Modifier.fillMaxWidth())
            }
        }

        // Fixed dashboard grid: detailed section content opens on its own screen.
        var selectedHomeCard by remember { mutableStateOf<String?>(null) }
        BackHandler(enabled = selectedHomeCard != null) { selectedHomeCard = null }
        if (selectedHomeCard == null) {
            Column(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 13.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                renderHomeCard("prayer")
                val sectionKeys = (homeCardOrder.filter { it != "prayer" } + "settings_entry").distinct()
                sectionKeys.chunked(2).forEach { rowKeys ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowKeys.forEach { key ->
                            val title = when (key) {
                                "prayer_times" -> "مواقيت الصلاة"
                                "occasion" -> "المناسبة القادمة"
                                "moon" -> "القمر اليوم"
                                "weather" -> "الطقس"
                                "friday" -> "الجمعة القادمة"
                                "birthday" -> "عيد ميلادي"
                                else -> "الإعدادات"
                            }
                            val subtitle = when (key) {
                                "prayer_times" -> "عرض أوقات الصلوات"
                                "occasion" -> occasion.first
                                "moon" -> MoonPhaseCalculator.calculate(now).name
                                "weather" -> city.locationLabel
                                "friday" -> "$fridayDays يوم متبقٍ"
                                "birthday" -> if (birthdayDate == null) "أضف تاريخ ميلادك" else "العد التنازلي والعمر"
                                else -> "الموقع والأذان والتنبيهات والمظهر"
                            }
                            Surface(
                                modifier = Modifier.weight(1f).height(78.dp).clickable {
                                    if (key == "settings_entry") onSettings() else selectedHomeCard = key
                                },
                                shape = RoundedCornerShape(19.dp),
                                color = if (dark) Color(0xFF103D32) else Color(0xFFFFFCF5),
                                shadowElevation = 3.dp,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp, if (dark) Gold.copy(alpha = .58f) else Color(0xFFB99A5A).copy(alpha = .62f)
                                )
                            ) {
                                Column(
                                    Modifier.fillMaxSize()
                                        .background(
                                            if (dark) Brush.verticalGradient(listOf(Color(0xFF174B3D), Color(0xFF0D352B)))
                                            else Brush.verticalGradient(listOf(Color(0xFFFFFEFA), Color(0xFFF1E8D7))),
                                            RoundedCornerShape(19.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        Modifier.size(27.dp)
                                            .background(
                                                if (dark) Color(0xFF0B3027) else Color(0xFFE9DFC9),
                                                RoundedCornerShape(10.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(Modifier.size(17.dp)) {
                                            val stroke = 1.55.dp.toPx()
                                            val cx = size.width / 2f
                                            val cy = size.height / 2f
                                            val iconColor = if (dark) Color(0xFFE2C77F) else Color(0xFF80632E)
                                            when (key) {
                                                "prayer_times" -> {
                                                    drawCircle(iconColor, radius = size.minDimension * .39f, center = Offset(cx, cy), style = Stroke(stroke))
                                                    drawLine(iconColor, Offset(cx, cy), Offset(cx, size.height * .25f), stroke)
                                                    drawLine(iconColor, Offset(cx, cy), Offset(size.width * .69f, size.height * .59f), stroke)
                                                }
                                                "occasion" -> {
                                                    val star = Path()
                                                    for (i in 0..9) {
                                                        val angle = Math.PI * (i * 36.0 - 90.0) / 180.0
                                                        val radius = size.minDimension * if (i % 2 == 0) .43f else .19f
                                                        val point = Offset(cx + kotlin.math.cos(angle).toFloat() * radius, cy + kotlin.math.sin(angle).toFloat() * radius)
                                                        if (i == 0) star.moveTo(point.x, point.y) else star.lineTo(point.x, point.y)
                                                    }
                                                    star.close()
                                                    drawPath(star, iconColor, style = Stroke(stroke))
                                                }
                                                "moon" -> {
                                                    drawCircle(iconColor, size.minDimension * .39f, Offset(cx * .88f, cy), style = Stroke(stroke))
                                                    drawCircle(if (dark) Color(0xFF0B3027) else Color(0xFFE9DFC9), size.minDimension * .34f, Offset(cx * 1.25f, cy * .78f))
                                                }
                                                "weather" -> {
                                                    drawCircle(iconColor, size.minDimension * .22f, Offset(size.width * .35f, size.height * .55f), style = Stroke(stroke))
                                                    drawCircle(iconColor, size.minDimension * .28f, Offset(size.width * .57f, size.height * .43f), style = Stroke(stroke))
                                                    drawCircle(iconColor, size.minDimension * .19f, Offset(size.width * .73f, size.height * .59f), style = Stroke(stroke))
                                                    drawLine(iconColor, Offset(size.width * .2f, size.height * .72f), Offset(size.width * .83f, size.height * .72f), stroke)
                                                }
                                                "friday" -> {
                                                    val dome = Path().apply {
                                                        moveTo(size.width * .18f, size.height * .78f)
                                                        lineTo(size.width * .18f, size.height * .55f)
                                                        quadraticTo(cx, size.height * -.02f, size.width * .82f, size.height * .55f)
                                                        lineTo(size.width * .82f, size.height * .78f)
                                                    }
                                                    drawPath(dome, iconColor, style = Stroke(stroke))
                                                    drawLine(iconColor, Offset(size.width * .12f, size.height * .8f), Offset(size.width * .88f, size.height * .8f), stroke)
                                                    drawLine(iconColor, Offset(cx, size.height * .14f), Offset(cx, size.height * .02f), stroke)
                                                }
                                                "birthday" -> {
                                                    drawRoundRect(iconColor, Offset(size.width * .18f, size.height * .48f), androidx.compose.ui.geometry.Size(size.width * .64f, size.height * .39f), androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()), style = Stroke(stroke))
                                                    drawLine(iconColor, Offset(cx, size.height * .48f), Offset(cx, size.height * .87f), stroke)
                                                    drawLine(iconColor, Offset(size.width * .16f, size.height * .62f), Offset(size.width * .84f, size.height * .62f), stroke)
                                                    drawArc(iconColor, 205f, 135f, false, Offset(size.width * .28f, size.height * .12f), androidx.compose.ui.geometry.Size(size.width * .22f, size.height * .27f), style = Stroke(stroke))
                                                    drawArc(iconColor, 20f, 135f, false, Offset(size.width * .5f, size.height * .12f), androidx.compose.ui.geometry.Size(size.width * .22f, size.height * .27f), style = Stroke(stroke))
                                                }
                                                else -> {
                                                    drawCircle(iconColor, size.minDimension * .23f, Offset(cx, cy), style = Stroke(stroke))
                                                    for (i in 0..7) {
                                                        val angle = Math.PI * i / 4.0
                                                        val inner = size.minDimension * .31f
                                                        val outer = size.minDimension * .44f
                                                        drawLine(
                                                            iconColor,
                                                            Offset(cx + kotlin.math.cos(angle).toFloat() * inner, cy + kotlin.math.sin(angle).toFloat() * inner),
                                                            Offset(cx + kotlin.math.cos(angle).toFloat() * outer, cy + kotlin.math.sin(angle).toFloat() * outer),
                                                            stroke
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(title, color = if (dark) Color(0xFFE7D19A) else Color(0xFF263E34),
                                        fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                                        textAlign = TextAlign.Center)
                                    Text(subtitle, color = if (dark) Color(0xFFC5D5CB) else Color(0xFF746B5A),
                                        fontSize = 11.sp, maxLines = 1, textAlign = TextAlign.Center)
                                }
                            }
                        }
                        if (rowKeys.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            val sectionTitle = when (selectedHomeCard) {
                "prayer_times" -> "مواقيت الصلاة"
                "occasion" -> "المناسبة القادمة"
                "moon" -> "القمر اليوم"
                "weather" -> "الطقس"
                "friday" -> "الجمعة القادمة"
                "birthday" -> "عيد ميلادي"
                else -> ""
            }
            val sectionSubtitle = when (selectedHomeCard) {
                "prayer_times" -> "جدول صلوات اليوم وإمكانية تعديل أوقاتها"
                "occasion" -> "تابع موعد المناسبة الإسلامية القادمة"
                "moon" -> "طور القمر ونسبة الإضاءة الحالية"
                "weather" -> "أحوال الطقس في ${city.locationLabel}"
                "friday" -> "الوقت المتبقي حتى دخول يوم الجمعة"
                "birthday" -> "تاريخ الميلاد والعمر والموعد القادم"
                else -> ""
            }
            Column(
                Modifier.weight(1f).fillMaxWidth()
                    .background(
                        if (dark) Brush.verticalGradient(listOf(Color(0xFF092E26), Deep))
                        else Brush.verticalGradient(listOf(Color(0xFFFFFCF5), Color(0xFFEDE4D3)))
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { selectedHomeCard = null }) {
                        Text("رجوع", color = if (dark) Gold else Color(0xFF80632E),
                            fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(sectionTitle, color = foreground, fontSize = 20.sp,
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text(sectionSubtitle, color = foreground.copy(alpha = .72f),
                            fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 1)
                    }
                    Spacer(Modifier.width(48.dp))
                }
                Box(
                    Modifier.weight(1f).fillMaxWidth()
                        .background(
                            if (dark) Brush.linearGradient(listOf(Color(0xFF124B3D), Color(0xFF0B3028)))
                            else Brush.linearGradient(listOf(Color(0xFFFFFEFA), Color(0xFFF3EBDD))),
                            RoundedCornerShape(26.dp)
                        )
                        .drawBehind {
                            val edge = if (dark) Gold.copy(alpha = .72f) else Color(0xFFB99A5A)
                            drawRoundRect(edge, style = Stroke(1.dp.toPx()),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(26.dp.toPx()))
                            drawRoundRect(edge.copy(alpha = .24f), topLeft = Offset(5.dp.toPx(), 5.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(size.width - 10.dp.toPx(), size.height - 10.dp.toPx()),
                                style = Stroke(.7.dp.toPx()),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(22.dp.toPx()))
                            drawCircle(edge.copy(alpha = .12f), size.minDimension * .22f,
                                Offset(size.width * .92f, size.height * .12f))
                            drawCircle(edge.copy(alpha = .10f), size.minDimension * .16f,
                                Offset(size.width * .08f, size.height * .88f))
                        }
                        .padding(horizontal = 14.dp, vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.fillMaxWidth()
                            .graphicsLayer {
                                scaleX = 1.08f
                                scaleY = 1.08f
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        renderHomeCard(selectedHomeCard!!)
                    }
                }
            }
        }

        prayerTimePickerTarget?.let { prayerToPick ->
            val initialCalendar = remember(prayerToPick) {
                java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone(Khartoum)).apply {
                    time = prayerToPick.time
                }
            }
            val timePickerState = rememberTimePickerState(
                initialHour = initialCalendar.get(java.util.Calendar.HOUR_OF_DAY),
                initialMinute = initialCalendar.get(java.util.Calendar.MINUTE),
                is24Hour = false
            )
            AlertDialog(
                onDismissRequest = { prayerTimePickerTarget = null },
                title = { Text("اختيار وقت الصلاة") },
                text = { TimePicker(state = timePickerState) },
                confirmButton = {
                    TextButton(onClick = {
                        pendingPrayerEdit = prayerToPick
                        pendingPrayerTime = timePickerState.hour to timePickerState.minute
                        prayerTimePickerTarget = null
                    }) { Text("متابعة") }
                },
                dismissButton = {
                    TextButton(onClick = { prayerTimePickerTarget = null }) { Text("إلغاء") }
                }
            )
        }

        if (pendingPrayerEdit != null && pendingPrayerTime != null) {
            val prayerToEdit = pendingPrayerEdit!!
            val selectedTime = pendingPrayerTime!!
            AlertDialog(
                onDismissRequest = { pendingPrayerEdit = null; pendingPrayerTime = null },
                title = { Text("تأكيد تعديل وقت الصلاة") },
                text = {
                    Text(
                        "هل أنت متأكد أنك تريد تعديل وقت صلاة ${prayerToEdit.name} إلى " +
                            String.format(Locale.US, "%02d:%02d", selectedTime.first, selectedTime.second) +
                            "؟ سيظل هذا الوقت معتمداً لمدة 3 أيام، ثم يعود التطبيق تلقائياً إلى الوقت المحسوب."
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        PrayerCalculator.saveManualTime(context, prayerToEdit.prayer, selectedTime.first, selectedTime.second)
                        PrayerAlerts.configure(context, city)
                        manualTimesRevision++
                        pendingPrayerEdit = null
                        pendingPrayerTime = null
                    }) { Text("تأكيد التعديل") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingPrayerEdit = null; pendingPrayerTime = null }) { Text("إلغاء") }
                }
            )
        }

        birthdayConfirmTarget?.let { target ->
            AlertDialog(
                onDismissRequest = { birthdayConfirmTarget = null },
                title = { Text("تأكيد التعديل") },
                text = { Text("هل تريد تعديل $target؟") },
                confirmButton = {
                    TextButton(onClick = {
                        when (birthdayConfirmTarget) {
                            "اليوم" -> birthdayDayMenu = true
                            "الشهر" -> birthdayMonthMenu = true
                            "السنة" -> birthdayYearMenu = true
                        }
                        birthdayConfirmTarget = null
                    }) { Text("نعم") }
                },
                dismissButton = {
                    TextButton(onClick = { birthdayConfirmTarget = null }) { Text("لا") }
                }
            )
        }


    }
}

@Composable
private fun AdhanScreen(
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

@Composable
private fun MoonPhaseCard(
    phaseName: String,
    illumination: Int,
    waxing: Boolean,
    fraction: Double,
    dark: Boolean
) {
    val cardShape = RoundedCornerShape(20.dp)
    val cardBackground = if (dark) {
        Brush.linearGradient(listOf(Color(0xFF124B3D), Color(0xFF082B23)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFFFFCF3), Color(0xFFF1EAD8)))
    }
    val titleColor = if (dark) Color(0xFFD9B968) else Color(0xFF124B3D)
    val primaryText = if (dark) Color(0xFFFFF8E8) else Color(0xFF183B32)
    val secondaryText = if (dark) Color(0xFFD9B968) else Color(0xFF80652E)
    val borderColor = if (dark) Color(0xFFD9B968).copy(alpha = .85f) else Color(0xFFB99A55).copy(alpha = .8f)

    Column(
        Modifier.fillMaxWidth()
            .background(cardBackground, cardShape)
            .drawBehind {
                drawRoundRect(
                    borderColor,
                    style = Stroke(1.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx())
                )
            }
            .padding(horizontal = 16.dp, vertical = 13.dp)
    ) {
        Text(
            "القمر اليوم",
            Modifier.fillMaxWidth(),
            color = titleColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Rtl)
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    phaseName,
                    color = primaryText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    maxLines = 2
                )
                Text(
                    if (waxing) "في طور التزايد" else "في طور التناقص",
                    color = secondaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
                Text(
                    "الإضاءة $illumination%",
                    color = secondaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)
                )
            }
            Box(
                modifier = Modifier.size(width = 100.dp, height = 112.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(88.dp)) {
                    val radius = size.minDimension * .43f
                    val centerX = size.width / 2f
                    val centerY = size.height / 2f
                    drawCircle(Color(0xFF172B27), radius, Offset(centerX, centerY))
                    val terminator = cos(2.0 * Math.PI * fraction).toFloat()
                    val direction = if (waxing) 1f else -1f
                    val path = Path().apply {
                        moveTo(centerX, centerY - radius)
                        cubicTo(
                            centerX + direction * radius * 1.35f, centerY - radius * .55f,
                            centerX + direction * radius * 1.35f, centerY + radius * .55f,
                            centerX, centerY + radius
                        )
                        cubicTo(
                            centerX + direction * terminator * radius * 2f, centerY + radius * .72f,
                            centerX + direction * terminator * radius * 2f, centerY - radius * .72f,
                            centerX, centerY - radius
                        )
                        close()
                    }
                    drawPath(path, Color(0xFFF6E7B8))
                    drawCircle(
                        Color(0xFFD9B968).copy(alpha = .55f),
                        radius,
                        Offset(centerX, centerY),
                        style = Stroke(1.dp.toPx())
                    )
                }
            }
        }
    }
}
private fun nextIslamicOccasion(today: LocalDate): Pair<String, LocalDate> {
    val hijriYear = HijrahDate.from(today).get(java.time.temporal.ChronoField.YEAR)
    val occasions = listOf(
        Triple(1, 1, "رأس السنة الهجرية"),
        Triple(3, 12, "المولد النبوي الشريف"),
        Triple(9, 1, "بداية شهر رمضان"),
        Triple(10, 1, "عيد الفطر المبارك"),
        Triple(12, 9, "يوم عرفة"),
        Triple(12, 10, "عيد الأضحى المبارك")
    )
    return (hijriYear..hijriYear + 1).flatMap { year ->
        occasions.map { (month, day, name) ->
            Triple(name, LocalDate.from(HijrahDate.of(year, month, day)), year)
        }
    }.filter { !it.second.isBefore(today) }
        .minByOrNull { it.second }!!
        .let { it.first to it.second }
}

@Composable
private fun SectionCard(title: String, dark: Boolean, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    if (dark) listOf(Color(0xFF12483B), Color(0xFF0A3027))
                    else listOf(Color(0xFFFFF9EB), Color(0xFFF4E9D1))
                ),
                RoundedCornerShape(21.dp)
            )
            .drawBehind {
                val frame = if (dark) Color(0xFFD7B565) else Color(0xFFB79550)
                drawRoundRect(frame.copy(alpha = .9f), style = Stroke(1.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(21.dp.toPx()))
                drawRoundRect(frame.copy(alpha = .3f), topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
                    style = Stroke(.6.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(17.dp.toPx()))
            }
            .padding(16.dp)
    ) {
        Text(title, color = if (dark) Color(0xFFE0C477) else Color(0xFF174638), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(10.dp))
        content()
    }
}


private fun nearestSudaneseCity(latitude: Double, longitude: Double): City =
    SudanCities.nearestCity(latitude, longitude)

private fun Address.toArabicAreaLabel(): String? {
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

private suspend fun reverseGeocodeArea(context: android.content.Context, latitude: Double, longitude: Double): String? {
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

@Composable
private fun SettingsScreen(
    city: City,
    onCity: (City) -> Unit,
    onDeviceLocation: (City, Double, Double) -> Unit,
    dark: Boolean,
    onDark: (Boolean) -> Unit,
    selectedFontName: String,
    onFontSelected: (String) -> Unit,
    fontScale: Float,
    onFontScale: (Float) -> Unit,
    foreground: Color,
    statusNotificationsEnabled: Boolean,
    onStatusNotifications: (Boolean) -> Unit
 ) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    fun hasExactAlarmAccess(): Boolean =
        Build.VERSION.SDK_INT < 31 ||
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
    var exactAlarmAllowed by remember { mutableStateOf(hasExactAlarmAccess()) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) exactAlarmAllowed = hasExactAlarmAccess()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var expanded by remember { mutableStateOf(false) }
    var citySearch by remember { mutableStateOf("") }
    var showFontConfirmation by remember { mutableStateOf(false) }
    var pendingFontName by remember { mutableStateOf(selectedFontName) }
    val prayerScreenOptions = listOf(
        "FAJR" to "الفجر",
        "DHUHR" to "الظهر",
        "ASR" to "العصر",
        "MAGHRIB" to "المغرب",
        "ISHA" to "العشاء"
    )
    val availablePrayerModes = listOf(
        PrayerAlerts.PrayerAlertMode.SOUND to "أذان صوتي",
        PrayerAlerts.PrayerAlertMode.VIDEO to "أذان مرئي",
        PrayerAlerts.PrayerAlertMode.OFF to "صامت"
    )
    var prayerModes by remember {
        mutableStateOf(prayerScreenOptions.associate { it.first to PrayerAlerts.prayerAlertMode(context, it.first) })
    }
    var expandedPrayerMode by remember { mutableStateOf<String?>(null) }
    var pendingPrayerSelection by remember { mutableStateOf<Pair<String, PrayerAlerts.PrayerAlertMode>?>(null) }
    var screenPermissionMessage by remember { mutableStateOf("") }

    fun updatePrayerMode(prayerName: String, mode: PrayerAlerts.PrayerAlertMode) {
        prayerModes = prayerModes + (prayerName to mode)
        PrayerAlerts.setPrayerAlertMode(context, prayerName, mode)
        PrayerAlerts.configure(context, city)
    }

    val screenNotificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val pending = pendingPrayerSelection
        pendingPrayerSelection = null
        if (granted && pending != null) {
            updatePrayerMode(pending.first, pending.second)
            screenPermissionMessage = "تم حفظ وضع تنبيه الأذان."
        } else if (pending != null) {
            screenPermissionMessage = "يلزم السماح بالإشعارات لتفعيل تنبيه الأذان."
        }
    }
    var selectedAudioUri by remember { mutableStateOf(PrayerAlerts.adhanAudioUri(context)) }
    var audioMessage by remember { mutableStateOf("") }
    var audioPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var audioDurationMs by remember { mutableIntStateOf(0) }
    var audioPositionMs by remember { mutableIntStateOf(0) }
    var audioIsPlaying by remember { mutableStateOf(false) }
    DisposableEffect(context, selectedAudioUri) {
        val created = runCatching {
            if (selectedAudioUri != null) MediaPlayer.create(context, Uri.parse(selectedAudioUri))
            else MediaPlayer.create(context, R.raw.adhan)
        }.getOrNull()
        if (created == null) {
            audioPlayer = null
            audioDurationMs = 0
            audioPositionMs = 0
            audioIsPlaying = false
            audioMessage = "تعذّر تحميل ملف الصوت. تحقق من الملف أو استعد الصوت الافتراضي."
        } else {
            audioPlayer = created
            audioDurationMs = created.duration.coerceAtLeast(0)
            audioPositionMs = 0
            audioIsPlaying = false
            created.setOnCompletionListener {
                audioIsPlaying = false
                audioPositionMs = 0
                runCatching { it.seekTo(0) }
            }
            created.setOnErrorListener { _, _, _ ->
                audioIsPlaying = false
                audioMessage = "تعذّر تشغيل ملف الصوت المحدد."
                true
            }
            audioMessage = ""
        }
        onDispose {
            if (audioPlayer === created) audioPlayer = null
            runCatching { created?.stop() }
            runCatching { created?.release() }
        }
    }
    LaunchedEffect(audioPlayer, audioIsPlaying) {
        while (audioIsPlaying && audioPlayer != null) {
            audioPositionMs = runCatching { audioPlayer?.currentPosition ?: 0 }.getOrDefault(0)
            delay(250)
        }
    }
    fun audioTimeLabel(milliseconds: Int): String {
        val seconds = (milliseconds.coerceAtLeast(0) / 1000)
        return String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)
    }
    var selectedScreenMediaUri by remember { mutableStateOf(PrayerAlerts.adhanScreenMediaUri(context)) }
    var selectedScreenMediaType by remember { mutableStateOf(PrayerAlerts.adhanScreenMediaType(context)) }
    var screenMediaMessage by remember { mutableStateOf("") }
    var showMediaPreview by remember { mutableStateOf(false) }
    fun saveScreenMedia(uri: Uri?, type: String) {
        if (uri == null) return
        val persisted = runCatching {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }.isSuccess
        if (persisted) {
            PrayerAlerts.setAdhanScreenMedia(context, uri.toString(), type)
            selectedScreenMediaUri = uri.toString()
            selectedScreenMediaType = type
            screenMediaMessage = if (type == "image") "تم اختيار صورة شاشة الأذان." else "تم اختيار فيديو شاشة الأذان."
        } else {
            screenMediaMessage = "تعذّر حفظ صلاحية الملف. اختر ملفاً من ذاكرة الهاتف مرة أخرى."
        }
    }
    val screenMediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val type = context.contentResolver.getType(uri)
            if (type?.startsWith("video/") == true) saveScreenMedia(uri, "video")
            else screenMediaMessage = "يرجى اختيار ملف فيديو مدعوم."
        }
    }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val persisted = runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }.isSuccess
            if (persisted) {
                PrayerAlerts.setAdhanAudioUri(context, uri.toString())
                selectedAudioUri = uri.toString()
                audioMessage = "تم اختيار ملف الأذان وحفظه."
            } else {
                audioMessage = "تعذّر حفظ صلاحية الملف. اختر ملفاً من ذاكرة الهاتف مرة أخرى."
            }
        }
    }
    var locating by remember { mutableStateOf(false) }
    var locationMessage by remember { mutableStateOf("") }
    val fusedLocationClient = remember(context) { LocationServices.getFusedLocationProviderClient(context) }
    val locationScope = rememberCoroutineScope()

    fun fetchDeviceLocation() {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val locationEnabled = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                locationManager.isLocationEnabled
            } else {
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }
        }.getOrDefault(false)
        if (!locationEnabled) {
            locating = false
            locationMessage = "خدمة الموقع مغلقة. افتح إعدادات الموقع وشغّلها، ثم ارجع واضغط «الموقع الحالي»."
            runCatching {
                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            }.onFailure {
                locationMessage = "خدمة الموقع مغلقة. افتح إعدادات الهاتف ثم الموقع وشغّله، وبعدها حاول مجدداً."
            }
            return
        }

        locating = true
        locationMessage = "جارٍ تحديد موقعك..."
        val hasFineLocation = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val locationPriority = if (hasFineLocation) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }
        val request = CurrentLocationRequest.Builder()
            .setPriority(locationPriority)
            .setMaxUpdateAgeMillis(10_000L)
            .setDurationMillis(20_000L)
            .build()
        val token = CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(request, token.token)
            .addOnSuccessListener { location ->
                if (location == null) {
                    locating = false
                    locationMessage = "تعذّر تحديد الموقع الآن. تحقق من تشغيل خدمة الموقع وحاول مجدداً، أو اختر المدينة يدوياً."
                } else {
                    locationScope.launch {
                        val areaLabel = reverseGeocodeArea(context, location.latitude, location.longitude)
                        val nearest = nearestSudaneseCity(location.latitude, location.longitude).copy(
                            isDeviceLocation = true,
                            deviceAreaLabel = areaLabel
                        )
                        onDeviceLocation(nearest, location.latitude, location.longitude)
                        locationMessage = if (areaLabel != null) {
                            "تم تحديد المنطقة: $areaLabel. المواقيت محسوبة على إحداثياتك الفعلية."
                        } else {
                            "تم اعتماد إحداثياتك الفعلية، لكن تعذّر الحصول على اسم الحي أو المنطقة. تحقق من اتصال الإنترنت وحاول مجدداً."
                        }
                        locating = false
                    }
                }
            }
            .addOnFailureListener {
                locating = false
                locationMessage = "تعذّر الوصول إلى الموقع. تحقق من إعدادات الموقع أو اختر المدينة يدوياً."
            }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val allowed = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (allowed) fetchDeviceLocation()
        else {
            locating = false
            locationMessage = "لم يتم منح إذن الموقع. يمكنك اختيار المدينة يدوياً."
        }
    }

    var settingsCategory by remember { mutableStateOf("location") }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf(
                "location" to "الموقع",
                "adhan" to "الأذان",
                "alerts" to "التنبيهات",
                "appearance" to "المظهر"
            ).forEach { (key, label) ->
                val selected = settingsCategory == key
                Surface(
                    modifier = Modifier.weight(1f).height(42.dp).clickable { settingsCategory = key },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) Gold.copy(alpha = .22f) else if (dark) Color(0xFF12483B) else Color(0xFFFFF9EB),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = if (selected) 1f else .45f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(label, color = if (selected) Gold else foreground,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
        if (settingsCategory == "location") SectionCard("الموقع ومواقيت الصلاة", dark) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⌖", color = Gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(9.dp))
                Text(
                    if (city.isDeviceLocation) city.locationLabel else listOf(city.name, city.state).filter { it.isNotBlank() }.joinToString("، "),
                    color = foreground,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = {
                    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (fine || coarse) fetchDeviceLocation()
                    else locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                }, enabled = !locating) {
                    if (locating) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Text("⌖", color = Gold, fontSize = 18.sp)
                    Spacer(Modifier.width(6.dp))
                    Text("الموقع الحالي", color = Gold)
                }
                Spacer(Modifier.width(10.dp))
                OutlinedButton(onClick = { expanded = true }) {
                    Text("▦", color = Gold, fontSize = 18.sp)
                    Spacer(Modifier.width(6.dp))
                    Text("تحديد المدينة", color = Gold)
                }
            }
            if (locationMessage.isNotBlank()) Text(locationMessage, color = foreground.copy(alpha = .78f), fontSize = 12.sp)
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false; citySearch = "" },
                modifier = Modifier.heightIn(max = 460.dp)
            ) {
                OutlinedTextField(
                    value = citySearch,
                    onValueChange = { citySearch = it },
                    modifier = Modifier.padding(horizontal = 10.dp).widthIn(min = 240.dp, max = 320.dp),
                    singleLine = true,
                    label = { Text("ابحث عن مدينة") },
                    placeholder = { Text("اسم المدينة أو الولاية") }
                )
                val matchingCities = SudanCities.cities.filter {
                    it.name.contains(citySearch.trim(), ignoreCase = true) ||
                        it.state.contains(citySearch.trim(), ignoreCase = true)
                }
                if (matchingCities.isEmpty()) {
                    DropdownMenuItem(text = { Text("لا توجد مدينة مطابقة") }, onClick = {}, enabled = false)
                } else {
                    matchingCities.forEach { candidate ->
                        DropdownMenuItem(
                            text = { Text("${candidate.name} – ${candidate.state}") },
                            onClick = { onCity(candidate); expanded = false; citySearch = "" }
                        )
                    }
                }
            }
            Text("طريقة الحساب: رابطة العالم الإسلامي · المذهب: الشافعي", color = foreground.copy(alpha = .72f), fontSize = 12.sp)
        }
        if (settingsCategory == "adhan") SectionCard("الأذان", dark) {
            Text("أذان صوتي", color = foreground, fontWeight = FontWeight.Bold)
            Text(if (selectedAudioUri == null) "الصوت الافتراضي" else "ملف صوت مخصص", color = foreground.copy(alpha = .72f), fontSize = 12.sp)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val player = audioPlayer
                        if (player != null) {
                            runCatching {
                                if (audioIsPlaying) {
                                    player.pause()
                                    audioPositionMs = player.currentPosition
                                    audioIsPlaying = false
                                } else {
                                    if (audioPositionMs >= audioDurationMs && audioDurationMs > 0) player.seekTo(0)
                                    player.start()
                                    audioIsPlaying = true
                                }
                            }.onFailure { audioMessage = "تعذّر تشغيل الصوت." }
                        }
                    },
                    enabled = audioPlayer != null
                ) {
                    Text(if (audioIsPlaying) "إيقاف" else "تشغيل", color = Gold)
                }
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = { audioPicker.launch(arrayOf("audio/*")) }
                ) {
                    Text("اختيار ملف صوتي", color = Gold)
                }
            }
            OutlinedButton(
                onClick = {
                    if (audioIsPlaying) {
                        runCatching { audioPlayer?.pause() }
                        audioIsPlaying = false
                    }
                    PrayerAlerts.clearAdhanAudioUri(context)
                    selectedAudioUri = null
                    audioPositionMs = 0
                    audioMessage = "تمت استعادة صوت الأذان الافتراضي."
                },
                modifier = Modifier.align(Alignment.Start)
            ) { Text("استعادة الصوت الافتراضي", color = Gold) }
            Slider(
                value = audioPositionMs.toFloat().coerceIn(0f, audioDurationMs.coerceAtLeast(1).toFloat()),
                onValueChange = { audioPositionMs = it.toInt() },
                onValueChangeFinished = {
                    runCatching { audioPlayer?.seekTo(audioPositionMs) }
                },
                valueRange = 0f..audioDurationMs.coerceAtLeast(1).toFloat(),
                enabled = audioPlayer != null && audioDurationMs > 0
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(audioTimeLabel(audioPositionMs), color = foreground.copy(alpha = .78f), fontSize = 12.sp)
                Text(audioTimeLabel(audioDurationMs), color = foreground.copy(alpha = .78f), fontSize = 12.sp)
            }
            if (audioMessage.isNotBlank()) Text(audioMessage, color = foreground.copy(alpha = .78f), fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = foreground.copy(alpha = .12f))
            Spacer(Modifier.height(14.dp))
            Text("أذان مرئي", color = foreground, fontWeight = FontWeight.Bold)
            Text(
                if (selectedScreenMediaType == "video") {
                    "سيُعرض الفيديو بملء الشاشة مع صوته الأصلي، ولن يعمل صوت أذان منفصل معه."
                } else {
                    "عند اختيار الفيديو سيُعرض مشهد ثبات الافتراضي المتحرك مع صوت الأذان الافتراضي. ويمكنك اختيار فيديو من جهازك بصوته المدمج."
                },
                color = foreground.copy(alpha = .72f), fontSize = 12.sp
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = { screenMediaPicker.launch(arrayOf("video/*")) }) {
                    Text("اختيار فيديو", color = Gold)
                }
                OutlinedButton(onClick = { showMediaPreview = true }) {
                    Text("اضغط للمشاهدة", color = Gold)
                }
            }
            if (selectedScreenMediaUri != null) {
                OutlinedButton(onClick = {
                    PrayerAlerts.clearAdhanScreenMedia(context)
                    selectedScreenMediaUri = null
                    selectedScreenMediaType = null
                    screenMediaMessage = "تمت استعادة شاشة الأذان الافتراضية."
                }) { Text("استعادة الشاشة الافتراضية", color = Gold) }
            }
            if (screenMediaMessage.isNotBlank()) Text(screenMediaMessage, color = foreground.copy(alpha = .78f), fontSize = 12.sp)
        }
        if (settingsCategory == "alerts") SectionCard("التنبيهات", dark) {
Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("الإشعار الدائم والعد التنازلي", color = foreground)
                    Text("يعرض الصلاة القادمة والوقت المتبقي، ويُفتح التطبيق عند الضغط عليه.", color = foreground.copy(alpha = .72f), fontSize = 12.sp)
                }
                Switch(checked = statusNotificationsEnabled, onCheckedChange = onStatusNotifications)
            }
            HorizontalDivider(color = foreground.copy(alpha = .12f))
            Spacer(Modifier.height(8.dp))
            Text("تنبيه الأذان لكل صلاة", color = foreground, fontWeight = FontWeight.Bold)
            Text(
                "الوضع الافتراضي أذان صوتي. ويمكنك اختيار أذان مرئي أو صامت لكل صلاة على حدة.",
                color = foreground.copy(alpha = .72f), fontSize = 12.sp
            )
            prayerScreenOptions.forEach { (prayerName, prayerLabel) ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(prayerLabel, color = foreground)
                    Box {
                        OutlinedButton(onClick = { expandedPrayerMode = prayerName }) {
                            Text(
                                availablePrayerModes.first { it.first == (prayerModes[prayerName] ?: PrayerAlerts.PrayerAlertMode.SOUND) }.second,
                                color = Gold
                            )
                        }
                        DropdownMenu(
                            expanded = expandedPrayerMode == prayerName,
                            onDismissRequest = { expandedPrayerMode = null }
                        ) {
                            availablePrayerModes.forEach { (mode, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        expandedPrayerMode = null
                                        if (mode != PrayerAlerts.PrayerAlertMode.OFF &&
                                            Build.VERSION.SDK_INT >= 33 &&
                                            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                        ) {
                                            pendingPrayerSelection = prayerName to mode
                                            screenNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            updatePrayerMode(prayerName, mode)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
            if (screenPermissionMessage.isNotBlank()) {
                Text(screenPermissionMessage, color = foreground.copy(alpha = .8f), fontSize = 12.sp)
            }
            if (Build.VERSION.SDK_INT >= 34) {
                OutlinedButton(onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT)
                                .setData(Uri.parse("package:${context.packageName}"))
                        )
                    }.onFailure {
                        screenPermissionMessage = "افتح إعدادات التطبيق ثم الوصول الخاص وفعّل الإشعارات بملء الشاشة إن كان الخيار متاحاً."
                    }
                }) {
                    Text("إعداد إذن شاشة القفل", color = Gold)
                }
            }
            if (Build.VERSION.SDK_INT >= 31) {
                Text(
                    if (exactAlarmAllowed) "دقة التنبيهات: مسموح بالتنبيهات الدقيقة."
                    else "دقة التنبيهات: قد يصل التنبيه متأخراً، وقد يمنع Android تشغيل ملف الأذان من الخلفية. اسمح بالتنبيهات الدقيقة لتمكين تشغيله في موعده.",
                    color = foreground.copy(alpha = .78f), fontSize = 12.sp
                )
                if (!exactAlarmAllowed) {
                    OutlinedButton(onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                    .setData(Uri.parse("package:${context.packageName}"))
                            )
                        }.onFailure {
                            screenPermissionMessage = "افتح إعدادات التطبيق ثم المنبهات والتذكيرات واسمح بالتنبيهات الدقيقة."
                        }
                    }) {
                        Text("السماح بالتنبيهات الدقيقة", color = Gold)
                    }
                }
            }
            HorizontalDivider(color = foreground.copy(alpha = .12f))
            Spacer(Modifier.height(8.dp))
            Text("أذونات النظام", color = foreground, fontWeight = FontWeight.Bold)
            if (Build.VERSION.SDK_INT >= 31 &&
                (PrayerAlerts.isAnyPrayerAdhanEnabled(context) || statusNotificationsEnabled)
            ) {
                val alarmManager = context.getSystemService(AlarmManager::class.java)
                if (!alarmManager.canScheduleExactAlarms()) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = {
                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                    }) { Text("السماح بالتنبيهات الدقيقة", color = Gold) }
                    Text("بدون هذا الإذن قد يتأخر صوت الأذان بسبب قيود توفير الطاقة.", color = foreground.copy(alpha = .7f), fontSize = 12.sp)
                }
            }
        }
        if (showMediaPreview) {
            Dialog(onDismissRequest = { showMediaPreview = false }) {
                Surface(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(.88f),
                    shape = RoundedCornerShape(22.dp),
                    color = if (dark) Deep else Color(0xFFF0E7D3)
                ) {
                    Box(Modifier.fillMaxSize()) {
                        AdhanScreen(city, dark, foreground, playAudioOnVideoFailure = false) { showMediaPreview = false }
                    }
                }
            }
        }
        if (settingsCategory == "appearance") SectionCard("المظهر والخط", dark) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("الوضع الداكن", color = foreground)
                Switch(checked = dark, onCheckedChange = onDark)
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("نوع الخط", color = foreground)
                OutlinedButton(onClick = {
                    pendingFontName = selectedFontName
                    showFontConfirmation = true
                }) {
                    Text(fontLabelFor(selectedFontName), color = Gold)
                }
            }
            Text(
                "اختر بين خط الكوفي وخط النسخ، ثم أكد اختيارك لتطبيقه.",
                color = foreground.copy(alpha = .72f), fontSize = 12.sp
            )
            Text("حجم الخط", color = foreground, fontWeight = FontWeight.SemiBold)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("أصغر", color = foreground.copy(alpha = .75f), fontSize = 12.sp)
                Text("${(fontScale * 100).toInt()}%", color = Gold, fontWeight = FontWeight.Bold)
                Text("أكبر", color = foreground.copy(alpha = .75f), fontSize = 12.sp)
            }
            Slider(
                value = fontScale,
                onValueChange = onFontScale,
                valueRange = 0.8f..1.4f,
                steps = 11,
                modifier = Modifier.fillMaxWidth()
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (dark) Color.White.copy(alpha = .07f) else Ink.copy(alpha = .06f)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("معاينة الخط والحجم", color = foreground.copy(alpha = .65f), fontSize = 12.sp)
                    Text("الصلاة القادمة", color = foreground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("مواقيت الصلاة • اللهم بارك لنا", color = foreground, fontSize = 16.sp)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onFontScale(1.0f) }) {
                    Text("إعادة للحجم الافتراضي")
                }
            }
            if (showFontConfirmation) {
                AlertDialog(
                    onDismissRequest = { showFontConfirmation = false },
                    title = { Text("اختيار الخط", fontWeight = FontWeight.Bold) },
                    text = {
                        Column {
                            Text("حدد الخط الذي ترغب في استخدامه:")
                            Spacer(Modifier.height(8.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { pendingFontName = "kufi" },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 2.dp)
                                ) {
                                    Text(if (pendingFontName == "kufi") "✓ الكوفي" else "الكوفي", fontFamily = Kufi)
                                }
                                TextButton(
                                    onClick = { pendingFontName = "amiri" },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 2.dp)
                                ) {
                                    Text(if (pendingFontName == "amiri") "✓ أميري" else "أميري", fontFamily = Amiri)
                                }
                                TextButton(
                                    onClick = { pendingFontName = "katibeh" },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 2.dp)
                                ) {
                                    Text(if (pendingFontName == "katibeh") "✓ كتيبة" else "كتيبة", fontFamily = Katibeh)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "ثبات • الصلاة القادمة • اللهم بارك لنا",
                                fontFamily = fontFamilyFor(pendingFontName),
                                fontSize = 18.sp,
                                color = foreground
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            onFontSelected(pendingFontName)
                            showFontConfirmation = false
                        }) { Text("تأكيد الاختيار") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showFontConfirmation = false }) {
                            Text("إلغاء")
                        }
                    }
                )
            }
        }
    }
}
