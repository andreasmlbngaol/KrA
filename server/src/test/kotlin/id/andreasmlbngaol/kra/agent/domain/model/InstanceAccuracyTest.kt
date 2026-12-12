package id.andreasmlbngaol.kra.agent.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/**
 * Pure tests for [InstanceAccuracy]: exact-match items, over-activation, under-activation.
 * No Spring, no database, no LLM.
 */
class InstanceAccuracyTest {

    @Test
    fun `full match scores one with no over or under activation`() {
        val expected = ExpectedInstance(
            requiredCodes = listOf("ILK3101", "ILK3102"),
            excludedCodes = listOf("ILK9999"),
            targetSks = 20,
            mbkmMode = false,
            kom = "A",
            interestProvided = true
        )
        val actual = mapOf(
            "requiredCourseCodes" to "ILK3101,ILK3102",
            "excludedCourseCodes" to "ILK9999",
            "targetSks" to "20",
            "mbkmMode" to "false",
            "studentClassCode" to "a",
            "interestWeights" to "ILK3101:0.9"
        )

        val scores = InstanceAccuracy.score(expected, actual)

        assertEquals(1.0, scores?.accuracy)
        assertEquals(0, scores?.overActivation)
        assertEquals(0, scores?.underActivation)
    }

    @Test
    fun `unexpected mbkm counts as over activation`() {
        val expected = ExpectedInstance(mbkmMode = false)
        val actual = mapOf("mbkmMode" to "true")

        val scores = InstanceAccuracy.score(expected, actual)

        assertEquals(0.0, scores?.accuracy)
        assertEquals(1, scores?.overActivation)
        assertEquals(0, scores?.underActivation)
    }

    @Test
    fun `missing required course counts as under activation`() {
        val expected = ExpectedInstance(requiredCodes = listOf("ILK3101", "ILK3102"))
        val actual = mapOf("requiredCourseCodes" to "ILK3101")

        val scores = InstanceAccuracy.score(expected, actual)

        assertEquals(0.0, scores?.accuracy)
        assertEquals(0, scores?.overActivation)
        assertEquals(1, scores?.underActivation)
    }

    @Test
    fun `no expected instance scores nothing`() {
        assertNull(InstanceAccuracy.score(null, mapOf("mbkmMode" to "true")))
        assertNull(InstanceAccuracy.score(ExpectedInstance(), emptyMap()))
    }
}
