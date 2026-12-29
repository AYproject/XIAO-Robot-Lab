# What leaves the phone?

[中文](#zh) · [Quick start](../README.md#start) · [Report a concern privately](../SECURITY.md)

This guide describes the [v1.1.1 Android download](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.1.1). It is a **debuggable build signed with an Android debug certificate**. Check the release notes for your version before relying on a particular behavior.

> **Source builds from main** — Web lookup is opt-in and off by default. With it off, the lookup path skips all three search providers, including when you use Ollama. This setting does not disable system speech or model requests. Speech diagnostics record the input source and length. Keep redacting logs. These changes are **not included in the v1.1.1 APK**.

For a first test without a provider account, tap Spark's face or try the clock with the camera and voice features off. Select **Offline Rules** to parse basic commands locally. Speech, wake words, vision and web requests have separate data paths.

| Feature | What happens in v1.1.1 |
| --- | --- |
| Robot control | The phone sends action frames and receives telemetry over BLE. Android 11 and earlier may ask for location permission for BLE scanning. The local STOP control works without a model request. |
| System speech and standby wake | When enabled, Spark uses Android's installed speech recognition service. That service may send audio to its servers. The download lacks the optional Sherpa-ONNX models. [Wake-word details](./WAKE_WORD_KWS.md) |
| Cloud voice | Depending on the selected service, microphone audio goes to the speech provider for recognition or text goes to the provider for synthesis. Check the provider's retention terms before using it around other people. |
| Model requests | The configured endpoint can receive the prompt, robot context and up to six recent chat entries. Vision requests can include selected camera frames. Local face tracking does not require a cloud vision model. |
| Web results | A text-only model request matching certain keywords can send a city or search text to wttr.in, Wikipedia or DuckDuckGo. This can also happen with a self-hosted Ollama endpoint. **v1.1.1 has no independent web lookup switch.** |

If you need an offline demonstration, disable network access, skip voice and remote models, and use touch controls or BLE. A local model address alone does not keep all traffic on the device.

## Keys, upgrades and diagnostics

- Spark saves model and voice keys in app-private Android preferences. The app does not separately encrypt these values. Use a limited test key and revoke it at the provider if exposed. Clear app storage before handing off a test phone. This removes local settings too.
- Android can reject an update signed with a different certificate. Before removing an existing install, note any non-secret settings you want to restore. Do not publish screenshots of your settings.
- Logs can include speech transcripts, model replies, service errors and device details. Share only the smallest redacted excerpt. Remove authorization headers, keys, URLs, names, addresses, private conversations, photos and recordings. If you have already exposed private information, [contact the maintainer](../SECURITY.md).

Implementation references for this download include the [model gateway](https://github.com/AYproject/XIAO-Robot-Lab/blob/v1.1.1/app/src/main/java/com/ayproject/xiaorobotphone/agent/OpenAiGateway.kt), [web lookup](https://github.com/AYproject/XIAO-Robot-Lab/blob/v1.1.1/app/src/main/java/com/ayproject/xiaorobotphone/agent/WebSearch.kt) and [voice adapters](https://github.com/AYproject/XIAO-Robot-Lab/blob/v1.1.1/app/src/main/java/com/ayproject/xiaorobotphone/agent/CloudVoiceAdapters.kt). See also [Android speech recognition](https://developer.android.com/reference/android/speech/SpeechRecognizer) and [app signing](https://developer.android.com/studio/publish/app-signing).

<a id="zh"></a>

## 哪些数据会离开手机？

[快速上手](../README_ZH.md#start) · [私下报告安全问题](../SECURITY.md)

本文对应 [v1.1.1 安卓安装包](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.1.1)。该版本使用 Android 调试证书签名，允许调试。使用其他版本时请核对相应发布说明。

> **从 main 编译的版本**已增加联网检索开关，默认关闭。关闭时不会通过该检索路径请求下方三个外部服务，自建 Ollama 也一样。该开关不控制系统语音或模型请求。语音诊断只记录来源和长度，分享日志前仍需脱敏。**v1.1.1 下载包不含这些修改。**

首次体验可以关闭语音和相机，摸摸 Spark 的脸，或使用时钟。选择「离线规则」后，基础指令在本机解析。语音识别、待机唤醒、视觉问答和联网检索各有独立的数据流。

| 功能 | v1.1.1 的数据流 |
| --- | --- |
| 控制底盘 | 手机通过 BLE 发送动作并接收遥测。Android 11 及以下扫描时可能请求定位权限。点击本地急停无需请求模型。 |
| 系统语音和待机唤醒 | 开启后使用手机上的系统识别服务，可能由该服务上传音频。下载包未内置 Sherpa-ONNX 模型。[查看唤醒说明](./WAKE_WORD_KWS.md) |
| 云端语音 | 根据服务选择，语音识别会发送麦克风音频，语音合成会发送待朗读的文字。在他人附近启用前，请了解服务商的数据保留规则。 |
| 模型对话与视觉问答 | 配置的模型服务可收到问题、机器人状态和最近最多六条对话记录。视觉请求还可能带上选取的相机画面。本机人脸跟踪无需云端视觉模型。 |
| 联网检索 | 无图模型请求命中特定关键词时，可能把城市或查询文字发往 wttr.in、维基百科或 DuckDuckGo。自建 Ollama 也可能触发。**v1.1.1 没有独立的联网检索开关。** |

需要离线演示时，请关闭网络，跳过语音和远程模型，使用触摸或 BLE 遥控。仅修改模型地址无法保证所有数据都留在本机。

### 密钥、升级和日志

- 模型与语音密钥保存在应用私有偏好设置中，应用未对这些值单独加密。建议使用权限受限的测试密钥。发生暴露时，在服务商处撤销。把测试机交给别人前可清除应用数据，这也会删除本地设置。
- 签名证书不同时，Android 可能拒绝覆盖安装。卸载前请记下需要恢复的非敏感配置。不要公开设置页截图。
- 日志可能含语音转写、模型回复、服务错误和设备信息。公开反馈时只附必要的脱敏片段，移除授权头、密钥、网址、姓名、设备地址和私人对话。请勿上传原始照片和录音。如已暴露隐私，请[私下联系维护者](../SECURITY.md)。
