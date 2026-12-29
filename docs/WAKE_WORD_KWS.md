# How Spark listens for its name

## Using the Android download

In [v1.1.1](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.1.1), open **Settings → Perception & Companion → Standby Wake Word**. Allow microphone access, keep Spark in the foreground with no active call and say “Hey Spark”. Standby listening pauses when the app leaves the foreground or starts a call.

The APK uses Android's [SpeechRecognizer](https://developer.android.com/reference/android/speech/SpeechRecognizer). Availability, supported languages and network use depend on your installed recognition service. Even with **Offline Rules** selected, recognition can send audio off the phone. [What leaves the phone?](./PRIVACY.md)

If Spark does not respond, first check microphone permission and whether ordinary system speech recognition works in the selected language. Check foreground listening before trying a custom build.

## Optional Sherpa-ONNX integration for developers

The download does not include a Sherpa-ONNX AAR or keyword model. Local keyword spotting covers the wake phrase. Recognition and planning after wake-up still depend on the configured services.

> **Compatibility note for v1.1.1**
> The [v1.1.1 bridge](https://github.com/AYproject/XIAO-Robot-Lab/blob/v1.1.1/app/src/main/java/com/ayproject/xiaorobotphone/agent/OfflineWakeWordEngine.kt#L126-L134) looks up a zero-argument `createStream()`. The standard [Sherpa-ONNX 2.0.4 Android AAR](https://github.com/k2-fsa/sherpa-onnx/releases/tag/v2.0.4) exposes `createStream(String)`. Adding that AAR and a model alone will not activate this path. Initialization can fall back to system recognition even if the engine label shows Sherpa.

The bridge on main now tries the string overload first, supports the older no-argument form and tracks the selected backend after startup. A working model and device check are still required.

For a custom build, first verify the actual method signatures against your chosen AAR and the [bridge in your checkout](../app/src/main/java/com/ayproject/xiaorobotphone/agent/OfflineWakeWordEngine.kt). Record the library version and model used. The following paths describe the v1.1.1 bridge.

1. Place the Android library at `app/libs/sherpa-onnx.aar` and add `implementation(files("libs/sherpa-onnx.aar"))` under `dependencies` in `app/build.gradle.kts`.
2. Choose a compatible [streaming keyword model](https://github.com/k2-fsa/sherpa-onnx/releases/tag/kws-models). Place the matching files under `app/src/main/assets/kws/`. Use the model's tokenizer and language to generate the keyword tokens.
3. Build the [debug APK](../CONTRIBUTING.md) and test on a device. Avoid committing downloaded model or library binaries with a code change.

```text
app/src/main/assets/kws/
├── encoder.int8.onnx
├── decoder.int8.onnx
├── joiner.int8.onnx
├── tokens.txt
└── keywords.txt
```

## Verify the running backend

Inspect `adb logcat -s XiaoWakeEngine` locally at startup. In v1.1.1, look for `started Sherpa-ONNX KWS` or `started standby SpeechRecognizer`. Check for fallback messages. A label or a successful offline wake alone cannot identify the backend because some system services also work offline.

Test a cold start without network, listen for a known phrase, start and end a call, then background and reopen Spark. In a separate build missing a required asset, check which backend starts. Report the observed backend, device and versions without uploading speech or raw logs.
