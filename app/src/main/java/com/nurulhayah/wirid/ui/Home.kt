package com.nurulhayah.wirid.ui

import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.State
import kotlin.math.PI
import kotlin.math.sin
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    gridState: LazyGridState,
    top: Dp,
    bottom: Dp,
    query: String,
    onQuery: (String) -> Unit,
    cat: String,
    onCat: (String) -> Unit,
    last: Int,
    photo: ImageBitmap?,
    lights: Boolean,
    dark: Boolean,
    animateIn: Boolean,
    onToggleTheme: () -> Unit,
    onOpen: (Int) -> Unit,
) {
    val p = LocalPalette.current
    val bab = WiridData.bab
    val shown = remember(query, cat) {
        val q = bare(query.trim())
        bab.indices.filter { i ->
            val b = bab[i]
            (cat == "semua" || b.cat == cat) && (q.isEmpty() || bare(b.id).contains(q) || bare(b.ar).contains(q))
        }
    }
    val chipScroll = rememberScrollState()
    val tata = LocalTata.current
    val mengetik = tata.mengetik(bottom)
    val density = LocalDensity.current
    // Deretan kelompok dianggap menempel begitu barisnya di dalam daftar naik 8 dp melewati tempat asalnya.
    val pinned by remember(density, tata.lebar, mengetik) {
        derivedStateOf {
            val info = gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == "kelompok" }
            if (info != null) info.offset.y <= -with(density) { 8.dp.roundToPx() } else gridState.firstVisibleItemIndex > (if (mengetik) 0 else if (tata.lebar) 1 else 2)
        }
    }
    val pin by animateFloatAsState(if (pinned) 1f else 0f, tween(220))
    BoxWithConstraints(Modifier.fillMaxSize()) {
    // Di layar besar isi berada di tengah dengan lebar terbatas; di HP tepinya tetap 16 dp.
    val tepi = if (tata.tablet) ((maxWidth - tata.ruangDok - ISI_MAKS) / 2).coerceAtLeast(24.dp) else 16.dp
    val jarak = if (tata.tablet) 14.dp else 10.dp
    val lebarKelompok = maxWidth * 0.62f
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = if (tata.tablet) 216.dp else 150.dp),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = tata.ruangDok + tepi, end = tepi, top = top + 16.dp, bottom = bottom + (if (mengetik) 16.dp else tata.ruangBawah)),
        verticalArrangement = Arrangement.spacedBy(jarak),
        horizontalArrangement = Arrangement.spacedBy(jarak),
    ) {
        if (!mengetik) item(key = "hero", span = { GridItemSpan(maxLineSpan) }) {
            Hero(photo = photo, lights = lights, last = last, dark = dark, onToggleTheme = onToggleTheme, onOpen = onOpen)
        }
        // Di tablet mendatar pencarian dan kelompok sebaris, supaya lebih banyak bacaan langsung terlihat.
        if (!tata.lebar) item(key = "cari", span = { GridItemSpan(maxLineSpan) }) {
            SearchField(query, onQuery)
        }
        item(key = "kelompok", span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (tata.lebar) {
                Box(Modifier.weight(1f)) { SearchField(query, onQuery) }
                Spacer(Modifier.width(jarak))
            }
            Row((if (tata.lebar) Modifier.widthIn(max = lebarKelompok) else Modifier.fillMaxWidth()).graphicsLayer { alpha = 1f - pin }.horizontalScroll(chipScroll), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for ((key, label) in WiridData.kategori) Chip(label, selected = cat == key) { onCat(key) }
            }
            }
        }
        if (shown.isEmpty()) {
            item(key = "kosong", span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth().glass(p, RoundedCornerShape(24.dp)).padding(horizontal = 20.dp, vertical = 28.dp), contentAlignment = Alignment.Center) {
                    T("Tidak ada bacaan yang cocok. Coba kata lain atau pilih Semua.", 15.sp, p.ink2, align = TextAlign.Center)
                }
            }
        }
        itemsIndexed(shown, key = { _, i -> i }) { pos, i ->
            Tile(index = i, pos = pos, animateIn = animateIn && pos < (if (tata.tablet) 20 else 10), onOpen = onOpen)
        }
    }
        // Salinan deretan kelompok yang menempel di atas saat daftar digulir (permintaan Abi).
        if (pin > 0f) {
            val shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            Box(
                Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = pin }
                    .clip(shape)
                    .background(p.bg.copy(alpha = 0.94f))
                    .border(1.dp, p.line, shape)
                    .swallowClicks()
                    .padding(top = top + 8.dp, bottom = 8.dp),
            ) {
                Row(Modifier.fillMaxWidth().horizontalScroll(chipScroll).padding(start = tata.ruangDok + tepi, end = tepi), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for ((key, label) in WiridData.kategori) Chip(label, selected = cat == key) { onCat(key) }
                }
            }
        }
    }
}

