package com.ayproject.xiaorobotphone.agent

import com.ayproject.xiaorobotphone.robot.TurnDirection
import org.json.JSONObject

data class SearchVerdict(val found: Boolean, val position: String, val confidence: Double, val note: String)

private val NON_OBJECT_TARGETS = listOf("话题", "乐子", "理由", "借口", "机会", "感觉", "工作", "灵感", "时间", "朋友", "麻烦", "事")

fun detectSearchTarget(input: String): String? {
    val clean = input.trim().replace(Regex("[，,。！!？?~、；;]"), " ").replace(Regex("\\s+"), " ").trim()
    if (clean.isEmpty() || clean.length > 38) return null
    val enMatch = Regex("^(?:help me find|find|search for|look for)\\s+(?:my|a|the)?\\s*(.+)$", RegexOption.IGNORE_CASE).find(clean)
    if (enMatch != null) {
        val t = enMatch.groupValues[1].trim()
        if (t.isNotEmpty() && t.length <= 16 && t.lowercase() !in setOf("me", "you", "time", "out")) return t
    }
    val verbMatch = Regex("(?:帮我找|替我找|给我找|去找|找一下|找找|找一找|寻找|搜一下|搜索)\\s*(?:一下|一找|个|下)?\\s*(.+)$").find(clean)
    val whereMatch = Regex("^(?:我的|那个|这儿的|桌上的)?(.{1,10}?)(?:在哪儿|在哪里|在哪|放哪了|放哪儿了|去哪了)").find(clean)
    val candidate = verbMatch?.groupValues?.getOrNull(1) ?: whereMatch?.groupValues?.getOrNull(1) ?: return null
    val target = candidate
        .replace(Regex("(?:在哪里|在哪儿|在哪|放哪了|放哪儿了|去哪了|吗|呢|呀|啊|吧|嘛|啦)+$"), "")
        .replace(Regex("^(?:一下|一找|我的|那个|这个|那只|这只|那把|这把|那瓶|这瓶|一只|一个|一条|台|下)+"), "")
        .trim()
    if (target.isEmpty() || target.length > 10) return null
    if (NON_OBJECT_TARGETS.any { target.contains(it) }) return null
    if (Regex("^(我|你|他|她|它)$").matches(target)) return null
    return target
}

fun buildSearchSystemPrompt(target: String, isEn: Boolean = false): String = if (isEn) {
    """
        You are a robot vision module scanning for: "$target".
        Return ONLY strict JSON (no markdown):
        {"found":true|false,"position":"left"|"center"|"right","confidence":0..1,"note":"short note <=10 words"}
    """.trimIndent()
} else {
    """
        你是一台正在原地环视寻物的机甲小车视觉模块，当前寻找的目标是：「$target」。
        请仔细检查附带的摄像头实时画面中是否清晰出现了该目标（宁可漏报不要误报）。
        只输出一个严格 JSON 对象，不要 markdown，不要额外文字：
        {"found":true或false,"position":"left"|"center"|"right","confidence":0到1之间的小数,"note":"12字以内简短描述"}
    """.trimIndent()
}

fun parseSearchVerdictJson(rawText: String): SearchVerdict {
    val start = rawText.indexOf('{')
    val end = rawText.lastIndexOf('}')
    if (start < 0 || end <= start) return SearchVerdict(false, "center", 0.0, "")
    return try {
        val obj = JSONObject(rawText.substring(start, end + 1))
        val found = obj.optBoolean("found", false)
        val pos = obj.optString("position", "center").let { if (it == "left" || it == "right") it else "center" }
        val conf = if (obj.has("confidence")) obj.optDouble("confidence", if (found) 0.6 else 0.0).coerceIn(0.0, 1.0)
        else if (found) 0.6 else 0.0
        val note = obj.optString("note", "").trim().take(28)
        SearchVerdict(found, pos, conf, note)
    } catch (_: Exception) {
        SearchVerdict(false, "center", 0.0, "")
    }
}

fun fineCenterAngleForPosition(position: String): RelativeTurn? = when (position) {
    "left" -> RelativeTurn(TurnDirection.LEFT, 15)
    "right" -> RelativeTurn(TurnDirection.RIGHT, 15)
    else -> null
}

fun isConfirmedSearchHit(verdict: SearchVerdict): Boolean =
    verdict.found && verdict.confidence >= 0.45
