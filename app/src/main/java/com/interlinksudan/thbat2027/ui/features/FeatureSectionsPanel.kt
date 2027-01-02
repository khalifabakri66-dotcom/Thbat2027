package com.interlinksudan.thbat2027.ui.features

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Composable
internal fun FeatureSectionsPanel(
    featureId: FeatureId,
    dark: Boolean,
    foreground: Color
) {
    var selectedSection by remember(featureId) { mutableStateOf<FeatureSection?>(null) }
    BackHandler(enabled = selectedSection != null) { selectedSection = null }

    val accent = if (dark) Color(0xFFD9B968) else Color(0xFF8C6B2C)
    val surface = if (dark) Color(0xFF103D32) else Color(0xFFFFFCF5)
    val sections = FeatureCatalog.definition(featureId).sections

    if (selectedSection == null) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                when (featureId) {
                    FeatureId.HADITH -> "اختر موضوع الأحاديث"
                    FeatureId.DUAS -> "اختر مصدر الدعاء"
                    FeatureId.ADHKAR -> "اختر قسم الأذكار"
                    FeatureId.QIBLA -> "اتجاه القبلة"
                    else -> "الأقسام"
                },
                Modifier.fillMaxWidth(),
                color = accent,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            if (sections.isEmpty()) {
                Text(
                    "سيعرض هذا القسم اتجاه القبلة بعد ربط الموقع ومستشعرات الجهاز.",
                    Modifier.fillMaxWidth().padding(vertical = 18.dp),
                    color = foreground,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            } else {
                sections.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        pair.forEach { section ->
                            Column(
                                Modifier.weight(1f).height(88.dp)
                                    .background(surface, RoundedCornerShape(16.dp))
                                    .border(1.dp, accent.copy(alpha = .55f), RoundedCornerShape(16.dp))
                                    .clickable { selectedSection = section }
                                    .padding(9.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(section.id.title, color = foreground, fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    } else {
        Column(
            Modifier.fillMaxWidth().background(surface, RoundedCornerShape(18.dp))
                .border(1.dp, accent.copy(alpha = .6f), RoundedCornerShape(18.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("رجوع إلى الأقسام", Modifier.clickable { selectedSection = null },
                color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(selectedSection!!.id.title, color = accent, fontSize = 18.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(selectedSection!!.description, color = foreground, fontSize = 13.sp,
                textAlign = TextAlign.Center)
            Text(
                when (featureId) {
                    FeatureId.HADITH -> "سيُعرض الحديث بنصه ومصدره وراويه ودرجة صحته وشرحه المختصر عند توفر توثيق موثوق."
                    FeatureId.DUAS -> "سيُعرض نص الدعاء ومصدره، مع إمكانية الحفظ والنسخ والمشاركة."
                    FeatureId.ADHKAR -> "سيُعرض الذكر مع عدد التكرار والمصدر وإمكانية متابعة العد."
                    else -> "سيُربط محتوى هذا القسم بمصدره المعتمد."
                },
                color = foreground.copy(alpha = .75f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
