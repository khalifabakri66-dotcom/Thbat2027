package com.interlinksudan.thbat2027.ui.features.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private data class QuranRiwaya(val id: String, val title: String, val narrator: String)

private data class ReciterCandidate(val id: String, val name: String)

private data class OfflineQuranItem(val id: String, val riwayaId: String, val title: String, val type: String, val file: File)

private suspend fun scanOfflineQuran(root: File): List<OfflineQuranItem> = withContext(Dispatchers.IO) {
    if (!root.isDirectory) return@withContext emptyList()
    buildList {
        quranRiwayat.forEach { riwaya ->
            val riwayaDir = File(root, riwaya.id)
            if (!riwayaDir.isDirectory) return@forEach
            riwayaDir.listFiles()?.filter { it.isDirectory }?.forEach { surahDir ->
                val surahTitle = surahDir.name
                listOf(
                    "text.json" to "نص قرآني",
                    "audio.mp3" to "تلاوة صوتية",
                    "tafsir.json" to "تفسير"
                ).forEach { (fileName, typeTitle) ->
                    val file = File(surahDir, fileName)
                    if (file.isFile && file.length() > 0L) {
                        add(OfflineQuranItem("${riwaya.id}_${surahTitle}_${fileName}", riwaya.id, "سورة ${surahTitle} · ${typeTitle}", typeTitle, file))
                    }
                }
            }
        }
    }
}

private val quranRiwayat = listOf(
    QuranRiwaya("hafs", "حفص", "عن عاصم"),
    QuranRiwaya("shubah", "شعبة", "عن عاصم"),
    QuranRiwaya("warsh", "ورش", "عن نافع"),
    QuranRiwaya("qalun", "قالون", "عن نافع"),
    QuranRiwaya("duri", "الدوري", "عن أبي عمرو"),
    QuranRiwaya("susi", "السوسي", "عن أبي عمرو")
)

/*
 * These are the six-name candidate lists explicitly requested for the first
 * content catalogue. They are not assertions that a matching full recording
 * exists. Playback stays unavailable until a source record is verified for
 * the selected riwaya and reciter.
 */
private val recitersByRiwaya = mapOf(
    "hafs" to listOf(
        ReciterCandidate("husary", "محمود خليل الحصري"),
        ReciterCandidate("minshawi", "محمد صديق المنشاوي"),
        ReciterCandidate("abdulbasit", "عبد الباسط عبد الصمد"),
        ReciterCandidate("afasy", "مشاري العفاسي"),
        ReciterCandidate("muaiqly", "ماهر المعيقلي"),
        ReciterCandidate("sudais", "عبد الرحمن السديس")
    ),
    "warsh" to listOf(
        ReciterCandidate("yassine_djazairi", "ياسين الجزائري"),
        ReciterCandidate("abdulbasit", "عبد الباسط عبد الصمد"),
        ReciterCandidate("hicham_harraz", "هشام الهراز"),
        ReciterCandidate("ayoun_kouchi", "العيون الكوشي"),
        ReciterCandidate("ibrahim_dosari", "إبراهيم الدوسري"),
        ReciterCandidate("husary", "محمود خليل الحصري")
    ),
    "shubah" to listOf(
        ReciterCandidate("hudhaify", "علي الحذيفي"),
        ReciterCandidate("ahmad_deeban", "أحمد ديبان"),
        ReciterCandidate("miftah_sultani", "مفتاح السلطاني"),
        ReciterCandidate("husary", "محمود خليل الحصري"),
        ReciterCandidate("minshawi", "محمد صديق المنشاوي"),
        ReciterCandidate("abdulbasit", "عبد الباسط عبد الصمد")
    ),
    "qalun" to listOf(
        ReciterCandidate("husary", "محمود خليل الحصري"),
        ReciterCandidate("dukkali", "الدوكالي محمد العالم"),
        ReciterCandidate("hudhaify", "علي الحذيفي"),
        ReciterCandidate("tarabulsi", "أحمد الطرابلسي"),
        ReciterCandidate("ibrahim_kshaidan", "إبراهيم كشيدان"),
        ReciterCandidate("abdulbasit", "عبد الباسط عبد الصمد")
    ),
    "duri" to listOf(
        ReciterCandidate("husary", "محمود خليل الحصري"),
        ReciterCandidate("ahmad_deeban", "أحمد ديبان"),
        ReciterCandidate("alfatih_zubair", "الفاتح محمد الزبير"),
        ReciterCandidate("miftah_sultani", "مفتاح السلطاني"),
        ReciterCandidate("hudhaify", "علي الحذيفي"),
        ReciterCandidate("ibrahim_dosari", "إبراهيم الدوسري")
    ),
    "susi" to listOf(
        ReciterCandidate("husary", "محمود خليل الحصري"),
        ReciterCandidate("ahmad_deeban", "أحمد ديبان"),
        ReciterCandidate("alfatih_zubair", "الفاتح محمد الزبير"),
        ReciterCandidate("miftah_sultani", "مفتاح السلطاني"),
        ReciterCandidate("hudhaify", "علي الحذيفي"),
        ReciterCandidate("ibrahim_dosari", "إبراهيم الدوسري")
    )
)

