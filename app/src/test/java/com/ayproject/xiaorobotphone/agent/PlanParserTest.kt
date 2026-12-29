package com.ayproject.xiaorobotphone.agent

import com.ayproject.xiaorobotphone.robot.*
import org.junit.Assert.*
import org.junit.Test

class PlanParserTest {
    private val full = (RobotProtocol.parseFrame("C|2|DM,TD,WV,AP,TM") as ParsedFrame.Capabilities).capabilities
    private val noArm = full.copy(hasWave = false, hasArmPose = false, rawTokens = listOf("DM", "TD", "TM"))
    private val plan = listOf(
        RobotSkillStep.MoveForward(300),
        RobotSkillStep.Rotate(TurnDirection.LEFT, 90),
        RobotSkillStep.Preset("wave")
    )

    @Test fun threeStepsKeepOrderAndUnits() {
        for (command in listOf(
            "向前走 30 厘米，然后向左转 90 度，最后挥挥手。",
            "move forward 30 cm then turn left 90 degrees and wave"
        )) {
            val parsed = parseLocalCommand(command, full)
            assertTrue(parsed.error, parsed.ok)
            assertEquals(plan, parsed.steps)
        }
    }

    @Test fun localStopWinsAndDoesNotBecomeAnActionHint() {
        for (phrase in listOf("急停！", "stop now", "멈춰", "止まって", "alto", "stopp")) {
            assertTrue(phrase, parseLocalCommand(phrase, full).isStopIntent)
            assertTrue(extractActionHintFallback(phrase, full).isEmpty())
        }
        for (phrase in listOf("不要停", "don't stop", "不停")) assertFalse(isLocalStopPhrase(phrase))
    }

    @Test fun invalidClauseRejectsTheWholePlan() {
        for (input in listOf("挥手，然后向前走 300 厘米", "wave then teleport", "turn right 181 degrees")) {
            val parsed = parseLocalCommand(input, full)
            assertFalse(input, parsed.ok)
            assertTrue(parsed.steps.isEmpty())
            assertTrue(extractActionHintFallback(input, full).isEmpty())
        }
    }

    @Test fun fallbackRespectsCapabilities() {
        val v1 = RobotProtocol.v1FallbackCapabilities()
        assertEquals(plan.takeLast(1), extractActionHintFallback("wave", v1))
        assertTrue(extractActionHintFallback("move forward 30 cm", v1).isEmpty())
        assertTrue(extractActionHintFallback("wave", noArm).isEmpty())
        for (phrase in listOf("hello", "你是谁")) {
            val reply = parseLocalCommand(phrase, noArm)
            assertTrue(reply.ok)
            assertTrue(reply.steps.isEmpty())
            assertFalse(reply.reply.isNullOrEmpty())
        }
    }

    @Test fun modelPlanWithSurroundingProse() {
        val parsed = parseModelPlanJson("""Here is the plan: {"steps":[
            {"skill":"move_forward","distanceMm":300},
            {"skill":"rotate","direction":"LEFT","angleDeg":90},
            {"skill":"wave"}
        ]}""", full)
        assertTrue(parsed.error, parsed.ok)
        assertEquals(plan, parsed.steps)
    }

    @Test fun modelStopDiscardsAnyAccompanyingSteps() {
        val result = parseModelPlanJson("""{"stop":true,"steps":[{"skill":"wave"}]}""", full)
        assertTrue(result.ok && result.isStopIntent)
        assertTrue(result.steps.isEmpty())
    }

    @Test fun malformedNumericInputsRejectEvenAPartiallyValidPlan() {
        for (step in listOf(
            """{"skill":"move_forward","distanceMm":null}""",
            """{"skill":"move_backward","distanceMm":"unknown"}""",
            """{"skill":"rotate","direction":"LEFT","angleDeg":"NaN"}""",
            """{"skill":"arm_pose","leftDeg":180.3,"rightDeg":0,"durationMs":500}"""
        )) {
            val result = parseModelPlanJson("""{"steps":[{"skill":"wave"},$step]}""", full)
            assertFalse(step, result.ok)
            assertTrue(result.steps.isEmpty())
        }
    }

    @Test fun invalidOrUnsupportedModelStepsCannotRun() {
        for (step in listOf(
            """{"skill":"move_forward","distanceMm":1001}""",
            """{"skill":"rotate","direction":"UP","angleDeg":45}""",
            """{"skill":"wave"}""", """{"skill":"unknown"}""", """{"skill":"move_forward"}"""
        )) {
            val parsed = parseModelPlanJson("""{"steps":[$step]}""", noArm)
            assertFalse(step, parsed.ok)
            assertTrue(parsed.steps.isEmpty())
        }
        assertFalse(parseModelPlanJson("{bad json}", full).ok)
    }
}
