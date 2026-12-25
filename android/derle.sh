#!/usr/bin/env bash
# Çatı Serçesi: APK (yönetici paneli açık) ve AAB (panel kapalı) üretir.
# Gerekenler: JDK 17+, python3, android.jar (API 23+), aapt2, apksigner, zipalign, r8.jar, bundletool.jar
# Sürüm yükseltirken AndroidManifest.xml içindeki versionCode her seferinde artmalı.
set -euo pipefail; cd "$(dirname "$0")"
: "${ARAC:=./araclar}" "${ANDROID_JAR:=/usr/lib/android-sdk/platforms/android-23/android.jar}" "${YAZI:=./yazi}"
. ./imza.properties
rm -rf cikti ara; mkdir -p cikti ara/{sinif,dex}
javac -encoding UTF-8 --release 8 -Xlint:-options -cp "$ANDROID_JAR" -d ara/sinif $(find java -name '*.java')
java -cp "$ARAC/r8.jar" com.android.tools.r8.D8 --release --min-api 24 --lib "$ANDROID_JAR" --output ara/dex $(find ara/sinif -name '*.class')
"$ARAC/aapt2" compile --dir res -o ara/res.zip
paket(){ # $1 yönetici  $2 varlık klasörü
  mkdir -p "$2"; python3 oyun.py ../oyun/index.html "$YAZI" "$1" "$2/index.html"; }
paket true ara/v1; paket false ara/v2
# APK
"$ARAC/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A ara/v1 -o ara/ham.apk ara/res.zip
(cd ara/dex && zip -q ../ham.apk classes.dex)
zipalign -f 4 ara/ham.apk ara/hizali.apk
apksigner sign --ks "$DEPO" --ks-key-alias "$ANAHTAR" --ks-pass "pass:$SIFRE" --out cikti/CatiSercesi-1.0.0.apk ara/hizali.apk
# AAB
"$ARAC/aapt2" link --proto-format -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A ara/v2 -o ara/proto.apk ara/res.zip
mkdir -p ara/base/{manifest,dex}; (cd ara/base && unzip -q ../proto.apk && mv AndroidManifest.xml manifest/ && cp ../dex/classes.dex dex/ && zip -qr ../base.zip .)
java -jar "$ARAC/bundletool.jar" build-bundle --modules=ara/base.zip --output=cikti/CatiSercesi-1.0.0.aab
jarsigner -keystore "$DEPO" -storepass "$SIFRE" -sigalg SHA256withRSA -digestalg SHA-256 cikti/CatiSercesi-1.0.0.aab "$ANAHTAR" >/dev/null
rm -f cikti/*.idsig; ls -la cikti
