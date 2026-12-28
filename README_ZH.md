<div align="center">

<h1>XIAO Robot Lab</h1>

<p><strong>别急着回收旧手机，给它装一副身体。</strong></p>
<p>用闲置安卓手机充当桌面机器人的 OLED 表情大脑、眼睛、耳朵与声音 —— 认识一下 <strong>Spark（火种）</strong>。</p>

<p>
  <a href="./README.md">English</a> •
  <a href="#架构设计">架构设计</a> •
  <a href="#核心亮点">核心亮点</a> •
  <a href="#任意底盘接入">BLE 协议</a> •
  <a href="#下载安装">下载安装</a> •
  <a href="#快速开始">快速开始</a> •
  <a href="https://ayproject.github.io/XIAO-Robot-Lab/">⚡ 浏览器刷机</a>
</p>

<p>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/actions/workflows/android-ci.yml"><img alt="Android CI" src="https://github.com/AYproject/XIAO-Robot-Lab/actions/workflows/android-ci.yml/badge.svg" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/latest"><img alt="Latest Release" src="https://img.shields.io/github/v/release/AYproject/XIAO-Robot-Lab?style=flat-square&color=39E8A0" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/stargazers"><img alt="GitHub Stars" src="https://img.shields.io/github/stars/AYproject/XIAO-Robot-Lab?style=flat-square&color=FFC54F" /></a>
  <a href="https://github.com/AYproject/XIAO-Robot-Lab/discussions"><img alt="Discussions" src="https://img.shields.io/badge/Discussions-交流区-57B8FF?style=flat-square" /></a>
  <img alt="Android" src="https://img.shields.io/badge/Android-8.0%2B-9C7CFF?style=flat-square" />
  <img alt="Languages" src="https://img.shields.io/badge/多语言-ZH%20%7C%20EN%20%7C%20JA%20%7C%20ES%20%7C%20KO%20%7C%20DE-56F6EC?style=flat-square" />
  <img alt="License" src="https://img.shields.io/badge/License-Apache%202.0-ABB5C9?style=flat-square" />
</p>

<br/>

<a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4">
  <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.gif" width="270" alt="Spark 实机演示预览" />
</a>

<p><sub>▶️ <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo-38s.mp4">38 秒精华版</a> &nbsp;•&nbsp; <a href="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4">完整 1 分 24 秒高清有声演示（720p MP4）</a></sub></p>

</div>

---

<details open>
<summary><strong>目录索引</strong></summary>

