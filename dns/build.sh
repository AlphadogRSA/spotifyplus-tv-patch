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
python3 tests/test_update_contract.py
python3 patch.py
javac -d tests/out Packet.java tests/Check.java UpdatePolicy.java tests/UpdatePolicyCheck.java
java -ea -cp tests/out za.co.alphadogrsa.spotifyvpn.UpdatePolicyCheck
java -ea -cp tests/out za.co.alphadogrsa.spotifyvpn.Check
javac -encoding UTF-8 -source 8 -target 8 -classpath "$jar" -d classes *.java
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
if [[ -n "${SPOTIFY_SIGNING_KEYSTORE_B64:-}" && -n "${SPOTIFY_SIGNING_PASSWORD:-}" ]]; then
    printf '%s' "$SPOTIFY_SIGNING_KEYSTORE_B64" | base64 -d > "$key"
    export PASS="$SPOTIFY_SIGNING_PASSWORD"
    test -n "${SPOTIFY_SIGNING_CERT_SHA256:-}" # future production signing is pinned
elif [[ "${SPOTIFY_SIGNING_BOOTSTRAP:-}" == 1 && -f recovery-cert.pem ]]; then
    export PASS=$(openssl rand -hex 32)
    echo "::add-mask::$PASS"
    keytool -genkeypair -storetype PKCS12 -keystore "$key" -storepass:env PASS -alias deck -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=SpotifyPlus TV"
    printf '%s' "$PASS" > "$RUNNER_TEMP/spotifyplus-key-pass.txt"
    tar -C "$RUNNER_TEMP" -cf "$RUNNER_TEMP/spotifyplus-recovery.tar" spotifyplus-release.p12 spotifyplus-key-pass.txt
    mkdir -p ../recovery
    openssl cms -encrypt -binary -aes256 -in "$RUNNER_TEMP/spotifyplus-recovery.tar" -outform DER -out ../recovery/SpotifyPlus-signing-backup.cms recovery-cert.pem
    rm -f "$RUNNER_TEMP/spotifyplus-recovery.tar" "$RUNNER_TEMP/spotifyplus-key-pass.txt"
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
if [[ -n "${SPOTIFY_SIGNING_CERT_SHA256:-}" ]]; then
    grep -Fx "Signer #1 certificate SHA-256 digest: $SPOTIFY_SIGNING_CERT_SHA256" ../out/Certificate.txt
fi
apksigner verify --verbose "$apk"
zipalign -c 4 "$apk"
aapt dump badging "$apk" > final.txt
grep "^package: name='za.co.alphadogrsa.spotifyplus'.*versionName='1.3.3'" final.txt
grep -Fx "application-label:'Spotify+'" final.txt
grep "leanback-launchable-activity: name='za.co.alphadogrsa.spotifyvpn.Home'" final.txt
if grep WRITE_SECURE_SETTINGS final.txt; then exit 1; fi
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
sed -i -e "s/versionName: 1.3.3$/versionName: 1.3.3.1/" -e "s/versionCode: '2340205'/versionCode: '2340206'/" decoded/apktool.yml
build_payload
mkdir -p ../upgrade-test
apksigner sign --ks "$key" --ks-pass env:PASS --out ../upgrade-test/upgrade-test.apk aligned.apk
apksigner verify --print-certs ../upgrade-test/upgrade-test.apk > ../upgrade-test/Certificate.txt
diff <(grep 'certificate SHA-256 digest' ../out/Certificate.txt) <(grep 'certificate SHA-256 digest' ../upgrade-test/Certificate.txt)
aapt dump badging ../upgrade-test/upgrade-test.apk | grep "^package: name='za.co.alphadogrsa.spotifyplus'.*versionCode='2340206'.*versionName='1.3.3.1'"
cp "$RUNNER_TEMP/spotifyplus-yml" decoded/apktool.yml
cp README.md ../out/Notes.md
cd ../out
sha256sum SpotifyPlus-TV.apk | tee SHA256SUMS.txt

