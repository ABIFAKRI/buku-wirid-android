package com.nurulhayah.wirid.ui

import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.background
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class StatusPembaruan { TIDAK_ADA, MENGUNDUH, SIAP, GAGAL }

/** Keadaan pembaruan dari Google Play. [bagian] 0..1: seberapa banyak yang sudah diunduh. */
data class InfoPembaruan(val status: StatusPembaruan = StatusPembaruan.TIDAK_ADA, val bagian: Float = 0f)

/**
 * Pemberitahuan kecil di beranda selama versi baru dari Google Play diunduh, siap dipasang, atau gagal diunduh.
 * Pemasangan baru berjalan setelah tombolnya ditekan, karena memasang berarti aplikasi dibuka ulang.
 */
@Composable
fun UpdateBanner(info: InfoPembaruan, boleh: Boolean, bottomPad: Dp, onUpdate: () -> Unit) {
    // Kabar gagal cukup sebentar; pembaruan ditawarkan lagi saat aplikasi dibuka berikutnya.
    var lewat by remember(info.status) { mutableStateOf(false) }
    LaunchedEffect(info.status) {
        if (info.status == StatusPembaruan.GAGAL) {
            delay(12_000)
            lewat = true
        }
    }
    val tampil = boleh && !lewat && info.status != StatusPembaruan.TIDAK_ADA
    // Isi terakhir tetap digambar selama animasi menghilang.
    var isi by remember { mutableStateOf(info) }
    if (info.status != StatusPembaruan.TIDAK_ADA && isi != info) isi = info
    val a by animateFloatAsState(if (tampil) 1f else 0f, tween(420))
    if (a == 0f) return
    val p = LocalPalette.current
    val maju by animateFloatAsState(isi.bagian, tween(300))
    Box(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, bottom = bottomPad), contentAlignment = Alignment.BottomCenter) {
        Row(
            Modifier
                .widthIn(max = 420.dp)
                .graphicsLayer {
                    alpha = a
                    translationY = (1f - a) * 24.dp.toPx()
                }
                .swallowClicks()
                .glass(p, RoundedCornerShape(24.dp), solid = 0.98f)
                .heightIn(min = 62.dp)
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LogoLentera(34.dp)
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                when (isi.status) {
                    StatusPembaruan.MENGUNDUH -> {
                        T("Mengunduh versi baru, ${(isi.bagian * 100).roundToInt()}%", 13.5.sp, p.ink, weight = FontWeight.Bold, maxLines = 1)
                        Box(Modifier.padding(top = 8.dp).fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)).background(p.hair)) {
                            Box(Modifier.fillMaxHeight().fillMaxWidth(maju).clip(RoundedCornerShape(4.dp)).background(p.accent))
                        }
                    }
                    StatusPembaruan.GAGAL -> {
                        T("Pembaruan gagal", 13.5.sp, p.ink, weight = FontWeight.Bold, maxLines = 1)
                        T("Periksa sambungan internet", 11.5.sp, p.ink2, maxLines = 1)
                    }
                    else -> {
                        T("Versi baru siap", 13.5.sp, p.ink, weight = FontWeight.Bold, maxLines = 1)
                        T("Dibuka ulang sebentar", 11.5.sp, p.ink2, maxLines = 1)
                    }
                }
            }
            when (isi.status) {
                StatusPembaruan.SIAP -> PillButton("Pasang", primary = true, onClick = onUpdate)
                StatusPembaruan.GAGAL -> PillButton("Coba lagi", primary = true, onClick = onUpdate)
                else -> {}
            }
        }
    }
}
