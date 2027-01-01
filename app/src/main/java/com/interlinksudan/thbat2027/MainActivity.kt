package com.interlinksudan.thbat2027

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.provider.Settings
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.data.SudanCities
import com.interlinksudan.thbat2027.prayer.PrayerCalculator
import com.interlinksudan.thbat2027.notifications.PrayerAlerts
import com.batoulapps.adhan.Prayer
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.TextStyle as DateTextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

private val Emerald = Color(0xFF0B3B32)
private val Deep = Color(0xFF072720)
private val Gold = Color(0xFFC6A45A)
private val Ivory = Color(0xFFF5F0E4)
private val Ink = Color(0xFF173B32)
private val Khartoum = ZoneId.of("Africa/Khartoum")
private val Kufi = FontFamily(Font(R.font.noto_kufi_arabic, FontWeight.Normal))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent { ThbatApp() }
    }

    override fun onResume() {
        super.onResume()
        if (PrayerAlerts.isEnabled(this)) {
            PrayerAlerts.enable(this, PrayerAlerts.selectedCity(this))
        }
    }
}

@Composable
private fun ThbatApp() {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("thbat_preferences", 0) }
    var city by remember { mutableStateOf(PrayerAlerts.selectedCity(context)) }
    var showSettings by remember { mutableStateOf(false) }
    var dark by remember { mutableStateOf(preferences.getBoolean("dark_mode", true)) }
    var alertsEnabled by remember { mutableStateOf(PrayerAlerts.isEnabled(context)) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            alertsEnabled = true
            PrayerAlerts.enable(context, city)
        } else {
            alertsEnabled = false
            PrayerAlerts.disable(context)
        }
    }
    LaunchedEffect(city, alertsEnabled) {
        PrayerAlerts.saveCity(context, city)
        if (alertsEnabled) PrayerAlerts.enable(context, city)
    }
    val background = if (dark) Deep else Ivory
    val foreground = if (dark) Ivory else Ink

    MaterialTheme(
        colorScheme = if (dark) darkColorScheme(primary = Gold, background = Deep, surface = Emerald)
        else lightColorScheme(primary = Emerald, background = Ivory, surface = Color.White)
    ) {
        ProvideTextStyle(value = TextStyle(fontFamily = Kufi)) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(Modifier.fillMaxSize().background(background)) {
                Box(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (showSettings) "الإعدادات" else "ثبات",
                        color = foreground, fontSize = 25.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    TextButton(
                        onClick = { showSettings = !showSettings },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Text(if (showSettings) "الرئيسية" else "الإعدادات", color = Gold)
                    }
                }
                if (showSettings) SettingsScreen(
                    city = city,
                    onCity = { city = it },
                    dark = dark,
                    onDark = { value -> dark = value; preferences.edit().putBoolean("dark_mode", value).apply() },
                    foreground = foreground,
                    alertsEnabled = alertsEnabled,
                    onAlerts = { enabled ->
                        if (enabled) {
                            if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                alertsEnabled = true
                                PrayerAlerts.enable(context, city)
                            }
                        } else {
                            alertsEnabled = false
                            PrayerAlerts.disable(context)
                        }
                    }
                ) else HomeScreen(city, dark, foreground)
            }
        }
        }
    }
}

