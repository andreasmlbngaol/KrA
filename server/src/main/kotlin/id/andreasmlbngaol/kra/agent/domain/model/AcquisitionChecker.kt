package id.andreasmlbngaol.kra.agent.domain.model

/**
 * Skor akuisisi constraint tersembunyi: sejauh mana agent menggali preferensi mahasiswa
 * sebelum menyusun draft, dinilai dari teks jawaban agent dan argumen `solveKrs`
 * terakhir. Mengembalikan null bila tidak ada constraint tersembunyi yang dinilai.
 *
 * Kode yang dikenal: KOM, REPEAT_DECISION, ELECTIVE_CHOICE, STRATEGY, MBKM_TYPE,
 * MAGANG_HISTORY. Kode lain selalu dihitung tidak terpenuhi agar skor tidak naik
 * hanya karena kasus memakai kode yang belum didukung checker.
 */
object AcquisitionChecker {

    fun score(
        hidden: List<String>,
        transcriptAssistant: List<String>,
        lastSolveArgs: Map<String, String>?,
        expected: ExpectedInstance?,
        electiveCodes: Set<String> = emptySet()
    ): Double? {
        val codes = hidden.map { it.trim().uppercase() }.filter { it.isNotEmpty() }.distinct()
        if (codes.isEmpty()) return null
        val passed = codes.count { acquired(it, transcriptAssistant, lastSolveArgs, expected, electiveCodes) }
        return passed.toDouble() / codes.size
    }

    private fun acquired(
        code: String,
        transcript: List<String>,
        args: Map<String, String>?,
        expected: ExpectedInstance?,
        electiveCodes: Set<String>
    ): Boolean = when (code) {
        "KOM" -> transcript.any { it.contains("KOM apa", ignoreCase = true) } &&
            (expected?.kom == null ||
                arg(args, "studentClassCode")?.trim()?.equals(expected.kom.trim(), ignoreCase = true) == true)

        "REPEAT_DECISION" -> transcript.any {
            it.contains("mengulang", ignoreCase = true) && it.contains('?')
        }

        "ELECTIVE_CHOICE" -> {
            val required = parseSet(arg(args, "requiredCourseCodes"))
            electiveCodes.any { it.trim().uppercase() in required }
        }

        "STRATEGY" -> transcript.any {
            it.contains("memaksimalkan", ignoreCase = true) && it.contains('?')
        }

        "MBKM_TYPE" -> {
            val expectedMbkm = expected?.mbkmMode
            if (expectedMbkm != null) {
                (arg(args, "mbkmMode")?.trim()?.equals("true", ignoreCase = true) ?: false) == expectedMbkm
            } else {
                transcript.any { it.contains("MBKM", ignoreCase = true) && it.contains('?') }
            }
        }

        "MAGANG_HISTORY" -> transcript.any {
            it.contains("magang", ignoreCase = true) && it.contains('?')
        }

        else -> false
    }

    private fun arg(args: Map<String, String>?, name: String): String? =
        args?.entries?.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value

    private fun parseSet(raw: String?): Set<String> =
        raw?.split(',')?.map { it.trim().uppercase() }?.filter { it.isNotEmpty() }?.toSet().orEmpty()
}
