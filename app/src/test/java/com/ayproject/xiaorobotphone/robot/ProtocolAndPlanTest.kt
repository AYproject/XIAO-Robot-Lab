package com.ayproject.xiaorobotphone.robot

import com.ayproject.xiaorobotphone.agent.DriveSpeedGear
import com.ayproject.xiaorobotphone.agent.LlmConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProtocolAndPlanTest {

    @Test
    fun v1FallbackAllowsWaveButBlocksMeasuredMoves() {
        val caps = RobotProtocol.v1FallbackCapabilities()
        assertTrue(caps.hasWave)
        assertFalse(caps.hasDistanceMove)
        assertFalse(caps.hasTurnDeg)
        assertFalse(caps.hasArmPose)
        assertTrue(validatePlan(listOf(RobotSkillStep.Preset("wave")), caps).valid)
        assertFalse(validatePlan(listOf(RobotSkillStep.MoveForward(200)), caps).valid)
    }

    @Test
    fun capabilitiesWithoutWaveRejectPresetActions() {
        val dmTd = (RobotProtocol.parseFrame("C|2|DM,TD") as ParsedFrame.Capabilities).capabilities
        assertFalse(dmTd.hasWave)
        assertTrue(dmTd.hasDistanceMove)
        assertTrue(validatePlan(listOf(RobotSkillStep.MoveForward(200)), dmTd).valid)
        assertFalse(validatePlan(listOf(RobotSkillStep.Preset("wave")), dmTd).valid)
        assertFalse(validatePlan(listOf(RobotSkillStep.Preset("dance")), dmTd).valid)

        val tmOnly = (RobotProtocol.parseFrame("C|2|TM") as ParsedFrame.Capabilities).capabilities
        assertFalse(tmOnly.hasWave)
        assertFalse(validatePlan(listOf(RobotSkillStep.Preset("wave")), tmOnly).valid)
        assertFalse(validatePlan(listOf(RobotSkillStep.MoveForward(100)), tmOnly).valid)
        assertFalse(validatePlan(listOf(RobotSkillStep.Rotate(TurnDirection.LEFT, 45)), tmOnly).valid)
        assertFalse(validatePlan(listOf(RobotSkillStep.ArmPose(90, 90, 500)), tmOnly).valid)

        val full = (RobotProtocol.parseFrame("C|2|DM,TD,WV,AP,TM") as ParsedFrame.Capabilities).capabilities
        assertTrue(full.hasWave)
        assertTrue(validatePlan(listOf(RobotSkillStep.Preset("wave")), full).valid)
        assertTrue(validatePlan(listOf(RobotSkillStep.ArmPose(90, 90, 500)), full).valid)
    }

    @Test
    fun planLimitsAndBoundsAreEnforced() {
        val full = (RobotProtocol.parseFrame("C|2|DM,TD,WV,AP,TM") as ParsedFrame.Capabilities).capabilities
        assertFalse(validatePlan(emptyList(), full).valid)
        assertTrue(validatePlan(emptyList(), full, allowEmpty = true).valid)

        val eight = List(PLAN_MAX_STEPS) { RobotSkillStep.Preset("wave") }
        val nine = List(PLAN_MAX_STEPS + 1) { RobotSkillStep.Preset("wave") }
        assertTrue(validatePlan(eight, full).valid)
        assertFalse(validatePlan(nine, full).valid)

        assertFalse(validateStep(RobotSkillStep.Preset("backflip"), full).valid)
        assertFalse(validateStep(RobotSkillStep.MoveForward(SKILL_MOVE_MIN_MM - 1), full).valid)
        assertTrue(validateStep(RobotSkillStep.MoveForward(SKILL_MOVE_MIN_MM), full).valid)
        assertTrue(validateStep(RobotSkillStep.MoveForward(SKILL_MOVE_MAX_MM), full).valid)
        assertFalse(validateStep(RobotSkillStep.MoveForward(SKILL_MOVE_MAX_MM + 1), full).valid)
        assertFalse(validateStep(RobotSkillStep.Rotate(TurnDirection.RIGHT, SKILL_TURN_MIN_DEG - 1), full).valid)
        assertTrue(validateStep(RobotSkillStep.Rotate(TurnDirection.RIGHT, SKILL_TURN_MIN_DEG), full).valid)
        assertTrue(validateStep(RobotSkillStep.Rotate(TurnDirection.LEFT, SKILL_TURN_MAX_DEG), full).valid)
        assertFalse(validateStep(RobotSkillStep.Rotate(TurnDirection.LEFT, SKILL_TURN_MAX_DEG + 1), full).valid)
    }

    @Test
    fun framesAndSequenceWrapStayWithinTwentyBytes() {
        assertEquals(1, RobotProtocol.nextSequence(65535))
        assertEquals(2, RobotProtocol.nextSequence(1))
        assertEquals("S|7", RobotProtocol.buildStopFrame(7))
        assertEquals("A|7|1", RobotProtocol.buildActionFrame(7, RobotProtocol.ACTION_WAVE))

        val longestArm = RobotProtocol.buildArmPoseFrame(65535, 180, 180, 2500)
        assertTrue("Expected <=20 bytes, got ${longestArm.toByteArray().size}: $longestArm", longestArm.toByteArray().size <= 20)

        assertEquals(ParsedFrame.Ack(7), RobotProtocol.parseFrame("K|7"))
        val fin = RobotProtocol.parseFrame("F|7|0|123.5") as ParsedFrame.Finish
        assertEquals(7, fin.seq)
        assertEquals(0, fin.code)
        assertEquals(123.5, fin.measurement ?: 0.0, 0.001)
        assertEquals(ParsedFrame.Error(7, 3), RobotProtocol.parseFrame("E|7|3"))
        assertEquals(
            ParsedFrame.Telemetry(RobotTelemetry(9, 4120, 90, 95, true)),
            RobotProtocol.parseFrame("I|9|4120|90|95|1")
        )
    }

    @Test
    fun webSearchDefaultsOffForPrivacy() {
        assertFalse(LlmConfig().webSearchEnabled)
    }

    @Test
    fun driveSpeedGearsStayWithinProtocolLimit() {
        assertEquals(DriveSpeedGear.NORMAL.index, LlmConfig().driveSpeedGear)
        DriveSpeedGear.entries.forEach { gear ->
            assertTrue(gear.linearSpeed in 1..90)
            assertTrue(gear.turnSpeed in 1..90)
        }
        assertTrue(DriveSpeedGear.SLOW.linearSpeed < DriveSpeedGear.NORMAL.linearSpeed)
        assertTrue(DriveSpeedGear.NORMAL.linearSpeed < DriveSpeedGear.FAST.linearSpeed)
    }
}
