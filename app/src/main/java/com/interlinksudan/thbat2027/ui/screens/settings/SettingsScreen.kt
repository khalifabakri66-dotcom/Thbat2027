package com.interlinksudan.thbat2027.ui.screens.settings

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
import com.interlinksudan.thbat2027.ui.theme.fontFamilyFor
import com.interlinksudan.thbat2027.ui.theme.fontLabelFor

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


internal fun SettingsScreen(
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
