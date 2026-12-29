package com.ayproject.xiaorobotphone.agent

import com.ayproject.xiaorobotphone.robot.RobotCapabilities
import com.ayproject.xiaorobotphone.robot.RobotSkillStep
import com.ayproject.xiaorobotphone.robot.RobotTelemetry

enum class PlannerMode(val wire: String) { LOCAL("local"), LLM("llm") }

enum class VoiceMode(val wire: String) {
    VOLC("volc"),
    OPENAI("openai"),
    ELEVENLABS("elevenlabs"),
    LOCAL("local");

    companion object {
        fun fromWire(wire: String?): VoiceMode =
            entries.firstOrNull { it.wire == wire } ?: VOLC
    }
}

enum class AppLanguage(val wire: String, val displayName: String, val localeTag: String) {
    ZH("zh", "中文", "zh-CN"),
    EN("en", "English", "en-US"),
    JA("ja", "日本語", "ja-JP"),
    ES("es", "Español", "es-ES"),
    KO("ko", "한국어", "ko-KR"),
    DE("de", "Deutsch", "de-DE");

    val isChinese: Boolean get() = this == ZH

    companion object {
        fun fromWire(wire: String?): AppLanguage =
            entries.firstOrNull { it.wire == wire } ?: ZH
    }
}

enum class DeskMode { COMPANION, CLOCK, POMODORO }

enum class CameraFacing { FRONT, BACK }

data class ChatTurn(val role: String, val content: String)

data class RobotBodyState(
    val connected: Boolean,
    val busy: Boolean,
    val stopping: Boolean,
    val capabilities: RobotCapabilities,
    val telemetry: RobotTelemetry? = null,
    val lastOutcomeSummary: String? = null,
    val cameraReady: Boolean = false,
    val activeCameraFacing: CameraFacing = CameraFacing.FRONT,
    val imageAttached: Boolean = false,
    val imageCount: Int = 0,
    val imageFacing: CameraFacing = CameraFacing.FRONT,
    val imageCaptureFailed: Boolean = false,
    val liveSceneSummary: String? = null
)

data class LlmConfig(
    val mode: PlannerMode = PlannerMode.LOCAL,
    val baseUrl: String = "https://api.openai.com/v1",
    val model: String = "deepseek-v4.1-flash-1214",
    val apiKey: String = "",
    val timeoutMs: Int = 12000,
    val voiceMode: VoiceMode = VoiceMode.VOLC,
    val ttsSpeaker: String = "zh_male_ruyayichen_uranus_bigtts",
    val openaiVoiceApiKey: String = "",
    val openaiTtsVoice: String = "nova",
    val openaiSttModel: String = "whisper-1",
    val elevenLabsApiKey: String = "",
    val elevenLabsVoiceId: String = "21m00Tcm4TlvDq8ikWAM",
    val language: AppLanguage = AppLanguage.ZH,
    val wakeWordEnabled: Boolean = false,
    val standbyWakeEnabled: Boolean = false,
    val webSearchEnabled: Boolean = false,
    val driveSpeedGear: Int = 1 // 0 = slow, 1 = normal, 2 = fast
)

enum class DriveSpeedGear(val index: Int, val linearSpeed: Int, val turnSpeed: Int) {
    SLOW(0, 50, 46),
    NORMAL(1, 70, 64),
    FAST(2, 90, 82);

    companion object {
        fun fromIndex(index: Int): DriveSpeedGear =
            entries.firstOrNull { it.index == index } ?: NORMAL
    }
}

data class ExecutedStepSummary(
    val description: String,
    val completed: Boolean,
    val message: String,
    val measuredMm: Double? = null,
    val measuredDeg: Double? = null
)

data class PlanResult(
    val ok: Boolean,
    val source: String,
    val isStopIntent: Boolean = false,
    val mood: String? = null,
    val reply: String? = null,
    val steps: List<RobotSkillStep> = emptyList(),
    val rawText: String? = null,
    val error: String? = null
)
