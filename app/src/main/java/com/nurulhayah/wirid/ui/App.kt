package com.nurulhayah.wirid.ui

import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

const val FS_MIN = 20
const val FS_MAX = 40
const val FS_AWAL = 26

/** Tablet dibaca dari jarak lebih jauh, jadi hurufnya mulai lebih besar dan bisa lebih besar lagi. */
const val FS_MAX_TABLET = 56
const val FS_AWAL_TABLET = 32
const val WEB_URL = "https://www.nurulhayah.com"

/** Keadaan awal; dipakai pratinjau untuk membuka layar tertentu. sheet: 0 tidak ada, 1 tasbih, 2 kiblat, 3 tentang. */
class Initial(val open: Int = -1, val sheet: Int = 0, val tasbihTarget: Int = 33, val tasbihCount: Int = 0, val tasbihFixed: Boolean = false, val scroll: Int = 0)

private const val KUNCI_TEMA = "mode_tema"

private val Ease = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

@Composable
fun WiridApp(
    platform: WiridPlatform, systemDark: Boolean, insets: PaddingValues, initial: Initial = Initial(), showIntro: Boolean = true,
    update: InfoPembaruan = InfoPembaruan(), onUpdate: () -> Unit = {},
) {
    // Kunci "tema" milik versi 1.0 dan 1.1 sengaja tidak dibaca: di sana sekali tombolnya ditekan, tema terkunci selamanya.
    var modeTema by remember { mutableStateOf(ModeTema.dari(platform.getInt(KUNCI_TEMA, 0))) }
    var fsPref by remember { mutableStateOf(platform.getInt("huruf", 0)) }   // 0 belum pernah dipilih pengguna
    var last by remember { mutableStateOf(platform.getInt("terakhir", -1)) }
    var open by rememberSaveable { mutableStateOf(initial.open) }
    var sheet by rememberSaveable { mutableStateOf(initial.sheet) }
    var intro by rememberSaveable { mutableStateOf(showIntro) }   // layar pembuka, sekali tiap aplikasi dibuka
    var query by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableStateOf("semua") }
    val tasbih = rememberSaveable(saver = TasbihState.Saver) { TasbihState(initial.tasbihCount, initial.tasbihTarget, initial.tasbihFixed) }
    var chapters by remember { mutableStateOf<List<List<Blok>>?>(null) }
    var firstRun by remember { mutableStateOf(true) }

    val dark = modeTema.gelap(systemDark)
    val palette = if (dark) DarkPalette else LightPalette

    LaunchedEffect(dark) { platform.setDark(dark) }
    // Layar tidak mati sendiri saat membaca bab atau menghitung tasbih (permintaan Abi).
    val layarNyala = sheet == 1 || (sheet == 0 && open >= 0)
    LaunchedEffect(layarNyala) { platform.setLayarNyala(layarNyala) }
    LaunchedEffect(Unit) {
        chapters = withContext(Dispatchers.Default) { parseChapters(platform.loadText()) }
        delay(900)
        firstRun = false
    }

    val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = initial.scroll)
    val top = insets.calculateTopPadding()
    val bottom = insets.calculateBottomPadding()
    // Lubang kamera atau bilah navigasi di sisi layar saat tablet diputar.
    val sisi = Modifier.absolutePadding(left = insets.calculateLeftPadding(LayoutDirection.Ltr), right = insets.calculateRightPadding(LayoutDirection.Ltr))

    // Bacaan yang terakhir dibuka tetap digambar selama animasi menutup.
    var shownIndex by remember { mutableStateOf(if (initial.open >= 0) initial.open else 0) }
    if (open >= 0 && shownIndex != open) shownIndex = open
    val k by animateFloatAsState(if (open >= 0) 1f else 0f, tween(440, easing = Ease))

    platform.BackHandler(enabled = sheet != 0) { sheet = 0 }
    platform.BackHandler(enabled = sheet == 0 && open >= 0) { open = -1 }

    fun openBab(i: Int) {
        open = i
        last = i
        platform.putInt("terakhir", i)
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
    val tata = remember(maxWidth, maxHeight) { Tata(maxWidth, maxHeight) }
    val fsMax = if (tata.tablet) FS_MAX_TABLET else FS_MAX
    val fs = if (fsPref == 0) (if (tata.tablet) FS_AWAL_TABLET else FS_AWAL) else fsPref.coerceIn(FS_MIN, fsMax)
    CompositionLocalProvider(
        LocalTata provides tata,
        LocalPalette provides palette,
        LocalArabic provides platform.arabic,
        LocalDisplay provides platform.display,
        LocalJudul provides platform.judul,
    ) {
        Box(Modifier.fillMaxSize().background(palette.bg)) {
            Sky(animate = k == 0f && sheet == 0)

            if (k < 1f) {
                Box(Modifier.fillMaxSize().graphicsLayer {
                    val s = 1f - 0.05f * k
                    scaleX = s
                    scaleY = s
                    alpha = 1f - k
                }.then(sisi)) {
                    HomeScreen(
                        gridState = gridState, top = top, bottom = bottom,
                        query = query, onQuery = { query = it },
                        cat = cat, onCat = { cat = it },
                        photo = platform.heroPhoto,
                        lights = k == 0f && sheet == 0,
                        last = last, modeTema = modeTema, animateIn = firstRun,
                        onModeTema = {
                            modeTema = it
                            platform.putInt(KUNCI_TEMA, it.kode)
                        },
                        onOpen = { openBab(it) },
                    )
                }
            }

            if (k > 0f) {
                Box(Modifier.fillMaxSize().graphicsLayer {
                    val s = 0.94f + 0.06f * k
                    scaleX = s
                    scaleY = s
                    alpha = k
                }.background(palette.bg.copy(alpha = 0.55f)).then(sisi)) {
                    Row(Modifier.fillMaxSize()) {
                    if (tata.lebar) DaftarBacaan(current = shownIndex, top = top, bottom = bottom, onOpen = { openBab(it) })
                    Box(Modifier.weight(1f).fillMaxHeight()) { key(shownIndex) {
                        val listState = rememberLazyListState()
                        // Saat pindah bacaan lewat daftar di samping, teks yang baru muncul dengan pudar pendek.
                        val masuk = remember { Animatable(if (tata.lebar) 0f else 1f) }
                        LaunchedEffect(Unit) { masuk.animateTo(1f, tween(260)) }
                        Box(Modifier.graphicsLayer { alpha = masuk.value }) { ReaderScreen(
                            index = shownIndex,
                            blocks = chapters?.getOrNull(shownIndex),
                            listState = listState, top = top, bottom = bottom,
                            fs = fs, canShrink = fs > FS_MIN, canGrow = fs < fsMax,
                            onFs = { d ->
                                fsPref = (fs + d).coerceIn(FS_MIN, fsMax)
                                platform.putInt("huruf", fsPref)
                            },
                            onBack = { open = -1 },
                            onCount = { n ->
                                tasbih.fixed = true
                                tasbih.target = n
                                tasbih.count = 0
                                sheet = 1
                            },
                        ) }
                    } }
                    }
                }
            }

            // Layar penuh Tasbih, Kiblat, Tentang. Digambar sebelum dok supaya dok tetap di atasnya.
            // Bila dibuka dari bacaan, dok tidak tampil, jadi ruangnya tidak disisakan.
            val pad = bottom + (if (open >= 0) 28.dp else tata.ruangBawah)
            val sisiLayar = if (open >= 0) sisi else sisi.padding(start = tata.ruangDok)
            FullScreen(visible = sheet == 1, title = "Tasbih", top = top, bottomPad = pad, sisi = sisiLayar, onClose = { sheet = 0 }) { TasbihSheet(tasbih) }
            FullScreen(visible = sheet == 2, title = "Arah kiblat", top = top, bottomPad = pad, sisi = sisiLayar, onClose = { sheet = 0 }) { QiblaSheet(platform) }
            FullScreen(visible = sheet == 3, title = "Tentang kitab", top = top, bottomPad = pad, sisi = sisiLayar, onClose = { sheet = 0 }) { AboutSheet() }

            // Menu: di bawah layar HP, di kiri tengah layar tablet. Bergeser keluar saat bacaan dibuka.
            Box(
                if (tata.tablet) Modifier.fillMaxSize().then(sisi).padding(start = DOK_TEPI, top = top, bottom = bottom)
                else Modifier.fillMaxSize().padding(bottom = bottom + 16.dp),
                contentAlignment = if (tata.tablet) Alignment.CenterStart else Alignment.BottomCenter,
            ) {
                if (k < 1f && !tata.mengetik(bottom)) {
                    Dock(
                        current = when (sheet) { 1 -> 1; 2 -> 2; 3 -> 3; else -> 0 },
                        onSelect = { i ->
                            when (i) {
                                0 -> sheet = 0
                                1 -> {
                                    if (tasbih.fixed) {
                                        tasbih.fixed = false
                                        tasbih.target = 33
                                        tasbih.count = 0
                                    }
                                    sheet = 1
                                }
                                2 -> sheet = 2
                                3 -> sheet = 3
                                else -> platform.openUrl(WEB_URL)
                            }
                        },
                        modifier = Modifier.graphicsLayer {
                            if (tata.tablet) translationX = -140.dp.toPx() * k else translationY = 140.dp.toPx() * k
                            alpha = 1f - k
                        },
                    )
                }
            }

            // Pembaruan dari GitHub. Hanya di beranda, supaya tidak mengganggu bacaan dan hitungan tasbih.
            UpdateBanner(info = update, boleh = open < 0 && sheet == 0 && !tata.mengetik(bottom), bottomPad = if (tata.tablet) bottom + 20.dp else bottom + 104.dp, onUpdate = onUpdate)

            // Layar pembuka: lapisan paling atas yang memudar sendiri. Beranda di bawahnya sudah siap sejak awal.
            if (intro) SplashOverlay(onDone = { intro = false })
        }
    }
    }
}
