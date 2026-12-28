package com.nurulhayah.wirid.ui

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

/**
 * Pemberitahuan kecil saat versi baru dari Google Play selesai diunduh di latar.
 * Muncul lembut di atas dok dan tidak menghalangi bacaan; pemasangan baru berjalan
 * setelah tombolnya ditekan, karena memasang berarti aplikasi dibuka ulang.
 */
@Composable
fun UpdateBanner(visible: Boolean, bottomPad: Dp, onInstall: () -> Unit) {
    val a by animateFloatAsState(if (visible) 1f else 0f, tween(420))
    if (a == 0f) return
    val p = LocalPalette.current
    Box(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, bottom = bottomPad), contentAlignment = Alignment.BottomCenter) {
        Row(
            Modifier
                .widthIn(max = 420.dp)
                .graphicsLayer {
                    alpha = a
                    translationY = (1f - a) * 24.dp.toPx()
                }
                .swallowClicks()
                .glass(p, RoundedCornerShape(24.dp), solid = 0.92f)
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LogoLentera(34.dp)
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                T("Versi baru siap", 13.5.sp, p.ink, weight = FontWeight.Bold, maxLines = 1)
                T("Dibuka ulang sebentar", 11.5.sp, p.ink2, maxLines = 1)
            }
            PillButton("Pasang", primary = true, onClick = onInstall)
        }
    }
}
