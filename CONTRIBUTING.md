# Contributing to XIAO Robot Lab

Start with a [question or build photo](https://github.com/AYproject/XIAO-Robot-Lab/discussions), a [bug or idea](https://github.com/AYproject/XIAO-Robot-Lab/issues/new/choose), or a focused pull request. English and Chinese are both welcome.

Please follow the [code of conduct](./CODE_OF_CONDUCT.md). Use the [private reporting channel](./SECURITY.md) for unsafe motion, exposed data or security issues. Read the [privacy notes](./docs/PRIVACY.md) before sharing logs.

## Pick a check that fits the change

- **Docs** — Check relative links and anchors in the rendered page. Keep [English](./README.md) and [中文](./README_ZH.md) setup instructions in sync.
- **Android** — Use JDK 17 and Android SDK 35. From the repo root, run the commands below. On Windows use `gradlew.bat`. Report any skipped tasks, missing test sources or existing lint failures separately.
- **Firmware or BLE** — Use the build below and the [protocol guide](./docs/BRING_YOUR_OWN_BODY.md). Distinguish simulated responses from hardware measurements.
- **Voice, camera or model providers** — Describe permissions, network requests, fallback behavior and what happens offline. Include a test without credentials when possible.

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest :app:lintDebug
```

A locally built APK may use a different signing certificate from the download. Use a separate test device where practical. Uninstalling the app can erase settings.

## Build the reference ESP32-S3 firmware

Open an ESP-IDF **v6.0.2** shell in the repo root. Use the [production carrier profile](./firmware/BASELINE.md) for the reference XIAO Robot Kit.

```sh
cd firmware/robot_firmware
idf.py -D IDF_TARGET=esp32s3 -D STICKY_ROBOT_PROFILE=production build
```

This compiles without flashing. Under `build/`, expect `bootloader/bootloader.bin`, `partition_table/partition-table.bin` and `xiao_motor_firmware.bin`. The last file contains only the application. For a fresh board see the [complete browser installer](https://ayproject.github.io/XIAO-Robot-Lab/).

If Windows Ninja reports a command line too long during compilation, open an ESP-IDF PowerShell session and use response files for a separate build directory. Run the following in `firmware/robot_firmware` with an unused temporary build path.

```powershell
$env:CMAKE_NINJA_FORCE_RESPONSE_FILE = 'ON'
idf.py -B "$env:TEMP/spark-idf-build" -D IDF_TARGET=esp32s3 -D STICKY_ROBOT_PROFILE=production build
```

## Check the browser installer

From the repository root, run `python3 tools/check_flasher.py` (Python 3.9+). After an ESP-IDF build, point the same check at the output directory:

```sh
python3 tools/check_flasher.py --build-dir firmware/robot_firmware/build
```

[ESP-IDF CI](./.github/workflows/firmware-ci.yml) builds the production profile in the pinned Espressif image and compares the target, offsets, filenames and partition table. Build metadata can change between builds. The [published checksums](./docs/firmware/SHA256SUMS) apply to the three binary files served by Pages.

When intentionally updating those files, review the hardware profile, version and offsets in [manifest.json](./docs/manifest.json) and the [flasher page](./docs/index.html). From `docs/firmware`, regenerate the list with `sha256sum bootloader.bin partition-table.bin xiao_motor_firmware.bin > SHA256SUMS`. Check the release downloads against the same files before publishing.

[Android CI](./.github/workflows/android-ci.yml) runs the debug build, JVM tests and lint on pushes and pull requests to main. An empty test run fails the check. Keep credentials and captured user data out of test fixtures and reports.

## Robot changes

Keep local STOP independent of cloud responses and normal action queues. Preserve Sticky V1 negotiation. Treat an acknowledgement as acceptance and wait for the terminal result before reporting success.

For bench tests, secure the chassis with wheels raised and arms clear. Describe how you checked invalid commands, STOP during an action, loss of heartbeats and disconnect. Leave unsafe tests unperformed and say why.

## Open a pull request

Keep changes focused. Include the exact checks you ran, any remaining limitations and the affected device or build. Never commit credentials, signing material, `local.properties`, generated `sdkconfig`, or private logs and recordings.
