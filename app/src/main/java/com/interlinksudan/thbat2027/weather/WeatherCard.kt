package com.interlinksudan.thbat2027.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interlinksudan.thbat2027.data.City
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val WeatherGold = Color(0xFFD9B968)
private val WeatherCream = Color(0xFFFFF8E8)

@Composable
fun WeatherCard(city: City, dark: Boolean, nowMillis: Long) {
    val context = LocalContext.current
    var snapshot by remember(city.latitude, city.longitude) { mutableStateOf<WeatherSnapshot?>(null) }
    var loading by remember(city.latitude, city.longitude) { mutableStateOf(true) }
    var failed by remember(city.latitude, city.longitude) { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var isForeground by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> isForeground = true
                Lifecycle.Event.ON_STOP, Lifecycle.Event.ON_PAUSE -> isForeground = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(city.latitude, city.longitude, isForeground) {
        if (!isForeground) return@LaunchedEffect
        loading = true
        failed = false
        while (true) {
            val result = runCatching { WeatherRepository.load(context, city) }.getOrNull()
            if (result != null) {
                snapshot = result
                failed = false
            } else if (snapshot == null) {
                failed = true
            }
            loading = false
            delay(30 * 60 * 1000L)
        }
    }

    val background = if (dark) {
        Brush.linearGradient(listOf(Color(0xFF14513F), Color(0xFF082B23)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFFFF8E8), Color(0xFFEDE2C8)))
    }
    val foreground = if (dark) WeatherCream else Color(0xFF173B32)
    val gold = if (dark) WeatherGold else Color(0xFF98732F)

    Column(
        Modifier.fillMaxWidth()
            .background(background, RoundedCornerShape(20.dp))
            .drawBehind {
                drawRoundRect(
                    if (dark) WeatherGold.copy(alpha = .82f) else Color(0xFFB99A5A),
                    style = Stroke(.9.dp.toPx()),
                    cornerRadius = CornerRadius(20.dp.toPx())
                )
            }
            .padding(horizontal = 13.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "الطقس اليوم",
            Modifier.fillMaxWidth(),
            color = gold,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        HorizontalDivider(color = gold.copy(alpha = .3f), thickness = .7.dp)

        val current = snapshot
        if (current == null) {
            Row(
                Modifier.fillMaxWidth().height(66.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(19.dp),
                        color = gold,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(9.dp))
                    Text("جارٍ جمع بيانات النماذج الجوية…", color = foreground, fontSize = 11.sp)
                } else {
                    Text(
                        if (failed) "تعذّر جلب بيانات الطقس حالياً" else "لا تتوفر بيانات طقس كافية",
                        color = foreground.copy(alpha = .82f),
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            val description = weatherDescription(current.weatherCode, current.dustUgM3)
            val icon = weatherGlyph(current.weatherCode, current.dustUgM3)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(Modifier.fillMaxWidth().heightIn(min = 72.dp)) {
                    Column(
                        modifier = Modifier.align(Alignment.CenterStart),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text("درجة الحرارة", color = foreground.copy(alpha = .68f), fontSize = 9.sp)
                        Text(
                            "${current.temperatureC.toInt()}°م",
                            color = foreground,
                            fontSize = 29.sp,
                            fontWeight = FontWeight.Bold,
                            style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Ltr)
                        )
                        current.apparentC?.let {
                            Text("المحسوسة ${it.toInt()}°م", color = foreground.copy(alpha = .72f), fontSize = 9.sp,
                                style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl))
                        }
                    }
                    Column(
                        modifier = Modifier.align(Alignment.Center).widthIn(max = 165.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("الحالة الجوية", color = gold, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(icon, color = gold, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                description,
                                color = foreground,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            val agreement = when {
                current.modelCount < 3 -> "عدد النماذج المتاحة قليل"
                current.temperatureSpreadC <= 1.5 -> "اتفاق النماذج جيد"
                current.temperatureSpreadC <= 3.0 -> "اتفاق النماذج متوسط"
                else -> "اختلاف ملحوظ بين النماذج"
            }
            Text(
                "$agreement • ${current.modelCount} من ${current.modelTotal} مجموعة نمذجة",
                Modifier.fillMaxWidth(),
                color = foreground.copy(alpha = .76f),
                fontSize = 9.sp,
                textAlign = TextAlign.Center
            )
            Text(
                "درجة الحرارة تقدير النماذج وليست قراءة محطة رصد مباشرة",
                Modifier.fillMaxWidth(),
                color = foreground.copy(alpha = .58f),
                fontSize = 8.sp,
                textAlign = TextAlign.Center
            )
            Text(
                "النماذج: " + current.sourceNames.joinToString(" • ") +
                    if (current.dustUgM3 != null || current.pm10UgM3 != null || current.events.any { it.key == "dust" }) " • الغبار: CAMS Global" else "",
                Modifier.fillMaxWidth(),
                color = foreground.copy(alpha = .58f),
                fontSize = 7.sp,
                textAlign = TextAlign.Center,
                maxLines = 4,
                style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl)
            )
            Text(
                "مصدر بيانات النماذج: Open-Meteo",
                Modifier.fillMaxWidth().clickable {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://open-meteo.com/")))
                    }
                },
                color = foreground.copy(alpha = .68f),
                fontSize = 8.sp,
                textAlign = TextAlign.Center
            )
            if (current.dustUgM3 != null || current.pm10UgM3 != null) {
                val dustText = current.dustUgM3?.let { "الغبار المتوقع ${it.toInt()} µg/m³" }
                    ?: "PM10: ${current.pm10UgM3?.toInt()} µg/m³"
                Text(
                    dustText,
                    Modifier.fillMaxWidth(),
                    color = foreground.copy(alpha = .72f),
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center
                )
            }

            val visibleEvents = current.events.filter { it.endMillis >= nowMillis }
            if (visibleEvents.isNotEmpty()) {
                HorizontalDivider(color = gold.copy(alpha = .3f), thickness = .7.dp)
                Text(
                    "الحالات المتوقعة اليوم",
                    Modifier.fillMaxWidth(),
                    color = gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                visibleEvents.forEach { event ->
                    WeatherEventRow(event, nowMillis, foreground, gold)
                }
            } else {
                Text(
                    "لا توجد حالات جوية مؤثرة متوقعة خلال 24 ساعة",
                    Modifier.fillMaxWidth(),
                    color = foreground.copy(alpha = .72f),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
            val updateFormat = remember {
                SimpleDateFormat("h:mm a", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("Africa/Khartoum")
                }
            }
            if (nowMillis - current.fetchedAtMillis > 30 * 60 * 1000L) {
                Text(
                    "تعذّر التحديث؛ المعروض آخر بيانات محفوظة",
                    Modifier.fillMaxWidth(),
                    color = Color(0xFFE7B86B),
                    fontSize = 8.sp,
                    textAlign = TextAlign.Center
                )
            }
            Text(
                "آخر تحديث ${updateFormat.format(Date(current.fetchedAtMillis))}",
                Modifier.fillMaxWidth(),
                color = foreground.copy(alpha = .55f),
                fontSize = 8.sp,
                textAlign = TextAlign.Center,
                style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Ltr)
            )
        }
    }
}

@Composable
private fun WeatherEventRow(
    event: WeatherEvent,
    nowMillis: Long,
    foreground: Color,
    accent: Color
) {
    val startFormat = remember {
        SimpleDateFormat("h:mm a", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Africa/Khartoum")
        }
    }
    val beforeStart = nowMillis < event.startMillis
    val countdownTarget = if (beforeStart) event.startMillis else event.endMillis
    val remaining = (countdownTarget - nowMillis).coerceAtLeast(0L)
    val hours = remaining / 3_600_000L
    val minutes = (remaining / 60_000L) % 60L
    val duration = (event.endMillis - event.startMillis).coerceAtLeast(1L)
    val progress = if (beforeStart) {
        (1f - (event.startMillis - nowMillis).toFloat() / (24f * 60f * 60f * 1000f)).coerceIn(0f, 1f)
    } else {
        ((nowMillis - event.startMillis).toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    }
    val countdown = when {
        beforeStart && hours > 0 -> "بعد $hours س $minutes د"
        beforeStart -> "بعد ${minutes.coerceAtLeast(1)} د"
        nowMillis < event.endMillis && hours > 0 -> "تنتهي بعد $hours س $minutes د"
        nowMillis < event.endMillis -> "تنتهي بعد ${minutes.coerceAtLeast(1)} د"
        else -> "انتهت"
    }
    Column(
        Modifier.fillMaxWidth()
            .background(foreground.copy(alpha = .055f), RoundedCornerShape(11.dp))
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(event.title, color = foreground, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl))
                    Text(event.icon, color = accent, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(
                modifier = Modifier,
                horizontalAlignment = Alignment.Start
            ) {
                Text(countdown, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start)
                Text(
                    if (beforeStart) "موعد البداية ${eventTimeLabel(event.startMillis, nowMillis, startFormat)}"
                    else "بدأت ${eventTimeLabel(event.startMillis, nowMillis, startFormat)}",
                    color = foreground.copy(alpha = .7f),
                    fontSize = 8.sp,
                    textAlign = TextAlign.Start
                )
            }
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                Modifier.fillMaxWidth().height(4.dp)
                    .background(foreground.copy(alpha = .13f), RoundedCornerShape(50))
            ) {
                Box(
                    Modifier.fillMaxWidth(progress).fillMaxHeight()
                        .background(accent, RoundedCornerShape(50))
                )
            }
        }
        Text(
            "تقدير انتهاء الحالة ${eventTimeLabel(event.endMillis, nowMillis, startFormat)}",
            Modifier.fillMaxWidth(),
            color = foreground.copy(alpha = .58f),
            fontSize = 8.sp,
            textAlign = TextAlign.Start
        )
    }
}

private fun eventTimeLabel(timeMillis: Long, nowMillis: Long, format: SimpleDateFormat): String {
    val zone = ZoneId.of("Africa/Khartoum")
    val eventDate = Instant.ofEpochMilli(timeMillis).atZone(zone).toLocalDate()
    val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
    val day = when (eventDate) {
        today -> "اليوم"
        today.plusDays(1) -> "غداً"
        else -> DateTimeFormatter.ofPattern("dd/MM", Locale.US).format(eventDate)
    }
    return "$day ${format.format(Date(timeMillis))}"
}

private fun weatherDescription(code: Int, dust: Double?): String {
    if (dust != null && dust >= 60.0) return "أجواء مغبرة"
    return when (code) {
        0 -> "سماء صافية"
        1 -> "صحو غالباً"
        2 -> "غائم جزئياً"
        3 -> "غائم"
        45, 48 -> "ضباب"
        51, 53, 55 -> "رذاذ"
        56, 57 -> "رذاذ متجمد"
        61, 63, 65 -> "أمطار"
        66, 67 -> "مطر متجمد"
        71, 73, 75, 77 -> "ثلوج"
        80, 81, 82 -> "زخات مطر"
        85, 86 -> "زخات ثلجية"
        95, 96, 99 -> "عواصف رعدية"
        else -> "حالة جوية متغيرة"
    }
}

private fun weatherGlyph(code: Int, dust: Double?): String {
    if (dust != null && dust >= 60.0) return "≋"
    return when (code) {
        0, 1 -> "☼"
        2 -> "◐"
        3 -> "☁"
        45, 48 -> "≋"
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> "☂"
        71, 73, 75, 77, 85, 86 -> "❄"
        95, 96, 99 -> "ϟ"
        else -> "☁"
    }
}
