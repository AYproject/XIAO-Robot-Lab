package com.ayproject.xiaorobotphone.robot

const val PLAN_MAX_STEPS = 8
const val SKILL_MOVE_MIN_MM = 50
const val SKILL_MOVE_MAX_MM = 1000
const val SKILL_TURN_MIN_DEG = 5
const val SKILL_TURN_MAX_DEG = 180

sealed class RobotSkillStep {
    data class MoveForward(val distanceMm: Int) : RobotSkillStep()
    data class MoveBackward(val distanceMm: Int) : RobotSkillStep()
    data class Rotate(val direction: TurnDirection, val angleDeg: Int) : RobotSkillStep()
    data class ArmPose(val leftDeg: Int, val rightDeg: Int, val durationMs: Int) : RobotSkillStep()
    data class Preset(val name: String) : RobotSkillStep() // wave, handshake, open_arms, home, greeting, spin, dance
}

val VALID_PRESETS = setOf("wave", "handshake", "open_arms", "home", "greeting", "spin", "dance")

data class PlanValidationResult(val valid: Boolean, val reason: String? = null)

fun describeStep(step: RobotSkillStep, isEn: Boolean = false): String = if (isEn) {
    when (step) {
        is RobotSkillStep.MoveForward -> "Forward ${step.distanceMm} mm"
        is RobotSkillStep.MoveBackward -> "Back ${step.distanceMm} mm"
        is RobotSkillStep.Rotate -> "${if (step.direction == TurnDirection.LEFT) "Turn left" else "Turn right"} ${step.angleDeg}°"
        is RobotSkillStep.ArmPose -> "Arms(L${step.leftDeg}°/R${step.rightDeg}°)"
        is RobotSkillStep.Preset -> when (step.name) {
            "wave" -> "Wave"
            "handshake" -> "Handshake"
            "open_arms" -> "Open arms"
            "home" -> "Home"
            "greeting" -> "Greet"
            "spin" -> "Spin"
            "dance" -> "Dance"
            else -> step.name
        }
    }
} else {
    when (step) {
        is RobotSkillStep.MoveForward -> "前进 ${step.distanceMm} mm"
        is RobotSkillStep.MoveBackward -> "后退 ${step.distanceMm} mm"
        is RobotSkillStep.Rotate -> "${if (step.direction == TurnDirection.LEFT) "左转" else "右转"} ${step.angleDeg}°"
        is RobotSkillStep.ArmPose -> "摆臂(L${step.leftDeg}°/R${step.rightDeg}°)"
        is RobotSkillStep.Preset -> when (step.name) {
            "wave" -> "挥手"
            "handshake" -> "握手"
            "open_arms" -> "张开双臂"
            "home" -> "收臂复位"
            "greeting" -> "打招呼"
            "spin" -> "转圈"
            "dance" -> "跳舞"
            else -> step.name
        }
    }
}

fun validateStep(step: RobotSkillStep, capabilities: RobotCapabilities): PlanValidationResult = when (step) {
    is RobotSkillStep.MoveForward -> {
        if (!capabilities.hasDistanceMove) PlanValidationResult(false, "车端固件不支持公制移动 (缺少 DM)")
        else if (step.distanceMm !in SKILL_MOVE_MIN_MM..SKILL_MOVE_MAX_MM)
            PlanValidationResult(false, "移动距离须为 $SKILL_MOVE_MIN_MM..$SKILL_MOVE_MAX_MM mm 的整数")
        else PlanValidationResult(true)
    }
    is RobotSkillStep.MoveBackward -> {
        if (!capabilities.hasDistanceMove) PlanValidationResult(false, "车端固件不支持公制移动 (缺少 DM)")
        else if (step.distanceMm !in SKILL_MOVE_MIN_MM..SKILL_MOVE_MAX_MM)
            PlanValidationResult(false, "移动距离须为 $SKILL_MOVE_MIN_MM..$SKILL_MOVE_MAX_MM mm 的整数")
        else PlanValidationResult(true)
    }
    is RobotSkillStep.Rotate -> {
        if (!capabilities.hasTurnDeg) PlanValidationResult(false, "车端固件不支持角度转向 (缺少 TD)")
        else if (step.angleDeg !in SKILL_TURN_MIN_DEG..SKILL_TURN_MAX_DEG)
            PlanValidationResult(false, "转向角度须为 $SKILL_TURN_MIN_DEG..$SKILL_TURN_MAX_DEG° 的整数")
        else PlanValidationResult(true)
    }
    is RobotSkillStep.ArmPose -> {
        if (!capabilities.hasArmPose) PlanValidationResult(false, "车端固件不支持自由摆臂 (缺少 AP)")
        else if (step.leftDeg !in 0..180 || step.rightDeg !in 0..180)
            PlanValidationResult(false, "手臂角度须为 0..180 的整数")
        else if (step.durationMs !in RobotProtocol.ARM_POSE_MIN_MS..RobotProtocol.ARM_POSE_MAX_MS)
            PlanValidationResult(false, "摆臂时长须为 ${RobotProtocol.ARM_POSE_MIN_MS}..${RobotProtocol.ARM_POSE_MAX_MS} ms")
        else PlanValidationResult(true)
    }
    is RobotSkillStep.Preset -> {
        if (step.name !in VALID_PRESETS) PlanValidationResult(false, "包含未注册技能: ${step.name}")
        else if (!capabilities.hasWave) PlanValidationResult(false, "车端固件不支持挥手/预设动作 (缺少 WV)")
        else PlanValidationResult(true)
    }
}

fun validatePlan(
    steps: List<RobotSkillStep>,
    capabilities: RobotCapabilities,
    allowEmpty: Boolean = false
): PlanValidationResult {
    if (steps.isEmpty()) return if (allowEmpty) PlanValidationResult(true) else PlanValidationResult(false, "计划为空")
    if (steps.size > PLAN_MAX_STEPS) return PlanValidationResult(false, "步骤数超过上限 ($PLAN_MAX_STEPS)")
    steps.forEachIndexed { idx, step ->
        val check = validateStep(step, capabilities)
        if (!check.valid) return PlanValidationResult(false, "第 ${idx + 1} 步非法：${check.reason ?: ""}")
    }
    return PlanValidationResult(true)
}
