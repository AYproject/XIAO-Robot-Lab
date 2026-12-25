package com.ayproject.xiaorobotphone.agent

import com.ayproject.xiaorobotphone.robot.TurnDirection
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

data class RelativeTurn(val direction: TurnDirection, val angleDeg: Int)

data class LandmarkEntry(
    val label: String,
    val headingDeg: Int,
    val sector: Int,
    val distanceCm: Int? = null,
    val note: String? = null,
    val updatedAtMs: Long
)

private val SECTOR_NAMES = arrayOf("正前", "右前", "正右", "右后", "正后", "左后", "正左", "左前")

fun normalizeHeadingDeg(deg: Double): Int {
    var h = deg % 360.0
    if (h > 180.0) h -= 360.0
    else if (h <= -180.0) h += 360.0
    return h.roundToInt()
}

fun sectorIndexForHeading(headingDeg: Int): Int {
    val norm = ((headingDeg % 360) + 360) % 360
    return (((norm + 22.5) / 45.0).toInt()) % 8
}

fun sectorName(sector: Int): String = SECTOR_NAMES[((sector % 8) + 8) % 8]

fun shortestTurnBetween(fromDeg: Int, toDeg: Int): RelativeTurn? {
    val delta = normalizeHeadingDeg((toDeg - fromDeg).toDouble())
    if (abs(delta) < 6) return null
    return RelativeTurn(
        direction = if (delta < 0) TurnDirection.LEFT else TurnDirection.RIGHT,
        angleDeg = abs(delta).coerceAtMost(180)
    )
}

fun estimateFaceDistanceCm(faceWidthRatio: Double, hfovDeg: Double = 66.0): Int? {
    if (!faceWidthRatio.isFinite() || faceWidthRatio <= 0.04 || faceWidthRatio >= 0.98) return null
    val halfRad = (hfovDeg * PI) / 360.0
    val rawCm = (15.0 / faceWidthRatio) / (2.0 * tan(halfRad))
    val clamped = rawCm.coerceIn(20.0, 260.0)
    return ((clamped / 5.0).roundToInt()) * 5
}

fun estimateFaceBearingDeg(normX: Double, hfovDeg: Double = 66.0): Int {
    val clamped = normX.coerceIn(-1.0, 1.0)
    return (-clamped * (hfovDeg * 0.5)).roundToInt()
}

fun formatBearingPhrase(bearingDeg: Int): String = when {
    abs(bearingDeg) <= 6 -> "正前方"
    bearingDeg < 0 -> "左前方约 ${abs(bearingDeg)}°"
    else -> "右前方约 $bearingDeg°"
}

class SpatialMemory {
    @Volatile var relHeadingDeg: Int = 0
        private set
    private var posXMm: Int = 0
    private var posYMm: Int = 0
    private var lastUserBearingDeg: Int? = null
    private var lastUserDistanceCm: Int? = null
    private val landmarks = mutableListOf<LandmarkEntry>()

    @Synchronized fun resetOrigin() {
        relHeadingDeg = 0
        posXMm = 0
        posYMm = 0
        lastUserBearingDeg = null
        lastUserDistanceCm = null
        landmarks.clear()
    }

    @Synchronized fun recordTurn(direction: TurnDirection, angleDeg: Double) {
        val signed = if (direction == TurnDirection.LEFT) -abs(angleDeg) else abs(angleDeg)
        relHeadingDeg = normalizeHeadingDeg(relHeadingDeg + signed)
    }

    @Synchronized fun recordMove(signedMm: Double) {
        val rad = (relHeadingDeg * PI) / 180.0
        posXMm = (posXMm + signedMm * sin(rad)).roundToInt()
        posYMm = (posYMm + signedMm * cos(rad)).roundToInt()
    }

    @Synchronized fun recordUserObservation(normX: Double, faceWidthRatio: Double?) {
        val relBearing = estimateFaceBearingDeg(normX)
        lastUserBearingDeg = normalizeHeadingDeg((relHeadingDeg + relBearing).toDouble())
        if (faceWidthRatio != null) {
            estimateFaceDistanceCm(faceWidthRatio)?.let { lastUserDistanceCm = it }
        }
    }

