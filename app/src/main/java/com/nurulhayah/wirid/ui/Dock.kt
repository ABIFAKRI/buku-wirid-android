package com.nurulhayah.wirid.ui

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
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

/**
 * Menu utama: Beranda, Tasbih, Kiblat, Tentang, Web. current = butir yang sedang aktif (0..3).
 * Di HP mendatar di bawah layar; di tablet tegak di sisi kiri tengah.
 */
@Composable
fun Dock(current: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val tegak = LocalTata.current.tablet
    val w = if (tegak) DOK_LEBAR - 12.dp else 62.dp
    val h = if (tegak) 64.dp else 52.dp
    val geser by animateDpAsState((if (tegak) h else w) * current, spring(dampingRatio = 0.62f, stiffness = 380f))
    val luar = if (tegak) RoundedCornerShape(30.dp) else RoundedCornerShape(50)
    val dalam = if (tegak) RoundedCornerShape(24.dp) else RoundedCornerShape(50)
    val butir = @Composable {
        DOCK.forEachIndexed { i, (label, icon) ->
            val fg by animateColorAsState(if (i == current) p.bg else p.ink2)
            Column(
                Modifier.width(w).height(h).semantics { selected = i == current }.pressable(scaleTo = 0.9f) { onSelect(i) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                LineIcon(icon, fg, Modifier.size(if (tegak) 25.dp else 22.dp))
                T(label, if (tegak) 12.5.sp else 11.sp, fg, Modifier.padding(top = if (tegak) 4.dp else 2.dp), weight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
    Box(modifier.glass(p, luar, solid = 0.9f).padding(6.dp)) {
        Box(Modifier.offset(x = if (tegak) 0.dp else geser, y = if (tegak) geser else 0.dp).width(w).height(h).clip(dalam).background(p.ink))
        if (tegak) Column { butir() } else Row { butir() }
    }
}
