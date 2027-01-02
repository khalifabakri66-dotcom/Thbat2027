package com.interlinksudan.thbat2027.ui.features.quran

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class QuranRiwaya(val id: String, val title: String, val narrator: String)

private data class ReciterCandidate(val id: String, val name: String)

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

    val accent = if (dark) Color(0xFFD9B968) else Color(0xFF8C6B2C)
    val surface = if (dark) Color(0xFF103D32) else Color(0xFFFFFCF5)
    val selectedRiwaya = quranRiwayat.first { it.id == selectedRiwayaId }
    val reciters = recitersByRiwaya[selectedRiwayaId].orEmpty()
    val visibleReciters = reciters.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
    val selectedReciter = reciters.firstOrNull { it.id == selectedReciterId }

    BackHandler { onBack() }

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
