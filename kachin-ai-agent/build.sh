#!/bin/bash
set -euo pipefail
BASE="$HOME/workspace/kachin-ai-agent"
TOOLS="$HOME/workspace/muse-myanmar-edit-apk/tools"
export JAVA_HOME="$TOOLS/jdk-17.0.21.1+2"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$TOOLS/android-sdk"
BT="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
PROJ="$BASE/project"
BUILD="$BASE/build"
OUT="$HOME/workspace/your_files"
if [ ! -f "$BASE/keystore-password.txt" ]; then
  head -c 24 /dev/urandom | base64 | tr -d '/+=' > "$BASE/keystore-password.txt"
  chmod 600 "$BASE/keystore-password.txt"
fi
KS_PASS="$(cat "$BASE/keystore-password.txt")"
if [ ! -f "$BASE/kachin-agent.keystore" ]; then
  keytool -genkeypair -keystore "$BASE/kachin-agent.keystore" -alias kachinagent \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" \
    -dname "CN=Kachin AI Agent, O=Aki, C=MM" >/dev/null 2>&1
fi
rm -rf "$BUILD"
mkdir -p "$BUILD/gen" "$BUILD/classes" "$BUILD/dex" "$OUT"
"$BT/aapt" package -f -M "$PROJ/AndroidManifest.xml" -S "$PROJ/res" -A "$PROJ/assets" -I "$ANDROID_JAR" -J "$BUILD/gen" -F "$BUILD/unsigned.apk"
find "$PROJ/src" "$BUILD/gen" -name '*.java' > "$BUILD/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -d "$BUILD/classes" @"$BUILD/sources.txt"
"$BT/d8" --lib "$ANDROID_JAR" --min-api 21 --output "$BUILD/dex" $(find "$BUILD/classes" -name '*.class')
cp "$BUILD/unsigned.apk" "$BUILD/with-dex.apk"
(cd "$BUILD/dex" && zip -q "$BUILD/with-dex.apk" classes.dex)
"$BT/zipalign" -f 4 "$BUILD/with-dex.apk" "$BUILD/aligned.apk"
"$BT/apksigner" sign \
  --ks "$BASE/kachin-agent.keystore" \
  --ks-key-alias kachinagent \
  --ks-pass "pass:$KS_PASS" \
  --key-pass "pass:$KS_PASS" \
  --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled false --v4-signing-enabled false \
  --min-sdk-version 21 \
  --out "$OUT/Kachin-AI-Agent-v1.0.apk" \
  "$BUILD/aligned.apk"
echo "Built: $OUT/Kachin-AI-Agent-v1.0.apk"
ls -lh "$OUT/Kachin-AI-Agent-v1.0.apk"
