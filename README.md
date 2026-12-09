# Grab Number Scanner 📱⚡

An Android utility app designed for delivery and ride-hailing drivers (e.g., Grab, ShopeeFood) who use a dual-phone setup. The app scans phone numbers directly from the screen of a secondary phone (or printed paper/receipts) using on-device OCR and automatically launches the system dialer to place cellular calls immediately.

---

## 📸 Screenshots

<p align="center">
  <img src="docs/images/light.png" width="260" alt="Light mode" />
  &nbsp;&nbsp;
  <img src="docs/images/dark.png" width="260" alt="Dark mode" />
</p>

<p align="center"><i>Light and dark mode. The camera preview above is the emulator's test scene.</i></p>

---

## ✨ Features

- ⚡ **Ultra-Fast On-Device OCR:** Powered by Google ML Kit Text Recognition and Android CameraX. Completely offline with zero latency and high privacy preservation.
- 📞 **Comprehensive Phone Number Detection:**
  - Full support for Vietnamese mobile prefixes (`03x`, `05x`, `07x`, `08x`, `09x`) and landlines (`02x`).
  - Full support for international phone numbers in standard E.164 formats (`+...`, `00...`).
- 🎯 **2-Frame Consecutive Confirmation:** Requires matching phone numbers across 2 consecutive frames (~150ms) to prevent accidental triggers from order codes, invoice totals, or balances.
- 📳 **Haptic Feedback:** Vibrates subtly upon successful detection right before launching the dialer.
- 🚀 **Quick Launch:** A Quick Settings tile and a home-screen widget open the scanner in one tap, without hunting for the app icon. The tile needs Android 7.0 (API 24) or higher; older devices still run the app normally.
- 🌗 **Light / Dark Switch:** A switch next to the language button. On first launch it follows the system theme, then remembers your choice. Switching does not restart the camera.
- 💡 **Smart Flashlight Control:** Dedicated hardware torch toggle that works even while scanning is paused.
- 🌐 **Multi-Language Support (7 Languages):** Seamless real-time switching between Vietnamese, English, Chinese, Russian, French, Korean, and Japanese.
- 🪶 **Ultra Lightweight (~1.9 MB):** Small APK using R8 minification, resource shrinking, ABI filters (`arm64-v8a`, `armeabi-v7a`), no Material library, and resources limited to the 7 supported languages.

---

## 🛠 Prerequisites

- Android 6.0 (API Level 23) or higher
- Android Studio (Ladybug / Koala or newer)
- JDK 17
- Compile SDK 35 / Target SDK 35

---

## 🚀 Getting Started

1. Clone this repository:
   ```bash
   git clone https://github.com/VanhAka24/GrabNumberScanner.git
   ```
2. Open the project in **Android Studio**.
3. Allow Gradle to sync dependencies.
4. Connect an Android device with USB debugging enabled, then click **Run** (`Shift + F10`).
5. Grant Camera permission on first launch.
6. Aim the camera at the phone number to automatically detect and launch the dialer.

### Open the scanner faster

- **Quick Settings tile:** swipe down the notification shade, tap the pencil (edit) icon, and drag the **Scan number** tile into the active area.
- **Widget:** long-press the home screen, choose **Widgets**, and add **Scan number**.

The scanner does not run on the lock screen. Unlock the phone first.

---

## 📦 Pre-built APKs

Ready-to-install APK files are available:
- **Release APK (Optimized, ~1.9 MB):** `app/build/outputs/apk/release/app-release.apk`
- **Debug APK (~7.7 MB):** `app/build/outputs/apk/debug/app-debug.apk`

Build them with `./gradlew assembleRelease` or `./gradlew assembleDebug`. APK files are not committed to the repository. The release build is signed with the debug key, so it installs for testing but is not meant for the Play Store.

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).
