<div align="center">

<h1>XIAO Robot Lab</h1>

<p><strong>Don't recycle your old phone. Give it a body.</strong></p>
<p>Turn a spare Android phone into the expressive OLED brain, eyes, ears, and voice of your <strong>XIAO Robot Kit</strong> — meet <strong>Spark</strong>.</p>

<p>
  <a href="./README_ZH.md">中文文档</a> •
  <a href="https://ayproject.github.io/XIAO-Robot-Lab/">⚡ Flash Firmware in Browser</a> •
  <a href="#demo">Demo</a> •
  <a href="#downloads">Downloads</a> •
  <a href="#hardware">Hardware</a> •
  <a href="#features">Features</a> •
  <a href="#screenshots">Screenshots</a> •
  <a href="#quick-start">Quick Start</a>
</p>

<p>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/actions/workflows/android-ci.yml"><img alt="Android CI" src="https://github.com/AYproject/XIAO-Robot-Lab/actions/workflows/android-ci.yml/badge.svg" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/latest"><img alt="Latest Release" src="https://img.shields.io/github/v/release/AYproject/XIAO-Robot-Lab?style=flat-square&color=39E8A0" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/stargazers"><img alt="GitHub Stars" src="https://img.shields.io/github/stars/AYproject/XIAO-Robot-Lab?style=flat-square&color=FFC54F" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/discussions"><img alt="Discussions" src="https://img.shields.io/badge/Discussions-Join-57B8FF?style=flat-square" /></a>
  <img alt="Platform" src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026--35)-9C7CFF?style=flat-square" />
  <img alt="License" src="https://img.shields.io/badge/License-Apache%202.0-ABB5C9?style=flat-square" />
</p>

</div>

---

## Demo

<p align="center">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4">
    <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.gif" width="260" alt="Spark live demo preview" />
  </a>
</p>

<p align="center">
  <strong>▶️ <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4">Watch full 1m 24s HD demo video with audio (720p MP4)</a></strong>
</p>

## Downloads

Grab prebuilt binaries from the **[v1.0.1 Release](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.0.1)** — no compiler required:

| Artifact | Description | Size |
| :--- | :--- | :---: |
| **[`XIAO-Robot-Lab-v1.0.1.apk`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.1/XIAO-Robot-Lab-v1.0.1.apk)** | Android companion app (API 26+, ready to install) | ~19 MB |
| **[`xiao_motor_firmware.bin`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.1/xiao_motor_firmware.bin)** | ESP32-S3 robot firmware (`V1+M1+M2`, Anti-Stall PID, `production` board) | 683 KB |
| **[`spark-demo.mp4`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4)** | Full 1m 24s HD demo video with audio (720×1280) | 8.2 MB |

> **What's new in v1.0.1:** Live local date/weekday/holiday context, zero-key weather (`wttr.in`) & Wikipedia/DuckDuckGo quick lookup, relaxed natural ASR pauses (`1100 ms` server window + `1500 ms` client fallback), **playback echo gate + 500 ms reverb tail guard** to stop self-triggering on loudspeakers, **1-tap global LLM presets** (`OpenAI`, `Gemini`, `Groq`, `DeepSeek`), built-in `SpeechRecognizer` support in System Voice mode, `./gradlew` wrapper, and GitHub Actions CI.

## Hardware

