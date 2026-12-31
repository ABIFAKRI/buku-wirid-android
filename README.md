# Buku Wirid (Android)

Aplikasi Android asli untuk kitab مجموعة الأوراد, Nurul Hayah 4. Ditulis dengan Kotlin dan Jetpack Compose dasar (tanpa Material), supaya kecil dan ringan.

## Isi aplikasi

- Beranda: kartu pembuka dengan foto Abi dan cahaya lembut yang bergerak pelan di belakangnya, 27 tombol bacaan berikon, pencarian, lima kelompok, tombol lanjutkan bacaan terakhir.
- Layar bacaan: teks Arab dengan harakat, ukuran huruf bisa diubah, garis kemajuan baca. Tidak ada tombol sebelumnya dan berikutnya.
- Tasbih, Arah kiblat dan Tentang kitab: masing-masing satu layar penuh.
- Arah kiblat: kompas hidup dari sensor HP. Arah dihitung untuk Cigedang, Luragung, Kuningan, atau dari lokasi HP bila pengguna menekan "Pakai lokasi HP".
- Web: membuka www.nurulhayah.com di peramban HP.
- Tablet: mengikuti arah layar (HP tetap tegak), menu di kiri tengah (di HP di bawah). Mendatar: daftar bacaan di samping teks, pencarian sebaris dengan kelompok, tasbih dan kiblat dua sisi. Ukurannya diatur di `ui/Tata.kt` menurut lebar jendela (600 dp dan 840 dp).
- Tema: Otomatis (bawaan, mengikuti mode terang atau gelap di perangkat), Terang, atau Gelap. Dipilih lewat tombol di kartu pembuka (`ui/PilihanTema.kt`).
- Layar tetap menyala selama bab atau Tasbih terbuka.
- Pembaruan dalam aplikasi dari rilis GitHub (`PembaruanGithub.kt`): versi baru diunduh sendiri dengan kemajuannya terlihat di beranda, lalu muncul tombol Pasang; bila gagal ada tombol Coba lagi. Hanya di APK rilis, bukan APK debug.
- Ikon aplikasi lentera (dari `logo-buku-wirid.svg` milik Abi), juga tampil sebagai identitas di kartu pembuka beranda.
- Layar pembuka: jendela awal Android bergambar lentera, disambung lapisan beranimasi kira-kira satu detik. Lapisan itu tidak menahan aplikasi: beranda dan teks kitab dimuat di belakangnya sejak awal.

## Cara merakit APK

Yang dibutuhkan: Android Studio terbaru (sudah membawa JDK 17 dan Android SDK) dan sambungan internet pada perakitan pertama.

1. Buka folder ini di Android Studio (File > Open), tunggu sampai sinkronisasi Gradle selesai.
2. Sambungkan HP atau jalankan emulator, lalu tekan Run.
3. Untuk berkas APK: Build > Build App Bundle(s) / APK(s) > Build APK(s). Hasilnya ada di `app/build/outputs/apk/debug/app-debug.apk`.

Lewat baris perintah: `gradlew.bat assembleDebug` (Windows) atau `./gradlew assembleDebug`.

APK debug cukup untuk dicoba dan dibagikan langsung.

### APK rilis di GitHub

Naikkan `versionCode` dan `versionName`, dorong kodenya ke `main`, lalu jalankan `alat/rilis-github.sh catatan.md`. Skrip itu merakit APK bertanda tangan, membuat `versi.json`, dan menerbitkan keduanya. Tanpa `versi.json` aplikasi yang sudah terpasang tidak tahu ada versi baru.

### AAB rilis untuk Google Play

Sebelum dikirim ke Google Play, pembaruan dari GitHub (`PembaruanGithub.kt` dan izin `REQUEST_INSTALL_PACKAGES`) harus dilepas: aturan Google Play melarang aplikasi memperbarui dirinya di luar Play.

