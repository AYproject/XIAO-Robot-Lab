<div align="center">

<h1>XIAO Robot Lab</h1>

<p><strong>别急着回收旧手机，给它装一副身体。</strong></p>
<p>用闲置安卓手机作为 <strong>XIAO Robot Kit</strong> 的 OLED 表情大脑、眼睛、耳朵与声音——认识一下桌面宠物 <strong>Spark（火种）</strong>。</p>

<p>
  <a href="./README.md">English</a> •
  <a href="https://ayproject.github.io/XIAO-Robot-Lab/">⚡ 浏览器一键刷固件</a> •
  <a href="#实机演示">实机演示</a> •
  <a href="#下载安装">下载安装</a> •
  <a href="#硬件套件">硬件套件</a> •
  <a href="#核心特性">核心特性</a> •
  <a href="#实机截图">实机截图</a> •
  <a href="#快速开始">快速开始</a>
</p>

<p>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/actions/workflows/android-ci.yml"><img alt="Android CI" src="https://github.com/AYproject/XIAO-Robot-Lab/actions/workflows/android-ci.yml/badge.svg" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/latest"><img alt="Latest Release" src="https://img.shields.io/github/v/release/AYproject/XIAO-Robot-Lab?style=flat-square&color=39E8A0" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/stargazers"><img alt="GitHub Stars" src="https://img.shields.io/github/stars/AYproject/XIAO-Robot-Lab?style=flat-square&color=FFC54F" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/discussions"><img alt="Discussions" src="https://img.shields.io/badge/Discussions-交流区-57B8FF?style=flat-square" /></a>
</p>

</div>

---

## 实机演示

<p align="center">
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4">
    <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.gif" width="260" alt="Spark 实机演示预览" />
  </a>
</p>

<p align="center">
  <strong>▶️ <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4">观看完整 1 分 24 秒高清有声演示视频（720p MP4）</a></strong>
</p>

## 下载安装

无需编译，直接前往 **[v1.0.1 Release](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.0.1)** 下载现成安装包与固件：

| 文件 | 说明 | 大小 |
| :--- | :--- | :---: |
| **[`XIAO-Robot-Lab-v1.0.1.apk`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.1/XIAO-Robot-Lab-v1.0.1.apk)** | 安卓控制端 APK（Android 8.0+，即装即用） | ~19 MB |
| **[`xiao_motor_firmware.bin`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.1/xiao_motor_firmware.bin)** | ESP32-S3 小车固件（`V1+M1+M2`，防堵转满扭矩 PID，量产板型） | 683 KB |
| **[`spark-demo.mp4`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4)** | 完整 1 分 24 秒高清有声演示视频（720×1280） | 8.2 MB |

> **v1.0.1 更新：** 动态注入本地日期/星期/公历节日；新增免 Key 实时天气（`wttr.in`）与维基/DuckDuckGo 百科查询；ASR 断句放宽至 `1100 ms` + 客户端兜底 `1500 ms`（不再半句抢答）；新增**播报期回声门控 + `500 ms` 尾音消散保护**与预缓冲打断；新增 `OpenAI` / `Gemini` / `Groq` / `DeepSeek` 一键预设、系统自带语音识别模式、`gradlew` 包装器与 GitHub Actions CI。

## 硬件套件

