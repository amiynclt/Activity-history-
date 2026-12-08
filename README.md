# Instagram Activity Logger

Initial Android project scaffold for a two-APK architecture:

- `logger/`: standalone viewer app.
- `module/`: modern libxposed API 102 module, scoped to Instagram.
- `.github/workflows/build.yml`: GitHub Actions debug build.

## Build

Push to GitHub or run the workflow manually from **Actions → Build Instagram Activity Logger → Run workflow**.

The workflow builds the Logger and module debug APKs and uploads them as one Actions artifact.

## Current status — scaffold only

This first milestone establishes the Android/Gradle structure and registers the libxposed entry point. It does **not** yet collect Instagram activity. No Instagram internal class or method names have been guessed.

The next milestone is to inspect the exact installed Instagram version and add one verified hook, then implement secure event transfer and persistence. The viewer currently displays the scaffold status only.

## Requirements

- Android 8.0+ (minSdk 26)
- Java 17
- Modern Xposed-compatible framework supporting libxposed API 102
