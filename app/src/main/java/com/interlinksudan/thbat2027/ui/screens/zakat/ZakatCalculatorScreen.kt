package com.interlinksudan.thbat2027.ui.screens.zakat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun ZakatCalculatorScreen(dark: Boolean) {
    var assetsText by remember { mutableStateOf("") }
    var debtsText by remember { mutableStateOf("") }
    var goldPriceText by remember { mutableStateOf("") }
    var hawlComplete by remember { mutableStateOf(false) }

    val assets = assetsText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val debts = debtsText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val goldPrice = goldPriceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val netAssets = (assets - debts).coerceAtLeast(0.0)
    val nisab = goldPrice * 85.0
    val validInputs = assetsText.isNotBlank() && goldPriceText.isNotBlank() && goldPrice > 0.0
    val eligible = validInputs && netAssets >= nisab && hawlComplete
    val zakat = if (eligible) netAssets * 0.025 else 0.0

    val primary = if (dark) Color(0xFFE7D19A) else Color(0xFF80632E)
    val body = if (dark) Color(0xFFF4EBDD) else Color(0xFF263E34)
    val muted = if (dark) Color(0xFFC5D5CB) else Color(0xFF746B5A)
    val panel = if (dark) Color(0xFF174B3D) else Color(0xFFFFFEFA)

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("حاسبة زكاة المال", color = primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("أدخل قيمة الأموال وعروض التجارة، ثم سعر غرام الذهب لتقدير النصاب.", color = muted, fontSize = 12.sp, textAlign = TextAlign.Center)
        OutlinedTextField(
            value = assetsText,
            onValueChange = { assetsText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("إجمالي الأموال وعروض التجارة") },
            placeholder = { Text("0") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
        OutlinedTextField(
            value = debtsText,
            onValueChange = { debtsText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("الديون المستحقة حالاً (إن وجدت)") },
            placeholder = { Text("0") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
        OutlinedTextField(
            value = goldPriceText,
            onValueChange = { goldPriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("سعر غرام الذهب عيار 24") },
            placeholder = { Text("بالعملة نفسها") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = hawlComplete, onCheckedChange = { hawlComplete = it })
            Text("حال على المال حول قمري كامل", color = body, fontSize = 13.sp)
        }
        Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            ResultLine("صافي المال بعد الديون", formatAmount(netAssets), body, muted)
            ResultLine("نصاب الذهب (85 غراماً)", formatAmount(nisab), body, muted)
            Spacer(Modifier.height(2.dp))
            Text(
                if (!validInputs) "أدخل قيمة المال وسعر غرام الذهب لحساب النصاب."
                else if (!hawlComplete) "اكتمل تقدير النصاب؛ تحقق من مرور الحول القمري."
                else if (netAssets < nisab) "لم يبلغ صافي المال النصاب المحدد."
                else "الزكاة المقدرة بنسبة 2.5%",
                color = muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
            Text(formatAmount(zakat), color = primary, fontSize = 25.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        Text(
            "هذه حاسبة تقديرية لزكاة المال وعروض التجارة وفق نصاب الذهب. لا تشمل زكاة الزروع والأنعام، وتختلف بعض تفاصيل خصم الديون وتقييم الذهب باختلاف الأحكام الفقهية؛ راجع جهة إفتاء موثوقة عند الحاجة.",
            color = muted, fontSize = 10.sp, textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ResultLine(label: String, value: String, body: Color, muted: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = muted, fontSize = 12.sp)
        Text(value, color = body, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatAmount(value: Double): String = String.format(Locale.US, "%,.2f", value)
