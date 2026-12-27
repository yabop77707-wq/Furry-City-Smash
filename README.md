# Furry City Smash 🐾

A small Android city-smashing game prototype starring a giant furry.

## Play
Use the left virtual stick to move. Tap **ПРЫЖОК** to jump and **ТОПОТ!** to damage nearby buildings. Destroyed buildings award points.

## Build an Android APK
Every push to `main` starts the GitHub Actions workflow **Build Android APK**. You can also start it manually from the Actions tab.

When the workflow finishes:
1. Open the latest successful **Build Android APK** run.
2. Scroll to **Artifacts**.
3. Download **Furry-City-Smash-debug** and extract the APK.
4. Open the APK on your Android device and allow installation from your browser/files app if Android asks.

This is an early playable prototype. The visuals are drawn locally with Canvas; no game engine or external runtime is required.

<!-- Rebuild trigger: retry Android APK workflow -->
