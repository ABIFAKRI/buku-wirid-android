package com.nurulhayah.wirid

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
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
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler as SystemBackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.nurulhayah.wirid.ui.WiridApp
import com.nurulhayah.wirid.ui.WiridPlatform

/**
 * Satu-satunya Activity. Semua layar ada di paket ui; berkas ini hanya menyambungkannya ke Android:
 * font, simpanan pilihan, sensor kompas, lokasi, tombol kembali, peramban dan pembaruan dari Google Play.
 */
class MainActivity : ComponentActivity() {

    private val prefs by lazy { getSharedPreferences("wirid", Context.MODE_PRIVATE) }
    private var pendingLocation: ((Double, Double) -> Unit)? = null

    /* ---------- pembaruan dalam aplikasi (Google Play) ---------- */

    // Pembaruan "fleksibel": diunduh di latar selagi aplikasi dipakai, lalu dipasang saat pengguna menekan Pasang.
    // Hanya bekerja bila aplikasi dipasang dari Google Play; selain itu pemeriksaannya gagal diam-diam.
    private val updates: AppUpdateManager by lazy { AppUpdateManagerFactory.create(this) }
    private var updateReady by mutableStateOf(false)
    private var updateAsked = false
    private val updateFlow = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { }
    private val updateListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) updateReady = true
    }

    private fun checkUpdate() {
        try {
            updates.appUpdateInfo
                .addOnSuccessListener { info ->
                    if (info.installStatus() == InstallStatus.DOWNLOADED) {
                        updateReady = true
                    } else if (!updateAsked && info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                        // Ditawarkan sekali tiap aplikasi dibuka; bila ditolak, tidak diulang sampai dibuka lagi.
                        updateAsked = true
                        try {
                            updates.startUpdateFlowForResult(info, updateFlow, AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build())
                        } catch (e: Exception) {
                        }
                    }
                }
                .addOnFailureListener { }
        } catch (e: Exception) {
        }
    }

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
        override val nama = FontFamily(Font(R.font.cinzel_nama, FontWeight.SemiBold))
        override val heroPhoto by lazy { BitmapFactory.decodeResource(resources, R.drawable.foto_hero)?.asImageBitmap() }

        override fun getInt(key: String, def: Int): Int = prefs.getInt(key, def)

        override fun putInt(key: String, value: Int) {
            prefs.edit().putInt(key, value).apply()
        }

        override fun loadText(): String = assets.open("wirid.tsv").bufferedReader(Charsets.UTF_8).use { it.readText() }

        override fun openUrl(url: String) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: ActivityNotFoundException) {
                toast("Tidak ada peramban di HP ini.")
            }
        }

        override fun setDark(dark: Boolean) {
            val c = WindowCompat.getInsetsController(window, window.decorView)
            c.isAppearanceLightStatusBars = !dark
            c.isAppearanceLightNavigationBars = !dark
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

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            WiridApp(
                platform = platform,
                systemDark = isSystemInDarkTheme(),
                insets = WindowInsets.safeDrawing.asPaddingValues(),
                updateReady = updateReady,
                onInstallUpdate = {
                    updateReady = false
                    try {
                        updates.completeUpdate()
                    } catch (e: Exception) {
                    }
                },
            )
        }
        try {
            updates.registerListener(updateListener)
        } catch (e: Exception) {
        }
    }

    override fun onResume() {
        super.onResume()
        checkUpdate()
    }

    override fun onDestroy() {
        try {
            updates.unregisterListener(updateListener)
        } catch (e: Exception) {
        }
        super.onDestroy()
    }

    /* ---------- kompas ---------- */

    private fun compass(lat: Double, lon: Double, onHeading: (Float) -> Unit): (() -> Unit)? {
        val sm = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) ?: return null
        // Kompas menunjuk utara magnet; deklinasi mengubahnya menjadi utara sejati.
        val declination = GeomagneticField(lat.toFloat(), lon.toFloat(), 0f, System.currentTimeMillis()).declination
        val rot = FloatArray(9)
        val ori = FloatArray(3)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rot, event.values)
                SensorManager.getOrientation(rot, ori)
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
            toast("Mencari lokasi HP.")
        } catch (e: Exception) {
            pendingLocation = null
            toast("Lokasi belum tersedia. Nyalakan lokasi HP, lalu coba lagi.")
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
