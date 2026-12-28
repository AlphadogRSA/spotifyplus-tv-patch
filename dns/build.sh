#!/usr/bin/env bash
set -euo pipefail
mkdir -p out
cd dns
sdk="$ANDROID_HOME"
export PATH="$sdk/build-tools/35.0.0:$PATH"
jar="$sdk/platforms/android-35/android.jar"
mkdir -p assets classes res/drawable-nodpi
gh release download v1.3.0.9 -R AlphadogRSA/spotifyplus-tv-patch -p SpotifyPlus-TV-1.3.0.9.apk -O assets/player.apk
apksigner verify --print-certs assets/player.apk > cert.txt
grep -Fx 'Signer #1 certificate SHA-256 digest: 1ff3a55d2b53b7f232d47584eed11ed4445d0eba6c735212d071e62734fc57a1' cert.txt
aapt dump badging assets/player.apk > player.txt
grep "^package: name='com.spotify.tv.android'.*versionName='1.3.0.9'" player.txt
gh release download v2.12.1 -R iBotPeaches/Apktool -p apktool_2.12.1.jar -O apktool.jar
java -jar apktool.jar d -s assets/player.apk -o decoded
python3 tests/test_launch_contract.py
python3 patch.py
java -jar apktool.jar b decoded -o base.apk
javac -d tests/out Packet.java tests/Check.java
java -ea -cp tests/out za.co.alphadogrsa.spotifyvpn.Check
javac -encoding UTF-8 -source 8 -target 8 -classpath "$jar" -d classes *.java
d8 --min-api 28 --lib "$jar" --output . $(find classes -name '*.class')
python3 - <<'PY'
import zipfile
with zipfile.ZipFile('base.apk','a') as z:
    n=2
    while f'classes{n}.dex' in z.namelist():n+=1
    z.write('classes.dex',f'classes{n}.dex')
PY
zipalign -f 4 base.apk aligned.apk
export PASS=$(openssl rand -hex 24)
keytool -genkeypair -keystore "$RUNNER_TEMP/key.p12" -storepass:env PASS -alias deck -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=SpotifyPlus TV"
apk=../out/SpotifyPlus-TV.apk
apksigner sign --ks "$RUNNER_TEMP/key.p12" --ks-pass env:PASS --out "$apk" aligned.apk
apksigner verify --verbose "$apk"
zipalign -c 4 "$apk"
aapt dump badging "$apk" > final.txt
grep "^package: name='za.co.alphadogrsa.spotifyvpn'.*versionName='1.3.2.2'" final.txt
grep -Fx "application-label:'Spotify+'" final.txt
grep "leanback-launchable-activity: name='za.co.alphadogrsa.spotifyvpn.Home'" final.txt
if grep WRITE_SECURE_SETTINGS final.txt; then exit 1; fi
grep RECEIVE_BOOT_COMPLETED final.txt
aapt dump xmltree "$apk" AndroidManifest.xml > manifest.txt
grep -F 'android.intent.action.BOOT_COMPLETED' manifest.txt
grep -F 'android.permission.BIND_VPN_SERVICE' manifest.txt
grep -F 'za.co.alphadogrsa.spotifyvpn.Filter' manifest.txt
grep -F 'com.spotify.tv.android.SpotifyTVApplication' manifest.txt
grep -F 'com.spotify.tv.android.SpotifyTVActivity' manifest.txt
cp README.md ../out/Notes.md
cd ../out
sha256sum SpotifyPlus-TV.apk | tee SHA256SUMS.txt
