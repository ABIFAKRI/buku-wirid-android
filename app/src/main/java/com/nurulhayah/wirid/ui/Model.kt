package com.nurulhayah.wirid.ui

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/** Satu bacaan di beranda. Judul Arab disalin dari berkas sumber; label Indonesia adalah nama tombol. */
class Bab(val ar: String, val id: String, val cat: String, val icon: String)

/**
 * Satu blok teks di dalam bacaan.
 * type: p paragraf, c tengah, s keterangan kecil, h judul fasal, n petunjuk, l butir daftar, v bait (a dan b).
 * sep (hanya bait): r tanda ۞, selain itu hiasan belah ketupat.
 */
class Blok(val type: Char, val a: String, val b: String, val sep: Char)

/** Potongan teks: kind 0 teks biasa, 1 hitungan "(×N)", 2 nomor ayat "(n)". */
class Tok(val kind: Int, val text: String, val n: Int)

/** Angka di dalam teks Arab ditampilkan dengan angka Arab (٠١٢٣٤٥٦٧٨٩). Data tetap seperti di berkas. */
fun arNum(s: String): String {
    val sb = StringBuilder(s.length)
    for (ch in s) sb.append(if (ch in '0'..'9') (0x0660 + (ch - '0')).toChar() else ch)
    return sb.toString()
}

/** Untuk pencarian saja: harakat dan tatwil dibuang dari salinan teks, huruf dikecilkan. */
fun bare(s: String): String {
    val sb = StringBuilder(s.length)
    for (ch in s) {
        val c = ch.code
        if ((c in 0x064B..0x065F) || c == 0x0670 || c == 0x0640) continue
        sb.append(ch.lowercaseChar())
    }
    return sb.toString()
}

/** Membaca assets/wirid.tsv: baris "#<tab>nomor" membuka bacaan baru, baris lain "jenis<tab>a<tab>b<tab>pemisah". */
fun parseChapters(text: String): List<List<Blok>> {
    val all = ArrayList<List<Blok>>()
    var cur: ArrayList<Blok>? = null
    for (line in text.split('\n')) {
        if (line.isEmpty()) continue
        val f = line.split('\t')
        if (f[0] == "#") {
            cur = ArrayList()
            all.add(cur)
            continue
        }
        val list = cur ?: continue
        list.add(
            Blok(
                type = f[0].firstOrNull() ?: 'p',
                a = f.getOrElse(1) { "" },
                b = f.getOrElse(2) { "" },
                sep = f.getOrElse(3) { "" }.firstOrNull() ?: ' ',
            )
        )
    }
    return all
}

private val TOKEN = Regex("\\(\\s*\u00D7\\s*(\\d+)\\s*\\)|\\(\\d{1,3}\\)")

/** Memisahkan "(×N)" dan nomor ayat "(n)" dari teks, tanpa mengubah teksnya. */
fun tokens(text: String): List<Tok> {
    val out = ArrayList<Tok>()
    var last = 0
    for (m in TOKEN.findAll(text)) {
        if (m.range.first > last) out.add(Tok(0, text.substring(last, m.range.first), 0))
        val g = m.groups[1]
        if (g != null) out.add(Tok(1, m.value, g.value.toIntOrNull() ?: 0)) else out.add(Tok(2, m.value, 0))
        last = m.range.last + 1
    }
    if (last < text.length) out.add(Tok(0, text.substring(last), 0))
    return out
}

const val KAABA_LAT = 21.4225
const val KAABA_LON = 39.8262

/** Lokasi bawaan bila lokasi HP belum dipakai: Cigedang, Luragung, Kuningan. */
const val PONDOK_LAT = -7.0303
const val PONDOK_LON = 108.6369
const val PONDOK_NAMA = "Cigedang, Luragung, Kuningan"

/** Arah kiblat dalam derajat dari utara sejati, searah jarum jam. */
fun qiblaBearing(lat: Double, lon: Double): Double {
    val r = Math.PI / 180.0
    val p1 = lat * r
    val p2 = KAABA_LAT * r
    val dl = (KAABA_LON - lon) * r
    val b = atan2(sin(dl), cos(p1) * tan(p2) - sin(p1) * cos(dl)) / r
    return (b + 360.0) % 360.0
}

/** Selisih sudut terpendek a - b, dalam rentang -180..180. */
fun angleDiff(a: Float, b: Float): Float {
    var d = (a - b) % 360f
    if (d > 180f) d -= 360f
    if (d < -180f) d += 360f
    return d
}