/**
 * Cahaya di belakang foto: tiga bola cahaya yang membesar-mengecil dan bergeser pelan, dan lima kerlip kecil.
 * Yang berubah hanya skala, geser dan alpha di graphicsLayer, jadi tidak ada penyusunan ulang layar.
 */
@Composable
private fun BoxScope.HeroLights(photoW: Dp, photoH: Dp, animate: Boolean) {
    val p = LocalPalette.current
    var a: State<Float>? = null
    var b: State<Float>? = null
    var c: State<Float>? = null
    var w: State<Float>? = null
    if (animate) {
        val t = rememberInfiniteTransition()
        a = t.animateFloat(0f, 1f, infiniteRepeatable(tween(9000, easing = FastOutSlowInEasing), RepeatMode.Reverse))
        b = t.animateFloat(0f, 1f, infiniteRepeatable(tween(12000, easing = FastOutSlowInEasing), RepeatMode.Reverse))
        c = t.animateFloat(0f, 1f, infiniteRepeatable(tween(15000, easing = FastOutSlowInEasing), RepeatMode.Reverse))
        w = t.animateFloat(0f, 1f, infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart))
    }
    fun brush(color: Color) = Brush.radialGradient(listOf(color, Color.Transparent))
    Box(Modifier.align(Alignment.BottomEnd).offset(x = photoW * 0.08f, y = photoH * 0.12f).size(photoH * 1.1f).graphicsLayer {
        val k = a?.value ?: 0.5f
        val s = 0.93f + 0.15f * k
        scaleX = s
        scaleY = s
        alpha = 0.20f + 0.16f * k
    }.background(brush(p.accent), CircleShape))
    Box(Modifier.align(Alignment.BottomEnd).offset(x = -(photoW * 0.55f), y = -(photoH * 0.16f)).size(photoH * 0.8f).graphicsLayer {
        val k = b?.value ?: 0.5f
        translationX = (9f - 20f * k).dp.toPx()
        translationY = (7f - 15f * k).dp.toPx()
        val s = 0.9f + 0.2f * k
        scaleX = s
        scaleY = s
        alpha = 0.14f + 0.18f * k
    }.background(brush(p.gold), CircleShape))
    Box(Modifier.align(Alignment.BottomEnd).offset(x = -(photoW * 0.02f), y = -(photoH * 0.56f)).size(photoH * 0.62f).graphicsLayer {
        val k = c?.value ?: 0.5f
        translationX = (-7f + 15f * k).dp.toPx()
        translationY = (8f - 15f * k).dp.toPx()
        val s = 1.06f - 0.14f * k
        scaleX = s
        scaleY = s
        alpha = 0.10f + 0.16f * k
    }.background(brush(p.accent), CircleShape))
    // Kerlip: (jarak dari kanan, jarak dari bawah) sebagai bagian dari lebar dan tinggi foto, ukuran dp, geser fase.
    val dots = remember { listOf(floatArrayOf(1.6f, 0.46f, 8f, 0f), floatArrayOf(1.3f, 0.95f, 6f, 0.2f), floatArrayOf(0.1f, 1.05f, 9f, 0.42f), floatArrayOf(1.02f, 0.15f, 6f, 0.63f), floatArrayOf(0.66f, 1.14f, 7f, 0.81f)) }
    dots.forEachIndexed { i, d ->
        Box(Modifier.align(Alignment.BottomEnd).offset(x = -(photoW * d[0]), y = -(photoH * d[1])).size(d[2].dp).graphicsLayer {
            val ph = ((w?.value ?: 0.25f) + d[3]) % 1f
            val k = sin(PI.toFloat() * ph).let { it * it }
            alpha = 0.85f * k
            translationY = (7f - 16f * k).dp.toPx()
            val s = 0.6f + 0.4f * k
            scaleX = s
            scaleY = s
        }.background(brush(if (i == 2 || i == 3) p.accent else p.gold), CircleShape))
    }
}

