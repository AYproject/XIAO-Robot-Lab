package com.ayproject.xiaorobotphone.robot

object RobotProtocol {
    const val SERVICE_UUID = "a2f39c10-7e4b-4d21-8a61-0f3bc9d15001"
    const val VALUE_UUID = "a2f39c11-7e4b-4d21-8a61-0f3bc9d15001"

    const val HELLO_FRAME = "RV1"
    const val CAP_QUERY_FRAME = "RC"
    const val TELEMETRY_QUERY_FRAME = "Q"
    const val DRIVE_HEARTBEAT_MS = 120L
    const val MEASURED_HEARTBEAT_MS = 250L
    const val ARM_POSE_MIN_MS = 100
    const val ARM_POSE_MAX_MS = 2500

    const val ACTION_WAVE = 1
    const val ACTION_HANDSHAKE = 2
    const val ACTION_OPEN_ARMS = 3
    const val ACTION_HOME = 4
    const val ACTION_GREETING = 5
    const val ACTION_SPIN = 6
    const val ACTION_DANCE = 7

    fun nextSequence(current: Int): Int = (current % 65535) + 1
    fun buildDriveFrame(seq: Int, left: Int, right: Int): String = "D|$seq|$left|$right"
    fun buildActionFrame(seq: Int, actionId: Int): String = "A|$seq|$actionId"
    fun buildStopFrame(seq: Int): String = "S|$seq"
    fun buildPingFrame(seq: Int): String = "P|$seq"
    fun buildMoveMmFrame(seq: Int, distanceMm: Int): String = "M|$seq|$distanceMm"
    fun buildTurnDegFrame(seq: Int, direction: TurnDirection, angleDeg: Int): String {
        val code = if (direction == TurnDirection.LEFT) "L" else "R"
        return "T|$seq|$code|$angleDeg"
    }
    fun buildArmPoseFrame(seq: Int, leftServoDeg: Int, rightServoDeg: Int, durationMs: Int): String =
        "G|$seq|$leftServoDeg|$rightServoDeg|$durationMs"

    fun v1FallbackCapabilities(): RobotCapabilities = RobotCapabilities(
        version = 0,
        hasDistanceMove = false,
        hasTurnDeg = false,
        hasWave = true,
        hasArmPose = false,
        hasTelemetry = false,
        rawTokens = emptyList()
    )

    fun parseFrame(raw: String): ParsedFrame {
        val trimmed = raw.trim()
        val f = trimmed.split("|")
        if (f.size == 2 && f[0] == "V") return ParsedFrame.Version(f[1])
        if (f.size >= 3 && f[0] == "C") {
            val ver = f[1].toIntOrNull() ?: 0
            val tokens = if (f[2].isNotEmpty()) f[2].split(",") else emptyList()
            return ParsedFrame.Capabilities(
                RobotCapabilities(
                    version = ver,
                    hasDistanceMove = tokens.contains("DM"),
                    hasTurnDeg = tokens.contains("TD"),
                    hasWave = tokens.contains("WV"),
                    hasArmPose = tokens.contains("AP"),
                    hasTelemetry = tokens.contains("TM"),
                    rawTokens = tokens
                )
            )
        }
        if (f.size == 6 && f[0] == "I") {
            val s = f[1].toIntOrNull()
            val bat = f[2].toIntOrNull()
            val l = f[3].toIntOrNull()
            val r = f[4].toIntOrNull()
            val imu = f[5].toIntOrNull()
            if (s != null && bat != null && l != null && r != null && imu != null) {
                return ParsedFrame.Telemetry(RobotTelemetry(s, bat, l, r, imu == 1))
            }
        }
        if (f.size == 2 && f[0] == "K") {
            val seq = f[1].toIntOrNull()
            if (seq != null) return ParsedFrame.Ack(seq)
        }
        if ((f.size == 3 || f.size == 4) && f[0] == "F") {
            val seq = f[1].toIntOrNull()
            val code = f[2].toIntOrNull()
            if (seq != null && code != null) {
                val m = if (f.size == 4) f[3].toDoubleOrNull() else null
                return ParsedFrame.Finish(seq, code, m)
            }
        }
        if (f.size == 3 && f[0] == "E") {
            val seq = f[1].toIntOrNull()
            val code = f[2].toIntOrNull()
            if (seq != null && code != null) return ParsedFrame.Error(seq, code)
        }
        return ParsedFrame.Unknown(trimmed)
    }

    fun describeResultCode(code: Int): String = when (code) {
        0 -> "完成"
        1 -> "已取消"
        2 -> "超时"
        3 -> "执行失败"
        4 -> "忙或序号过期"
        5 -> "参数非法"
        else -> "未知($code)"
    }
}

enum class TurnDirection { LEFT, RIGHT }

data class RobotCapabilities(
    val version: Int,
    val hasDistanceMove: Boolean,
    val hasTurnDeg: Boolean,
    val hasWave: Boolean,
    val hasArmPose: Boolean,
    val hasTelemetry: Boolean,
    val rawTokens: List<String>
)

data class RobotTelemetry(
    val stateCode: Int,
    val batteryMv: Int,
    val leftArmServoDeg: Int,
    val rightArmServoDeg: Int,
    val imuReady: Boolean
)

sealed class ParsedFrame {
    data class Version(val version: String) : ParsedFrame()
    data class Capabilities(val capabilities: RobotCapabilities) : ParsedFrame()
    data class Telemetry(val telemetry: RobotTelemetry) : ParsedFrame()
    data class Ack(val seq: Int) : ParsedFrame()
    data class Finish(val seq: Int, val code: Int, val measurement: Double? = null) : ParsedFrame()
    data class Error(val seq: Int, val code: Int) : ParsedFrame()
    data class Unknown(val raw: String) : ParsedFrame()
}
