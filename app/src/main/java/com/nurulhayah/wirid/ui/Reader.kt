package com.nurulhayah.wirid.ui

import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.drawWithContent
import kotlin.math.roundToInt
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Layar bacaan: judul, lalu teks Arab apa adanya dari berkas. Tanpa tombol sebelumnya atau berikutnya (permintaan Abi). */
@Composable
fun ReaderScreen(
    index: Int,
    blocks: List<Blok>?,
    listState: LazyListState,
    top: Dp,
    bottom: Dp,
    fs: Int,
    canShrink: Boolean,
    canGrow: Boolean,
    onFs: (Int) -> Unit,
    onBack: () -> Unit,
    onCount: (Int) -> Unit,
) {
    val p = LocalPalette.current
    val b = WiridData.bab[index]
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Kolom baca di tengah dengan lebar terbatas di tablet; di HP tepinya tetap 20 dp.
        val tepi = ((maxWidth - KOLOM_BACA) / 2).coerceAtLeast(20.dp)
        JagaTempatBaca(listState, siap = blocks != null, maxWidth, fs)
        // Daftar baru dipasang setelah teks termuat: daftar yang masih kosong akan menghapus posisi gulir yang dipulihkan.
        if (blocks == null) {
            T("Memuat bacaan", 15.sp, p.ink2, Modifier.fillMaxWidth().padding(top = top + 124.dp), align = TextAlign.Center)
        } else LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().then(if (LocalTata.current.tablet) Modifier.pudarAtas(top + 78.dp) else Modifier),
            contentPadding = PaddingValues(start = tepi, end = tepi, top = top + 96.dp, bottom = bottom + 48.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "judul") { ReaderTitle(b) }
            itemsIndexed(blocks) { _, blok -> BlockView(blok, fs, onCount) }
        }
        // Bilah atas
        Column(Modifier.fillMaxWidth().padding(start = tepi - 4.dp, end = tepi - 4.dp, top = top + 10.dp)) {
            Row(
                Modifier.fillMaxWidth().glass(p, RoundedCornerShape(50), solid = 0.9f).padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundButton(onClick = onBack) { LineIcon(Ic.BACK, p.ink, Modifier.size(22.dp)) }
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    T(b.id, 15.sp, p.ink, weight = FontWeight.Bold, maxLines = 1)
                    T("Bacaan ${index + 1} dari ${WiridData.bab.size}", 12.sp, p.ink2, maxLines = 1)
                }
                RoundButton(onClick = { onFs(-2) }, enabled = canShrink) { T("A", 13.sp, p.ink, weight = FontWeight.ExtraBold) }
                Spacer(Modifier.width(8.dp))
                RoundButton(onClick = { onFs(2) }, enabled = canGrow) { T("A", 19.sp, p.ink, weight = FontWeight.ExtraBold) }
            }
            // Garis kemajuan baca
            Box(Modifier.padding(start = 22.dp, end = 22.dp, top = 8.dp).fillMaxWidth().height(3.dp).clip(RoundedCornerShape(3.dp)).background(p.hair)) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = readProgress(listState)
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                        }
                        .background(p.accent)
                )
            }
        }
    }
}

/**
 * Memudarkan teks di bawah bilah atas supaya tidak bertabrakan dengan jam dan baterai di layar tablet yang lebar.
 * Yang dipudarkan teksnya sendiri, jadi langit di belakangnya tetap utuh tanpa garis batas.
 */
private fun Modifier.pudarAtas(tinggi: Dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val h = tinggi.toPx()
        drawRect(
            Brush.verticalGradient(0f to Color.Transparent, 0.45f to Color.Black.copy(alpha = 0.06f), 1f to Color.Black, startY = 0f, endY = h),
            size = Size(size.width, h), blendMode = BlendMode.DstIn,
        )
    }

/** Bacaan teratas dan seberapa jauh (0..1) ia sudah digulir. */
private class TempatBaca(val index: Int, val bagian: Float)

/**
 * Menjaga tempat baca saat lebar kolom berubah (tablet diputar) atau ukuran huruf diganti.
 * Satu paragraf bisa sepanjang banyak layar, jadi jarak gulir dalam piksel tidak lagi menunjuk kalimat yang sama.
 */
@Composable
private fun JagaTempatBaca(state: LazyListState, siap: Boolean, lebar: Dp, fs: Int) {
    val catatan = remember { arrayOfNulls<TempatBaca>(1) }
    LaunchedEffect(state, siap, lebar, fs) {
        if (!siap) return@LaunchedEffect
        withFrameNanos { }
        catatan[0]?.let { t ->
            state.scrollToItem(t.index)
            val item = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == t.index }
            if (item != null) state.scrollToItem(t.index, (item.size * t.bagian).roundToInt())
        }
        snapshotFlow {
            val i = state.firstVisibleItemIndex
            val ukuran = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == i }?.size ?: 0
            if (ukuran > 0) TempatBaca(i, state.firstVisibleItemScrollOffset.toFloat() / ukuran) else null
        }.collect { if (it != null) catatan[0] = it }
    }
}

