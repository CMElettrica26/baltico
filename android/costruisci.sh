#!/bin/sh
set -e; cd "$(dirname "$0")"; J=/usr/lib/android-sdk/platforms/android-23/android.jar; rm -rf out; mkdir -p out/gen out/cl
aapt package -f -m -J out/gen -M AndroidManifest.xml -S res -A assets -I $J -0 arsc -F out/a.apk
python3 firma.py out/a.apk
javac -nowarn -source 8 -target 8 -encoding UTF-8 -bootclasspath $J -d out/cl $(find src out/gen -name '*.java') 2>&1 | grep -v -E 'warning|JAVA_TOOL|^Note|warnings$' || true
dalvik-exchange --dex --min-sdk-version=26 --output=out/classes.dex out/cl
(cd out && aapt add a.apk classes.dex >/dev/null && zipalign -f -p 4 a.apk b.apk)
[ -f .pw ] || python3 -c "import secrets;print(secrets.token_hex(16),end='')" > .pw
export CH="$(cat .pw)"
[ -f chiave.jks ] || keytool -genkeypair -keystore chiave.jks -alias b -keyalg RSA -keysize 3072 -validity 10950 -storepass "$CH" -keypass "$CH" -dname "CN=Baltico" 2>/dev/null
apksigner sign --ks chiave.jks --ks-key-alias b --ks-pass env:CH --key-pass env:CH --out out/Baltico.apk out/b.apk
apksigner verify --verbose --min-sdk-version 26 out/Baltico.apk | head -5
