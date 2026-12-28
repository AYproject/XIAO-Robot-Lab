# Contributing to XIAO Robot Lab

Thank you for helping build **Spark**! Issues, PRs, new skills, provider presets, and robot choreography ideas are all very welcome.

## Development Setup
- **JDK 17** + **Android SDK 35** (or open the repository directly in Android Studio).
- Build the debug APK from the repo root:
  ```bash
  ./gradlew :app:assembleDebug
  ```
- Robot chassis firmware lives in [`firmware/`](./firmware/) and builds with **ESP-IDF v6.0.2** (`IDF_TARGET=esp32s3`, `STICKY_ROBOT_PROFILE=production`).

## Guidelines
- Keep **local-first safety** intact: `STOP` commands must always bypass cloud LLMs and busy locks.
- Do **not** commit API keys, signing keystores (`*.jks` / `*.keystore`), `local.properties`, or `sdkconfig`.
- Preserve `Sticky V1` BLE compatibility when extending robot actions.
- Keep commits concise and run `./gradlew :app:assembleDebug` before opening a pull request.
