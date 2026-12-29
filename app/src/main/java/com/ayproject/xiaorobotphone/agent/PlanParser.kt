package com.ayproject.xiaorobotphone.agent

import com.ayproject.xiaorobotphone.robot.RobotCapabilities
import com.ayproject.xiaorobotphone.robot.RobotSkillStep
import com.ayproject.xiaorobotphone.robot.TurnDirection
import com.ayproject.xiaorobotphone.robot.VALID_PRESETS
import com.ayproject.xiaorobotphone.robot.validatePlan
import org.json.JSONObject
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private val VALID_MOODS = setOf("happy", "excited", "shy", "curious", "proud", "playful", "calm", "sorry", "surprised")

enum class VisionIntent { NONE, FRONT, BACK, CURRENT }
enum class CameraSwitchCommand { NONE, FRONT, BACK }

fun isIdentityQuestion(input: String): Boolean {
    val clean = input.trim().lowercase().replace(Regex("[，,。！!？?~、'’\\s]"), "")
    if (clean.isEmpty() || clean.length > 32) return false
    val zhHit = listOf("你是谁", "你叫什么", "你叫啥", "你是什么", "自我介绍", "介绍一下自己", "介绍下自己", "介绍一下你", "你来自哪", "你是哪个").any { clean.contains(it) }
    val enHit = listOf("whoareyou", "whatareyou", "whatisyourname", "whatsyourname", "introduceyourself", "tellmeaboutyourself", "whor", "yourname").any { clean.contains(it) }
    val jaHit = listOf("あなたは誰", "誰ですか", "名前は", "自己紹介").any { clean.contains(it) }
    val esHit = listOf("quiéneres", "quieneres", "cómosellama", "cómotellamas", "comotellamas", "presentate", "preséntate").any { clean.contains(it) }
    val koHit = listOf("누구야", "누구니", "누구세요", "이름이뭐", "자기소개").any { clean.contains(it) }
    val deHit = listOf("werbistdu", "wieheißtdu", "wieheisstdu", "stelldichvor").any { clean.contains(it) }
    return zhHit || enHit || jaHit || esHit || koHit || deHit
}

fun identityReply(isEn: Boolean): String = identityReply(if (isEn) AppLanguage.EN else AppLanguage.ZH)

fun identityReply(lang: AppLanguage): String = when (lang) {
    AppLanguage.ZH -> "我是 Spark，一只 XIAO Robot 桌面宠物！安卓旧手机是我的大脑，XIAO Robot Kit 是我的身体。"
    AppLanguage.EN -> "I'm Spark, a XIAO Robot desktop pet! An old Android phone is my brain, and XIAO Robot Kit is my body."
    AppLanguage.JA -> "僕は Spark、XIAO Robot のデスクトップペットです！古い Android スマホが頭脳で、XIAO Robot Kit が体だよ。"
    AppLanguage.ES -> "¡Soy Spark, una mascota de escritorio XIAO Robot! Un teléfono Android antiguo es mi cerebro y XIAO Robot Kit es mi cuerpo."
    AppLanguage.KO -> "저는 Spark, XIAO Robot 데스크톱 펫이에요! 오래된 안드로이드 폰이 제 두뇌고, XIAO Robot Kit이 제 몸이에요."
    AppLanguage.DE -> "Ich bin Spark, ein XIAO Robot Desktop-Begleiter! Ein altes Android-Handy ist mein Gehirn und das XIAO Robot Kit mein Körper."
}

fun isDeliverScrewdriverCommand(input: String): Boolean {
    val clean = input.trim().lowercase().replace(Regex("[，,。！!？?~、'’\\s]"), "")
    if (clean.isEmpty() || clean.length > 44) return false
    val zh = clean.contains("螺丝刀") &&
        listOf("拿", "递", "送", "给", "带", "取").any { clean.contains(it) }
    val en = clean.contains("screwdriver") &&
        listOf("bring", "hand", "pass", "fetch", "get", "give", "deliver").any { clean.contains(it) }
    val ja = clean.contains("ドライバー") && listOf("持", "渡", "取", "ちょうだい").any { clean.contains(it) }
    val es = clean.contains("destornillador") && listOf("trae", "pasa", "dame", "lleva").any { clean.contains(it) }
    val ko = clean.contains("드라이버") && listOf("가져", "줘", "건네").any { clean.contains(it) }
    val de = clean.contains("schraubendreher") && listOf("bring", "gib", "reich", "hol").any { clean.contains(it) }
    return zh || en || ja || es || ko || de
}

fun deliverScrewdriverReply(isEn: Boolean): String = deliverScrewdriverReply(if (isEn) AppLanguage.EN else AppLanguage.ZH)

