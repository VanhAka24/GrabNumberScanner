# Grab Number Scanner

An Android app for delivery and ride-hailing drivers (Grab, ShopeeFood and similar) who carry two phones. Point the camera at the screen of the second phone, or at a receipt or a piece of paper, and the app reads the phone number and opens the system dialer with it.

<p align="center">
  <img src="docs/images/light.png" width="260" alt="Light mode" />
  &nbsp;&nbsp;
  <img src="docs/images/dark.png" width="260" alt="Dark mode" />
</p>

<p align="center"><i>Light and dark mode. The camera view is the emulator's test scene.</i></p>

## What it does

Text recognition runs on the phone with Google ML Kit and CameraX, so it works offline and nothing is uploaded.

It recognizes Vietnamese mobile numbers (`03x`, `05x`, `07x`, `08x`, `09x`), landlines (`02x`), and international numbers in E.164 form (`+...` or `00...`).

A number only counts once it shows up in two consecutive frames, about 150 ms apart. This keeps order codes, totals and balances from triggering a call. When a number is accepted the phone vibrates briefly and the dialer opens.

The flashlight button works even while scanning is paused. The interface is available in Vietnamese, English, Chinese, Russian, French, Korean and Japanese, and you can switch language at any time.

A switch next to the language button toggles light and dark mode. On first launch it follows the system setting, after that it remembers what you chose. Switching does not restart the camera.

The release APK is about 1.9 MB. It uses R8 minification, resource shrinking, ABI filters (`arm64-v8a`, `armeabi-v7a`), and keeps only the resources for the seven supported languages. The Material library is not included.

## Opening the scanner faster

You can start a scan without finding the app icon:

- Quick Settings tile: swipe down the notification shade, tap the edit (pencil) icon, and drag the "Scan number" tile into the active area. This needs Android 7.0 (API 24) or higher. Older devices still run the app, just without the tile.
- Widget: long-press the home screen, open Widgets, and add "Scan number".

Both open the scanner directly. Scanning does not work on the lock screen, so unlock the phone first.

## Requirements

- Android 6.0 (API 23) or higher
- Android Studio Ladybug or Koala, or newer
- JDK 17
- Compile SDK 35, target SDK 35

## Running it

1. Clone the repository:
   ```bash
   git clone https://github.com/VanhAka24/GrabNumberScanner.git
   ```
2. Open the project in Android Studio and let Gradle sync.
3. Connect a phone with USB debugging on and click Run (`Shift + F10`).
4. Allow camera access on first launch.
5. Aim the camera at a phone number.

## Building APKs

```bash
./gradlew assembleRelease
./gradlew assembleDebug
```

The files end up here:

- Release, about 1.9 MB: `app/build/outputs/apk/release/app-release.apk`
- Debug, about 7.7 MB: `app/build/outputs/apk/debug/app-debug.apk`

APKs are not committed to the repository. The release build is signed with the debug key, so it installs fine for testing but is not meant for the Play Store.

## License

MIT. See [LICENSE](LICENSE).
