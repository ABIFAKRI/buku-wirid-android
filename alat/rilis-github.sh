#!/usr/bin/env bash
# Merakit APK bertanda tangan rilis dan menerbitkannya di GitHub beserta versi.json,
# yang dibaca aplikasi untuk memperbarui dirinya.
# Sebelumnya: naikkan versionCode dan versionName, dorong kodenya ke main.
# Pakai: alat/rilis-github.sh catatan.md            (JAVA_HOME dan ANDROID_HOME harus terisi)
#        TANPA_TERBIT=1 alat/rilis-github.sh         (hanya merakit ke ../release)
set -euo pipefail
cd "$(dirname "$0")/.."
repo=ABIFAKRI/buku-wirid-android
kunci=../wirid-signing/keystore.properties
nilai() { grep "^$1=" "$kunci" | cut -d= -f2- | tr -d '\r'; }

kode=$(sed -nE 's/.*versionCode = ([0-9]+).*/\1/p' app/build.gradle.kts)
nama=$(sed -nE 's/.*versionName = "([^"]+)".*/\1/p' app/build.gradle.kts)
if [ -z "${TANPA_TERBIT:-}" ]; then
  catatan=${1:?berkas catatan rilis belum disebut}
  [ -f "$catatan" ]
fi

jalur=$(cd ../wirid-signing && pwd)/release.p12
if command -v cygpath >/dev/null; then jalur=$(cygpath -w "$jalur"); fi
WIRID_KEYSTORE=$jalur WIRID_KEYSTORE_PASSWORD=$(nilai password) WIRID_KEY_PASSWORD=$(nilai password) \
  WIRID_KEY_ALIAS=$(nilai alias) ./gradlew --no-daemon assembleRelease

mkdir -p ../release
apk=../release/buku-wirid-$nama.apk
cp app/build/outputs/apk/release/app-release.apk "$apk"
sha=$(sha256sum "$apk" | cut -c1-64)
printf '{"kode":%s,"nama":"%s","berkas":"%s","ukuran":%s,"sha256":"%s"}\n' \
  "$kode" "$nama" "$(basename "$apk")" "$(wc -c < "$apk" | tr -d ' ')" "$sha" > ../release/versi.json
cat ../release/versi.json

[ -n "${TANPA_TERBIT:-}" ] && exit 0
# Kedua berkas diunggah sebagai draf dulu, supaya aplikasi tidak pernah melihat rilis yang belum lengkap.
gh release create "v$nama" "$apk" ../release/versi.json -R "$repo" --target main --draft --title "Buku Wirid $nama" --notes-file "$catatan"
gh release edit "v$nama" -R "$repo" --draft=false --latest
