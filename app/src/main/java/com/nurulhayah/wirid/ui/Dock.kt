package com.nurulhayah.wirid.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DOCK = listOf(
    "Beranda" to Ic.HOME,
    "Tasbih" to Ic.TASBIH,
    "Kiblat" to Ic.QIBLA,
    "Tentang" to Ic.ABOUT,
    "Web" to Ic.WEB,
)

/** Dok bawah: Beranda, Tasbih, Kiblat, Tentang, Web. current = butir yang sedang aktif (0..3). */
@Composable
fun Dock(current: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val w = 62.dp
    val x by animateDpAsState(w * current, spring(dampingRatio = 0.62f, stiffness = 380f))
    Box(modifier.glass(p, RoundedCornerShape(50), solid = 0.9f).padding(6.dp)) {
        Box(Modifier.offset(x = x).width(w).height(52.dp).clip(RoundedCornerShape(50)).background(p.ink))
        Row {
            DOCK.forEachIndexed { i, (label, icon) ->
                val fg by animateColorAsState(if (i == current) p.bg else p.ink2)
                Column(
                    Modifier.width(w).height(52.dp).pressable(scaleTo = 0.9f) { onSelect(i) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    LineIcon(icon, fg, Modifier.size(22.dp))
                    T(label, 11.sp, fg, Modifier.padding(top = 2.dp), weight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