- [三种上手方式](#三种上手方式没有底盘也能玩) · [架构设计](#架构设计) · [核心亮点](#核心亮点)
- [任意底盘接入（BLE）](#任意底盘接入) · [实机截图](#实机截图) · [下载安装](#下载安装) · [快速开始](#快速开始)
- [参考硬件与 3D 外壳](#参考硬件可选) · [进阶文档与目录](#进阶文档与目录) · [后续规划](#后续规划) · [致谢与协议](#致谢与协议)

</details>

<p align="center">
  <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/concept-vertical-zh.png" width="740" alt="旧安卓手机（内置 LLM + 视觉 + 语音） + BLE 5.0 + XIAO ESP32-S3 Plus + 电机舵机 + 3D 打印件 = Spark 桌面具身机器人" />
</p>

## 三种上手方式（没有底盘也能玩）

| 模式 | 需要什么 | 60 秒能体验到什么 |
| :--- | :--- | :--- |
| **A · 纯手机独立模式** | 任意闲置 Android 8.0+ 手机 | 变身 **OLED 桌面宠物**：16 种情绪表情、语音对话、床头时钟与 25/5 番茄钟。 |
| **B · 任意自制底盘** | 任意 ESP32 / Arduino / nRF52 小车 | 实现一套 **20 字节 ASCII BLE 协议**（[规范](./docs/BRING_YOUR_OWN_BODY.md)），就能直接接入 Spark。 |
| **C · 参考套件** | 可选 **[XIAO Robot Kit](#参考硬件可选)** | 通过 **[浏览器一键刷机页](https://ayproject.github.io/XIAO-Robot-Lab/)** 20 秒刷入现成固件，免装编译环境。 |

---

## 架构设计

绝大多数旧手机本来就自带 OLED 屏、双摄、双麦、扬声器、BLE 和 Wi-Fi，算力远超单片机。我们没有把所有功能硬塞进一块 MCU，而是做了**脑体分离**：**手机**负责感知、表达和规划，**单片机**只管实时闭环、看门狗和安全刹停。

<p align="center">
  <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/architecture-zh.png" width="100%" alt="XIAO Robot Lab 脑体分离架构图：可选云端/本地AI、旧安卓手机大脑与 20 字节 BLE 小车底盘" />
</p>

---

## 核心亮点

### 真正“有生命感”的表情脸
Spark 用双色呼吸光场、漂浮 `z Z` 睡眠粒子、思考轨道光环、7 柱声波均衡器和摸头笑眼代替冰冷状态文字；语音通话态 **100% 零文字**。放桌上不用连车时，还能一键切到 **OLED 床头时钟** 或 **25/5 番茄钟**，并带昼夜环境色调。

### 全球通用语音，且不再自言自语
支持 **OpenAI**（`Whisper` + TTS）、**ElevenLabs**（`eleven_multilingual_v2`）、**豆包 `Seed 2.0`** 以及系统自带语音，全面覆盖 **6 国语言**（`中 / 英 / 日 / 西 / 韩 / 德`）。音频强制走媒体外放通道（`MODE_NORMAL` + `USAGE_MEDIA`），避免老手机误入听筒小音量；同时自带待机唤醒词，并预留离线 **Sherpa-ONNX KWS** 桥接（[配置指南](./docs/WAKE_WORD_KWS.md)）。

### 诚实执行 —— 绝不“嘴上完成了、轮子没动”
很多大模型机器人哪怕蓝牙早断了，也会笑眯眯地说“我跳完舞啦！”。Spark 改为**两阶段诚实播报**：只有等底盘物理确认 `K|seq` 受理后才开口，每次请求注入真实电量/臂角/IMU 状态；**`STOP` 急停绕过云端和忙锁**，直发高优先 `S|seq` 刹停。

### 分得清前后左右的眼睛
内置离线 `FaceDetector` 负责低延迟眼神追随和原地安全追人，CameraX 支持前/后摄画中画实时切换。向视觉模型上传图片前，仅在**发给模型的 JPEG 顶部**压制绿色空间方位标尺，彻底解决 VLM 搞混“画面左侧”和“小车左侧”的问题。

### 云端或本地模型随心换
设置内一键切换 **OpenAI / Gemini / Groq / DeepSeek / 火山 Coding Plan**，也可按 **[Ollama HTTPS 指南](./docs/OLLAMA_HTTPS.md)** 用 Tailscale Serve、Caddy 或 Cloudflare Tunnel 接入本地大模型。基础动作（挥手 / 跳舞 / 转圈 / 急停）无需联网也能离线响应。

<details>
<summary><strong>🛠️ 实测踩出来的 3 个真实工程坑（点开查看）</strong></summary>

<br/>

| 翻车现象 | 根本原因 | 解决方案 |
| :--- | :--- | :--- |
| **机器人说话时自己打断自己** | 老安卓系统（如 Nova 7）走媒体外放通道时，会绕过系统硬件回声消除（AEC）。 | 软件**回声门控** + `500 ms` 尾音消散保护 + `480 ms` 预缓冲打断 + 放宽至 `1100 ms / 1500 ms` 断句窗口。 |
| **没连车也说“完成”，且漏掉动作** | 在 BLE 受理前就提前乐观播报；对话历史里混入 `[已完成:跳舞]` 标签诱发模型模仿成纯文本。 | 等 `K|seq` 再开口；对话历史改**严格纯 JSON**；启用 `response_format` 并带回退 + 11 技能白名单校验。 |
| **双摄看图时方向总说反** | 竖屏前摄朝 `+Y`、后摄朝 `-Y`，左右镜像关系与用户视角相反。 | 先算 `8×8` 亮度变化，再在上传帧顶部压制绿色空间标尺（`FRONT(+Y)/L20\|0\|R20/HDG`），配合 8 扇区地标记忆。 |

</details>

---

## 任意底盘接入

无需绑定特定硬件 —— 任何 **ESP32 / ESP32-S3 / Arduino / nRF52** 小车，只要实现这套 **20 字节 ASCII BLE GATT** 协议，一晚上就能给 Spark 装上身体。

<p align="center">
  <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/byob-protocol-zh.png" width="100%" alt="Bring Your Own Body：20 字节 BLE 握手、能力协商、ACK 后播报与优先急停时序图" />
</p>

| 帧格式 | 方向 | 用途 |
| :--- | :--- | :--- |
| `RV1` → `V\|1` | 握手 | 必选协议校验（解锁预设动作、直驱与急停） |
| `RC` → `C\|2\|DM,TD,WV,AP,TM` | 协商 | 可选能力声明（距离移动、角度转向、挥手、自由摆臂、遥测） |
| `A\|seq\|id` | 指令 | 预设动作（`1` 挥手、`2` 握手、`3` 张臂、`4` 复位、`5` 打招呼、`6` 转圈、`7` 跳舞） |
| `M\|seq\|mm` / `T\|seq\|L\|R\|deg` | 指令 | 闭环位移 / 转向，每 `250 ms` 发 `P\|seq` 租约续期 |
| `G\|seq\|l\|r\|ms` | 指令 | 双臂目标姿态（`100..2500 ms`，客户端自动换算左臂镜像角 `180 - leftDeg`） |
| `Q` → `I\|state\|batMv\|l\|r\|imu` | 轮询 | 电量与传感遥测（运动与急停期自动暂停避让） |
| `S\|seq` → `F\|seq\|0` | 急停 | 绕过忙锁与序号检查的最高优先急停（台架实测约 `100 ms` 确认） |

👉 **[查看完整接入规范 `docs/BRING_YOUR_OWN_BODY.md`](./docs/BRING_YOUR_OWN_BODY.md)** *（含 UUID、错误码、看门狗安全规则与最小实现清单）*

---

## 实机截图

| 睡眠待机（EN） | 自我介绍与思考（ZH） | 轻点摸头互动 | 设置与音色预设 | 十字遥控与动作 |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/main-en.png" width="176" alt="英文主界面" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/intro-zh.png" width="176" alt="中文自我介绍与思考表情" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/tap-to-pet.png" width="176" alt="摸头笑眼互动" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/settings.png" width="176" alt="多语言设置与音色预设" /> | <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/remote-dpad.png" width="176" alt="方向遥控与动作网格" /> |

---

## 下载安装

前往 **[v1.1.1 Release](https://github.com/AYproject/XIAO-Robot-Lab/releases/tag/v1.1.1)** 直接下载现成产物，无需编译：

| 文件 | 说明 | 大小 |
| :--- | :--- | :---: |
| **[`XIAO-Robot-Lab-v1.1.1.apk`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.1.1/XIAO-Robot-Lab-v1.1.1.apk)** | 安卓端 APK（Android 8.0+，6 国语言，4 种语音引擎，时钟/番茄钟） | ~18 MB |
| **[`xiao_motor_firmware.bin`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.1.1/xiao_motor_firmware.bin)** | ESP32-S3 参考固件（`V1+M1+M2`，防堵转满扭矩 PID，量产板型） | 683 KB |
| **[`spark-demo.mp4`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo.mp4)** | 完整 1 分 24 秒高清有声演示视频（720×1280） | 13.0 MB |
| **[`spark-demo-38s.mp4`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/spark-demo-38s.mp4)** | 38 秒竖屏精华有声演示视频（720×1280） | 8.6 MB |

---

## 快速开始

1. **安装安卓端** —— 在任意 Android 8.0+ 手机安装 [`XIAO-Robot-Lab-v1.1.1.apk`](https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.1.1/XIAO-Robot-Lab-v1.1.1.apk)（不连小车也能直接当桌面宠物使用）。
2. **刷写参考固件（可选）** —— 用桌面版 Chrome / Edge 打开 **[浏览器一键刷机页](https://ayproject.github.io/XIAO-Robot-Lab/)**，插上 USB-C 约 20 秒完成烧录。
3. **配对与配置** —— 点击右上角 **连接** 扫描 BLE 设备；点设置图标选择语言、模型（API Key 仅保存在本机 `SharedPreferences`，`allowBackup="false"`）、语音引擎和待机唤醒词。

<details>
<summary><strong>命令行编译、esptool 烧录与模型预设表</strong></summary>

<br/>

**源码构建安卓 APK**（Android Studio 或 JDK 17 + Gradle 8.11）：
```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.ayproject.xiaorobotphone/.MainActivity
```

**命令行烧录固件**（应用分区 `0x10000`，SHA-256 `79D71536...965B157`）：
```bash
esptool.py --chip esp32s3 --port COM11 --baud 460800 write_flash 0x10000 xiao_motor_firmware.bin
```

**常用模型预设（设置页一键切换）：**

| 服务商 | Base URL | 推荐模型 |
| :--- | :--- | :--- |
| **OpenAI** | `https://api.openai.com/v1` | `gpt-4o-mini` |
| **Google Gemini** | `https://generativelanguage.googleapis.com/v1beta/openai` | `gemini-2.5-flash` |
| **Groq** | `https://api.groq.com/openai/v1` | `llama-3.3-70b-versatile` |
| **DeepSeek** | `https://api.deepseek.com/v1` | `deepseek-chat` |
| **本地 Ollama (HTTPS)** | `https://<host>/v1` | `qwen2.5:7b` / `llama3.2-vision` — **[部署指南](./docs/OLLAMA_HTTPS.md)** |
| **火山 Coding Plan** | *（套餐对应地址）* | `deepseek-v4.1-flash-1214` |
| **离线规则** | *（无需填写）* | 内置解析器（挥手 / 跳舞 / 转圈 / 移动 / 急停） |

> **费用提醒**：豆包语音接口已锁定为 `openspeech.bytedance.com/api/v3/plan/...`（不使用 `ark.cn-beijing.volces.com/api/v3`），以保持在火山引擎 Coding Plan 套餐内。

</details>

---

## 参考硬件（可选）

<table>
  <tr>
    <td width="300" align="center">
      <img src="https://github.com/AYproject/XIAO-Robot-Lab/releases/download/v1.0.0-demo/xiao-robot-kit.jpg" width="270" alt="Seeed Studio XIAO Robot Kit 参考底盘" />
    </td>
    <td>
      <p>本仓库固件与机构基于模块化 <strong>Seeed Studio XIAO Robot Kit</strong> 完成台架验证（任何实现上述 BLE 协议的自制底盘同样兼容）：</p>
      <ul>
        <li><strong>主控：</strong> XIAO ESP32-S3 Plus（双核 LX7 @ 240 MHz，8 MB PSRAM，16 MB Flash，BLE 5.0）</li>
        <li><strong>底板：</strong> 双路 GC9112 电机驱动、4 路 PWM 舵机口、板载 <strong>LSM6DS3TR-C</strong> 六轴 IMU、2S 锂电充放、Grove 扩展口</li>
        <li><strong>执行器：</strong> 2× N20 编码器减速电机、2× 飞特 FT1190M 金属齿轮舵机</li>
        <li><strong>3D 外壳：</strong> <a href="https://makerworld.com/en/models/3722585-xiao-robot-kit-3d-enclosure-reference-design">MakerWorld 参考 STL/CAD 模型</a>（Seeed Studio 发布，<code>CC BY-NC-SA 4.0</code>）</li>
        <li><strong>相关链接：</strong> <a href="./firmware/">固件源码</a> • <a href="https://ayproject.github.io/XIAO-Robot-Lab/">一键刷机页</a> • <a href="https://wiki.seeedstudio.com/xiao_robot_kit_getting_started/">官方 Wiki</a> • <a href="https://www.seeedstudio.com/XIAO-Robot-Kit-p-7054.html">硬件页面</a></li>
      </ul>
    </td>
  </tr>
</table>

*兼容性说明：仅依赖标准 Android SDK 接口，兼容 Android 8.0+ 设备（已在华为 Nova 7 / HarmonyOS 4.2 兼容层 API 31 实机验证）。*

---

## 进阶文档与目录

- **[自定义底盘接入指南 (`docs/BRING_YOUR_OWN_BODY.md`)](./docs/BRING_YOUR_OWN_BODY.md)** — 通过 20 字节 BLE 协议接入任意 ESP32 / Arduino / nRF52 小车
- **[3D 打印外壳参考设计（MakerWorld）](https://makerworld.com/en/models/3722585-xiao-robot-kit-3d-enclosure-reference-design)** — 免费 STL/CAD 手机支架与双臂外壳模型（`CC BY-NC-SA 4.0`）
- **[本地 Ollama HTTPS 接入指南 (`docs/OLLAMA_HTTPS.md`)](./docs/OLLAMA_HTTPS.md)** — Tailscale Serve / Caddy（Bearer 鉴权）/ Cloudflare Tunnel
- **[离线唤醒词 KWS 指南 (`docs/WAKE_WORD_KWS.md`)](./docs/WAKE_WORD_KWS.md)** — 按需接入 `Sherpa-ONNX Zipformer KWS`
- **[固件基线说明 (`firmware/BASELINE.md`)](./firmware/BASELINE.md)** — 上游来源与防堵转 PID 说明

## 后续规划

- [x] Gradle Wrapper (`gradlew`) 与 GitHub Actions 自动构建 Debug APK
- [x] **OpenAI**（`Whisper` + TTS）与 **ElevenLabs** 语音引擎
- [x] 6 国语言支持（`ZH` / `EN` / `JA` / `ES` / `KO` / `DE`）
- [x] 独立桌面宠物模式（OLED 床头时钟、25/5 番茄钟与昼夜色调）
- [x] 24/7 待机唤醒词引擎 + **Sherpa-ONNX Zipformer KWS** 反射桥接
- [x] 本地 Ollama HTTPS 部署文档与 **Bring Your Own Body** BLE 规范
- [ ] 桌面常插电散热与续航优化
- [ ] 社区自定义底盘示例（Arduino / nRF52 / 3D 打印小车）

## 致谢与协议

- 参考底盘：[Seeed Studio XIAO Robot Kit](https://wiki.seeedstudio.com/xiao_robot_kit_getting_started/) • 上游 BLE 协议基线：[XIAO-Robot-Kit-Sticky](https://github.com/AYproject/XIAO-Robot-Kit-Sticky)
- 感谢 [@flaviomartil](https://github.com/flaviomartil)（PR #6）完善 `docs/OLLAMA_HTTPS.md`

本项目基于 [Apache License 2.0](LICENSE) 开源。
