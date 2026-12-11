#!/bin/bash
# Build + sign an APK with no Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner
set -e
SDK="${ANDROID_HOME:-/usr/local/lib/android/sdk}"
BT=$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)
PLAT=$(ls -d "$SDK"/platforms/android-* | sort -V | tail -1)
AJ="$PLAT/android.jar"
SRC="${1:-app}"
OUT="$SRC/out"
KS="${KS_PATH:-$PWD/debug.keystore}"

if [ -n "$KEYSTORE_B64" ]; then
  echo "$KEYSTORE_B64" | base64 -d > "$KS"
elif [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -storepass android -keypass android \
    -alias debug -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=App,O=Me,C=EG"
fi

rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/dex" "$OUT/gen"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$AJ" --manifest "$SRC/AndroidManifest.xml" \
  --java "$OUT/gen" --min-sdk-version 21 --target-sdk-version 34
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath "$AJ" -d "$OUT/classes" \
  $(find "$SRC/src" -name '*.java') $(find "$OUT/gen" -name '*.java') 2>&1 | grep -v 'bootstrap class path\|source value 8\|target value 8\|deprecat' || true
"$BT/d8" --lib "$AJ" --min-api 21 --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:${KS_PASS:-android}" --key-pass "pass:${KS_PASS:-android}" \
  --out "$SRC/app-signed.apk" "$OUT/aligned.apk"
"$BT/apksigner" verify "$SRC/app-signed.apk"
echo "built: $SRC/app-signed.apk ($(stat -c %s "$SRC/app-signed.apk") bytes)"
