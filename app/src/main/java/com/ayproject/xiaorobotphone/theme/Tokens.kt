package com.ayproject.xiaorobotphone.theme

import androidx.compose.ui.graphics.Color
import com.ayproject.xiaorobotphone.agent.AppLanguage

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

fun ambientTintForHour(hour24: Int): Color = when (hour24) {
    in 7..17 -> Color(0xFF142A3A).copy(alpha = 0.08f)  // Crisp daylight cyan
    in 18..22 -> Color(0xFF3B2412).copy(alpha = 0.12f) // Warm evening amber
    else -> Color(0xFF1A1633).copy(alpha = 0.18f)      // Quiet late-night indigo
}

fun moodLabelFor(mood: RobotMood, isEn: Boolean = false): String =
    moodLabelFor(mood, if (isEn) AppLanguage.EN else AppLanguage.ZH)

fun moodLabelFor(mood: RobotMood, lang: AppLanguage): String = when (lang) {
    AppLanguage.ZH -> when (mood) {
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
    AppLanguage.EN -> when (mood) {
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
    AppLanguage.JA -> when (mood) {
        RobotMood.OFFLINE -> "おやすみ中"
        RobotMood.IDLE -> "準備OK"
        RobotMood.LISTENING -> "聞いています"
        RobotMood.THINKING -> "考え中…"
        RobotMood.SPEAKING -> ""
        RobotMood.MOVING -> "移動中"
        RobotMood.WAVING -> "やあ！"
        RobotMood.DANCING -> "ダンス中！"
        RobotMood.SHY -> "照れちゃう…"
        RobotMood.CURIOUS -> "なんだろう？"
        RobotMood.EXCITED -> "やったー！"
        RobotMood.READY_PLAN -> "準備完了"
        RobotMood.DONE -> "完了！"
        RobotMood.OOPS -> "ちょっと待って"
        RobotMood.STOPPED -> "停止しました"
        RobotMood.ERROR -> "エラー"
    }
    AppLanguage.ES -> when (mood) {
        RobotMood.OFFLINE -> "Durmiendo"
        RobotMood.IDLE -> "Listo"
        RobotMood.LISTENING -> "Escuchando"
        RobotMood.THINKING -> "Pensando…"
        RobotMood.SPEAKING -> ""
        RobotMood.MOVING -> "En marcha"
        RobotMood.WAVING -> "¡Hola!"
        RobotMood.DANCING -> "¡A bailar!"
        RobotMood.SHY -> "¡Qué pena!"
        RobotMood.CURIOUS -> "¿Qué es eso?"
        RobotMood.EXCITED -> "¡Genial!"
        RobotMood.READY_PLAN -> "Todo listo"
        RobotMood.DONE -> "¡Hecho!"
        RobotMood.OOPS -> "Un momento…"
        RobotMood.STOPPED -> "Detenido"
        RobotMood.ERROR -> "Ups, error"
    }
    AppLanguage.KO -> when (mood) {
        RobotMood.OFFLINE -> "자는 중"
        RobotMood.IDLE -> "준비 완료"
        RobotMood.LISTENING -> "듣는 중"
        RobotMood.THINKING -> "생각 중…"
        RobotMood.SPEAKING -> ""
        RobotMood.MOVING -> "이동 중"
        RobotMood.WAVING -> "안녕!"
        RobotMood.DANCING -> "신난다!"
        RobotMood.SHY -> "부끄러워…"
        RobotMood.CURIOUS -> "어, 뭐지?"
        RobotMood.EXCITED -> "최고야!"
        RobotMood.READY_PLAN -> "준비됨"
        RobotMood.DONE -> "완료!"
        RobotMood.OOPS -> "잠깐만요…"
        RobotMood.STOPPED -> "정지됨"
        RobotMood.ERROR -> "오류 발생"
    }
    AppLanguage.DE -> when (mood) {
        RobotMood.OFFLINE -> "Schläft"
        RobotMood.IDLE -> "Bereit"
        RobotMood.LISTENING -> "Ich höre zu"
        RobotMood.THINKING -> "Denke nach…"
        RobotMood.SPEAKING -> ""
        RobotMood.MOVING -> "Unterwegs"
        RobotMood.WAVING -> "Hey!"
        RobotMood.DANCING -> "Abtanzen!"
        RobotMood.SHY -> "Oh, schüchtern!"
        RobotMood.CURIOUS -> "Hm, was ist das?"
        RobotMood.EXCITED -> "Super!"
        RobotMood.READY_PLAN -> "Alles bereit"
        RobotMood.DONE -> "Fertig!"
        RobotMood.OOPS -> "Moment…"
        RobotMood.STOPPED -> "Gestoppt"
        RobotMood.ERROR -> "Ups, Fehler"
    }
}