小车基于开源模块化套件 **[Seeed Studio XIAO Robot Kit](https://www.seeedstudio.com/XIAO-Robot-Kit-p-7054.html)** 搭建（[官方 Wiki 入门文档](https://wiki.seeedstudio.com/xiao_robot_kit_getting_started/)）：

<p align="center">
  <a href="https://www.seeedstudio.com/XIAO-Robot-Kit-p-7054.html">
    <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/xiao-robot-kit.jpg" width="560" alt="Seeed Studio XIAO Robot Kit 套件" />
  </a>
</p>

- **主控核心**：XIAO ESP32-S3 Plus（双核 LX7 @ 240 MHz，8 MB PSRAM，16 MB Flash，Wi-Fi + BLE 5.0）
- **一体化底板**：双路 GC9112 电机驱动、4 路 PWM 舵机接口、板载 **LSM6DS3TR-C** 六轴 IMU、2S 7.4V 锂电充放管理与电源开关、Grove 扩展口（`I2C` / `UART` / `RGB`）
- **标配执行器**：2× N20 编码器减速电机、2× 飞特 FT1190M 金属齿轮舵机、轮子与万向滚珠
- **相关链接**：**[Seeed 官方商城](https://www.seeedstudio.com/XIAO-Robot-Kit-p-7054.html)** • **[官方 Wiki](https://wiki.seeedstudio.com/xiao_robot_kit_getting_started/)** • **[小车固件源码（`firmware/`）](./firmware/)**

## 项目简介

- **旧安卓手机**：负责 AI 对话规划、OLED 拟人表情脸、双摄视觉、实时语音与安全急停。
- **XIAO Robot Kit**：双轮差速底盘、编码器、IMU 与双舵机机械臂，通过 BLE 接收指令并回报状态。
- **广泛安卓兼容**：仅依赖标准 Android SDK 原生接口，兼容 Android 8.0+（API 26+）设备（已在 **华为 Nova 7 / HarmonyOS 4.2, Android 12 兼容层, API 31** 实机验证）。

## 实机截图

| 睡眠待机（EN） | 自我介绍与蓝眼思考（ZH） | 轻点摸头互动 | 设置与音色预设 | 十字遥控盘与动作 |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/main-en.png" width="180" alt="英文主界面" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/intro-zh.png" width="180" alt="中文自我介绍与思考表情" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/tap-to-pet.png" width="180" alt="摸头笑眼互动" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/settings.png" width="180" alt="双语设置与音色预设" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/remote-dpad.png" width="180" alt="方向遥控与动作网格" /> |

## 核心特性

- **LOOI / EMO 风格 OLED 表情**：双色呼吸光场、多层高光眼睛、漂浮上升 `z Z` 睡眠粒子、思考轨道光环、7 柱流体声波与 **轻点摸头开心笑眼**；语音通话模式 **100% 零文字**。
- **本地优先急停 & 诚实执行**：`STOP` 绕过云端与忙锁直发 `S|seq`；仅收到车端 `K|seq` 受理后才播报启程意图，严禁断连谎报完成。
- **实时语音（强制媒体外放）**：接入火山 Coding Plan `Seed ASR 2.0` + `Seed TTS 2.0`（锁定 `/api/v3/plan/`），统一使用 `MODE_NORMAL` + `USAGE_MEDIA` 彻底避免误入听筒通话模式；内置 **`儒雅管家` / `云舟沉稳` / `Ryan 英音` / `VV 女声`** 预设，支持自适应 VAD 打断与离线系统 TTS。
- **双速端侧视觉与空间理解**：内置离线 `FaceDetector` 眼神追随 + 自动转头追人；CameraX 实时画中画（点小窗切前/后摄）+ 3 帧环形缓冲 + `8×8` 亮度变化检测 + 仅叠加在上传帧顶部的绿色空间标尺；支持多视角 VLM 寻物、8 扇区地标记忆与主动搭话。
- **丝滑遥控与中英文双语**：方向盘与 3×3 动作网格支持最新指令无缝抢占（不整体变灰断触）；全量 `中文 / English` 切换；内置 **`Spark` / `火种`** 唤醒词门控（18 秒免重复窗口，急停穿透）及 **「把螺丝刀拿过来 / Bring me the screwdriver」** 演示编排。

## 快速开始

### 刷写小车固件（ESP32-S3）

- **最简单（免装环境）：** 用桌面版 Chrome / Edge 打开 **[浏览器一键刷固件页](https://ayproject.github.io/XIAO-Robot-Lab/)**，插上 USB-C 约 20 秒直接刷入完整固件（含 `bootloader` + `partition-table` + `xiao_motor_firmware.bin`）。
- **命令行方式：** 用 `esptool` 将预编译的 `xiao_motor_firmware.bin`（量产板型，SHA-256 `79D71536...965B157`）刷入 `0x10000` 应用分区：

```bash
esptool.py --chip esp32s3 --port COM11 --baud 460800 write_flash 0x10000 xiao_motor_firmware.bin
```

也可基于 [`firmware/`](./firmware/) 使用 **ESP-IDF `v6.0.2`**（`IDF_TARGET=esp32s3`、`STICKY_ROBOT_PROFILE=production`）自行构建，改动说明见 [`firmware/BASELINE.md`](./firmware/BASELINE.md)。

### 安装安卓 App

1. 可直接安装 Release 中的 `XIAO-Robot-Lab-v1.0.1.apk`，或用 **Android Studio** 打开仓库根目录编译：
   ```bash
   ./gradlew :app:assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   adb shell am start -n com.ayproject.xiaorobotphone/.MainActivity
   ```
2. 点击右上角 **连接**，授予蓝牙权限后扫描连接 `XIAO-Robot-Kit`。
3. 点击右上角设置图标配置 **系统语言**、**对话引擎**（支持一键切换 `OpenAI` / `Gemini` / `Groq` / `DeepSeek` 预设，或自填火山 Coding Plan 地址）、**语音音色**（`豆包 2.0` 或全球通用的 `离线语音 / 系统语音`）与本机 **API Key**（仅存本地 `SharedPreferences`，`allowBackup="false"`，不入库）。

> **费用提醒**：语音接口地址已锁定为 `openspeech.bytedance.com/api/v3/plan/...`（不使用 `ark.cn-beijing.volces.com/api/v3`），以保持在火山引擎 Coding Plan 套餐内。

## 后续规划

- [x] 补齐 Gradle Wrapper (`gradlew`) 与 GitHub Actions 自动构建 Debug APK
- [ ] 接入 **Sherpa-ONNX Zipformer KWS**（Apache-2.0），实现不点通话按钮的 24/7 离线零流量唤醒
- [ ] 桌面常插电散热与续航优化

## 开源协议

本项目基于 [Apache License 2.0](LICENSE) 开源。