Built on the open, modular **[Seeed Studio XIAO Robot Kit](https://www.seeedstudio.com/XIAO-Robot-Kit-p-7054.html)** ([Getting Started Wiki](https://wiki.seeedstudio.com/xiao_robot_kit_getting_started/)):

<p align="center">
  <a href="https://www.seeedstudio.com/XIAO-Robot-Kit-p-7054.html">
    <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/xiao-robot-kit.jpg" width="560" alt="Seeed Studio XIAO Robot Kit" />
  </a>
</p>

- **Controller**: XIAO ESP32-S3 Plus (dual-core LX7 @ 240 MHz, 8 MB PSRAM, 16 MB Flash, Wi-Fi + BLE 5.0)
- **All-in-One Carrier Board**: 2× GC9112 H-bridge motor drivers, 4× PWM servo ports, onboard **LSM6DS3TR-C** 6-axis IMU, 2S 7.4 V LiPo charging & power switch, Grove expansion (`I2C` / `UART` / `RGB`)
- **Actuators Included**: 2× N20 encoder-geared DC motors, 2× Feetech FT1190M metal-gear servos, wheels & ball casters
- **Links**: **[Buy on Seeed Studio](https://www.seeedstudio.com/XIAO-Robot-Kit-p-7054.html)** • **[Official Wiki](https://wiki.seeedstudio.com/xiao_robot_kit_getting_started/)** • **[Firmware Source (`firmware/`)](./firmware/)**

## Why XIAO Robot Lab?

Most old smartphones still pack an OLED display, dual cameras, dual mics, a speaker, Bluetooth LE, Wi-Fi, and a capable CPU/NPU. **XIAO Robot Lab** pairs that spare phone with the **XIAO Robot Kit** chassis to create **Spark** — an embodied, bilingual desktop pet inspired by LOOI, EMO, and JARVIS:

- **Your old Android phone** = Brain, OLED expressive face, vision, voice, planning & safety monitor.
- **XIAO Robot Kit** = Two-wheel differential chassis, encoders, IMU & dual servo arms over BLE.
- **Broad Android Compatibility** = Uses standard Android SDK APIs only, running cleanly across Android 8.0+ devices (tested on **Huawei Nova 7 / HarmonyOS 4.2, Android 12 compatible layer, API 31**).

## Screenshots

| Sleeping Stage (EN) | Identity & Thinking Eyes (ZH) | Tap-to-Pet Reaction | Settings & Voice Presets | Smooth D-Pad & Actions |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/main-en.png" width="180" alt="Main OLED stage in English" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/intro-zh.png" width="180" alt="Spark self-introduction and thinking eyes" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/tap-to-pet.png" width="180" alt="Tap-to-pet happy reaction" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/settings.png" width="180" alt="Settings with bilingual toggle and voice presets" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/remote-dpad.png" width="180" alt="Directional remote and preset action grid" /> |

## Features

- **Expressive OLED Companion Face (`RobotFace`)**
  - Dual-tone breathing ambient aura matched to 16 moods, multi-layer glowing eyes with specular glints, floating rising `z Z` sleep particles, orbiting thinking arc, 7-bar liquid speaking equalizer, and concentric amber listening ripples.
  - **Tap-to-pet** haptic bounce and happy smiling arc eyes.
  - **100% text-free** pure visual voice-call stage (inspired by ChatGPT Voice Mode & LOOI) with a floating 3-button smoked-glass control island (`Flip Camera` / `Emergency Stop` / `Hang Up`).
- **Local-First Safety & Honest Execution**
  - **STOP always bypasses cloud LLMs and busy locks**, sending priority `S|seq` directly over BLE (2400 ms confirmation timeout, disconnects safely if unconfirmed).
  - **Two-phase honest speech**: Spark only announces a motion after the robot physically acknowledges (`K|seq`), never claiming completion when disconnected or blocked.
  - Strict skill registry validation (11 registered skills, max 8 steps per plan, integer bounds checks) and clean pure-JSON chat history.
- **Full-Duplex Live Voice (Loudspeaker Media Route)**
  - Supports **Volcengine Coding Plan `Seed ASR 2.0` + `Seed TTS 2.0`** locked to `/api/v3/plan/` endpoints, plus offline Android `TextToSpeech` mode.
  - Routes playback through **`AudioManager.MODE_NORMAL` + `AudioAttributes.USAGE_MEDIA`** to prevent HarmonyOS/Android from dropping into quiet earpiece call mode.
  - Includes 40 ms continuous PCM streaming, adaptive energy VAD barge-in, 4 one-tap voice presets (`Butler` / `Yunzhou` / `Ryan EN` / `VV`), and editable `SPEAKER ID`.
- **Dual-Speed On-Device Vision**
  - **Fast eye**: Built-in offline `android.media.FaceDetector` for natural mirror gaze tracking and desktop-safe in-place face following (`VisualFollowController`).
  - **Smart eye**: CameraX live PiP preview (tap to flip front/rear), 3-frame rolling JPEG ring buffer (`512 px`), `8×8` luma motion diff, and an outgoing-only green spatial bearing ruler (`FRONT(+Y) <-L20 | 0 | R20-> HDG:+xx`) stamped before VLM upload so the model knows front/back and left/right accurately.
- **Embodied Intelligence & Proactive Companion**
  - `SpatialMemory`: relative odometry heading, 8-sector landmark memory (`"Where is the cup?"`), monocular distance estimation, and `"Turn back and face me"`.
  - `ProactiveEngine`: greets on user return, shy reaction when approached, scene-change remarks, low-battery alerts, and zero-cloud idle micro-motions with cooldowns.
  - Multi-angle visual object search (`"Find my cup"`).
- **Fluid Remote Control & Bilingual Support**
  - Zero-grey-out **latest-wins preemptive D-pad** and 3×3 preset action grid with tactile press feedback and clearable live BLE console.
  - Full **English / 中文** UI, local command parser, prompts, and self-introduction.
  - Built-in **Wake Word Standby Gate** (`"Spark"` / `"Hey Spark"` / `"火种"`, 18 s active conversation window, stop commands always bypass).
  - Showcase choreography: **`"Bring me the screwdriver"` / `"把螺丝刀拿过来"`** (`MoveForward 300 mm` → `ArmPose 95°/95°` presentation hold).

## Architecture

```mermaid
flowchart LR
    User["Voice / Text / Touch"] --> App["XIAO Robot Lab (Kotlin + Compose)"]
    Cam["CameraX (Front / Rear)"] --> Vision["VisionService + Offline FaceDetector"]
    Vision --> App
    Mic["AudioRecord (16 kHz PCM)"] --> Voice["VolcVoiceClient (Seed ASR 2.0 + VAD)"]
    Voice --> App
    App --> Local["Local-First Router\n(STOP · Identity · Delivery · Follow · Switch Cam)"]
    App --> LLM["OpenAI-Compatible Gateway\n(DeepSeek-V4.1-Flash / VLM)"]
    LLM --> Validator["SkillPlan Validator\n(11 Skills · Max 8 Steps)"]
    Validator --> BLE["StickyRobotClient (BLE GATT)\nV1 + M1 + M2"]
    Local --> BLE
    BLE <--> Robot["XIAO Robot Kit\n(ESP32-S3 · Motors · Encoders · IMU · Servos)"]
    App --> Spk["AudioTrack (USAGE_MEDIA Loudspeaker)"]
```

## Project Structure

```text
app/src/main/java/com/ayproject/xiaorobotphone/
├── MainActivity.kt              # Edge-to-edge host & runtime permissions
├── theme/Tokens.kt              # OLED colors, mood palette & bilingual labels
├── robot/
│   ├── Protocol.kt              # Sticky V1 + M1 + M2 ASCII frame codec
│   ├── SkillPlan.kt             # 11 registered skills & parameter validator
│   └── StickyRobotClient.kt     # Serialized BLE GATT central & priority STOP
├── agent/
│   ├── AgentTypes.kt            # Config, body state & planner types
│   ├── OpenAiGateway.kt         # OpenAI-compatible multimodal client & local prefs
│   ├── PlanParser.kt            # Bilingual local parser, prompts, wake word & identity
│   ├── VolcSpeechProtocol.kt    # /api/v3/plan/ Seed ASR 2.0 & TTS 2.0 protocol
│   ├── VolcVoiceClient.kt       # Media-routed AudioTrack, AudioRecord & barge-in
│   ├── VoiceVad.kt              # Adaptive RMS VAD for fast TTS interruption
│   ├── VisionService.kt         # CameraX PiP, ring buffer, spatial ruler & FaceDetector
│   ├── SpatialWorld.kt          # Odometry heading, 8-sector landmarks & distance est.
│   ├── ProactiveEngine.kt       # Return/approach/scene-diff/idle/low-battery engine
│   ├── VisualSearch.kt          # Multi-angle VLM object search
│   └── VisualSearchFollow.kt    # In-place face-following controller
└── ui/
    ├── RobotFace.kt             # Sculpted OLED eyes, aura, particles & tap-to-pet
    └── XiaoApp.kt               # Main stage, voice call island & bottom sheets
```

## Quick Start

### Prerequisites
- **Android Studio** (or JDK 17 + Gradle 8.11 + Android SDK 35 / Build-Tools 34–35)
- An Android 8.0+ (API 26+) phone with BLE, microphone, and camera (tested on Huawei Nova 7, HarmonyOS 4.2 / API 31)
- A **XIAO Robot Kit** running Sticky-compatible BLE firmware (`V1`, optionally `M1`/`M2` extensions)

### Flash Robot Firmware (ESP32-S3)

- **Easiest (zero install):** Open the **[1-Click Browser Firmware Flasher](https://ayproject.github.io/XIAO-Robot-Lab/)** in desktop Chrome or Edge, plug in USB-C, and flash `bootloader.bin` + `partition-table.bin` + `xiao_motor_firmware.bin` directly in ~20 seconds.
- **CLI alternative:** Flash the prebuilt `xiao_motor_firmware.bin` (app partition at `0x10000`, `production` board profile, SHA-256 `79D71536...965B157`) with `esptool`:

```bash
esptool.py --chip esp32s3 --port COM11 --baud 460800 write_flash 0x10000 xiao_motor_firmware.bin
```

Or build from source in [`firmware/`](./firmware/) using **ESP-IDF `v6.0.2`** (`IDF_TARGET=esp32s3`, `STICKY_ROBOT_PROFILE=production`). See [`firmware/BASELINE.md`](./firmware/BASELINE.md) for upstream attribution and changes.

### Build & Install Android App

1. Open this folder directly in **Android Studio** and click **Run**, or build via the bundled Gradle wrapper:
   ```bash
   ./gradlew :app:assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   adb shell am start -n com.ayproject.xiaorobotphone/.MainActivity
   ```
2. On first launch, tap **Connect** (top-right) → grant Bluetooth permissions → scan and select your `XIAO-Robot-Kit`.
3. Tap the **Settings** button (top-right sliders icon) to pick a model provider and voice engine:

### Global Model Providers (Works Worldwide)

Tap any 1-tap preset inside **Settings → Cloud LLM API** and paste your own API key (stored strictly on-device in `SharedPreferences`, `allowBackup="false"`):

| Provider | Base URL | Suggested Model |
| :--- | :--- | :--- |
| **OpenAI** | `https://api.openai.com/v1` | `gpt-4o-mini` |
| **Google Gemini** | `https://generativelanguage.googleapis.com/v1beta/openai` | `gemini-2.5-flash` |
| **Groq** | `https://api.groq.com/openai/v1` | `llama-3.3-70b-versatile` |
| **DeepSeek** | `https://api.deepseek.com/v1` | `deepseek-chat` |
| **Volcengine Coding Plan** | *(your plan endpoint)* | `deepseek-v4.1-flash-1214` |
| **Ollama (local)** | `https://<your-https-host>/v1` | *(any pulled model, e.g. `llama3.2`)* |
| **Offline Rules** | *(none required)* | Built-in local parser (wave, dance, spin, screwdriver) |

For local Ollama, a LAN address such as `http://192.168.x.x:11434/v1` will not work because Spark keeps cleartext traffic off. Put Ollama behind HTTPS first (Tailscale Serve, Caddy, or Cloudflare Tunnel) and use the resulting `https://.../v1` address: see [`docs/ollama-https.md`](docs/ollama-https.md). Spark requires a non-empty API key value for the request, but Ollama ignores it, so `ollama` works as the key.

- **Voice outside China:** Switch **Voice & Speaker** to **`System TTS`** — uses your phone's built-in `SpeechRecognizer` and `TextToSpeech` with zero extra API account needed.
- **Volcengine Coding Plan users:** Select **`Seed 2.0`** (endpoints in `VolcSpeechProtocol.kt` are strictly locked to `openspeech.bytedance.com/api/v3/plan/...` to stay inside plan quotas).

## BLE Protocol Summary

Compatible with **Sticky V1** (`a2f39c10-7e4b-4d21-8a61-0f3bc9d15001`, shared characteristic `a2f39c11-7e4b-4d21-8a61-0f3bc9d15001`), with optional `M1`/`M2` capability negotiation via `RC`:

| Frame | Direction | Purpose |
| :--- | :--- | :--- |
| `RV1` → `V\|1` | Handshake | Protocol version check |
| `RC` → `C\|2\|DM,TD,WV,AP,TM` | Negotiate | Optional distance move, turn deg, wave, arm pose, telemetry |
| `A\|seq\|id` | Cmd | Preset actions (`1` wave, `2` handshake, `3` open_arms, `4` home, `5` greeting, `6` spin, `7` dance) |
| `M\|seq\|mm` / `T\|seq\|L\|R\|deg` | Cmd | Measured move / turn with `P\|seq` 250 ms lease heartbeat |
| `G\|seq\|l\|r\|ms` | Cmd | Custom arm pose (client inverts left servo `180 - leftDeg`) |
| `Q` → `I\|state\|batMv\|l\|r\|imu` | Poll | Battery & sensor telemetry (paused while busy/stopping) |
| `S\|seq` → `F\|seq\|0` | Priority | Emergency stop bypassing busy & sequence checks |

> **Wake word note:** The built-in `"Spark"` / `"火种"` wake-word gate currently runs inside an active `Seed ASR 2.0` session (zero extra binary size). True 24/7 offline zero-network wake-word spotting via **Sherpa-ONNX Zipformer KWS** is on the roadmap.

## Roadmap

- [x] Gradle Wrapper (`gradlew`) check-in & GitHub Actions debug APK CI
- [ ] Offline 24/7 wake-word engine (**Sherpa-ONNX Zipformer KWS**, Apache-2.0)
- [ ] On-device battery & thermal profiling for long docked desktop sessions
- [ ] Optional OpenAI / ElevenLabs voice adapter
- [ ] Public Skill / Action plugin interface

## Acknowledgments

- Built for the [Seeed Studio XIAO Robot Kit](https://wiki.seeedstudio.com/xiao_robot_kit_getting_started/)
- Compatible with the [XIAO-Robot-Kit-Sticky](https://github.com/AYproject/XIAO-Robot-Kit-Sticky) BLE protocol (Apache-2.0)
- Companion UX inspired by **LOOI**, **EMO**, **Loona**, and **ChatGPT Voice Mode**

## License

Released under the [Apache License 2.0](LICENSE).
