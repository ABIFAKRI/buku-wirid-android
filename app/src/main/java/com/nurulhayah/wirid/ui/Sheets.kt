package com.nurulhayah.wirid.ui

import androidx.compose.runtime.saveable.listSaver
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Layar penuh untuk Tasbih, Kiblat dan Tentang (permintaan Abi: satu layar penuh, bukan setengah).
 * Muncul dengan pudar dan geser pendek, transform saja. Dok bawah digambar di atasnya oleh WiridApp.
 */
@Composable
fun FullScreen(visible: Boolean, title: String, top: Dp, bottomPad: Dp, sisi: Modifier, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPalette.current
    val k by animateFloatAsState(if (visible) 1f else 0f, tween(if (visible) 420 else 260))
    if (!visible && k == 0f) return
    val tablet = LocalTata.current.tablet
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = k
                translationY = 22.dp.toPx() * (1f - k)
            }
            .background(Brush.linearGradient(listOf(p.bg, p.bg2)))
            .swallowClicks(),
    ) {
        // Dua semburat warna lembut, digambar sekali.
        Canvas(Modifier.fillMaxSize()) {
            val r = size.maxDimension * 0.7f
            val a = Offset(size.width * 0.9f, 0f)
            drawCircle(Brush.radialGradient(listOf(p.accent.copy(alpha = 0.16f), Color.Transparent), center = a, radius = r), r, a)
            val b = Offset(0f, size.height)
            drawCircle(Brush.radialGradient(listOf(p.gold.copy(alpha = 0.13f), Color.Transparent), center = b, radius = r), r, b)
        }
        Column(Modifier.fillMaxSize().then(sisi).padding(top = top + 12.dp, start = if (tablet) 24.dp else 20.dp, end = if (tablet) 24.dp else 20.dp)) {
            Box(Modifier.fillMaxWidth().height(44.dp)) {
                RoundButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterStart)) { LineIcon(Ic.BACK, p.ink, Modifier.size(22.dp)) }
                T(title, if (tablet) 21.sp else 18.sp, p.ink, Modifier.align(Alignment.Center), weight = FontWeight.ExtraBold)
            }
            // Isi di tengah layar bila muat; bila lebih panjang dari layar, digulir.
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 18.dp, bottom = bottomPad),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    content = content,
                )
            }
        }
    }
}

/** Lingkaran dan keterangannya: bertumpuk di layar tegak, berdampingan di tablet mendatar. */
@Composable
private fun DuaSisi(lingkaran: @Composable () -> Unit, keterangan: @Composable ColumnScope.() -> Unit) {
    val tata = LocalTata.current
    if (tata.lebar) {
        Row(horizontalArrangement = Arrangement.spacedBy(64.dp), verticalAlignment = Alignment.CenterVertically) {
            lingkaran()
            Column(Modifier.width(360.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp), content = keterangan)
        }
    } else {
        lingkaran()
        Column(Modifier.widthIn(max = 480.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp), content = keterangan)
    }
}

/* ---------------- Tasbih ---------------- */

class TasbihState(count: Int, target: Int, fixed: Boolean) {
    var count by mutableStateOf(count)
    var target by mutableStateOf(target)   // 0 = hitungan bebas
    var fixed by mutableStateOf(fixed)     // true bila dibuka dari "(×N)" di dalam bacaan

    companion object {
        /** Hitungan tidak hilang bila Android membuat ulang layarnya. */
        val Saver = listSaver<TasbihState, Any>(
            save = { listOf(it.count, it.target, it.fixed) },
            restore = { TasbihState(it[0] as Int, it[1] as Int, it[2] as Boolean) },
        )
    }
}

