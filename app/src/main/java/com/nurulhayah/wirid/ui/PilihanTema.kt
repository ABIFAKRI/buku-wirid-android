package com.nurulhayah.wirid.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties

/** Pilihan tema pengguna. [kode] adalah nilai yang disimpan, jadi jangan diubah. */
enum class ModeTema(val kode: Int, val nama: String) {
    OTOMATIS(0, "Otomatis"),
    TERANG(1, "Terang"),
    GELAP(2, "Gelap");

    fun gelap(perangkatGelap: Boolean): Boolean = when (this) {
        OTOMATIS -> perangkatGelap
        TERANG -> false
        GELAP -> true
    }

    companion object {
        fun dari(kode: Int): ModeTema = entries.firstOrNull { it.kode == kode } ?: OTOMATIS
    }
}

/** Tombol tema di kartu pembuka: ikonnya menunjukkan pilihan sekarang, sentuhannya membuka tiga pilihan. */
@Composable
fun TombolTema(mode: ModeTema, onMode: (ModeTema) -> Unit) {
    val p = LocalPalette.current
    var buka by remember { mutableStateOf(false) }
    Box {
        RoundButton(onClick = { buka = true }, modifier = Modifier.semantics { contentDescription = "Tema: ${mode.nama}" }) {
            IkonTema(mode, p.ink, 22)
        }
        if (buka) {
            val turun = with(LocalDensity.current) { 52.dp.roundToPx() }
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, turun),
                onDismissRequest = { buka = false },
                properties = PopupProperties(focusable = true),
            ) {
                MenuTema(mode) {
                    buka = false
                    onMode(it)
                }
            }
        }
    }
}

@Composable
private fun MenuTema(mode: ModeTema, onMode: (ModeTema) -> Unit) {
    val p = LocalPalette.current
    val perangkat = if (LocalTata.current.tablet) "tablet" else "HP"
    val muncul = remember { Animatable(0f) }
    LaunchedEffect(Unit) { muncul.animateTo(1f, tween(180, easing = FastOutSlowInEasing)) }
    Column(
        Modifier
            .graphicsLayer {
                alpha = muncul.value
                scaleX = 0.92f + 0.08f * muncul.value
                scaleY = scaleX
                transformOrigin = TransformOrigin(1f, 0f)
            }
            .width(216.dp)
            .glass(p, RoundedCornerShape(24.dp), solid = 0.98f)
            .padding(6.dp)
            .selectableGroup(),
    ) {
        ModeTema.entries.forEach { m ->
            val dipilih = m == mode
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (dipilih) p.accent.copy(alpha = 0.14f) else Color.Transparent)
                    .selectable(
                        selected = dipilih,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.RadioButton,
                        onClick = { onMode(m) },
                    )
                    .heightIn(min = 50.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val warna = if (dipilih) p.accent else p.ink
                IkonTema(m, warna, 20)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    T(m.nama, 14.sp, warna, weight = FontWeight.Bold, maxLines = 1)
                    if (m == ModeTema.OTOMATIS) T("Mengikuti $perangkat", 12.sp, p.ink2, maxLines = 1)
                }
                if (dipilih) LineIcon(Ic.CENTANG, p.accent, Modifier.size(18.dp), width = 2.4f)
            }
        }
    }
}

@Composable
private fun IkonTema(mode: ModeTema, warna: Color, ukuran: Int) {
    val ukur = Modifier.size(ukuran.dp)
    when (mode) {
        ModeTema.TERANG -> LineIcon(Ic.SUN, warna, ukur)
        ModeTema.GELAP -> LineIcon(Ic.MOON, warna, ukur)
        // Lingkaran setengah terang, setengah gelap.
        ModeTema.OTOMATIS -> Box {
            LineIcon(Ic.LINGKARAN, warna, ukur)
            LineIcon(Ic.SEPARUH, warna, ukur, fill = true)
        }
    }
}
