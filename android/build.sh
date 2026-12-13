#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/.."
SDK=${QUIET_CREEK_TOOLCHAIN:-/workspace/android-toolchain}
KEY=${QUIET_CREEK_SIGNING_KEY:-/workspace/.private/quiet-creek.jks}
PASSFILE=${QUIET_CREEK_SIGNING_PASSWORD:-/workspace/.private/quiet-creek-password}
BUILD=$(mktemp -d)
trap 'rm -rf "$BUILD"' EXIT
mkdir -p "$BUILD/classes" "$BUILD/dex" "$BUILD/assets/app" site/downloads/quiet-creek-tarot
cp -R site/app/. "$BUILD/assets/app/"
java -jar "$SDK/ecj.jar" -8 -bootclasspath "$SDK/android-35/android.jar:$SDK/android-15/core-lambda-stubs.jar" -d "$BUILD/classes" android/src/biz/theangel/quietcreek/MainActivity.java
"$SDK/android-15/aapt2" compile --dir android/res -o "$BUILD/resources.zip"
"$SDK/android-15/aapt2" link -o "$BUILD/unsigned.apk" -I "$SDK/android-35/android.jar" --manifest android/AndroidManifest.xml -A "$BUILD/assets" "$BUILD/resources.zip"
(cd "$BUILD/classes" && zip -qr "$BUILD/classes.jar" .)
"$SDK/android-15/d8" --min-api 23 --lib "$SDK/android-35/android.jar" --output "$BUILD/dex" "$BUILD/classes.jar"
(cd "$BUILD/dex" && zip -q "$BUILD/unsigned.apk" classes.dex)
"$SDK/android-15/zipalign" -f -p 4 "$BUILD/unsigned.apk" "$BUILD/aligned.apk"
"$SDK/android-15/apksigner" sign --ks "$KEY" --ks-pass "file:$PASSFILE" --out site/downloads/quiet-creek-tarot/quiet-creek-tarot.apk "$BUILD/aligned.apk"
"$SDK/android-15/apksigner" verify --verbose site/downloads/quiet-creek-tarot/quiet-creek-tarot.apk
