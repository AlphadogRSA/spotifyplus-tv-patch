<div align="center">

# Spotify+

### Your music. Your TV. Your way.

A more personalised listening experience for Android TV.

**Native TV Settings · Themes · Sleep timer · Integrated DNS filtering · In-app updates**

Developed by [AlphadogRSA](https://github.com/AlphadogRSA)

[Download Latest APK](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/latest/download/SpotifyPlus-TV.apk) · [Latest Release](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/latest) · [Report an Issue](https://github.com/AlphadogRSA/spotifyplus-tv-patch/issues)

## Permanent Downloader code

# `2834429`

[Download using this code](https://aftv.news/2834429)

</div>

---

## About Spotify+

Spotify+ is an independent Android TV project that adds useful customisation and convenience features to the existing Spotify TV experience. Designed to be used from your sofa with a TV remote, it gives you access to appearance settings, listening controls, integrated DNS filtering and a streamlined update experience without requiring a separate setup app.

Spotify+ is an unofficial project. A Spotify account is still required; it is not a Premium subscription and does not change your account entitlements.

## Latest release

| | |
| --- | --- |
| Version | **1.3.4** |
| Released | 28 December 2026 |
| Platform | Android TV 9+ |
| Architecture | 32-bit ARM application support |
| Download | [SpotifyPlus-TV.apk](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/latest/download/SpotifyPlus-TV.apk) |
| Downloader | **2834429** |
| Release notes | [What's new in 1.3.4](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/tag/v1.3.4) |

The Downloader code always points to the latest production APK. You do not need a new code for every update.

## What's new in 1.3.4

- **New branded startup screen:** the AlphaDog RSA logo and a required update check greet you before the player opens.
- **Simplified startup:** once the update check and initial DNS setup are complete, Spotify+ opens the player automatically.
- **Everything in one place:** the extra controls are located in the actual Spotify Settings/profile menu, with the familiar TV interface.
- **EQ removed:** the graphic equaliser is no longer part of Spotify+.
- **Normal app update:** if you already have version 1.3.3, the latest release is intended to install over it without an uninstall.

## Features

### Personalise your TV

- Seven appearance presets: Spotify Original, Aurora, Midnight, Ember, Ocean, Rose and Solar.
- Artwork blur and cinematic motion.
- Remote-friendly Settings, with familiar navigation and focus states.
- Appearance and convenience options in the Spotify+ section in Settings.

### Listening and convenience

- Set a sleep timer and cancel it when you wish.
- Player-local mute option for detected advertising; results may vary.
- Manage DNS status and stop filtering directly from Settings.
- Open the About section for version and developer information.

### DNS filtering

- Integrated DNS filtering with automatic setup and restart after reboot.
- No PC, ADB or root required for normal setup.
- Accept the Android VPN permission once to enable the feature.
- Stop filtering and exit at any time through the app's controls.

DNS filtering does not guarantee blocking every advertisement, particularly adverts delivered within a stream. Spotify+ uses AdGuard DNS and requests Android's local VPN permission; it is not a full-network tunnelling VPN. Android allows only one active VPN at a time.

### Easy updates

- A required update check at startup.
- A **Check for updates** option in the Spotify Settings menu.
- In-app download of available updates and Android's normal installation confirmation.
- One permanent Downloader code for manual installation or updates.

## Compatibility

Spotify+ is designed for Android TV 9 or newer with support for 32-bit ARM applications. You need an internet connection and a Spotify account. Compatibility with other TV systems, phones, computers or ARM64-only devices is not guaranteed.

## Installation

### Recommended: Downloader

1. Open Downloader on your Android TV.
2. Enter **`2834429`** and select **Go**.
3. Wait for the APK to download.
4. If Android asks, allow **Install unknown apps** for Downloader.
5. Select **Install** and open Spotify+.

You can also use the [direct APK download](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/latest/download/SpotifyPlus-TV.apk) or [short link](https://aftv.news/2834429).

### First launch

1. The AlphaDog RSA startup screen checks for app updates.
2. Install any required update from the prompt. If the check fails, use Retry or Exit.
3. When Android requests DNS/VPN permission, accept it using your remote.
4. Spotify+ opens the Spotify player when setup is ready. Sign in if required.
5. Open Spotify Settings and look for **Spotify+** to access the additional options.

### Existing users

- **Already on 1.3.3?** Update using the permanent code or the in-app update prompt. Do not uninstall the app first.
- **Using a version older than 1.3.3?** Install the new release alongside the old one and sign in again if needed. Stop the old app's DNS filtering first.
- Existing versions remain available under [Releases](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases).

## Where are the Spotify+ settings?

Open Spotify's normal Settings/profile menu using your TV remote. The Spotify+ section contains Appearance, Artwork blur, Cinematic motion, Hide promotions, Mute detected ads, DNS filtering, Check for updates, Stop filtering and exit, Sleep timer, and About.

## Troubleshooting

| Issue | What to try |
| --- | --- |
| Downloader cannot install the APK | Allow installation from Downloader and confirm your TV meets the compatibility requirements. |
| Startup update check fails | Check the internet connection and select Retry. Exit if you cannot connect. |
| Another VPN is active | Disconnect the other VPN or stop DNS filtering in an older Spotify+ app, then retry. |
| DNS permission was declined | Select Retry and approve the Android system prompt. |
| In-app update cannot install | Allow installation from Spotify+ when prompted, then retry. Keep your current installation if Android reports a signature incompatibility. |
| Where is the EQ? | The equaliser was removed in 1.3.4. Your normal TV volume controls are unchanged. |

## Testing and feedback

Version 1.3.3 was reported working on a real Android TV. Version 1.3.4 has passed automated build and Settings tests. Android TV playback and remote navigation should be confirmed on your device. Please report any TV-specific display, login or playback issue.

[Report an issue](https://github.com/AlphadogRSA/spotifyplus-tv-patch/issues) with your TV model, Android version, app version, and a description of what happened. Do not include passwords, authentication tokens or private account information.

## Previous releases

| Release | Highlights |
| --- | --- |
| [1.3.4](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/tag/v1.3.4) | Current: branded startup check and settings integration; EQ removed |
| [1.3.3](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/tag/v1.3.3) | Permanent update channel and Downloader code |
| [1.3.2.2](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/tag/v1.3.2.2) | Automatic DNS setup and startup after reboot |
| [1.3.0.9](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/tag/v1.3.0.9) | Earlier TV appearance and settings release |

All official project builds and corresponding checksums are available under [GitHub Releases](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases).

## Credits and licensing

Spotify+ is maintained by [Tumelo Rathebe / AlphadogRSA](https://github.com/AlphadogRSA). The project's original extension source is licensed under the [MIT License](LICENSE); third-party components and earlier releases retain their respective license notices.

### Credits and acknowledgements

Credit belongs to the developers and communities behind each respective project. Referencing them here acknowledges their work; it does not imply that they developed, endorsed or support this TV build.

| Developer / project | Contribution or inspiration |
| --- | --- |
| [Tumelo Rathebe / AlphadogRSA](https://github.com/AlphadogRSA) | Maintains Spotify+ for Android TV. |
| [Devon Shoutz / LeNerd46 — SpotifyPlus](https://github.com/LeNerd46/SpotifyPlus) | Inspiration for personalisation and listening controls; upstream MIT notice retained. |
| [coldMEW — Hush](https://github.com/coldMEW/Hush) | Historical contribution to earlier releases (GPL-3.0); notice retained. |
| [SideloadLabs — EeveeSpotifyReincarnated](https://github.com/SideloadLabs/EeveeSpotifyReincarnated) | Historical inspiration for earlier presentation and lyrics features. |
| [Spicetify contributors](https://github.com/spicetify/cli) | Inspiration for appearance customisation. |
| [ReVanced developers](https://github.com/ReVanced/revanced-patcher) | Open-source tools. |
| [LRCLIB contributors](https://lrclib.net/docs) | Historical lyrics data service. |
| [Apktool / iBotPeaches contributors](https://github.com/iBotPeaches/Apktool) and [REAndroid / APKEditor contributors](https://github.com/REAndroid/APKEditor) | Open-source tools. |
| [Android Open Source Project](https://source.android.com/) | Android development tools; notices retained. |

See the [inspiration notes](assets/INSPIRATION.md), [SpotifyPlus MIT notice](assets/SPOTIFYPLUS-LICENSE.txt) and [Hush source notice](https://github.com/AlphadogRSA/spotifyplus-tv-patch/blob/v1.3.0.9/assets/HUSH-NOTICE.txt) for attribution details.

Spotify's original client, trademarks, artwork, music and recordings remain the property of their respective rightsholders. Spotify+ is independent and is not endorsed by Spotify. The project is provided as-is.

---

<div align="center">

**Spotify+** · **Downloader 2834429**

[Get the latest version](https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/latest/download/SpotifyPlus-TV.apk) · [AlphaDog RSA](https://www.alphadogrsa.co.za/)

</div>