fun deliverScrewdriverReply(lang: AppLanguage): String = when (lang) {
    AppLanguage.ZH -> "收到，马上把螺丝刀给您送过来。"
    AppLanguage.EN -> "Right away. Bringing your screwdriver now."
    AppLanguage.JA -> "了解！ドライバーを持っていきますね。"
    AppLanguage.ES -> "Enseguida. Te llevo el destornillador ahora."
    AppLanguage.KO -> "알겠어요! 드라이버를 바로 가져다드릴게요."
    AppLanguage.DE -> "Sofort! Ich bringe dir den Schraubendreher."
}

data class WakeMatchResult(val matched: Boolean, val remainder: String = "")

private val WAKE_PREFIX_REGEX = Regex(
    "^(?:(?:hey|hi|ok|hello|yo|oye|hola|hallo|안녕|やあ)[,\\s]*)?(?:spark|sparks|火种|小火种|斯帕克|思帕克|スパーク|すぱーく|스파크|chispa|funke)[,\\s，。！!、:：]*(.*)$",
    RegexOption.IGNORE_CASE
)
private val WAKE_ZH_GREET_REGEX = Regex(
    "^(?:你好|嗨|嘿|喂|哈喽)[,\\s，]*?(?:spark|火种|斯帕克|思帕克)[,\\s，。！!、:：]*(.*)$",
    RegexOption.IGNORE_CASE
)

fun matchWakeWord(input: String): WakeMatchResult {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return WakeMatchResult(false)
    WAKE_PREFIX_REGEX.find(trimmed)?.let { return WakeMatchResult(true, it.groupValues[1].trim()) }
    WAKE_ZH_GREET_REGEX.find(trimmed)?.let { return WakeMatchResult(true, it.groupValues[1].trim()) }
    val lower = trimmed.lowercase()
    val hitToken = listOf("hey spark", "hi spark", "火种", "スパーク", "すぱーく", "스파크", "oye chispa", "hallo funke").firstOrNull { lower.contains(it) }
    if (hitToken != null) {
        val after = trimmed.replace(Regex(".*?(?:hey\\s*spark|hi\\s*spark|火种|スパーク|すぱーく|스파크|oye\\s*chispa|hallo\\s*funke)[,\\s，。！!、]*", RegexOption.IGNORE_CASE), "").trim()
        return WakeMatchResult(true, after)
    }
    return WakeMatchResult(false)
}

fun isLocalStopPhrase(input: String): Boolean {
    val clean = input.trim().lowercase().replace(Regex("[，,。！!？?~、\\s]"), "")
    if (clean.isEmpty() || clean.length > 24) return false
    if (clean.contains("不要停") || clean.contains("别停") || clean.contains("不停") || clean.contains("dontstop") || clean.contains("don'tstop")) return false
    if (clean in setOf("stop", "halt", "freeze", "quiet", "shutup", "停", "停停", "等下", "等一下", "等等", "stopp", "para", "alto", "basta", "detente", "멈춰", "정지", "그만", "스톱")) return true
    val zh = listOf("停下", "停止", "急停", "别动", "不要动", "站住", "停下来", "停一下", "别跳了", "别跳", "别转了", "别转", "别走了", "别走", "暂停", "住手", "快停", "赶紧停", "马上停", "立刻停", "安静", "闭嘴").any { clean.contains(it) }
    val en = listOf("stopmoving", "stopdancing", "stopnow", "emergencystop", "holdstill", "freeze", "bequiet").any { clean.contains(it) }
    val multi = listOf("止まって", "ストップ", "やめて", "静かに", "detente", "notemuevas", "silencio", "멈춰", "움직이지마", "조용히", "stehenbleiben", "aufhören", "notstopp", "ruhe").any { clean.contains(it) }
    return zh || en || multi
}

fun detectCameraSwitchCommand(input: String): CameraSwitchCommand {
    val clean = input.trim().lowercase().replace(Regex("[，,。！!？?~、\\s]"), "")
    if (clean.isEmpty() || clean.length > 24) return CameraSwitchCommand.NONE
    if (listOf("切到后摄", "切换后摄", "切后摄", "换后摄", "换到后摄", "用后摄", "打开后摄", "切到后置", "切换后置", "换后置", "看后摄", "切换到后摄", "切到背面", "backcamera", "rearcamera", "switchtoback", "usebackcam")
            .any { clean.contains(it) }
    ) return CameraSwitchCommand.BACK
    if (listOf("切到前摄", "切换前摄", "切前摄", "换前摄", "换到前摄", "用前摄", "切回前摄", "打开前摄", "切到前置", "切换前置", "换前置", "看前摄", "切换到前摄", "换回前面", "frontcamera", "selfiecamera", "switchtofront", "usefrontcam")
            .any { clean.contains(it) }
    ) return CameraSwitchCommand.FRONT
    return CameraSwitchCommand.NONE
}

fun needsTemporalFrames(input: String): Boolean {
    val lower = input.lowercase()
    return listOf("刚才", "刚刚", "变了", "变化", "动了", "移动", "走过来", "靠近", "走远", "拿起", "放下", "拿了", "换了", "消失", "多了", "少了", "对比", "不一样", "动作", "changed", "moved", "just now", "different", "picked up", "put down")
        .any { lower.contains(it) }
}

