<div align="center">

# Spotify+

### A more personalised Spotify experience for Android TV

**Android TV · Remote-friendly controls · Built-in DNS filtering · In-app updates**

Developed and maintained by [Tumelo Rathebe / AlphadogRSA](https://github.com/AlphadogRSA)

[Download latest APK](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/latest/download/SpotifyPlus-TV.apk) · [Release notes](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/latest) · [Report an issue](https://github.com/AlphadogRSA/spotifyplus-tv-patch/issues)

**Permanent Downloader code:**

# `2834429`

<a href="https://aftv.news/2834429">aftv.news/2834429</a>

</div>

---

## What is Spotify+?

Spotify+ is an independent Android TV extension and patch project built around the inspected Spotify TV 1.134.2 ARMv7 client. It brings the existing player and the project's additional controls together in a single installable APK, so you do not need to install a separate Spotify client or DNS filtering app.

The project focuses on the living-room experience: a remote-friendly setup screen, appearance customisation, audio controls, a sleep timer, DNS filtering and a simpler way to stay up to date. Custom player settings are integrated into Spotify's existing Settings/profile interface rather than replacing the music player with a separate streaming service.

**Spotify+ is not an official Spotify product.** It does not provide a Premium subscription, change account entitlements or guarantee access to paid features. A Spotify account is required to use the player. The project is not affiliated with or endorsed by Spotify.

## Quick download

| | Current release |
| --- | --- |
| Version | **1.3.3** — released 28 December 2026 |
| Downloader code | **`2834429`** |
| APK | [SpotifyPlus-TV.apk](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/latest/download/SpotifyPlus-TV.apk) |
| File size | Approximately 6.2 MB |
| Platform | Android TV 9 or newer with 32-bit ARM application support |
| Release notes | [View 1.3.3](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/tag/v1.3.3) |
| Integrity | [SHA-256 checksums](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/download/v1.3.3/SHA256SUMS.txt) |

The Downloader code and permanent APK link point to the **Latest** production release rather than a fixed version. Future compatible releases will use the same code.

### Contents

- [Features](#features)
- [Compatibility](#compatibility)
- [How to install](#how-to-install)
- [First launch and DNS setup](#first-launch-and-dns-setup)
- [Updating Spotify+](#updating-spotify)
- [Troubleshooting](#troubleshooting)
- [Testing and known limitations](#testing-and-known-limitations)
- [Development and source code](#development-and-source-code)
- [Previous releases](#previous-releases)
- [Licensing and credits](#licensing-and-credits)

## Features

### TV-friendly controls and appearance

- **Native settings integration:** custom options use the underlying player's settings menu and TV-style focus controls.
- **Seven appearance presets:** Spotify Original, Aurora, Midnight, Ember, Ocean, Rose and Solar.
- **Artwork blur and cinematic motion:** customise background presentation and visual transitions.
- **Remote navigation:** improved D-pad focus handoff, settings scrolling and navigation between Home, Settings and Search.
- **Keyboard handling:** the original Android keyboard remains in control of text entry. Search avoids unnecessary extension key-routing and settings rescans.
- **About screen:** developer information and a QR link to the project.

### Audio and convenience

- The previously implemented Spotify-only graphic equaliser offers frequency adjustment, reset/flat controls and compatible-device gain adjustment. The 1.3.0.9 player base introduced a ten-control graphic EQ with up to ±6 dB adjustment and 0–6 dB post-gain.
- Audio effects are intended to attach only to verified positive audio sessions owned by the Spotify process, never to the entire TV audio mix. Device support and audio-session discovery determine availability; physical audio effects have not been fully reverified in 1.3.3.
- Sleep timer support is retained from the player base. The legacy timer persists across Spotify process restarts and clears after a TV reboot.
- The experimental custom lyrics feature was retired in 1.3.0.9. See [LYRICS.md](LYRICS.md).

The appearance, EQ and timer code is carried forward from the earlier player build. The current release's full feature matrix has not yet been retested on every TV.

### Built-in DNS filtering

Spotify+ includes an AdGuard DNS integration directly in the app.

- Automatically prompts for Android's VPN permission on first launch.
- Starts filtering after permission is granted and enables **Continue to Spotify+** once the local DNS route is established.
- Resumes automatically after a normal TV reboot when permission is retained.
- Uses DNS-over-HTTPS to the AdGuard resolver for supported system DNS lookups.
- Includes **Retry DNS setup** and **Stop filtering and exit** controls.
- Does not require root, a computer, ADB or manually changing Android Private DNS for the normal setup.

The Android VPN API is used to create a local DNS-only route. It is **not a full traffic tunnelling VPN**: music and video connections use the TV's normal network connection. The filtering implementation handles system IPv4 UDP DNS requests; apps using their own DNS or strict Private DNS may bypass it or have connectivity issues. Domain-level filtering cannot guarantee removal of in-stream audio adverts or all advertising. The older Hush helper and external media browsing are unavailable in this build.

### Permanent in-app updates

Version 1.3.3 introduces a permanent release channel powered by GitHub. There is no separate update server for users to configure.

- The app checks for a newer production release when the setup screen opens.
- Choose **Check for updates** to retry or **Install Spotify+ [version] update** when a newer release is detected.
- The new APK is downloaded only after the user selects the update.
- The updater validates the release, expected package, newer version code, file size, SHA-256 digest and signing certificate before handing the APK to Android.
- Android always controls installation permission and confirmation. Updates do not install silently.
- Update-check or download failures do not force you to abandon the currently installed app.

## Compatibility

| Requirement | Details |
| --- | --- |
| Operating system | Android TV 9+ |
| Architecture | ARMv7 / 32-bit ARM application support; an ARM64-only device without 32-bit support may not work |
| Device input | Android TV remote or compatible D-pad controls |
| Network | Internet access for Spotify, DNS resolution and update checks |
| Spotify account | Required for the underlying Spotify service |
| Installation | Android must allow installation from the app used to obtain the APK |
| Root / ADB | Not required for ordinary installation, DNS filtering or the update flow |

This is a targeted Android TV package, not a universal Android, phone, desktop or Fire TV build. Other hardware, Android variants and audio outputs have not all been tested. Google TV devices are not separately certified; they must meet the Android and architecture requirements.

## How to install

### Recommended: Downloader on your TV

1. Open the **Downloader** app on your Android TV.
2. Enter the permanent code **`2834429`** in the address field and select **Go**.
3. Wait for the APK to finish downloading.
4. If Android asks, enable **Install unknown apps** for Downloader in Settings. Return to Downloader.
5. Confirm **Install** using the Android system installer.
6. Open **Spotify+** from your TV's apps list.

Alternatively, use the permanent [direct APK link](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/latest/download/SpotifyPlus-TV.apk) or [short download link](https://aftv.news/2834429). Download only from the project's official GitHub release or the verified short link above.

### If you already have an older Spotify+ installation

**1.3.3 is a one-time migration to a new application ID.** Earlier Spotify+ builds can remain installed alongside the new app, preserving their existing data.

- Stop DNS filtering in the older app before opening 1.3.3; Android permits only one active VPN service at a time.
- Select the newly installed Spotify+ and sign in again. Older installations use separate app data.
- Do not uninstall or clear an older app simply to work around a signing error.
- Subsequent production releases from 1.3.3 onward are intended to update the new installation in place, using its retained signing key.

## First launch and DNS setup

1. Launch Spotify+. The app automatically asks Android to approve the local VPN/DNS permission, if it has not already been granted.
2. Accept the system permission prompt with your TV remote.
3. Wait for the DNS service to start. Once the route is active, **Continue to Spotify+** becomes available.
4. Select **Continue to Spotify+**, then sign into your Spotify account if prompted.
5. To customise your player, open its Settings/profile menu. The launcher also has a **Spotify+ ad controls** information button.

The setup screen reports whether DNS filtering is active and set to resume after reboot. If permission was declined or the service could not start, select **Retry DNS setup** instead.

To stop filtering, return to the Spotify+ launcher and choose **Stop filtering and exit**. It stops the DNS route and turns off automatic startup until you reopen and set up Spotify+ again. Android's normal VPN settings remain available. This feature does not force the rest of your TV to use a VPN when the service is off.

## Updating Spotify+

You only need to install 1.3.3 manually once.

1. Open Spotify+. The app checks the production release metadata in the background.
2. If the app detects an available newer version, choose **Install Spotify+ [version] update**.
3. If asked, allow Spotify+ itself to install apps in Android's **Install unknown apps** settings, return to Spotify+ and select the update again. This permission is separate from the Downloader installation permission.
4. Wait for the download and integrity checks.
5. Confirm installation in the Android system installer.

There is no need to uninstall a correctly signed newer build or use a new Downloader code every time. If a download fails, retry later. The current installation remains unchanged.

You can always use **[2834429](https://aftv.news/2834429)** as the manual update route because it follows the latest GitHub release.

## Troubleshooting

| What you see | What to try |
| --- | --- |
| App not installed / incompatible APK | Confirm Android TV version and 32-bit ARM support. Use the official project release. Do not delete an existing app merely to bypass a certificate error. |
| Android blocks the installation | Enable installation from the specific source that is requesting it (Downloader for initial setup, Spotify+ for in-app updates). Do not disable unrelated system security settings. |
| Another VPN is active | Stop the old Spotify+ DNS service or disconnect the other VPN in Android settings before retrying. |
| Continue is disabled | Approve the system VPN consent and wait for filtering to start; select Retry DNS setup if the permission was denied. |
| DNS waits for network or AdGuard | Confirm the TV's internet connection, stop filtering if necessary, reopen Spotify+ and retry. Supported connectivity is restored when the local DNS route is closed. |
| Ads continue during playback | Domain filtering does not guarantee in-stream audio ad removal. The Hush helper is not available in the current build. |
| Update unavailable / not installed | Check connectivity, retry later and confirm the app came from this release channel. An invalid, incomplete or differently signed APK will not be installed. |
| Audio effect is unavailable | The EQ depends on a compatible TV audio session and hardware effects. This does not change device-wide volume or guarantee support on every output. |

## Testing and known limitations

The following checks passed for the exact signed 1.3.3 release:

| Check | Result |
| --- | --- |
| APK build, alignment, version, package and signature | Passed |
| Extension source and presentation regression suite | Passed |
| Update version/asset validation tests | Passed |
| Automatic Android consent, denial and retry | Passed on emulator |
| DNS service startup, reboot restoration and explicit stop | Passed on emulator |
| Installation alongside the previous build | Passed on emulator |
| Same-certificate higher-version installation in place | Passed on emulator |
| Existing DNS permission retained after the test upgrade | Passed on emulator |
| Public APK download and SHA-256 | Verified |
| Physical TV installation/use | Successful maintainer-reported real-TV smoke test, 28 December 2026 |

[Build and DNS/update verification](https://github.com/AlphadogRSA/spotifyplus-tv-patch/actions/runs/52299487866) · [Extension tests](https://github.com/AlphadogRSA/spotifyplus-tv-patch/actions/runs/52299487832)

The real-TV report confirms working use on a physical TV, not universal compatibility or a measured performance benchmark. No comprehensive physical-device EQ, sleep timer or audio-filter test is claimed. The emulator verified a same-key in-place upgrade using a higher-version test APK; the first end-to-end in-app download and user-confirmed installation of a future public release is still to be tested.

## Privacy, permissions and integrity

- Spotify+ asks for Android's local VPN permission to handle supported DNS lookups. DNS queries are sent to the AdGuard DNS resolver over HTTPS.
- The built-in updater reads public release metadata from the project's GitHub repository. It does not require a GitHub account or an API token from users.
- The underlying Spotify client handles Spotify authentication and playback normally. The extension does not alter account entitlements or collect Spotify credentials for its own update system.
- Only the expected production package and matching signing certificate are accepted by the updater.
- The private release signing key is retained separately and never belongs in this public repository. Test-only APKs signed with temporary keys must never be published as production updates.

### Verify the download (optional)

For advanced users, compare the APK's SHA-256 digest with the checksum published for the corresponding release, not a different version.

```text
SpotifyPlus-TV.apk (version 1.3.3)
SHA-256: 01e4666e85db17b3e08fd815ea202b572f33873bacb08d4a7de60e39ebde44c9
```

Windows:

```powershell
Get-FileHash .\SpotifyPlus-TV.apk -Algorithm SHA256
```

Linux:

```bash
sha256sum SpotifyPlus-TV.apk
```

Production installation identity: `za.co.alphadogrsa.spotifyplus`.

Production signing certificate SHA-256: `fd2f78509adeff971fbf8891bf4d5501d27fec1ce7575b342d0ad380ed2d92ca`.

## Development and source code

This repository contains the extension source, integration and patching/build tooling, and tests. The matching release source is [tag v1.3.3](https://github.com/AlphadogRSA/spotifyplus-tv-patch/tree/v1.3.3); the `main` branch tracks subsequent documentation and production-build safeguards.

| Source | Purpose |
| --- | --- |
| [dns/Home.java](dns/Home.java) | TV launcher, DNS permission flow and update controls |
| [dns/Filter.java](dns/Filter.java) | Local DNS service and HTTPS resolution |
| [dns/Packet.java](dns/Packet.java) | Supported DNS packet handling |
| [dns/Boot.java](dns/Boot.java) | Permission-gated automatic startup after reboot or installation update |
| [dns/Updater.java](dns/Updater.java) | Release metadata, APK download and verification |
| [dns/UpdatePolicy.java](dns/UpdatePolicy.java) | Version and expected release asset checks |
| [dns/UpdateFiles.java](dns/UpdateFiles.java) | Restricted APK URI for the Android installer |
| [dns/patch.py](dns/patch.py) | Package/manifest and version integration |
| [dns/build.sh](dns/build.sh) | Build, sign and validate the target Android TV APK |
| [dns/tests](dns/tests) / [tests](tests) | DNS/update checks and existing extension regression tests |
| [CI workflow](.github/workflows/dns.yml) | APK build and emulator verification |

The current build uses the verified 1.3.0.9 Android TV base and the pinned Apktool 2.12.1, with Android SDK build-tools 35.0.0 and the Android 35 platform for compilation. The production APK retains the targeted TV/ARM constraints of the underlying base.

Development builds use the repository workflow or `dns/build.sh` with the required JDK, Android SDK, GitHub CLI, Python 3 and a fresh working directory. Run the source contract tests with:

```bash
python3 dns/tests/test_launch_contract.py
python3 dns/tests/test_update_contract.py
```

The normal workflow also compiles the Java packet/update tests and produces a never-published higher-version upgrade fixture. Use the public release as the supported installation package, not a temporary CI artifact. Production builds require the retained signing key, correct package and a strictly increasing version code; a missing or mismatched release key must block publication.

### Reporting issues and contributing

Please use [GitHub Issues](https://github.com/AlphadogRSA/spotifyplus-tv-patch/issues) and include:

- Spotify+ version and TV make/model.
- Android TV version and, if known, CPU architecture.
- Exact steps to reproduce the issue.
- The text shown by the installer, DNS setup or update screen.
- Whether it happens after a normal reboot, fresh installation or update.

Do not post account credentials, authentication tokens, private signing material or sensitive diagnostic logs. Contributions to the project's code, bug reports and documented device compatibility findings are welcome.

## Previous releases

| Version | Notes |
| --- | --- |
| [1.3.3](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/tag/v1.3.3) | Current production migration release: permanent update channel, new package, retained signing key. |
| [1.3.2.2](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/tag/v1.3.2.2) | Automatic DNS setup and reboot restoration; no in-app updater. |
| [1.3.2.1](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/tag/vpn-v1.3.2.1) | Previous integrated DNS build with manual initial enable step. |
| [1.3.1.0](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/tag/dns-v1.3.1.0) | Earlier DNS preview requiring ADB permission. |
| [1.3.0.9](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/tag/v1.3.0.9) | Legacy UI, EQ, Hush helper and Windows ADB installer. |

<details>
<summary>Legacy 1.3.0.9 documentation and installation</summary>

The earlier player used the original application ID `com.spotify.tv.android` and a different signing certificate. It is a separate installation from 1.3.3. Its Windows installer, Hush setup and ADB instructions do **not** apply to the current release.

- [1.3.0.9 archived README](https://github.com/AlphadogRSA/spotifyplus-tv-patch/blob/v1.3.0.9/README.md)
- [Legacy Windows installer ZIP](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/download/v1.3.0.9/SpotifyPlus-TV-1.3.0.9-Windows-Installer.zip)
- [Legacy audio documentation](https://github.com/AlphadogRSA/spotifyplus-tv-patch/blob/v1.3.0.9/AUDIO.md)
- [Hush helper documentation](https://github.com/AlphadogRSA/spotifyplus-tv-patch/blob/v1.3.0.9/HUSH.md)
- [Historical device verification](VERIFICATION.md)

</details>

## Licensing and credits

The project's extension code, build tooling and tests are open source under their respective licenses. These licenses do not extend to Spotify's proprietary application binaries, branding, artwork, music, or recordings. All third-party content and trademarks remain the property of their respective rightsholders.

- Original TV UI and audio implementation: [MIT License](LICENSE).
- Legacy Hush helper and adaptations: GPL-3.0, [pinned upstream source](https://github.com/AlphadogRSA/spotifyplus-tv-patch/tree/v1.3.0.9/hush) and [license notice](https://github.com/AlphadogRSA/spotifyplus-tv-patch/blob/v1.3.0.9/assets/HUSH-COPYING.txt).
- Kotlin ReVanced host module: [GPL-3.0-only](revanced/COPYING).

### Credits and acknowledgements

Credit belongs to the developers and communities behind each respective project. Referencing them here acknowledges their work; it does not imply that they developed, endorsed or support this TV build.

| Developer / project | Contribution or inspiration |
| --- | --- |
| [Tumelo Rathebe / AlphadogRSA](https://github.com/AlphadogRSA) | Maintains this Android TV project, TV integration, builds and installer. |
| [Devon Shoutz / LeNerd46 — SpotifyPlus](https://github.com/LeNerd46/SpotifyPlus) | Inspiration for themes, motion, sleep timer and custom lyrics. The upstream MIT notice is retained; mobile hooks, fonts and assets are not copied. |
| [coldMEW — Hush](https://github.com/coldMEW/Hush) | Eight helper source files adapted from Hush 2.0.2, pinned at `4e9ded397338de5c69b1784c636feb3d34a8de01`, were embedded in the legacy 1.3.0.9 build under GPL-3.0. Hush setup is unavailable in the current build. |
| [SideloadLabs — EeveeSpotifyReincarnated](https://github.com/SideloadLabs/EeveeSpotifyReincarnated) | Historical inspiration for the retired experimental lyrics feature and presentation controls. No Eevee code, binaries, assets or iOS hooks are incorporated. |
| [Spicetify contributors](https://github.com/spicetify/cli) | Inspiration for CSS-based presentation customization. No Spicetify source, extensions or assets are bundled. |
| [ReVanced developers](https://github.com/ReVanced/revanced-patcher) | Official patching framework used by the Kotlin build host, with pinned CLI tooling. |
| [LRCLIB contributors](https://lrclib.net/docs) | Public API used by the retired experimental lyrics lookup in earlier releases. |
| [Apktool / iBotPeaches contributors](https://github.com/iBotPeaches/Apktool) and [REAndroid / APKEditor contributors](https://github.com/REAndroid/APKEditor) | APK decoding/rebuilding and split-merging tools used in the release build. |
| [Android Open Source Project](https://source.android.com/) | Android SDK signing/alignment tools and official ADB platform-tools; bundled tool notices are retained. |

See the [inspiration notes](assets/INSPIRATION.md), [SpotifyPlus MIT notice](assets/SPOTIFYPLUS-LICENSE.txt) and [Hush source notice](https://github.com/AlphadogRSA/spotifyplus-tv-patch/blob/v1.3.0.9/assets/HUSH-NOTICE.txt) for attribution details.

DNS filtering uses the AdGuard DNS resolver through Android's local VPN API. The updater uses GitHub Releases. This project is independently maintained and is provided as-is without a warranty.

---

<div align="center">

**Spotify+ · Maintained by AlphadogRSA**

[Latest release](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/latest) · [Permanent Downloader code: 2834429](https://aftv.news/2834429)

</div>
