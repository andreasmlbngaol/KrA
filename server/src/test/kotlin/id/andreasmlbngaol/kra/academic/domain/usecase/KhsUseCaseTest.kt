package id.andreasmlbngaol.kra.academic.domain.usecase

import id.andreasmlbngaol.kra.academic.domain.model.Course
import id.andreasmlbngaol.kra.academic.domain.model.Khs
import id.andreasmlbngaol.kra.academic.domain.repository.CourseRepository
import id.andreasmlbngaol.kra.academic.domain.repository.KhsRepository
import id.andreasmlbngaol.kra.core.enums.CourseType
import id.andreasmlbngaol.kra.core.enums.Grade
import id.andreasmlbngaol.kra.core.enums.SemesterType
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class KhsUseCaseTest {

    private val courseRepository = mockk<CourseRepository>()
    private val khsRepository = mockk<KhsRepository>()
    private val useCase = KhsUseCase(courseRepository, khsRepository)

    private fun khs(code: String, grade: Grade, semester: Int = 1) = Khs(
        nim = "230001",
        courseCode = code,
        classCode = "A",
        grade = grade,
        semesterTaken = semester,
        academicYear = 2026,
        semesterType = SemesterType.GENAP
    )

    private fun course(code: String, sks: Int = 3) = Course(
        code = code,
        name = code,
        sks = sks,
        normalSemester = 1,
        type = CourseType.REGULAR_MANDATORY
    )

    @Test
    fun `semester two quota follows the first semester ip`() {
        every { khsRepository.getKhsBySemester("230001", 1) } returns listOf(khs("ILK1101", Grade.C))
        every { courseRepository.getCourseByCode("ILK1101") } returns course("ILK1101")

        // IP = 2.00 -> 20 SKS, not the old unconditional 24 for previousSemester < 3.
        assertEquals(20, useCase.getMaxSks("230001", 1))
    }

    @Test
    fun `low first semester ip caps semester two at sixteen sks`() {
        every { khsRepository.getKhsBySemester("230001", 1) } returns listOf(khs("ILK1101", Grade.E))
        every { courseRepository.getCourseByCode("ILK1101") } returns course("ILK1101")

        assertEquals(16, useCase.getMaxSks("230001", 1))
    }

    @Test
    fun `repeatable mbkm flag excludes ppl but keeps etprof`() {
        val etprof = Course("ILK3102", "Etika Profesi", 2, 5, CourseType.REGULAR_MANDATORY)
        val ppl = Course("ILK4107", "Proyek Perangkat Lunak", 3, 7, CourseType.REGULAR_MANDATORY)

        every { khsRepository.getKhsByNim("230001") } returns listOf(
            khs("ILK3102", Grade.C),
            khs("ILK4107", Grade.C)
        )
        every { courseRepository.getOfferedCourses() } returns listOf(etprof, ppl)
        every { courseRepository.getCoursesByCodes(any()) } returns listOf(etprof, ppl)

        val byCode = useCase.getRepeatableCourses("230001", 6).associateBy { it.code }

        assertTrue(byCode.getValue("ILK3102").mbkmEligible)
        assertFalse(byCode.getValue("ILK4107").mbkmEligible)
    }
}
