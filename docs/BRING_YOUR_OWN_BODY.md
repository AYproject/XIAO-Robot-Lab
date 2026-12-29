# Connect your own BLE robot to Spark

You can [try Spark on an Android 8.0+ phone](../README.md#start) without a chassis. To add a rover, implement the BLE GATT contract below on an ESP32, Arduino with BLE, nRF52 or another compatible board.

1. Start the GATT server on the robot. Tap **Connect** in Spark and grant the requested permissions.
2. Select your robot from the scan results. The app subscribes to notifications, then checks the handshake and capabilities.
3. Keep wheels raised and arms clear for the first check. Use only actions your firmware implements. Verify local STOP and disconnect handling before driving.

---

## 1. BLE Advertising & GATT Profile

| Item | Value |
| :--- | :--- |
| **Service UUID** | `a2f39c10-7e4b-4d21-8a61-0f3bc9d15001` |
| **Shared Characteristic UUID** | `a2f39c11-7e4b-4d21-8a61-0f3bc9d15001` *(Read, Write, Notify)* |
| **Device Name (optional)** | Prefix `XIAO-Robot-Kit` *(app matches either the name prefix or the advertised Service UUID)* |

After subscribing to notifications, the app sends plain ASCII frames with **no trailing newline** and max **20 bytes** per frame.

---

## 2. Handshake & Optional Capabilities

1. **Required V1 handshake**:
   - App sends: `RV1`
   - Chassis responds (Notify): `V|1`
2. **Optional capability query** *(sent right after `V|1`)*:
   - App sends: `RC`
   - Chassis responds: `C|2|DM,TD,WV,AP,TM` *(include only the tokens your chassis supports!)*

| Token | Meaning | Enables |
| :--- | :--- | :--- |
| `DM` | Measured distance move (mm) | `M\|seq\|mm` |
| `TD` | Measured rotation (degrees) | `T\|seq\|L\|deg` / `T\|seq\|R\|deg` |
| `WV` | Wave / preset animations | `A\|seq\|id` |
| `AP` | Dual-arm servo pose | `G\|seq\|l\|r\|ms` |
| `TM` | Telemetry polling | `Q` → `I\|state\|batMv\|l\|r\|imu` |

> If your board only replies `V|1` (and ignores `RC`), the app falls back cleanly to **V1 preset actions** (`A|seq|id`), direct wheel drive (`D|seq|l|r`), and emergency stop (`S|seq`).

---

## 3. Command & Response Frames

Sequence numbers (`seq`) cycle from `1..65535` (skipping `0`).

### App limits and firmware limits

The reference firmware accepts distances up to 2,000 mm and turns up to 360°. The [Android skill validator](../app/src/main/java/com/ayproject/xiaorobotphone/robot/SkillPlan.kt) limits plans to eight steps, moves to 50–1,000 mm per step and turns to 5–180° per step. Use the tighter limits when writing example plans.

**Capability validation (`v1.2.0+`).** When a V2 chassis explicitly omits `WV`, the app validator rejects preset actions such as wave and disables the preset buttons in the UI (V1-only responses still permit legacy presets). Earlier builds (`v1.1.1` and older) could still request presets when `WV` was omitted, so chassis firmware should also reject unsupported IDs with `E|seq|5`.

### Responses (Chassis → App via Notify)
- `K|seq` — command **accepted**. Wait for the terminal response to determine the outcome.
- `F|seq|code` *(or `F|seq|code|measurement`)* — **finished** (`0` ok, `1` cancelled, `2` timeout, `3` failed, `4` busy/stale seq, `5` invalid input)
- `E|seq|code` — **rejected** immediately (same codes as above)

### Commands (App → Chassis)
| Frame | Description | Lease / Heartbeat |
| :--- | :--- | :--- |
| `S\|seq` | **Priority emergency stop** — must bypass busy/sequence checks, halt motors immediately, return `F\|seq\|0` | Immediate |
| `D\|seq\|left\|right` | Direct wheel speed (`-90..90`) | Renewed every **`120 ms`** (recommended `~450 ms` watchdog) |
| `A\|seq\|id` | Preset action: `1` wave, `2` handshake, `3` open_arms, `4` home, `5` greeting, `6` spin, `7` dance | Wait for task end → `F\|seq\|0` |
| `M\|seq\|mm` | Signed distance move in mm (`-2000..2000`, optional `DM`) | App sends `P\|seq` every **`250 ms`** (recommended `~1200 ms` watchdog) |
| `T\|seq\|L\|deg` / `R` | In-place turn in degrees (`1..360`, optional `TD`) | App sends `P\|seq` every **`250 ms`** (recommended `~1200 ms` watchdog) |
| `G\|seq\|l\|r\|ms` | Arm servo target (`0..180°`, `100..2500 ms`, optional `AP`; client sends raw servo angle where left is inverted `180 - leftDeg`) | Wait for motion end → `F\|seq\|0` |
| `Q` | Telemetry poll (optional `TM`) → respond `I\|state\|batMv\|lDeg\|rDeg\|imuReady` (`imuReady`: `0`/`1`, unset servo: `-1`) | Paused while busy/stopping |

### Safety Rules Your Firmware Should Enforce
1. **Stop on BLE disconnect**: Zero all motor PWM immediately in your GAP disconnect callback.
2. **Stop on lease timeout**: If a `D` or `M`/`T` command stops receiving renewals/pings, brake to zero and send `F|seq|2`.
3. **Never block `S|seq`**: Handle `S|seq` outside your motion task loop so emergency stop always wins.

---

## 4. Minimal Implementation Checklist (Arduino / ESP-IDF / Zephyr)

```text
1. Start BLE GATT server advertising SERVICE_UUID (a2f39c10-7e4b-4d21-8a61-0f3bc9d15001)
2. Expose VALUE_UUID (a2f39c11-7e4b-4d21-8a61-0f3bc9d15001) with READ | WRITE | NOTIFY
3. On write:
   - "RV1"          -> notify("V|1")
   - "RC"           -> notify("C|2|WV")        // only if presets are supported
   - "S|<seq>"      -> stopMotors(); notify("F|<seq>|0")
   - "A|<seq>|<id>" -> reject unknown IDs before accepting
                       accept with K, start asynchronously and keep STOP available
                       send F with the actual result when the action ends
   - "D|<seq>|<l>|<r>" -> setSpeed(l, r); armDriveWatchdog(); notify("K|<seq>")
4. On lease expiry, stop motion and send F with timeout code 2.
5. On BLE disconnect, stop motion and clear the session.
```

### Reference Implementations & 3D Shell
- Full ESP32-S3 production firmware in this repo: [`firmware/`](../firmware/)
- Reference 3D enclosure (STL/CAD, mobile cradle & articulated arms): [XIAO Robot Kit 3D Enclosure Reference Design on MakerWorld](https://makerworld.com/en/models/3722585-xiao-robot-kit-3d-enclosure-reference-design) *(by Seeed Studio, `CC BY-NC-SA 4.0` — linked rather than redistributed to keep this repo purely Apache-2.0)*
- Protocol parser & client (Android/Kotlin): [`Protocol.kt`](../app/src/main/java/com/ayproject/xiaorobotphone/robot/Protocol.kt) and [`StickyRobotClient.kt`](../app/src/main/java/com/ayproject/xiaorobotphone/robot/StickyRobotClient.kt)
- Upstream chassis protocol repo: [XIAO-Robot-Kit-Sticky](https://github.com/AYproject/XIAO-Robot-Kit-Sticky) (Apache-2.0)

Built a custom body (Arduino, ESP32, nRF52, or 3D-printed tank)? Share a photo or link in **[GitHub Discussions](https://github.com/AYproject/XIAO-Robot-Lab/discussions)**!
