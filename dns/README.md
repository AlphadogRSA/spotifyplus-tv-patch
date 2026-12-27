# Spotify+ TV VPN 1.3.2.1 • Android TV preview

Install SpotifyPlus-VPN-TV.apk on Android TV 9+ with 32-bit ARM support. Launch Spotify+ VPN, select **Enable ad blocker**, confirm, and approve Android's VPN prompt once. No PC, root or ADB needed. The foreground service restarts after Android sends BOOT_COMPLETED. **Turn off filtering and auto-start** disables both. Force-stop, revoked permission, OEM battery controls or another VPN can prevent startup. Reopen the app to check status.

Uses a local VPN slot for standard system IPv4 UDP DNS requests only. Lookups go to AdGuard's public filtering service over HTTPS. Audio and video stay on the normal connection. No query log is kept. Apps with their own DNS, strict Private DNS, TCP DNS and in-stream ads may bypass filtering or fail. The service stops after sustained resolver errors on a validated connection to allow normal DNS. Disable filtering if connectivity breaks. This is not a privacy tunnel.

Separate package za.co.alphadogrsa.spotifyvpn, separate sign-in, single-build signing key. If you used the older ADB version, restore its DNS settings there first. Hush helper setup remains unavailable. Based on [Spotify+ TV 1.3.0.9 and its licences](https://github.com/AlphadogRSA/spotifyplus-tv-patch/tree/v1.3.0.9). Unofficial preview. Physical TV playback, login, filtering and reboot behaviour need device testing.

The original Spotify media boot receiver is disabled. Only the VPN is set to start automatically after approval.

External Spotify media browsing is disabled to prevent background media discovery from starting the inactive player on boot. Use the player directly.
