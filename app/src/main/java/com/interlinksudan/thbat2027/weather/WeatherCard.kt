package com.interlinksudan.thbat2027.weather

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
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
    val innerBackground = foreground.copy(alpha = if (dark) .075f else .10f)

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
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text(
            "الطقس اليوم",
            Modifier.fillMaxWidth(),
            color = gold,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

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
                    Text("جارٍ جمع بيانات الطقس…", color = foreground, fontSize = 12.sp)
                } else {
                    Text(
                        if (failed) "تعذّر جلب بيانات الطقس حالياً" else "لا تتوفر بيانات طقس كافية",
                        color = foreground.copy(alpha = .82f),
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            val description = weatherDescription(current.weatherCode, current.dustUgM3)
            val icon = weatherGlyph(current.weatherCode, current.dustUgM3)

            // بطاقتان داخليتان: الحالة الجوية على اليمين ودرجة الحرارة على اليسار.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            "الحالة الجوية",
                            Modifier.fillMaxWidth(),
                            color = gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        )
                        Column(
                            Modifier.fillMaxWidth()
                                .height(104.dp)
                                .background(innerBackground, RoundedCornerShape(12.dp))
                                .padding(horizontal = 7.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(icon, color = gold, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text(
                                description,
                                Modifier.fillMaxWidth(),
                                color = foreground,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }

                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            "درجة الحرارة",
                            Modifier.fillMaxWidth(),
                            color = gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start
                        )
                        Column(
                            Modifier.fillMaxWidth()
                                .height(104.dp)
                                .background(innerBackground, RoundedCornerShape(12.dp))
                                .padding(horizontal = 7.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "${current.temperatureC.toInt()}°م",
                                color = foreground,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Ltr)
                            )
                            Text(
                                current.apparentC?.let { "المحسوسة ${it.toInt()}°م" } ?: "الحرارة الحالية",
                                Modifier.fillMaxWidth(),
                                color = foreground.copy(alpha = .76f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = gold.copy(alpha = .42f), thickness = .8.dp)
            Text(
                "الحالة المتوقعة اليوم",
                Modifier.fillMaxWidth(),
                color = gold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            val visibleEvents = current.events.filter { it.endMillis >= nowMillis }
            if (visibleEvents.isNotEmpty()) {
                visibleEvents.forEach { event ->
                    WeatherEventRow(event, nowMillis, foreground, gold, innerBackground)
                }
            } else {
                Text(
                    "لا توجد حالات جوية متوقعة اليوم",
                    Modifier.fillMaxWidth(),
                    color = foreground.copy(alpha = .76f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun WeatherEventRow(
    event: WeatherEvent,
    nowMillis: Long,
    foreground: Color,
    accent: Color,
    innerBackground: Color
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
        nowMillis < event.endMillis && hours > 0 -> "متبقي $hours س $minutes د"
        nowMillis < event.endMillis -> "متبقي ${minutes.coerceAtLeast(1)} د"
        else -> "انتهت"
    }

    Column(
        Modifier.fillMaxWidth()
            .background(innerBackground, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(event.icon, color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        event.title,
                        color = foreground,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl)
                    )
                }
                Text(
                    countdown,
                    color = accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    maxLines = 1
                )
            }
            Box(
                Modifier.fillMaxWidth().height(5.dp)
                    .background(foreground.copy(alpha = .14f), RoundedCornerShape(50))
            ) {
                Box(
                    Modifier.fillMaxWidth(progress).fillMaxHeight()
                        .background(accent, RoundedCornerShape(50))
                        .align(Alignment.CenterStart)
                )
            }
        }
        Text(
            "تقدير انتهاء الحالة ${eventTimeLabel(event.endMillis, nowMillis, startFormat)}",
            Modifier.fillMaxWidth(),
            color = foreground.copy(alpha = .72f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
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
