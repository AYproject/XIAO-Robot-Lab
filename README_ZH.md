<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="./docs/assets/spark-logo-dark.svg">
    <img src="./docs/assets/spark-logo-light.svg" width="640" alt="XIAO Robot Lab">
  </picture>
</p>

<h1 align="center">让旧手机长出手臂和轮子</h1>

<p align="center">
  <strong>Spark</strong> 是一只装在安卓手机里的桌宠。接上 <strong>ESP32</strong> 底盘，它就能转向你、挥手打招呼。<br>复用手机的摄像头、麦克风和屏幕，按需接入 <strong>LLM</strong>，体验轻量级具身智能。
</p>

<p align="center">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/latest"><img src="https://img.shields.io/github/v/release/AYproject/XIAO-Robot-Lab?label=release&amp;color=ff824c" alt="Latest release"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-57d7b9" alt="Android 8.0+">
  <a href="#hardware"><img src="https://img.shields.io/badge/ESP32--S3-BLE-81bdff" alt="ESP32-S3 BLE"></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/actions/workflows/android-ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/AYproject/XIAO-Robot-Lab/android-ci.yml?label=CI" alt="Android CI"></a>
  <a href="./LICENSE"><img src="https://img.shields.io/github/license/AYproject/XIAO-Robot-Lab?color=b5a3ff" alt="Apache 2.0"></a>
</p>

<p align="center">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.2.0/XIAO-Robot-Lab-v1.2.0.apk"><img src="./docs/assets/spark-apk-zh.svg" width="164" alt="下载 Android APK v1.2.0"></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo-38s.mp4"><img src="./docs/assets/spark-video-zh.svg" width="164" alt="观看 38 秒实机演示"></a>
</p>

<p align="center">
  <a href="./README.md"><strong>English</strong></a> ·
  <a href="./README_JA.md"><strong>日本語</strong></a> ·
  <a href="#start">快速上手</a> ·
  <a href="#architecture">工作原理</a> ·
  <a href="#hardware">组装小车</a> ·
  <a href="./docs/BRING_YOUR_OWN_BODY.md">蓝牙协议</a> ·
  <a href="./docs/PRIVACY.md#zh">隐私</a> ·
  <a href="#contact">联系</a>
</p>

<p align="center">
  <img src="./docs/images/tap-to-pet.png" width="20%" alt="轻触屏幕，Spark 眯眼笑起来">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4"><img src="./docs/images/spark-demo.gif" width="25%" alt="Spark 桌面机器人实拍，点击观看有声视频"></a>
  <img src="./docs/images/remote-dpad.png" width="20%" alt="遥控方向键和预设动作">
</p>

<p align="center">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4">完整有声演示 · 1:24</a>　·　<a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.2.0">版本说明</a>
</p>

<a id="start"></a>

## 先用一台手机试试

**找一台 Android 8.0 或更新版本的手机。** 第一次打开 Spark，可以先跳过蓝牙连接和模型配置。

