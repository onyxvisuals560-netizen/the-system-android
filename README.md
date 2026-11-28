# THE SYSTEM — Hunter Nyx Android app

This is an Android Studio project containing the THE SYSTEM fitness RPG app.

## What is included
- Android launcher app using a local WebView (no website hosting required)
- Daily at-home beginner quests: warm-up, push-ups, squats, glute bridges and plank
- XP, levels, strength/vitality/discipline stats
- Achievements, streaks and workout history
- Progress saved locally on the device
- GitHub Actions workflow that builds a debug APK automatically

## Build the APK without Android Studio
1. Create or open a GitHub repository.
2. Extract this ZIP on your computer.
3. Upload the *contents* of this folder to the repository root (including the hidden `.github` folder).
4. Commit the files to the `main` branch.
5. Open the repository's **Actions** tab.
6. Select **Build THE SYSTEM APK**, then **Run workflow** if it has not started automatically.
7. When the run finishes with a green check, open it and download the artifact named `THE-SYSTEM-debug-apk`.
8. Extract the downloaded artifact ZIP; it contains `app-debug.apk`.
9. Transfer `app-debug.apk` to your Android phone and open it to install. If prompted, allow your file manager to install unknown apps.

## Notes
- This is a debug APK for personal testing, not a Play Store release.
- Progress is stored on the device in app storage. Clearing app data will reset it.
- The current build is offline-first. Account sync, cloud backups, remote notifications, maps and media hosting are not configured.
- GitHub Actions builds the APK; no Android Studio installation or paid AI-builder credits are required. GitHub account and Actions availability are required.
