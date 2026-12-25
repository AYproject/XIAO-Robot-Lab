<div align="center">

<h1>XIAO Robot Lab</h1>

<p><strong>别急着回收旧手机，给它装一副身体。</strong></p>
<p>用闲置安卓手机作为 <strong>XIAO Robot Kit</strong> 的 OLED 表情大脑、眼睛、耳朵与声音——认识一下桌面宠物 <strong>Spark（火种）</strong>。</p>

<p>
  <a href="./README.md">English</a> •
  <a href="#实机演示">实机演示</a> •
  <a href="#核心特性">核心特性</a> •
  <a href="#实机截图">实机截图</a> •
  <a href="#快速开始">快速开始</a> •
  <a href="#后续规划">后续规划</a>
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

1. 用 **Android Studio** 打开仓库根目录（或使用 JDK 17 + Gradle 8.11 + Android SDK 35）：
   ```bash
   gradle :app:assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   adb shell am start -n com.ayproject.xiaorobotphone/.MainActivity
   ```
2. 点击右上角 **连接**，授予蓝牙权限后扫描连接 `XIAO-Robot-Kit`。
3. 点击右上角设置图标配置 **系统语言**、**对话引擎**（离线规则 / 云端 OpenAI 兼容模型，如 `deepseek-v4.1-flash-1214`）、**语音音色** 与本机 **API Key**（仅存本地 `SharedPreferences`，`allowBackup="false"`，不入库）。

> **费用提醒**：语音接口地址已锁定为 `openspeech.bytedance.com/api/v3/plan/...`（不使用 `ark.cn-beijing.volces.com/api/v3`），以保持在火山引擎 Coding Plan 套餐内。

## 后续规划

- [ ] 接入 **Sherpa-ONNX Zipformer KWS**（Apache-2.0），实现不点通话按钮的 24/7 离线零流量唤醒
- [ ] 补齐 Gradle Wrapper (`gradlew`) 与 GitHub Actions 自动构建 Release/Debug APK
- [ ] 桌面常插电散热与续航优化

## 开源协议

本项目基于 [Apache License 2.0](LICENSE) 开源。
