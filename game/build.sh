#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
sdk=${ANDROID_HOME:?}
tools="$sdk/build-tools/35.0.0"
jar="$sdk/platforms/android-35/android.jar"
if [[ ! -x "$tools/d8" || ! -f "$jar" ]]; then
  "$sdk/cmdline-tools/latest/bin/sdkmanager" 'build-tools;35.0.0' 'platforms;android-35'
fi
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir "$work/classes"
javac --release 8 -encoding UTF-8 -cp "$jar" -d "$work/classes" *.java
java -cp "$work/classes" io.github.kalser1.winteract.Test
"$tools/d8" --lib "$jar" --min-api 23 --output "$work" "$work"/classes/io/github/kalser1/winteract/{Main,Race}*.class
"$tools/aapt2" compile --dir res -o "$work/res.zip"
"$tools/aapt2" link -o "$work/base.apk" -I "$jar" --manifest AndroidManifest.xml --version-name "$(cat VERSION)" --version-code 1 "$work/res.zip"
zip -qj "$work/base.apk" "$work/classes.dex"
"$tools/zipalign" -f 4 "$work/base.apk" "$work/aligned.apk"
if [[ -n "${KEYSTORE_BASE64:-}" ]]; then
  printf %s "$KEYSTORE_BASE64" | base64 -d > "$work/release.p12"
else
  export KEY_PASSWORD=$(openssl rand -hex 24)
  keytool -genkeypair -keystore "$work/release.p12" -storepass:env KEY_PASSWORD -keyalg RSA -keysize 3072 -validity 10000 -alias winter -dname "CN=Winter Act"
fi
"$tools/apksigner" sign --ks "$work/release.p12" --ks-pass env:KEY_PASSWORD --out ../WinterAct.apk "$work/aligned.apk"
"$tools/apksigner" verify --verbose ../WinterAct.apk
"$tools/aapt2" dump badging ../WinterAct.apk
