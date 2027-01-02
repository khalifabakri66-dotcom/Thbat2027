package com.interlinksudan.thbat2027.ui.navigation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun ThbatBottomNavigationBar(
    selectedTab: RootTab,
    dark: Boolean,
    onTabSelected: (RootTab) -> Unit
) {
    val background = if (dark) Color(0xFF082D25) else Color(0xFFFFF9EC)
    val inactive = if (dark) Color(0xFFB9C8BE) else Color(0xFF61746A)
    val active = Color(0xFFD9B968)

    Row(
        Modifier.fillMaxWidth().height(66.dp).background(background)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // RTL order: Quran at the far right, Home in the center, Settings at the far left.
        RootTabItem("القرآن الكريم", RootTab.QURAN, selectedTab, active, inactive, onTabSelected)
        RootTabItem("الرئيسية", RootTab.HOME, selectedTab, active, inactive, onTabSelected)
        RootTabItem("الإعدادات", RootTab.SETTINGS, selectedTab, active, inactive, onTabSelected)
    }
}

@Composable
private fun RootTabItem(
    label: String,
    tab: RootTab,
    selectedTab: RootTab,
    active: Color,
    inactive: Color,
    onTabSelected: (RootTab) -> Unit
) {
    val tint = if (selectedTab == tab) active else inactive
    Column(
        Modifier.fillMaxWidth(1f / 3f).clickable { onTabSelected(tab) }.padding(vertical = 1.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(Modifier.size(25.dp)) {
            val stroke = 1.8.dp.toPx()
            val cx = size.width / 2f
            val cy = size.height / 2f
            when (tab) {
                RootTab.HOME -> {
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * .12f, size.height * .48f)
                        lineTo(cx, size.height * .12f)
                        lineTo(size.width * .88f, size.height * .48f)
                        moveTo(size.width * .25f, size.height * .43f)
                        lineTo(size.width * .25f, size.height * .88f)
                        lineTo(size.width * .75f, size.height * .88f)
                        lineTo(size.width * .75f, size.height * .43f)
                    }
                    drawPath(path, tint, style = Stroke(stroke, cap = StrokeCap.Round))
                    drawLine(tint, androidx.compose.ui.geometry.Offset(cx, size.height * .61f),
                        androidx.compose.ui.geometry.Offset(cx, size.height * .88f), stroke)
                }
                RootTab.QURAN -> {
                    drawRoundRect(tint, topLeft = androidx.compose.ui.geometry.Offset(size.width * .16f, size.height * .12f),
                        size = androidx.compose.ui.geometry.Size(size.width * .68f, size.height * .76f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                        style = Stroke(stroke))
                    drawLine(tint, androidx.compose.ui.geometry.Offset(cx, size.height * .14f),
                        androidx.compose.ui.geometry.Offset(cx, size.height * .86f), stroke)
                    drawLine(tint, androidx.compose.ui.geometry.Offset(size.width * .27f, size.height * .39f),
                        androidx.compose.ui.geometry.Offset(size.width * .43f, size.height * .39f), stroke)
                    drawLine(tint, androidx.compose.ui.geometry.Offset(size.width * .57f, size.height * .39f),
                        androidx.compose.ui.geometry.Offset(size.width * .73f, size.height * .39f), stroke)
                }
                RootTab.SETTINGS -> {
                    drawCircle(tint, radius = size.minDimension * .23f, center = androidx.compose.ui.geometry.Offset(cx, cy),
                        style = Stroke(stroke))
                    for (i in 0..7) {
                        val angle = i * Math.PI / 4.0
                        val dx = kotlin.math.cos(angle).toFloat()
                        val dy = kotlin.math.sin(angle).toFloat()
                        drawLine(tint,
                            androidx.compose.ui.geometry.Offset(cx + dx * size.minDimension * .29f, cy + dy * size.minDimension * .29f),
                            androidx.compose.ui.geometry.Offset(cx + dx * size.minDimension * .43f, cy + dy * size.minDimension * .43f),
                            stroke, cap = StrokeCap.Round)
                    }
                }
            }
        }
        Text(label, color = tint, fontSize = 11.sp,
            fontWeight = if (selectedTab == tab) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium)
    }
}