@Composable
fun ColumnScope.TasbihSheet(state: TasbihState) {
    val p = LocalPalette.current
    val haptic = LocalHapticFeedback.current
    val done = state.target > 0 && state.count >= state.target
    val frac by animateFloatAsState(
        if (state.target > 0) (state.count.toFloat() / state.target).coerceIn(0f, 1f) else 0f,
        spring(dampingRatio = 0.8f, stiffness = 300f),
    )
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(state.count) {
        if (state.count > 0) {
            pulse.snapTo(0f)
            pulse.animateTo(1f, tween(520))
        }
    }
    val tata = LocalTata.current
    val besar = tata.lingkaran(hp = 276.dp)
    val petunjuk = @Composable { T(
        when {
            done -> "Selesai, ${state.target} kali."
            state.fixed -> "Hitungan dari bacaan: ${state.target} kali. Ketuk lingkaran tiap satu bacaan."
            else -> "Ketuk lingkaran tiap satu bacaan."
        },
        if (tata.tablet) 16.sp else 14.sp, p.ink2, align = TextAlign.Center, lineHeight = if (tata.tablet) 23.sp else 20.sp,
    ) }
    if (!tata.lebar) petunjuk()
    val ringColor = if (done) p.gold else p.accent
    DuaSisi(lingkaran = { Box(
        Modifier
            .size(besar)
            .pressable(scaleTo = 0.94f) {
                if (!(state.target > 0 && state.count >= state.target)) {
                    state.count++
                    haptic.performHapticFeedback(
                        if (state.target > 0 && state.count >= state.target) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                    )
                }
            }
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(p.glassStrong, p.glass)))
            .border(1.dp, p.line, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize().padding(10.dp)) {
            val w = 6.dp.toPx()
            drawArc(p.hair, 0f, 360f, false, style = Stroke(w))
            if (frac > 0f) drawArc(ringColor, -90f, 360f * frac, false, style = Stroke(w, cap = StrokeCap.Round))
            val k = pulse.value
            if (k < 1f) drawCircle(ringColor.copy(alpha = 0.5f * (1f - k)), radius = size.minDimension / 2f * (0.86f + 0.14f * k), style = Stroke(2.dp.toPx()))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            T(state.count.toString(), if (tata.tablet) 92.sp else 76.sp, p.ink, weight = FontWeight.ExtraBold)
            T(if (state.target > 0) "dari ${state.target}" else "hitungan bebas", if (tata.tablet) 16.sp else 14.sp, p.ink2, weight = FontWeight.SemiBold)
        }
    } }) {
    if (tata.lebar) petunjuk()
    if (!state.fixed) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (n in listOf(33, 100, 0)) {
                Chip(if (n == 0) "Bebas" else n.toString(), selected = state.target == n) {
                    state.target = n
                    state.count = 0
                }
            }
        }
    }
    PillButton("Ulang dari nol", primary = false, onClick = { state.count = 0 })
    }
}

/* ---------------- Arah kiblat ---------------- */

