package com.nurulhayah.wirid.ui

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
const val WEB_URL = "https://www.nurulhayah.com"

/** Keadaan awal; dipakai pratinjau untuk membuka layar tertentu. sheet: 0 tidak ada, 1 tasbih, 2 kiblat, 3 tentang. */
class Initial(val open: Int = -1, val sheet: Int = 0, val tasbihTarget: Int = 33, val tasbihCount: Int = 0, val tasbihFixed: Boolean = false, val scroll: Int = 0)

private val Ease = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

@Composable
fun WiridApp(
    platform: WiridPlatform, systemDark: Boolean, insets: PaddingValues, initial: Initial = Initial(), showIntro: Boolean = true,
    updateReady: Boolean = false, onInstallUpdate: () -> Unit = {},
) {
    var themePref by remember { mutableStateOf(platform.getInt("tema", 0)) }   // 0 ikut sistem, 1 terang, 2 gelap
    var fs by remember { mutableStateOf(platform.getInt("huruf", 26).coerceIn(FS_MIN, FS_MAX)) }
    var last by remember { mutableStateOf(platform.getInt("terakhir", -1)) }
    var open by rememberSaveable { mutableStateOf(initial.open) }
    var sheet by rememberSaveable { mutableStateOf(initial.sheet) }
    var intro by rememberSaveable { mutableStateOf(showIntro) }   // layar pembuka, sekali tiap aplikasi dibuka
    var query by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableStateOf("semua") }
    val tasbih = remember { TasbihState(initial.tasbihCount, initial.tasbihTarget, initial.tasbihFixed) }
    var chapters by remember { mutableStateOf<List<List<Blok>>?>(null) }
    var firstRun by remember { mutableStateOf(true) }

    val dark = when (themePref) { 1 -> false; 2 -> true; else -> systemDark }
    val palette = if (dark) DarkPalette else LightPalette

    LaunchedEffect(dark) { platform.setDark(dark) }
    LaunchedEffect(Unit) {
        chapters = withContext(Dispatchers.Default) { parseChapters(platform.loadText()) }
        delay(900)
        firstRun = false
    }

    val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = initial.scroll)
    val top = insets.calculateTopPadding()
    val bottom = insets.calculateBottomPadding()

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

    CompositionLocalProvider(
        LocalPalette provides palette,
        LocalArabic provides platform.arabic,
        LocalDisplay provides platform.display,
        LocalJudul provides platform.judul,
        LocalNama provides platform.nama,
    ) {
        Box(Modifier.fillMaxSize().background(palette.bg)) {
            Sky(animate = k == 0f && sheet == 0)

            if (k < 1f) {
                Box(Modifier.fillMaxSize().graphicsLayer {
                    val s = 1f - 0.05f * k
                    scaleX = s
                    scaleY = s
                    alpha = 1f - k
                }) {
                    HomeScreen(
                        gridState = gridState, top = top, bottom = bottom,
                        query = query, onQuery = { query = it },
                        cat = cat, onCat = { cat = it },
                        photo = platform.heroPhoto,
                        lights = k == 0f && sheet == 0,
                        last = last, dark = dark, animateIn = firstRun,
                        onToggleTheme = {
                            themePref = if (dark) 1 else 2
                            platform.putInt("tema", themePref)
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
                }.background(palette.bg.copy(alpha = 0.55f))) {
                    key(shownIndex) {
                        val listState = rememberLazyListState()
                        ReaderScreen(
                            index = shownIndex,
                            blocks = chapters?.getOrNull(shownIndex),
                            listState = listState, top = top, bottom = bottom,
                            fs = fs, canShrink = fs > FS_MIN, canGrow = fs < FS_MAX,
                            onFs = { d ->
                                fs = (fs + d).coerceIn(FS_MIN, FS_MAX)
                                platform.putInt("huruf", fs)
                            },
                            onBack = { open = -1 },
                            onCount = { n ->
                                tasbih.fixed = true
                                tasbih.target = n
                                tasbih.count = 0
                                sheet = 1
                            },
                        )
                    }
                }
            }

            // Layar penuh Tasbih, Kiblat, Tentang. Digambar sebelum dok supaya dok tetap di atasnya.
            val pad = if (open >= 0) bottom + 28.dp else bottom + 112.dp
            FullScreen(visible = sheet == 1, title = "Tasbih", top = top, bottomPad = pad, onClose = { sheet = 0 }) { TasbihSheet(tasbih) }
            FullScreen(visible = sheet == 2, title = "Arah kiblat", top = top, bottomPad = pad, onClose = { sheet = 0 }) { QiblaSheet(platform) }
            FullScreen(visible = sheet == 3, title = "Tentang kitab", top = top, bottomPad = pad, onClose = { sheet = 0 }) { AboutSheet() }

            // Dok bawah, turun saat bacaan dibuka.
            Box(Modifier.fillMaxSize().padding(bottom = bottom + 16.dp), contentAlignment = Alignment.BottomCenter) {
                if (k < 1f) {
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
                            translationY = 140.dp.toPx() * k
                            alpha = 1f - k
                        },
                    )
                }
            }

            // Versi baru dari Google Play sudah diunduh: tawarkan memasangnya, di atas dok.
            UpdateBanner(visible = updateReady, bottomPad = if (open >= 0) bottom + 20.dp else bottom + 104.dp, onInstall = onInstallUpdate)

            // Layar pembuka: lapisan paling atas yang memudar sendiri. Beranda di bawahnya sudah siap sejak awal.
            if (intro) SplashOverlay(onDone = { intro = false })
        }
    }
}
