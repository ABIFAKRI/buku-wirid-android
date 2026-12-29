package com.nurulhayah.wirid

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import com.nurulhayah.wirid.ui.InfoPembaruan
import com.nurulhayah.wirid.ui.StatusPembaruan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Pembaruan dari halaman Releases di GitHub. Rilis terbaru membawa versi.json (dibuat alat/rilis-github.sh);
 * bila kodenya lebih tinggi, APK diunduh sendiri, sidik jarinya dicocokkan, lalu pengguna tinggal menekan Pasang.
 * Android sendiri menolak APK yang kunci tanda tangannya berbeda.
 * Milik proses, bukan Activity: unduhan tidak terputus saat Activity dibuat ulang.
 */
object PembaruanGithub {
    private const val RILIS = "https://github.com/ABIFAKRI/buku-wirid-android/releases"
    private const val JEDA_PERIKSA = 6 * 60 * 60 * 1000L
    private const val UKURAN_MAKS = 100L * 1024 * 1024

    var info by mutableStateOf(InfoPembaruan())
        private set

    private class Versi(val nama: String, val berkas: String, val ukuran: Long, val sha256: String)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var kerja: Job? = null
    private var periksaTerakhir = 0L
    private var siap: File? = null

    /** Dipanggil tiap aplikasi tampil; ke jaringan paling sering enam jam sekali, atau lagi bila tadi tidak ada internet. */
    fun periksa(context: Context) {
        val app = context.applicationContext
        // APK uji (debug) memakai kunci lain, jadi tidak bisa ditimpa APK rilis.
        if (app.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) return
        if (kerja?.isActive == true || info.status == StatusPembaruan.SIAP) return
        if (periksaTerakhir != 0L && SystemClock.elapsedRealtime() - periksaTerakhir < JEDA_PERIKSA) return
        kerja = scope.launch {
            val folder = File(app.cacheDir, "pembaruan")
            val versi = try {
                withContext(Dispatchers.IO) { versiBaru(app, folder) }
            } catch (e: Exception) {
                return@launch   // Tanpa internet aplikasi tetap dipakai seperti biasa.
            }
            periksaTerakhir = SystemClock.elapsedRealtime()
            if (versi == null) return@launch
            try {
                siap = withContext(Dispatchers.IO) { unduh(versi, folder) }
                info = InfoPembaruan(StatusPembaruan.SIAP)
            } catch (e: Exception) {
                info = InfoPembaruan(StatusPembaruan.GAGAL)
            }
        }
    }

    /** Tombol di pemberitahuan: membuka pemasang Android bila sudah siap, mencoba lagi bila unduhannya gagal. */
    fun lanjutkan(context: Context) {
        val apk = siap
        if (info.status == StatusPembaruan.SIAP && apk != null && apk.exists()) {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.berkas", apk)
            try {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW)
                        .setDataAndType(uri, "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                )
                return
            } catch (e: ActivityNotFoundException) {
                info = InfoPembaruan(StatusPembaruan.GAGAL)
                return
            }
        }
        siap = null
        info = InfoPembaruan()
        periksaTerakhir = 0L
        periksa(context)
    }

    /** Versi yang lebih baru dari yang terpasang, atau null. */
    private fun versiBaru(app: Context, folder: File): Versi? {
        val c = buka("$RILIS/latest/download/versi.json")
        val json = try {
            JSONObject(c.inputStream.use { it.bacaTeks(64 * 1024) })
        } finally {
            c.disconnect()
        }
        val terpasang = PackageInfoCompat.getLongVersionCode(app.packageManager.getPackageInfo(app.packageName, 0))
        if (json.getLong("kode") <= terpasang) {
            folder.deleteRecursively()   // Sisa APK setelah pembaruan terpasang.
            return null
        }
        val v = Versi(json.getString("nama"), json.getString("berkas"), json.getLong("ukuran"), json.getString("sha256").lowercase())
        if (!Regex("[0-9]+(\\.[0-9]+)+").matches(v.nama) || !Regex("[A-Za-z0-9-][A-Za-z0-9.-]*\\.apk").matches(v.berkas) || v.ukuran !in 1..UKURAN_MAKS) {
            throw IOException("versi.json tidak sah")
        }
        return v
    }

    private suspend fun unduh(v: Versi, folder: File): File {
        val tujuan = File(folder, v.berkas)
        if (tujuan.length() == v.ukuran && sidikJari(tujuan) == v.sha256) return tujuan
        folder.deleteRecursively()
        if (!folder.mkdirs()) throw IOException("folder pembaruan")
        kabarkan(0f)
        val sementara = File(folder, "${v.berkas}.part")
        val c = buka("$RILIS/download/v${v.nama}/${v.berkas}")
        try {
            c.inputStream.use { masuk ->
                sementara.outputStream().use { keluar ->
                    val buf = ByteArray(64 * 1024)
                    var sudah = 0L
                    var persen = 0L
                    while (true) {
                        val n = masuk.read(buf)
                        if (n < 0) break
                        sudah += n
                        if (sudah > v.ukuran) throw IOException("ukuran tidak cocok")
                        keluar.write(buf, 0, n)
                        val kini = sudah * 100 / v.ukuran
                        if (kini != persen) {
                            persen = kini
                            kabarkan(sudah.toFloat() / v.ukuran)
                        }
                    }
                }
            }
        } finally {
            c.disconnect()
        }
        if (sidikJari(sementara) != v.sha256 || !sementara.renameTo(tujuan)) {
            sementara.delete()
            throw IOException("sidik jari tidak cocok")
        }
        return tujuan
    }

    private suspend fun kabarkan(bagian: Float) = withContext(Dispatchers.Main) {
        info = InfoPembaruan(StatusPembaruan.MENGUNDUH, bagian)
    }

    private fun buka(url: String): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15_000
        c.readTimeout = 30_000
        c.useCaches = false
        if (c.responseCode != HttpURLConnection.HTTP_OK) {
            val kode = c.responseCode
            c.disconnect()
            throw IOException("HTTP $kode")
        }
        return c
    }

    private fun InputStream.bacaTeks(maks: Int): String {
        val buf = ByteArray(maks)
        var isi = 0
        while (isi < maks) {
            val n = read(buf, isi, maks - isi)
            if (n < 0) break
            isi += n
        }
        return String(buf, 0, isi, Charsets.UTF_8)
    }

    private fun sidikJari(f: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        f.inputStream().use { masuk ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = masuk.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}