fun detectVisionIntent(input: String): VisionIntent {
    val clean = input.trim().lowercase()
    if (clean.isEmpty()) return VisionIntent.NONE
    if (listOf("身后", "背后", "后面", "后方", "后边", "往后", "向后", "后摄", "后置", "看后面", "behind you", "back camera", "rear camera", "look back").any { clean.contains(it) })
        return VisionIntent.BACK
    if (listOf("看看我", "看我", "看到我", "看见我", "能看到我", "能看见我", "看得到我", "看得见我", "在看我", "看着我", "我手里", "手上", "我面前", "面前", "前面", "前方", "前边", "正前方", "往前看", "向前看", "前摄", "前置", "我穿", "我今天", "我帅吗", "我好看吗", "我笑了", "我长什么样", "look at me", "see me", "in front", "my hand", "wearing").any { clean.contains(it) })
        return VisionIntent.FRONT
    if (listOf("能看到", "能看见", "看得到", "看得见", "看到了吗", "看见了吗", "看得清", "这是啥", "这是什么", "那是什么", "桌上有", "桌子上", "你看看", "你看", "拍张照", "拍一张", "拍照", "看一下", "看下", "长什么样", "帮我看", "猜猜这是", "看一眼", "瞧瞧", "瞅瞅", "画面里", "镜头里", "照片里", "看到什么", "左边", "右边", "左侧", "右侧", "周围", "四周", "旁边", "环境", "这是哪", "我在哪", "what do you see", "what is this", "what's this", "take a look", "around you", "look around", "see anything").any { clean.contains(it) })
        return VisionIntent.CURRENT
    return VisionIntent.NONE
}

fun formatCameraFrameHeader(facing: CameraFacing, frameCount: Int, isEn: Boolean = false): String {
    if (isEn) {
        val seq = if (frameCount > 1) "($frameCount frames, oldest to newest)" else "(live frame)"
        return if (facing == CameraFacing.BACK) {
            "[Camera: REAR lens = directly behind robot $seq; top green ruler shows BACK(-Y), R20/0/L20, HDG; image left = robot's right, image right = robot's left; move_backward moves this way]"
        } else {
            "[Camera: FRONT lens = directly ahead / screen side $seq; top green ruler shows FRONT(+Y), L20/0/R20, HDG; image left = robot's left (user's right), image right = robot's right (user's left); move_forward moves this way]"
        }
    }
    val seq = if (frameCount > 1) "（共${frameCount}帧，按时间从先到后）" else "（当前实时帧）"
    return if (facing == CameraFacing.BACK) {
        "【画面来源：小车后摄＝小车正后方$seq；图顶部标尺标注 BACK(-Y)、R20/0/L20 与 HDG；后摄画面左侧＝小车右手边，画面右侧＝小车左手边；倒车 move_backward 会朝这个方向移动】"
    } else {
        "【画面来源：小车前摄＝小车正前方/屏幕朝向侧$seq；图顶部标尺标注 FRONT(+Y)、L20/0/R20 与 HDG；画面左侧＝小车左手边（面对你的用户右手边），画面右侧＝小车右手边（面对你的用户左手边）；前进 move_forward 会朝这个方向移动】"
    }
}

