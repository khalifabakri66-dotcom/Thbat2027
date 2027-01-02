package com.interlinksudan.thbat2027.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun SectionCard(title: String, dark: Boolean, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    if (dark) listOf(Color(0xFF12483B), Color(0xFF0A3027))
                    else listOf(Color(0xFFFFF9EB), Color(0xFFF4E9D1))
                ),
                RoundedCornerShape(21.dp)
            )
            .drawBehind {
                val frame = if (dark) Color(0xFFD7B565) else Color(0xFFB79550)
                drawRoundRect(frame.copy(alpha = .9f), style = Stroke(1.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(21.dp.toPx()))
                drawRoundRect(frame.copy(alpha = .3f), topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
                    style = Stroke(.6.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(17.dp.toPx()))
            }
            .padding(16.dp)
    ) {
        Text(title, color = if (dark) Color(0xFFE0C477) else Color(0xFF174638), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
internal fun HomeSectionIcon(key: String, dark: Boolean) {
    val palettes = mapOf(
        "prayer_times" to Color(0xFF4D86D8), "occasion" to Color(0xFFB77928),
        "moon" to Color(0xFF4057A6), "weather" to Color(0xFF299DB5),
        "friday" to Color(0xFF7B4D9B), "birthday" to Color(0xFFB84C83),
        "quran" to Color(0xFF23866D), "duas" to Color(0xFFB28A36),
        "adhkar" to Color(0xFF278D83), "asma_allah" to Color(0xFF9A6C31),
        "ruqyah" to Color(0xFF3D7892), "prophets_stories" to Color(0xFF9A6A45),
        "seerah" to Color(0xFF477D69), "islamic_wallpapers" to Color(0xFF6874A8),
        "qibla" to Color(0xFF388D9A), "zakat" to Color(0xFF3C9B68),
        "settings_entry" to Color(0xFFD18B24)
    )
    val accent = Color(0xFFD9B968)
    val ink = accent
    val circleFill = if (dark) Color(0xFF14513F) else Color(0xFF174638)
    Canvas(Modifier.size(58.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val unit = size.minDimension / 44f
        drawCircle(accent.copy(alpha = if (dark) .12f else .10f), radius = size.minDimension * .49f)
        drawCircle(circleFill, radius = size.minDimension * .42f)
        drawCircle(accent, radius = size.minDimension * .42f, style = Stroke(1.35.dp.toPx()))
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, w: Float = 2.2f) {
            drawLine(ink, Offset(cx + x1*unit, cy + y1*unit), Offset(cx + x2*unit, cy + y2*unit), w*unit, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
        when (key) {
            "prayer_times", "birthday" -> {
                drawRoundRect(ink, Offset(cx-11*unit,cy-10*unit), androidx.compose.ui.geometry.Size(22*unit,21*unit), androidx.compose.ui.geometry.CornerRadius(3*unit), style=Stroke(2*unit))
                line(-11f,-5f,11f,-5f); line(-6f,-13f,-6f,-7f); line(6f,-13f,6f,-7f)
                if (key=="birthday") { line(-5f,1f,5f,1f); line(0f,-3f,0f,5f) }
            }
            "moon", "friday" -> {
                drawCircle(ink, radius=11*unit, center=Offset(cx-2*unit,cy))
                drawCircle(accent, radius=10*unit, center=Offset(cx+4*unit,cy-4*unit))
                drawCircle(Color(0xFFFFD36A), radius=1.6f*unit, center=Offset(cx+10*unit,cy-12*unit))
            }
            "weather" -> {
                drawCircle(Color(0xFFFFD36A), radius=6*unit, center=Offset(cx-7*unit,cy-7*unit))
                drawCircle(ink, radius=7*unit, center=Offset(cx+2*unit,cy+1*unit))
                drawCircle(ink, radius=5*unit, center=Offset(cx-6*unit,cy+3*unit))
                drawLine(ink,Offset(cx-11*unit,cy+7*unit),Offset(cx+10*unit,cy+7*unit),2.5f*unit)
            }
            "qibla" -> {
                line(0f,-14f,0f,14f); line(-14f,0f,14f,0f)
                val p=Path().apply { moveTo(cx,cy-13*unit); lineTo(cx+9*unit,cy+9*unit); lineTo(cx,cy+5*unit); lineTo(cx-9*unit,cy+9*unit); close() }
                drawPath(p,Color(0xFFFFD36A))
                drawCircle(ink,2.2f*unit,Offset(cx,cy))
            }
            "zakat" -> {
                drawRoundRect(ink,Offset(cx-10*unit,cy-13*unit),androidx.compose.ui.geometry.Size(20*unit,26*unit),androidx.compose.ui.geometry.CornerRadius(3*unit))
                for (yy in listOf(-6f,2f,10f)) for (xx in listOf(-5f,5f)) drawCircle(accent,2.1f*unit,Offset(cx+xx*unit,cy+yy*unit))
            }
            "settings_entry" -> {
                drawCircle(ink,8*unit,Offset(cx,cy),style=Stroke(3*unit))
                for (a in 0..7) {
                    val ang=a*Math.PI/4
                    val x1=kotlin.math.cos(ang).toFloat()*10*unit; val y1=kotlin.math.sin(ang).toFloat()*10*unit
                    val x2=kotlin.math.cos(ang).toFloat()*14*unit; val y2=kotlin.math.sin(ang).toFloat()*14*unit
                    drawLine(ink,Offset(cx+x1,cy+y1),Offset(cx+x2,cy+y2),3*unit,cap=androidx.compose.ui.graphics.StrokeCap.Round)
                }
            }
            "quran", "hadith", "duas", "adhkar", "asma_allah", "ruqyah", "prophets_stories", "seerah", "islamic_wallpapers", "occasion" -> {
                when(key) {
                    "quran" -> { line(-12f,-8f,-1f,-5f); line(-1f,-5f,0f,12f); line(12f,-8f,1f,-5f); line(1f,-5f,0f,12f); line(0f,-5f,0f,12f) }
                    "hadith" -> { line(-9f,-12f,9f,-12f); line(-9f,-12f,-9f,12f); line(9f,-12f,9f,12f); line(-9f,12f,9f,12f); line(-4f,-5f,5f,-5f); line(-4f,0f,5f,0f); line(-4f,5f,2f,5f) }
                    "duas" -> { line(-10f,7f,-3f,-2f); line(-3f,-2f,0f,4f); line(10f,7f,3f,-2f); line(3f,-2f,0f,4f); line(-10f,7f,10f,7f) }
                    "adhkar" -> { drawCircle(ink,9*unit,Offset(cx,cy),style=Stroke(2*unit)); for(a in 0..7){ val ang=a*Math.PI/4; drawCircle(Color(0xFFFFD36A),1.5f*unit,Offset(cx+kotlin.math.cos(ang).toFloat()*9*unit,cy+kotlin.math.sin(ang).toFloat()*9*unit)) } }
                    "asma_allah", "occasion" -> { val p=Path(); for(n in 0..9){val a=(-Math.PI/2)+n*Math.PI/5; val r=if(n%2==0)12*unit else 5*unit; val x=cx+kotlin.math.cos(a).toFloat()*r; val y=cy+kotlin.math.sin(a).toFloat()*r; if(n==0)p.moveTo(x,y) else p.lineTo(x,y)}; p.close(); drawPath(p,Color(0xFFFFD36A)) }
                    "ruqyah" -> { val p=Path().apply{moveTo(cx,cy-13*unit);lineTo(cx+10*unit,cy-8*unit);lineTo(cx+8*unit,cy+5*unit);lineTo(cx,cy+13*unit);lineTo(cx-8*unit,cy+5*unit);lineTo(cx-10*unit,cy-8*unit);close()}; drawPath(p,ink,style=Stroke(2*unit)); line(0f,-5f,0f,7f) }
                    "prophets_stories", "seerah" -> { line(-9f,-12f,9f,-12f); line(-9f,-12f,-9f,11f); line(9f,-12f,9f,11f); line(-9f,11f,9f,11f); line(-5f,-5f,5f,-5f); line(-5f,1f,5f,1f) }
                    else -> { drawRoundRect(ink,Offset(cx-11*unit,cy-9*unit),androidx.compose.ui.geometry.Size(22*unit,18*unit),androidx.compose.ui.geometry.CornerRadius(2*unit),style=Stroke(2*unit)); drawCircle(Color(0xFFFFD36A),3*unit,Offset(cx+5*unit,cy-4*unit)); line(-8f,7f,-2f,1f); line(-2f,1f,3f,6f); line(3f,6f,9f,0f) }
                }
            }
        }
    }
}



/** Stable home entry point for the settings screen; kept separate for UI verification. */
@Composable
internal fun RowScope.HomeSettingsEntry(
    dark: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .height(96.dp)
            .testTag("home_settings_entry")
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        HomeSectionIcon(key = "settings_entry", dark = dark)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "الإعدادات",
            color = if (dark) Color(0xFFE7D19A) else Color(0xFF263E34),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )
    }
}
