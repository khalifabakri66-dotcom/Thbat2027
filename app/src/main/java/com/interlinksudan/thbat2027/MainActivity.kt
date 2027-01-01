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
import com.interlinksudan.thbat2027.domain.islamic.nextIslamicOccasion
import com.interlinksudan.thbat2027.ui.screens.zakat.ZakatCalculatorScreen
import com.interlinksudan.thbat2027.ui.screens.settings.SettingsScreen
import com.interlinksudan.thbat2027.ui.screens.adhan.AdhanScreen
import com.interlinksudan.thbat2027.ui.home.MoonPhaseCard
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
    val defaultHomeCardOrder = listOf("prayer", "prayer_times", "occasion", "moon", "weather", "friday", "birthday", "quran", "duas", "adhkar", "asma_allah", "ruqyah", "prophets_stories", "seerah", "islamic_wallpapers", "qibla", "zakat")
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
        val prayerCardMuted = if (dark) cream else ink.copy(alpha = .72f)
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
                "quran", "duas", "adhkar", "asma_allah", "ruqyah", "prophets_stories", "seerah", "islamic_wallpapers", "qibla", "zakat" -> {
                    val sectionDescription = when (cardKey) {
                        "quran" -> "قسم القرآن الكريم"
                        "duas" -> "قسم الأدعية"
                        "adhkar" -> "قسم الأذكار"
                        "asma_allah" -> "قسم أسماء الله الحسنى"
                        "prophets_stories" -> "قصص الأنبياء"
                        "seerah" -> "السيرة النبوية"
                        "islamic_wallpapers" -> "خلفيات إسلامية"
                        "qibla" -> "اتجاه القبلة"
                        "zakat" -> "حاسبة الزكاة"
                        else -> "قسم الرقية الشرعية"
                    }
                    Column(
                        Modifier.fillMaxWidth().background(
                            if (dark) Color(0xFF103D32) else Color(0xFFFFFCF5),
                            RoundedCornerShape(22.dp)
                        ).padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(sectionDescription, color = if (dark) gold else Color(0xFF80632E),
                            fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text(
                            when (cardKey) {
                                "quran" -> "القراءة والتلاوة والاستماع إلى القرآن الكريم."
                                "duas" -> "الأدعية المأثورة والأدعية المصنفة حسب المناسبات."
                                "adhkar" -> "أذكار الصباح والمساء وأذكار اليوم والليلة."
                                "asma_allah" -> "أسماء الله الحسنى مع معانيها وشرحها."
                                "prophets_stories" -> "قصص الأنبياء وما فيها من العبر والدروس المستفادة."
                                "seerah" -> "محطات من سيرة النبي محمد ﷺ وأحداث حياته الشريفة."
                                "islamic_wallpapers" -> "خلفيات إسلامية قابلة للمعاينة والاختيار والحفظ."
                                "qibla" -> "تحديد اتجاه القبلة نحو الكعبة المشرفة."
                                "zakat" -> "احسب زكاة المال بنسبة 2.5%."
                                else -> "آيات الرقية الشرعية والأدعية الواردة فيها."
                            },
                            color = if (dark) cream else ink, fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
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
                sectionKeys.chunked(4).forEach { rowKeys ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        rowKeys.forEach { key ->
                            val title = when (key) {
                                "prayer_times" -> "مواقيت الصلاة"
                                "occasion" -> "المناسبة القادمة"
                                "moon" -> "القمر اليوم"
                                "weather" -> "الطقس"
                                "friday" -> "الجمعة القادمة"
                                "birthday" -> "عيد ميلادي"
                                "quran" -> "القرآن الكريم"
                                "duas" -> "الأدعية"
                                "adhkar" -> "الأذكار"
                                "asma_allah" -> "أسماء الله الحسنى"
                                "ruqyah" -> "الرقية الشرعية"
                                "prophets_stories" -> "قصص الأنبياء"
                                "seerah" -> "السيرة النبوية"
                                "islamic_wallpapers" -> "خلفيات إسلامية"
                                "qibla" -> "القبلة"
                                "zakat" -> "حاسبة الزكاة"
                                else -> "الإعدادات"
                            }
                            Column(
                                Modifier.weight(1f).height(86.dp).clickable {
                                    if (key == "settings_entry") onSettings() else selectedHomeCard = key
                                }.padding(horizontal = 2.dp, vertical = 3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                HomeSectionIcon(key = key, dark = dark)
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    title,
                                    color = if (dark) Color(0xFFE7D19A) else Color(0xFF263E34),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                        repeat(4 - rowKeys.size) { Spacer(Modifier.weight(1f)) }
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
                "quran" -> "القرآن الكريم"
                "duas" -> "الأدعية"
                "adhkar" -> "الأذكار"
                "asma_allah" -> "أسماء الله الحسنى"
                "ruqyah" -> "الرقية الشرعية"
                "zakat" -> "حاسبة الزكاة"
                else -> ""
            }
            val sectionSubtitle = when (selectedHomeCard) {
                "prayer_times" -> "جدول صلوات اليوم وإمكانية تعديل أوقاتها"
                "occasion" -> "تابع موعد المناسبة الإسلامية القادمة"
                "moon" -> "طور القمر ونسبة الإضاءة الحالية"
                "weather" -> "أحوال الطقس في ${city.locationLabel}"
                "friday" -> "الوقت المتبقي حتى دخول يوم الجمعة"
                "birthday" -> "تاريخ الميلاد والعمر والموعد القادم"
                "quran" -> "اقرأ واستمع إلى آيات القرآن الكريم"
                "duas" -> "مجموعة من الأدعية المأثورة والمختارة"
                "adhkar" -> "أذكار الصباح والمساء وأذكار اليوم والليلة"
                "asma_allah" -> "تعرّف على أسماء الله الحسنى ومعانيها"
                "ruqyah" -> "آيات قرآنية وأدعية ثابتة للرقية الشرعية"
                "zakat" -> "احسب زكاة المال والأصول الخاضعة للزكاة"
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
                        if (selectedHomeCard == "zakat") ZakatCalculatorScreen(dark = dark) else renderHomeCard(selectedHomeCard!!)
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
    val defaultHomeCardOrder = listOf("prayer", "prayer_times", "occasion", "moon", "weather", "friday", "birthday", "quran", "duas", "adhkar", "asma_allah", "ruqyah", "prophets_stories", "seerah", "islamic_wallpapers", "qibla", "zakat")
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
        val prayerCardMuted = if (dark) cream else ink.copy(alpha = .72f)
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
                "quran", "duas", "adhkar", "asma_allah", "ruqyah", "prophets_stories", "seerah", "islamic_wallpapers", "qibla", "zakat" -> {
                    val sectionDescription = when (cardKey) {
                        "quran" -> "قسم القرآن الكريم"
                        "duas" -> "قسم الأدعية"
                        "adhkar" -> "قسم الأذكار"
                        "asma_allah" -> "قسم أسماء الله الحسنى"
                        "prophets_stories" -> "قصص الأنبياء"
                        "seerah" -> "السيرة النبوية"
                        "islamic_wallpapers" -> "خلفيات إسلامية"
                        "qibla" -> "اتجاه القبلة"
                        "zakat" -> "حاسبة الزكاة"
                        else -> "قسم الرقية الشرعية"
                    }
                    Column(
                        Modifier.fillMaxWidth().background(
                            if (dark) Color(0xFF103D32) else Color(0xFFFFFCF5),
                            RoundedCornerShape(22.dp)
                        ).padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(sectionDescription, color = if (dark) gold else Color(0xFF80632E),
                            fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text(
                            when (cardKey) {
                                "quran" -> "القراءة والتلاوة والاستماع إلى القرآن الكريم."
                                "duas" -> "الأدعية المأثورة والأدعية المصنفة حسب المناسبات."
                                "adhkar" -> "أذكار الصباح والمساء وأذكار اليوم والليلة."
                                "asma_allah" -> "أسماء الله الحسنى مع معانيها وشرحها."
                                "prophets_stories" -> "قصص الأنبياء وما فيها من العبر والدروس المستفادة."
                                "seerah" -> "محطات من سيرة النبي محمد ﷺ وأحداث حياته الشريفة."
                                "islamic_wallpapers" -> "خلفيات إسلامية قابلة للمعاينة والاختيار والحفظ."
                                "qibla" -> "تحديد اتجاه القبلة نحو الكعبة المشرفة."
                                "zakat" -> "احسب زكاة المال بنسبة 2.5%."
                                else -> "آيات الرقية الشرعية والأدعية الواردة فيها."
                            },
                            color = if (dark) cream else ink, fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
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
                sectionKeys.chunked(4).forEach { rowKeys ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        rowKeys.forEach { key ->
                            val title = when (key) {
                                "prayer_times" -> "مواقيت الصلاة"
                                "occasion" -> "المناسبة القادمة"
                                "moon" -> "القمر اليوم"
                                "weather" -> "الطقس"
                                "friday" -> "الجمعة القادمة"
                                "birthday" -> "عيد ميلادي"
                                "quran" -> "القرآن الكريم"
                                "duas" -> "الأدعية"
                                "adhkar" -> "الأذكار"
                                "asma_allah" -> "أسماء الله الحسنى"
                                "ruqyah" -> "الرقية الشرعية"
                                "prophets_stories" -> "قصص الأنبياء"
                                "seerah" -> "السيرة النبوية"
                                "islamic_wallpapers" -> "خلفيات إسلامية"
                                "qibla" -> "القبلة"
                                "zakat" -> "حاسبة الزكاة"
                                else -> "الإعدادات"
                            }
                            Column(
                                Modifier.weight(1f).height(86.dp).clickable {
                                    if (key == "settings_entry") onSettings() else selectedHomeCard = key
                                }.padding(horizontal = 2.dp, vertical = 3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                HomeSectionIcon(key = key, dark = dark)
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    title,
                                    color = if (dark) Color(0xFFE7D19A) else Color(0xFF263E34),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                        repeat(4 - rowKeys.size) { Spacer(Modifier.weight(1f)) }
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
                "quran" -> "القرآن الكريم"
                "duas" -> "الأدعية"
                "adhkar" -> "الأذكار"
                "asma_allah" -> "أسماء الله الحسنى"
                "ruqyah" -> "الرقية الشرعية"
                "zakat" -> "حاسبة الزكاة"
                else -> ""
            }
            val sectionSubtitle = when (selectedHomeCard) {
                "prayer_times" -> "جدول صلوات اليوم وإمكانية تعديل أوقاتها"
                "occasion" -> "تابع موعد المناسبة الإسلامية القادمة"
                "moon" -> "طور القمر ونسبة الإضاءة الحالية"
                "weather" -> "أحوال الطقس في ${city.locationLabel}"
                "friday" -> "الوقت المتبقي حتى دخول يوم الجمعة"
                "birthday" -> "تاريخ الميلاد والعمر والموعد القادم"
                "quran" -> "اقرأ واستمع إلى آيات القرآن الكريم"
                "duas" -> "مجموعة من الأدعية المأثورة والمختارة"
                "adhkar" -> "أذكار الصباح والمساء وأذكار اليوم والليلة"
                "asma_allah" -> "تعرّف على أسماء الله الحسنى ومعانيها"
                "ruqyah" -> "آيات قرآنية وأدعية ثابتة للرقية الشرعية"
                "zakat" -> "احسب زكاة المال والأصول الخاضعة للزكاة"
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
                        if (selectedHomeCard == "zakat") ZakatCalculatorScreen(dark = dark) else renderHomeCard(selectedHomeCard!!)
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


