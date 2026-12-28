<div align="center">

<h1>XIAO Robot Lab</h1>

<p><strong>Don't recycle your old phone. Give it a body.</strong></p>
<p>Turn a spare Android phone into the expressive OLED brain, eyes, ears, and voice of an embodied desktop robot — meet <strong>Spark</strong>.</p>

<p>
  <a href="./README_ZH.md">中文文档</a> •
  <a href="#architecture">Architecture</a> •
  <a href="#what-makes-spark-different">Highlights</a> •
  <a href="#bring-your-own-body">BLE Protocol</a> •
  <a href="#downloads">Downloads</a> •
  <a href="#quick-start">Quick Start</a> •
  <a href="https://ayproject.github.io/XIAO-Robot-Lab/">⚡ Web Flasher</a>
</p>

<p>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/actions/workflows/android-ci.yml"><img alt="Android CI" src="https://github.com/AYproject/XIAO-Robot-Lab/actions/workflows/android-ci.yml/badge.svg" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/latest"><img alt="Latest Release" src="https://img.shields.io/github/v/release/AYproject/XIAO-Robot-Lab?style=flat-square&color=39E8A0" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/stargazers"><img alt="GitHub Stars" src="https://img.shields.io/github/stars/AYproject/XIAO-Robot-Lab?style=flat-square&color=FFC54F" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/discussions"><img alt="Discussions" src="https://img.shields.io/badge/Discussions-Join-57B8FF?style=flat-square" /></a>
  <img alt="Android" src="https://img.shields.io/badge/Android-8.0%2B-9C7CFF?style=flat-square" />
  <img alt="Languages" src="https://img.shields.io/badge/i18n-ZH%20%7C%20EN%20%7C%20JA%20%7C%20ES%20%7C%20KO%20%7C%20DE-56F6EC?style=flat-square" />
  <img alt="License" src="https://img.shields.io/badge/License-Apache%202.0-ABB5C9?style=flat-square" />
</p>

<br/>

<a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4">
  <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.gif" width="270" alt="Spark live demo preview" />
</a>

<p><sub>▶️ <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo-38s.mp4">38s highlights</a> &nbsp;•&nbsp; <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4">Full 1m 24s HD demo with audio (720p MP4)</a></sub></p>

</div>

---

<details open>
<summary><strong>Contents</strong></summary>