Kunci rilis ada di `../wirid-signing/` (di luar proyek ini, jangan dimasukkan ke Git, wajib dicadangkan). `keystore.properties` di sana memuat nama berkas, alias dan kata sandinya. Isi `WIRID_KEYSTORE`, `WIRID_KEYSTORE_PASSWORD`, `WIRID_KEY_ALIAS` dan `WIRID_KEY_PASSWORD` di lingkungan, naikkan `versionCode`, lalu `gradlew.bat bundleRelease`. Hasil rilis disimpan di `../release/`.

## Yang sudah dan belum diperiksa

Sudah diperiksa di emulator Android 15 (28 Des 2026). Pemeriksaan lengkap memakai APK debug dengan targetSdk 35; APK rilis final (R8, targetSdk 36) diperiksa ulang secara singkat: beranda, bacaan, tasbih, kiblat dan putar layar.

- Tablet 1280 x 800 dp dan 960 x 600 dp, tegak dan mendatar, tema terang dan gelap; HP 411 x 914 dp.
- Tempat baca dan hitungan tasbih tetap saat layar diputar atau tema berganti; arah kompas mengikuti putaran layar (sensor tiruan emulator).
- Teks kitab di `app/src/main/assets/wirid.tsv` sama dengan berkas sumber, kecuali perubahan yang diminta Abi (lihat di bawah).

Belum diperiksa:
- HP dan tablet sungguhan: kompas, getaran, lokasi.
- Android 16, yang menerapkan aturan targetSdk 36 sepenuhnya.
- Layar terbagi (dua aplikasi berdampingan) dan HP lipat.

## Sumber teks

- "Wirid Aplikasi.rtf" (26 bacaan) dan "Bacaan Bilal Sholat Tarawih.docx" (bacaan ke-27), keduanya dari Google Drive Abi.
- Teks Arab disalin dari berkas, tidak diketik ulang. Yang tampak salah ketik di berkas dibiarkan apa adanya.
- Perubahan atas permintaan Abi (28 Des 2026): nama lembaga menjadi نور الحياة الأربعة; satu bait Manaqib memakai kasrah (حَسَنِ الزَّاكِىِّ ابْنِ); angka di dalam teks Arab ditampilkan dengan angka Arab; kartu ترجمة صاحب الكتاب tidak ditampilkan.
- Label Indonesia tiap bacaan dan lima kelompoknya adalah usulan, belum dikoreksi Abi.
- Harakat pada 15 judul bab yang di berkas belum atau baru sebagian berharakat ditambahkan atas permintaan Abi; hurufnya tidak diubah. Daftarnya ada di `build_data.py` (JUDUL). Menunggu koreksi Abi.
- Judul Arab bacaan ke-27 (قِرَاءَةُ الْبِلَالِ فِي صَلَاةِ التَّرَاوِيحِ) disusun atas permintaan Abi, bukan dari berkas; menunggu koreksi Abi.
- Foto di kartu pembuka: `app/src/main/res/drawable-nodpi/foto_hero.webp`, dari foto yang dikirim Abi.

`wirid.tsv`, `ui/WiridData.kt` dan `ui/WiridIconData.kt` dibuat otomatis oleh `gen_android.py` (di folder induk). Jangan disunting dengan tangan; ubah sumbernya lalu jalankan lagi.

## Font

- Amiri (teks bacaan) dan Aref Ruqaa (judul besar di kartu pembuka): lisensi SIL Open Font License. Teks lisensinya ada di `app/src/main/assets/`.
- Noor Regular (judul Arab tiap bab): `app/src/main/res/font/noor_regular.ttf`, diambil dari proyek WEB Abi atas permintaannya. Catatan di dalam berkas fontnya: hak cipta 29Letters (29LT), "All rights reserved", dengan perjanjian lisensi dari 29LT. Sebelum aplikasi dibagikan luas, pastikan pondok memegang lisensi yang mengizinkan font ini ditanam di aplikasi.
