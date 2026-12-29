package com.ayproject.xiaorobotphone.robot

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothStatusCodes
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.ayproject.xiaorobotphone.agent.ExecutedStepSummary
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import java.util.ArrayDeque
import java.util.UUID

enum class ActionState {
    ACCEPTED, COMPLETED, REJECTED, CANCELLED, TIMED_OUT, FAILED, UNKNOWN
}

data class ActionOutcome(
    val state: ActionState,
    val seq: Int,
    val code: Int? = null,
    val measuredMm: Double? = null,
    val measuredDeg: Double? = null,
    val rawFrame: String? = null,
    val message: String
)

data class StepProgress(
    val index: Int,
    val total: Int,
    val description: String,
    val outcome: ActionOutcome
)

data class PlanExecutionReport(
    val ok: Boolean,
    val completedSteps: Int,
    val totalSteps: Int,
    val cancelled: Boolean,
    val failedStepDesc: String? = null,
    val reason: String,
    val steps: List<ExecutedStepSummary>
)

interface RobotClientCallbacks {
    fun onStatus(status: String)
    fun onLog(line: String)
    fun onReady(ready: Boolean, capabilities: RobotCapabilities, reason: String? = null)
    fun onBusy(busy: Boolean, stopping: Boolean)
    fun onTelemetry(telemetry: RobotTelemetry) {}
    fun onStepProgress(progress: StepProgress) {}
}

/**
 * Android BLE GATT central matching Sticky V1 + M1 + M2 protocol 1:1 with HarmonyOS.
 * Uses serialized GATT write queue, local-priority STOP (2400 ms timeout), and Q polling
 * paused strictly while busy/stopping.
 */
