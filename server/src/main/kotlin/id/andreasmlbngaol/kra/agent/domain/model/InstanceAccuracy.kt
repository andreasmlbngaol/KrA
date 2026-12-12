package id.andreasmlbngaol.kra.agent.domain.model

/** Score of one `solveKrs` invocation against its [ExpectedInstance]. */
data class InstanceScores(
    val accuracy: Double,
    val overActivation: Int,
    val underActivation: Int
)

/**
 * Pure scoring of the arguments of the last `solveKrs` call against the expected instance.
 *
 * Only fields that are non-null in [ExpectedInstance] are assessed (REQUIRED_SET,
 * EXCLUDED_SET, TARGET_SKS, MBKM_MODE, KOM, INTEREST). An item passes only on an exact
 * match. Over-activation counts surplus set elements, an MBKM/interest signal the case did
 * not expect, and a target above the expected one (0 means "maximum", so it is above every
 * finite expected target). Under-activation is the mirror image. KOM has no direction.
 *
 * Argument values arrive as the flat strings recorded for the tool call: sets are
 * comma-separated, numbers and booleans are their plain text form.
 */
object InstanceAccuracy {

    fun score(expected: ExpectedInstance?, actualArgs: Map<String, String>): InstanceScores? {
        if (expected == null) return null

        var assessed = 0
        var passed = 0
        var over = 0
        var under = 0

        expected.requiredCodes?.let { expectedCodes ->
            assessed++
            val exp = expectedCodes.map { it.trim().uppercase() }.filter { it.isNotEmpty() }.toSet()
            val act = parseSet(arg(actualArgs, "requiredCourseCodes"))
            if (act == exp) passed++
            over += (act - exp).size
            under += (exp - act).size
        }

        expected.excludedCodes?.let { expectedCodes ->
            assessed++
            val exp = expectedCodes.map { it.trim().uppercase() }.filter { it.isNotEmpty() }.toSet()
            val act = parseSet(arg(actualArgs, "excludedCourseCodes"))
            if (act == exp) passed++
            over += (act - exp).size
            under += (exp - act).size
        }

        expected.targetSks?.let { expectedTarget ->
            assessed++
            val act = arg(actualArgs, "targetSks")?.trim()?.toIntOrNull()
            when {
                act == expectedTarget -> passed++
                act == null -> under++
                act == 0 -> over++
                act > expectedTarget -> over++
                else -> under++
            }
        }

        expected.mbkmMode?.let { expectedMbkm ->
            assessed++
            val act = arg(actualArgs, "mbkmMode")?.trim()?.equals("true", ignoreCase = true) ?: false
            if (act == expectedMbkm) passed++
            else if (act) over++
            else under++
        }

        expected.kom?.let { expectedKom ->
            assessed++
            val act = arg(actualArgs, "studentClassCode")?.trim()?.uppercase().orEmpty()
            if (act == expectedKom.trim().uppercase()) passed++
        }

        expected.interestProvided?.let { expectedInterest ->
            assessed++
            val act = !arg(actualArgs, "interestWeights").isNullOrBlank()
            if (act == expectedInterest) passed++
            else if (act) over++
            else under++
        }

        if (assessed == 0) return null
        return InstanceScores(passed.toDouble() / assessed, over, under)
    }

    private fun arg(args: Map<String, String>, name: String): String? =
        args.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value

    private fun parseSet(raw: String?): Set<String> =
        raw?.split(',')?.map { it.trim().uppercase() }?.filter { it.isNotEmpty() }?.toSet().orEmpty()
}