@Composable
private fun Hero(photo: ImageBitmap?, lights: Boolean, last: Int, dark: Boolean, onToggleTheme: () -> Unit, onOpen: (Int) -> Unit) {
    val p = LocalPalette.current
    val bab = WiridData.bab
    BoxWithConstraints(Modifier.fillMaxWidth().heightIn(min = 300.dp).glass(p, RoundedCornerShape(32.dp))) {
        // Di kartu sempit (HP) judul membentang penuh dan foto berdiri di bawahnya;
        // di kartu lebar foto lebih tinggi dan judul bergeser ke kirinya.
        val wide = maxWidth > 520.dp
        // Tablet mendatar: judul, keterangan dan tombol lanjut menjadi satu susunan di tengah kartu, seperti sampul kitab.
        val tengah = LocalTata.current.lebar && maxWidth > 760.dp
        val photoH = if (wide) 244.dp else 172.dp
        val photoW = if (photo != null) photoH * (photo.width.toFloat() / photo.height) else 0.dp
        val side = if (photo != null) photoW + 6.dp else 0.dp
        WiridIcon("star16", p.accent.copy(alpha = 0.13f), Color.Transparent, Modifier.align(Alignment.BottomStart).offset(x = (-46).dp, y = 58.dp).size(190.dp))
        if (photo != null) {
            // Cahaya lembut yang bergerak pelan di belakang foto, lalu fotonya, menempel di tepi bawah kartu.
            HeroLights(photoW, photoH, lights)
            Image(
                bitmap = photo,
                contentDescription = "Foto Abi Fakri",
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 8.dp).height(photoH).width(photoW),
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.High,
            )
            // Nama di bagian bawah foto: tulisan saja tanpa pelat. Jubah di foto berwarna terang, jadi hurufnya hijau tua pekat
            // dengan pendar putih tipis di sekelilingnya supaya kontras dan tetap terbaca di tema terang maupun gelap.
            // Garis tengah badan pada foto ada di 54% lebar foto, jadi tulisan digeser 4% ke kanan supaya simetris dengan badannya.
            // Jarak antarhuruf juga menambah ruang setelah huruf terakhir; ruang yang sama ditambahkan di depan supaya tetap di tengah.
            val jarak = if (wide) 2.3.sp else 1.8.sp
            Box(
                Modifier.align(Alignment.BottomEnd).offset(x = photoW * 0.04f).padding(end = 8.dp, bottom = if (wide) 16.dp else 11.dp).width(photoW),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    "ABI FAKRI",
                    Modifier.padding(start = with(LocalDensity.current) { jarak.toDp() }),
                    style = TextStyle(
                        color = Color(0xFF04302B), fontFamily = LocalNama.current, fontWeight = FontWeight.Bold,
                        fontSize = if (wide) 14.5.sp else 12.sp, letterSpacing = jarak,
                        shadow = Shadow(color = Color(0xF2FFFFFF), offset = Offset(0f, 0f), blurRadius = 9f),
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 20.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                // Ikon aplikasi sebagai identitas, setinggi tombol tema supaya seimbang.
                LogoLentera(40.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    T("NURUL HAYAH 4", 12.sp, p.ink2, weight = FontWeight.Bold, letterSpacing = 1.7.sp, maxLines = 1)
                    T("Cigedang - Kuningan", 11.5.sp, p.ink2.copy(alpha = 0.85f), weight = FontWeight.SemiBold, maxLines = 1)
                }
                RoundButton(onClick = onToggleTheme) {
                    LineIcon(if (dark) Ic.SUN else Ic.MOON, p.ink, Modifier.size(22.dp))
                }
            }
            BasicText(
                arNum(WiridData.sampul[0]),
                Modifier.fillMaxWidth().padding(top = if (tengah) 0.dp else 6.dp, start = if (tengah) side else 0.dp, end = if (wide) side else 0.dp),
                style = arabicStyle(if (tengah) 66f else if (wide) 54f else 46f, p.accent, weight = FontWeight.Bold, align = if (tengah) TextAlign.Center else TextAlign.Right, family = LocalDisplay.current, lineFactor = 1.5f),
            )
            T(
                "Bacaan harian santri", if (tengah) 18.sp else 15.sp, p.ink,
                if (tengah) Modifier.fillMaxWidth().padding(horizontal = side) else Modifier.padding(top = 6.dp, end = if (wide) side else (side - 36.dp).coerceAtLeast(0.dp)),
                weight = FontWeight.SemiBold, align = if (tengah) TextAlign.Center else TextAlign.Start,
            )
            Column(
                Modifier.fillMaxWidth().padding(start = if (tengah) side else 0.dp, end = side),
                horizontalAlignment = if (tengah) Alignment.CenterHorizontally else Alignment.Start,
            ) {
                T("${bab.size} bacaan, dari ${bab.first().id} sampai ${bab.last().id}", if (tengah) 14.sp else 13.sp, p.ink2, Modifier.padding(top = 4.dp), align = if (tengah) TextAlign.Center else TextAlign.Start, lineHeight = 19.sp)
                if (last in bab.indices) {
                    Row(
                        Modifier
                            .padding(top = 14.dp)
                            .pressable(scaleTo = 0.96f) { onOpen(last) }
                            .clip(RoundedCornerShape(50))
                            .background(p.accent)
                            .padding(start = 12.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LineIcon(Ic.PLAY, p.bg, Modifier.size(18.dp), fill = true)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            T("Lanjutkan", 14.sp, p.bg, weight = FontWeight.Bold, maxLines = 1, lineHeight = 17.sp)
                            T(bab[last].id, 11.5.sp, p.bg.copy(alpha = 0.86f), weight = FontWeight.SemiBold, maxLines = 1, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQuery: (String) -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().height(52.dp).glass(p, RoundedCornerShape(20.dp)).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LineIcon(Ic.SEARCH, p.ink2, Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = TextStyle(color = p.ink, fontSize = 16.sp),
            cursorBrush = SolidColor(p.accent),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) T("Cari bacaan", 16.sp, p.ink2)
                    inner()
                }
            },
        )
    }
}

@Composable
fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    val bg by animateColorAsState(if (selected) p.ink else p.glass)
    val fg by animateColorAsState(if (selected) p.bg else p.ink2)
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .height(44.dp)
            .pressable(scaleTo = 0.94f, onClick = onClick)
            .clip(shape)
            .background(bg)
            .border(1.dp, if (selected) Color.Transparent else p.line, shape)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        T(label, 14.sp, fg, weight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun Tile(index: Int, pos: Int, animateIn: Boolean, onOpen: (Int) -> Unit) {
    val p = LocalPalette.current
    val b = WiridData.bab[index]
    val c = p.cat(b.cat)
    val appear = remember { Animatable(if (animateIn) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (appear.value < 1f) {
            delay(pos * 26L)
            appear.animateTo(1f, tween(460))
        }
    }
    // Tombol ringkas: lencana ikon dan judul Indonesia di baris atas, nomor dan judul Arab selebar tombol di baris bawah.
    val shape = RoundedCornerShape(22.dp)
    val tablet = LocalTata.current.tablet
    Column(
        Modifier
            .fillMaxWidth()
            .height(if (tablet) 122.dp else 104.dp)
            .graphicsLayer {
                val a = appear.value
                alpha = a
                translationY = (1f - a) * 18.dp.toPx()
            }
            .pressable { onOpen(index) }
            .glass(p, shape)
            .padding(start = if (tablet) 14.dp else 11.dp, end = if (tablet) 14.dp else 11.dp, top = if (tablet) 12.dp else 10.dp, bottom = 8.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(if (tablet) 60.dp else 52.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(if (tablet) 46.dp else 38.dp).clip(RoundedCornerShape(13.dp)).background(c.copy(alpha = 0.15f)).border(1.dp, p.line, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                WiridIcon(b.icon, c, p.gold, Modifier.size(if (tablet) 29.dp else 24.dp))
            }
            T(b.id, if (tablet) 15.sp else 13.sp, p.ink, Modifier.weight(1f).padding(start = if (tablet) 11.dp else 8.dp), weight = FontWeight.Bold, maxLines = 3, lineHeight = if (tablet) 19.sp else 16.sp)
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            T(if (index < 9) "0${index + 1}" else "${index + 1}", if (tablet) 12.5.sp else 11.sp, p.ink2.copy(alpha = 0.75f), weight = FontWeight.Bold)
            if (b.ar.isNotEmpty()) {
                BasicText(
                    arNum(b.ar),
                    Modifier.weight(1f).padding(start = 8.dp),
                    style = arabicStyle(if (tablet) 16f else 13.5f, p.ink2, family = LocalJudul.current, lineFactor = if (tablet) 2.3f else 1.9f)
                        // Tanpa pemangkasan tinggi baris: judul panjang yang dipotong "..." tidak kehilangan harakat bawahnya.
                        .copy(lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)),
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
    }
}
