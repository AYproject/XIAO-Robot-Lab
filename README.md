<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="./docs/assets/spark-logo-dark.svg">
    <img src="./docs/assets/spark-logo-light.svg" width="640" alt="XIAO Robot Lab">
  </picture>
</p>

<h1 align="center">Give your old phone&nbsp;a&nbsp;body</h1>

<p align="center">
  <strong>Spark</strong> turns a spare Android phone into a desk pet — add an <strong>ESP32</strong> to wave.<br>Lightweight embodied AI using Bluetooth, phone cameras and an optional <strong>LLM</strong>.
</p>

<p align="center">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/latest"><img src="https://img.shields.io/github/v/release/AYproject/XIAO-Robot-Lab?label=release&amp;color=ff824c" alt="Latest release"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-57d7b9" alt="Android 8.0+">
  <a href="#hardware"><img src="https://img.shields.io/badge/ESP32--S3-BLE-81bdff" alt="ESP32-S3 BLE"></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/actions/workflows/android-ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/AYproject/XIAO-Robot-Lab/android-ci.yml?label=CI" alt="Android CI"></a>
  <a href="./LICENSE"><img src="https://img.shields.io/github/license/AYproject/XIAO-Robot-Lab?color=b5a3ff" alt="Apache 2.0"></a>
</p>

<p align="center">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.2.0/XIAO-Robot-Lab-v1.2.0.apk"><img src="./docs/assets/spark-apk-en.svg" width="164" alt="Download Android APK v1.2.0"></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo-38s.mp4"><img src="./docs/assets/spark-video-en.svg" width="164" alt="Watch the 38-second demo"></a>
</p>

<p align="center">
  <a href="./README_ZH.md"><strong>中文</strong></a> ·
  <a href="./README_JA.md"><strong>日本語</strong></a> ·
  <a href="#start">Quick start</a> ·
  <a href="#architecture">Design</a> ·
  <a href="#hardware">Hardware</a> ·
  <a href="./docs/BRING_YOUR_OWN_BODY.md">BLE</a> ·
  <a href="./docs/PRIVACY.md">Privacy</a> ·
  <a href="#contact">Contact</a>
</p>

<p align="center">
  <img src="./docs/images/tap-to-pet-en.png" width="20%" alt="Spark smiles when you tap the screen">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4"><img src="./docs/images/spark-demo.gif" width="25%" alt="Real Spark robot moving on a desk. Open the full video with sound."></a>
  <img src="./docs/images/remote-dpad-en.png" width="20%" alt="Directional controls and arm presets">
</p>

<p align="center">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4">Full demo · 1:24</a>　·　<a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.2.0">Release notes</a>
</p>

<a id="start"></a>

## Try Spark on a phone

**All you need is an Android 8.0+ phone.** You can skip pairing and API keys.

> **v1.2.0 is the first non-debuggable release-signed build.** Upgrading from earlier debug-signed builds (`v1.0.0`–`v1.1.1`) requires uninstalling once first (note non-secret preferences before uninstalling). Read [what leaves the phone](./docs/PRIVACY.md) before using voice, camera or model features.

1. [Download the APK](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.2.0/XIAO-Robot-Lab-v1.2.0.apk) and install it on the phone. The [release page](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.2.0) lists the SHA-256 checksum.
2. Open **XIAO Robot Lab** and tap Spark’s face. Watch the eyes change as you touch the screen.
3. Try **Clock** on your nightstand or **Pomodoro** for a 25-minute focus session and a 5-minute break.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="./docs/assets/spark-concept-en-dark.svg">
    <img src="./docs/assets/spark-concept-en.svg" width="100%" alt="An Android phone with an LLM and an ESP32-S3 chassis make Spark, a desktop robot.">
  </picture>
</p>

### Give Spark a voice

Open **AI &amp; Settings** (对话与模型). For a first test without credentials, pick **System** speech and **Offline Rules**, then tap **Save Settings**. If the app opens in Chinese, select **English** in the language picker. Japanese, Spanish, Korean and German are also available.

| What you want to try | What to configure |
| --- | --- |
| A first conversation | Ask “Who are you?” Android speech recognition may still use the network. |
| Open-ended chat and action planning | Select **Cloud LLM**, choose a provider, enter your key and check the model name. You can also connect [Ollama over HTTPS](./docs/OLLAMA_HTTPS.md). |
| Ask what the camera sees | Choose a vision-capable model and enable the camera preview. When using a remote model, the selected frames leave the phone. |

<details>
<summary><strong>Models, speech and wake words</strong></summary>

