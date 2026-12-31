package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.example.R

// --- Bundled Google Font Families (installed locally via font-util) ---

/** Uthmanic / Mushaf-style font exclusively for Quranic Arabic verses. */
val AmiriQuranFamily = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal)
)

/** Clean Naskh font for Arabic titles, Surah/Para names, Duas, and Dhikr. */
val NotoNaskhArabicFamily = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic, FontWeight.Medium),
    Font(R.font.noto_naskh_arabic, FontWeight.SemiBold),
    Font(R.font.noto_naskh_arabic, FontWeight.Bold)
)

/** Elegant Nastaliq font for Urdu translations, headings, and quotes. */
val NotoNastaliqUrduFamily = FontFamily(
    Font(R.font.noto_nastaliq_urdu, FontWeight.Normal),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Medium),
    Font(R.font.noto_nastaliq_urdu, FontWeight.Bold)
)

/** Compact, legible sans-serif for RTL Arabic/Urdu UI labels & buttons (prevents clipping). */
val NotoSansArabicFamily = FontFamily(
    Font(R.font.noto_sans_arabic, FontWeight.Normal),
    Font(R.font.noto_sans_arabic, FontWeight.Medium),
    Font(R.font.noto_sans_arabic, FontWeight.SemiBold),
    Font(R.font.noto_sans_arabic, FontWeight.Bold)
)

/** Refined classic serif for English brand & display headings. */
val CinzelFamily = FontFamily(
    Font(R.font.cinzel, FontWeight.Normal),
    Font(R.font.cinzel, FontWeight.Medium),
    Font(R.font.cinzel, FontWeight.SemiBold),
    Font(R.font.cinzel, FontWeight.Bold)
)

/** Crisp modern sans-serif for English body copy, forms, and UI labels. */
val InterFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

// Existing font family aliases kept for backwards compatibility
val EbGaramondFamily = CinzelFamily
val LatoFamily = InterFamily
val AmiriFamily = AmiriQuranFamily

val SourceCodeProFamily = FontFamily(
    Font(R.font.source_code_pro, FontWeight.Normal),
    Font(R.font.source_code_pro, FontWeight.Medium),
    Font(R.font.source_code_pro, FontWeight.SemiBold),
    Font(R.font.source_code_pro, FontWeight.Bold)
)

// --- Reusable RTL Typography Helpers ---

private val RtlLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

/**
 * Mushaf-grade style for Quranic Arabic Ayahs and Bismillah.
 * Generous line-height + font padding prevent harakat/tajweed marks from clipping.
 */
fun quranArabicTextStyle(
    fontSizeSp: Float,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.End,
    lineHeightMultiplier: Float = 1.95f
): TextStyle = TextStyle(
    fontFamily = AmiriQuranFamily,
    fontWeight = FontWeight.Normal,
    fontSize = fontSizeSp.sp,
    lineHeight = (fontSizeSp * lineHeightMultiplier).sp,
    letterSpacing = 0.sp,
    color = color,
    textAlign = textAlign,
    textDirection = TextDirection.Rtl,
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineHeightStyle = RtlLineHeightStyle
)

/**
 * Clean Naskh style for Arabic titles, Surah/Para labels, Duas, and Dhikr.
 */
fun arabicDisplayTextStyle(
    fontSizeSp: Float,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight = FontWeight.Medium,
    textAlign: TextAlign = TextAlign.End,
    lineHeightMultiplier: Float = 1.75f
): TextStyle = TextStyle(
    fontFamily = NotoNaskhArabicFamily,
    fontWeight = fontWeight,
    fontSize = fontSizeSp.sp,
    lineHeight = (fontSizeSp * lineHeightMultiplier).sp,
    letterSpacing = 0.sp,
    color = color,
    textAlign = textAlign,
    textDirection = TextDirection.Rtl,
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineHeightStyle = RtlLineHeightStyle
)