@Composable
private fun HomeScreen(city: City, dark: Boolean, foreground: Color) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val schedule = remember(city, now / 60_000L) { PrayerCalculator.calculate(city) }
    val today = LocalDate.now(Khartoum)
    val maghribMillis = schedule.moments.first { it.prayer == Prayer.MAGHRIB }.time.time
    val shariaDate = if (now >= maghribMillis) today.plusDays(1) else today
    val shariaHijri = HijrahDate.from(shariaDate)
    val arabicDateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ar")).withDecimalStyle(DecimalStyle.STANDARD)
    val shariaDayName = shariaDate.dayOfWeek.getDisplayName(DateTextStyle.FULL, Locale.forLanguageTag("ar"))
    val remaining = (schedule.next.time.time - now).coerceAtLeast(0L)
    val hours = remaining / 3_600_000L
    val minutes = (remaining / 60_000L) % 60L
    val seconds = (remaining / 1000L) % 60L

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("اليوم الشرعي", color = Gold, fontSize = 11.sp)
                Text(shariaDayName, color = foreground, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("التاريخ الهجري", color = Gold, fontSize = 11.sp)
                Text(arabicDateFormat.format(shariaHijri) + " هـ", color = foreground, fontSize = 14.sp)
            }
        }
        Box(
            Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(Emerald, Deep)), RoundedCornerShape(26.dp))
                .drawBehind {
                    val ornament = Path().apply {
                        moveTo(size.width * .68f, 0f)
                        cubicTo(size.width * .92f, size.height * .15f, size.width * .78f, size.height * .7f, size.width, size.height * .85f)
                    }
                    drawPath(ornament, Gold.copy(alpha = .15f), style = Stroke(1.5.dp.toPx()))
                    drawCircle(Gold.copy(alpha = .08f), size.minDimension * .32f, Offset(size.width * .88f, size.height * .25f), style = Stroke(1.dp.toPx()))
                }.padding(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("الصلاة القادمة", color = Gold, fontSize = 14.sp)
                Spacer(Modifier.height(7.dp))
                Text(schedule.next.name, color = Ivory, fontSize = 31.sp, fontWeight = FontWeight.Bold)
                Text(
                    PrayerCalculator.formatTime(schedule.next.time),
                    color = Ivory.copy(alpha = .86f), fontSize = 16.sp,
                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds),
                    color = Gold, fontSize = 30.sp, fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.headlineMedium.copy(textDirection = TextDirection.Ltr)
                )
                Text("الوقت المتبقي", color = Ivory.copy(alpha = .72f), fontSize = 12.sp)
                Spacer(Modifier.height(13.dp))
                Text("${city.name}، ${city.state}", color = Ivory.copy(alpha = .85f), fontSize = 13.sp)
            }
        }

        SectionCard("مواقيت الصلاة", dark) {
            schedule.moments.forEachIndexed { index, item ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.name, color = foreground, fontSize = 15.sp)
                    Text(
                        PrayerCalculator.formatTime(item.time),
                        color = if (item.prayer == schedule.next.prayer) Gold else foreground,
                        fontSize = 15.sp, fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr)
                    )
                }
                if (index != schedule.moments.lastIndex) HorizontalDivider(color = Gold.copy(alpha = .15f))
            }
        }

        SectionCard("المناسبة الإسلامية القادمة", dark) {
            val occasion = remember(today) { nextIslamicOccasion(today) }
            val occasionHijri = HijrahDate.from(occasion.second)
            Text(occasion.first, color = foreground, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("الميلادي: " + arabicDateFormat.format(occasion.second), color = Gold, fontSize = 14.sp)
            Text("الهجري: " + arabicDateFormat.format(occasionHijri) + " هـ", color = foreground, fontSize = 14.sp)
            Text("متبقي ${ChronoUnit.DAYS.between(today, occasion.second)} يوم", color = foreground, fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Text("الموعد تقديري وقد يختلف بحسب رؤية الهلال.", color = foreground.copy(alpha = .72f), fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))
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
            .background(if (dark) Emerald.copy(alpha = .84f) else Color.White, RoundedCornerShape(22.dp))
            .padding(17.dp)
    ) {
        Text(title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun SettingsScreen(
    city: City,
    onCity: (City) -> Unit,
    dark: Boolean,
    onDark: (Boolean) -> Unit,
    foreground: Color,
    alertsEnabled: Boolean,
    onAlerts: (Boolean) -> Unit
 ) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionCard("الموقع ومواقيت الصلاة", dark) {
            Text("المدينة الحالية: ${city.name} – ${city.state}", color = foreground)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { expanded = true }) { Text("اختيار المدينة", color = Gold) }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 420.dp)
            ) {
                SudanCities.cities.forEach { candidate ->
                    DropdownMenuItem(
                        text = { Text("${candidate.name} – ${candidate.state}") },
                        onClick = { onCity(candidate); expanded = false }
                    )
                }
            }
            Text("طريقة الحساب: رابطة العالم الإسلامي · المذهب: الشافعي", color = foreground.copy(alpha = .72f), fontSize = 12.sp)
        }
        SectionCard("الأذان والتنبيهات", dark) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("الإشعار الدائم والعد التنازلي", color = foreground)
                    Text("يُحدَّث شريط التقدم دورياً، ويُفتح التطبيق عند الضغط على الإشعار.", color = foreground.copy(alpha = .72f), fontSize = 12.sp)
                }
                Switch(checked = alertsEnabled, onCheckedChange = onAlerts)
            }
            Spacer(Modifier.height(8.dp))
            Text("تنبيه الأذان الصوتي يعمل عند حلول الصلاة بعد تفعيل الإشعارات والسماح بالتنبيهات.", color = foreground.copy(alpha = .78f), fontSize = 12.sp)
            if (Build.VERSION.SDK_INT >= 31) {
                val alarmManager = context.getSystemService(AlarmManager::class.java)
                if (!alarmManager.canScheduleExactAlarms()) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(onClick = {
                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                    }) { Text("السماح بالتنبيهات الدقيقة", color = Gold) }
                    Text("بدون هذا الإذن قد يتأخر الأذان بسبب قيود توفير الطاقة.", color = foreground.copy(alpha = .7f), fontSize = 11.sp)
                }
            }
        }
        SectionCard("المظهر والخط", dark) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("الوضع الداكن", color = foreground)
                Switch(checked = dark, onCheckedChange = onDark)
            }
            Text("الخط الافتراضي: كوفي.", color = foreground.copy(alpha = .72f), fontSize = 12.sp)
        }
    }
}
