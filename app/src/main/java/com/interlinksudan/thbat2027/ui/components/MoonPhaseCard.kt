package com.interlinksudan.thbat2027.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos

@Composable
internal fun MoonPhaseCard(
    phaseName: String,
    illumination: Int,
    waxing: Boolean,
    fraction: Double,
    dark: Boolean
) {
    val cardShape = RoundedCornerShape(20.dp)
    val cardBackground = if (dark) {
        Brush.linearGradient(listOf(Color(0xFF124B3D), Color(0xFF082B23)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFFFFCF3), Color(0xFFF1EAD8)))
    }
    val titleColor = if (dark) Color(0xFFD9B968) else Color(0xFF124B3D)
    val primaryText = if (dark) Color(0xFFFFF8E8) else Color(0xFF183B32)
    val secondaryText = if (dark) Color(0xFFD9B968) else Color(0xFF80652E)
    val borderColor = if (dark) Color(0xFFD9B968).copy(alpha = .85f) else Color(0xFFB99A55).copy(alpha = .8f)

    Column(
        Modifier.fillMaxWidth()
            .background(cardBackground, cardShape)
            .drawBehind {
                drawRoundRect(
                    borderColor,
                    style = Stroke(1.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx())
                )
            }
            .padding(horizontal = 16.dp, vertical = 13.dp)
    ) {
        Text(
            "القمر اليوم",
            Modifier.fillMaxWidth(),
            color = titleColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Rtl)
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    phaseName,
                    color = primaryText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    maxLines = 2
                )
                Text(
                    if (waxing) "في طور التزايد" else "في طور التناقص",
                    color = secondaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
                Text(
                    "الإضاءة $illumination%",
                    color = secondaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)
                )
            }
            Box(
                modifier = Modifier.size(width = 100.dp, height = 112.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(88.dp)) {
                    val radius = size.minDimension * .43f
                    val centerX = size.width / 2f
                    val centerY = size.height / 2f
                    drawCircle(Color(0xFF172B27), radius, Offset(centerX, centerY))
                    val terminator = cos(2.0 * Math.PI * fraction).toFloat()
                    val direction = if (waxing) 1f else -1f
                    val path = Path().apply {
                        moveTo(centerX, centerY - radius)
                        cubicTo(
                            centerX + direction * radius * 1.35f, centerY - radius * .55f,
                            centerX + direction * radius * 1.35f, centerY + radius * .55f,
                            centerX, centerY + radius
                        )
                        cubicTo(
                            centerX + direction * terminator * radius * 2f, centerY + radius * .72f,
                            centerX + direction * terminator * radius * 2f, centerY - radius * .72f,
                            centerX, centerY - radius
                        )
                        close()
                    }
                    drawPath(path, Color(0xFFF6E7B8))
                    drawCircle(
                        Color(0xFFD9B968).copy(alpha = .55f),
                        radius,
                        Offset(centerX, centerY),
                        style = Stroke(1.dp.toPx())
                    )
                }
            }
        }
    }
}