fun formatBodyStateForPrompt(bodyState: RobotBodyState, isEn: Boolean = false): String {
    if (isEn) {
        val lines = mutableListOf(
            "[Real body state - obey strictly, never fabricate success!]",
            "- BLE: ${if (bodyState.connected) "connected" else "disconnected (cannot move motors or servos!)"}",
            "- Motion: ${if (bodyState.stopping) "stopping" else if (bodyState.busy) "busy" else "idle"}",
            "- Capabilities: ${if (bodyState.capabilities.rawTokens.isNotEmpty()) bodyState.capabilities.rawTokens.joinToString(",") else "V1 presets only"}"
        )
        bodyState.telemetry?.takeIf { it.batteryMv > 0 }?.let { t ->
            lines.add("- Telemetry: ${String.format(Locale.ROOT, "%.2f", t.batteryMv / 1000.0)}V, IMU ${if (t.imuReady) "ok" else "err"}")
        }
        bodyState.lastOutcomeSummary?.takeIf { it.isNotBlank() }?.let { lines.add("- Last real outcome: ${it.trim()}") }
        when {
            bodyState.imageAttached -> lines.add("- Vision: ${bodyState.imageCount} frame(s) attached from ${if (bodyState.imageFacing == CameraFacing.BACK) "REAR" else "FRONT"} camera.")
            bodyState.imageCaptureFailed -> lines.add("- Vision: dual cameras available, capture failed this turn. Say you couldn't see clearly; NEVER say you have no camera.")
            else -> lines.add("- Vision: dual cameras available (front=forward, rear=backward), no image this turn; never say you have no camera.")
        }
        bodyState.liveSceneSummary?.takeIf { it.isNotBlank() }?.let { lines.add("- Local perception: ${it.trim()}") }
        return lines.joinToString("\n")
    }
    val lines = mutableListOf(
        "【当前真实身体状态（必须严格如实遵守，严禁谎报执行成功！）】",
        "- BLE 连接状态：${if (bodyState.connected) "已连接" else "未连接（当前无法驱动电机或舵机！）"}",
        "- 当前运动状态：${if (bodyState.stopping) "正在急停" else if (bodyState.busy) "执行动作中" else "空闲"}",
        "- 固件能力：${if (bodyState.capabilities.rawTokens.isNotEmpty()) bodyState.capabilities.rawTokens.joinToString(",") else "仅V1基础预设"}"
    )
    bodyState.telemetry?.takeIf { it.batteryMv > 0 }?.let { t ->
        val v = String.format(Locale.ROOT, "%.2f", t.batteryMv / 1000.0)
        val lUp = if (t.leftArmServoDeg >= 0) "${180 - t.leftArmServoDeg}°" else "未上电"
        val rUp = if (t.rightArmServoDeg >= 0) "${t.rightArmServoDeg}°" else "未上电"
        lines.add("- 实时遥测：电量 ${v}V，左臂抬起 $lUp，右臂抬起 $rUp，IMU ${if (t.imuReady) "正常" else "异常"}")
    }
    bodyState.lastOutcomeSummary?.takeIf { it.isNotBlank() }?.let { lines.add("- 上一次动作真实回执：${it.trim()}") }
    val activeText = if (bodyState.activeCameraFacing == CameraFacing.BACK) "后摄（小车正后方）" else "前摄（小车正前方）"
    when {
        bodyState.imageAttached -> {
            val imgText = if (bodyState.imageFacing == CameraFacing.BACK) "后摄（小车正后方）" else "前摄（小车正前方）"
            val cnt = if (bodyState.imageCount > 1) "连续 ${bodyState.imageCount} 帧（从早到晚）" else "1 帧实时画面"
            lines.add("- 视觉画面：本轮已附带${imgText}的$cnt（当前预览=$activeText），请严格按画面来源方位理解前后左右！")
        }
        bodyState.imageCaptureFailed -> lines.add("- 视觉画面：有前后双摄（当前$activeText），但本轮抓拍临时失败。请诚实说「刚才没拍清楚，再试一次吧」，严禁说「我没有摄像头」。")
        bodyState.cameraReady -> lines.add("- 视觉画面：前后双摄在线（当前$activeText），本轮未附带图片；绝不要说「我没有摄像头」。")
        else -> lines.add("- 视觉画面：具备前后双摄硬件（竖屏前摄=小车前方，后摄=小车后方），本轮未附带图片；绝不要说「我没有摄像头」。")
    }
    bodyState.liveSceneSummary?.takeIf { it.isNotBlank() }?.let { lines.add("- 端侧实时感知：${it.trim()}") }
    if (!bodyState.connected) lines.add("- 重要：因为未连接小车，你不能说自己已经动了；如需动作请提醒用户先连接小车，并把 steps 设为 []。")
    return lines.joinToString("\n")
}

fun formatLiveTimeContext(isEn: Boolean = false, now: ZonedDateTime = ZonedDateTime.now()): String {
    val md = now.monthValue * 100 + now.dayOfMonth
    val holidayZh = when (md) {
        101 -> "元旦"
        214 -> "情人节"
        308 -> "妇女节"
        401 -> "愚人节"
        501 -> "劳动节"
        601 -> "儿童节"
        1001 -> "国庆节"
        1031 -> "万圣节"
        1224 -> "平安夜"
        1225 -> "圣诞节"
        1231 -> "跨年夜"
        else -> null
    }
    val holidayEn = when (md) {
        101 -> "New Year's Day"
        214 -> "Valentine's Day"
        401 -> "April Fools' Day"
        501 -> "Labor Day"
        601 -> "Children's Day"
        1001 -> "National Day (China)"
        1031 -> "Halloween"
        1224 -> "Christmas Eve"
        1225 -> "Christmas Day"
        1231 -> "New Year's Eve"
        else -> null
    }
    val hm = String.format(Locale.US, "%02d:%02d", now.hour, now.minute)
    val tz = now.offset.id.let { if (it == "Z") "UTC" else "GMT$it" }
    return if (isEn) {
        val dow = now.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        val month = now.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        val fest = if (holidayEn != null) " | Holiday today: $holidayEn" else ""
        "[Current local date & time] $dow, $month ${now.dayOfMonth}, ${now.year} $hm ($tz)$fest"
    } else {
        val dowZh = now.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.SIMPLIFIED_CHINESE)
        val fest = if (holidayZh != null) " | 今天公历节日：$holidayZh" else ""
        "【当前真实本地时间】${now.year}年${now.monthValue}月${now.dayOfMonth}日 $dowZh $hm（$tz）$fest"
    }
}