The app has presets for OpenAI, Gemini, Groq and DeepSeek. It also supports an OpenAI-compatible HTTPS endpoint and Volcengine Coding Plan. For model IDs and endpoints, see the [settings implementation](./app/src/main/java/com/ayproject/xiaorobotphone/ui/XiaoApp.kt).

Use Android system speech or configure OpenAI speech, ElevenLabs TTS or Volcengine speech. Cloud speech services process audio or text remotely. Standby wake in v1.2.0 needs Spark in the foreground. System recognition may use the network. See [wake words and Sherpa-ONNX compatibility](./docs/WAKE_WORD_KWS.md).

<p align="center">
  <img src="./docs/images/main-en.png" width="27%" alt="Sleeping face">&nbsp;&nbsp;
  <img src="./docs/images/intro-en.png" width="27%" alt="Spark answering a question">&nbsp;&nbsp;
  <img src="./docs/images/settings-en.png" width="27%" alt="Language, speech and model settings">
</p>

</details>

<a id="architecture"></a>

## How Spark waves hello

Say **“Give me a wave.”** The phone can match a built-in command or ask an LLM to propose a plan. Android checks each action against the robot’s capabilities and parameter limits. The ESP32-S3 runs the motors and reports the result.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="./docs/assets/spark-architecture-en-dark.svg">
    <img src="./docs/assets/spark-architecture-en.svg" width="100%" alt="Android checks the plan from the LLM and sends a wave command over BLE. The XIAO ESP32-S3 Plus on the Seeed Studio XIAO Robot Board drives the servo and reports completion.">
  </picture>
</p>

**What makes it lightweight?** The phone already has the screen, cameras, microphones and speaker. It tracks faces locally and can turn a connected chassis in place. The model can run on a server you choose. The chassis only needs Bluetooth LE and a controller for its motors and sensors.

<details>
<summary><strong>Follow one wave over Bluetooth</strong></summary>

Each frame is at most 20 ASCII bytes. Here, the app and the robot use sequence number 7.

```text
Android      →  ESP32-S3    A|7|1    Request a wave
Android      ←  ESP32-S3    K|7      Accepted
Android      ←  ESP32-S3    F|7|0    Finished successfully
```

The first reply means the controller accepted the command. The final reply reports how it ended. The [app validator](./app/src/main/java/com/ayproject/xiaorobotphone/robot/SkillPlan.kt) limits a plan to eight steps.

**STOP** goes straight to the robot without waiting for a model response. The reference firmware stops the wheels on BLE disconnect. If messages stall, its drive lease expires after 450 ms for direct control or 1,200 ms for measured moves and turns. See the [protocol constants](./firmware/shared_protocol/robot_protocol.h) and [BLE client](./app/src/main/java/com/ayproject/xiaorobotphone/robot/StickyRobotClient.kt).

</details>

<a id="hardware"></a>

## Give Spark wheels and arms

### Build the reference robot

