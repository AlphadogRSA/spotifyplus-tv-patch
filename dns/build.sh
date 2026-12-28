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
python3 tests/test_startup_contract.py
python3 tests/test_update_contract.py
python3 patch.py
python3 replace_player_dex.py decoded/classes5.dex
cp ../player/assets/spotifyplus-settings.js decoded/assets/spotifyplus-settings.js
cp brand.webp decoded/assets/alphadog-rsa-logo-v2.webp
echo "af9293b3ef2a2a6fac7a0733f9f55df92ed0dc563a6373ed0ff9894c3149c721  decoded/assets/alphadog-rsa-logo-v2.webp" | sha256sum --check
javac -d tests/out Packet.java tests/Check.java UpdatePolicy.java tests/UpdatePolicyCheck.java
java -ea -cp tests/out za.co.alphadogrsa.spotifyvpn.UpdatePolicyCheck
java -ea -cp tests/out za.co.alphadogrsa.spotifyvpn.Check
javac -encoding UTF-8 -source 8 -target 8 -classpath "$jar" -d classes *.java ../player/src/dev/aurora/tvpatch/*.java
d8 --min-api 28 --lib "$jar" --output . $(find classes -name '*.class')
function build_payload(){
  rm -f base.apk
  java -jar apktool.jar b -f decoded -o base.apk
  python3 - <<'PY'
import zipfile
with zipfile.ZipFile('base.apk','a') as z:
    n=2
    while f'classes{n}.dex' in z.namelist():n+=1
    z.write('classes.dex',f'classes{n}.dex')
PY
  zipalign -f 4 base.apk aligned.apk
}
umask 077
key="$RUNNER_TEMP/spotifyplus-release.p12"
trap 'rm -f "$key" "$RUNNER_TEMP/spotifyplus-recovery.tar" "$RUNNER_TEMP/spotifyplus-key-pass.txt"' EXIT
EXPECTED_CERT=fd2f78509adeff971fbf8891bf4d5501d27fec1ce7575b342d0ad380ed2d92ca
release_signing=false
if [[ -n "${SPOTIFY_SIGNING_KEYSTORE_B64:-}" || -n "${SPOTIFY_SIGNING_PASSWORD:-}" ]]; then
    test -n "${SPOTIFY_SIGNING_KEYSTORE_B64:-}"
    test -n "${SPOTIFY_SIGNING_PASSWORD:-}"
    printf '%s' "$SPOTIFY_SIGNING_KEYSTORE_B64" | base64 -d > "$key"
    export PASS="$SPOTIFY_SIGNING_PASSWORD"
    release_signing=true
else
    if [[ "${SPOTIFY_REQUIRE_RELEASE_KEY:-}" == 1 ]]; then echo "A retained signing key is required" >&2; exit 1; fi
    echo "TEST ONLY: temporary key; not a release artifact"
    export PASS=$(openssl rand -hex 32)
    echo "::add-mask::$PASS"
    keytool -genkeypair -storetype PKCS12 -keystore "$key" -storepass:env PASS -alias deck -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=SpotifyPlus test only"
fi
build_payload
apk=../out/SpotifyPlus-TV.apk
apksigner sign --ks "$key" --ks-pass env:PASS --out "$apk" aligned.apk
apksigner verify --print-certs "$apk" > ../out/Certificate.txt
if [[ "$release_signing" == true ]]; then
    grep -Fx "Signer #1 certificate SHA-256 digest: $EXPECTED_CERT" ../out/Certificate.txt
fi
apksigner verify --verbose "$apk"
python3 replace_player_dex.py --verify "$apk"
zipalign -c 4 "$apk"
aapt dump badging "$apk" > final.txt
grep "^package: name='za.co.alphadogrsa.spotifyplus'.*versionName='1.3.4'" final.txt
grep -Fx "application-label:'Spotify+'" final.txt
grep "leanback-launchable-activity: name='za.co.alphadogrsa.spotifyvpn.Home'" final.txt
if grep -E "WRITE_SECURE_SETTINGS|android.permission.DUMP" final.txt; then exit 1; fi
grep RECEIVE_BOOT_COMPLETED final.txt
grep REQUEST_INSTALL_PACKAGES final.txt
aapt dump xmltree "$apk" AndroidManifest.xml > manifest.txt
grep -F 'android.intent.action.BOOT_COMPLETED' manifest.txt
grep -F 'android.permission.BIND_VPN_SERVICE' manifest.txt
grep -F 'za.co.alphadogrsa.spotifyvpn.Filter' manifest.txt
grep -F 'za.co.alphadogrsa.spotifyvpn.UpdateFiles' manifest.txt
grep -F 'za.co.alphadogrsa.spotifyplus.updates' manifest.txt
grep -F 'com.spotify.tv.android.SpotifyTVApplication' manifest.txt
grep -F 'com.spotify.tv.android.SpotifyTVActivity' manifest.txt
# A separate, never-published higher-version APK checks Android's in-place update.
cp decoded/apktool.yml "$RUNNER_TEMP/spotifyplus-yml"
sed -i -e "s/versionName: 1.3.4$/versionName: 1.3.4.1/" -e "s/versionCode: '2340207'/versionCode: '2340208'/" decoded/apktool.yml
build_payload
mkdir -p ../upgrade-test
apksigner sign --ks "$key" --ks-pass env:PASS --out ../upgrade-test/upgrade-test.apk aligned.apk
apksigner verify --print-certs ../upgrade-test/upgrade-test.apk > ../upgrade-test/Certificate.txt
diff <(grep 'certificate SHA-256 digest' ../out/Certificate.txt) <(grep 'certificate SHA-256 digest' ../upgrade-test/Certificate.txt)
aapt dump badging ../upgrade-test/upgrade-test.apk | grep "^package: name='za.co.alphadogrsa.spotifyplus'.*versionCode='2340208'.*versionName='1.3.4.1'"
cp "$RUNNER_TEMP/spotifyplus-yml" decoded/apktool.yml
cp README.md ../out/Notes.md
cd ../out
sha256sum SpotifyPlus-TV.apk | tee SHA256SUMS.txt


