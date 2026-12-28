package com.nurulhayah.wirid.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class Palette(
    val dark: Boolean,
    val bg: Color,
    val bg2: Color,
    val ink: Color,
    val ink2: Color,
    val accent: Color,
    val gold: Color,
    val glass: Color,
    val glassStrong: Color,
    val line: Color,
    val hair: Color,
    val blob1: Color,
    val blob2: Color,
    val blob3: Color,
    private val cDzikir: Color,
    private val cDoa: Color,
    private val cSurah: Color,
    private val cRatib: Color,
    private val cQasidah: Color,
) {
    fun cat(name: String): Color = when (name) {
        "doa" -> cDoa
        "surah" -> cSurah
        "ratib" -> cRatib
        "qasidah" -> cQasidah
        else -> cDzikir
    }
}

val LightPalette = Palette(
    dark = false,
    bg = Color(0xFFE8F2EE), bg2 = Color(0xFFF7F0E4),
    ink = Color(0xFF0E2A2C), ink2 = Color(0xFF3E5658),
    accent = Color(0xFF0A6B5C), gold = Color(0xFF9A5E08),
    glass = Color(0x75FFFFFF), glassStrong = Color(0xCCFFFFFF),
    line = Color(0xE6FFFFFF), hair = Color(0x1F0E2A2C),
    blob1 = Color(0xFF86D6C2), blob2 = Color(0xFFF6CC90), blob3 = Color(0xFFB3CCF4),
    cDzikir = Color(0xFF0A6B5C), cDoa = Color(0xFF8F5400), cSurah = Color(0xFF1C5AA3),
    cRatib = Color(0xFF6243B0), cQasidah = Color(0xFFA83257),
)

val DarkPalette = Palette(
    dark = true,
    bg = Color(0xFF05161A), bg2 = Color(0xFF0C2327),
    ink = Color(0xFFE9F5F2), ink2 = Color(0xFFA9C3BF),
    accent = Color(0xFF63D8C0), gold = Color(0xFFF0BE6E),
    glass = Color(0x0DFFFFFF), glassStrong = Color(0x1FFFFFFF),
    line = Color(0x2EFFFFFF), hair = Color(0x1FFFFFFF),
    blob1 = Color(0xFF0F6F61), blob2 = Color(0xFF7A4D12), blob3 = Color(0xFF1D3F7A),
    cDzikir = Color(0xFF63D8C0), cDoa = Color(0xFFF0BE6E), cSurah = Color(0xFF8FBDF6),
    cRatib = Color(0xFFBCA6F6), cQasidah = Color(0xFFF39CB5),
)

val LocalPalette = staticCompositionLocalOf { LightPalette }
val LocalArabic = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }
val LocalDisplay = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }
val LocalJudul = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }
val LocalNama = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

/**
 * Lembar kaca: gradasi tembus pandang dengan garis tepi terang.
 * Tanpa blur latar, supaya tetap ringan di HP apa pun. solid > 0 memberi alas warna latar
 * untuk kaca yang melayang di atas teks (bilah atas, dok, lembar bawah).
 */
fun Modifier.glass(p: Palette, shape: Shape, solid: Float = 0f): Modifier {
    var m = this.clip(shape)
    if (solid > 0f) m = m.background(p.bg.copy(alpha = solid))
    return m
        .background(Brush.linearGradient(listOf(p.glassStrong, p.glass), start = Offset.Zero, end = Offset.Infinite))
        .border(1.dp, p.line, shape)
}

/** Teks antarmuka (huruf Latin, font bawaan sistem). */
@Composable
fun T(
    text: String,
    size: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.Normal,
    align: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    lineHeight: TextUnit = TextUnit.Unspecified,
    letterSpacing: TextUnit = TextUnit.Unspecified,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(
            color = color, fontSize = size, fontWeight = weight, textAlign = align,
            lineHeight = lineHeight, letterSpacing = letterSpacing,
        ),
        overflow = TextOverflow.Ellipsis,
        maxLines = maxLines,
    )
}

/** Gaya teks Arab: kanan ke kiri, jarak baris lapang supaya harakat tidak bertumpuk. */
@Composable
fun arabicStyle(
    size: Float,
    color: Color,
    weight: FontWeight = FontWeight.Normal,
    align: TextAlign = TextAlign.Right,
    family: FontFamily = LocalArabic.current,
    lineFactor: Float = 2.1f,
): TextStyle = TextStyle(
    fontFamily = family, fontSize = size.sp, lineHeight = (size * lineFactor).sp, color = color,
    fontWeight = weight, textAlign = align, textDirection = TextDirection.Rtl,
)
