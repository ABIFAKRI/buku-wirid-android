package com.nurulhayah.wirid

import android.view.Surface
import android.content.res.Configuration
import android.content.pm.ActivityInfo
import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Color
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler as SystemBackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import com.nurulhayah.wirid.ui.WiridApp
import com.nurulhayah.wirid.ui.WiridPlatform

/**
 * Satu-satunya Activity. Semua layar ada di paket ui; berkas ini hanya menyambungkannya ke Android:
 * font, simpanan pilihan, sensor kompas, lokasi, tombol kembali, peramban dan pembaruan dari GitHub.
 */
class MainActivity : ComponentActivity() {

    private val prefs by lazy { getSharedPreferences("wirid", Context.MODE_PRIVATE) }
    private var pendingLocation: ((Double, Double) -> Unit)? = null

    private val askLocation = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) readLocation() else {
            pendingLocation = null
            toast("Izin lokasi tidak diberikan. Arah kiblat tetap dihitung untuk pondok.")
        }
    }

    // Dibuat sebagai objek tersendiri, bukan pada Activity, karena Activity sudah punya getDisplay() sendiri.
    private val platform = object : WiridPlatform {
        override val arabic = FontFamily(
            Font(R.font.amiri_regular, FontWeight.Normal),
            Font(R.font.amiri_bold, FontWeight.Bold),
        )
        override val display = FontFamily(Font(R.font.aref_ruqaa_bold, FontWeight.Bold))
        override val judul = FontFamily(Font(R.font.noor_regular, FontWeight.Normal))
        override val heroPhoto by lazy { BitmapFactory.decodeResource(resources, R.drawable.foto_hero)?.asImageBitmap() }

        override val alat: String get() = if (tablet) "tablet" else "HP"

        override fun getInt(key: String, def: Int): Int = prefs.getInt(key, def)

        override fun putInt(key: String, value: Int) {
            prefs.edit().putInt(key, value).apply()
        }

        override fun loadText(): String = assets.open("wirid.tsv").bufferedReader(Charsets.UTF_8).use { it.readText() }

        override fun openUrl(url: String) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: ActivityNotFoundException) {
                toast("Tidak ada peramban di $alat ini.")
            }
        }

        override fun setDark(dark: Boolean) {
            // Tirai bilah navigasi hanya tampak di Android 8 dan 9; warnanya sama dengan bawaan enableEdgeToEdge.
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                navigationBarStyle = SystemBarStyle.auto(Color.argb(0xE6, 0xFF, 0xFF, 0xFF), Color.argb(0x80, 0x1B, 0x1B, 0x1B)) { dark },
            )
        }

        override fun setLayarNyala(nyala: Boolean) {
            val flag = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            if (nyala) window.addFlags(flag) else window.clearFlags(flag)
        }

        override fun startCompass(lat: Double, lon: Double, onHeading: (Float) -> Unit): (() -> Unit)? = compass(lat, lon, onHeading)

        override fun requestLocation(onResult: (Double, Double) -> Unit) {
            pendingLocation = onResult
            val granted = ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (granted) readLocation() else askLocation.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }

        @Composable
        override fun BackHandler(enabled: Boolean, onBack: () -> Unit) {
            SystemBackHandler(enabled = enabled, onBack = onBack)
        }
    }

    /* ---------- HP dan tablet ---------- */

    private val tablet: Boolean get() = resources.configuration.smallestScreenWidthDp >= 600

    /** HP tetap tegak; tablet (dan HP lipat yang dibuka) mengikuti cara perangkat dipegang. */
    @SuppressLint("SourceLockedOrientationActivity")
    private fun aturArahLayar() {
        requestedOrientation = if (tablet) ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }

    // Putaran layar dan pergantian tema perangkat tidak membuat ulang Activity (lihat configChanges di manifes), jadi bacaan tidak dimuat ulang.
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        aturArahLayar()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        aturArahLayar()
        setContent {
            WiridApp(
                platform = platform,
                systemDark = isSystemInDarkTheme(),
                insets = WindowInsets.safeDrawing.asPaddingValues(),
                update = PembaruanGithub.info,
                onUpdate = { PembaruanGithub.lanjutkan(this) },
            )
        }
    }

    override fun onResume() {
        super.onResume()
        PembaruanGithub.periksa(this)
    }

    /* ---------- kompas ---------- */

    private fun compass(lat: Double, lon: Double, onHeading: (Float) -> Unit): (() -> Unit)? {
        val sm = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) ?: return null
        // Kompas menunjuk utara magnet; deklinasi mengubahnya menjadi utara sejati.
        val declination = GeomagneticField(lat.toFloat(), lon.toFloat(), 0f, System.currentTimeMillis()).declination
        val rot = FloatArray(9)
        val layar = FloatArray(9)
        val tampilan = ContextCompat.getDisplayOrDefault(this)
        val ori = FloatArray(3)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rot, event.values)
                // Sensor memakai sumbu bawaan perangkat; di tablet yang diputar, "atas" harus mengikuti atas layar.
                when (tampilan.rotation) {
                    Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(rot, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, layar)
                    Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(rot, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, layar)
                    Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(rot, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, layar)
                    else -> rot.copyInto(layar)
                }
                SensorManager.getOrientation(layar, ori)
                val azimuth = Math.toDegrees(ori[0].toDouble()).toFloat() + declination
                onHeading(((azimuth % 360f) + 360f) % 360f)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (!sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)) return null
        return { sm.unregisterListener(listener) }
    }

    /* ---------- lokasi ---------- */

    @SuppressLint("MissingPermission")
    private fun readLocation() {
        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        // Izin yang diminta hanya lokasi kira-kira, jadi GPS tidak dipakai. Untuk arah kiblat itu sudah cukup.
        var best: Location? = null
        for (name in listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)) {
            val l = try {
                lm.getLastKnownLocation(name)
            } catch (e: SecurityException) {
                null
            } catch (e: IllegalArgumentException) {
                null
            }
            if (l != null && (best == null || l.time > best.time)) best = l
        }
        if (best != null) {
            deliver(best)
            return
        }
        try {
            if (!lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) throw IllegalStateException()
            val once = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    lm.removeUpdates(this)
                    deliver(location)
                }

                @Deprecated("Hanya dipanggil Android lama")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

                override fun onProviderEnabled(provider: String) {}

                override fun onProviderDisabled(provider: String) {}
            }
            lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0f, once, Looper.getMainLooper())
            toast("Mencari lokasi ${platform.alat}.")
        } catch (e: Exception) {
            pendingLocation = null
            toast("Lokasi belum tersedia. Nyalakan lokasi ${platform.alat}, lalu coba lagi.")
        }
    }

    private fun deliver(l: Location) {
        pendingLocation?.invoke(l.latitude, l.longitude)
        pendingLocation = null
    }

    private fun toast(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show()
    }
}
