package id.andreasmlbngaol.kra.academic.domain.model.rules

import id.andreasmlbngaol.kra.academic.domain.model.Course
import id.andreasmlbngaol.kra.core.enums.CourseType
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AcademicRulesTest {

    private fun course(code: String, type: CourseType) = Course(
        code = code,
        name = code,
        sks = 2,
        normalSemester = 5,
        type = type
    )

    @Test
    fun `mbkm convertible covers regular courses except ppl and tugas akhir`() {
        // Etika Profesi / Metodologi Penelitian, Kerja Praktek, and electives convert.
        assertTrue(AcademicRules.isMbkmConvertible(course("ILK3102", CourseType.REGULAR_MANDATORY)))
        assertTrue(AcademicRules.isMbkmConvertible(course("ILK3101", CourseType.REGULAR_MANDATORY)))
        assertTrue(AcademicRules.isMbkmConvertible(course("ILK4202", CourseType.REGULAR_MANDATORY)))
        assertTrue(AcademicRules.isMbkmConvertible(course("ILK3301", CourseType.REGULAR_ELECTIVE)))

        // Proyek Perangkat Lunak and Tugas Akhir never convert, and neither do MKWK/MKWU.
        assertFalse(AcademicRules.isMbkmConvertible(course("ILK4107", CourseType.REGULAR_MANDATORY)))
        assertFalse(AcademicRules.isMbkmConvertible(course("ILK4299", CourseType.REGULAR_MANDATORY)))
        assertFalse(AcademicRules.isMbkmConvertible(course("USU1101", CourseType.MKWK)))
        assertFalse(AcademicRules.isMbkmConvertible(course("USU3101", CourseType.MKWU)))
    }
}