/**
 * Flowing Nastaliq style for Urdu translations and headings.
 * Tall Nastaliq strokes require generous line-height & font padding to avoid clipping.
 */
fun urduNastaliqTextStyle(
    fontSizeSp: Float,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight = FontWeight.Normal,
    textAlign: TextAlign = TextAlign.End,
    lineHeightMultiplier: Float = 2.08f
): TextStyle = TextStyle(
    fontFamily = NotoNastaliqUrduFamily,
    fontWeight = fontWeight,
    fontSize = fontSizeSp.sp,
    lineHeight = (fontSizeSp * lineHeightMultiplier).sp,
    letterSpacing = 0.sp,
    color = color,
    textAlign = textAlign,
    textDirection = TextDirection.Rtl,
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineHeightStyle = RtlLineHeightStyle
)

/**
 * Builds Material 3 Typography tuned for the active UI language:
 * - English / LTR: Cinzel headings + Inter UI body/labels
 * - Urdu (`ur`): Noto Nastaliq Urdu display headings + Noto Sans Arabic compact UI labels (no clipping)
 * - Arabic (`ar`): Noto Naskh Arabic headings + Noto Sans Arabic compact UI labels
 */
fun buildNoorTypography(languageCode: String = "en"): Typography {
    val headingFamily: FontFamily
    val uiFamily: FontFamily
    val textDir: TextDirection
    val headingLineScale: Float
    val bodyLineScale: Float

    when (languageCode.lowercase()) {
        "ur" -> {
            headingFamily = NotoNastaliqUrduFamily
            uiFamily = NotoSansArabicFamily
            textDir = TextDirection.ContentOrRtl
            headingLineScale = 1.65f
            bodyLineScale = 1.25f
        }
        "ar" -> {
            headingFamily = NotoNaskhArabicFamily
            uiFamily = NotoSansArabicFamily
            textDir = TextDirection.ContentOrRtl
            headingLineScale = 1.38f
            bodyLineScale = 1.18f
        }
        else -> {
            headingFamily = CinzelFamily
            uiFamily = InterFamily
            textDir = TextDirection.ContentOrLtr
            headingLineScale = 1.0f
            bodyLineScale = 1.0f
        }
    }

    val rtlAwarePlatform = PlatformTextStyle(includeFontPadding = true)

    return Typography(
        displayLarge = TextStyle(
            fontFamily = headingFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = (39.sp * headingLineScale),
            letterSpacing = if (languageCode == "en") (-0.25).sp else 0.sp,
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        displayMedium = TextStyle(
            fontFamily = headingFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp,
            lineHeight = (33.sp * headingLineScale),
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        headlineLarge = TextStyle(
            fontFamily = headingFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 23.sp,
            lineHeight = (30.sp * headingLineScale),
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        headlineMedium = TextStyle(
            fontFamily = headingFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = (27.sp * headingLineScale),
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        headlineSmall = TextStyle(
            fontFamily = headingFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = (25.sp * headingLineScale),
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        titleLarge = TextStyle(
            fontFamily = headingFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = (24.sp * headingLineScale),
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        titleMedium = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = (22.sp * bodyLineScale),
            letterSpacing = if (languageCode == "en") 0.1.sp else 0.sp,
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        titleSmall = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = (20.sp * bodyLineScale),
            letterSpacing = if (languageCode == "en") 0.1.sp else 0.sp,
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        bodyLarge = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = (22.sp * bodyLineScale),
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        bodyMedium = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = (20.sp * bodyLineScale),
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        bodySmall = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = (17.sp * bodyLineScale),
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        labelLarge = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = (20.sp * bodyLineScale),
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        labelMedium = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = (17.sp * bodyLineScale),
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        ),
        labelSmall = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = (15.sp * bodyLineScale),
            letterSpacing = if (languageCode == "en") 0.25.sp else 0.sp,
            textDirection = textDir,
            platformStyle = rtlAwarePlatform
        )
    )
}

val NoorTypography = buildNoorTypography("en")