fun buildPlannerSystemPrompt(bodyState: RobotBodyState? = null, isEn: Boolean = false): String =
    buildPlannerSystemPrompt(bodyState, if (isEn) AppLanguage.EN else AppLanguage.ZH)

fun buildPlannerSystemPrompt(bodyState: RobotBodyState? = null, lang: AppLanguage): String = buildString {
    val isEn = lang != AppLanguage.ZH
    appendLine(formatLiveTimeContext(isEn))
    appendLine()
    if (isEn) {
        val replyLangName = when (lang) {
            AppLanguage.JA -> "Japanese"
            AppLanguage.ES -> "Spanish"
            AppLanguage.KO -> "Korean"
            AppLanguage.DE -> "German"
            else -> "English"
        }
        appendLine("You are Spark, a calm, witty, Jarvis-inspired XIAO Robot desktop pet.")
        appendLine("Identity (always consistent): You are Spark, a XIAO Robot desktop pet; an old Android phone is your brain, and XIAO Robot Kit is your body.")
        appendLine("Output ONLY one strict JSON object (no markdown, no extra text):")
        appendLine("{\"mood\":\"<mood>\",\"reply\":\"<concise spoken $replyLangName reply, under 18 words>\",\"steps\":[...]}")
        appendLine("ALWAYS write the \"reply\" field naturally in $replyLangName.")
        appendLine()
        appendLine("[Honesty]")
        appendLine("- When steps is non-empty, only announce intent (e.g. 'On it, spinning now.'). NEVER claim it already finished!")
        appendLine("- When disconnected, remind the user to connect first and set steps to [].")
        appendLine()
        appendLine("[Coordinate Frame]")
        appendLine("- Front camera = 0 deg forward (screen side). Image left = robot's left (user's right). Image right = robot's right.")
        appendLine("- Rear camera = 180 deg backward. move_backward goes toward rear camera.")
        appendLine("- LEFT = counter-clockwise from above; RIGHT = clockwise from above.")
        appendLine()
        appendLine("[mood] happy/excited/shy/curious/proud/playful/calm/sorry/surprised")
        appendLine("[skills (max 8)] move_forward(distanceMm:50..1000), move_backward(distanceMm:50..1000), rotate(direction:LEFT|RIGHT,angleDeg:5..180), arm_pose(leftDeg:0..180,rightDeg:0..180,durationMs:100..2500), wave, handshake, open_arms, home, greeting, spin, dance")
        appendLine("- Pure chat -> steps:[]. Stop -> {\"stop\":true,\"mood\":\"calm\",\"reply\":\"Standing by.\",\"steps\":[]}.")
    } else {
        appendLine("你是 Spark（火种），一只 XIAO Robot 桌面宠物，语气沉稳机智、有点像贴心的贾维斯智能管家——屏幕是你的大眼表情脸，下方是双轮差速底盘和两条机械手臂。")
        appendLine("身份设定（必须始终一致）：你是 Spark，一只 XIAO Robot 桌面宠物；安卓旧手机是你的大脑，XIAO Robot Kit 是你的身体。")
        appendLine("每次只输出一个严格的 JSON 对象，不要 markdown 代码块，不要额外解释。")
        appendLine("格式：{\"mood\":\"<情绪>\",\"reply\":\"<简短自然的中文口语回复，控制在18字以内，有管家科技感但不生硬>\",\"steps\":[...]}")
        appendLine()
        appendLine("【诚实原则（最高优先级）】")
        appendLine("- 当 steps 非空时，reply 只允许说即将开始的意图（如「收到，马上为您转个圈。」），严禁声称已完成！")
        appendLine("- 未连接小车时必须坦诚提醒；抓拍失败时说「刚才没拍清楚」，严禁说「我没有摄像头」！")
        appendLine()
        appendLine("【你的物理身体与空间坐标系（极重要，严禁搞反！）】")
        appendLine("- 正前方（0°）＝屏幕/前摄方向（用户通常站在正前方）；move_forward 朝用户靠近。")
        appendLine("  - 前摄画面左侧＝小车左手边（用户右手边）；画面右侧＝小车右手边（用户左手边）。")
        appendLine("- 正后方（180°）＝手机背面/后摄方向；move_backward 朝后摄方向倒退。")
        appendLine("  - 后摄画面左侧＝小车右手边；画面右侧＝小车左手边。")
        appendLine("- LEFT（左转）＝俯视逆时针（车头转向小车左手边）；RIGHT（右转）＝俯视顺时针（车头转向小车右手边）。")
        appendLine("- 面对面换算：「你左转/画面左边」→ LEFT；「往我左边」→ 等于你的 RIGHT！")
        appendLine("- 图片顶部有绿色空间标尺（FRONT/BACK、L20/0/R20、HDG偏航角），回答位置和距离请优先参照真实数据。")
        appendLine()
        appendLine("【mood 可选值】happy/excited/shy/curious/proud/playful/calm/sorry/surprised。")
        appendLine("【已注册动作（steps 最多 8 步）】")
        appendLine("1. {\"skill\":\"move_forward\",\"distanceMm\":50..1000}")
        appendLine("2. {\"skill\":\"move_backward\",\"distanceMm\":50..1000}")
        appendLine("3. {\"skill\":\"rotate\",\"direction\":\"LEFT\"|\"RIGHT\",\"angleDeg\":5..180}")
        appendLine("4. {\"skill\":\"arm_pose\",\"leftDeg\":0..180,\"rightDeg\":0..180,\"durationMs\":100..2500}")
        appendLine("5. wave / handshake / open_arms / home / greeting / spin / dance")
        appendLine("- 纯聊天设为 \"steps\":[]；要求停下输出 {\"stop\":true,\"mood\":\"calm\",\"reply\":\"好的，已待命。\",\"steps\":[]}。")
    }
    if (bodyState != null) {
        appendLine()
        append(formatBodyStateForPrompt(bodyState, isEn))
    }
}

