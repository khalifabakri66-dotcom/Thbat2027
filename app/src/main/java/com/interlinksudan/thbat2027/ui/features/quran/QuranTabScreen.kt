package com.interlinksudan.thbat2027.ui.features.quran

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import com.interlinksudan.thbat2027.domain.features.FeatureCatalog
import com.interlinksudan.thbat2027.domain.features.FeatureId
import com.interlinksudan.thbat2027.domain.features.FeatureSection
import com.interlinksudan.thbat2027.domain.features.FeatureSectionId

@Composable
internal fun QuranTabScreen(
    dark: Boolean,
    foreground: Color,
    onBack: () -> Unit = {}
) {
    var selectedSection by remember { mutableStateOf<FeatureSection?>(null) }
    BackHandler(enabled = selectedSection != null) { selectedSection = null }

    val accent = if (dark) Color(0xFFD9B968) else Color(0xFF8C6B2C)
    val surface = if (dark) Color(0xFF103D32) else Color(0xFFFFFCF5)
    val sections = FeatureCatalog.definition(FeatureId.QURAN).sections

    Column(
        Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (selectedSection == null) {
            Text(
                "القرآن الكريم",
                Modifier.fillMaxWidth(),
                color = accent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                "اختر طريقة التفاعل مع القرآن الكريم",
                Modifier.fillMaxWidth(),
                color = foreground.copy(alpha = .72f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                sections.chunked(2).forEach { pair ->
                    Row(
                        Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { section ->
                            QuranSectionTile(
                                section = section,
                                modifier = Modifier.weight(1f).fillMaxSize(),
                                background = surface,
                                accent = accent,
                                foreground = foreground,
                                onClick = { selectedSection = section }
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            Text(
                "رجوع إلى أقسام القرآن",
                Modifier.clickable { selectedSection = null }.padding(vertical = 6.dp),
                color = accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.fillMaxWidth().background(surface, RoundedCornerShape(24.dp))
                        .border(1.dp, accent.copy(alpha = .65f), RoundedCornerShape(24.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(selectedSection!!.id.title, color = accent, fontSize = 21.sp,
                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(selectedSection!!.description, color = foreground, fontSize = 14.sp,
                        textAlign = TextAlign.Center)
                    Text(
                        "تم تجهيز مدخل هذا القسم ضمن هيكلة التطبيق. ستُربط به بيانات المصحف والتلاوات والتفسير في مرحلة المحتوى.",
                        color = foreground.copy(alpha = .72f), fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun QuranSectionTile(
    section: FeatureSection,
    modifier: Modifier,
    background: Color,
    accent: Color,
    foreground: Color,
    onClick: () -> Unit
) {
    Column(
        modifier.background(background, RoundedCornerShape(22.dp))
            .border(1.dp, accent.copy(alpha = .65f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            when (section.id) {
                FeatureSectionId.QURAN_READ_ONLY -> "۞"
                FeatureSectionId.QURAN_READ_AND_LISTEN -> "♫"
                FeatureSectionId.QURAN_LISTEN_ONLY -> "♪"
                FeatureSectionId.QURAN_TAFSIR -> "ت"
                else -> "۞"
            },
            color = accent,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        Text(section.id.title, color = foreground, fontSize = 15.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}