> **v1.2.0 起改用正式发布证书签名并关闭调试。** 从早期调试版（`v1.0.0`–`v1.1.1`）升级时需先卸载一次旧包（卸载前可记下非敏感配置）。使用语音、相机或模型前，请先看[数据与隐私说明](./docs/PRIVACY.md#zh)。

1. 在手机上[下载 APK](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.2.0/XIAO-Robot-Lab-v1.2.0.apk) 并安装。[发布页](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.2.0)提供了安装包的 SHA-256 校验值。
2. 打开 **XIAO Robot Lab**，轻轻摸一下屏幕上的脸，看看 Spark 的眼睛有什么变化。
3. 睡前切到「床头时钟」，或打开「番茄钟」，让 Spark 陪你专注 25 分钟，再休息 5 分钟。

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="./docs/assets/spark-concept-zh-dark.svg">
    <img src="./docs/assets/spark-concept-zh.svg" width="100%" alt="旧安卓手机接入 LLM，配上 ESP32-S3 底盘，就成了会挥手的 Spark。">
  </picture>
</p>

### 和 Spark 聊一聊

打开「对话与模型」，先选「系统语音」和「离线规则」，再点「保存接口配置」，就可以不填密钥试用。界面支持中文、英语、日语、西班牙语、韩语和德语。

| 想试什么 | 怎么设置 |
| --- | --- |
| 听它介绍自己 | 问一句“你是谁？”手机的系统语音识别可能仍需联网。 |
| 自由对话、规划连续动作 | 选「云端大模型」，选择服务商，填写密钥并核对模型名称。也可以[通过 HTTPS 接入自己的 Ollama](./docs/OLLAMA_HTTPS.md)。 |
| 问它镜头里有什么 | 选一个支持图像输入的模型，打开摄像头预览。使用远程模型时，应用会把选中的画面发给模型服务。 |

<details>
<summary><strong>模型、语音与唤醒词</strong></summary>

应用内置 OpenAI、Gemini、Groq 和 DeepSeek 预设，也支持兼容 OpenAI 接口的 HTTPS 服务和火山引擎 Coding Plan。具体的模型名与服务地址见[设置页源码](./app/src/main/java/com/ayproject/xiaorobotphone/ui/XiaoApp.kt)。

语音可选安卓系统语音、OpenAI 语音、ElevenLabs 语音合成或火山引擎语音。云端语音服务会远程处理音频或文字。v1.2.0 的待机唤醒需要 App 在前台，系统识别可能联网。详见[唤醒词与 Sherpa-ONNX 兼容性](./docs/WAKE_WORD_KWS.md)。

<p align="center">
  <img src="./docs/images/main-en.png" width="27%" alt="睡眠表情">&nbsp;&nbsp;
  <img src="./docs/images/intro-zh.png" width="27%" alt="Spark 正在回答问题">&nbsp;&nbsp;
  <img src="./docs/images/settings.png" width="27%" alt="语言、语音与模型设置">
</p>

</details>

<a id="architecture"></a>

## 一句“挥挥手”是怎么执行的

你说 **“挥挥手”**，手机可以用本地规则匹配动作，也可以请大语言模型（LLM）规划。安卓应用会检查底盘是否支持该动作、参数是否在允许范围内。ESP32-S3 收到指令后驱动手臂，再把执行结果发回手机。

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="./docs/assets/spark-architecture-zh-dark.svg">
    <img src="./docs/assets/spark-architecture-zh.svg" width="100%" alt="手机校验大模型规划的挥手动作，通过 BLE 发送指令。Seeed Studio XIAO Robot Board 上的 XIAO ESP32-S3 Plus 驱动舵机并回传结果。">
  </picture>
</p>

**为什么这套方案很轻？** 屏幕、摄像头、麦克风和扬声器都来自手机。手机能在本地追踪人脸，还能让底盘原地转向你。大模型可以运行在你选择的服务器上，底盘上的控制器只需处理蓝牙通信、电机和传感器。

<details>
<summary><strong>看看蓝牙里实际传输了什么</strong></summary>

每帧最多 20 个 ASCII 字节。下面这次挥手的指令序号是 7。

```text
Android      →  ESP32-S3    A|7|1    请求挥手
Android      ←  ESP32-S3    K|7      已受理
Android      ←  ESP32-S3    F|7|0    执行成功
```

第一条回执只表示控制器接受了指令，最后一条才给出执行结果。每个计划最多包含 8 步，所有动作都要通过[手机端校验](./app/src/main/java/com/ayproject/xiaorobotphone/robot/SkillPlan.kt)。

**急停 STOP** 由手机直接发给底盘，无需等待模型。参考固件检测到蓝牙断开就会停轮。如果连接还在但消息停了，直接驱动的超时时间为 450 毫秒，定距移动和定角转弯为 1,200 毫秒。详见[固件参数](./firmware/shared_protocol/robot_protocol.h)和[蓝牙客户端](./app/src/main/java/com/ayproject/xiaorobotphone/robot/StickyRobotClient.kt)。

</details>

<a id="hardware"></a>

## 装上轮子和手臂

### 使用参考套件

准备一套搭载 **XIAO ESP32-S3 Plus** 的 [Seeed Studio XIAO Robot Kit](https://www.seeedstudio.com/XIAO-Robot-Kit-p-7054.html)、适配的电池和手机支架。参考机身使用两台带编码器的减速电机和两个手臂舵机。

1. 按照[组装指南](https://wiki.seeedstudio.com/xiao_robot_kit_getting_started/)搭建底盘，从 [MakerWorld](https://makerworld.com/en/models/3722585-xiao-robot-kit-3d-enclosure-reference-design) 或 [Printables](https://www.printables.com/model/1937076-xiao-robot-kit-3d-enclosure-reference-design) 下载外壳模型并打印。首次测试时固定好手机，架空车轮，留出双臂摆动空间。
2. 用 USB-C 将开发板接到电脑，在 Chrome 或 Edge 里打开 **[网页烧录器](https://ayproject.github.io/XIAO-Robot-Lab/)**，选择开发板串口。烧录会覆盖板上固件。
3. 在手机上点「连接」，允许蓝牙权限，选中小车。打开「动作与遥控」，点「挥手」。这一步不需要模型密钥。

<details>
<summary><strong>固件文件与硬件型号</strong></summary>

[网页烧录清单](./docs/manifest.json)包含引导程序、分区表和应用固件。[单独下载的固件](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.2.0/xiao_motor_firmware.bin)仅包含应用镜像，适用于应用分区位于 `0x10000` 的兼容布局。

参考底盘使用 GC9112 电机驱动器、LSM6DS3TR-C 惯性传感器、N20 编码器电机和 FT1190M 舵机。生产配置和 ESP-IDF 版本见[固件基线](./firmware/BASELINE.md)。

</details>

### 接入自己的底盘

已有蓝牙小车？从 [GATT 服务和帧格式](./docs/BRING_YOUR_OWN_BODY.md)开始。收到 `RV1` 后回复 `V|1`，实现优先急停，再声明底盘实际支持的动作。使用 ESP32、Arduino 或 nRF52 时都需要适配相应固件。

[查看协议图](./docs/assets/byob-protocol-zh.png) · [查看参考固件](./firmware/robot_firmware/main/)

## 编译与参与开发

准备 JDK 17 和 Android SDK 35，或用 Android Studio 打开项目。

```sh
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

在 Windows 上使用 `gradlew.bat :app:assembleDebug`。[Android CI](./.github/workflows/android-ci.yml) 也会编译调试版。若手机已有其他签名的版本，覆盖安装可能失败。卸载会清除本地设置。

| 想改什么 | 从这里开始 |
| --- | --- |
| 表情和桌宠模式 | [表情绘制](./app/src/main/java/com/ayproject/xiaorobotphone/ui/RobotFace.kt) · [时钟与番茄钟](./app/src/main/java/com/ayproject/xiaorobotphone/ui/DeskPetViews.kt) |
| 语言和动作 | [意图解析](./app/src/main/java/com/ayproject/xiaorobotphone/agent/PlanParser.kt) · [技能校验](./app/src/main/java/com/ayproject/xiaorobotphone/robot/SkillPlan.kt) |
| 镜头和空间记忆 | [视觉服务](./app/src/main/java/com/ayproject/xiaorobotphone/agent/VisionService.kt) · [空间记忆](./app/src/main/java/com/ayproject/xiaorobotphone/agent/SpatialWorld.kt) |
| 自定义底盘 | [蓝牙帧](./app/src/main/java/com/ayproject/xiaorobotphone/robot/Protocol.kt) · [电机控制](./firmware/robot_firmware/main/) |

<details>
<summary><strong>两个在真机上遇到的问题</strong></summary>

- **Spark 会接自己的话。** [火山引擎语音客户端](./app/src/main/java/com/ayproject/xiaorobotphone/agent/VolcVoiceClient.kt)在播报期间和结束后短暂抑制麦克风回声，同时缓存最近一小段声音，以便用户插话时保留开头。
- **切换前后摄像头时，模型容易搞反左右。** [视觉服务](./app/src/main/java/com/ayproject/xiaorobotphone/agent/VisionService.kt)会在发送给模型的图片上标注方向。程序先判断画面是否变化，再绘制标尺，避免把标记变化当成物体移动。

</details>

<a id="contact"></a>

## 联系与社区

**你给 Spark 做了什么样的身体？** 欢迎在[讨论区](https://github.com/AYproject/XIAO-Robot-Lab/discussions)晒图，或在 X 上提及 [AtomDev89（@TaylorCoXUY64M）](https://x.com/TaylorCoXUY64M)。记得带上手机和开发板型号。我们也想看看你的自制底盘，以及长时间运行时的耗电和温度实测。

- **项目合作或私下交流** · 给 AtomDev89 发邮件到 [yangdev89@gmail.com](mailto:yangdev89@gmail.com)。
- **安全与隐私** · 失控、急停失效或数据暴露请[私下报告](./SECURITY.md)。公开反馈前请移除敏感信息。
- **反馈问题或建议功能** · [提交 Issue](https://github.com/AYproject/XIAO-Robot-Lab/issues/new/choose)。遇到故障时，请附上手机型号、安卓版本和复现步骤。
- **贡献代码或文档** · 阅读[贡献指南](./CONTRIBUTING.md)，然后[提交 PR](https://github.com/AYproject/XIAO-Robot-Lab/compare)。

如果 Spark 让你的旧手机重新派上了用场，欢迎[给项目点个 Star](https://github.com/AYproject/XIAO-Robot-Lab)。

## 致谢与许可

Copyright 2026 AYproject

代码采用 [Apache 2.0](./LICENSE) 许可。[Seeed Studio 的 3D 外壳模型](https://makerworld.com/en/models/3722585-xiao-robot-kit-3d-enclosure-reference-design)另行采用 CC BY-NC-SA 4.0 许可。固件基于 [XIAO Robot Kit Sticky](https://github.com/AYproject/XIAO-Robot-Kit-Sticky)。感谢 [@flaviomartil](https://github.com/AYproject/XIAO-Robot-Lab/pull/6) 完善 Ollama 指南。

## 免责声明

XIAO Robot Lab 是一个独立的开源机器人项目。我们从未发行或背书任何加密货币、代币或 NFT。

任何使用本项目名称、标识、GitHub 仓库地址或开发者身份发行的第三方代币，均与本项目无关。

我们不会要求任何人连接加密钱包、领取创作者手续费或参与任何代币相关活动。