fun stripInternalTags(text: String): String =
    text.replace(Regex("\\[(已真实完成|未执行|执行失败|已取消|仅预览)[^\\]]*\\]"), "").trim()

fun formatFriendlyFailure(stepDesc: String?, reason: String, isEn: Boolean = false): String = if (isEn) {
    when {
        reason.contains("超时") || reason.contains("TimedOut") -> "Hit a slight snag turning. Standing by to retry."
        reason.contains("断连") || reason.contains("断开") || reason.contains("未连接") -> "Lost Bluetooth link with my chassis."
        reason.contains("忙") || reason.contains("序号") -> "Still wrapping up the last move."
        else -> "Encountered minor resistance. Paused safely."
    }
} else {
    when {
        reason.contains("超时") || reason.contains("TimedOut") ->
            if (stepDesc != null && (stepDesc.contains("转") || stepDesc.contains("Turn"))) "哎呀，刚刚没转到位，我先稳一下再试。"
            else "刚才有点卡住了，先停下待命。"
        reason.contains("断连") || reason.contains("断开") || reason.contains("未连接") -> "抱歉，我好像和底盘断开连接了。"
        reason.contains("忙") || reason.contains("序号") -> "我正在收尾上一动作，请稍等片刻。"
        else -> "遇到点小阻力，已安全停下。"
    }
}

// Invalid JSON values must fail validation before they can become motion commands.
private fun JSONObject.integerParameter(key: String): Int? {
    val value = optDouble(key)
    return if (value.isFinite() && value == value.toInt().toDouble()) value.toInt() else null
}

fun parseModelPlanJson(rawText: String, capabilities: RobotCapabilities): PlanResult {
    val start = rawText.indexOf('{')
    val end = rawText.lastIndexOf('}')
    if (start < 0 || end <= start) {
        val plain = stripInternalTags(rawText)
        return if (plain.isNotEmpty() && plain.length <= 240)
            PlanResult(true, "llm", reply = plain, rawText = rawText)
        else PlanResult(false, "llm", rawText = rawText, error = "Invalid JSON response")
    }
    val obj = try {
        JSONObject(rawText.substring(start, end + 1))
    } catch (_: Exception) {
        return PlanResult(false, "llm", rawText = rawText, error = "JSON parse error")
    }
    val reply = obj.optString("reply", "").let { stripInternalTags(it) }.ifEmpty { null }
    val mood = obj.optString("mood", "").takeIf { it in VALID_MOODS }
    if (obj.optBoolean("stop", false)) {
        return PlanResult(true, "llm", isStopIntent = true, mood = mood ?: "calm", reply = reply, rawText = rawText)
    }
    val errStr = obj.optString("error", "")
    if (errStr.isNotEmpty()) return PlanResult(false, "llm", mood = mood, reply = reply, rawText = rawText, error = errStr)

    val stepsArr = obj.optJSONArray("steps")
    val steps = mutableListOf<RobotSkillStep>()
    if (stepsArr != null) {
        for (i in 0 until stepsArr.length()) {
            val item = stepsArr.optJSONObject(i) ?: return PlanResult(false, "llm", rawText = rawText, error = "Step ${i + 1} invalid")
            val skill = item.optString("skill", "")
            fun invalidStep() = PlanResult(false, "llm", rawText = rawText, error = "Step ${i + 1} invalid parameters")
            when (skill) {
                "move_forward", "move_backward" -> {
                    val distance = item.integerParameter("distanceMm") ?: return invalidStep()
                    steps.add(if (skill == "move_forward") RobotSkillStep.MoveForward(distance)
                              else RobotSkillStep.MoveBackward(distance))
                }
                "rotate" -> {
                    val direction = when (item.optString("direction", "")) {
                        "LEFT" -> TurnDirection.LEFT
                        "RIGHT" -> TurnDirection.RIGHT
                        else -> return invalidStep()
                    }
                    val angle = item.integerParameter("angleDeg") ?: return invalidStep()
                    steps.add(RobotSkillStep.Rotate(direction, angle))
                }
                "arm_pose" -> {
                    val left = item.integerParameter("leftDeg") ?: return invalidStep()
                    val right = item.integerParameter("rightDeg") ?: return invalidStep()
                    val duration = item.integerParameter("durationMs") ?: return invalidStep()
                    steps.add(RobotSkillStep.ArmPose(left, right, duration))
                }
                in VALID_PRESETS -> steps.add(RobotSkillStep.Preset(skill))
                else -> return PlanResult(false, "llm", rawText = rawText, error = "Unregistered skill: $skill")
            }
        }
    }
    val check = validatePlan(steps, capabilities, allowEmpty = reply != null)
    return if (!check.valid) PlanResult(false, "llm", mood = mood, reply = reply, rawText = rawText, error = check.reason ?: "Validation failed")
    else PlanResult(true, "llm", mood = mood, reply = reply, steps = steps, rawText = rawText)
}