@Composable
fun ColumnScope.QiblaSheet(platform: WiridPlatform) {
    val p = LocalPalette.current
    val haptic = LocalHapticFeedback.current
    var lat by remember { mutableStateOf(PONDOK_LAT) }
    var lon by remember { mutableStateOf(PONDOK_LON) }
    var fromPhone by remember { mutableStateOf(false) }
    var hasCompass by remember { mutableStateOf(true) }
    val heading = remember { mutableStateOf(0f) }
    val bearing = remember(lat, lon) { qiblaBearing(lat, lon).toFloat() }

    DisposableEffect(lat, lon) {
        val stop = platform.startCompass(lat, lon) { h ->
            // Perhalus gerak jarum lewat jalur sudut terpendek.
            heading.value = heading.value + angleDiff(h, heading.value) * 0.22f
        }
        hasCompass = stop != null
        onDispose { stop?.invoke() }
    }
    val aligned by remember(bearing) { derivedStateOf { hasCompass && abs(angleDiff(bearing, heading.value)) < 3f } }
    LaunchedEffect(aligned) { if (aligned) haptic.performHapticFeedback(HapticFeedbackType.LongPress) }

    val tata = LocalTata.current
    val besar = tata.lingkaran(hp = 296.dp)
    val huruf = if (tata.tablet) 16.sp else 14.sp
    val baris = if (tata.tablet) 23.sp else 20.sp
    val needle = if (aligned) p.accent else p.gold
    DuaSisi(lingkaran = { Box(
        Modifier.size(besar).clip(CircleShape).background(Brush.radialGradient(listOf(p.glassStrong, p.glass))).border(1.dp, p.line, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        // Piringan kompas: berputar melawan arah HP sehingga U selalu menunjuk utara.
        Box(Modifier.fillMaxSize().graphicsLayer { rotationZ = -heading.value }) {
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension / 2f
                for (i in 0 until 72) {
                    val major = i % 6 == 0
                    rotate(i * 5f, c) {
                        drawLine(
                            if (major) p.ink else p.ink2.copy(alpha = 0.55f),
                            Offset(c.x, c.y - r + 10.dp.toPx()),
                            Offset(c.x, c.y - r + (if (major) 20 else 15).dp.toPx()),
                            strokeWidth = (if (major) 2.4f else 1.2f).dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
            T("U", 15.sp, p.accent, Modifier.align(Alignment.TopCenter).padding(top = 28.dp), weight = FontWeight.ExtraBold)
            T("S", 15.sp, p.ink2, Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp), weight = FontWeight.ExtraBold)
            T("T", 15.sp, p.ink2, Modifier.align(Alignment.CenterEnd).padding(end = 32.dp), weight = FontWeight.ExtraBold)
            T("B", 15.sp, p.ink2, Modifier.align(Alignment.CenterStart).padding(start = 32.dp), weight = FontWeight.ExtraBold)
        }
        // Jarum kiblat dengan tanda Ka'bah di ujungnya.
        Canvas(Modifier.fillMaxSize().graphicsLayer { rotationZ = bearing - heading.value }) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f
            drawLine(p.hair, c, Offset(c.x, c.y + r * 0.46f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            drawLine(needle, c, Offset(c.x, c.y - r * 0.5f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            val k = 24.dp.toPx()
            val topLeft = Offset(c.x - k / 2f, c.y - r * 0.5f - k)
            drawRoundRect(p.ink, topLeft, Size(k, k), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()))
            drawLine(p.gold, Offset(topLeft.x, topLeft.y + k * 0.32f), Offset(topLeft.x + k, topLeft.y + k * 0.32f), strokeWidth = 2.4.dp.toPx())
            drawCircle(needle, 6.dp.toPx(), c)
        }
    }
    }) {
    T(formatDeg(bearing), if (tata.tablet) 48.sp else 40.sp, p.ink, weight = FontWeight.ExtraBold)
    T(
        if (fromPhone) "Dari utara, searah jarum jam. Dihitung dari lokasi ${platform.alat}." else "Dari utara, searah jarum jam. Dihitung untuk $PONDOK_NAMA.",
        huruf, p.ink2, align = TextAlign.Center, lineHeight = baris,
    )
    T(
        when {
            !hasCompass -> "${platform.alat.replaceFirstChar { it.uppercase() }} ini tidak punya sensor kompas. Pakai angka derajat di atas dengan kompas lain."
            aligned -> "${platform.alat.replaceFirstChar { it.uppercase() }} sudah menghadap kiblat."
            else -> "Letakkan ${platform.alat} mendatar, lalu putar badan sampai tanda Ka'bah berada di atas. Jauhkan dari logam dan magnet."
        },
        huruf, if (aligned) p.accent else p.ink2, align = TextAlign.Center, lineHeight = baris,
        weight = if (aligned) FontWeight.Bold else FontWeight.Normal,
    )
    if (!fromPhone) {
        PillButton("Pakai lokasi ${platform.alat}", primary = true, onClick = {
            platform.requestLocation { la, lo ->
                lat = la
                lon = lo
                fromPhone = true
            }
        })
    }
    }
}

/** 294.94 menjadi "294,9°" (koma desimal, cara tulis Indonesia). */
fun formatDeg(v: Float): String {
    val t = (v * 10f).roundToInt()
    return "${t / 10},${t % 10}\u00B0"
}

/* ---------------- Tentang kitab ---------------- */

@Composable
fun ColumnScope.AboutSheet() {
    val p = LocalPalette.current
    val k = if (LocalTata.current.tablet) 1.25f else 1f
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        WiridData.sampul.forEachIndexed { i, line ->
            if (i == 5 || i == 8 || i == 10) Spacer(Modifier.height(10.dp))
            if (i == 0) {
                BasicText(arNum(line), Modifier.fillMaxWidth(), style = arabicStyle(34f * k, p.accent, weight = FontWeight.Bold, align = TextAlign.Center, family = LocalDisplay.current, lineFactor = 1.6f))
            } else {
                BasicText(arNum(line), Modifier.fillMaxWidth(), style = arabicStyle(19f * k, p.ink, align = TextAlign.Center, lineFactor = 1.9f))
            }
        }
    }
}
