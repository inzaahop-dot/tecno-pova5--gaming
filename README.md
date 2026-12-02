# TECNO POVA 5 GAMING — POVA5 Ultimate

Android companion project for preparing a separate Minecraft Java profile for Zalith Launcher 2.9.

## Target
- Device target: TECNO POVA 5 (Helio G99, Mali-G57 MC2)
- Minecraft: 1.20.1
- Forge: 47.4.29
- Java runtime: Java 17 ARM64 supplied/selected by the launcher
- Initial heap suggestion: 3072 MiB; 3584 MiB is an optional test profile, not a guaranteed improvement.

## Scope and safety
This app does **not** patch Forge, replace renderer binaries, unlock Android private directories, disable thermal controls, or promise universal mod compatibility. It uses Android's Storage Access Framework (SAF); the user explicitly selects a folder and grants access. It writes a separate profile template and does not delete or overwrite worlds/mods.

Renderer choice (MobileGlues, GL4ES, Zink) remains a Zalith-side choice and must be tested with the installed renderer builds. This project does not bundle third-party renderer binaries.

## Build
Open this project in Android Studio with JDK 17 and a compatible Android SDK. Run:
```bash
./gradlew assembleDebug
```
The APK output, if the build succeeds, is under `app/build/outputs/apk/debug/`.

## Current implementation
- Android app skeleton with SAF folder selection.
- Writes a new `POVA5-Ultimate-profile` directory and profile template only within the user-selected tree.
- Includes conservative JVM and graphics recommendations in the generated README.
- No automatic Forge installation yet: Forge installation remains delegated to Zalith's supported installer flow.

## Disclaimer
Performance depends on the exact device firmware, thermal state, renderer build, RAM pressure, and modpack. Benchmark one change at a time.