/** Kemajuan baca 0..1 dari posisi gulir daftar. Dibaca di lapisan gambar, tidak memicu susun ulang. */
private fun readProgress(state: LazyListState): Float {
    val info = state.layoutInfo
    val total = info.totalItemsCount
    if (total == 0) return 0f
    if (!state.canScrollForward) return if (state.canScrollBackward) 1f else 0f
    val first = info.visibleItemsInfo.firstOrNull() ?: return 0f
    val frac = if (first.size > 0) state.firstVisibleItemScrollOffset.toFloat() / first.size else 0f
    return ((state.firstVisibleItemIndex + frac) / total).coerceIn(0f, 1f)
}

@Composable
private fun ReaderTitle(b: Bab) {
    val p = LocalPalette.current
    val c = p.cat(b.cat)
    val tablet = LocalTata.current.tablet
    Column(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(if (tablet) 84.dp else 68.dp).clip(RoundedCornerShape(24.dp)).background(c.copy(alpha = 0.15f)).border(1.dp, p.line, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center,
        ) {
            WiridIcon(b.icon, c, p.gold, Modifier.size(if (tablet) 52.dp else 42.dp))
        }
        if (b.ar.isEmpty()) {
            // Berkas sumber bacaan ini tidak punya judul Arab.
            T(b.id, 22.sp, p.accent, Modifier.fillMaxWidth().padding(top = 12.dp), weight = FontWeight.ExtraBold, align = TextAlign.Center, lineHeight = 28.sp)
        } else {
            BasicText(
                arNum(b.ar),
                Modifier.fillMaxWidth().padding(top = 10.dp),
                style = arabicStyle((if (b.ar.length > 70) 16.5f else 24f) * (if (tablet) 1.35f else 1f), p.accent, align = TextAlign.Center, family = LocalJudul.current, lineFactor = 2f),
            )
            T(b.id, if (tablet) 16.sp else 13.sp, p.ink2, Modifier.padding(top = 4.dp), weight = FontWeight.SemiBold, align = TextAlign.Center)
        }
    }
}

@Composable
private fun BlockView(b: Blok, fs: Int, onCount: (Int) -> Unit) {
    val p = LocalPalette.current
    val size = fs.toFloat()
    when (b.type) {
        'v' -> Verse(b, size, onCount)
        'c' -> ArabicText(b.a, arabicStyle(size, p.ink, align = TextAlign.Center), Modifier.fillMaxWidth(), onCount)
        's' -> ArabicText(b.a, arabicStyle(size * 0.8f, p.ink2, align = TextAlign.Center), Modifier.fillMaxWidth(), onCount)
        // Bacaan sela (Manaqib): diberi bingkai bergaris emas supaya beda dari teks sekitarnya.
        'f' -> Column(Modifier.fillMaxWidth().padding(vertical = 8.dp).glass(p, RoundedCornerShape(24.dp))) {
            Box(Modifier.fillMaxWidth().height(2.dp).background(p.gold))
            ArabicText(b.a, arabicStyle(size, p.accent, weight = FontWeight.Bold, align = TextAlign.Center), Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), onCount)
            Box(Modifier.fillMaxWidth().height(2.dp).background(p.gold))
        }
        // Subjudul berhuruf Latin (berkas Bilal Tarawih).
        't' -> Column(Modifier.fillMaxWidth().padding(top = 16.dp)) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(p.hair))
            T(b.a, 17.sp, p.accent, Modifier.fillMaxWidth().padding(top = 16.dp), weight = FontWeight.ExtraBold, align = TextAlign.Center, lineHeight = 23.sp)
        }
        'n' -> ArabicText(b.a, arabicStyle(size, p.gold, weight = FontWeight.Bold, align = TextAlign.Center), Modifier.fillMaxWidth(), onCount)
        'h' -> Box(Modifier.fillMaxWidth().padding(top = 14.dp), contentAlignment = Alignment.Center) {
            ArabicText(
                b.a,
                arabicStyle(size * 0.86f, p.accent, weight = FontWeight.Bold, align = TextAlign.Center),
                Modifier.glass(p, RoundedCornerShape(18.dp)).padding(horizontal = 16.dp, vertical = 2.dp),
                onCount,
            )
        }
        'l' -> Row(Modifier.fillMaxWidth()) {
            // Dalam tata letak kiri ke kanan: teks dulu, lalu titik di sisi kanan.
            ArabicText(b.a, arabicStyle(size, p.ink), Modifier.weight(1f), onCount)
            Box(Modifier.padding(start = 10.dp, top = (size * 0.95f).dp).size(7.dp).clip(CircleShape).background(p.accent))
        }
        else -> ArabicText(b.a, arabicStyle(size, p.ink, align = TextAlign.Justify), Modifier.fillMaxWidth(), onCount)
    }
}

