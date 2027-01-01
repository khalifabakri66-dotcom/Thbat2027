package com.interlinksudan.thbat2027.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.interlinksudan.thbat2027.R

internal val Emerald = Color(0xFF0B3B32)
internal val Deep = Color(0xFF072720)
internal val Gold = Color(0xFFC6A45A)
internal val Ivory = Color(0xFFF5F0E4)
internal val Ink = Color(0xFF173B32)

/**
 * ثوابت الألوان والخطوط المعتمدة للتطبيق.
 * تُستخدم أدوار Material 3 بدلاً من اختيار ألوان مستقلة لكل مكوّن.
 */
internal fun thbatDarkColors() = darkColorScheme(
    primary = Gold,
    onPrimary = Deep,
    primaryContainer = Color(0xFF315A4F),
    onPrimaryContainer = Color(0xFFE0F0E6),
    inversePrimary = Color(0xFF725A24),
    secondary = Color(0xFFB9CBBF),
    onSecondary = Color(0xFF20372F),
    secondaryContainer = Color(0xFF354E43),
    onSecondaryContainer = Color(0xFFD5E7DA),
    tertiary = Color(0xFFD8B56C),
    onTertiary = Color(0xFF382A08),
    tertiaryContainer = Color(0xFF57451D),
    onTertiaryContainer = Color(0xFFF5E2B7),
    background = Deep,
    onBackground = Ivory,
    surface = Emerald,
    onSurface = Ivory,
    surfaceVariant = Color(0xFF24483F),
    onSurfaceVariant = Color(0xFFC2D0C7),
    inverseSurface = Ivory,
    inverseOnSurface = Deep,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF8FA69A),
    outlineVariant = Color(0xFF405A50),
    scrim = Color(0x99000000),
    surfaceTint = Gold
)

internal fun thbatLightColors() = lightColorScheme(
    primary = Emerald,
    onPrimary = Ivory,
    primaryContainer = Color(0xFFD5E8DC),
    onPrimaryContainer = Color(0xFF123B31),
    inversePrimary = Color(0xFFB9CBBF),
    secondary = Color(0xFF526B60),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE8DF),
    onSecondaryContainer = Color(0xFF263F35),
    tertiary = Color(0xFF8C6B2C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3E2BD),
    onTertiaryContainer = Color(0xFF332506),
    background = Ivory,
    onBackground = Ink,
    surface = Color(0xFFFFFCF5),
    onSurface = Ink,
    surfaceVariant = Color(0xFFE8E2D6),
    onSurfaceVariant = Color(0xFF53675E),
    inverseSurface = Color(0xFF293D35),
    inverseOnSurface = Color(0xFFF5F0E4),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF7A887F),
    outlineVariant = Color(0xFFC4CEC5),
    scrim = Color(0x66000000),
    surfaceTint = Emerald
)

/** مقياس نصي موحّد مستند إلى أدوار Material 3 ومضبوط لقراءة العربية. */
internal fun thbatTypography(font: FontFamily) = Typography(
    displayLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = 0.sp),
    displayMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 0.sp),
    displaySmall = TextStyle(fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.sp),
    headlineLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.sp),
    headlineMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = 0.sp),
    headlineSmall = TextStyle(fontFamily = font, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp, letterSpacing = 0.sp),
    titleLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 26.sp, letterSpacing = 0.sp),
    titleMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.sp),
    titleSmall = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
    bodyLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 26.sp, letterSpacing = 0.sp),
    bodyMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp, letterSpacing = 0.sp),
    bodySmall = TextStyle(fontFamily = font, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
    labelLarge = TextStyle(fontFamily = font, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
    labelMedium = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
    labelSmall = TextStyle(fontFamily = font, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.sp)
)
internal val Kufi = FontFamily(Font(R.font.noto_kufi_arabic, FontWeight.Normal))
internal val Amiri = FontFamily(Font(R.font.amiri_regular, FontWeight.Normal))
internal val Katibeh = FontFamily(Font(R.font.katibeh_regular, FontWeight.Normal))

internal fun fontFamilyFor(name: String): FontFamily = when (name) {
    "amiri", "naskh" -> Amiri // Migrate the previous Naskh choice to the classical Amiri Naskh face.
    "katibeh" -> Katibeh
    else -> Kufi
}

internal fun fontLabelFor(name: String): String = when (name) {
    "amiri", "naskh" -> "أميري (نسخ)"
    "katibeh" -> "كتيبة (نسخ وثلث)"
    else -> "الكوفي"
}

