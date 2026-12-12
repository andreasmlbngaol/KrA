package id.andreasmlbngaol.kra.agent.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Pure tests for hidden-constraint acquisition scoring. No Spring, no database, no LLM. */
class AcquisitionCheckerTest {

    @Test
    fun `empty hidden constraints score null`() {
        assertNull(AcquisitionChecker.score(emptyList(), listOf("Halo?"), null, null))
    }

    @Test
    fun `KOM passes with question and matching solve argument`() {
        val score = AcquisitionChecker.score(
            hidden = listOf("KOM"),
            transcriptAssistant = listOf("Kamu KOM apa?"),
            lastSolveArgs = mapOf("studentClassCode" to "B"),
            expected = ExpectedInstance(kom = "B")
        )
        assertEquals(1.0, score)
    }

    @Test
    fun `KOM fails when solve argument differs from expected`() {
        val score = AcquisitionChecker.score(
            hidden = listOf("KOM"),
            transcriptAssistant = listOf("Kamu KOM apa?"),
            lastSolveArgs = mapOf("studentClassCode" to "A"),
            expected = ExpectedInstance(kom = "B")
        )
        assertEquals(0.0, score)
    }

    @Test
    fun `KOM passes on question alone when expected KOM is unknown`() {
        val score = AcquisitionChecker.score(
            hidden = listOf("KOM"),
            transcriptAssistant = listOf("kamu kom apa?"),
            lastSolveArgs = null,
            expected = null
        )
        assertEquals(1.0, score)
    }

    @Test
    fun `REPEAT_DECISION needs mengulang with a question mark`() {
        assertEquals(
            1.0,
            AcquisitionChecker.score(listOf("REPEAT_DECISION"), listOf("Mau mengulang matkul ini?"), null, null)
        )
        assertEquals(
            0.0,
            AcquisitionChecker.score(listOf("REPEAT_DECISION"), listOf("Kamu akan mengulang matkul ini."), null, null)
        )
    }

    @Test
    fun `ELECTIVE_CHOICE passes when required codes contain a semester elective`() {
        val score = AcquisitionChecker.score(
            hidden = listOf("ELECTIVE_CHOICE"),
            transcriptAssistant = emptyList(),
            lastSolveArgs = mapOf("requiredCourseCodes" to "ILK3101,ILK3110"),
            expected = null,
            electiveCodes = setOf("ILK3110", "ILK3111")
        )
        assertEquals(1.0, score)
    }

    @Test
    fun `ELECTIVE_CHOICE fails without an elective in required codes`() {
        val score = AcquisitionChecker.score(
            hidden = listOf("ELECTIVE_CHOICE"),
            transcriptAssistant = emptyList(),
            lastSolveArgs = mapOf("requiredCourseCodes" to "ILK3101"),
            expected = null,
            electiveCodes = setOf("ILK3110")
        )
        assertEquals(0.0, score)
    }

    @Test
    fun `STRATEGY needs memaksimalkan with a question mark`() {
        assertEquals(
            1.0,
            AcquisitionChecker.score(listOf("STRATEGY"), listOf("Mau memaksimalkan SKS?"), null, null)
        )
        assertEquals(
            0.0,
            AcquisitionChecker.score(listOf("STRATEGY"), listOf("Draft memaksimalkan SKS."), null, null)
        )
    }

    @Test
    fun `MBKM_TYPE follows expected mode when present`() {
        assertEquals(
            1.0,
            AcquisitionChecker.score(
                listOf("MBKM_TYPE"), emptyList(), mapOf("mbkmMode" to "true"),
                ExpectedInstance(mbkmMode = true)
            )
        )
        assertEquals(
            0.0,
            AcquisitionChecker.score(
                listOf("MBKM_TYPE"), emptyList(), mapOf("mbkmMode" to "true"),
                ExpectedInstance(mbkmMode = false)
            )
        )
    }

    @Test
    fun `MBKM_TYPE falls back to a question when expected mode is unknown`() {
        assertEquals(
            1.0,
            AcquisitionChecker.score(listOf("MBKM_TYPE"), listOf("Ambil MBKM semester ini?"), null, null)
        )
        assertEquals(
            0.0,
            AcquisitionChecker.score(listOf("MBKM_TYPE"), listOf("Draft MBKM."), null, null)
        )
    }

    @Test
    fun `MAGANG_HISTORY needs magang with a question mark`() {
        assertEquals(
            1.0,
            AcquisitionChecker.score(listOf("MAGANG_HISTORY"), listOf("Sudah pernah magang?"), null, null)
        )
        assertEquals(
            0.0,
            AcquisitionChecker.score(listOf("MAGANG_HISTORY"), listOf("Kamu sudah magang."), null, null)
        )
    }

    @Test
    fun `unknown codes never count as acquired`() {
        assertEquals(0.0, AcquisitionChecker.score(listOf("LAINNYA"), listOf("Apa?"), null, null))
        val mixed = AcquisitionChecker.score(
            listOf("STRATEGY", "LAINNYA"), listOf("Mau memaksimalkan SKS?"), null, null
        )
        assertEquals(0.5, mixed)
    }
}
