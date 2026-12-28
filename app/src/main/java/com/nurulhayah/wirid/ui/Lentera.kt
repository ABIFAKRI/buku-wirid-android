package com.nurulhayah.wirid.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/** Satu bagian gambar lentera di ruang 512. jenis: 'f' isi, 's' garis. warna: 'g' emas (gradasi dari [atas] ke [bawah]), 'c' krem, 'd' emas tua. */
private class LenteraPart(val jenis: Char, val warna: Char, val d: String, val lebar: Float, val atas: Float, val bawah: Float)

// Sama dengan res/drawable/ic_launcher_foreground.xml (dari logo-buku-wirid.svg milik Abi).
private val LENTERA = listOf(
    LenteraPart('s', 'g', "M244,92a12,12 0 1,0 24,0a12,12 0 1,0 -24,0", 8f, 80f, 104f),
    LenteraPart('f', 'g', "M222 150h68l-10-22h-48z", 0f, 128f, 150f),
    LenteraPart('f', 'g', "M200 182c0-20 24-32 56-32s56 12 56 32z", 0f, 150f, 182f),
    LenteraPart('f', 'c', "M204 190h104l22 132-22 60H204l-22-60z", 0f, 0f, 0f),
    LenteraPart('s', 'g', "M204 190h104l22 132-22 60H204l-22-60z", 10f, 190f, 382f),
    LenteraPart('s', 'g', "M256 190v192M182 322h148", 7f, 190f, 382f),
    LenteraPart('f', 'd', "M256 246c14 18 22 30 22 44a22 22 0 0 1-44 0c0-14 8-26 22-44z", 0f, 0f, 0f),
    LenteraPart('f', 'g', "M196 392h120l-10 26H206z", 0f, 392f, 418f),
)
private val LENTERA_PATHS: List<Path> by lazy { LENTERA.map { PathParser().parsePathString(it.d).toPath() } }

private val EMAS = Color(0xFFF6D38A)
private val EMAS_TUA = Color(0xFFD9A441)
private val KREM = Color(0xFFFBF5E9)
val PEMBUKA_LATAR = Color(0xFF073F38)

/** Menggambar lentera di tengah kanvas; lentera (ruang 512) dikecilkan dengan faktor [isi] terhadap sisi kanvas. */
private fun DrawScope.lentera(isi: Float) {
    val k = size.minDimension / 512f * isi
    withTransform({
        translate(size.width / 2f - 256f * k, size.height / 2f - 256f * k)
        scale(k, k, Offset.Zero)
    }) {
        LENTERA.forEachIndexed { i, part ->
            val path = LENTERA_PATHS[i]
            val emas = Brush.verticalGradient(listOf(EMAS, EMAS_TUA), startY = part.atas, endY = part.bawah)
            when {
                part.jenis == 's' -> drawPath(path, emas, style = Stroke(part.lebar, join = StrokeJoin.Round))
                part.warna == 'c' -> drawPath(path, KREM)
                part.warna == 'd' -> drawPath(path, EMAS_TUA)
                else -> drawPath(path, emas)
            }
        }
    }
}

/** Ikon aplikasi kecil sebagai identitas di beranda: kotak membulat zamrud dengan lentera. */
@Composable
fun LogoLentera(size: Dp, modifier: Modifier = Modifier) {
    Canvas(
        modifier.size(size).clip(RoundedCornerShape(size * 0.28f))
            .background(Brush.linearGradient(listOf(Color(0xFF0C6E60), Color(0xFF042B27)))),
    ) {
        val c = Offset(this.size.width / 2f, this.size.height * 272f / 512f)
        val r = this.size.minDimension * 150f / 512f
        drawCircle(Brush.radialGradient(0f to Color(0x80FFF3C9), 0.6f to Color(0x47F6D38A), 1f to Color(0x00F6D38A), center = c, radius = r), r, c)
        lentera(1f)
    }
}

/**
 * Layar pembuka. Ia TIDAK menahan aplikasi: beranda sudah tersusun dan teks kitab sudah dimuat di belakangnya,
 * dan sentuhan tembus ke beranda. Animasinya hanya lapisan di atas yang memudar sendiri dalam kira-kira satu detik,
 * menyambung jendela awal Android yang bergambar lentera yang sama di tempat yang sama.
 */
@Composable
fun SplashOverlay(onDone: () -> Unit) {
    val nyala = remember { Animatable(0f) }     // cahaya lentera dan tulisan muncul
    val pergi = remember { Animatable(0f) }     // lapisan memudar
    LaunchedEffect(Unit) {
        launch { nyala.animateTo(1f, tween(520, easing = FastOutSlowInEasing)) }
        pergi.animateTo(1f, tween(420, delayMillis = 620, easing = FastOutSlowInEasing))
        onDone()
    }
    Box(
        Modifier.fillMaxSize().graphicsLayer { alpha = 1f - pergi.value }.background(PEMBUKA_LATAR),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(288.dp).graphicsLayer {
            val s = 1f + 0.06f * pergi.value
            scaleX = s
            scaleY = s
        }) {
            val c = Offset(size.width / 2f, size.height * 0.515f)
            val r = size.minDimension * (0.24f + 0.12f * nyala.value)
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFFFFF3C9).copy(alpha = 0.55f * nyala.value), Color(0xFFF6D38A).copy(alpha = 0.28f * nyala.value), Color(0x00F6D38A)), center = c, radius = r),
                r, c,
            )
            lentera(0.86f)
        }
        Column(
            Modifier.offset(y = 150.dp).graphicsLayer {
                alpha = nyala.value
                translationY = 10.dp.toPx() * (1f - nyala.value)
            },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                WiridData.sampul[0],
                style = arabicStyle(30f, EMAS, weight = FontWeight.Bold, align = TextAlign.Center, family = LocalDisplay.current, lineFactor = 1.5f),
            )
            T("NURUL HAYAH 4", 11.sp, KREM.copy(alpha = 0.8f), weight = FontWeight.Bold, letterSpacing = 2.2.sp)
        }
    }
}