- [Pick How You Want to Try It](#pick-how-you-want-to-try-it) · [Architecture](#architecture) · [What Makes Spark Different](#what-makes-spark-different)
- [Bring Your Own Body (BLE)](#bring-your-own-body) · [Screenshots](#screenshots) · [Downloads](#downloads) · [Quick Start](#quick-start)
- [Reference Hardware & 3D Shell](#reference-hardware-optional) · [Docs & Source Map](#docs--source-map) · [Roadmap](#roadmap) · [Acknowledgments & License](#acknowledgments--license)

</details>

<p align="center">
  <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/concept-vertical.png" width="740" alt="Spare Android Phone (LLM + Vision + Voice) + BLE 5.0 + XIAO ESP32-S3 Plus + Motors & Servos + 3D-Printed Parts = Spark Desktop Robot" />
</p>

## Pick How You Want to Try It

| Mode | What You Need | What You Get in 60 Seconds |
| :--- | :--- | :--- |
| **A · Phone Only** | Any spare Android 8.0+ phone | Standalone **OLED desk-pet** — 16 moods, voice chat, nightstand clock & 25/5 Pomodoro timer. |
| **B · Bring Your Own Body** | Any ESP32, Arduino, or nRF52 rover | Implement a **20-byte ASCII BLE contract** ([spec](./docs/BRING_YOUR_OWN_BODY.md)) and Spark drives your chassis. |
| **C · Reference Kit** | Optional **[XIAO Robot Kit](#reference-hardware-optional)** | Ready-made firmware via the **[1-click browser flasher](https://ayproject.github.io/XIAO-Robot-Lab/)** — zero toolchain setup. |

---

## Architecture

Most old smartphones already carry an OLED screen, dual cameras, dual mics, a speaker, BLE, Wi-Fi, and far more compute than a microcontroller. Instead of stuffing everything onto one board, **Spark splits the job cleanly**: the **phone** owns perception, expression, and planning; the **MCU** owns real-time reflexes, watchdogs, and safe braking.

<p align="center">
  <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/architecture.png" width="100%" alt="XIAO Robot Lab Split-Brain Architecture: Cloud/Local AI, Spare Android Phone Brain, and 20-byte BLE MCU Body" />
</p>

---

## What Makes Spark Different

### A face that actually feels alive
Spark swaps stiff status text for a breathing dual-tone OLED face — rising `z Z` sleep particles, an orbiting thinking arc, a 7-bar liquid equalizer, tap-to-pet happy eyes, and a **100% text-free** voice call stage. When idle, flip into **OLED Nightstand Clock** or **25/5 Pomodoro Focus** mode with gentle time-of-day ambient tinting.

### Talks globally, without interrupting itself
Pick the voice stack that fits where you live: **OpenAI** (`Whisper` + TTS), **ElevenLabs** (`eleven_multilingual_v2`), **Volcengine `Seed 2.0`**, or built-in **System Voice** across **6 languages** (`EN`, `ZH`, `JA`, `ES`, `KO`, `DE`). Everything routes through media loudspeaker output (`MODE_NORMAL` + `USAGE_MEDIA`) so older phones never slip into quiet earpiece call mode — plus a standby wake-word listener and an optional offline **Sherpa-ONNX KWS** bridge ([guide](./docs/WAKE_WORD_KWS.md)).

### Honest by design — never lies about moving
Most LLM robots happily say *"Done dancing!"* even when Bluetooth dropped ten seconds ago. Spark waits until the chassis physically acknowledges (`K|seq`) before announcing a motion, injects live battery/arm/IMU telemetry into every prompt, and lets **`STOP` bypass the LLM and busy locks completely** over a priority `S|seq` frame.

### Eyes that know left from right
Fast offline `FaceDetector` tracks your face and turns the chassis safely in place, while CameraX keeps a live front/rear PiP preview (tap to flip). Before any frame goes to a vision model, Spark stamps a translucent green bearing ruler onto the **outgoing JPEG only** so the model stops confusing image-left with robot-left.

### Your models, cloud or self-hosted
One-tap presets connect **OpenAI**, **Google Gemini**, **Groq**, **DeepSeek**, or **Volcengine Coding Plan** — or wrap your local **[Ollama](./docs/OLLAMA_HTTPS.md)** server in HTTPS via Tailscale Serve, Caddy, or Cloudflare Tunnel. Core actions (wave, spin, dance, stop) also work offline with zero API keys.

<details>
<summary><strong>🛠️ 3 real-world bugs that shaped this design (engineering notes)</strong></summary>

<br/>

| What Broke | Why It Happened | Fix in XIAO Robot Lab |
| :--- | :--- | :--- |
| **Robot talked to itself** | Media loudspeaker output bypasses OEM hardware AEC on older Android skins (e.g. Nova 7). | Software **Echo Gate** + `500 ms` reverb tail guard + `480 ms` pre-roll barge-in + relaxed `1100 ms / 1500 ms` ASR endpointing. |
| **"Done!" while wheels stayed still** | Optimistic speech before BLE ACK, plus `[done:dance]` history tags made the LLM drop JSON `steps`. | Two-phase honest speech (`K|seq` first), strict **JSON-only** chat history, `response_format` fallback, and 11-skill validation (`≤8` steps). |
| **VLM flipped front/rear directions** | Portrait phone uses front cam as `+Y` and rear cam as `-Y`, reversing left/right perspective. | Outgoing-only green spatial bearing ruler (`FRONT(+Y)/L20\|0\|R20/HDG`) stamped after `8×8` luma diff, plus 8-sector landmark memory. |

</details>

---

## Bring Your Own Body

No proprietary lock-in. Any **ESP32**, **ESP32-S3**, **Arduino**, or **nRF52** rover that implements this tiny **20-byte ASCII BLE GATT** contract can serve as Spark's body in an evening.

<p align="center">
  <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/byob-protocol.png" width="100%" alt="Bring Your Own Body — 20-byte ASCII BLE Handshake, Capabilities, ACK-Before-Speech, and Priority Emergency Stop" />
</p>

| Frame | Direction | Purpose |
| :--- | :--- | :--- |
| `RV1` → `V\|1` | Handshake | Required protocol check (unlocks presets, drive & stop) |
| `RC` → `C\|2\|DM,TD,WV,AP,TM` | Negotiate | Optional capability flags (mm move, deg turn, wave, arms, telemetry) |
| `A\|seq\|id` | Cmd | Preset animations (`1` wave, `2` handshake, `3` open_arms, `4` home, `5` greeting, `6` spin, `7` dance) |
| `M\|seq\|mm` / `T\|seq\|L\|R\|deg` | Cmd | Measured move / turn with `P\|seq` `250 ms` lease heartbeat |
| `G\|seq\|l\|r\|ms` | Cmd | Dual-arm servo target (`100..2500 ms`; client inverts left servo `180 - leftDeg`) |
| `Q` → `I\|state\|batMv\|l\|r\|imu` | Poll | Battery & sensor telemetry (paused while busy/stopping) |
| `S\|seq` → `F\|seq\|0` | Priority | Emergency stop bypassing busy & sequence checks (`~100 ms` on bench) |

👉 **[Read the full `BRING_YOUR_OWN_BODY.md` implementation guide](./docs/BRING_YOUR_OWN_BODY.md)** *(UUIDs, error codes, watchdog rules & minimal checklist)*

---

## Screenshots

| Sleeping Stage (EN) | Identity & Thinking (ZH) | Tap-to-Pet Reaction | Settings & Voices | Smooth D-Pad & Actions |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/main-en.png" width="176" alt="Main OLED stage in English" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/intro-zh.png" width="176" alt="Spark self-introduction and thinking eyes" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/tap-to-pet.png" width="176" alt="Tap-to-pet happy reaction" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/settings.png" width="176" alt="Settings with language and voice presets" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/remote-dpad.png" width="176" alt="Directional remote and preset action grid" /> |

---

## Downloads

Prebuilt binaries from **[v1.1.1 Release](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.1.1)** — no compiler required:

| Artifact | Description | Size |
| :--- | :--- | :---: |
| **[`XIAO-Robot-Lab-v1.1.1.apk`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.1.1/XIAO-Robot-Lab-v1.1.1.apk)** | Android app (API 26+, 6 languages, 4 voice engines, Clock & Pomodoro) | ~18 MB |
| **[`xiao_motor_firmware.bin`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.1.1/xiao_motor_firmware.bin)** | ESP32-S3 reference firmware (`V1+M1+M2`, Anti-Stall PID, `production`) | 683 KB |
| **[`spark-demo.mp4`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4)** | Full 1m 24s HD demo video with audio (720×1280) | 13.0 MB |
| **[`spark-demo-38s.mp4`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo-38s.mp4)** | 38s vertical highlight demo with audio (720×1280) | 8.6 MB |

---

## Quick Start

1. **Install the Android App** — sideload [`XIAO-Robot-Lab-v1.1.1.apk`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.1.1/XIAO-Robot-Lab-v1.1.1.apk) on any Android 8.0+ phone. *(Already usable standalone as a Desk-Pet!)*
2. **Flash a Reference Chassis (optional)** — open the **[1-Click Browser Firmware Flasher](https://ayproject.github.io/XIAO-Robot-Lab/)** in desktop Chrome/Edge, plug in USB-C, and flash in ~20 seconds.
3. **Pair & Configure** — tap **Connect** (top-right) to scan over BLE, then open **Settings** to pick your language, model provider (keys stay strictly local in `SharedPreferences`, `allowBackup="false"`), voice engine, and standby wake-word.

<details>
<summary><strong>CLI build, esptool & model provider presets</strong></summary>

<br/>

**Build Android APK from source** (Android Studio or JDK 17 + Gradle 8.11):
```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.ayproject.xiaorobotphone/.MainActivity
```

**Flash firmware via `esptool`** (app partition at `0x10000`, SHA-256 `79D71536...965B157`):
```bash
esptool.py --chip esp32s3 --port COM11 --baud 460800 write_flash 0x10000 xiao_motor_firmware.bin
```

**Supported LLM providers** (1-tap presets inside Settings):

| Provider | Base URL | Suggested Model |
| :--- | :--- | :--- |
| **OpenAI** | `https://api.openai.com/v1` | `gpt-4o-mini` |
| **Google Gemini** | `https://generativelanguage.googleapis.com/v1beta/openai` | `gemini-2.5-flash` |
| **Groq** | `https://api.groq.com/openai/v1` | `llama-3.3-70b-versatile` |
| **DeepSeek** | `https://api.deepseek.com/v1` | `deepseek-chat` |
| **Local Ollama (HTTPS)** | `https://<host>/v1` | `qwen2.5:7b` / `llama3.2-vision` — **[Guide](./docs/OLLAMA_HTTPS.md)** |
| **Volcengine Coding Plan** | *(your plan endpoint)* | `deepseek-v4.1-flash-1214` *(speech locked to `/api/v3/plan/`)* |
| **Offline Rules** | *(none required)* | Built-in local parser (wave, dance, spin, move, stop) |

</details>

---

## Reference Hardware (Optional)

<table>
  <tr>
    <td width="300" align="center">
      <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/xiao-robot-kit.jpg" width="270" alt="Seeed Studio XIAO Robot Kit reference chassis" />
    </td>
    <td>
      <p>The firmware and mechanics in this repo were developed and bench-tested on the modular <strong>Seeed Studio XIAO Robot Kit</strong> (any BLE rover implementing the protocol above works too):</p>
      <ul>
        <li><strong>MCU:</strong> XIAO ESP32-S3 Plus (dual-core LX7 @ 240 MHz, 8 MB PSRAM, 16 MB Flash, BLE 5.0)</li>
        <li><strong>Board:</strong> 2× GC9112 motor drivers, 4× PWM servo ports, onboard <strong>LSM6DS3TR-C</strong> 6-axis IMU, 2S LiPo charging, Grove ports</li>
        <li><strong>Actuators:</strong> 2× N20 encoder-geared DC motors, 2× Feetech FT1190M metal-gear servos</li>
        <li><strong>3D Enclosure:</strong> <a href="https://makerworld.com/en/models/3722585-xiao-robot-kit-3d-enclosure-reference-design">Reference STL/CAD on MakerWorld</a> (by Seeed Studio, <code>CC BY-NC-SA 4.0</code>)</li>
        <li><strong>Links:</strong> <a href="./firmware/">Firmware Source</a> • <a href="https://ayproject.github.io/XIAO-Robot-Lab/">1-Click Flasher</a> • <a href="https://wiki.seeedstudio.com/xiao_robot_kit_getting_started/">Official Wiki</a> • <a href="https://www.seeedstudio.com/XIAO-Robot-Kit-p-7054.html">Hardware Page</a></li>
      </ul>
    </td>
  </tr>
</table>

*Compatibility note: Android app uses standard Android SDK APIs only and has been tested on Android 8.0+ devices (including Huawei Nova 7 / HarmonyOS 4.2 compatible layer, API 31).*

---

## Docs & Source Map

- **[Bring Your Own Body (`docs/BRING_YOUR_OWN_BODY.md`)](./docs/BRING_YOUR_OWN_BODY.md)** — 20-byte BLE contract for custom ESP32 / Arduino / nRF52 chassis
- **[3D Enclosure Reference Design (MakerWorld)](https://makerworld.com/en/models/3722585-xiao-robot-kit-3d-enclosure-reference-design)** — Free STL/CAD shell with articulated arms & phone cradle (`CC BY-NC-SA 4.0`)
- **[Local Ollama over HTTPS (`docs/OLLAMA_HTTPS.md`)](./docs/OLLAMA_HTTPS.md)** — Tailscale Serve, Caddy (Bearer auth) & Cloudflare Tunnel
- **[Offline Wake-Word KWS (`docs/WAKE_WORD_KWS.md`)](./docs/WAKE_WORD_KWS.md)** — Add optional `Sherpa-ONNX Zipformer KWS` native assets
- **[Firmware Baseline (`firmware/BASELINE.md`)](./firmware/BASELINE.md)** — Upstream attribution & Anti-Stall Boost PID notes

<details>
<summary><strong>📂 Project Structure</strong></summary>

```text
app/src/main/java/com/ayproject/xiaorobotphone/
├── MainActivity.kt              # Edge-to-edge host & runtime permissions
├── theme/Tokens.kt              # OLED colors, ambient tints & 6-language moods
├── robot/
│   ├── Protocol.kt              # Sticky V1 + M1 + M2 ASCII frame codec
│   ├── SkillPlan.kt             # 11 registered skills & parameter validator
│   └── StickyRobotClient.kt     # Serialized BLE GATT central & priority STOP
├── agent/
│   ├── AgentTypes.kt            # Config, 6-lang enum, voice & desk modes
│   ├── AppStrings.kt            # Localized UI table (ZH/EN/JA/ES/KO/DE)
│   ├── OpenAiGateway.kt         # Multimodal LLM client & local SharedPreferences
│   ├── PlanParser.kt            # 6-lang local parser, prompts, wake & identity
│   ├── WebSearch.kt             # Zero-key weather (wttr.in) & Wiki/DDG lookup
│   ├── VolcSpeechProtocol.kt    # /api/v3/plan/ Seed ASR 2.0 & TTS 2.0 protocol
│   ├── VolcVoiceClient.kt       # Media-routed AudioTrack, echo gate & barge-in
│   ├── CloudVoiceAdapters.kt    # OpenAI Whisper/TTS & ElevenLabs MP3 adapters
│   ├── OfflineWakeWordEngine.kt # Sherpa-ONNX KWS reflection bridge + standby STT
│   ├── LocalSttHelper.kt        # 6-locale Android SpeechRecognizer wrapper
│   ├── VoiceVad.kt              # Adaptive RMS VAD for capture & barge-in
│   ├── VisionService.kt         # CameraX PiP, ring buffer, spatial ruler & FaceDetector
│   ├── SpatialWorld.kt          # Odometry heading, 8-sector landmarks & distance est.
│   ├── ProactiveEngine.kt       # Return/approach/scene-diff/idle/low-battery engine
│   ├── VisualSearch.kt          # Multi-angle VLM object search
│   └── VisualSearchFollow.kt    # In-place face-following controller
└── ui/
    ├── RobotFace.kt             # Sculpted OLED eyes, aura, particles & tap-to-pet
    ├── DeskPetViews.kt          # OLED Nightstand Clock & 25/5 Pomodoro timer
    └── XiaoApp.kt               # Main stage, voice call island & settings sheets
```

</details>

## Roadmap

- [x] Gradle Wrapper (`gradlew`) & GitHub Actions debug APK CI
- [x] OpenAI (`Whisper` + TTS) & ElevenLabs voice adapters
- [x] 6-language support (`ZH` / `EN` / `JA` / `ES` / `KO` / `DE`)
- [x] Standalone Desk-Pet Mode (OLED Clock, 25/5 Pomodoro & ambient tint)
- [x] 24/7 standby wake-word engine + **Sherpa-ONNX Zipformer KWS** reflection bridge
- [x] Local Ollama HTTPS docs & **Bring Your Own Body** BLE spec
- [ ] Long-duration battery & thermal profiling for docked desktop phones
- [ ] Community chassis examples (Arduino / nRF52 / 3D-printed rover)

## Acknowledgments & License

- Reference chassis: [Seeed Studio XIAO Robot Kit](https://wiki.seeedstudio.com/xiao_robot_kit_getting_started/) • Upstream BLE baseline: [XIAO-Robot-Kit-Sticky](https://github.com/AYproject/XIAO-Robot-Kit-Sticky)
- Thanks to [@flaviomartil](https://github.com/flaviomartil) for improving `docs/OLLAMA_HTTPS.md` (PR #6)

Released under the [Apache License 2.0](LICENSE).