@Composable
internal fun QuranTabScreen(
    dark: Boolean,
    foreground: Color,
    onBack: () -> Unit = {}
) {
    var selectedRiwayaId by remember { mutableStateOf("hafs") }
    var selectedReciterId by remember { mutableStateOf("husary") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf("القراءة") }
    var contentSource by remember { mutableStateOf("عبر الإنترنت") }
    var offlineItems by remember { mutableStateOf<List<OfflineQuranItem>>(emptyList()) }
    var offlineLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val offlineRoot = remember(context) { File(context.filesDir, "quran/offline") }

    LaunchedEffect(contentSource) {
        if (contentSource == "المحفوظ في الهاتف") {
            offlineLoading = true
            offlineItems = scanOfflineQuran(offlineRoot)
            offlineLoading = false
        }
    }

    val accent = if (dark) Color(0xFFD9B968) else Color(0xFF8C6B2C)
    val surface = if (dark) Color(0xFF103D32) else Color(0xFFFFFCF5)
    val selectedRiwaya = quranRiwayat.first { it.id == selectedRiwayaId }
    val reciters = recitersByRiwaya[selectedRiwayaId].orEmpty()
    val visibleReciters = reciters.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
    val selectedReciter = reciters.firstOrNull { it.id == selectedReciterId }


    Column(
        Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
            "قراءة واستماع وتفسير في شاشة موحدة",
            Modifier.fillMaxWidth(),
            color = foreground.copy(alpha = .72f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )


        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("عبر الإنترنت", "المحفوظ في الهاتف").forEach { source ->
                FilterChip(selected = contentSource == source, onClick = { contentSource = source }, label = { Text(source) }, modifier = Modifier.weight(1f))
            }
        }

        if (contentSource == "المحفوظ في الهاتف") {
            val visibleOffline = offlineItems.filter { it.riwayaId == selectedRiwayaId }
            Text("المحتوى المحفوظ على هذا الهاتف", color = accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            if (offlineLoading) {
                Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("جارٍ فحص الملفات المحفوظة…", color = foreground)
                }
            } else if (visibleOffline.isEmpty()) {
                Column(Modifier.weight(1f).fillMaxWidth().background(surface, RoundedCornerShape(20.dp)).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("لا يوجد محتوى محفوظ لهذه الرواية", color = accent, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("عند تنزيل النص أو التلاوة أو التفسير، سيظهر هنا ويمكن الوصول إليه دون إنترنت.", color = foreground, textAlign = TextAlign.Center, fontSize = 13.sp)
                }
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(visibleOffline, key = { it.id }) { item ->
                        Column(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(14.dp)).border(1.dp, accent.copy(alpha = .25f), RoundedCornerShape(14.dp)).padding(12.dp)) {
                            Text(item.title, color = foreground, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${item.file.length() / 1024} KB · محفوظ على الهاتف", color = foreground.copy(alpha = .7f), fontSize = 12.sp)
                        }
                    }
                }
            }
            Text("تُعرض الملفات الموجودة فعلياً على الهاتف فقط.", color = foreground.copy(alpha = .65f), fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        } else {

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("القراءة", "الاستماع", "التفسير").forEach { mode ->
                FilterChip(
                    selected = selectedMode == mode,
                    onClick = { selectedMode = mode },
                    label = { Text(mode) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Text("الرواية", color = accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(92.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(quranRiwayat) { riwaya ->
                FilterChip(
                    selected = selectedRiwayaId == riwaya.id,
                    onClick = {
                        selectedRiwayaId = riwaya.id
                        selectedReciterId = recitersByRiwaya[riwaya.id]?.firstOrNull()?.id.orEmpty()
                        searchQuery = ""
                    },
                    label = { Text("${riwaya.title} ${riwaya.narrator}") }
                )
            }
        }

        if (selectedMode == "الاستماع") {
            Text("القارئ", color = accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("ابحث باسم القارئ") }
            )
            LazyColumn(
                modifier = Modifier.weight(1f, fill = true),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visibleReciters, key = { it.id }) { reciter ->
                    val isSelected = selectedReciterId == reciter.id
                    Column(
                        Modifier.fillMaxWidth()
                            .background(surface, RoundedCornerShape(16.dp))
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) accent else accent.copy(alpha = .25f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { selectedReciterId = reciter.id }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            reciter.name,
                            color = if (isSelected) accent else foreground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            "اسم ضمن القائمة الأولية — التسجيل المطابق قيد التحقق",
                            color = foreground.copy(alpha = .68f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
            Text(
                "لن يبدأ التشغيل قبل ربط تسجيل موثوق ومطابق للرواية والقارئ.",
                color = foreground.copy(alpha = .72f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            val heading = when (selectedMode) {
                "التفسير" -> "تفسير الآية"
                else -> "موضع القراءة"
            }
            Column(
                Modifier.weight(1f).fillMaxWidth()
                    .background(surface, RoundedCornerShape(22.dp))
                    .border(1.dp, accent.copy(alpha = .45f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(heading, color = accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    "سيُعرض محتوى المصحف من المصدر المعتمد بعد جلب بيانات الرواية المختارة والتحقق منها.",
                    color = foreground,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "الرواية المختارة: ${selectedRiwaya.title} ${selectedRiwaya.narrator}",
                    color = foreground.copy(alpha = .7f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "المحتوى عبر الإنترنت · التنزيل اختياري",
                color = foreground.copy(alpha = .62f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
            if (selectedReciter != null && selectedMode == "الاستماع") {
                Spacer(Modifier.width(6.dp))
                Text("· ${selectedReciter.name}", color = accent, fontSize = 11.sp)
            }
        }
    }
}
