package com.nurulhayah.wirid.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush

/**
 * Langit di belakang beranda. Tiga cahaya bergeser sangat pelan; yang berubah hanya posisi lapisan,
 * gambarnya sendiri tidak digambar ulang. Di layar bacaan langit diam (animate = false) supaya hemat baterai.
 */
@Composable
fun Sky(animate: Boolean) {
    val p = LocalPalette.current
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(p.bg, p.bg2)))) {
        if (animate) {
            val t = rememberInfiniteTransition()
            val a = t.animateFloat(0f, 1f, infiniteRepeatable(tween(28000, easing = FastOutSlowInEasing), RepeatMode.Reverse))
            val b = t.animateFloat(1f, 0f, infiniteRepeatable(tween(34000, easing = FastOutSlowInEasing), RepeatMode.Reverse))
            val c = t.animateFloat(0f, 1f, infiniteRepeatable(tween(40000, easing = FastOutSlowInEasing), RepeatMode.Reverse))
            SkyBlob(p.blob1, 0.02f, 0.04f, 0.16f, 0.07f, a)
            SkyBlob(p.blob2, 1.02f, 0.46f, -0.14f, 0.06f, b)
            SkyBlob(p.blob3, 0.18f, 1.04f, 0.12f, -0.08f, c)
        } else {
            SkyBlob(p.blob1, 0.02f, 0.04f, 0f, 0f, null)
            SkyBlob(p.blob2, 1.02f, 0.46f, 0f, 0f, null)
            SkyBlob(p.blob3, 0.18f, 1.04f, 0f, 0f, null)
        }
    }
}