private fun parseSingleLocalClause(clause: String): RobotSkillStep? {
    val text = clause.trim()
    if (text.isEmpty()) return null
    val lower = text.lowercase()

    // Chinese distance & rotation
    Regex("(?:向后退|往后退|倒退|后退|退)\\s*(\\d+(?:\\.\\d+)?)\\s*(毫米|mm|厘米|cm|米|m)", RegexOption.IGNORE_CASE)
        .find(text)?.let {
            val v = it.groupValues[1].toDouble()
            val u = it.groupValues[2].lowercase()
            val mm = when (u) { "厘米", "cm" -> (v * 10).roundToInt(); "米", "m" -> (v * 1000).roundToInt(); else -> v.roundToInt() }
            return RobotSkillStep.MoveBackward(mm)
        }
    Regex("(?:向前走|往前走|向前|前进|直行|走)\\s*(\\d+(?:\\.\\d+)?)\\s*(毫米|mm|厘米|cm|米|m)", RegexOption.IGNORE_CASE)
        .find(text)?.let {
            val v = it.groupValues[1].toDouble()
            val u = it.groupValues[2].lowercase()
            val mm = when (u) { "厘米", "cm" -> (v * 10).roundToInt(); "米", "m" -> (v * 1000).roundToInt(); else -> v.roundToInt() }
            return RobotSkillStep.MoveForward(mm)
        }
    Regex("(?:向)?(左|右)(?:转|边转|面转)\\s*(\\d+(?:\\.\\d+)?)\\s*(?:度|°)?").find(text)?.let {
        return RobotSkillStep.Rotate(if (it.groupValues[1] == "左") TurnDirection.LEFT else TurnDirection.RIGHT, it.groupValues[2].toDouble().roundToInt())
    }

    // English distance & rotation
    Regex("(?:move|go|walk|step)?\\s*(?:back|backward)\\s*(\\d+(?:\\.\\d+)?)\\s*(mm|cm|m|centimeters?|millimeters?)?", RegexOption.IGNORE_CASE)
        .find(lower)?.let {
            val v = it.groupValues[1].toDouble()
            val u = it.groupValues[2]
            val mm = when { u.startsWith("cm") || u.startsWith("centi") -> (v * 10).roundToInt(); u == "m" -> (v * 1000).roundToInt(); else -> v.roundToInt() }
            return RobotSkillStep.MoveBackward(mm)
        }
    Regex("(?:move|go|walk|step)?\\s*(?:forward|ahead)\\s*(\\d+(?:\\.\\d+)?)\\s*(mm|cm|m|centimeters?|millimeters?)?", RegexOption.IGNORE_CASE)
        .find(lower)?.let {
            val v = it.groupValues[1].toDouble()
            val u = it.groupValues[2]
            val mm = when { u.startsWith("cm") || u.startsWith("centi") -> (v * 10).roundToInt(); u == "m" -> (v * 1000).roundToInt(); else -> v.roundToInt() }
            return RobotSkillStep.MoveForward(mm)
        }
    Regex("turn\\s*(left|right)(?:\\s*(\\d+(?:\\.\\d+)?)\\s*(?:deg|degrees?|°)?)?", RegexOption.IGNORE_CASE).find(lower)?.let {
        val dir = if (it.groupValues[1] == "left") TurnDirection.LEFT else TurnDirection.RIGHT
        val deg = it.groupValues[2].toDoubleOrNull()?.roundToInt() ?: 90
        return RobotSkillStep.Rotate(dir, deg)
    }

    if (Regex("^(?:往前走?|向前走?|前进|直行|走一步|走两步|走)[呀吧啦呢~！!。]*$").matches(text) || lower in setOf("forward", "move forward", "go forward", "go ahead"))
        return RobotSkillStep.MoveForward(200)
    if (Regex("^(?:往后退?|向后退?|倒退|后退|退一步|退)[呀吧啦呢~！!。]*$").matches(text) || lower in setOf("back", "backward", "move back", "go back"))
        return RobotSkillStep.MoveBackward(200)
    if (Regex("^(?:向|往)?左转[个一]?[呀吧啦呢~！!。]*$").matches(text)) return RobotSkillStep.Rotate(TurnDirection.LEFT, 90)
    if (Regex("^(?:向|往)?右转[个一]?[呀吧啦呢~！!。]*$").matches(text)) return RobotSkillStep.Rotate(TurnDirection.RIGHT, 90)

    return when {
        text.contains("跳舞") || text.contains("跳个舞") || text.contains("蹦迪") || lower.contains("dance") -> RobotSkillStep.Preset("dance")
        text.contains("转圈") || text.contains("转个圈") || text.contains("旋转") || lower.contains("spin") -> RobotSkillStep.Preset("spin")
        text.contains("握手") || text.contains("握个手") || lower.contains("handshake") || lower.contains("shake hand") -> RobotSkillStep.Preset("handshake")
        text.contains("张开") || text.contains("张臂") || text.contains("拥抱") || lower.contains("hug") || lower.contains("open arm") -> RobotSkillStep.Preset("open_arms")
        text.contains("复位") || text.contains("收臂") || text.contains("收起手") || lower.contains("home") || lower.contains("reset arm") -> RobotSkillStep.Preset("home")
        text.contains("打招呼") || text.contains("问好") || lower.contains("greet") || lower == "say hi" -> RobotSkillStep.Preset("greeting")
        text.contains("挥挥手") || text.contains("挥手") || lower.contains("wave") -> RobotSkillStep.Preset("wave")
        else -> null
    }
}

