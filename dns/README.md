# Spotify+ TV DNS 1.3.1.0 • Android TV preview

Single APK for Android TV 9+ with 32-bit ARM support. Based on [Spotify+ TV 1.3.0.9](https://github.com/AlphadogRSA/spotifyplus-tv-patch/tree/v1.3.0.9). The AdGuard control from [Android TV Debloat](https://github.com/AlphadogRSA/android-tv-debloat) is built into the launch screen. Select Continue to Spotify+ for playback. Open Spotify+ DNS from the TV launcher again to manage filtering.

Installs alongside your original player with a separate sign-in. This preview uses a one-build key. Restore DNS before uninstalling or changing builds. Hush shell setup is disabled in this package. No physical TV testing yet. Sign-in and playback with a changed package ID are unverified.

## Enable the ad blocker

Using an authorised ADB computer connected to just this TV, run

```
adb shell pm grant za.co.alphadogrsa.spotifydns android.permission.WRITE_SECURE_SETTINGS
```

This grants the entire app broad protected settings access. Choose Enable ad blocker and confirm. The app backs up the original settings on the TV. Check internet and playback. To remove the permission after setup run

```
adb shell pm revoke za.co.alphadogrsa.spotifydns android.permission.WRITE_SECURE_SETTINGS
```

Grant again to restore. Disable debugging after use. If connectivity fails, restore previous DNS. Android Private DNS sends system lookups to dns.adguard-dns.com. This affects the whole TV and cannot block all in-stream ads. Apps using their own DNS may bypass filtering. Spotify+ Settings also includes Mute detected ads.

Unofficial project. [Source and licence notices](https://github.com/AlphadogRSA/spotifyplus-tv-patch/tree/v1.3.0.9).