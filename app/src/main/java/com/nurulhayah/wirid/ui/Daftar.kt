package com.nurulhayah.wirid.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Daftar semua bacaan di samping teks, hanya di tablet mendatar: pindah bacaan tanpa kembali ke beranda. */
@Composable
fun DaftarBacaan(current: Int, top: Dp, bottom: Dp, onOpen: (Int) -> Unit) {
    val p = LocalPalette.current
    // Dibuka dengan bacaan yang aktif sudah terlihat, dengan beberapa bacaan sebelumnya di atasnya.
    val state = rememberLazyListState(initialFirstVisibleItemIndex = (current - 3).coerceAtLeast(0))
    Column(
        Modifier
            .padding(start = 16.dp, top = top + 10.dp, bottom = bottom + 16.dp)
            .width(PANEL_DAFTAR)
            .fillMaxHeight()
            .glass(p, RoundedCornerShape(28.dp)),
    ) {
        T("Daftar bacaan", 16.sp, p.ink, Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp), weight = FontWeight.ExtraBold, maxLines = 1)
        Box(Modifier.fillMaxWidth().heightIn(min = 1.dp).background(p.hair))
        LazyColumn(
            state = state,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            itemsIndexed(WiridData.bab) { i, b -> Baris(i, b, aktif = i == current) { if (i != current) onOpen(i) } }
        }
    }
}

@Composable
private fun Baris(index: Int, b: Bab, aktif: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    val c = p.cat(b.cat)
    val bg by animateColorAsState(if (aktif) p.ink else p.ink.copy(alpha = 0f))
    val fg by animateColorAsState(if (aktif) p.bg else p.ink)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .semantics { selected = aktif }
            .pressable(scaleTo = 0.97f, onClick = onClick)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(if (aktif) p.bg.copy(alpha = 0.16f) else c.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            WiridIcon(b.icon, if (aktif) p.bg else c, if (aktif) p.bg else p.gold, Modifier.size(24.dp))
        }
        T(b.id, 14.sp, fg, Modifier.weight(1f).padding(horizontal = 11.dp), weight = if (aktif) FontWeight.Bold else FontWeight.SemiBold, maxLines = 2, lineHeight = 18.sp)
        T(if (index < 9) "0${index + 1}" else "${index + 1}", 11.5.sp, fg.copy(alpha = 0.6f), Modifier.padding(end = 5.dp), weight = FontWeight.Bold)
    }
}
