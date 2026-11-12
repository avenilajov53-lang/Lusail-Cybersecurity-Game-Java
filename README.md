# Who Hacked the Campus? — Lusail University

Android Studio educational investigation game in **Java only** (no Kotlin). English / Arabic interface with switch and saved preference, 14 designed screens, 4 playable challenges, offline score board and session timer.

## Getting started

Open this folder in **Android Studio** (not Google AI Studio); let Gradle sync, then run on an Android phone or emulator. All files including `settings.gradle` and `app/` should be at the project root.

To build online, upload the **contents** of this folder to the root of a fresh GitHub repository. Include the hidden `.github` directory so `.github/workflows/build-apk.yml` is present. The Actions build job will generate `app-debug.apk` (download from Actions > completed run > Artifacts).

This is a fictional teaching scenario; no real systems are accessed. The included university artwork was provided for the project. Not connected with or endorsed by Lusail University.

**Verification:** Java game-rule and translation tests have been run, Java syntax has previously been checked with Android API stubs, and Android XML has been parsed. As there is no full Android SDK in the creation environment, live Android APK compilation and device-level interaction remain unverified. Always test the final APK before submitting.