You’ll need a [Seeed Studio XIAO Robot Kit](https://www.seeedstudio.com/XIAO-Robot-Kit-p-7054.html) with the **XIAO ESP32-S3 Plus**, a suitable battery and a phone mount. The kit uses two geared motors with encoders and two arm servos.

1. [Follow the assembly guide](https://wiki.seeedstudio.com/xiao_robot_kit_getting_started/) and get the enclosure files from [MakerWorld](https://makerworld.com/en/models/3722585-xiao-robot-kit-3d-enclosure-reference-design) or [Printables](https://www.printables.com/model/1937076-xiao-robot-kit-3d-enclosure-reference-design). Secure the phone, raise the wheels and clear the space around both arms for the first test.
2. On a computer, connect the board over USB-C and open the **[web flasher](https://ayproject.github.io/XIAO-Robot-Lab/)** in Chrome or Edge. Select the board’s serial port. Flashing replaces the board firmware.
3. On the phone, tap **Connect**, grant Bluetooth access and select your robot. In **Remote &amp; Actions**, tap **Wave**. The arm should move without an LLM key.

<details>
<summary><strong>Firmware files and hardware details</strong></summary>

The [web flasher manifest](./docs/manifest.json) includes the bootloader, partition table and app. The [standalone firmware binary](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.2.0/xiao_motor_firmware.bin) is the app image only, for a compatible partition layout at `0x10000`.

The reference carrier uses GC9112 motor drivers, an LSM6DS3TR-C IMU, N20 encoder motors and FT1190M servos. See the [firmware baseline](./firmware/BASELINE.md) for the production profile and ESP-IDF version.

</details>

### Bring your own body

Already have a BLE rover? Start with the [GATT service and frame format](./docs/BRING_YOUR_OWN_BODY.md). Reply to `RV1` with `V|1`, handle priority stop, then advertise only the capabilities you support. An ESP32, Arduino or nRF52 board needs compatible firmware.

[View the protocol diagram](./docs/assets/byob-protocol.png) · [Read the reference firmware](./firmware/robot_firmware/main/)

## Build and contribute

Use JDK 17 and Android SDK 35, or open the project in Android Studio.

```sh
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Windows, use `gradlew.bat :app:assembleDebug`. The [Android CI workflow](./.github/workflows/android-ci.yml) also builds the debug variant. A different signing key can prevent an update. Uninstalling removes local settings.

| To change | Start here |
| --- | --- |
| Expressions and desk modes | [RobotFace](./app/src/main/java/com/ayproject/xiaorobotphone/ui/RobotFace.kt) · [DeskPetViews](./app/src/main/java/com/ayproject/xiaorobotphone/ui/DeskPetViews.kt) |
| Language and actions | [Plan parser](./app/src/main/java/com/ayproject/xiaorobotphone/agent/PlanParser.kt) · [Skill validation](./app/src/main/java/com/ayproject/xiaorobotphone/robot/SkillPlan.kt) |
| Camera and spatial memory | [Vision](./app/src/main/java/com/ayproject/xiaorobotphone/agent/VisionService.kt) · [SpatialWorld](./app/src/main/java/com/ayproject/xiaorobotphone/agent/SpatialWorld.kt) |
| A custom chassis | [BLE frames](./app/src/main/java/com/ayproject/xiaorobotphone/robot/Protocol.kt) · [Motor controller](./firmware/robot_firmware/main/) |

<details>
<summary><strong>Two problems we ran into on real phones</strong></summary>

- **Spark sometimes answered its own voice.** The [Volcengine client](./app/src/main/java/com/ayproject/xiaorobotphone/agent/VolcVoiceClient.kt) suppresses mic audio during playback and for a short time afterward. It keeps the beginning of a user interruption in a rolling buffer.
- **Left and right changed with the camera.** [VisionService](./app/src/main/java/com/ayproject/xiaorobotphone/agent/VisionService.kt) adds a direction scale to the image sent to the vision model. It checks for scene changes before drawing the scale, so changes to the markings don’t look like motion.

</details>

<a id="contact"></a>

## Contact and community

**Built a body for Spark?** [Share a photo in Discussions](https://github.com/AYproject/XIAO-Robot-Lab/discussions) or tag [AtomDev89 on X (@TaylorCoXUY64M)](https://x.com/TaylorCoXUY64M). Tell us which phone and board you used. We’d love to see custom chassis and hear how battery life and temperature hold up over time.

- **Collaborations and private inquiries** · Email AtomDev89 at [yangdev89@gmail.com](mailto:yangdev89@gmail.com).
- **Safety and privacy** · [Report privately](./SECURITY.md) if a robot moves unexpectedly, fails to stop or exposes personal data. Redact logs before sharing.
- **Bugs and feature requests** · [Open an issue](https://github.com/AYproject/XIAO-Robot-Lab/issues/new/choose). For bugs, include your phone model, Android version and steps to reproduce.
- **Code and documentation** · Read the [contributing guide](./CONTRIBUTING.md) and [open a pull request](https://github.com/AYproject/XIAO-Robot-Lab/compare).

If Spark gave your phone a second life, [give the project a star](https://github.com/AYproject/XIAO-Robot-Lab).

## Credits and license

Copyright 2026 AYproject

Code is available under [Apache 2.0](./LICENSE). The [3D enclosure by Seeed Studio](https://makerworld.com/en/models/3722585-xiao-robot-kit-3d-enclosure-reference-design) has its own CC BY-NC-SA 4.0 license. The firmware builds on [XIAO Robot Kit Sticky](https://github.com/AYproject/XIAO-Robot-Kit-Sticky). Thanks to [@flaviomartil](https://github.com/AYproject/XIAO-Robot-Lab/pull/6) for improving the Ollama guide.

## Disclaimer

XIAO Robot Lab is an independent open-source robotics project. We have not issued or endorsed any cryptocurrency, token, or NFT.

Any third-party tokens using our project name, logo, GitHub repository, or developer identities are unaffiliated with this project.

We do not ask anyone to connect a wallet, claim creator fees, or participate in token-related activities.
