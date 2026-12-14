# Pilote Launcher 1.5.1

[Polski](README.md) · English · [Français](README.fr.md)

Full-screen home app for a motorhome. Tested on the Samsung SM-T710 with LineageOS 21 (Android 14). The APK requires Android 9 or later. No root required for the launcher.

## Getting started

- Set Pilote as the default home app. The built-in [Xperience panel](https://github.com/kusznier/Pilote_camper_web_interface/tree/f3006538c55f90ef8aa1b933703304be6eefd0a7) opens at startup. Press Back to open the menu. Select **Settings → Language → English**. The language is stored on the device and applies to the launcher and both built-in panels. Other apps use their own settings.
- **Offline demo** uses simulated readings. Network requests are blocked in this WebView and controls reset on exit.
- **Camper panel** initially uses demo data. For a live connection, open the panel gear, select **Camper Wi-Fi**, enter the actual Scheiber host and choose **Connect (live mode)**. Check for SCHEIBER OK and current data. Physical commands require manual unlocking. Do not rely solely on this app for safety-critical equipment. Keep the controller on a trusted network.
- **Apps** opens installed apps directly. The browser shortcut uses LineageOS Jelly. Restore the previous home app under **Settings → Default home app**.
- **Settings → Web panel address** optionally sets a separate startup page. Use HTTPS or trusted local HTTP. JavaScript and DOM storage are enabled. Choose a read-only start URL. Main GET failures retry after 5, 10, 20, 40 and then 60 seconds. Tap ☰ to return, or hold it to move it. Removing an address does not clear cookies.
- The Wi-Fi icon shows a local connection. Internet access and Scheiber connectivity are independent.

## Standby and hardware

On external power or with an active USB data connection, a black overlay appears about six seconds before Android's screen timeout. Double tap to dismiss it. Disable this in Settings. It keeps Android awake and uses more power than hardware sleep. Use Home or Power after hardware sleep. While covered, the panel defers rendering but keeps WebSocket and stale-data checks running. The optional SM-T710 Magisk service uses the cached process ID in pilote-eco to select CPU limits. The APK does not install this service or change charging, lock screen or system taskbar settings.

The 1024 × 600 layout was tested in desktop Chromium. The APK cannot run on Android 4.4.2. Test demo-en.html separately in a compatible browser. The panel uses WebSocket and does not replace an OEM USB, MCU or CAN interface. Keep the original hardware connected until verified.

## Build

Use Python 3, JDK, zip, Android Platform 36 and Build Tools 37. Set ANDROID_JAR to android.jar and ANDROID_BUILD_TOOLS to the tools directory. KEYFILE and PASSFILE must point to a signing keystore and a password file outside the repository. Use the same password for key and store. Keep them private and reuse the signing key for updates.

Run `bash build.sh` or pass the pinned index.html path as the first argument. The script verifies SHA-256, builds Pilote.apk and writes browser editions to build/browser. Install with `adb install --no-streaming --no-incremental -r Pilote.apk`.
