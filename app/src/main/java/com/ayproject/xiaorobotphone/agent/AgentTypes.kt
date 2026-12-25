package com.ayproject.xiaorobotphone.agent

import com.ayproject.xiaorobotphone.robot.RobotCapabilities
import com.ayproject.xiaorobotphone.robot.RobotSkillStep
import com.ayproject.xiaorobotphone.robot.RobotTelemetry

enum class PlannerMode(val wire: String) { LOCAL("local"), LLM("llm") }
enum class VoiceMode(val wire: String) { VOLC("volc"), LOCAL("local") }
enum class AppLanguage(val wire: String) { ZH("zh"), EN("en") }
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
    val language: AppLanguage = AppLanguage.ZH,
    val wakeWordEnabled: Boolean = false
)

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
