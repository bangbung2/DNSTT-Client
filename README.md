# DNSTT Client Lite (Android)

Android Studio / GitHub Actions project scaffold.

## Build
1. Upload all files to a GitHub repository.
2. Open **Actions** → **Android APK** → **Run workflow**.
3. Download artifact `DNSTT-Client-APK`.

## Current implementation
- Lightweight Kotlin + Jetpack Compose UI.
- Multiple local profiles (add/edit/delete).
- Profile modes: DNSTT + SSH, VLESS, VMess, Trojan.
- DNS resolver field, DNS type selector, UDP transport selector.
- No server credentials are embedded in the repository.

## Important: tunnel engines are not wired yet
The Connect button deliberately reports `ENGINE BELUM TERPASANG`. This project currently builds the profile-management UI only; it does **not** yet establish a DNSTT, SSH, or V2Ray tunnel. A real implementation needs native DNSTT client integration and an Xray/V2Ray core plus Android `VpnService` routing. Do not treat the UI build as a working VPN.

Suggested engine references:
- DNSTT Android-capable project: https://github.com/dnstt-xyz/dnstt_xyz_app
- V2Ray/Xray Android client/core reference: https://github.com/2dust/v2rayNG

DNS type labels such as ST/FT/RX/VX/1F/1FT2 are kept as selectable values only until their exact encoding/engine mapping is confirmed. DNS transport is fixed to UDP in this build.
