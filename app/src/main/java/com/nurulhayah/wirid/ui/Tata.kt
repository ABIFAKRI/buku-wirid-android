package com.nurulhayah.wirid.ui

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Lebar terbesar isi beranda dan kolom bacaan, supaya baris tidak terlalu panjang di layar besar. */
val ISI_MAKS = 1200.dp
val KOLOM_BACA = 760.dp

/** Lebar daftar bacaan di samping teks (tablet mendatar). */
val PANEL_DAFTAR = 308.dp

/** Menu samping di tablet: lebarnya dan jaraknya dari tepi kiri layar. */
val DOK_LEBAR = 90.dp
val DOK_TEPI = 16.dp

/**
 * Tata letak menurut ukuran jendela, bukan jenis perangkat: di layar terbagi, jendela sempit di tablet memakai tata letak HP.
 * [tablet]: jendela selebar 600 dp ke atas. [lebar]: 840 dp ke atas (tablet mendatar), isi disusun dua sisi.
 */
class Tata(lebarJendela: Dp, val tinggi: Dp) {
    val tablet: Boolean = lebarJendela >= 600.dp
    val lebar: Boolean = lebarJendela >= 840.dp

    /** Ruang di sisi kiri yang dipakai menu samping; nol di HP karena menunya di bawah. */
    val ruangDok: Dp = if (tablet) DOK_TEPI + DOK_LEBAR else 0.dp

    /** Ruang kosong di bawah isi supaya butir terakhir tidak tertutup menu bawah HP. */
    val ruangBawah: Dp = if (tablet) 28.dp else 112.dp

    /**
     * Papan ketik sedang terbuka di tablet mendatar: sisa layarnya pendek, jadi kartu pembuka dan menu disembunyikan
     * supaya kolom pencarian dan hasilnya tetap terlihat. [bawah] adalah jarak aman bawah, termasuk papan ketik.
     */
    fun mengetik(bawah: Dp): Boolean = lebar && bawah > 120.dp

    /** Garis tengah lingkaran tasbih dan kompas; mengecil di tablet mendatar yang pendek supaya tidak perlu digulir. */
    fun lingkaran(hp: Dp): Dp = when {
        lebar -> (tinggi - 210.dp).coerceIn(240.dp, 360.dp)
        tablet -> 360.dp
        else -> hp
    }
}

val LocalTata = staticCompositionLocalOf { Tata(360.dp, 800.dp) }