/**
 * Satu bait: belahan pertama, pemisah, belahan kedua.
 * Bila muat dalam satu baris, ketiganya sebaris dengan pemisah di tengah (belahan pertama di kanan).
 * Bila tidak muat, disusun tiga baris: belahan pertama, pemisah, belahan kedua. Pemisah tidak pernah di akhir.
 */
@Composable
private fun Verse(b: Blok, size: Float, onCount: (Int) -> Unit) {
    val p = LocalPalette.current
    Column(Modifier.fillMaxWidth()) {
        Layout(
            content = {
                ArabicText(b.a, arabicStyle(size, p.ink, align = TextAlign.Center), Modifier, onCount)
                if (b.sep == 'r') {
                    BasicText("\u06DE", style = arabicStyle(size, p.gold, align = TextAlign.Center, lineFactor = 1.3f))
                } else {
                    Box(Modifier.padding(vertical = 4.dp).size((size * 0.36f).dp).rotate(45f).clip(RoundedCornerShape(1.dp)).background(p.gold))
                }
                ArabicText(b.b, arabicStyle(size, p.ink, align = TextAlign.Center), Modifier, onCount)
            },
            modifier = Modifier.fillMaxWidth(),
        ) { measurables, constraints ->
            val gap = 10.dp.roundToPx()
            val maxW = constraints.maxWidth
            val wA = measurables[0].maxIntrinsicWidth(Constraints.Infinity)
            val wS = measurables[1].maxIntrinsicWidth(Constraints.Infinity)
            val wB = measurables[2].maxIntrinsicWidth(Constraints.Infinity)
            val loose = Constraints(maxWidth = maxW)
            val a = measurables[0].measure(loose)
            val s = measurables[1].measure(loose)
            val bb = measurables[2].measure(loose)
            if (wA + wS + wB + 2 * gap <= maxW) {
                // Satu baris, dibaca dari kanan: a, pemisah, b.
                val h = maxOf(a.height, s.height, bb.height)
                val total = a.width + s.width + bb.width + 2 * gap
                val left = (maxW - total) / 2
                layout(maxW, h) {
                    bb.place(left, (h - bb.height) / 2)
                    s.place(left + bb.width + gap, (h - s.height) / 2)
                    a.place(left + bb.width + gap + s.width + gap, (h - a.height) / 2)
                }
            } else {
                layout(maxW, a.height + s.height + bb.height) {
                    a.place((maxW - a.width) / 2, 0)
                    s.place((maxW - s.width) / 2, a.height)
                    bb.place((maxW - bb.width) / 2, a.height + s.height)
                }
            }
        }
        Box(Modifier.padding(top = 6.dp).fillMaxWidth().height(1.dp).background(p.hair))
    }
}

/**
 * Teks Arab dengan dua bungkus tampilan: nomor ayat "(n)" diberi warna emas,
 * dan hitungan "(×N)" menjadi pil yang membuka tasbih. Hurufnya tidak diubah.
 */
@Composable
fun ArabicText(text: String, style: TextStyle, modifier: Modifier, onCount: (Int) -> Unit) {
    val p = LocalPalette.current
    val toks = remember(text) { tokens(text) }
    val gold = p.gold
    val ann: AnnotatedString = remember(text, gold) {
        buildAnnotatedString {
            toks.forEachIndexed { i, t ->
                when (t.kind) {
                    0 -> append(arNum(t.text))
                    2 -> withStyle(SpanStyle(color = gold, fontSize = 0.74.em, fontWeight = FontWeight.Bold)) { append(arNum(t.text)) }
                    else -> appendInlineContent("c$i", arNum(t.text))
                }
            }
        }
    }
    val accent = p.accent
    val bg = p.bg
    val arabic = LocalArabic.current
    val inline: Map<String, InlineTextContent> = remember(text, accent, bg, arabic) {
        val m = HashMap<String, InlineTextContent>()
        toks.forEachIndexed { i, t ->
            if (t.kind == 1) {
                val digits = t.n.toString().length
                m["c$i"] = InlineTextContent(
                    Placeholder(width = (34 + 10 * digits).sp, height = 32.sp, placeholderVerticalAlign = PlaceholderVerticalAlign.Center)
                ) {
                    Box(
                        Modifier.fillMaxSize().padding(horizontal = 3.dp).pressable(scaleTo = 0.9f) { onCount(t.n) }.clip(RoundedCornerShape(50)).background(accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            "\u00D7" + arNum(t.n.toString()),
                            style = TextStyle(fontFamily = arabic, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = bg, textDirection = androidx.compose.ui.text.style.TextDirection.Rtl),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        m
    }
    BasicText(text = ann, modifier = modifier, style = style, inlineContent = inline)
}
