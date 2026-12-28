# Offline 24/7 Wake-Word Engine (`Sherpa-ONNX Zipformer KWS` + Standby Mode)

XIAO Robot Lab keeps its prebuilt APK lean (~18 MB) while supporting two wake-word modes before you tap the Call button:

1. **Built-in Standby Wake Word (works out of the box, zero extra downloads)**
   - Toggle **Settings → Perception & Companion → Standby Wake Word ("Spark")**.
   - Reuses Android's built-in `SpeechRecognizer` in a low-overhead loop when no call is active.
   - Recognizes `"Spark"`, `"Hey Spark"`, `"火种"`, `"スパーク"`, `"스파크"`, `"Chispa"`, `"Funke"` and wakes Spark automatically.
   - Automatically releases the microphone the moment a live voice call starts, and resumes when you hang up.

2. **Optional True Offline `Sherpa-ONNX` Zipformer KWS (100% on-device, zero network)**
   - `OfflineWakeWordEngine.kt` includes a **reflection-guarded bridge** for `com.k2fsa.sherpa.onnx.KeywordSpotter`.
   - The default APK does **not** bundle native `.so` libraries or ONNX model files to keep the download small.
   - Once you add the official `sherpa-onnx` AAR + Zipformer KWS model below and rebuild, the app automatically switches to **Sherpa-ONNX KWS** with zero code changes.

---

## Enable `Sherpa-ONNX` Zipformer KWS

### 1. Download the official Android AAR

Download the latest `sherpa-onnx-*.aar` release from the official repo:
- <https://github.com/k2fsa/sherpa-onnx/releases>

Place it at:
```text
app/libs/sherpa-onnx.aar
```

Then add this line inside `dependencies { ... }` in `app/build.gradle.kts`:
```kotlin
implementation(files("libs/sherpa-onnx.aar"))
```

### 2. Download a Zipformer KWS model

Pick a compact streaming keyword-spotting model from the official model list (e.g. `sherpa-onnx-kws-zipformer-gigaspeech-3.3M-2024-01-01` for English or `sherpa-onnx-kws-zipformer-wenetspeech-3.3M-2024-01-01` for Chinese):
- <https://github.com/k2fsa/sherpa-onnx/releases/tag/kws-models>

Extract and copy the following files into `app/src/main/assets/kws/`:
```text
app/src/main/assets/kws/
├── encoder.int8.onnx
├── decoder.int8.onnx
├── joiner.int8.onnx
├── tokens.txt
└── keywords.txt
```

Rename the model's `encoder-*.int8.onnx`, `decoder-*.int8.onnx`, and `joiner-*.int8.onnx` to the short names above (or adjust the constants at the top of `OfflineWakeWordEngine.kt`).

### 3. Configure `keywords.txt`

Follow Sherpa-ONNX token format (phoneme/BPE tokens separated by spaces, optional `:boost` / `#threshold` / `@label`):
```text
▁S P A R K @SPARK
▁H E Y ▁S P A R K @HEY_SPARK
```

### 4. Rebuild & Verify

```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Open **Settings → Perception & Companion** — the subtitle under **Standby Wake Word** will automatically display **`Engine: Sherpa-ONNX KWS`** instead of **`Engine: System SpeechRecognizer`**.

---

## Troubleshooting

- **`AudioRecord` contention**: Android only allows one active mic capture stream on most devices. `XiaoController` automatically pauses the wake-word engine before starting `VolcVoiceClient`, `OpenAiVoiceClient`, or `ElevenLabsVoiceClient`, and restarts it when the call ends.
- **No wake-word hits in Standby mode**: Some Android builds lack an offline speech pack or throttle background `SpeechRecognizer` restarts. Install your system's offline voice pack (or add Sherpa-ONNX above for deterministic offline KWS).
- **Battery note**: On older spare phones running 24/7 on a desk, keep the phone plugged in or switch to **Desk-Pet Clock** mode when idle.
