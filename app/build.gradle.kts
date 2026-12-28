plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.nurulhayah.wirid"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.nurulhayah.wirid"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    // Kunci rilis tidak pernah disimpan di repositori. Perakitan membacanya dari
    // variabel lingkungan; bila tidak ada, AAB rilis dirakit tanpa tanda tangan.
    val berkasKunci = System.getenv("WIRID_KEYSTORE")
    signingConfigs {
        if (!berkasKunci.isNullOrEmpty()) {
            create("rilis") {
                storeFile = file(berkasKunci)
                storePassword = System.getenv("WIRID_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("WIRID_KEY_ALIAS")
                keyPassword = System.getenv("WIRID_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("rilis")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Hanya Compose dasar (tanpa Material) supaya aplikasinya kecil dan ringan.
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    // Pembaruan dalam aplikasi lewat Google Play.
    implementation("com.google.android.play:app-update:2.1.0")
    constraints {
        // app-update menarik fragment lama yang ditolak Lint saat merakit rilis (InvalidFragmentVersionForActivityResult).
        implementation("androidx.fragment:fragment:1.8.5")
    }
}
