# What leaves the phone?

[中文](#zh) · [Quick start](../README.md#start) · [Report a concern privately](../SECURITY.md)

This guide describes the [v1.2.0 Android download](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.2.0). **v1.2.0 is a non-debuggable build signed with the project release certificate.** Upgrading from earlier debug-signed releases (`v1.0.0`–`v1.1.1`) requires uninstalling once first. Check the release notes for your version before relying on a particular behavior.

For a first test without a provider account, tap Spark's face or try the clock with the camera and voice features off. Select **Offline Rules** to parse basic commands locally. Speech, wake words, vision and web requests have separate data paths.

| Feature | What happens in v1.2.0 |
| --- | --- |
| Robot control | The phone sends action frames and receives telemetry over BLE. Android 11 and earlier may ask for location permission for BLE scanning. The local STOP control works without a model request. |
| System speech and standby wake | When enabled, Spark uses Android's installed speech recognition service. That service may send audio to its servers. The download lacks the optional Sherpa-ONNX models. [Wake-word details](./WAKE_WORD_KWS.md) |
| Cloud voice | Depending on the selected service, microphone audio goes to the speech provider for recognition or text goes to the provider for synthesis. Check the provider's retention terms before using it around other people. |
| Model requests | The configured endpoint can receive the prompt, robot context and up to six recent chat entries. Vision requests can include selected camera frames. Local face tracking does not require a cloud vision model. |
| Web results | **Off by default.** Only when you enable **Live Web Lookup** in Settings can text-only model requests matching certain keywords send a city or search text to wttr.in, Wikipedia or DuckDuckGo (including with a self-hosted Ollama endpoint). This switch does not disable system speech or model requests. |

If you need an offline demonstration, disable network access, skip voice and remote models, and use touch controls or BLE. A local model address alone does not keep all traffic on the device.

## Keys, upgrades and diagnostics

- Spark saves model and voice keys in app-private Android preferences. The app does not separately encrypt these values. Use a limited test key and revoke it at the provider if exposed. Clear app storage before handing off a test phone. This removes local settings too.
- Android can reject an update signed with a different certificate. Before removing an existing install, note any non-secret settings you want to restore. Do not publish screenshots of your settings.
- Logs redact speech transcripts, model replies, search queries and error bodies, keeping only source/status/length/error class. Still review and redact excerpts before posting publicly (remove keys, URLs, names, addresses, photos or recordings). If you have already exposed private information, [contact the maintainer](../SECURITY.md).

Implementation references for this download include the [model gateway](https://github.com/AYproject/XIAO-Robot-Lab/blob/v1.2.0/app/src/main/java/com/ayproject/xiaorobotphone/agent/OpenAiGateway.kt), [web lookup](https://github.com/AYproject/XIAO-Robot-Lab/blob/v1.2.0/app/src/main/java/com/ayproject/xiaorobotphone/agent/WebSearch.kt) and [voice adapters](https://github.com/AYproject/XIAO-Robot-Lab/blob/v1.2.0/app/src/main/java/com/ayproject/xiaorobotphone/agent/CloudVoiceAdapters.kt). See also [Android speech recognition](https://developer.android.com/reference/android/speech/SpeechRecognizer) and [app signing](https://developer.android.com/studio/publish/app-signing).

<a id="zh"></a>

## 哪些数据会离开手机？

[快速上手](../README_ZH.md#start) · [私下报告安全问题](../SECURITY.md)

本文对应 [v1.2.0 安卓安装包](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.2.0)。**v1.2.0 起使用项目正式发布证书签名并关闭调试。** 从早期调试版（`v1.0.0`–`v1.1.1`）升级时需先卸载一次旧包。使用其他版本时请核对相应发布说明。

首次体验可以关闭语音和相机，摸摸 Spark 的脸，或使用时钟。选择「离线规则」后，基础指令在本机解析。语音识别、待机唤醒、视觉问答和联网检索各有独立的数据流。

| 功能 | v1.2.0 的数据流 |
| --- | --- |
| 控制底盘 | 手机通过 BLE 发送动作并接收遥测。Android 11 及以下扫描时可能请求定位权限。点击本地急停无需请求模型。 |
| 系统语音和待机唤醒 | 开启后使用手机上的系统识别服务，可能由该服务上传音频。下载包未内置 Sherpa-ONNX 模型。[查看唤醒说明](./WAKE_WORD_KWS.md) |
| 云端语音 | 根据服务选择，语音识别会发送麦克风音频，语音合成会发送待朗读的文字。在他人附近启用前，请了解服务商的数据保留规则。 |
| 模型对话与视觉问答 | 配置的模型服务可收到问题、机器人状态和最近最多六条对话记录。视觉请求还可能带上选取的相机画面。本机人脸跟踪无需云端视觉模型。 |
| 联网检索 | **默认关闭。** 仅在设置中手动打开「允许联网查询」后，无图模型请求命中特定关键词时才可能将城市或查询文字发往 wttr.in、维基百科或 DuckDuckGo（自建 Ollama 同样受此开关控制）。该开关不控制系统语音或模型请求。 |

需要离线演示时，请关闭网络，跳过语音和远程模型，使用触摸或 BLE 遥控。仅修改模型地址无法保证所有数据都留在本机。

### 密钥、升级和日志

- 模型与语音密钥保存在应用私有偏好设置中，应用未对这些值单独加密。建议使用权限受限的测试密钥。发生暴露时，在服务商处撤销。把测试机交给别人前可清除应用数据，这也会删除本地设置。
- 签名证书不同时，Android 可能拒绝覆盖安装。卸载前请记下需要恢复的非敏感配置。不要公开设置页截图。
- 日志已对语音转写、模型回复、搜索词和错误正文脱敏，仅保留来源/状态码/长度/异常类名。公开反馈前仍请检查并移除密钥、网址、姓名、设备地址、照片或录音。如已暴露隐私，请[私下联系维护者](../SECURITY.md)。