    @Synchronized fun rememberLandmark(
        label: String,
        offsetBearingDeg: Int,
        nowMs: Long,
        distanceCm: Int? = null,
        note: String? = null
    ): LandmarkEntry {
        val clean = label.trim()
        val absHeading = normalizeHeadingDeg((relHeadingDeg + offsetBearingDeg).toDouble())
        val entry = LandmarkEntry(clean, absHeading, sectorIndexForHeading(absHeading), distanceCm, note, nowMs)
        landmarks.removeAll { it.label == clean }
        landmarks.add(entry)
        while (landmarks.size > 12) landmarks.removeAt(0)
        return entry
    }

    @Synchronized fun recallLandmark(query: String): Pair<LandmarkEntry, RelativeTurn?>? {
        val clean = query.trim()
        if (clean.isEmpty()) return null
        val found = landmarks.firstOrNull { clean.contains(it.label) || it.label.contains(clean) } ?: return null
        return found to shortestTurnBetween(relHeadingDeg, found.headingDeg)
    }

    @Synchronized fun turnToUserTurn(): RelativeTurn? {
        val target = lastUserBearingDeg ?: 0
        return shortestTurnBetween(relHeadingDeg, target)
    }

    @Synchronized fun formatForPrompt(
        activeFacing: CameraFacing,
        faceDetected: Boolean,
        faceNormX: Double,
        faceWidthRatio: Double?,
        nowMs: Long
    ): String {
        val parts = mutableListOf<String>()
        parts.add(if (activeFacing == CameraFacing.BACK) "镜头=后摄（小车正后方）" else "镜头=前摄（小车正前方）")
        parts.add(
            when {
                abs(relHeadingDeg) <= 5 -> "车头朝向=初始正前方(0°)"
                relHeadingDeg < 0 -> "车头相对初始方向偏左 ${abs(relHeadingDeg)}°"
                else -> "车头相对初始方向偏右 $relHeadingDeg°"
            }
        )
        if (faceDetected && activeFacing == CameraFacing.FRONT) {
            val b = estimateFaceBearingDeg(faceNormX)
            val d = faceWidthRatio?.let { estimateFaceDistanceCm(it) }
            parts.add("前方人脸=${formatBearingPhrase(b)}${if (d != null) "，估距约 $d cm" else ""}")
        } else if (lastUserBearingDeg != null) {
            shortestTurnBetween(relHeadingDeg, lastUserBearingDeg!!)?.let { t ->
                parts.add("上次看到用户需${if (t.direction == TurnDirection.LEFT) "左转" else "右转"}约 ${t.angleDeg}°")
            }
        }
        val fresh = landmarks.filter { nowMs - it.updatedAtMs <= 10 * 60 * 1000L }
        if (fresh.isNotEmpty()) {
            val descs = fresh.takeLast(3).map { l ->
                val t = shortestTurnBetween(relHeadingDeg, l.headingDeg)
                val hint = if (t != null) "${if (t.direction == TurnDirection.LEFT) "左转" else "右转"}${t.angleDeg}°" else "就在正前"
                "${l.label}(${sectorName(l.sector)}/$hint)"
            }
            parts.add("空间记忆=[${descs.joinToString("，")}]")
        }
        return parts.joinToString("；")
    }
}

fun isReturnToOriginCommand(input: String): Boolean {
    val clean = input.trim().lowercase().replace(Regex("[，,。！!？?~、\\s]"), "")
    if (clean.isEmpty() || clean.length > 22) return false
    return listOf("回正", "转回来", "转回正面", "回到原点", "回到初始方向", "面对我", "朝向我", "转回来看我", "faceme", "turnback", "lookatme", "returntoorigin")
        .any { clean.contains(it) }
}

fun detectLandmarkRecallQuery(input: String): String? {
    val m = Regex("(?:刚才的?|那个)?(.{1,8}?)(?:在哪儿|在哪里|在哪|什么方向|哪个方向)").find(input.trim()) ?: return null
    val q = m.groupValues[1].replace(Regex("^(?:刚才|那个|我的|一下|请问)"), "").trim()
    return q.ifEmpty { null }
}
