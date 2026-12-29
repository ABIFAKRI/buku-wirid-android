package com.nurulhayah.wirid.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontFamily

/**
 * Semua yang bergantung pada Android (font, simpanan, sensor, lokasi) lewat antarmuka ini,
 * supaya kode layar di paket ui bisa diperiksa dan digambar tanpa perangkat.
 */
interface WiridPlatform {
    val arabic: FontFamily
    val display: FontFamily

    /** Font judul Arab bab (Noor Regular). */
    val judul: FontFamily

    /** Foto di kartu hero beranda (latar transparan); null bila tidak ada. */
    val heroPhoto: ImageBitmap?

    /** Sebutan perangkat di dalam kalimat: "HP" atau "tablet". */
    val alat: String

    fun getInt(key: String, def: Int): Int
    fun putInt(key: String, value: Int)

    /** Isi assets/wirid.tsv. */
    fun loadText(): String

    fun openUrl(url: String)

    /** Warna ikon bilah status mengikuti tema. */
    fun setDark(dark: Boolean)

    /** true: layar tidak redup atau mati sendiri selama aplikasi tampil. */
    fun setLayarNyala(nyala: Boolean)

    /**
     * Mulai membaca kompas. onHeading menerima arah HP dalam derajat dari utara sejati.
     * Mengembalikan fungsi untuk berhenti, atau null bila HP tidak punya sensor kompas.
     */
    fun startCompass(lat: Double, lon: Double, onHeading: (Float) -> Unit): (() -> Unit)?

    /** Meminta lokasi HP (izin lokasi kira-kira). onResult tidak dipanggil bila ditolak atau tidak tersedia. */
    fun requestLocation(onResult: (Double, Double) -> Unit)

    @Composable
    fun BackHandler(enabled: Boolean, onBack: () -> Unit)
}
