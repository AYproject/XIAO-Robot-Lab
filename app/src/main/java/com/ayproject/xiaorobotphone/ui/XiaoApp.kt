package com.ayproject.xiaorobotphone.ui

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import com.ayproject.xiaorobotphone.MainActivity
import com.ayproject.xiaorobotphone.agent.AppLanguage
import com.ayproject.xiaorobotphone.agent.CameraFacing
import com.ayproject.xiaorobotphone.agent.CameraSwitchCommand
import com.ayproject.xiaorobotphone.agent.ChatTurn
import com.ayproject.xiaorobotphone.agent.DeskMode
import com.ayproject.xiaorobotphone.agent.DriveSpeedGear
import com.ayproject.xiaorobotphone.agent.ElevenLabsVoiceClient
import com.ayproject.xiaorobotphone.agent.ExecutedStepSummary
import com.ayproject.xiaorobotphone.agent.FaceGazeUpdate
import com.ayproject.xiaorobotphone.agent.FollowVoiceCommand
import com.ayproject.xiaorobotphone.agent.LiveVoiceCallbacks
import com.ayproject.xiaorobotphone.agent.LlmConfig
import com.ayproject.xiaorobotphone.agent.LocalSttHelper
import com.ayproject.xiaorobotphone.agent.LocalTtsHelper
import com.ayproject.xiaorobotphone.agent.OfflineWakeWordEngine
import com.ayproject.xiaorobotphone.agent.OpenAiVoiceClient
import com.ayproject.xiaorobotphone.agent.PlanResult
import com.ayproject.xiaorobotphone.agent.PlannerMode
import com.ayproject.xiaorobotphone.agent.ProactiveDecision
import com.ayproject.xiaorobotphone.agent.ProactiveEngine
import com.ayproject.xiaorobotphone.agent.ProactiveEventKind
import com.ayproject.xiaorobotphone.agent.ProactiveInput
import com.ayproject.xiaorobotphone.agent.RobotBodyState
import com.ayproject.xiaorobotphone.agent.SpatialMemory
import com.ayproject.xiaorobotphone.agent.TtsResult
import com.ayproject.xiaorobotphone.agent.UiStrings
import com.ayproject.xiaorobotphone.agent.VisionIntent
import com.ayproject.xiaorobotphone.agent.VisionService
import com.ayproject.xiaorobotphone.agent.VisualFollowController
import com.ayproject.xiaorobotphone.agent.VoiceMode
import com.ayproject.xiaorobotphone.agent.VolcVoiceClient
import com.ayproject.xiaorobotphone.agent.stringsFor
import com.ayproject.xiaorobotphone.agent.askVisionJson
import com.ayproject.xiaorobotphone.agent.buildSearchSystemPrompt
import com.ayproject.xiaorobotphone.agent.deliverScrewdriverReply
import com.ayproject.xiaorobotphone.agent.detectCameraSwitchCommand
import com.ayproject.xiaorobotphone.agent.detectFollowCommand
import com.ayproject.xiaorobotphone.agent.detectLandmarkRecallQuery
import com.ayproject.xiaorobotphone.agent.detectSearchTarget
import com.ayproject.xiaorobotphone.agent.detectVisionIntent
import com.ayproject.xiaorobotphone.agent.estimateFaceDistanceCm
import com.ayproject.xiaorobotphone.agent.extractActionHintFallback
import com.ayproject.xiaorobotphone.agent.fineCenterAngleForPosition
import com.ayproject.xiaorobotphone.agent.formatFriendlyFailure
import com.ayproject.xiaorobotphone.agent.identityReply
import com.ayproject.xiaorobotphone.agent.isConfirmedSearchHit
import com.ayproject.xiaorobotphone.agent.isDeliverScrewdriverCommand
import com.ayproject.xiaorobotphone.agent.isIdentityQuestion
import com.ayproject.xiaorobotphone.agent.isLocalStopPhrase
import com.ayproject.xiaorobotphone.agent.isReturnToOriginCommand
import com.ayproject.xiaorobotphone.agent.loadLlmConfig
import com.ayproject.xiaorobotphone.agent.matchWakeWord
import com.ayproject.xiaorobotphone.agent.needsTemporalFrames
import com.ayproject.xiaorobotphone.agent.parseLocalCommand
import com.ayproject.xiaorobotphone.agent.parseSearchVerdictJson
import com.ayproject.xiaorobotphone.agent.planWithOpenAiGateway
import com.ayproject.xiaorobotphone.agent.saveLlmConfig
import com.ayproject.xiaorobotphone.agent.sectorName
import com.ayproject.xiaorobotphone.agent.summarizeExecution
import com.ayproject.xiaorobotphone.robot.ActionState
import com.ayproject.xiaorobotphone.robot.PlanExecutionReport
import com.ayproject.xiaorobotphone.robot.RobotCapabilities
import com.ayproject.xiaorobotphone.robot.RobotClientCallbacks
import com.ayproject.xiaorobotphone.robot.RobotProtocol
import com.ayproject.xiaorobotphone.robot.RobotSkillStep
import com.ayproject.xiaorobotphone.robot.RobotTelemetry
import com.ayproject.xiaorobotphone.robot.StepProgress
import com.ayproject.xiaorobotphone.robot.StickyRobotClient
import com.ayproject.xiaorobotphone.robot.TurnDirection
import com.ayproject.xiaorobotphone.robot.describeStep
import com.ayproject.xiaorobotphone.theme.RobotMood
import com.ayproject.xiaorobotphone.theme.XiaoColors
import com.ayproject.xiaorobotphone.theme.ambientTintForHour
import com.ayproject.xiaorobotphone.theme.eyeColorFor
import com.ayproject.xiaorobotphone.theme.secondaryAuraFor
import java.time.LocalTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.random.Random

data class BleDeviceItem(val device: BluetoothDevice, val name: String, val address: String)
data class PlanRowItem(val label: String, val detail: String, val state: String)
data class QuickPrompt(val labelZh: String, val labelEn: String, val cmdZh: String, val cmdEn: String, val icon: ImageVector, val tint: Color)
data class VoicePreset(val labelZh: String, val labelEn: String, val id: String)
data class ProviderPreset(val label: String, val baseUrl: String, val model: String)

private val LLM_PROVIDER_PRESETS = listOf(
    ProviderPreset("OpenAI", "https://api.openai.com/v1", "gpt-4o-mini"),
    ProviderPreset("Gemini", "https://generativelanguage.googleapis.com/v1beta/openai", "gemini-2.5-flash"),
    ProviderPreset("Groq", "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile"),
    ProviderPreset("DeepSeek", "https://api.deepseek.com/v1", "deepseek-chat")
)

private val QUICK_PROMPTS = listOf(
    QuickPrompt("你是谁", "Who are you", "你是谁", "Who are you?", Icons.Rounded.SmartToy, XiaoColors.EyeCyan),
    QuickPrompt("递螺丝刀", "Screwdriver", "把螺丝刀拿过来", "Bring me the screwdriver", Icons.Rounded.Build, XiaoColors.EyeOops),
    QuickPrompt("追着我", "Follow me", "跟着我", "Follow me", Icons.Rounded.MyLocation, XiaoColors.AccentLive),
    QuickPrompt("找水杯", "Find cup", "帮我找一下水杯", "Find my cup", Icons.Rounded.Search, XiaoColors.EyeAmber),
    QuickPrompt("看看我", "Look at me", "看看我", "Look at me", Icons.Rounded.Face, XiaoColors.AccentCloud),
    QuickPrompt("跳个舞", "Dance", "跳个舞", "Dance", Icons.Rounded.MusicNote, XiaoColors.EyePink),
    QuickPrompt("打招呼", "Greet", "打招呼", "Greet me", Icons.Rounded.WavingHand, XiaoColors.EyeMint),
    QuickPrompt("转个圈", "Spin", "转个圈", "Spin around", Icons.Rounded.Refresh, XiaoColors.AccentViolet),
    QuickPrompt("握个手", "Handshake", "握个手", "Handshake", Icons.Rounded.Handshake, XiaoColors.EyeCyan),
    QuickPrompt("组合演示", "Demo", "向前走30厘米，然后左转90度，最后挥挥手", "Move forward 30cm, turn left 90 degrees, then wave", Icons.Rounded.Route, XiaoColors.EyeOops)
)

private val VOICE_PRESETS = listOf(
    VoicePreset("儒雅管家", "Butler", "zh_male_ruyayichen_uranus_bigtts"),
    VoicePreset("云舟沉稳", "Yunzhou", "zh_male_m191_uranus_bigtts"),
    VoicePreset("Ryan 英音", "Ryan EN", "en_male_ryan_uranus_bigtts"),
    VoicePreset("VV 女声", "VV", "zh_female_vv_uranus_bigtts")
)

private val OPENAI_TTS_VOICES = listOf("nova", "alloy", "echo", "onyx", "shimmer")

private fun quickPromptLabel(chip: QuickPrompt, s: UiStrings): String = when (chip.cmdEn) {
    "Who are you?" -> s.chipWho
    "Bring me the screwdriver" -> s.chipScrewdriver
    "Follow me" -> s.chipFollow
    "Find my cup" -> s.chipFindCup
    "Look at me" -> s.chipLook
    "Dance" -> s.chipDance
    "Greet me" -> s.chipGreet
    "Spin around" -> s.chipSpin
    "Handshake" -> s.chipHandshake
    else -> s.chipDemo
}

private fun isMostlyEnglish(text: String): Boolean {
    val letters = text.count { it in 'a'..'z' || it in 'A'..'Z' }
    val cjk = text.count { it.code in 0x4E00..0x9FFF }
    return letters >= 3 && cjk == 0
}

