package com.interlinksudan.thbat2027.ui.features.quran

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val approvedHafsReciters = listOf(
    "محمود خليل الحصري",
    "محمد صديق المنشاوي",
    "عبد الباسط عبد الصمد",
    "مشاري العفاسي",
    "ماهر المعيقلي",
    "عبد الرحمن السديس"
)

@Composable
internal fun QuranTabScreen(
    dark: Boolean,
    foreground: Color,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val playerRef = remember { mutableStateOf<MediaPlayer?>(null) }

    var selectedMode by remember { mutableStateOf("القراءة") }
    var contentSource by remember { mutableStateOf("عبر الإنترنت") }
    val preferences = remember(context) { context.getSharedPreferences("quran_reader", android.content.Context.MODE_PRIVATE) }
    var surahInput by remember { mutableStateOf(preferences.getInt("last_surah", 1).coerceIn(1, 114).toString()) }
    var selectedSurah by remember { mutableStateOf(preferences.getInt("last_surah", 1).coerceIn(1, 114)) }
    var pageInput by remember { mutableStateOf("1") }
    var juzInput by remember { mutableStateOf("1") }
    var searchQuery by remember { mutableStateOf("") }
    var currentView by remember { mutableStateOf("surah") }
    var fontSize by remember { mutableStateOf(preferences.getFloat("font_size", 22f).coerceIn(16f, 36f)) }
    var bookmarkedKeys by remember {
        mutableStateOf(preferences.getStringSet("bookmarks", emptySet())?.toSet().orEmpty())
    }
    var surahs by remember { mutableStateOf<List<QuranSurahInfo>>(emptyList()) }
    var ayahs by remember { mutableStateOf<List<QuranAyahData>>(emptyList()) }
    var recitations by remember { mutableStateOf<List<QuranRecitationData>>(emptyList()) }
    var selectedReciter by remember { mutableStateOf(approvedHafsReciters.first()) }
    var selectedAudio by remember { mutableStateOf<QuranAudioData?>(null) }
    var offlineSurahs by remember { mutableStateOf<List<Int>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val accent = if (dark) Color(0xFFD9B968) else Color(0xFF8C6B2C)
    val surface = if (dark) Color(0xFF103D32) else Color(0xFFFFFCF5)
    val selectedSurahInfo = surahs.firstOrNull { it.number == selectedSurah }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { playerRef.value?.stop() }
            playerRef.value?.release()
            playerRef.value = null
        }
    }

    LaunchedEffect(Unit) {
        loading = true
        try {
            surahs = QuranRepository.loadSurahs()
            recitations = QuranRepository.loadHafsRecitations()
            infoMessage = "تم تحميل فهرس السور وبيانات التلاوات المتاحة لحفص."
        } catch (error: Exception) {
            errorMessage = error.message ?: "تعذر الاتصال بمصدر بيانات القرآن."
        } finally {
            loading = false
        }
    }

    LaunchedEffect(contentSource) {
        if (contentSource == "المحفوظ في الهاتف") {
            loading = true
            try {
                offlineSurahs = QuranRepository.listOfflineSurahs(context)
                infoMessage = "المحفوظات محلية؛ لن يُطلب اتصال بالإنترنت أثناء القراءة."
            } catch (error: Exception) {
                errorMessage = error.message
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(selectedSurah, contentSource) {
        loading = true
        errorMessage = null
        infoMessage = null
        currentView = "surah"
        ayahs = emptyList()
        try {
            ayahs = if (contentSource == "عبر الإنترنت") {
                QuranRepository.loadSurah(selectedSurah)
            } else {
                QuranRepository.loadOfflineSurah(context, selectedSurah)
            }
            if (ayahs.isEmpty()) errorMessage = "لا توجد آيات محفوظة لهذه السورة."
        } catch (error: Exception) {
            errorMessage = error.message ?: "تعذر تحميل بيانات السورة."
        } finally {
            loading = false
        }
    }

    fun startPlayback(source: String) {
        runCatching {
            runCatching { playerRef.value?.stop() }
            playerRef.value?.release()
            val player = MediaPlayer()
            playerRef.value = player
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            player.setOnPreparedListener {
                it.start()
                playing = true
            }
            player.setOnCompletionListener { playing = false }
            player.setOnErrorListener { _, _, _ ->
                playing = false
                errorMessage = "تعذر تشغيل ملف التلاوة."
                true
            }
            player.setDataSource(source)
            player.prepareAsync()
            errorMessage = null
            infoMessage = "جارٍ تجهيز التلاوة…"
        }.onFailure {
            playing = false
            errorMessage = it.message ?: "تعذر تشغيل التلاوة."
        }
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "القرآن الكريم",
            Modifier.fillMaxWidth(),
            color = accent,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            "حفص عن عاصم · النص والتفسير الميسر والتلاوات",
            Modifier.fillMaxWidth(),
            color = foreground.copy(alpha = .72f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("عبر الإنترنت", "المحفوظ في الهاتف").forEach { source ->
                FilterChip(
                    selected = contentSource == source,
                    onClick = {
                        contentSource = source
                        runCatching { playerRef.value?.pause() }
                        playing = false
                    },
                    label = { Text(source) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = surahInput,
                onValueChange = { value -> surahInput = value.filter(Char::isDigit).take(3) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("رقم السورة 1–114") }
            )
            Button(
                onClick = {
                    val number = surahInput.toIntOrNull()
                    if (number == null || number !in 1..114) {
                        errorMessage = "أدخل رقم سورة من 1 إلى 114."
                    } else {
                        currentView = "surah"
                        selectedSurah = number
                        preferences.edit().putInt("last_surah", number).apply()
                    }
                }
            ) { Text("فتح") }
        }

        if (contentSource == "المحفوظ في الهاتف" && offlineSurahs.isNotEmpty()) {
            Text("السور المتاحة دون إنترنت", color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            LazyColumn(Modifier.fillMaxWidth().height(48.dp), horizontalAlignment = Alignment.Start) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        offlineSurahs.forEach { number ->
                            FilterChip(
                                selected = selectedSurah == number,
                                onClick = {
                                    selectedSurah = number
                                    surahInput = number.toString()
                                },
                                label = { Text(number.toString()) }
                            )
                        }
                    }
                }
            }
        }

        if (selectedMode != "الاستماع") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { pageInput = it.filter(Char::isDigit).take(3) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("صفحة 1–604") }
                )
                Button(onClick = {
                    val page = pageInput.toIntOrNull()
                    if (page == null || page !in 1..604) errorMessage = "رقم الصفحة يجب أن يكون بين 1 و604."
                    else scope.launch {
                        loading = true
                        try {
                            ayahs = if (contentSource == "عبر الإنترنت") QuranRepository.loadPage(page)
                                else QuranRepository.loadOfflinePage(context, page)
                            currentView = "page"
                            infoMessage = "عرض الصفحة $page."
                            errorMessage = null
                        } catch (error: Exception) { errorMessage = error.message }
                        finally { loading = false }
                    }
                }) { Text("الصفحة") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = juzInput,
                    onValueChange = { juzInput = it.filter(Char::isDigit).take(2) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("الجزء 1–30") }
                )
                Button(onClick = {
                    val juz = juzInput.toIntOrNull()
                    if (juz == null || juz !in 1..30) errorMessage = "رقم الجزء يجب أن يكون بين 1 و30."
                    else scope.launch {
                        loading = true
                        try {
                            ayahs = if (contentSource == "عبر الإنترنت") QuranRepository.loadJuz(juz)
                                else QuranRepository.loadOfflineJuz(context, juz)
                            currentView = "juz"
                            infoMessage = "عرض الجزء $juz."
                            errorMessage = null
                        } catch (error: Exception) { errorMessage = error.message }
                        finally { loading = false }
                    }
                }) { Text("الجزء") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("ابحث في القرآن") }
                )
                Button(onClick = {
                    if (searchQuery.isBlank()) errorMessage = "اكتب كلمة للبحث."
                    else scope.launch {
                        loading = true
                        try {
                            ayahs = if (contentSource == "عبر الإنترنت") QuranRepository.searchAyahs(searchQuery)
                                else QuranRepository.searchOffline(context, searchQuery)
                            currentView = "search"
                            infoMessage = "نتائج البحث: ${ayahs.size} آية."
                            errorMessage = null
                        } catch (error: Exception) { errorMessage = error.message }
                        finally { loading = false }
                    }
                }) { Text("بحث") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("حجم الخط", color = foreground, fontSize = 12.sp)
                Button(onClick = {
                    fontSize = (fontSize - 1f).coerceAtLeast(16f)
                    preferences.edit().putFloat("font_size", fontSize).apply()
                }) { Text("−") }
                Text("${fontSize.toInt()}sp", color = accent, fontWeight = FontWeight.Bold)
                Button(onClick = {
                    fontSize = (fontSize + 1f).coerceAtMost(36f)
                    preferences.edit().putFloat("font_size", fontSize).apply()
                }) { Text("+") }
            }
        }

        if (selectedMode != "الاستماع" && bookmarkedKeys.isNotEmpty()) {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    scope.launch {
                        loading = true
                        try {
                            val keys = bookmarkedKeys.toList().take(300)
                            ayahs = if (contentSource == "عبر الإنترنت") {
                                QuranRepository.loadAyahsByKeys(keys)
                            } else {
                                QuranRepository.loadOfflineAyahsByKeys(context, keys)
                            }
                            currentView = "bookmarks"
                            infoMessage = "العلامات المرجعية المعروضة: ${ayahs.size}."
                            errorMessage = null
                        } catch (error: Exception) { errorMessage = error.message }
                        finally { loading = false }
                    }
                }
            ) { Text("عرض العلامات المرجعية (${bookmarkedKeys.size})") }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("القراءة", "الاستماع", "التفسير").forEach { mode ->
                FilterChip(
                    selected = selectedMode == mode,
                    onClick = { selectedMode = mode },
                    label = { Text(mode) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (loading) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator()
                Text("جارٍ تحميل البيانات…", color = foreground, modifier = Modifier.padding(start = 10.dp))
            }
        }

        errorMessage?.let {
            Text(it, color = if (dark) Color(0xFFFFC2B8) else Color(0xFF9B2C20), fontSize = 13.sp)
        }
        infoMessage?.let {
            Text(it, color = accent, fontSize = 12.sp)
        }

        if (selectedMode == "الاستماع") {
            if (contentSource == "المحفوظ في الهاتف") {
                Text("التلاوات المحفوظة محلياً", color = accent, fontWeight = FontWeight.Bold)
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        scope.launch {
                            val file = QuranRepository.offlineAudioFile(context, selectedSurah)
                            if (file == null) {
                                errorMessage = "لا توجد تلاوة محفوظة ومتحقق من سلامتها لهذه السورة."
                            } else {
                                startPlayback(file.absolutePath)
                                infoMessage = "تشغيل التلاوة من ملف الهاتف دون اتصال."
                            }
                        }
                    }
                ) { Text("تشغيل التلاوة المحفوظة") }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Button(onClick = {
                        val player = playerRef.value
                        if (player?.isPlaying == true) {
                            player.pause()
                            playing = false
                        } else if (player != null) {
                            runCatching { player.start(); playing = true }
                        }
                    }) { Text(if (playing) "إيقاف مؤقت" else "متابعة") }
                }
            } else {
                Text("اختر قارئاً من القراء الستة المعتمدين", color = accent, fontWeight = FontWeight.Bold)
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(approvedHafsReciters, key = { it }) { reciterName ->
                        val available = recitations.filter { it.reciterName == reciterName }
                        val selected = selectedReciter == reciterName
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                selectedReciter = reciterName
                                selectedAudio = null
                                if (available.isEmpty()) {
                                    errorMessage = "لا يوجد حالياً تسجيل موثق لهذا القارئ في مصدر حفص المتصل."
                                } else {
                                    errorMessage = null
                                    infoMessage = "تتوفر ${available.size} صيغة تلاوة لهذا القارئ."
                                }
                            },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                Modifier.fillMaxWidth()
                                    .background(if (selected) surface else surface.copy(alpha = .65f))
                                    .border(if (selected) 1.5.dp else 1.dp, accent.copy(alpha = if (selected) .8f else .25f), RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                Text(reciterName, color = if (selected) accent else foreground, fontWeight = FontWeight.Bold)
                                Text(
                                    if (available.isEmpty()) "غير متاح حالياً في فهرس التلاوات المتصل"
                                    else "متاح · ${available.size} تسجيل/صيغة",
                                    color = foreground.copy(alpha = .7f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
                val availableRecitations = recitations.filter { it.reciterName == selectedReciter }
                availableRecitations.forEach { recitation ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                scope.launch {
                                    loading = true
                                    try {
                                        val audio = QuranRepository.loadSurahAudio(recitation, selectedSurah)
                                        selectedAudio = audio
                                        startPlayback(audio.url)
                                    } catch (error: Exception) {
                                        errorMessage = error.message
                                    } finally {
                                        loading = false
                                    }
                                }
                            }
                        ) { Text("تشغيل سورة ${selectedSurah}") }
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                scope.launch {
                                    loading = true
                                    try {
                                        val audio = selectedAudio?.takeIf { it.recitationId == recitation.id }
                                            ?: QuranRepository.loadSurahAudio(recitation, selectedSurah)
                                        selectedAudio = audio
                                        val saved = QuranRepository.saveSurahAudioOffline(context, audio)
                                        offlineSurahs = QuranRepository.listOfflineSurahs(context)
                                        infoMessage = "تم حفظ التلاوة: ${saved.length() / 1024} KB."
                                    } catch (error: Exception) {
                                        errorMessage = error.message
                                    } finally {
                                        loading = false
                                    }
                                }
                            }
                        ) { Text("تنزيل الصوت") }
                    }
                }
                if (selectedAudio != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Button(onClick = {
                            val player = playerRef.value
                            if (player?.isPlaying == true) {
                                player.pause()
                                playing = false
                            } else if (player != null) {
                                runCatching { player.start(); playing = true }
                            }
                        }) { Text(if (playing) "إيقاف مؤقت" else "متابعة") }
                    }
                }
            }
        } else {
            if (currentView == "surah") selectedSurahInfo?.let {
                Text(
                    "سورة ${it.name} · ${it.ayahCount} آية · الصفحة ${it.firstPage}–${it.lastPage}",
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            if (contentSource == "عبر الإنترنت" && currentView == "surah") {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        scope.launch {
                            loading = true
                            try {
                                QuranRepository.saveSurahOffline(context, selectedSurah)
                                offlineSurahs = QuranRepository.listOfflineSurahs(context)
                                infoMessage = "تم حفظ نص السورة والتفسير الميسر والتحقق من بصمتيهما."
                            } catch (error: Exception) {
                                errorMessage = error.message
                            } finally {
                                loading = false
                            }
                        }
                    }
                ) { Text("تنزيل السورة والتفسير للعمل دون إنترنت") }
            }

            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(ayahs, key = { it.key }) { ayah ->
                    Column(
                        Modifier.fillMaxWidth()
                            .background(surface, RoundedCornerShape(16.dp))
                            .border(1.dp, accent.copy(alpha = .25f), RoundedCornerShape(16.dp))
                            .padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "﴿${ayah.number}﴾",
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            ayah.text,
                            color = foreground,
                            fontSize = fontSize.sp,
                            lineHeight = (fontSize * 1.65f).sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (selectedMode == "التفسير") {
                            Text("التفسير الميسر", color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                ayah.tafsir.ifBlank { "لم يصل تفسير موثق لهذه الآية من المصدر." },
                                color = foreground,
                                fontSize = 14.sp,
                                lineHeight = 23.sp,
                                textAlign = TextAlign.Start
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = {
                                val updated = bookmarkedKeys.toMutableSet().apply {
                                    if (contains(ayah.key)) remove(ayah.key) else add(ayah.key)
                                }
                                bookmarkedKeys = updated
                                preferences.edit().putStringSet("bookmarks", updated).apply()
                            }) { Text(if (ayah.key in bookmarkedKeys) "إزالة العلامة" else "علامة مرجعية") }
                            Button(onClick = {
                                preferences.edit()
                                    .putInt("last_surah", ayah.surah)
                                    .putInt("last_ayah", ayah.number)
                                    .apply()
                                infoMessage = "تم حفظ موضع القراءة عند ${ayah.key}."
                            }) { Text("حفظ الموضع") }
                        }
                        Text(
                            "الصفحة ${ayah.page} · الجزء ${ayah.juz}",
                            color = foreground.copy(alpha = .58f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Text(
            "مصدر البيانات: Quranpedia API · التفسير الميسر (معرّف 2012) · رواية حفص",
            Modifier.fillMaxWidth(),
            color = foreground.copy(alpha = .55f),
            fontSize = 10.sp,
            textAlign = TextAlign.Center
        )
    }
}
