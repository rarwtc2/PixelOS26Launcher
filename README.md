# OS 26 Launcher — Pixel 7 Pro

Starter Android launcher project (Kotlin + Jetpack Compose).

## Build
1. Install Android Studio (current stable) on a computer.
2. Open this folder as an existing Android Studio project.
3. Allow Gradle sync and install Android SDK Platform 35 if prompted.
4. Connect Pixel 7 Pro with USB debugging enabled, or use wireless debugging.
5. Press Run. The app installs as `OS 26 Launcher`.
6. Press Home on the phone and select OS 26 Launcher. Choose Always if you want it as default.

To switch back: Settings → Apps → Default apps → Home app → Pixel Launcher.

## Included
- iOS-inspired home layout, clock, glass-like dock
- App grid using the apps already installed on the phone
- Swipe-up app library with search
- Tap an icon to open its app

## Current prototype limitations
- Uses each app's existing Android icon; it does not bundle Apple's proprietary icon artwork.
- Does not replace Android's lock screen, notification shade, Quick Settings, or system status indicators.
- This is source code, not a precompiled APK. Build it in Android Studio.
- The date label is a visual placeholder; the clock uses the phone's current time.


## Build APK automatically with GitHub Actions
1. Create a GitHub repository and upload the contents of this project.
2. Open the repository's Actions tab.
3. Select `Build Android APK` and click `Run workflow` (or push to `main`).
4. When the run finishes, open it and download the `OS26Launcher-debug-apk` artifact.
5. Extract `app-debug.apk` and install it on the Pixel 7 Pro.

The workflow creates a universal debug APK; no separate ARM64 build is needed for this app.