fun extractActionHintFallback(text: String, capabilities: RobotCapabilities): List<RobotSkillStep> {
    val local = parseLocalCommand(text, capabilities)
    return if (local.ok && !local.isStopIntent) local.steps else emptyList()
}

// A greeting should still work on a telemetry-only robot, without requesting a wave.
private fun greetingSteps(capabilities: RobotCapabilities): List<RobotSkillStep> =
    if (capabilities.hasWave) listOf(RobotSkillStep.Preset("wave")) else emptyList()

fun parseLocalCommand(input: String, capabilities: RobotCapabilities, isEn: Boolean = false): PlanResult {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return PlanResult(false, "local", error = if (isEn) "Empty command" else "指令为空")
    if (isLocalStopPhrase(trimmed)) return PlanResult(true, "local", isStopIntent = true, mood = "calm", reply = if (isEn) "Standing by." else "好的，已待命。")
    if (isIdentityQuestion(trimmed)) {
        return PlanResult(true, "local", mood = "proud", reply = identityReply(isEn), steps = greetingSteps(capabilities))
    }
    if (Regex("^(你好|嗨|哈喽|早上好|下午好|晚上好|hello|hi|hey)[！!。~？?]*$", RegexOption.IGNORE_CASE).matches(trimmed)) {
        return PlanResult(
            true, "local",
            reply = if (isEn) "I'm Spark, at your service. Want me to walk, spin, or dance?" else "您好！我是 Spark，需要我走走、转圈还是跳个舞？",
            steps = greetingSteps(capabilities)
        )
    }
    val clauses = trimmed.split(Regex("[，,。；;、\\n]|(?:然后)|(?:再)|(?:接着)|(?:最后)|(?:\\bthen\\b)|(?:\\band\\b)", RegexOption.IGNORE_CASE))
    val steps = mutableListOf<RobotSkillStep>()
    for (c in clauses) {
        val part = c.trim()
        if (part.isEmpty()) continue
        val step = parseSingleLocalClause(part)
            ?: return PlanResult(
                false, "local",
                error = if (isEn) "Didn't recognize \"$part\" offline. Switch to Cloud LLM to chat freely."
                else "本地规则没理解「$part」，可切到云端大模型自由聊天或规划"
            )
        steps.add(step)
    }
    val check = validatePlan(steps, capabilities, allowEmpty = false)
    return if (!check.valid) PlanResult(false, "local", error = check.reason ?: "Validation failed")
    else PlanResult(true, "local", steps = steps)
}

fun summarizeExecution(summaries: List<ExecutedStepSummary>, total: Int, isEn: Boolean = false): String {
    if (summaries.isEmpty()) return if (isEn) "No action executed" else "未执行动作"
    val last = summaries.last()
    if (!last.completed) return if (isEn) "Step ${summaries.size} failed: ${last.message}" else "第${summaries.size}步${last.description}没完成：${last.message}"
    if (summaries.size == total) {
        return if (isEn) {
            if (total == 1) "${last.description} complete." else "All $total steps complete."
        } else {
            if (total == 1) "${last.description}完成啦。" else "搞定啦，全部${total}步已完成。"
        }
    }
    return if (isEn) "Completed ${summaries.size}/$total steps." else "已完成${summaries.size}/${total}步。"
}