@SuppressLint("MissingPermission")
class StickyRobotClient(
    private val context: Context,
    private val callbacks: RobotClientCallbacks
) {
    private val tag = "XiaoRobotBle"
    private val serviceUuid = UUID.fromString(RobotProtocol.SERVICE_UUID)
    private val valueUuid = UUID.fromString(RobotProtocol.VALUE_UUID)
    private val cccdUuid = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
    private val mainHandler = Handler(Looper.getMainLooper())

    private var gatt: BluetoothGatt? = null
    private var characteristic: BluetoothGattCharacteristic? = null

    private data class QueuedWrite(
        val frame: String,
        val expectedSeq: Int?,
        val session: Int,
        val silent: Boolean,
        val deferred: CompletableDeferred<Boolean>
    )

    private val writeQueue = ArrayDeque<QueuedWrite>()
    private var writeInFlight: QueuedWrite? = null
    private var descriptorDeferred: CompletableDeferred<Boolean>? = null

    private var replyTimeoutRunnable: Runnable? = null
    private var capTimeoutRunnable: Runnable? = null
    private var heartbeatRunnable: Runnable? = null
    private var telemetryRunnable: Runnable? = null

    @Volatile private var sessionId = 0
    @Volatile private var sequence = 0
    @Volatile private var pendingSeq = 0
    @Volatile private var connecting = false
    @Volatile private var queryingCaps = false
    @Volatile private var ready = false
    @Volatile private var busy = false
    @Volatile private var stopping = false
    @Volatile private var driving = false
    @Volatile private var driveEpoch = 0
    @Volatile private var pendingDrive: Pair<Int, Int>? = null
    @Volatile private var planCancelled = false
    @Volatile private var capabilities: RobotCapabilities = RobotProtocol.v1FallbackCapabilities()
    @Volatile private var lastTelemetry: RobotTelemetry? = null

    private var activeDeferred: CompletableDeferred<ActionOutcome>? = null
    private var activeOnAccepted: (() -> Unit)? = null
    private var activeIsMove = false
    private var activeIsTurn = false

    fun isReady(): Boolean = ready
    fun isBusy(): Boolean = busy
    fun isStopping(): Boolean = stopping
    fun getCapabilities(): RobotCapabilities = capabilities
    fun getTelemetry(): RobotTelemetry? = lastTelemetry

    private fun postMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block()
        else mainHandler.post(block)
    }

    private fun emitLog(line: String) {
        Log.i(tag, line)
        postMain { callbacks.onLog(line) }
    }

    private fun clearTimers() {
        replyTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        capTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        heartbeatRunnable?.let { mainHandler.removeCallbacks(it) }
        telemetryRunnable?.let { mainHandler.removeCallbacks(it) }
        replyTimeoutRunnable = null
        capTimeoutRunnable = null
        heartbeatRunnable = null
        telemetryRunnable = null
    }

    private fun resolvePending(outcome: ActionOutcome) {
        val d = activeDeferred
        activeDeferred = null
        activeOnAccepted = null
        activeIsMove = false
        activeIsTurn = false
        d?.complete(outcome)
    }

    private fun clearWriteQueue() {
        writeInFlight?.deferred?.complete(false)
        writeInFlight = null
        while (writeQueue.isNotEmpty()) {
            writeQueue.removeFirst().deferred.complete(false)
        }
        descriptorDeferred?.complete(false)
        descriptorDeferred = null
    }

    fun connect(device: BluetoothDevice, displayName: String) {
        disconnect("重连前重置会话")
        sessionId += 1
        val mySession = sessionId
        connecting = true
        queryingCaps = false
        sequence = 0
        capabilities = RobotProtocol.v1FallbackCapabilities()
        postMain { callbacks.onStatus("正在连接 $displayName") }

        val timeout = Runnable {
            if (sessionId == mySession) disconnect("连接或 V1 握手超时")
        }
        replyTimeoutRunnable = timeout
        mainHandler.postDelayed(timeout, 9000)

        try {
            val g = device.connectGatt(context, false, createGattCallback(mySession), BluetoothDevice.TRANSPORT_LE)
            gatt = g
            if (g == null) {
                disconnect("连接创建失败")
            }
        } catch (e: Exception) {
            emitLog("connect err: ${e.javaClass.simpleName}")
            disconnect("连接失败")
        }
    }

    private fun createGattCallback(mySession: Int) = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            postMain {
                if (sessionId != mySession || g !== gatt) return@postMain
                if (status != BluetoothGatt.GATT_SUCCESS && newState != BluetoothProfile.STATE_CONNECTED) {
                    disconnect("BLE 断开 (status=$status)")
                    return@postMain
                }
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    emitLog("* GATT connected, discovering services")
                    if (!g.discoverServices()) {
                        disconnect("服务发现启动失败")
                    }
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    disconnect("BLE 已断开")
                }
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            postMain {
                if (sessionId != mySession || g !== gatt) return@postMain
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    disconnect("服务发现失败 ($status)")
                    return@postMain
                }
                val service = g.getService(serviceUuid)
                val ch = service?.getCharacteristic(valueUuid)
                if (ch == null) {
                    disconnect("未找到 Sticky 机器人特征值")
                    return@postMain
                }
                characteristic = ch
                if (!g.setCharacteristicNotification(ch, true)) {
                    disconnect("开启通知失败")
                    return@postMain
                }
                val cccd = ch.getDescriptor(cccdUuid)
                if (cccd == null) {
                    enqueueWrite(RobotProtocol.HELLO_FRAME, null, mySession, silent = false)
                    return@postMain
                }
                val d = CompletableDeferred<Boolean>()
                descriptorDeferred = d
                val started = writeDescriptorCompat(g, cccd, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
                if (!started) {
                    descriptorDeferred = null
                    disconnect("CCCD 订阅写入失败")
                }
            }
        }

        override fun onDescriptorWrite(g: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            postMain {
                if (sessionId != mySession || g !== gatt) return@postMain
                val ok = status == BluetoothGatt.GATT_SUCCESS
                descriptorDeferred?.complete(ok)
                descriptorDeferred = null
                if (!ok) {
                    disconnect("CCCD 订阅失败 ($status)")
                    return@postMain
                }
                enqueueWrite(RobotProtocol.HELLO_FRAME, null, mySession, silent = false)
            }
        }

        override fun onCharacteristicWrite(g: BluetoothGatt, ch: BluetoothGattCharacteristic, status: Int) {
            postMain {
                if (sessionId != mySession || g !== gatt) return@postMain
                val finished = writeInFlight
                writeInFlight = null
                finished?.deferred?.complete(status == BluetoothGatt.GATT_SUCCESS)
                pumpWriteQueue()
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onCharacteristicChanged(g: BluetoothGatt, ch: BluetoothGattCharacteristic) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                val bytes = ch.value ?: return
                if (ch.uuid == valueUuid) {
                    postMain { receiveFrame(bytes, mySession) }
                }
            }
        }

        override fun onCharacteristicChanged(g: BluetoothGatt, ch: BluetoothGattCharacteristic, value: ByteArray) {
            if (ch.uuid == valueUuid) {
                postMain { receiveFrame(value, mySession) }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun writeDescriptorCompat(g: BluetoothGatt, d: BluetoothGattDescriptor, value: ByteArray): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            g.writeDescriptor(d, value) == BluetoothStatusCodes.SUCCESS
        } else {
            d.value = value
            g.writeDescriptor(d)
        }

    @Suppress("DEPRECATION")
    private fun writeCharCompat(g: BluetoothGatt, ch: BluetoothGattCharacteristic, value: ByteArray): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            g.writeCharacteristic(ch, value, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) == BluetoothStatusCodes.SUCCESS
        } else {
            ch.value = value
            ch.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
            g.writeCharacteristic(ch)
        }

    private fun enqueueWrite(
        frame: String,
        expectedSeq: Int?,
        mySession: Int,
        silent: Boolean,
        front: Boolean = false
    ): CompletableDeferred<Boolean> {
        val d = CompletableDeferred<Boolean>()
        if (sessionId != mySession || gatt == null || characteristic == null) {
            d.complete(false)
            return d
        }
        val item = QueuedWrite(frame, expectedSeq, mySession, silent, d)
        if (front) writeQueue.addFirst(item) else writeQueue.addLast(item)
        pumpWriteQueue()
        return d
    }

    private fun pumpWriteQueue() {
        if (writeInFlight != null) return
        val g = gatt ?: run {
            clearWriteQueue()
            return
        }
        val ch = characteristic ?: run {
            clearWriteQueue()
            return
        }
        while (writeQueue.isNotEmpty()) {
            val next = writeQueue.removeFirst()
            if (next.session != sessionId || (next.expectedSeq != null && next.expectedSeq != pendingSeq)) {
                next.deferred.complete(false)
                continue
            }
            val bytes = next.frame.toByteArray(Charsets.US_ASCII)
            if (!next.silent) emitLog("> ${next.frame}")
            writeInFlight = next
            val started = try {
                writeCharCompat(g, ch, bytes)
            } catch (e: Exception) {
                emitLog("write exc: ${e.javaClass.simpleName}")
                false
            }
            if (!started) {
                writeInFlight = null
                next.deferred.complete(false)
                if (!next.silent) {
                    disconnect("写入失败，BLE 已关闭")
                    return
                }
                continue
            }
            return
        }
    }

    private fun finalizeReady(caps: RobotCapabilities) {
        capTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        capTimeoutRunnable = null
        queryingCaps = false
        connecting = false
        ready = true
        capabilities = caps
        val label = when {
            caps.hasArmPose && caps.hasTelemetry -> "V1+M2 (全原语+遥测)"
            caps.hasDistanceMove && caps.hasTurnDeg -> "V1+M1 (DM,TD,WV)"
            else -> "Sticky V1 (仅预设)"
        }
        postMain {
            callbacks.onReady(true, caps)
            callbacks.onStatus("已连接 · $label")
        }
        if (caps.hasTelemetry) {
            telemetryRunnable?.let { mainHandler.removeCallbacks(it) }
            val poll = object : Runnable {
                override fun run() {
                    if (ready && !busy && !stopping && writeInFlight == null) {
                        enqueueWrite(RobotProtocol.TELEMETRY_QUERY_FRAME, null, sessionId, silent = true)
                    }
                    if (ready) mainHandler.postDelayed(this, 2500)
                }
            }
            telemetryRunnable = poll
            mainHandler.post(poll)
        }
    }

    private fun receiveFrame(bytes: ByteArray, mySession: Int) {
        if (sessionId != mySession) return
        val raw = bytes.toString(Charsets.US_ASCII)
        val parsed = RobotProtocol.parseFrame(raw)
        // A peripheral can send arbitrary text. Trace only known numeric reply fields.
        when (parsed) {
            is ParsedFrame.Ack -> emitLog("< K|${parsed.seq}")
            is ParsedFrame.Finish -> emitLog("< F|${parsed.seq}|${parsed.code}")
            is ParsedFrame.Error -> emitLog("< E|${parsed.seq}|${parsed.code}")
            is ParsedFrame.Telemetry -> Unit
            else -> emitLog("< ${parsed.javaClass.simpleName} bytes=${bytes.size}")
        }

        if (parsed is ParsedFrame.Version && connecting) {
            replyTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
            replyTimeoutRunnable = null
            if (parsed.version != "1") {
                disconnect("协议版本不兼容: ${parsed.version}")
                return
            }
            queryingCaps = true
            val capTimeout = Runnable {
                if (sessionId == mySession && queryingCaps) {
                    finalizeReady(RobotProtocol.v1FallbackCapabilities())
                }
            }
            capTimeoutRunnable = capTimeout
            mainHandler.postDelayed(capTimeout, 1000)
            enqueueWrite(RobotProtocol.CAP_QUERY_FRAME, null, mySession, silent = false)
            return
        }

        if (queryingCaps) {
            if (parsed is ParsedFrame.Capabilities) {
                finalizeReady(parsed.capabilities)
                return
            }
            if (parsed is ParsedFrame.Error && parsed.seq == 0) {
                finalizeReady(RobotProtocol.v1FallbackCapabilities())
                return
            }
        }

        if (parsed is ParsedFrame.Telemetry) {
            lastTelemetry = parsed.telemetry
            callbacks.onTelemetry(parsed.telemetry)
            return
        }

        if (!busy) return

        if (parsed is ParsedFrame.Ack && parsed.seq == pendingSeq) {
            val cb = activeOnAccepted
            activeOnAccepted = null
            cb?.invoke()
            return
        }

        val outcome = terminalOutcome(parsed, pendingSeq, raw, activeIsMove, activeIsTurn) ?: return

        replyTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        heartbeatRunnable?.let { mainHandler.removeCallbacks(it) }
        replyTimeoutRunnable = null
        heartbeatRunnable = null

        val wasStopping = stopping
        val wasDriving = driving
        val wasMove = activeIsMove
        val wasTurn = activeIsTurn

        busy = false
        stopping = false
        driving = false
        pendingSeq = 0
        callbacks.onBusy(false, false)

        val complete = outcome.state == ActionState.COMPLETED
        when {
            wasStopping -> {
                callbacks.onStatus(if (complete) "停车已确认" else "停车未确认")
                if (!complete) {
                    pendingDrive = null
                    disconnect("停车未确认，BLE 已关闭")
                    return
                }
                val queued = pendingDrive
                pendingDrive = null
                if (queued != null && ready) {
                    resolvePending(outcome)
                    startContinuousDrive(queued.first, queued.second)
                    return
                }
            }
            wasDriving -> callbacks.onStatus("遥控结束")
            wasMove && outcome.measuredMm != null ->
                callbacks.onStatus("移动${outcome.message} · 实测 ${outcome.measuredMm} mm")
            wasTurn && outcome.measuredDeg != null ->
                callbacks.onStatus("转向${outcome.message} · 实测 ${outcome.measuredDeg}°")
            else -> callbacks.onStatus(if (complete) "动作完成" else "动作结束 · $raw")
        }
        resolvePending(outcome)
    }

    suspend fun executeStep(step: RobotSkillStep, onAccepted: (() -> Unit)? = null): ActionOutcome {
        return when (step) {
            is RobotSkillStep.MoveForward -> {
                val timeoutMs = (kotlin.math.abs(step.distanceMm) * 20L + 4500L).coerceIn(5500L, 22000L)
                sendSingleAction(
                    { seq -> RobotProtocol.buildMoveMmFrame(seq, step.distanceMm) },
                    "执行前进 ${step.distanceMm} mm", timeoutMs, isMove = true, isTurn = false,
                    withLeaseHeartbeat = true, onAccepted = onAccepted
                )
            }
            is RobotSkillStep.MoveBackward -> {
                val timeoutMs = (kotlin.math.abs(step.distanceMm) * 20L + 4500L).coerceIn(5500L, 22000L)
                sendSingleAction(
                    { seq -> RobotProtocol.buildMoveMmFrame(seq, -step.distanceMm) },
                    "执行后退 ${step.distanceMm} mm", timeoutMs, isMove = true, isTurn = false,
                    withLeaseHeartbeat = true, onAccepted = onAccepted
                )
            }
            is RobotSkillStep.Rotate -> {
                val timeoutMs = (step.angleDeg * 50L + 4500L).coerceIn(5500L, 17000L)
                val label = if (step.direction == TurnDirection.LEFT) "左转" else "右转"
                sendSingleAction(
                    { seq -> RobotProtocol.buildTurnDegFrame(seq, step.direction, step.angleDeg) },
                    "执行$label ${step.angleDeg}°", timeoutMs, isMove = false, isTurn = true,
                    withLeaseHeartbeat = true, onAccepted = onAccepted
                )
            }
            is RobotSkillStep.ArmPose -> {
                // Carrier servo 2 (LEFT) is inverted: 0=down, 180=up -> servo = 180 - leftDeg
                val leftServo = 180 - step.leftDeg
                val rightServo = step.rightDeg
                val timeoutMs = (step.durationMs + 2500L).coerceAtLeast(3000L)
                sendSingleAction(
                    { seq -> RobotProtocol.buildArmPoseFrame(seq, leftServo, rightServo, step.durationMs) },
                    "摆臂 L${step.leftDeg}°/R${step.rightDeg}°", timeoutMs,
                    isMove = false, isTurn = false, withLeaseHeartbeat = false, onAccepted = onAccepted
                )
            }
            is RobotSkillStep.Preset -> {
                val (actionId, timeoutMs, label) = when (step.name) {
                    "handshake" -> Triple(RobotProtocol.ACTION_HANDSHAKE, 9500L, "握手")
                    "open_arms" -> Triple(RobotProtocol.ACTION_OPEN_ARMS, 9500L, "张开双臂")
                    "home" -> Triple(RobotProtocol.ACTION_HOME, 9500L, "收臂复位")
                    "greeting" -> Triple(RobotProtocol.ACTION_GREETING, 9500L, "打招呼")
                    "spin" -> Triple(RobotProtocol.ACTION_SPIN, 18000L, "转圈")
                    "dance" -> Triple(RobotProtocol.ACTION_DANCE, 42000L, "跳舞")
                    else -> Triple(RobotProtocol.ACTION_WAVE, 9500L, "挥手")
                }
                sendSingleAction(
                    { seq -> RobotProtocol.buildActionFrame(seq, actionId) },
                    "执行$label", timeoutMs, isMove = false, isTurn = false,
                    withLeaseHeartbeat = false, onAccepted = onAccepted
                )
            }
        }
    }

    suspend fun runPlan(
        steps: List<RobotSkillStep>,
        onFirstStepAccepted: (() -> Unit)? = null
    ): PlanExecutionReport {
        if (!ready) {
            emitLog("! runPlan rejected: BLE not ready")
            return PlanExecutionReport(false, 0, steps.size, false, reason = "未连接小车", steps = emptyList())
        }
        if (busy) {
            emitLog("! runPlan rejected: robot busy")
            return PlanExecutionReport(false, 0, steps.size, false, reason = "小车正忙，请稍候或先急停", steps = emptyList())
        }
        val check = validatePlan(steps, capabilities)
        if (!check.valid) {
            val reason = check.reason ?: "计划非法"
            postMain { callbacks.onStatus("计划校验拒绝：$reason") }
            emitLog("! plan rejected")
            return PlanExecutionReport(false, 0, steps.size, false, reason = reason, steps = emptyList())
        }

        planCancelled = false
        val summaries = mutableListOf<ExecutedStepSummary>()
        var completed = 0
        for (i in steps.indices) {
            if (planCancelled) {
                return PlanExecutionReport(false, completed, steps.size, true, reason = "已取消", steps = summaries)
            }
            if (!ready) {
                return PlanExecutionReport(false, completed, steps.size, false, reason = "执行前 BLE 已断开", steps = summaries)
            }
            val step = steps[i]
            val desc = describeStep(step)
            emitLog("* step ${i + 1}/${steps.size}: $desc")
            val outcome = executeStep(step, if (i == 0) onFirstStepAccepted else null)
            val isOk = outcome.state == ActionState.COMPLETED
            summaries.add(ExecutedStepSummary(desc, isOk, outcome.message, outcome.measuredMm, outcome.measuredDeg))
            postMain { callbacks.onStepProgress(StepProgress(i, steps.size, desc, outcome)) }
            if (!isOk) {
                val isCancelled = outcome.state == ActionState.CANCELLED || planCancelled
                if (!isCancelled) {
                    postMain { callbacks.onStatus("计划中止于第 ${i + 1} 步（$desc）：${outcome.message}") }
                }
                return PlanExecutionReport(false, completed, steps.size, isCancelled, desc, outcome.message, summaries)
            }
            completed++
        }
        postMain { callbacks.onStatus("计划完成（共 ${steps.size} 步）") }
        return PlanExecutionReport(true, completed, steps.size, false, reason = "完成", steps = summaries)
    }

    private suspend fun sendSingleAction(
        buildFrame: (Int) -> String,
        statusText: String,
        timeoutMs: Long,
        isMove: Boolean,
        isTurn: Boolean,
        withLeaseHeartbeat: Boolean,
        onAccepted: (() -> Unit)?
    ): ActionOutcome {
        if (!ready || busy) {
            return ActionOutcome(ActionState.REJECTED, 0, message = if (!ready) "未连接小车" else "小车正忙")
        }
        val mySession = sessionId
        val deferred = CompletableDeferred<ActionOutcome>()
        val seq = RobotProtocol.nextSequence(sequence)
        sequence = seq

        postMain {
            replyTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
            heartbeatRunnable?.let { mainHandler.removeCallbacks(it) }
            pendingSeq = seq
            busy = true
            stopping = false
            driving = false
            activeIsMove = isMove
            activeIsTurn = isTurn
            activeOnAccepted = onAccepted
            activeDeferred = deferred
            callbacks.onBusy(true, false)
            callbacks.onStatus(statusText)

            val deadline = ReplyDeadline(mySession, seq)
            val timeout = Runnable {
                if (deadline.isCurrent(sessionId, pendingSeq, busy)) {
                    disconnect("动作终态超时，BLE 已关闭")
                }
            }
            replyTimeoutRunnable = timeout
            mainHandler.postDelayed(timeout, timeoutMs)

            enqueueWrite(buildFrame(seq), seq, mySession, silent = false)
            if (withLeaseHeartbeat) {
                val hb = object : Runnable {
                    override fun run() {
                        if (sessionId != mySession || pendingSeq != seq || !busy || stopping) return
                        enqueueWrite(RobotProtocol.buildPingFrame(seq), seq, mySession, silent = false)
                        mainHandler.postDelayed(this, RobotProtocol.MEASURED_HEARTBEAT_MS)
                    }
                }
                heartbeatRunnable = hb
                mainHandler.postDelayed(hb, RobotProtocol.MEASURED_HEARTBEAT_MS)
            }
        }
        return deferred.await()
    }

    fun stop() {
        planCancelled = true
        postMain {
            if (!ready || stopping) return@postMain
            val mySession = sessionId
            replyTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
            heartbeatRunnable?.let { mainHandler.removeCallbacks(it) }
            replyTimeoutRunnable = null
            heartbeatRunnable = null
            // Cancel any queued non-stop commands immediately.
            while (writeQueue.isNotEmpty()) {
                writeQueue.removeFirst().deferred.complete(false)
            }
            resolvePending(ActionOutcome(ActionState.CANCELLED, pendingSeq, message = "本地 STOP 取消"))

            busy = true
            stopping = true
            driving = false
            val seq = RobotProtocol.nextSequence(sequence)
            sequence = seq
            pendingSeq = seq
            callbacks.onBusy(true, true)
            callbacks.onStatus("等待停车回执")

            // Headroom above sticky_remote.c worst-case sequential cancel (3 * 500 ms = 1500 ms).
            val deadline = ReplyDeadline(mySession, seq)
            val timeout = Runnable {
                if (deadline.isCurrent(sessionId, pendingSeq, busy)) {
                    disconnect("停车未确认，BLE 已关闭")
                }
            }
            replyTimeoutRunnable = timeout
            mainHandler.postDelayed(timeout, 2400)
            enqueueWrite(RobotProtocol.buildStopFrame(seq), seq, mySession, silent = false, front = true)
        }
    }

    suspend fun driveTest() {
        if (!ready || busy) return
        val mySession = sessionId
        val seq = RobotProtocol.nextSequence(sequence)
        sequence = seq
        postMain {
            pendingSeq = seq
            busy = true
            stopping = false
            driving = true
            callbacks.onBusy(true, false)
            callbacks.onStatus("架空试转中")
            val deadline = ReplyDeadline(mySession, seq)
            val timeout = Runnable {
                if (deadline.isCurrent(sessionId, pendingSeq, busy)) stop()
            }
            replyTimeoutRunnable = timeout
            mainHandler.postDelayed(timeout, 2000)
        }
        while (sessionId == mySession && pendingSeq == seq && busy && !stopping) {
            val d = enqueueWrite(RobotProtocol.buildDriveFrame(seq, 70, 70), seq, mySession, silent = false)
            withTimeoutOrNull(500) { d.await() }
            delay(RobotProtocol.DRIVE_HEARTBEAT_MS)
        }
    }

    fun startContinuousDrive(left: Int, right: Int) {
        val l = left.coerceIn(-90, 90)
        val r = right.coerceIn(-90, 90)
        if (l == 0 && r == 0) {
            stopContinuousDrive()
            return
        }
        if (!ready) return
        val mySession = sessionId
        val myEpoch = ++driveEpoch
        postMain {
            if (sessionId != mySession || driveEpoch != myEpoch || !ready) return@postMain
            if (busy || stopping) {
                pendingDrive = l to r
                if (!stopping) stop()
                return@postMain
            }
            pendingDrive = null
            val seq = RobotProtocol.nextSequence(sequence)
            sequence = seq
            pendingSeq = seq
            busy = true
            stopping = false
            driving = true
            callbacks.onBusy(true, false)
            callbacks.onStatus("连续遥控中")

            // Safety cap (15 s max per continuous press) in case UI misses release.
            val deadline = ReplyDeadline(mySession, seq)
            val timeout = Runnable {
                if (deadline.isCurrent(sessionId, pendingSeq, busy) && driveEpoch == myEpoch) {
                    stopContinuousDrive()
                }
            }
            replyTimeoutRunnable = timeout
            mainHandler.postDelayed(timeout, 15_000L)

            fun sendPulse() {
                if (sessionId != mySession || driveEpoch != myEpoch || pendingSeq != seq || !busy || !driving || stopping) return
                // Avoid stacking duplicate drive heartbeats if BLE write latency spikes.
                val hasQueuedDrive = writeQueue.any { it.expectedSeq == seq && it.frame.startsWith("D|") }
                if (!hasQueuedDrive) {
                    enqueueWrite(RobotProtocol.buildDriveFrame(seq, l, r), seq, mySession, silent = true)
                }
                val next = Runnable { sendPulse() }
                heartbeatRunnable = next
                mainHandler.postDelayed(next, RobotProtocol.DRIVE_HEARTBEAT_MS)
            }
            sendPulse()
        }
    }

    fun cancelPendingDrive() {
        driveEpoch += 1
        pendingDrive = null
    }

    fun stopContinuousDrive() {
        driveEpoch += 1
        pendingDrive = null
        postMain {
            heartbeatRunnable?.let { mainHandler.removeCallbacks(it) }
            heartbeatRunnable = null
            if (driving && ready) {
                stop()
            }
        }
    }

    fun disconnect(message: String) {
        planCancelled = true
        driveEpoch += 1
        pendingDrive = null
        sessionId += 1
        val g = gatt
        gatt = null
        characteristic = null
        clearTimers()
        clearWriteQueue()
        connecting = false
        queryingCaps = false
        ready = false
        busy = false
        stopping = false
        driving = false
        pendingSeq = 0
        capabilities = RobotProtocol.v1FallbackCapabilities()
        lastTelemetry = null
        resolvePending(ActionOutcome(ActionState.UNKNOWN, 0, message = message))
        postMain {
            callbacks.onBusy(false, false)
            callbacks.onReady(false, capabilities, message)
            callbacks.onStatus(message)
        }
        if (g != null) {
            try { g.disconnect() } catch (_: Exception) {}
            try { g.close() } catch (_: Exception) {}
        }
    }
}