class XiaoController(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val requestPermissions: (List<String>, (Boolean) -> Unit) -> Unit
) {
    private val tag = "XiaoRobotBench"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())

    val devices = mutableStateListOf<BleDeviceItem>()
    val trace = mutableStateListOf<String>()
    val planRows = mutableStateListOf<PlanRowItem>()

    var appLanguage by mutableStateOf(AppLanguage.ZH)
    val isEn: Boolean get() = appLanguage != AppLanguage.ZH
    val strings: UiStrings get() = stringsFor(appLanguage)
    var deskMode by mutableStateOf(DeskMode.COMPANION)

    var status by mutableStateOf("轻触右上角连接小车")
    var replyText by mutableStateOf("")
    var ready by mutableStateOf(false)
    var scanning by mutableStateOf(false)
    var connecting by mutableStateOf(false)
    var busy by mutableStateOf(false)
    var stopping by mutableStateOf(false)
    var lifted by mutableStateOf(false)
    var btDisabled by mutableStateOf(false)
    var caps by mutableStateOf(RobotProtocol.v1FallbackCapabilities())
    var batteryMv by mutableIntStateOf(0)

    /** Currently active remote button key (keeps all other buttons crisp & responsive!) */
    var activeRemoteTag by mutableStateOf<String?>(null)

    var commandText by mutableStateOf("")
    var planning by mutableStateOf(false)
    var listening by mutableStateOf(false)
    var voiceSpeaking by mutableStateOf(false)
    var voicePreparing by mutableStateOf(false)
    var gentleError by mutableStateOf(false)
    var emergencyLatched by mutableStateOf(false)
    var hasError by mutableStateOf(false)
    var celebrating by mutableStateOf(false)
    var previewReady by mutableStateOf(false)
    var activeWave by mutableStateOf(false)
    var activeDance by mutableStateOf(false)
    var llmMood by mutableStateOf<String?>(null)

    var showDeviceSheet by mutableStateOf(false)
    var showConsoleSheet by mutableStateOf(false)
    var consoleTab by mutableIntStateOf(0)

    var plannerMode by mutableStateOf(PlannerMode.LOCAL)
    var voiceMode by mutableStateOf(VoiceMode.VOLC)
    var ttsSpeaker by mutableStateOf(LlmConfig().ttsSpeaker)
    var openaiVoiceApiKey by mutableStateOf("")
    var openaiTtsVoice by mutableStateOf(LlmConfig().openaiTtsVoice)
    var openaiSttModel by mutableStateOf(LlmConfig().openaiSttModel)
    var elevenLabsApiKey by mutableStateOf("")
    var elevenLabsVoiceId by mutableStateOf(LlmConfig().elevenLabsVoiceId)
    var llmBaseUrl by mutableStateOf(LlmConfig().baseUrl)
    var llmModel by mutableStateOf(LlmConfig().model)
    var llmApiKey by mutableStateOf("")

    var eyeTrackingEnabled by mutableStateOf(false)
    var autoFollowEnabled by mutableStateOf(false)
    var proactiveEnabled by mutableStateOf(true)
    var wakeWordEnabled by mutableStateOf(false)
    var standbyWakeEnabled by mutableStateOf(false)
    var webSearchEnabled by mutableStateOf(false)
    var driveSpeedGear by mutableStateOf(DriveSpeedGear.NORMAL)
    var wakeAwakeUntilMs by mutableStateOf(0L)
    var wakeBackendLabel by mutableStateOf("SpeechRecognizer")
    var searchingTarget by mutableStateOf("")
    var videoPreviewOn by mutableStateOf(false)
    var cameraFacing by mutableStateOf(CameraFacing.FRONT)
    var faceDetected by mutableStateOf(false)
    var faceGazeX by mutableStateOf(0.0)
    var faceGazeY by mutableStateOf(0.0)

    private val volcVoice = VolcVoiceClient(context)
    private val openAiVoice = OpenAiVoiceClient(context)
    private val elevenLabsVoice = ElevenLabsVoiceClient(context)
    private val localStt = LocalSttHelper(context)
    private val localTts = LocalTtsHelper(context)
    private val wakeEngine = OfflineWakeWordEngine(context)
    val visionService = VisionService(context)
    private val spatialMemory = SpatialMemory()
    private val proactive = ProactiveEngine()
    private val followCtrl = VisualFollowController()

    private val robotClient: StickyRobotClient
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private var scanCallback: ScanCallback? = null
    private var scanTimeoutRunnable: Runnable? = null
    private var moodTimeoutRunnable: Runnable? = null
    private var proactiveRunnable: Runnable? = null

    private var visible = false
    private var awaitingPermissionDialog = false
    private var planEpoch = 0
    private var remoteEpoch = 0
    private var lastVoiceStopAt = 0L
    private var lastUserInteractionAtMs = System.currentTimeMillis()
    private var lastFaceWidthRatio = 0.0
    private var lastFaceUpdateAtMs = 0L
    private var followTurnInFlight = false
    private var lastBodyOutcome = ""
    private val chatHistory = mutableListOf<ChatTurn>()
    private val stepSummaries = mutableListOf<ExecutedStepSummary>()

    private fun t(zh: String, en: String): String = if (isEn) en else zh

    private fun askPermissions(perms: List<String>, onResult: (Boolean) -> Unit) {
        awaitingPermissionDialog = true
        requestPermissions(perms) { ok ->
            awaitingPermissionDialog = false
            onResult(ok)
        }
    }

    init {
        robotClient = StickyRobotClient(context, object : RobotClientCallbacks {
            override fun onStatus(status: String) {
                this@XiaoController.status = status
                if (status.startsWith("正在连接")) connecting = true
                if (status.contains("失败") || status.contains("超时") || status.contains("未确认")) hasError = true
            }

            override fun onLog(line: String) {
                appendLog(line, alsoLogcat = false)
            }

            override fun onReady(ready: Boolean, capabilities: RobotCapabilities, reason: String?) {
                val wasReady = this@XiaoController.ready
                this@XiaoController.ready = ready
                caps = capabilities
                connecting = false
                if (ready) {
                    hasError = false
                    btDisabled = false
                    emergencyLatched = false
                    showDeviceSheet = false
                    spatialMemory.resetOrigin()
                    proactive.reset(System.currentTimeMillis())
                    lastBodyOutcome = t("小车已连接就绪", "Robot connected and ready")
                } else {
                    batteryMv = 0
                    lifted = false
                    activeRemoteTag = null
                    planEpoch++
                    remoteEpoch++
                    planning = false
                    searchingTarget = ""
                    autoFollowEnabled = false
                    followCtrl.reset()
                    if (wasReady && reason != null && !reason.startsWith("重连前") && !reason.startsWith("已离开前台")) {
                        lastBodyOutcome = t("BLE 已断开：$reason", "BLE disconnected: $reason")
                        appendLog("! BLE disconnected")
                        if (listening) {
                            replyText = t("哎呀，小车断连了（$reason）", "Lost connection to my body.")
                            speakReply(replyText)
                        }
                    }
                }
            }

            override fun onBusy(busy: Boolean, stopping: Boolean) {
                this@XiaoController.busy = busy
                this@XiaoController.stopping = stopping
                if (!busy) {
                    activeWave = false
                    activeDance = false
                }
            }

            override fun onTelemetry(telemetry: RobotTelemetry) {
                batteryMv = telemetry.batteryMv
            }

            override fun onStepProgress(progress: StepProgress) {
                val o = progress.outcome
                val detail = when {
                    o.measuredMm != null -> "${o.measuredMm} mm"
                    o.measuredDeg != null -> "${o.measuredDeg}°"
                    else -> o.message
                }
                val ok = o.state == ActionState.COMPLETED
                val row = PlanRowItem("${progress.index + 1}. ${progress.description}", detail, if (ok) "ok" else "fail")
                if (progress.index < planRows.size) planRows[progress.index] = row else planRows.add(row)
                stepSummaries.add(ExecutedStepSummary(progress.description, ok, o.message, o.measuredMm, o.measuredDeg))
                if (ok) {
                    when {
                        progress.description.contains("左转") || progress.description.contains("Turn left") ->
                            spatialMemory.recordTurn(TurnDirection.LEFT, abs(o.measuredDeg ?: 0.0))
                        progress.description.contains("右转") || progress.description.contains("Turn right") ->
                            spatialMemory.recordTurn(TurnDirection.RIGHT, abs(o.measuredDeg ?: 0.0))
                        (progress.description.contains("前进") || progress.description.contains("Forward")) && o.measuredMm != null ->
                            spatialMemory.recordMove(o.measuredMm)
                        (progress.description.contains("后退") || progress.description.contains("Back")) && o.measuredMm != null ->
                            spatialMemory.recordMove(o.measuredMm)
                    }
                }
            }
        })
        visionService.setHeadingProvider { spatialMemory.relHeadingDeg }
        visionService.setSceneDiffListener { score, _ ->
            mainHandler.post { if (visible && proactiveEnabled) evaluateProactive(score) }
        }
    }

    private fun appendLog(line: String, alsoLogcat: Boolean = true) {
        if (alsoLogcat) Log.i(tag, line)
        trace.add(0, line)
        while (trace.size > 30) trace.removeAt(trace.lastIndex)
    }

    fun clearLogs() = trace.clear()

    fun refreshBluetoothState() {
        btDisabled = try {
            bluetoothManager.adapter?.isEnabled != true
        } catch (_: Exception) {
            false
        }
    }

    fun openBluetoothSettings() {
        try {
            context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {}
        }
    }

    fun loadSavedConfig() {
        val cfg = loadLlmConfig(context)
        plannerMode = cfg.mode
        voiceMode = cfg.voiceMode
        ttsSpeaker = cfg.ttsSpeaker
        openaiVoiceApiKey = cfg.openaiVoiceApiKey
        openaiTtsVoice = cfg.openaiTtsVoice
        openaiSttModel = cfg.openaiSttModel
        elevenLabsApiKey = cfg.elevenLabsApiKey
        elevenLabsVoiceId = cfg.elevenLabsVoiceId
        llmBaseUrl = cfg.baseUrl
        llmModel = cfg.model
        llmApiKey = cfg.apiKey
        appLanguage = cfg.language
        wakeWordEnabled = cfg.wakeWordEnabled
        standbyWakeEnabled = cfg.standbyWakeEnabled
        webSearchEnabled = cfg.webSearchEnabled
        driveSpeedGear = DriveSpeedGear.fromIndex(cfg.driveSpeedGear)
        wakeBackendLabel = wakeEngine.activeBackend().label
        if (!ready) {
            status = strings.connectHint
        }
    }

    fun currentLlmConfig() = LlmConfig(
        mode = plannerMode,
        baseUrl = llmBaseUrl,
        model = llmModel,
        apiKey = llmApiKey,
        timeoutMs = 12000,
        voiceMode = voiceMode,
        ttsSpeaker = ttsSpeaker,
        openaiVoiceApiKey = openaiVoiceApiKey,
        openaiTtsVoice = openaiTtsVoice,
        openaiSttModel = openaiSttModel,
        elevenLabsApiKey = elevenLabsApiKey,
        elevenLabsVoiceId = elevenLabsVoiceId,
        language = appLanguage,
        wakeWordEnabled = wakeWordEnabled,
        standbyWakeEnabled = standbyWakeEnabled,
        webSearchEnabled = webSearchEnabled,
        driveSpeedGear = driveSpeedGear.index
    )

    fun persistConfig(silent: Boolean = false) {
        saveLlmConfig(context, currentLlmConfig())
        hasError = false
        if (!silent) {
            status = if (plannerMode == PlannerMode.LLM) {
                t("已启用云端模型：$llmModel", "Cloud LLM active: $llmModel")
            } else {
                t("已切换为离线本地规则", "Offline local rules active")
            }
        }
        appendLog("mode=${plannerMode.wire} voice=${voiceMode.wire} lang=${appLanguage.wire}")
    }

    fun selectLanguage(lang: AppLanguage) {
        appLanguage = lang
        persistConfig(silent = true)
        status = if (ready) strings.online else strings.connectHint
        if (standbyWakeEnabled && !listening && visible) {
            wakeEngine.stop()
            startStandbyWakeIfNeeded()
        }
    }

    private fun resolvedOpenAiVoiceKey(): String =
        openaiVoiceApiKey.trim().ifEmpty {
            if (llmBaseUrl.contains("openai.com", ignoreCase = true)) llmApiKey.trim() else ""
        }

    fun setStandbyWake(enabled: Boolean) {
        standbyWakeEnabled = enabled
        persistConfig(silent = true)
        if (!enabled) {
            wakeEngine.stop()
            return
        }
        askPermissions(listOf(Manifest.permission.RECORD_AUDIO)) { ok ->
            if (!ok) {
                standbyWakeEnabled = false
                persistConfig(silent = true)
                status = strings.micPermReq
                return@askPermissions
            }
            wakeBackendLabel = wakeEngine.activeBackend().label
            if (!listening && visible) startStandbyWakeIfNeeded()
        }
    }

    private fun startStandbyWakeIfNeeded() {
        if (!standbyWakeEnabled || listening || !visible) return
        val ok = wakeEngine.start(appLanguage) { keyword, remainder, backend ->
            mainHandler.post {
                if (!visible || listening) return@post
                wakeBackendLabel = backend.label
                appendLog("* standby wake(${backend.label}) len=${keyword.length}")
                deskMode = DeskMode.COMPANION
                flashMood(false, "curious", 2600L)
                if (remainder.isNotEmpty()) {
                    planCommand(executeAfterPlan = true, inputOverride = remainder)
                } else {
                    replyText = strings.wakeAck
                    speakReply(strings.wakeAck)
                }
            }
        }
        wakeBackendLabel = wakeEngine.activeBackend().label
        if (ok) appendLog("standby wake active (${wakeBackendLabel})")
    }

    private fun stopStandbyWake() {
        if (wakeEngine.isRunning()) wakeEngine.stop()
    }

    fun selectVoicePreset(speakerId: String) {
        ttsSpeaker = speakerId
        persistConfig(silent = true)
        status = t("已切换音色：$speakerId", "Voice set: $speakerId")
    }

    fun selectMode(mode: PlannerMode) {
        plannerMode = mode
        persistConfig(silent = false)
    }

    fun selectVoiceMode(mode: VoiceMode) {
        if (listening) {
            stopActiveVoiceSession()
        }
        voiceMode = mode
        persistConfig(silent = true)
        status = when (mode) {
            VoiceMode.VOLC -> t("已启用豆包实时语音 2.0（媒体外放）", "Seed Voice 2.0 active (Media speaker)")
            VoiceMode.OPENAI -> "OpenAI Whisper + TTS active"
            VoiceMode.ELEVENLABS -> "ElevenLabs TTS + SpeechRecognizer active"
            VoiceMode.LOCAL -> t("已切换为离线系统语音", "Offline system TTS active")
        }
    }

    private fun stopActiveVoiceSession() {
        listening = false
        voiceSpeaking = false
        voicePreparing = false
        gentleError = false
        videoPreviewOn = false
        visionService.attachPreview(lifecycleOwner, null, cameraFacing)
        volcVoice.stopLiveSession()
        openAiVoice.stopLiveSession()
        elevenLabsVoice.stopSpeaking()
        localStt.stop()
    }

    fun onForeground() {
        visible = true
        refreshBluetoothState()
        startProactiveLoop()
        startStandbyWakeIfNeeded()
    }

    fun onBackground() {
        if (awaitingPermissionDialog) return
        visible = false
        stopProactiveLoop()
        stopStandbyWake()
        planEpoch++
        remoteEpoch++
        activeRemoteTag = null
        robotClient.stopContinuousDrive()
        planning = false
        searchingTarget = ""
        autoFollowEnabled = false
        followCtrl.reset()
        stopScan()
        if (listening) {
            stopActiveVoiceSession()
        } else {
            volcVoice.stopSpeaking()
            openAiVoice.stopSpeaking()
            elevenLabsVoice.stopSpeaking()
        }
        if (eyeTrackingEnabled) {
            faceDetected = false
            visionService.stopFaceTracking()
        }
        localTts.stop()
        robotClient.disconnect(t("已离开前台，连接已安全关闭", "App backgrounded; disconnected safely"))
    }

    fun shutdown() {
        stopProactiveLoop()
        stopStandbyWake()
        wakeEngine.shutdown()
        stopScan()
        visionService.shutdown()
        volcVoice.shutdown()
        openAiVoice.shutdown()
        elevenLabsVoice.shutdown()
        localTts.shutdown()
        robotClient.disconnect(t("页面已退出", "Closed"))
        scope.cancel()
    }

    private fun startProactiveLoop() {
        stopProactiveLoop()
        val r = object : Runnable {
            override fun run() {
                if (visible) {
                    evaluateProactive(0.0)
                    mainHandler.postDelayed(this, 4000)
                }
            }
        }
        proactiveRunnable = r
        mainHandler.postDelayed(r, 4000)
    }

    private fun stopProactiveLoop() {
        proactiveRunnable?.let { mainHandler.removeCallbacks(it) }
        proactiveRunnable = null
    }

    fun resetProactive() = proactive.reset(System.currentTimeMillis())

    fun onFacePetted() {
        lastUserInteractionAtMs = System.currentTimeMillis()
        if (!listening && !busy && !stopping) flashMood(false, "excited", 1600L)
    }

    private fun flashMood(isPreview: Boolean = false, customMood: String? = null, durationMs: Long = 3600L) {
        moodTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        previewReady = isPreview
        celebrating = !isPreview && customMood == null
        llmMood = customMood
        val r = Runnable {
            celebrating = false
            previewReady = false
            llmMood = null
        }
        moodTimeoutRunnable = r
        mainHandler.postDelayed(r, durationMs)
    }

    fun currentMood(): RobotMood {
        if (emergencyLatched || stopping) return RobotMood.STOPPED
        if (activeDance) return RobotMood.DANCING
        if (activeWave) return RobotMood.WAVING
        if (voiceSpeaking) return RobotMood.SPEAKING
        if (planning || voicePreparing) return RobotMood.THINKING
        if (searchingTarget.isNotEmpty()) return RobotMood.CURIOUS
        if (busy) return RobotMood.MOVING
        if (gentleError) return RobotMood.OOPS
        if (listening) {
            if (wakeWordEnabled && System.currentTimeMillis() > wakeAwakeUntilMs) return RobotMood.OFFLINE
            return RobotMood.LISTENING
        }
        when (llmMood) {
            "excited" -> return RobotMood.EXCITED
            "shy" -> return RobotMood.SHY
            "curious", "surprised" -> return RobotMood.CURIOUS
            "happy", "proud", "playful" -> return RobotMood.DONE
            "sorry" -> return RobotMood.ERROR
        }
        if (hasError) return RobotMood.ERROR
        if (previewReady) return RobotMood.READY_PLAN
        if (celebrating) return RobotMood.DONE
        if (!ready) return RobotMood.OFFLINE
        return RobotMood.IDLE
    }

    fun canUseDpad(): Boolean = ready && caps.hasDistanceMove && caps.hasTurnDeg
    fun canHoldDrive(): Boolean = ready
    fun canUsePresets(): Boolean = ready && caps.hasWave

    fun setDriveGear(gear: DriveSpeedGear) {
        driveSpeedGear = gear
        persistConfig(silent = true)
    }

    fun startHoldDrive(left: Int, right: Int, tag: String) {
        if (!ready) return
        remoteEpoch++
        planEpoch++
        activeRemoteTag = tag
        activeWave = false
        activeDance = false
        lastUserInteractionAtMs = System.currentTimeMillis()
        robotClient.startContinuousDrive(left, right)
    }

    fun stopHoldDrive() {
        activeRemoteTag = null
        robotClient.stopContinuousDrive()
    }
    fun isStopUrgent(): Boolean = ready && (busy || planning)

    private fun appendChatTurn(userText: String, mood: String?, reply: String, steps: List<RobotSkillStep>) {
        if (plannerMode != PlannerMode.LLM) return
        val stepsArr = JSONArray()
        for (s in steps) {
            val o = JSONObject()
            when (s) {
                is RobotSkillStep.MoveForward -> o.put("skill", "move_forward").put("distanceMm", s.distanceMm)
                is RobotSkillStep.MoveBackward -> o.put("skill", "move_backward").put("distanceMm", s.distanceMm)
                is RobotSkillStep.Rotate -> o.put("skill", "rotate").put("direction", s.direction.name).put("angleDeg", s.angleDeg)
                is RobotSkillStep.ArmPose -> o.put("skill", "arm_pose").put("leftDeg", s.leftDeg).put("rightDeg", s.rightDeg).put("durationMs", s.durationMs)
                is RobotSkillStep.Preset -> o.put("skill", s.name)
            }
            stepsArr.put(o)
        }
        val assistantJson = JSONObject()
            .put("mood", mood ?: "calm")
            .put("reply", reply)
            .put("steps", stepsArr)
            .toString()
        chatHistory.add(ChatTurn("user", userText))
        chatHistory.add(ChatTurn("assistant", assistantJson))
        while (chatHistory.size > 8) chatHistory.removeAt(0)
    }

    private fun buildLiveSceneSummary(): String {
        val facing = visionService.getActiveFacing()
        val fresh = eyeTrackingEnabled && faceDetected && lastFaceUpdateAtMs > 0L &&
            (System.currentTimeMillis() - lastFaceUpdateAtMs <= 3000L)
        val widthRatio = if (fresh && lastFaceWidthRatio > 0.0) lastFaceWidthRatio else null
        return spatialMemory.formatForPrompt(facing, fresh, faceGazeX, widthRatio, System.currentTimeMillis())
    }

    private fun buildBodyState() = RobotBodyState(
        connected = robotClient.isReady(),
        busy = robotClient.isBusy(),
        stopping = robotClient.isStopping(),
        capabilities = robotClient.getCapabilities(),
        telemetry = robotClient.getTelemetry(),
        lastOutcomeSummary = lastBodyOutcome.ifEmpty { null },
        cameraReady = visionService.isCameraOpen(),
        activeCameraFacing = cameraFacing,
        liveSceneSummary = buildLiveSceneSummary()
    )

    fun speakReplyPublic(text: String) = speakReply(text)

    private fun speakReply(text: String, forceEn: Boolean? = null) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val speakLang = if (forceEn == true && appLanguage == AppLanguage.ZH) AppLanguage.EN else appLanguage
        when (voiceMode) {
            VoiceMode.VOLC -> {
                if (llmApiKey.trim().isNotEmpty()) {
                    voicePreparing = true
                    scope.launch {
                        val res = volcVoice.speak(trimmed, llmApiKey, ttsSpeaker)
                        if (!voiceSpeaking) voicePreparing = false
                        if (res == TtsResult.ERROR && !emergencyLatched) {
                            appendLog("! Volc TTS error (offline fallback suppressed)")
                        }
                    }
                } else {
                    voicePreparing = false
                    localTts.speak(trimmed, speakLang)
                }
            }
            VoiceMode.OPENAI -> {
                val key = resolvedOpenAiVoiceKey()
                if (key.isNotEmpty()) {
                    voicePreparing = true
                    scope.launch {
                        val res = openAiVoice.speak(trimmed, key, openaiTtsVoice)
                        if (!voiceSpeaking) voicePreparing = false
                        if (res == TtsResult.ERROR && !emergencyLatched) {
                            appendLog("! OpenAI TTS error")
                        }
                    }
                } else {
                    voicePreparing = false
                    localTts.speak(trimmed, speakLang)
                }
            }
            VoiceMode.ELEVENLABS -> {
                if (elevenLabsApiKey.trim().isNotEmpty()) {
                    voicePreparing = true
                    scope.launch {
                        val res = elevenLabsVoice.speak(trimmed, elevenLabsApiKey, elevenLabsVoiceId)
                        if (!voiceSpeaking) voicePreparing = false
                        if (res == TtsResult.ERROR && !emergencyLatched) {
                            appendLog("! ElevenLabs TTS error")
                        }
                    }
                } else {
                    voicePreparing = false
                    localTts.speak(trimmed, speakLang)
                }
            }
            VoiceMode.LOCAL -> {
                voicePreparing = false
                localTts.speak(trimmed, speakLang)
            }
        }
    }

    private fun evaluateProactive(sceneDiffScore: Double) {
        if (!visible || !proactiveEnabled || emergencyLatched) return
        val distCm = if (faceDetected && lastFaceWidthRatio > 0.0) estimateFaceDistanceCm(lastFaceWidthRatio) else null
        val decision = proactive.evaluate(
            ProactiveInput(
                enabled = proactiveEnabled,
                connected = robotClient.isReady(),
                busy = robotClient.isBusy(),
                stopping = robotClient.isStopping(),
                planning = planning,
                searching = searchingTarget.isNotEmpty(),
                speaking = voiceSpeaking || voicePreparing,
                faceTrackingOn = eyeTrackingEnabled,
                faceDetected = faceDetected,
                faceDistanceCm = distCm,
                sceneDiffScore = sceneDiffScore,
                batteryMv = batteryMv,
                lastUserInteractionAtMs = lastUserInteractionAtMs,
                nowMs = System.currentTimeMillis()
            )
        )
        if (decision.kind != ProactiveEventKind.NONE) scope.launch { runProactiveEvent(decision) }
    }

    private suspend fun runProactiveEvent(decision: ProactiveDecision) {
        appendLog("proactive(${decision.kind.name.lowercase()})")
        when (decision.kind) {
            ProactiveEventKind.LOW_BATTERY -> {
                val msg = t("电量偏低，记得帮我充电。", "Battery running low. Please charge me soon.")
                replyText = msg; status = t("电量偏低", "Low battery")
                flashMood(false, "sorry"); speakReply(msg)
            }
            ProactiveEventKind.USER_RETURNED -> {
                val msg = t("欢迎回来，随时待命。", "Welcome back. At your service.")
                replyText = msg; flashMood(false, "excited"); speakReply(msg)
                if (robotClient.isReady() && !robotClient.isBusy()) {
                    activeWave = true
                    robotClient.executeStep(RobotSkillStep.Preset("wave"))
                    activeWave = false
                }
            }
            ProactiveEventKind.USER_APPROACHED -> {
                val msg = t("哇，你靠得很近呀。", "Oh, you're quite close.")
                replyText = msg; flashMood(false, "shy"); speakReply(msg)
            }
            ProactiveEventKind.SCENE_CHANGED -> {
                if (plannerMode != PlannerMode.LLM || llmApiKey.trim().isEmpty() || !videoPreviewOn) return
                val frames = visionService.getRecentFrames(cameraFacing, 1, 3500L)
                if (frames.isEmpty()) return
                val sys = if (isEn) {
                    "You are XIAO Robot. Your camera scene just changed. Output {\"skip\":false,\"comment\":\"short natural English remark <=10 words\"} if interesting, else {\"skip\":true,\"comment\":\"\"}. Strict JSON only."
                } else {
                    "你是桌面宠物 XIAO Robot。刚刚你的镜头画面明显变化了。如果看到有意思的新变化，输出 {\"skip\":false,\"comment\":\"14字以内自然沉稳的中文主动搭话\"}；如果只是光线晃动/普通噪声，输出 {\"skip\":true,\"comment\":\"\"}。只输出严格JSON。"
                }
                val raw = askVisionJson(currentLlmConfig(), sys, t("看看眼前发生了什么变化？", "What changed in view?"), frames[0], "proactive_scene") ?: return
                if (emergencyLatched || planning || voiceSpeaking) return
                try {
                    val obj = JSONObject(raw.substring(raw.indexOf('{'), raw.lastIndexOf('}') + 1))
                    val skip = obj.optBoolean("skip", true)
                    val comment = obj.optString("comment", "").trim()
                    if (!skip && comment.isNotEmpty() && comment.length <= 48) {
                        replyText = comment; flashMood(false, "curious"); speakReply(comment)
                    }
                } catch (_: Exception) {}
            }
            ProactiveEventKind.IDLE_CURIOUS -> {
                if (!robotClient.isReady() || robotClient.isBusy()) return
                flashMood(false, "curious")
                if (Random.nextBoolean() && robotClient.getCapabilities().hasArmPose) {
                    robotClient.executeStep(RobotSkillStep.ArmPose(45, 110, 420))
                    if (robotClient.isReady() && !robotClient.isBusy()) {
                        robotClient.executeStep(RobotSkillStep.ArmPose(10, 10, 420))
                    }
                } else if (robotClient.getCapabilities().hasTurnDeg) {
                    val dir = if (Random.nextBoolean()) TurnDirection.LEFT else TurnDirection.RIGHT
                    val o1 = robotClient.executeStep(RobotSkillStep.Rotate(dir, 15))
                    if (o1.state == ActionState.COMPLETED) {
                        spatialMemory.recordTurn(dir, abs(o1.measuredDeg ?: 15.0))
                        val opp = if (dir == TurnDirection.LEFT) TurnDirection.RIGHT else TurnDirection.LEFT
                        val o2 = robotClient.executeStep(RobotSkillStep.Rotate(opp, 15))
                        if (o2.state == ActionState.COMPLETED) spatialMemory.recordTurn(opp, abs(o2.measuredDeg ?: 15.0))
                    }
                }
            }
            ProactiveEventKind.NONE -> Unit
        }
    }

    private fun handleFaceGaze(gaze: FaceGazeUpdate) {
        mainHandler.post {
            faceDetected = gaze.detected
            faceGazeX = gaze.normX
            faceGazeY = gaze.normY
            lastFaceUpdateAtMs = System.currentTimeMillis()
            lastFaceWidthRatio = if (gaze.detected) gaze.faceWidthRatio ?: 0.0 else 0.0
            if (gaze.detected && visionService.getActiveFacing() == CameraFacing.FRONT) {
                spatialMemory.recordUserObservation(gaze.normX, gaze.faceWidthRatio)
            }
            evaluateProactive(0.0)
            if (!autoFollowEnabled || followTurnInFlight || visionService.getActiveFacing() != CameraFacing.FRONT) return@post
            val cmd = followCtrl.evaluate(
                enabled = autoFollowEnabled,
                connected = robotClient.isReady(),
                busy = robotClient.isBusy(),
                stopping = robotClient.isStopping(),
                planning = planning,
                searching = searchingTarget.isNotEmpty(),
                faceDetected = gaze.detected,
                normX = gaze.normX,
                nowMs = System.currentTimeMillis()
            )
            if (cmd != null) scope.launch { runFollowTurn(cmd.direction, cmd.angleDeg) }
        }
    }

    private suspend fun runFollowTurn(direction: TurnDirection, angleDeg: Int) {
        if (!robotClient.isReady() || robotClient.isBusy() || followTurnInFlight) return
        followTurnInFlight = true
        followCtrl.markTurnSent(System.currentTimeMillis())
        appendLog("follow turn: ${direction.name} $angleDeg°")
        try {
            val outcome = robotClient.executeStep(RobotSkillStep.Rotate(direction, angleDeg))
            if (outcome.state == ActionState.COMPLETED) {
                followCtrl.recordTurnSuccess()
                spatialMemory.recordTurn(direction, abs(outcome.measuredDeg ?: angleDeg.toDouble()))
            } else if (outcome.state != ActionState.CANCELLED) {
                appendLog("! follow turn failed: ${outcome.state}")
                if (followCtrl.recordTurnFailure() && autoFollowEnabled) {
                    autoFollowEnabled = false
                    gentleError = true
                    status = t("追人暂停：刚刚没转到位", "Follow paused: turn incomplete")
                    replyText = t("刚刚没转到位，先稳一下。", "Turn didn't finish; pausing follow.")
                    speakReply(replyText)
                    mainHandler.postDelayed({ gentleError = false }, 3000)
                }
            }
        } finally {
            followTurnInFlight = false
        }
    }

    fun setEyeTracking(enabled: Boolean) {
        if (!enabled) {
            eyeTrackingEnabled = false
            autoFollowEnabled = false
            followCtrl.reset()
            faceDetected = false
            visionService.stopFaceTracking()
            return
        }
        askPermissions(listOf(Manifest.permission.CAMERA)) { granted ->
            if (!granted) {
                eyeTrackingEnabled = false
                status = t("需要相机权限", "Camera permission required")
                return@askPermissions
            }
            eyeTrackingEnabled = true
            visionService.startFaceTracking(lifecycleOwner) { gaze -> handleFaceGaze(gaze) }
        }
    }

    fun setAutoFollow(enabled: Boolean) {
        if (!enabled) {
            autoFollowEnabled = false
            followCtrl.reset()
            appendLog("autoFollow -> off")
            return
        }
        if (!eyeTrackingEnabled) {
            askPermissions(listOf(Manifest.permission.CAMERA)) { granted ->
                if (!granted) {
                    autoFollowEnabled = false
                    status = t("需要相机权限才能追人", "Camera permission required for follow")
                    return@askPermissions
                }
                eyeTrackingEnabled = true
                visionService.startFaceTracking(lifecycleOwner) { gaze -> handleFaceGaze(gaze) }
                followCtrl.reset()
                autoFollowEnabled = true
                appendLog("autoFollow -> on")
            }
            return
        }
        followCtrl.reset()
        autoFollowEnabled = true
        appendLog("autoFollow -> on")
    }

    fun flipCamera() {
        val next = if (cameraFacing == CameraFacing.FRONT) CameraFacing.BACK else CameraFacing.FRONT
        cameraFacing = next
        visionService.switchFacing(lifecycleOwner, next)
        appendLog("camera flipped -> ${next.name.lowercase()}")
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        askPermissions(MainActivity.requiredBlePermissions()) { granted ->
            if (!granted) {
                btDisabled = false
                status = t("需要蓝牙权限", "Bluetooth permission required")
                hasError = true
                return@askPermissions
            }
            val adapter = bluetoothManager.adapter
            if (adapter == null || !adapter.isEnabled) {
                btDisabled = true
                status = t("请先打开手机蓝牙", "Please enable Bluetooth")
                hasError = true
                return@askPermissions
            }
            btDisabled = false
            val scanner = adapter.bluetoothLeScanner
            if (scanner == null) {
                status = t("BLE 扫描器不可用", "BLE scanner unavailable")
                hasError = true
                return@askPermissions
            }
            stopScan()
            devices.clear()
            scanning = true
            hasError = false
            status = t("正在搜索附近小车…", "Scanning for robots…")

            val cb = object : ScanCallback() {
                override fun onScanResult(callbackType: Int, result: ScanResult) {
                    val d = result.device ?: return
                    val name = d.name ?: result.scanRecord?.deviceName ?: ""
                    val hasUuid = result.scanRecord?.serviceUuids?.any {
                        it.uuid.toString().equals(RobotProtocol.SERVICE_UUID, ignoreCase = true)
                    } == true
                    if ((name.startsWith("XIAO-Robot-Kit") || hasUuid) &&
                        devices.none { it.address == d.address }
                    ) {
                        devices.add(BleDeviceItem(d, name.ifEmpty { "XIAO-Robot-Kit" }, d.address))
                    }
                }

                override fun onScanFailed(errorCode: Int) {
                    mainHandler.post {
                        stopScan()
                        status = t("扫描失败 ($errorCode)", "Scan failed ($errorCode)")
                        hasError = true
                    }
                }
            }
            scanCallback = cb
            val settings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()
            try {
                scanner.startScan(null, settings, cb)
                appendLog("* BLE scan started")
            } catch (e: Exception) {
                stopScan()
                status = t("扫描启动失败", "Failed to start scan")
                hasError = true
                appendLog("scan err: ${e.javaClass.simpleName}")
                return@askPermissions
            }
            val timeout = Runnable {
                stopScan()
                status = if (devices.isNotEmpty()) {
                    t("请选择要连接的小车", "Select your robot")
                } else {
                    t("附近未找到 XIAO 小车", "No XIAO robot found")
                }
            }
            scanTimeoutRunnable = timeout
            mainHandler.postDelayed(timeout, 9000)
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        scanTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        scanTimeoutRunnable = null
        val cb = scanCallback
        scanCallback = null
        if (cb != null) {
            try { bluetoothManager.adapter?.bluetoothLeScanner?.stopScan(cb) } catch (_: Exception) {}
        }
        scanning = false
    }

    fun connect(item: BleDeviceItem) {
        stopScan()
        planRows.clear()
        replyText = ""
        hasError = false
        emergencyLatched = false
        connecting = true
        robotClient.connect(item.device, item.name)
    }

    fun disconnectRobot() = robotClient.disconnect(t("已主动断开 BLE", "BLE disconnected"))
    fun runDriveTest() { scope.launch { robotClient.driveTest() } }

    internal fun stopRobotOnly(source: StopSource) {
        val now = System.currentTimeMillis()
        if (now - lastVoiceStopAt < 900L) return
        lastVoiceStopAt = now
        planEpoch++
        remoteEpoch++
        activeRemoteTag = null
        robotClient.cancelPendingDrive()
        planning = false
        searchingTarget = ""
        autoFollowEnabled = false
        followCtrl.reset()
        celebrating = false
        previewReady = false
        activeWave = false
        activeDance = false
        llmMood = null
        hasError = false
        emergencyLatched = true
        replyText = t("好的，已停下待命。", "Stopped. Standing by.")
        moodTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        val r = Runnable { if (!stopping) emergencyLatched = false }
        moodTimeoutRunnable = r
        mainHandler.postDelayed(r, 1800)
        volcVoice.stopSpeaking()
        openAiVoice.stopSpeaking()
        elevenLabsVoice.stopSpeaking()
        localTts.stop()
        appendLog("! STOP source=$source")
        if (ready) robotClient.stop() else status = t("已停止当前任务", "Task stopped")
    }

    fun localStop() {
        planEpoch++
        remoteEpoch++
        activeRemoteTag = null
        robotClient.cancelPendingDrive()
        planning = false
        searchingTarget = ""
        autoFollowEnabled = false
        followCtrl.reset()
        celebrating = false
        previewReady = false
        activeWave = false
        activeDance = false
        llmMood = null
        hasError = false
        emergencyLatched = true
        replyText = strings.stoppedReply
        moodTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        val r = Runnable { if (!stopping) emergencyLatched = false }
        moodTimeoutRunnable = r
        mainHandler.postDelayed(r, 2200)
        if (listening) {
            stopActiveVoiceSession()
            startStandbyWakeIfNeeded()
        } else {
            volcVoice.stopSpeaking()
            openAiVoice.stopSpeaking()
            elevenLabsVoice.stopSpeaking()
        }
        if (ready) robotClient.stop() else status = t("已取消当前任务", "Task cancelled")
        if (voiceMode == VoiceMode.LOCAL) localTts.speak(strings.stopShort, appLanguage)
    }

    fun toggleVoice() {
        if (listening) {
            stopActiveVoiceSession()
            status = strings.callEnded
            startStandbyWakeIfNeeded()
            return
        }
        askPermissions(listOf(Manifest.permission.RECORD_AUDIO)) { micOk ->
            if (!micOk) {
                status = strings.micPermReq
                hasError = true
                return@askPermissions
            }
            // Yield mic cleanly from standby wake-word engine before opening live call
            stopStandbyWake()

            if (voiceMode == VoiceMode.LOCAL || voiceMode == VoiceMode.ELEVENLABS) {
                if (voiceMode == VoiceMode.ELEVENLABS && elevenLabsApiKey.trim().isEmpty()) {
                    status = "Enter ElevenLabs API Key in Settings"
                    consoleTab = 0
                    showConsoleSheet = true
                    startStandbyWakeIfNeeded()
                    return@askPermissions
                }
                if (voiceMode == VoiceMode.ELEVENLABS) {
                    elevenLabsVoice.configure(elevenLabsApiKey, elevenLabsVoiceId) { sp ->
                        voiceSpeaking = sp
                        if (sp) voicePreparing = false
                        if (listening) status = if (sp) "" else strings.listeningStatus
                    }
                }
                hasError = false
                emergencyLatched = false
                replyText = ""
                planRows.clear()
                cameraFacing = CameraFacing.FRONT
                wakeAwakeUntilMs = if (wakeWordEnabled) 0L else Long.MAX_VALUE
                val ok = localStt.start(appLanguage, object : LiveVoiceCallbacks {
                    override fun onPartialText(text: String) {
                        if (voiceMode == VoiceMode.ELEVENLABS && elevenLabsVoice.isInEchoGuard()) return
                        val activeNow = robotClient.isBusy() || planning || voiceSpeaking
                        if (isLocalStopPhrase(text) && activeNow) stopRobotOnly(StopSource.SYSTEM)
                    }
                    override fun onUtteranceReady(text: String) {
                        if (voiceMode == VoiceMode.ELEVENLABS && elevenLabsVoice.isInEchoGuard()) return
                        appendLog(SpeechInput.SYSTEM.diagnostic(text.length))
                        if (isLocalStopPhrase(text)) {
                            voicePreparing = false
                            stopRobotOnly(StopSource.SYSTEM)
                            return
                        }
                        voicePreparing = true
                        gentleError = false
                        planCommand(executeAfterPlan = true, inputOverride = text)
                    }
                    override fun onBargeIn() {}
                    override fun onSpeakingChange(speaking: Boolean) { voiceSpeaking = speaking }
                    override fun onStatus(text: String) { status = text }
                    override fun onError(message: String) {
                        appendLog("SysSTT error")
                        status = message
                        hasError = true
                        listening = false
                        startStandbyWakeIfNeeded()
                    }
                })
                if (ok) {
                    listening = true
                    status = if (voiceMode == VoiceMode.ELEVENLABS) "ElevenLabs · ${strings.listeningStatus}" else strings.listeningStatus
                    askPermissions(listOf(Manifest.permission.CAMERA)) { camOk ->
                        if (camOk && listening) videoPreviewOn = true
                    }
                } else {
                    status = t("本机无系统语音识别服务，请打字或切换云端语音", "No system speech recognizer on this device — type or pick a cloud voice")
                    hasError = true
                    startStandbyWakeIfNeeded()
                }
                return@askPermissions
            }

            if (voiceMode == VoiceMode.OPENAI) {
                val key = resolvedOpenAiVoiceKey()
                if (key.isEmpty()) {
                    status = "Enter OpenAI API Key in Settings"
                    consoleTab = 0
                    showConsoleSheet = true
                    startStandbyWakeIfNeeded()
                    return@askPermissions
                }
                hasError = false
                emergencyLatched = false
                replyText = ""
                planRows.clear()
                listening = true
                voiceSpeaking = false
                cameraFacing = CameraFacing.FRONT
                wakeAwakeUntilMs = if (wakeWordEnabled) 0L else Long.MAX_VALUE
                status = strings.connectingVoice
                askPermissions(listOf(Manifest.permission.CAMERA)) { camOk ->
                    if (camOk && listening) videoPreviewOn = true
                }
                val ok = openAiVoice.startLiveSession(key, openaiTtsVoice, openaiSttModel, appLanguage, object : LiveVoiceCallbacks {
                    override fun onPartialText(text: String) {}
                    override fun onUtteranceReady(text: String) {
                        appendLog(SpeechInput.WHISPER.diagnostic(text.length))
                        if (isLocalStopPhrase(text)) {
                            voicePreparing = false
                            stopRobotOnly(StopSource.WHISPER)
                            return
                        }
                        voicePreparing = true
                        gentleError = false
                        planCommand(executeAfterPlan = true, inputOverride = text)
                    }
                    override fun onBargeIn() {}
                    override fun onSpeakingChange(speaking: Boolean) {
                        voiceSpeaking = speaking
                        if (speaking) voicePreparing = false
                        if (listening) status = if (speaking) "" else strings.listeningStatus
                    }
                    override fun onStatus(text: String) { status = text }
                    override fun onError(message: String) {
                        appendLog("OpenAIVoice error")
                        status = message
                        hasError = true
                    }
                })
                if (!ok) {
                    listening = false
                    startStandbyWakeIfNeeded()
                }
                return@askPermissions
            }

            if (llmApiKey.trim().isEmpty()) {
                status = t("请先在设置中填写 API Key（或切到系统语音）", "Enter an API Key in Settings (or switch to System TTS)")
                consoleTab = 0
                showConsoleSheet = true
                startStandbyWakeIfNeeded()
                return@askPermissions
            }
            hasError = false
            emergencyLatched = false
            replyText = ""
            planRows.clear()
            listening = true
            voiceSpeaking = false
            cameraFacing = CameraFacing.FRONT
            wakeAwakeUntilMs = if (wakeWordEnabled) 0L else Long.MAX_VALUE
            status = strings.connectingVoice

            askPermissions(listOf(Manifest.permission.CAMERA)) { camOk ->
                if (camOk && listening) videoPreviewOn = true
            }

            val ok = volcVoice.startLiveSession(llmApiKey, ttsSpeaker, object : LiveVoiceCallbacks {
                override fun onPartialText(text: String) {
                    val activeNow = robotClient.isBusy() || planning || voiceSpeaking
                    if (isLocalStopPhrase(text) && activeNow) stopRobotOnly(StopSource.VOLC)
                }

                override fun onUtteranceReady(text: String) {
                    appendLog(SpeechInput.VOLC.diagnostic(text.length))
                    if (isLocalStopPhrase(text)) {
                        voicePreparing = false
                        stopRobotOnly(StopSource.VOLC)
                        return
                    }
                    val now = System.currentTimeMillis()
                    var effectiveText = text
                    if (wakeWordEnabled) {
                        val hit = matchWakeWord(text)
                        val isAwake = now <= wakeAwakeUntilMs
                        if (hit.matched) {
                            wakeAwakeUntilMs = now + 18_000L
                            appendLog("* wake word hit! remLen=${hit.remainder.length}")
                            if (hit.remainder.isEmpty()) {
                                voicePreparing = false
                                flashMood(false, "curious", 2600L)
                                speakReply(t("我在。", "Yes, I'm here."))
                                return
                            }
                            effectiveText = hit.remainder
                        } else if (!isAwake) {
                            voicePreparing = false
                            appendLog(". standby (waiting for Spark)")
                            return
                        } else {
                            wakeAwakeUntilMs = now + 18_000L
                        }
                    }
                    voicePreparing = true
                    gentleError = false
                    planCommand(executeAfterPlan = true, inputOverride = effectiveText)
                }

                override fun onBargeIn() {
                    planEpoch++
                    planning = false
                    voiceSpeaking = false
                    voicePreparing = false
                    gentleError = false
                    replyText = ""
                    status = t("我在听", "Listening")
                    appendLog("! VAD barge-in")
                }

                override fun onSpeakingChange(speaking: Boolean) {
                    voiceSpeaking = speaking
                    if (speaking) voicePreparing = false
                    if (listening) status = if (speaking) "" else t("我在听", "Listening")
                }

                override fun onStatus(text: String) { status = text }

                override fun onError(message: String) {
                    appendLog("VolcVoice error")
                    status = message
                    hasError = true
                }
            })
            if (!ok) listening = false
        }
    }

    private suspend fun waitForRobotIdle(timeoutMs: Long): Boolean {
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeoutMs) {
            if (!robotClient.isBusy() && !robotClient.isStopping()) return true
            delay(45)
        }
        return !robotClient.isBusy() && !robotClient.isStopping()
    }

    /**
     * Smooth fluid remote-control dispatch (ZERO button grey-out!):
     * If the user taps another direction or preset while the robot is busy,
     * smoothly preempts the current motion and immediately executes the latest command.
     */
    fun runDirectStep(step: RobotSkillStep, tag: String = describeStep(step, isEn)) {
        if (!ready) return
        remoteEpoch++
        planEpoch++
        val myRemoteEpoch = remoteEpoch
        activeRemoteTag = tag
        lastUserInteractionAtMs = System.currentTimeMillis()
        scope.launch {
            if (robotClient.isBusy() || robotClient.isStopping()) {
                robotClient.stop()
                if (!waitForRobotIdle(2000)) return@launch
                if (myRemoteEpoch != remoteEpoch) return@launch
            }
            val desc = describeStep(step, isEn)
            planRows.clear()
            planRows.add(PlanRowItem("1. $desc", t("执行中", "Running"), "pending"))
            replyText = ""
            stepSummaries.clear()
            activeWave = step is RobotSkillStep.Preset && step.name in setOf("wave", "greeting", "handshake")
            activeDance = step is RobotSkillStep.Preset && step.name in setOf("dance", "spin")
            val report = robotClient.runPlan(listOf(step))
            if (myRemoteEpoch != remoteEpoch) return@launch
            activeWave = false
            activeDance = false
            activeRemoteTag = null
            if (report.ok) {
                lastBodyOutcome = t("手动执行($desc)已完成", "Manual ($desc) completed")
                flashMood(false)
            } else if (!report.cancelled) {
                lastBodyOutcome = t("手动执行($desc)未完成：${report.reason}", "Manual ($desc) failed: ${report.reason}")
                hasError = true
            }
        }
    }

    private suspend fun runVisualSearch(target: String, myEpoch: Int) {
        if (plannerMode != PlannerMode.LLM || llmApiKey.trim().isEmpty()) {
            val msg = t("寻物需要开启云端大模型。", "Cloud LLM is required for visual search.")
            status = msg; replyText = msg; speakReply(msg)
            return
        }
        searchingTarget = target
        planning = false
        voicePreparing = false
        llmMood = "curious"
        status = t("正在环视寻找「$target」…", "Scanning for \"$target\"…")
        val intro = t("收到，我环视找找$target。", "On it, scanning for $target.")
        replyText = intro; speakReply(intro)
        appendLog("search start targetLen=${target.length}")

        val canTurn = robotClient.isReady() && robotClient.getCapabilities().hasTurnDeg
        val maxPoses = if (canTurn) 6 else 1
        try {
            for (pose in 0 until maxPoses) {
                if (myEpoch != planEpoch) return
                val imgUrl = visionService.captureSnapshotDataUrl(lifecycleOwner, CameraFacing.FRONT)
                if (myEpoch != planEpoch) return
                if (imgUrl == null) {
                    if (pose == 0) {
                        val fail = t("刚才镜头没拍清楚，再试一次。", "Couldn't capture clearly. Try again.")
                        replyText = fail; status = fail; flashMood(false, "sorry"); speakReply(fail)
                        return
                    }
                } else {
                    val raw = askVisionJson(
                        currentLlmConfig(),
                        buildSearchSystemPrompt(target, isEn),
                        t("请检查当前画面有没有「$target」", "Is \"$target\" visible here?"),
                        imgUrl,
                        "search_$pose"
                    )
                    if (myEpoch != planEpoch) return
                    if (raw != null) {
                        val verdict = parseSearchVerdictJson(raw)
                        appendLog("search pose=$pose found=${verdict.found} pos=${verdict.position} conf=${"%.2f".format(verdict.confidence)}")
                        if (isConfirmedSearchHit(verdict)) {
                            val centerMove = if (canTurn) fineCenterAngleForPosition(verdict.position) else null
                            if (centerMove != null && robotClient.isReady()) {
                                val cOut = robotClient.executeStep(RobotSkillStep.Rotate(centerMove.direction, centerMove.angleDeg))
                                if (cOut.state == ActionState.COMPLETED) {
                                    spatialMemory.recordTurn(centerMove.direction, abs(cOut.measuredDeg ?: centerMove.angleDeg.toDouble()))
                                }
                                if (myEpoch != planEpoch) return
                            }
                            spatialMemory.rememberLandmark(target, 0, System.currentTimeMillis(), note = verdict.note)
                            val hitMsg = if (verdict.note.isNotEmpty()) {
                                t("找到啦！${target}就在这里，${verdict.note}", "Found $target! ${verdict.note}")
                            } else t("找到啦！我看到${target}了。", "Found $target right here!")
                            searchingTarget = ""
                            replyText = hitMsg
                            status = t("已找到「$target」", "Found \"$target\"")
                            lastBodyOutcome = "search hit ($target)"
                            flashMood(false, "excited")
                            appendChatTurn(target, "excited", hitMsg, emptyList())
                            speakReply(hitMsg)
                            if (robotClient.isReady() && !robotClient.isBusy()) {
                                activeWave = true
                                robotClient.executeStep(RobotSkillStep.Preset("wave"))
                                activeWave = false
                            }
                            return
                        }
                    }
                }
                if (pose + 1 < maxPoses && canTurn && robotClient.isReady()) {
                    status = t("寻找「$target」(${pose + 2}/$maxPoses)…", "Searching \"$target\" (${pose + 2}/$maxPoses)…")
                    val out = robotClient.executeStep(RobotSkillStep.Rotate(TurnDirection.RIGHT, 60))
                    if (myEpoch != planEpoch) return
                    if (out.state != ActionState.COMPLETED) {
                        val msg = t("刚才没转过去，当前角度没看到$target。", "Turn stopped short; $target not in view.")
                        replyText = msg; status = msg; gentleError = true; speakReply(msg)
                        mainHandler.postDelayed({ gentleError = false }, 3400)
                        return
                    }
                    spatialMemory.recordTurn(TurnDirection.RIGHT, abs(out.measuredDeg ?: 60.0))
                    delay(350)
                }
            }
            val missMsg = if (canTurn) {
                t("转了一圈没看到$target，换个地方让我找吧。", "Didn't spot $target around me.")
            } else {
                t("当前画面没看到$target，连上小车就能转圈找。", "$target not visible; connect robot to scan around.")
            }
            replyText = missMsg; status = t("未找到「$target」", "\"$target\" not found")
            flashMood(false, "sorry")
            appendChatTurn(target, "sorry", missMsg, emptyList())
            speakReply(missMsg)
        } finally {
            if (searchingTarget == target) searchingTarget = ""
        }
    }

    fun planCommand(executeAfterPlan: Boolean, inputOverride: String? = null) {
        val text = (inputOverride ?: commandText).trim()
        if (text.isEmpty()) {
            status = t("先说一句话，或者打字告诉我吧", "Say or type a command first")
            return
        }
        lastUserInteractionAtMs = System.currentTimeMillis()
        val replyInEn = isEn || isMostlyEnglish(text)

        if (isLocalStopPhrase(text)) {
            stopRobotOnly(StopSource.LOCAL)
            lastBodyOutcome = t("已响应指令紧急停车", "Stopped on user request")
            return
        }

        // Priority 0.2: Instant 6-language self-introduction ("你是谁" / "Who are you?")
        if (isIdentityQuestion(text)) {
            planEpoch++
            val myEpoch = planEpoch
            val intro = identityReply(if (appLanguage == AppLanguage.ZH && replyInEn) AppLanguage.EN else appLanguage)
            replyText = intro
            status = t("自我介绍", "Introduction")
            flashMood(false, "excited", 4200L)
            appendChatTurn(text, "proud", intro, emptyList())
            speakReply(intro, forceEn = replyInEn)
            if (robotClient.isReady() && !robotClient.isBusy()) {
                scope.launch {
                    if (myEpoch != planEpoch) return@launch
                    activeWave = true
                    robotClient.executeStep(RobotSkillStep.Preset("wave"))
                    activeWave = false
                }
            }
            return
        }

        // Priority 0.3: Bulletproof choreographed screwdriver delivery ("把螺丝刀拿过来" / "Bring me the screwdriver")
        if (isDeliverScrewdriverCommand(text)) {
            planEpoch++
            remoteEpoch++
            activeRemoteTag = null
            val myEpoch = planEpoch
            val line = deliverScrewdriverReply(if (appLanguage == AppLanguage.ZH && replyInEn) AppLanguage.EN else appLanguage)
            val steps = buildList {
                if (caps.hasDistanceMove || !ready) add(RobotSkillStep.MoveForward(300))
                if (caps.hasArmPose || !ready) add(RobotSkillStep.ArmPose(leftDeg = 95, rightDeg = 95, durationMs = 650))
                else add(RobotSkillStep.Preset("open_arms"))
            }
            if (!robotClient.isReady()) {
                val msg = if (replyInEn) "My robot body isn't connected yet." else "底盘还没连上，无法送螺丝刀。"
                status = msg; replyText = msg; hasError = true
                speakReply(msg, replyInEn)
                if (!listening) showDeviceSheet = true
                return
            }
            planRows.clear()
            steps.forEachIndexed { idx, s ->
                planRows.add(PlanRowItem("${idx + 1}. ${describeStep(s, replyInEn)}", if (replyInEn) "Queued" else "待执行", "pending"))
            }
            status = if (replyInEn) "Delivering screwdriver…" else "正在递送螺丝刀…"
            replyText = line
            flashMood(false, "proud", 4000L)
            scope.launch {
                if (robotClient.isBusy() && robotClient.isReady()) {
                    robotClient.stop()
                    if (!waitForRobotIdle(2200) || myEpoch != planEpoch) return@launch
                }
                var spoken = false
                val report = robotClient.runPlan(steps) {
                    if (!spoken && myEpoch == planEpoch) {
                        spoken = true
                        speakReply(line, replyInEn)
                    }
                }
                if (myEpoch != planEpoch) return@launch
                if (report.ok) {
                    val done = if (replyInEn) "Here's your screwdriver. Ready when you are." else "螺丝刀送到了，请拿好。"
                    replyText = done
                    status = done
                    lastBodyOutcome = "delivered screwdriver"
                    flashMood(false, "happy", 3200L)
                    appendChatTurn(text, "happy", done, steps)
                    speakReply(done, replyInEn)
                } else if (!report.cancelled) {
                    val friendly = formatFriendlyFailure(report.failedStepDesc, report.reason, replyInEn)
                    replyText = friendly; status = friendly; gentleError = true
                    speakReply(friendly, replyInEn)
                    mainHandler.postDelayed({ gentleError = false }, 3200)
                }
            }
            return
        }

        if (isReturnToOriginCommand(text) && ready && caps.hasTurnDeg) {
            val turn = spatialMemory.turnToUserTurn()
            if (turn == null) {
                val msg = t("我已经正对着你啦。", "I'm already facing you.")
                replyText = msg; flashMood(false, "happy"); speakReply(msg, replyInEn)
                return
            }
            planEpoch++
            val myEpoch = planEpoch
            replyText = t("这就转回来看你。", "Turning back to face you.")
            speakReply(replyText, replyInEn)
            scope.launch {
                val out = robotClient.executeStep(RobotSkillStep.Rotate(turn.direction, turn.angleDeg))
                if (myEpoch == planEpoch && out.state == ActionState.COMPLETED) {
                    spatialMemory.recordTurn(turn.direction, abs(out.measuredDeg ?: turn.angleDeg.toDouble()))
                }
            }
            return
        }

        val camSwitch = detectCameraSwitchCommand(text)
        if (camSwitch != CameraSwitchCommand.NONE) {
            val next = if (camSwitch == CameraSwitchCommand.BACK) CameraFacing.BACK else CameraFacing.FRONT
            cameraFacing = next
            if (videoPreviewOn) visionService.switchFacing(lifecycleOwner, next)
            val msg = if (next == CameraFacing.BACK) t("已切到后摄看身后。", "Switched to rear camera.")
            else t("已切回前摄看你。", "Switched to front camera.")
            replyText = msg; status = msg; flashMood(false, "curious"); speakReply(msg, replyInEn)
            return
        }

        when (detectFollowCommand(text)) {
            FollowVoiceCommand.START -> {
                planEpoch++
                searchingTarget = ""
                setAutoFollow(true)
                val msg = if (ready) t("好的，我将持续跟随你的视线。", "Tracking you now.")
                else t("眼神追随已开，连上小车就能转向跟随。", "Gaze tracking on; connect chassis to rotate.")
                replyText = msg; status = t("已开启追人模式", "Follow mode active"); flashMood(false, "excited"); speakReply(msg, replyInEn)
                return
            }
            FollowVoiceCommand.STOP -> {
                setAutoFollow(false)
                val msg = t("好的，停止追随。", "Follow mode paused.")
                replyText = msg; status = msg; flashMood(false, "calm"); speakReply(msg, replyInEn)
                return
            }
            FollowVoiceCommand.NONE -> Unit
        }

        planEpoch++
        remoteEpoch++
        activeRemoteTag = null
        val myEpoch = planEpoch
        searchingTarget = ""
        scope.launch {
            if (robotClient.isBusy() && robotClient.isReady()) {
                appendLog("! preempting current motion")
                robotClient.stop()
                if (!waitForRobotIdle(2500)) {
                    val msg = t("上一动作尚未停稳。", "Previous move is still stopping.")
                    status = msg; replyText = msg; hasError = true; speakReply(msg, replyInEn)
                    return@launch
                }
                if (myEpoch != planEpoch) return@launch
            }

            val recall = detectLandmarkRecallQuery(text)
            if (recall != null && ready && caps.hasTurnDeg) {
                val hit = spatialMemory.recallLandmark(recall)
                if (hit != null && System.currentTimeMillis() - hit.first.updatedAtMs <= 10 * 60 * 1000L) {
                    val turn = hit.second
                    val dirText = if (turn != null) t("，马上转过去看。", ", turning to it.") else t("，就在我正前方。", ", straight ahead.")
                    val msg = t("我记得${hit.first.label}在${sectorName(hit.first.sector)}$dirText", "I remember ${hit.first.label}$dirText")
                    replyText = msg; flashMood(false, "excited"); speakReply(msg, replyInEn)
                    if (turn != null) {
                        val out = robotClient.executeStep(RobotSkillStep.Rotate(turn.direction, turn.angleDeg))
                        if (out.state == ActionState.COMPLETED) {
                            spatialMemory.recordTurn(turn.direction, abs(out.measuredDeg ?: turn.angleDeg.toDouble()))
                        }
                    }
                    return@launch
                }
            }

            val searchTarget = detectSearchTarget(text)
            if (searchTarget != null) {
                runVisualSearch(searchTarget, myEpoch)
                return@launch
            }

            hasError = false; gentleError = false; emergencyLatched = false
            celebrating = false; previewReady = false; llmMood = null; replyText = ""
            planning = true; voicePreparing = true
            planRows.clear(); stepSummaries.clear()
            status = if (plannerMode == PlannerMode.LLM) t("正在思考…", "Thinking…") else t("正在本地解析…", "Parsing locally…")

            val baseState = buildBodyState()
            val effectiveCaps = if (baseState.connected) baseState.capabilities else RobotCapabilities(
                version = 2, hasDistanceMove = true, hasTurnDeg = true, hasWave = true,
                hasArmPose = true, hasTelemetry = false, rawTokens = listOf("DM", "TD", "WV", "AP")
            )

            val result: PlanResult = if (plannerMode == PlannerMode.LLM) {
                val visionIntent = detectVisionIntent(text)
                val liveVideo = listening && videoPreviewOn
                val wantTemporal = needsTemporalFrames(text)
                var imgs: List<String> = emptyList()
                var imgFacing = cameraFacing
                var capFailed = false

                if (visionIntent != VisionIntent.NONE || liveVideo) {
                    val target = when (visionIntent) {
                        VisionIntent.FRONT -> CameraFacing.FRONT
                        VisionIntent.BACK -> CameraFacing.BACK
                        else -> cameraFacing
                    }
                    imgFacing = target
                    imgs = visionService.getOrCaptureFrames(lifecycleOwner, target, if (wantTemporal) 2 else 1)
                    if (myEpoch != planEpoch) return@launch
                    if (imgs.isEmpty()) capFailed = true
                    else appendLog("vision attach: facing=${target.name.lowercase()} frames=${imgs.size}")
                }
                val enriched = baseState.copy(
                    cameraReady = visionService.isCameraOpen(),
                    imageAttached = imgs.isNotEmpty(),
                    imageCount = imgs.size,
                    imageFacing = imgFacing,
                    imageCaptureFailed = capFailed
                )
                val cfg = currentLlmConfig().copy(language = if (appLanguage == AppLanguage.ZH && replyInEn) AppLanguage.EN else appLanguage)
                planWithOpenAiGateway(cfg, text, effectiveCaps, chatHistory, enriched, imgs)
            } else {
                parseLocalCommand(text, effectiveCaps, replyInEn)
            }

            if (myEpoch != planEpoch) return@launch
            planning = false

            if (!result.ok) {
                val msg = result.reply ?: result.error ?: t("没理解这个指令", "Didn't understand command")
                status = result.error ?: t("校验未通过", "Rejected")
                replyText = msg; hasError = true; lastBodyOutcome = "rejected: $msg"
                appendLog("! plan rejected"); speakReply(msg, replyInEn)
                return@launch
            }
            if (result.isStopIntent) {
                stopRobotOnly(StopSource.MODEL); return@launch
            }
            if (result.mood != null) llmMood = result.mood

            var steps = result.steps
            if (steps.isEmpty() && executeAfterPlan && baseState.connected) {
                val recovered = extractActionHintFallback(text, effectiveCaps)
                if (recovered.isNotEmpty()) {
                    appendLog("! LLM omitted steps; recovered locally")
                    steps = recovered
                }
            }

            if (steps.isEmpty()) {
                val spoken = result.reply ?: t("随时待命。", "At your service.")
                replyText = spoken
                status = if (listening) t("我在听…", "Listening…") else if (plannerMode == PlannerMode.LLM) t("云端回复", "Cloud reply") else t("本地回复", "Local reply")
                flashMood(false, result.mood)
                appendChatTurn(text, result.mood, spoken, emptyList())
                speakReply(spoken, replyInEn)
                return@launch
            }

            val planDesc = steps.joinToString(" → ") { describeStep(it, replyInEn) }
            steps.forEachIndexed { idx, s ->
                planRows.add(PlanRowItem("${idx + 1}. ${describeStep(s, replyInEn)}", if (executeAfterPlan && ready) t("待执行", "Queued") else t("已就绪", "Ready"), "pending"))
            }
            appendLog("plan steps=${steps.size}")

            if (!executeAfterPlan) {
                val preview = result.reply ?: t("已生成${steps.size}步计划", "Planned ${steps.size} steps")
                replyText = preview; flashMood(true, result.mood)
                appendChatTurn(text, result.mood, preview, emptyList())
                speakReply(preview, replyInEn)
                return@launch
            }

            if (!robotClient.isReady()) {
                val msg = t("底盘还没连上，无法执行动作。", "My robot body isn't connected yet.")
                status = t("未连接小车，动作未执行", "Disconnected; action skipped")
                replyText = msg; hasError = true
                lastBodyOutcome = "blocked (disconnected): $planDesc"
                appendChatTurn(text, "sorry", msg, emptyList())
                speakReply(msg, replyInEn)
                if (!listening) showDeviceSheet = true
                return@launch
            }

            var openingSpoken = false
            val speakAccepted = {
                if (!openingSpoken && myEpoch == planEpoch) {
                    openingSpoken = true
                    result.reply?.takeIf { it.isNotEmpty() }?.let {
                        replyText = it
                        speakReply(it, replyInEn)
                    }
                }
            }

            activeDance = steps.any { it is RobotSkillStep.Preset && it.name in setOf("dance", "spin") }
            activeWave = !activeDance && steps.any { it is RobotSkillStep.Preset && it.name in setOf("wave", "greeting", "handshake") }

            val report: PlanExecutionReport = robotClient.runPlan(steps, speakAccepted)
            if (myEpoch != planEpoch) return@launch
            activeWave = false; activeDance = false

            if (report.ok) {
                val summary = summarizeExecution(report.steps, report.totalSteps, replyInEn)
                lastBodyOutcome = "done ($planDesc)"
                appendLog("ok steps=${report.completedSteps}")
                appendChatTurn(text, result.mood, result.reply ?: summary, steps)
                if (!openingSpoken) {
                    replyText = result.reply ?: summary
                    speakReply(replyText, replyInEn)
                }
                flashMood(false, result.mood)
                return@launch
            }
            if (report.cancelled) {
                lastBodyOutcome = "cancelled (${report.completedSteps}/${report.totalSteps})"
                appendChatTurn(text, "calm", t("好的，已停止。", "Stopped."), emptyList())
                return@launch
            }
            val techReason = if (report.failedStepDesc != null) "${report.failedStepDesc}: ${report.reason}" else report.reason
            val friendly = formatFriendlyFailure(report.failedStepDesc, report.reason, replyInEn)
            replyText = friendly; status = friendly; gentleError = true; hasError = false; voicePreparing = false
            lastBodyOutcome = "failed ($techReason)"
            appendLog("! exec failed completed=${report.completedSteps} cancelled=${report.cancelled}")
            appendChatTurn(text, "sorry", friendly, emptyList())
            volcVoice.stopSpeaking(); openAiVoice.stopSpeaking(); elevenLabsVoice.stopSpeaking(); localTts.stop()
            speakReply(friendly, replyInEn)
            mainHandler.postDelayed({ gentleError = false }, 3400)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XiaoApp(controller: XiaoController) {
    val haptics = LocalHapticFeedback.current
    val isEn = controller.isEn
    val s = controller.strings

    when (controller.deskMode) {
        DeskMode.CLOCK -> {
            DeskClockScreen(
                lang = controller.appLanguage,
                strings = s,
                connected = controller.ready,
                batteryMv = controller.batteryMv,
                onExit = { controller.deskMode = DeskMode.COMPANION }
            )
            return
        }
        DeskMode.POMODORO -> {
            DeskPomodoroScreen(
                strings = s,
                onPhaseComplete = { wasFocus ->
                    controller.speakReplyPublic(if (wasFocus) s.pomoFocusDone else s.pomoBreakDone)
                },
                onExit = { controller.deskMode = DeskMode.COMPANION }
            )
            return
        }
        DeskMode.COMPANION -> Unit
    }

    val mood = controller.currentMood()
    val hourNow = remember { LocalTime.now().hour }
    val ambientTint = ambientTintForHour(hourNow)
    val primaryGlow by animateColorAsState(eyeColorFor(mood), tween(700), label = "glow1")
    val secondaryGlow by animateColorAsState(secondaryAuraFor(mood), tween(700), label = "glow2")

    val stopUrgent = controller.isStopUrgent()
    val fx = rememberInfiniteTransition(label = "app_fx")
    val pulseT by fx.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(900, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(modifier = Modifier.fillMaxSize().background(XiaoColors.BgDeep)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(ambientTint)
            drawRect(
                brush = Brush.verticalGradient(
                    0f to primaryGlow.copy(alpha = if (mood == RobotMood.OFFLINE) 0.06f else 0.13f),
                    0.42f to secondaryGlow.copy(alpha = if (mood == RobotMood.OFFLINE) 0.03f else 0.06f),
                    0.78f to Color.Transparent
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // 1. Minimal Top Bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (controller.listening) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(XiaoColors.GlassDock)
                            .border(1.dp, XiaoColors.GlassRimSoft, RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(XiaoColors.EyeAmber))
                        Text(
                            text = if (controller.ready && controller.batteryMv > 0) "Robot Lab · ${"%.1f".format(controller.batteryMv / 1000.0)}V"
                            else if (controller.ready) "Robot Lab · ${s.liveTag}" else "XIAO Robot Lab",
                            color = XiaoColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                } else {
                    Column(
                        modifier = Modifier.weight(1f).clickable {
                            controller.consoleTab = 0
                            controller.showConsoleSheet = true
                        },
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            "XIAO Robot Lab",
                            color = XiaoColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(
                                modifier = Modifier.size(6.dp).clip(CircleShape)
                                    .background(if (controller.plannerMode == PlannerMode.LLM) XiaoColors.AccentCloud else XiaoColors.AccentLive)
                            )
                            Text(
                                text = if (controller.plannerMode == PlannerMode.LLM) controller.llmModel.ifEmpty { s.cloudLlm }
                                else s.offlineLocal,
                                color = XiaoColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (controller.ready) XiaoColors.AccentLiveGlass else XiaoColors.CardSurface)
                            .border(1.dp, if (controller.ready) XiaoColors.AccentLiveRim else XiaoColors.GlassRimTop, RoundedCornerShape(50))
                            .clickable {
                                controller.refreshBluetoothState()
                                controller.showDeviceSheet = true
                            }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (controller.ready && controller.batteryMv > 0) {
                            Icon(Icons.Rounded.BatteryStd, contentDescription = "Battery", tint = XiaoColors.AccentLive, modifier = Modifier.size(15.dp))
                            Text("${"%.1f".format(controller.batteryMv / 1000.0)}V", color = XiaoColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                        } else {
                            Box(
                                modifier = Modifier.size(7.dp).clip(CircleShape).background(
                                    when {
                                        controller.ready -> XiaoColors.AccentLive
                                        controller.connecting -> XiaoColors.EyeAmber
                                        else -> XiaoColors.TextMuted
                                    }
                                )
                            )
                            Text(
                                text = when {
                                    controller.ready -> s.online
                                    controller.connecting -> s.linking
                                    else -> s.connect
                                },
                                color = XiaoColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Box(
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(XiaoColors.CardSurface)
                            .border(1.dp, XiaoColors.GlassRimTop, CircleShape)
                            .clickable { controller.showConsoleSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Settings", tint = XiaoColors.TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // 2. Living Companion Face Stage + Video-Call PiP
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RobotFace(
                        mood = mood,
                        subtitle = if (controller.listening) "" else controller.status,
                        replyText = if (controller.listening) "" else controller.replyText,
                        voiceStage = controller.listening,
                        externalFaceActive = controller.eyeTrackingEnabled && controller.faceDetected,
                        externalGazeX = controller.faceGazeX,
                        externalGazeY = controller.faceGazeY,
                        isEn = isEn,
                        appLanguage = controller.appLanguage,
                        onPet = { controller.onFacePetted() }
                    )

                    AnimatedVisibility(visible = !controller.listening && controller.planRows.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .padding(top = 18.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(XiaoColors.CardSurface)
                                .border(1.dp, XiaoColors.GlassRimSoft, RoundedCornerShape(22.dp))
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            controller.planRows.forEach { item ->
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                    Box(
                                        modifier = Modifier.size(8.dp).clip(CircleShape).background(
                                            when (item.state) {
                                                "ok" -> XiaoColors.AccentLive
                                                "fail" -> XiaoColors.AccentDanger
                                                else -> XiaoColors.AccentCloud
                                            }
                                        )
                                    )
                                    Text(item.label, color = XiaoColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                    Text(
                                        item.detail,
                                        color = when (item.state) {
                                            "ok" -> XiaoColors.AccentLive
                                            "fail" -> XiaoColors.AccentDangerSoft
                                            else -> XiaoColors.TextSecondary
                                        },
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }

                if (controller.listening && controller.videoPreviewOn) {
                    val ctx = LocalContext.current
                    val owner = controllerLifecycleOwner(ctx)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 10.dp, end = 18.dp)
                            .size(width = 112.dp, height = 152.dp)
                            .shadow(20.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(XiaoColors.CardSurface)
                            .border(1.2.dp, Color(0x44FFFFFF), RoundedCornerShape(24.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                controller.flipCamera()
                            }
                    ) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { c ->
                                PreviewView(c).apply {
                                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                    controller.visionService.attachPreview(owner, this, controller.cameraFacing)
                                }
                            }
                        )
                        DisposableEffect(Unit) {
                            onDispose { controller.visionService.attachPreview(owner, null, controller.cameraFacing) }
                        }
                        Box(
                            modifier = Modifier.align(Alignment.BottomEnd).padding(7.dp).size(28.dp).clip(CircleShape)
                                .background(Color(0x9905070C)).border(1.dp, Color(0x44FFFFFF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Cameraswitch, contentDescription = "Flip Camera", tint = XiaoColors.TextPrimary, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            // 3A. 3-Button Voice Call Island (100% text-free stage)
            AnimatedVisibility(
                visible = controller.listening,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 38.dp, top = 8.dp), contentAlignment = Alignment.Center) {
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(44.dp)).background(XiaoColors.GlassDock)
                            .border(1.dp, XiaoColors.GlassRimTop, RoundedCornerShape(44.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(56.dp).clip(CircleShape).background(XiaoColors.CardElevated)
                                .border(1.dp, XiaoColors.GlassRimSoft, CircleShape)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    controller.flipCamera()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Cameraswitch, contentDescription = "Flip", tint = XiaoColors.TextPrimary, modifier = Modifier.size(23.dp))
                        }

                        Box(
                            modifier = Modifier.size(66.dp).clip(CircleShape)
                                .background(if (stopUrgent) XiaoColors.AccentDanger.copy(alpha = pulseT) else XiaoColors.AccentDangerGlass)
                                .border(1.5.dp, if (stopUrgent) Color(0xCCFF7468) else XiaoColors.AccentDangerRim, CircleShape)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    controller.stopRobotOnly(StopSource.BUTTON)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = "Stop", tint = if (stopUrgent) Color.White else XiaoColors.AccentDangerSoft, modifier = Modifier.size(30.dp))
                        }

                        Box(
                            modifier = Modifier.size(56.dp).clip(CircleShape).background(XiaoColors.CardElevated)
                                .border(1.dp, XiaoColors.GlassRimSoft, CircleShape)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    controller.toggleVoice()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CallEnd, contentDescription = "Hang Up", tint = XiaoColors.AccentDangerSoft, modifier = Modifier.size(23.dp))
                        }
                    }
                }
            }

            // 3B. Default Dock
            if (!controller.listening) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Desk-Pet Mode quick chips: OLED Clock & Pomodoro Focus Timer
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(XiaoColors.CardSurface)
                            .border(1.dp, XiaoColors.GlassRimSoft, RoundedCornerShape(50))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                controller.deskMode = DeskMode.CLOCK
                            }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = XiaoColors.EyeSleep, modifier = Modifier.size(14.dp))
                        Text(s.deskClock, color = XiaoColors.TextPrimary.copy(alpha = 0.90f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(XiaoColors.CardSurface)
                            .border(1.dp, XiaoColors.GlassRimSoft, RoundedCornerShape(50))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                controller.deskMode = DeskMode.POMODORO
                            }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = XiaoColors.AccentLive, modifier = Modifier.size(14.dp))
                        Text(s.deskPomodoro, color = XiaoColors.TextPrimary.copy(alpha = 0.90f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    QUICK_PROMPTS.forEach { chip ->
                        Row(
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(XiaoColors.CardSurface)
                                .border(1.dp, XiaoColors.GlassRimSoft, RoundedCornerShape(50))
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val cmd = if (controller.appLanguage == AppLanguage.ZH) chip.cmdZh else chip.cmdEn
                                    controller.commandText = cmd
                                    controller.planCommand(executeAfterPlan = controller.ready || isIdentityQuestion(cmd))
                                }
                                .padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(chip.icon, contentDescription = null, tint = chip.tint, modifier = Modifier.size(14.dp))
                            Text(quickPromptLabel(chip, s), color = XiaoColors.TextPrimary.copy(alpha = 0.90f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 6.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(30.dp))
                                .background(XiaoColors.GlassDock).border(1.dp, XiaoColors.GlassRimTop, RoundedCornerShape(30.dp))
                                .padding(start = 18.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (controller.commandText.isEmpty()) {
                                    Text(
                                        s.inputPlaceholder,
                                        color = XiaoColors.TextMuted, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = controller.commandText,
                                    onValueChange = { controller.commandText = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = XiaoColors.TextPrimary, fontSize = 15.sp),
                                    cursorBrush = SolidColor(XiaoColors.EyeCyan),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = { controller.planCommand(true) }),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            val hasText = controller.commandText.isNotBlank()
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape)
                                    .background(when { controller.planning -> XiaoColors.TextMuted; hasText -> XiaoColors.TextPrimary; else -> XiaoColors.CardElevated })
                                    .clickable(enabled = !controller.planning) { controller.planCommand(true) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (controller.planning) Text("···", color = XiaoColors.TextOnLight, fontWeight = FontWeight.Bold)
                                else Icon(Icons.Rounded.ArrowUpward, contentDescription = "Send", tint = if (hasText) XiaoColors.TextOnLight else XiaoColors.TextSecondary, modifier = Modifier.size(20.dp))
                            }
                        }

                        Box(
                            modifier = Modifier.size(56.dp)
                                .shadow(12.dp, CircleShape, ambientColor = XiaoColors.AccentLive, spotColor = XiaoColors.AccentLive)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF2ED996), Color(0xFF1AA878))))
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    controller.toggleVoice()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = "Call", tint = Color(0xFF041A12), modifier = Modifier.size(24.dp))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(50))
                            .background(if (stopUrgent) XiaoColors.AccentDanger.copy(alpha = pulseT) else Color(0x18E83F35))
                            .border(1.dp, if (stopUrgent) Color(0xAAFF7D72) else Color(0x33E83F35), RoundedCornerShape(50))
                            .clickable {
                                if (!controller.stopping) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    controller.localStop()
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = "STOP", tint = if (stopUrgent) Color.White else XiaoColors.AccentDangerSoft, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (stopUrgent) s.stopNow else s.emergencyStop,
                            color = if (stopUrgent) Color.White else XiaoColors.AccentDangerSoft,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.4.sp
                        )
                    }
                }
            }
        }
    }

    if (controller.showDeviceSheet) {
        ModalBottomSheet(
            onDismissRequest = { controller.showDeviceSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = XiaoColors.BgSheet,
            scrimColor = Color(0xB8000000)
        ) { DeviceSheetContent(controller) }
    }

    if (controller.showConsoleSheet) {
        ModalBottomSheet(
            onDismissRequest = { controller.showConsoleSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = XiaoColors.BgSheet,
            scrimColor = Color(0xB8000000)
        ) { ConsoleSheetContent(controller) }
    }
}

private fun controllerLifecycleOwner(ctx: Context?): LifecycleOwner =
    ctx as? LifecycleOwner ?: error("Activity context required for CameraX")

@Composable
private fun DeviceSheetContent(controller: XiaoController) {
    val isEn = controller.isEn
    val s = controller.strings
    val fx = rememberInfiniteTransition(label = "radar")
    val ring by fx.animateFloat(0.25f, 1.0f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "r")

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 30.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                if (controller.scanning) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(XiaoColors.AccentCloud.copy(alpha = (1f - ring) * 0.65f), size.minDimension * 0.5f * ring, style = Stroke(3f))
                    }
                }
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                        .background(if (controller.btDisabled) XiaoColors.AccentDangerGlass else XiaoColors.AccentCloudGlass),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (controller.btDisabled) Icons.Rounded.BluetoothDisabled else Icons.Rounded.Bluetooth,
                        contentDescription = null,
                        tint = if (controller.btDisabled) XiaoColors.AccentDangerSoft else XiaoColors.AccentCloud,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(s.connectRobotTitle, color = XiaoColors.TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (controller.ready) {
                        if (controller.caps.hasDistanceMove && controller.caps.hasTurnDeg) {
                            if (isEn) "V1+M2 ready" else "V1+M2 全原语与遥测已就绪"
                        } else if (isEn) "Sticky V1 mode" else "Sticky V1 基础模式"
                    } else if (isEn) "Find nearby XIAO Robot Kit" else "搜索附近的 XIAO Robot Kit",
                    color = XiaoColors.TextSecondary, fontSize = 12.sp
                )
            }
            if (controller.ready || controller.connecting) {
                Text(
                    s.disconnect,
                    color = XiaoColors.AccentDangerSoft, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(XiaoColors.AccentDangerGlass)
                        .clickable { controller.disconnectRobot() }.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        if (controller.btDisabled || controller.hasError) {
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(XiaoColors.AccentDangerGlass).border(1.dp, XiaoColors.AccentDangerRim, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(controller.status, color = XiaoColors.AccentDangerSoft, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                if (controller.btDisabled) {
                    Text(
                        s.enableBt, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(XiaoColors.AccentDanger)
                            .clickable { controller.openBluetoothSettings() }.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Button(
            onClick = { controller.startScan() },
            enabled = !controller.scanning && !controller.connecting,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = XiaoColors.TextPrimary, contentColor = XiaoColors.TextOnLight, disabledContainerColor = XiaoColors.CardElevated, disabledContentColor = XiaoColors.TextSecondary),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(
                if (controller.scanning) s.scanning else s.scanNearby,
                fontSize = 15.sp, fontWeight = FontWeight.SemiBold
            )
        }

        if (controller.devices.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(XiaoColors.CardSurface)
                    .border(1.dp, XiaoColors.GlassRimSoft, RoundedCornerShape(18.dp)).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(if (controller.scanning) s.listeningBle else s.noRobotsYet, color = XiaoColors.TextSecondary, fontSize = 14.sp)
                Text(s.ensurePoweredOn, color = XiaoColors.TextMuted, fontSize = 11.sp)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                controller.devices.forEach { dev ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(XiaoColors.CardSurface)
                            .border(1.dp, XiaoColors.AccentLiveRim.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .clickable { controller.connect(dev) }.padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(XiaoColors.AccentLive))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dev.name, color = XiaoColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(dev.address, color = XiaoColors.TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                        Text(s.connect, color = Color(0xFF041A12), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clip(RoundedCornerShape(50)).background(XiaoColors.AccentLive).padding(horizontal = 14.dp, vertical = 6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsoleSheetContent(controller: XiaoController) {
    val isEn = controller.isEn
    val s = controller.strings
    Column(
        modifier = Modifier.fillMaxWidth().fillMaxHeight(0.86f).padding(horizontal = 18.dp).padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(XiaoColors.CardSurface)
                .border(1.dp, XiaoColors.GlassRimSoft, RoundedCornerShape(50)).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(s.tabAiSettings, s.tabRemoteActions).forEachIndexed { idx, label ->
                val selected = controller.consoleTab == idx
                Box(
                    modifier = Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(50))
                        .background(if (selected) XiaoColors.TextPrimary else Color.Transparent)
                        .clickable { controller.consoleTab = idx },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (selected) XiaoColors.TextOnLight else XiaoColors.TextSecondary, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }

        Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (controller.consoleTab == 0) {
                // 6-Language Selector Card
                SettingsCard(s.secLanguage, Icons.Rounded.Language, XiaoColors.EyeCyan) {
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            ChoicePill(lang.displayName, controller.appLanguage == lang, XiaoColors.EyeCyan, Color(0x2256F6EC), Color(0x5A56F6EC), Modifier.padding(horizontal = 0.dp)) {
                                controller.selectLanguage(lang)
                            }
                        }
                    }
                }

                SettingsCard(s.secDialogueEngine, Icons.Rounded.Psychology, XiaoColors.AccentCloud) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChoicePill(s.offlineRules, controller.plannerMode == PlannerMode.LOCAL, XiaoColors.AccentLive, XiaoColors.AccentLiveGlass, XiaoColors.AccentLiveRim, Modifier.weight(1f)) {
                            controller.selectMode(PlannerMode.LOCAL)
                        }
                        ChoicePill(s.cloudLlmOpt, controller.plannerMode == PlannerMode.LLM, XiaoColors.AccentCloud, XiaoColors.AccentCloudGlass, XiaoColors.AccentCloudRim, Modifier.weight(1f)) {
                            controller.selectMode(PlannerMode.LLM)
                        }
                    }
                    Text(
                        if (controller.plannerMode == PlannerMode.LLM) s.cloudDesc else s.offlineDesc,
                        color = XiaoColors.TextMuted, fontSize = 11.sp
                    )
                }

                SettingsCard(s.secVoice, Icons.Rounded.GraphicEq, XiaoColors.EyeMint) {
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple(s.voiceSeed, VoiceMode.VOLC, XiaoColors.AccentCloud),
                            Triple(s.voiceOpenAi, VoiceMode.OPENAI, XiaoColors.EyeCyan),
                            Triple(s.voiceElevenLabs, VoiceMode.ELEVENLABS, XiaoColors.AccentViolet),
                            Triple(s.voiceSystem, VoiceMode.LOCAL, XiaoColors.AccentLive)
                        ).forEach { (label, mode, accent) ->
                            val selected = controller.voiceMode == mode
                            Text(
                                text = label,
                                color = if (selected) XiaoColors.TextOnLight else XiaoColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                modifier = Modifier.clip(RoundedCornerShape(50))
                                    .background(if (selected) accent else XiaoColors.GlassDark)
                                    .border(1.dp, if (selected) accent else XiaoColors.GlassRimSoft, RoundedCornerShape(50))
                                    .clickable { controller.selectVoiceMode(mode) }
                                    .padding(horizontal = 13.dp, vertical = 8.dp)
                            )
                        }
                    }
                    when (controller.voiceMode) {
                        VoiceMode.VOLC -> {
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                VOICE_PRESETS.forEach { preset ->
                                    val selected = controller.ttsSpeaker.trim() == preset.id
                                    Text(
                                        text = if (isEn) preset.labelEn else preset.labelZh,
                                        color = if (selected) XiaoColors.TextOnLight else XiaoColors.TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        modifier = Modifier.clip(RoundedCornerShape(50))
                                            .background(if (selected) XiaoColors.EyeMint else XiaoColors.GlassDark)
                                            .border(1.dp, if (selected) XiaoColors.EyeMint else XiaoColors.GlassRimSoft, RoundedCornerShape(50))
                                            .clickable { controller.selectVoicePreset(preset.id) }
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                            DarkInputField("SPEAKER ID", controller.ttsSpeaker, "zh_male_ruyayichen_uranus_bigtts") { controller.ttsSpeaker = it }
                        }
                        VoiceMode.OPENAI -> {
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OPENAI_TTS_VOICES.forEach { voice ->
                                    val selected = controller.openaiTtsVoice == voice
                                    Text(
                                        text = voice,
                                        color = if (selected) XiaoColors.TextOnLight else XiaoColors.TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        modifier = Modifier.clip(RoundedCornerShape(50))
                                            .background(if (selected) XiaoColors.EyeCyan else XiaoColors.GlassDark)
                                            .border(1.dp, if (selected) XiaoColors.EyeCyan else XiaoColors.GlassRimSoft, RoundedCornerShape(50))
                                            .clickable { controller.openaiTtsVoice = voice; controller.persistConfig(silent = true) }
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                            DarkInputField("OPENAI VOICE KEY", controller.openaiVoiceApiKey, s.openaiKeyHint, password = true) { controller.openaiVoiceApiKey = it }
                            DarkInputField("WHISPER STT MODEL", controller.openaiSttModel, "whisper-1") { controller.openaiSttModel = it }
                        }
                        VoiceMode.ELEVENLABS -> {
                            DarkInputField("ELEVENLABS API KEY", controller.elevenLabsApiKey, "xi-...", password = true) { controller.elevenLabsApiKey = it }
                            DarkInputField("VOICE ID", controller.elevenLabsVoiceId, "21m00Tcm4TlvDq8ikWAM") { controller.elevenLabsVoiceId = it }
                            Text(s.elevenLabsKeyHint, color = XiaoColors.TextMuted, fontSize = 11.sp)
                        }
                        VoiceMode.LOCAL -> Unit
                    }
                    Text(s.voiceHint, color = XiaoColors.TextMuted, fontSize = 11.sp)
                }

                SettingsCard(s.secPerception, Icons.Rounded.AutoAwesome, XiaoColors.EyeAmber) {
                    IconSwitchRow(Icons.Rounded.Visibility, XiaoColors.AccentLive, s.eyeTracking, s.eyeTrackingDesc, controller.eyeTrackingEnabled, XiaoColors.AccentLive) { controller.setEyeTracking(it) }
                    HorizontalDivider(color = XiaoColors.GlassRimSoft)
                    IconSwitchRow(Icons.Rounded.MyLocation, XiaoColors.AccentCloud, s.autoFollow, s.autoFollowDesc, controller.autoFollowEnabled, XiaoColors.AccentCloud) { controller.setAutoFollow(it) }
                    HorizontalDivider(color = XiaoColors.GlassRimSoft)
                    IconSwitchRow(Icons.Rounded.AutoAwesome, XiaoColors.EyeAmber, s.proactive, s.proactiveDesc, controller.proactiveEnabled, XiaoColors.EyeAmber) { controller.proactiveEnabled = it; controller.resetProactive() }
                    HorizontalDivider(color = XiaoColors.GlassRimSoft)
                    IconSwitchRow(Icons.Rounded.SmartToy, XiaoColors.EyeCyan, s.wakeInCall, s.wakeInCallDesc, controller.wakeWordEnabled, XiaoColors.EyeCyan) { controller.wakeWordEnabled = it; controller.persistConfig(silent = true) }
                    HorizontalDivider(color = XiaoColors.GlassRimSoft)
                    IconSwitchRow(Icons.Rounded.GraphicEq, XiaoColors.AccentLive, s.wakeStandby, "${s.wakeStandbyPrefix}${controller.wakeBackendLabel}", controller.standbyWakeEnabled, XiaoColors.AccentLive) { controller.setStandbyWake(it) }
                    HorizontalDivider(color = XiaoColors.GlassRimSoft)
                    IconSwitchRow(Icons.Rounded.Public, XiaoColors.AccentCloud, s.webLookup, s.webLookupDesc, controller.webSearchEnabled, XiaoColors.AccentCloud) { controller.webSearchEnabled = it; controller.persistConfig(silent = true) }
                }

                SettingsCard(s.secCloudApi, Icons.Rounded.Key, XiaoColors.AccentViolet) {
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LLM_PROVIDER_PRESETS.forEach { preset ->
                            val selected = controller.llmBaseUrl.trim().trimEnd('/') == preset.baseUrl.trimEnd('/')
                            Text(
                                text = preset.label,
                                color = if (selected) XiaoColors.TextOnLight else XiaoColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                modifier = Modifier.clip(RoundedCornerShape(50))
                                    .background(if (selected) XiaoColors.AccentCloud else XiaoColors.GlassDark)
                                    .border(1.dp, if (selected) XiaoColors.AccentCloud else XiaoColors.GlassRimSoft, RoundedCornerShape(50))
                                    .clickable {
                                        controller.llmBaseUrl = preset.baseUrl
                                        controller.llmModel = preset.model
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                    DarkInputField("BASE URL", controller.llmBaseUrl, "https://api.openai.com/v1") { controller.llmBaseUrl = it }
                    DarkInputField("MODEL", controller.llmModel, "deepseek-v4.1-flash-1214") { controller.llmModel = it }
                    DarkInputField("API KEY", controller.llmApiKey, "sk-...", password = true) { controller.llmApiKey = it }
                }
            } else {
                // Linear hold-to-drive D-Pad (press & hold = move continuously, release/cancel = immediate STOP)
                SettingsCard(s.secRemote, Icons.Rounded.MyLocation, XiaoColors.AccentLive) {
                    DisposableEffect(Unit) {
                        onDispose { controller.stopHoldDrive() }
                    }
                    val canDrive = controller.canHoldDrive()
                    val activeTag = controller.activeRemoteTag
                    val gear = controller.driveSpeedGear
                    val lin = gear.linearSpeed
                    val trn = gear.turnSpeed
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DpadButton(
                            icon = Icons.Rounded.ArrowUpward,
                            label = "Forward",
                            enabled = canDrive,
                            active = activeTag == "fwd",
                            onPressStart = { controller.startHoldDrive(lin, lin, "fwd") },
                            onPressEnd = { controller.stopHoldDrive() }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            DpadButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                label = "Left",
                                enabled = canDrive,
                                active = activeTag == "left",
                                onPressStart = { controller.startHoldDrive(-trn, trn, "left") },
                                onPressEnd = { controller.stopHoldDrive() }
                            )
                            Box(
                                modifier = Modifier.size(58.dp).clip(CircleShape).background(XiaoColors.AccentDangerGlass)
                                    .border(1.2.dp, XiaoColors.AccentDangerRim, CircleShape)
                                    .clickable { controller.localStop() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = "Stop", tint = XiaoColors.AccentDangerSoft, modifier = Modifier.size(24.dp))
                            }
                            DpadButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                label = "Right",
                                enabled = canDrive,
                                active = activeTag == "right",
                                onPressStart = { controller.startHoldDrive(trn, -trn, "right") },
                                onPressEnd = { controller.stopHoldDrive() }
                            )
                        }
                        DpadButton(
                            icon = Icons.Rounded.ArrowDownward,
                            label = "Back",
                            enabled = canDrive,
                            active = activeTag == "back",
                            onPressStart = { controller.startHoldDrive(-lin, -lin, "back") },
                            onPressEnd = { controller.stopHoldDrive() }
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                s.speedLabel,
                                color = XiaoColors.TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    DriveSpeedGear.SLOW to s.speedSlow,
                                    DriveSpeedGear.NORMAL to s.speedNormal,
                                    DriveSpeedGear.FAST to s.speedFast
                                ).forEach { (g, label) ->
                                    val selected = gear == g
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(50))
                                            .background(if (selected) XiaoColors.AccentLiveGlass else XiaoColors.GlassDark)
                                            .border(
                                                1.dp,
                                                if (selected) XiaoColors.AccentLiveRim else XiaoColors.GlassRimSoft,
                                                RoundedCornerShape(50)
                                            )
                                            .clickable { controller.setDriveGear(g) }
                                            .padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$label · ${g.linearSpeed}",
                                            color = if (selected) XiaoColors.AccentLive else XiaoColors.TextSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Preset actions NEVER grey out while robot is busy either — highlights only the active one!
                SettingsCard(s.secPresets, Icons.Rounded.MusicNote, XiaoColors.EyePink) {
                    val canPreset = controller.canUsePresets()
                    val act = controller.activeRemoteTag
                    ActionRow(
                        listOf(
                            Triple(s.actWave, "wave") { controller.runDirectStep(RobotSkillStep.Preset("wave"), "wave") },
                            Triple(s.actHandshake, "handshake") { controller.runDirectStep(RobotSkillStep.Preset("handshake"), "handshake") },
                            Triple(s.actGreet, "greeting") { controller.runDirectStep(RobotSkillStep.Preset("greeting"), "greeting") }
                        ),
                        enabled = canPreset, activeTag = act
                    )
                    ActionRow(
                        listOf(
                            Triple(s.actDance, "dance") { controller.runDirectStep(RobotSkillStep.Preset("dance"), "dance") },
                            Triple(s.actSpin, "spin") { controller.runDirectStep(RobotSkillStep.Preset("spin"), "spin") },
                            Triple(s.actOpenArms, "open_arms") { controller.runDirectStep(RobotSkillStep.Preset("open_arms"), "open_arms") }
                        ),
                        enabled = canPreset, activeTag = act
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallActionButton(s.actHome, canPreset, act == "home", Modifier.weight(1f)) {
                            controller.runDirectStep(RobotSkillStep.Preset("home"), "home")
                        }
                        SmallActionButton(s.actFwd300, controller.canUseDpad(), act == "f300", Modifier.weight(1f)) {
                            controller.showConsoleSheet = false
                            controller.runDirectStep(RobotSkillStep.MoveForward(300), "f300")
                        }
                        SmallActionButton(s.actBack200, controller.canUseDpad(), act == "b200", Modifier.weight(1f)) {
                            controller.showConsoleSheet = false
                            controller.runDirectStep(RobotSkillStep.MoveBackward(200), "b200")
                        }
                    }
                    HorizontalDivider(color = XiaoColors.GlassRimSoft)
                    SwitchRow(
                        title = s.wheelsLifted,
                        subtitle = s.wheelsLiftedDesc,
                        checked = controller.lifted, accent = XiaoColors.EyeAmber, enabled = !controller.busy
                    ) { controller.lifted = it }
                    SmallActionButton(s.wheelTest, controller.lifted && controller.ready, false, Modifier.fillMaxWidth()) {
                        controller.runDriveTest()
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(XiaoColors.GlassDark)
                        .border(1.dp, XiaoColors.GlassRimSoft, RoundedCornerShape(18.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("${s.logsTitle} (${controller.trace.size})", color = XiaoColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        if (controller.trace.isNotEmpty()) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = s.clear, tint = XiaoColors.TextMuted, modifier = Modifier.size(18.dp).clickable { controller.clearLogs() })
                        }
                    }
                    if (controller.trace.isEmpty()) Text(s.logsEmpty, color = XiaoColors.TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    else controller.trace.forEach { line ->
                        Text(line, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = when { line.startsWith("<") -> XiaoColors.AccentLive; line.startsWith("!") || line.contains("err") -> XiaoColors.AccentDangerSoft; else -> XiaoColors.TextSecondary })
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (controller.consoleTab == 0) {
            Button(
                onClick = { controller.persistConfig(silent = false) },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = XiaoColors.TextPrimary, contentColor = XiaoColors.TextOnLight),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(s.saveSettings, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, icon: ImageVector, iconTint: Color, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(XiaoColors.CardSurface)
            .border(1.dp, XiaoColors.GlassRimSoft, RoundedCornerShape(18.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(24.dp).clip(RoundedCornerShape(7.dp)).background(iconTint.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
            }
            Text(title, color = XiaoColors.TextPrimary.copy(alpha = 0.90f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        content()
    }
}

@Composable
private fun ChoicePill(label: String, selected: Boolean, accent: Color, bg: Color, rim: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier.height(42.dp).clip(RoundedCornerShape(12.dp))
            .background(if (selected) bg else XiaoColors.GlassDark)
            .border(1.dp, if (selected) rim else XiaoColors.GlassRimSoft, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(if (selected) accent else XiaoColors.TextMuted))
        Text(label, color = if (selected) XiaoColors.TextPrimary else XiaoColors.TextSecondary, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}

@Composable
private fun IconSwitchRow(icon: ImageVector, iconTint: Color, title: String, subtitle: String, checked: Boolean, accent: Color, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(iconTint.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = XiaoColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = XiaoColors.TextMuted, fontSize = 10.sp, maxLines = 2)
        }
        DarkSwitch(checked, accent, true, onCheckedChange)
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, accent: Color, enabled: Boolean = true, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = XiaoColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = XiaoColors.TextMuted, fontSize = 10.sp, maxLines = 2)
        }
        DarkSwitch(checked, accent, enabled, onCheckedChange)
    }
}

@Composable
private fun DarkSwitch(checked: Boolean, accent: Color, enabled: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White, checkedTrackColor = accent, checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = Color(0xFF9AA5BA), uncheckedTrackColor = Color(0xFF202736), uncheckedBorderColor = Color(0x33FFFFFF),
            disabledUncheckedThumbColor = Color(0xFF5D6678), disabledUncheckedTrackColor = Color(0xFF171C27)
        )
    )
}

@Composable
private fun DpadButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    active: Boolean,
    onPressStart: () -> Unit,
    onPressEnd: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed || active) 0.91f else 1f, spring(stiffness = 700f), label = "dpad_s")
    DisposableEffect(enabled) {
        onDispose {
            if (pressed) {
                pressed = false
                onPressEnd()
            }
        }
    }
    Box(
        modifier = Modifier
            .size(width = 78.dp, height = 54.dp)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(when { active || pressed -> XiaoColors.AccentLiveGlass; enabled -> XiaoColors.CardElevated; else -> XiaoColors.GlassDark })
            .border(1.2.dp, when { active || pressed -> XiaoColors.AccentLiveRim; enabled -> XiaoColors.GlassRimTop; else -> XiaoColors.GlassRimSoft }, RoundedCornerShape(16.dp))
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPressStart()
                    try {
                        waitForUpOrCancellation()
                    } finally {
                        pressed = false
                        onPressEnd()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = when { active || pressed -> XiaoColors.AccentLive; enabled -> XiaoColors.TextPrimary; else -> XiaoColors.TextMuted }, modifier = Modifier.size(23.dp))
    }
}

@Composable
private fun DarkInputField(label: String, value: String, placeholder: String, password: Boolean = false, onChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = XiaoColors.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        Box(
            modifier = Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(12.dp)).background(XiaoColors.GlassDark)
                .border(1.dp, XiaoColors.GlassRimSoft, RoundedCornerShape(12.dp)).padding(horizontal = 13.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) Text(
                placeholder,
                color = XiaoColors.TextMuted,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            BasicTextField(
                value = value, onValueChange = onChange, singleLine = true,
                textStyle = TextStyle(color = XiaoColors.TextPrimary, fontSize = 13.sp),
                cursorBrush = SolidColor(XiaoColors.EyeCyan),
                visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ActionRow(items: List<Triple<String, String, () -> Unit>>, enabled: Boolean, activeTag: String?) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (label, tag, action) ->
            SmallActionButton(label, enabled, activeTag == tag, Modifier.weight(1f), action)
        }
    }
}

@Composable
private fun SmallActionButton(label: String, enabled: Boolean, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, spring(stiffness = 700f), label = "btn_s")
    Box(
        modifier = modifier
            .height(44.dp)
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .background(when { active -> XiaoColors.AccentLiveGlass; enabled -> XiaoColors.CardElevated; else -> XiaoColors.GlassDark })
            .border(1.dp, when { active -> XiaoColors.AccentLiveRim; enabled -> XiaoColors.GlassRimTop; else -> XiaoColors.GlassRimSoft }, RoundedCornerShape(12.dp))
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = when { active -> XiaoColors.AccentLive; enabled -> XiaoColors.TextPrimary; else -> XiaoColors.TextMuted }, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
