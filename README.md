# Buku Wirid (Android)

Aplikasi Android asli untuk kitab مجموعة الأوراد, Nurul Hayah 4. Ditulis dengan Kotlin dan Jetpack Compose dasar (tanpa Material), supaya kecil dan ringan.

## Isi aplikasi

- Beranda: kartu pembuka dengan foto Abi dan cahaya lembut yang bergerak pelan di belakangnya, 27 tombol bacaan berikon, pencarian, lima kelompok, tombol lanjutkan bacaan terakhir.
- Layar bacaan: teks Arab dengan harakat, ukuran huruf bisa diubah, garis kemajuan baca. Tidak ada tombol sebelumnya dan berikutnya.
- Tasbih, Arah kiblat dan Tentang kitab: masing-masing satu layar penuh.
- Arah kiblat: kompas hidup dari sensor HP. Arah dihitung untuk Cigedang, Luragung, Kuningan, atau dari lokasi HP bila pengguna menekan "Pakai lokasi HP".
- Web: membuka www.nurulhayah.com di peramban HP.
- Tema terang dan gelap.
- Pembaruan dalam aplikasi lewat Google Play (jenis fleksibel): versi baru diunduh di latar, lalu muncul pemberitahuan kecil dengan tombol Pasang. Hanya bekerja bila aplikasi dipasang dari Google Play.
- Ikon aplikasi lentera (pilihan Abi), juga tampil sebagai identitas di kartu pembuka beranda.
- Layar pembuka: jendela awal Android bergambar lentera, disambung lapisan beranimasi kira-kira satu detik. Lapisan itu tidak menahan aplikasi: beranda dan teks kitab dimuat di belakangnya sejak awal.

## Cara merakit APK

Yang dibutuhkan: Android Studio terbaru (sudah membawa JDK 17 dan Android SDK) dan sambungan internet pada perakitan pertama.

1. Buka folder ini di Android Studio (File > Open), tunggu sampai sinkronisasi Gradle selesai.
2. Sambungkan HP atau jalankan emulator, lalu tekan Run.
3. Untuk berkas APK: Build > Build App Bundle(s) / APK(s) > Build APK(s). Hasilnya ada di `app/build/outputs/apk/debug/app-debug.apk`.

Lewat baris perintah: `gradlew.bat assembleDebug` (Windows) atau `./gradlew assembleDebug`.

APK debug cukup untuk dicoba dan dibagikan langsung. Untuk Play Store perlu APK atau AAB rilis yang ditandatangani dengan kunci milik pondok; kunci itu belum dibuat.

## Yang sudah dan belum diperiksa

Proyek ini ditulis di tempat yang tidak bisa mengunduh Android SDK, jadi **belum pernah dirakit menjadi APK dan belum pernah dijalankan di HP**.

Sudah diperiksa:
- Semua kode layar di `app/src/main/java/com/nurulhayah/wirid/ui/` lolos kompilasi terhadap Compose Desktop 1.5.12 (Kotlin 1.9.22) dan digambar menjadi gambar-gambar layar yang sudah dilihat satu per satu.
- Teks kitab di `app/src/main/assets/wirid.tsv` sama dengan berkas sumber, kecuali perubahan yang diminta Abi (lihat di bawah).

Belum diperiksa, jadi mungkin perlu perbaikan kecil saat perakitan pertama:
- `MainActivity.kt` (sambungan ke Android: font, simpanan, sensor kompas, lokasi, tombol kembali).
- Berkas Gradle dan nomor versinya: Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compileSdk 35, minSdk 26, Gradle 8.11.1. Kode layar diperiksa dengan versi Compose yang lebih lama dari ini.
- Kompas, getaran, ikon aplikasi dan tampilan di HP sungguhan.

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
