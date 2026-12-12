#!/usr/bin/env bash
# Builds and signs the APK -> android/ma-osim.apk (same toolchain as the grocery app).
# The signing password is read from keystore.properties and passed through the environment (never printed).
set -euo pipefail
cd "$(dirname "$0")"
T=/c/Users/User/tools
export JAVA_HOME="$T/jdk-17.0.20.1+1"
export ANDROID_HOME="$T/android-sdk"
export PATH="$JAVA_HOME/bin:$PATH"
unset NoDefaultCurrentDirectoryInExePath
BT="$ANDROID_HOME/build-tools/36.1.0"
./gradlew.bat assembleRelease --quiet --no-daemon
rm -f aligned.apk ma-osim.apk ma-osim.apk.idsig
"$BT/zipalign.exe" -f -p 4 app/build/outputs/apk/release/app-release-unsigned.apk aligned.apk
export KS_PASS="$(sed -n 's/^storePassword=//p' keystore.properties | tr -d '\r')"
"$BT/apksigner.bat" sign --ks release.keystore --ks-key-alias maosim --ks-pass env:KS_PASS --key-pass env:KS_PASS \
  --out ma-osim.apk aligned.apk
rm -f aligned.apk
"$BT/apksigner.bat" verify ma-osim.apk && echo "Built: android/ma-osim.apk"
