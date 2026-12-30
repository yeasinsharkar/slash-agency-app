#!/usr/bin/env bash
# Slash — build a debug-signed, installable Android APK without Gradle.
# Requirements: JDK 17 + Android SDK (platform android-34, build-tools 34.0.0).
# Override locations with JAVA_HOME / ANDROID_HOME if yours differ.
set -euo pipefail
cd "$(dirname "$0")"

export JAVA_HOME="${JAVA_HOME:-$HOME/workspace/tools/jdk17}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/workspace/tools/android-sdk}"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$ANDROID_HOME/build-tools/34.0.0"
ANDROID_JAR="$ANDROID_HOME/platforms/android-34/android.jar"
SRC="app/src/main"
BUILD="build"
OUT="${1:-$BUILD/Slash.apk}"

mkdir -p "$BUILD/classes" "$BUILD/dex" "$(dirname "$OUT")"

echo "==> Compiling resources"
"$BT/aapt2" compile --dir "$SRC/res" -o "$BUILD/res.zip"

echo "==> Linking APK"
"$BT/aapt2" link -o "$BUILD/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$SRC/AndroidManifest.xml" \
  -A "$SRC/assets" \
  --min-sdk-version 24 --target-sdk-version 34 \
  --version-code 3 --version-name 1.2 \
  "$BUILD/res.zip"

echo "==> Compiling Java"
find "$SRC/java" -name '*.java' > "$BUILD/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" \
  -d "$BUILD/classes" @"$BUILD/sources.txt"

echo "==> Dexing"
"$BT/d8" --lib "$ANDROID_JAR" --min-api 24 --output "$BUILD/dex" \
  $(find "$BUILD/classes" -name '*.class')

echo "==> Packaging classes.dex"
cp "$BUILD/unsigned.apk" "$BUILD/with-dex.apk"
(cd "$BUILD/dex" && zip -q ../with-dex.apk classes.dex)

echo "==> Zipalign"
"$BT/zipalign" -f 4 "$BUILD/with-dex.apk" "$BUILD/aligned.apk"

echo "==> Signing (debug key)"
if [ ! -f "$BUILD/debug.keystore" ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore "$BUILD/debug.keystore" \
    -storepass android -keypass android -alias androiddebugkey \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Slash Debug,O=Slash,C=BD" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks "$BUILD/debug.keystore" \
  --ks-pass pass:android --key-pass pass:android \
  --out "$OUT" "$BUILD/aligned.apk"

echo "==> Verifying"
"$BT/apksigner" verify "$OUT"
"$BT/aapt2" dump badging "$OUT" | head -5
ls -lh "$OUT"
echo "APK ready: $OUT"
