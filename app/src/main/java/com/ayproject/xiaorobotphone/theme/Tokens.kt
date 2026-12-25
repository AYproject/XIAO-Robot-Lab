package com.ayproject.xiaorobotphone.theme

import androidx.compose.ui.graphics.Color

enum class RobotMood {
    OFFLINE,
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    MOVING,
    WAVING,
    DANCING,
    SHY,
    CURIOUS,
    EXCITED,
    READY_PLAN,
    DONE,
    OOPS,
    STOPPED,
    ERROR
}

object XiaoColors {
    // True OLED obsidian layers inspired by LOOI, EMO, Apple Intelligence & ChatGPT Voice
    val BgDeep = Color(0xFF030408)
    val BgElevated = Color(0xFF0B0E16)
    val BgSheet = Color(0xFF0E121B)
    val CardSurface = Color(0xFF141925)
    val CardElevated = Color(0xFF1B2231)

    val GlassThin = Color(0x14FFFFFF)
    val GlassRegular = Color(0x1FFFFFFF)
    val GlassDock = Color(0xE8131823)
    val GlassDark = Color(0x990A0D14)
    val GlassRimTop = Color(0x30FFFFFF)
    val GlassRimSoft = Color(0x18FFFFFF)

    val TextPrimary = Color(0xFFF7F9FD)
    val TextSecondary = Color(0xFFABB5C9)
    val TextMuted = Color(0xFF727E96)
    val TextOnLight = Color(0xFF070A10)

    val EyeCyan = Color(0xFF56F6EC)
    val EyeMint = Color(0xFF39E8A0)
    val EyeSleep = Color(0xFF6B85BA)
    val EyeAmber = Color(0xFFFFC54F)
    val EyeThink = Color(0xFF6EABFF)
    val EyePink = Color(0xFFFF82AE)
    val EyeDanger = Color(0xFFFF5A52)
    val EyeOops = Color(0xFFFFA36A)

    val AccentLive = Color(0xFF39E8A0)
    val AccentLiveGlass = Color(0x2239E8A0)
    val AccentLiveRim = Color(0x5A39E8A0)

    val AccentCloud = Color(0xFF57B8FF)
    val AccentCloudGlass = Color(0x2257B8FF)
    val AccentCloudRim = Color(0x6057B8FF)

    val AccentViolet = Color(0xFF9C7CFF)
    val AccentDanger = Color(0xFFE83F35)
    val AccentDangerSoft = Color(0xFFFF9F96)
    val AccentDangerGlass = Color(0x24E83F35)
    val AccentDangerRim = Color(0x4DE83F35)
}

fun eyeColorFor(mood: RobotMood): Color = when (mood) {
    RobotMood.OFFLINE -> XiaoColors.EyeSleep
    RobotMood.LISTENING -> XiaoColors.EyeAmber
    RobotMood.SPEAKING -> XiaoColors.EyeCyan
    RobotMood.THINKING -> XiaoColors.EyeThink
    RobotMood.DANCING, RobotMood.SHY -> XiaoColors.EyePink
    RobotMood.EXCITED -> XiaoColors.EyeAmber
    RobotMood.CURIOUS -> XiaoColors.EyeThink
    RobotMood.OOPS -> XiaoColors.EyeOops
    RobotMood.STOPPED, RobotMood.ERROR -> XiaoColors.EyeDanger
    RobotMood.WAVING, RobotMood.DONE, RobotMood.READY_PLAN -> XiaoColors.EyeMint
    else -> XiaoColors.EyeCyan
}

fun secondaryAuraFor(mood: RobotMood): Color = when (mood) {
    RobotMood.OFFLINE -> Color(0xFF28365A)
    RobotMood.LISTENING -> Color(0xFFFF7A2E)
    RobotMood.SPEAKING -> Color(0xFF39E8A0)
    RobotMood.THINKING -> XiaoColors.AccentViolet
    RobotMood.DANCING, RobotMood.SHY -> XiaoColors.AccentViolet
    RobotMood.EXCITED -> XiaoColors.EyePink
    RobotMood.CURIOUS -> XiaoColors.EyeCyan
    RobotMood.STOPPED, RobotMood.ERROR -> Color(0xFF9E1F28)
    else -> Color(0xFF2C7EFF)
}

fun eyeGlowFor(mood: RobotMood): Color = eyeColorFor(mood).copy(alpha = 0.28f)

fun moodLabelFor(mood: RobotMood, isEn: Boolean = false): String = if (isEn) {
    when (mood) {
        RobotMood.OFFLINE -> "Sleeping"
        RobotMood.IDLE -> "Ready"
        RobotMood.LISTENING -> "Listening"
        RobotMood.THINKING -> "Thinking"
        RobotMood.SPEAKING -> ""
        RobotMood.MOVING -> "On the move"
        RobotMood.WAVING -> "Hey!"
        RobotMood.DANCING -> "Let's groove!"
        RobotMood.SHY -> "Oh, shy!"
        RobotMood.CURIOUS -> "Hmm, what's that?"
        RobotMood.EXCITED -> "Awesome!"
        RobotMood.READY_PLAN -> "All set"
        RobotMood.DONE -> "Done!"
        RobotMood.OOPS -> "Hold on…"
        RobotMood.STOPPED -> "Stopped"
        RobotMood.ERROR -> "Oops, error"
    }
} else {
    when (mood) {
        RobotMood.OFFLINE -> "呼呼大睡中"
        RobotMood.IDLE -> "我在呢"
        RobotMood.LISTENING -> "我在听"
        RobotMood.THINKING -> "思考中"
        RobotMood.SPEAKING -> ""
        RobotMood.MOVING -> "出发啦"
        RobotMood.WAVING -> "嗨～"
        RobotMood.DANCING -> "摇摆起来！"
        RobotMood.SHY -> "哎呀好害羞"
        RobotMood.CURIOUS -> "咦，这是啥？"
        RobotMood.EXCITED -> "耶，超开心！"
        RobotMood.READY_PLAN -> "准备就绪"
        RobotMood.DONE -> "搞定啦！"
        RobotMood.OOPS -> "稍等一下～"
        RobotMood.STOPPED -> "已急停"
        RobotMood.ERROR -> "哎呀，出错了"
    }
}
