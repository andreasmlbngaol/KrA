package id.andreasmlbngaol.kra.agent.domain.model

import kotlinx.serialization.Serializable
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.time.Instant

/** One evaluation scenario (ground truth) used to measure agent quality. */
data class EvaluationCase(
    val code: String,
    val nim: String,
    val semester: Int,
    val description: String,
    val expectedFeasible: Boolean,
    val expectedMinSks: Int? = null,
    val expectedMaxSks: Int? = null,
    val expectedTools: List<String> = emptyList(),
    val expectedCourseCodes: List<String> = emptyList(),
    val active: Boolean = true,
    val createdAt: Instant = Instant.EPOCH,
    val expectedInstance: ExpectedInstance? = null,
    val scriptedTurns: List<String> = emptyList(),
    val hiddenConstraints: List<String> = emptyList()
)

/**
 * Ground truth for one `solveKrs` invocation: the arguments the agent should pass.
 * Every field is nullable; only the non-null fields are scored (see [InstanceAccuracy]).
 */
@Serializable
data class ExpectedInstance(
    val requiredCodes: List<String>? = null,
    val excludedCodes: List<String>? = null,
    val targetSks: Int? = null,
    val mbkmMode: Boolean? = null,
    val kom: String? = null,
    val interestProvided: Boolean? = null
)

/**
 * One expected tool call: the tool name plus the arguments that must be present.
 *
 * Entries in [EvaluationCase.expectedTools] are either a bare name ("getKhs") or a name
 * with required arguments ("getKhs?semester=4"). Only the arguments written in the case
 * are checked; anything else the agent passes is ignored, so a case stays readable.
 */
data class ToolCallExpectation(
    val tool: String,
    val arguments: Map<String, String> = emptyMap()
) {
    /** Expectations with more arguments are matched first so a loose one cannot steal them. */
    val specificity: Int get() = arguments.size

    companion object {
        fun parse(raw: String): ToolCallExpectation {
            val text = raw.trim()
            require(text.isNotEmpty()) { "Nama tool pada expectedTools tidak boleh kosong" }
            val separator = text.indexOf('?')
            if (separator < 0) return ToolCallExpectation(text)

            val tool = text.substring(0, separator).trim()
            require(tool.isNotEmpty()) { "Nama tool tidak valid: $raw" }

            val arguments = text.substring(separator + 1)
                .split('&')
                .filter { it.isNotBlank() }
                .associate { pair ->
                    val equals = pair.indexOf('=')
                    require(equals > 0) { "Argumen tidak valid pada '$raw': $pair" }
                    decode(pair.substring(0, equals)) to decode(pair.substring(equals + 1))
                }
            return ToolCallExpectation(tool, arguments)
        }

        private fun decode(value: String): String =
            URLDecoder.decode(value, StandardCharsets.UTF_8)
    }
}

/** One tool invocation actually recorded for a chat turn. */
data class RecordedToolCall(
    val tool: String,
    val arguments: Map<String, String> = emptyMap()
)

/** Result of comparing one agent run against an [EvaluationCase]. */
data class EvaluationRunResult(
    val caseCode: String,
    val chatId: String?,
    val feasible: Boolean,
    val totalSks: Int,
    val precision: Double,
    val recall: Double,
    val f1: Double,
    val solutionCorrect: Boolean,
    val expectedTools: List<String> = emptyList(),
    val actualTools: List<String> = emptyList(),
    val argAccuracy: Double? = null,
    val instanceAccuracy: Double? = null,
    val overActivation: Int = 0,
    val underActivation: Int = 0,
    val draftValid: Boolean? = null,
    val systemClaimed: Boolean = false,
    val validatorIssues: Int = 0,
    val acquisitionScore: Double? = null,
    val questionsAsked: Int = 0,
    val durationMs: Long? = null,
    val llmCalls: Int? = null,
    val toolCalls: Int? = null,
    val totalTokens: Long? = null
)

/** Aggregate of every recorded evaluation run. New aggregates ignore nulls per column. */
data class EvaluationSummary(
    val totalRuns: Long,
    val correctRuns: Long,
    val solutionAccuracy: Double,
    val avgPrecision: Double,
    val avgRecall: Double,
    val avgF1: Double,
    val argAccuracyAvg: Double? = null,
    val instanceAccuracyAvg: Double? = null,
    val falseFeasibleRate: Double? = null,
    val acquisitionAvg: Double? = null,
    val tokenAvg: Double? = null,
    val tokenStddev: Double? = null,
    val callAvg: Double? = null,
    val callStddev: Double? = null,
    val durationAvgMs: Double? = null
)

/** Questionnaire instrument. */
enum class SurveyInstrument {
    TAM,
    SUS
}

/** One stored run, flattened with its case metadata for the evaluation dashboard. */
data class EvaluationRunRecord(
    val caseCode: String,
    val chatId: String?,
    val timestamp: Instant,
    val feasible: Boolean,
    val totalSks: Int,
    val precision: Double,
    val recall: Double,
    val f1: Double,
    val solutionCorrect: Boolean,
    val expectedTools: List<String>,
    val actualTools: List<String>,
    val notes: String?,
    val argAccuracy: Double? = null,
    val instanceAccuracy: Double? = null,
    val overActivation: Int = 0,
    val underActivation: Int = 0,
    val draftValid: Boolean? = null,
    val systemClaimed: Boolean = false,
    val validatorIssues: Int = 0,
    val acquisitionScore: Double? = null,
    val questionsAsked: Int = 0,
    val durationMs: Long? = null,
    val llmCalls: Int? = null,
    val toolCalls: Int? = null,
    val totalTokens: Long? = null
)

/** Token/call/duration counters of one chat turn, copied from `chat_history`. */
data class ChatMetrics(
    val llmCalls: Int,
    val toolCalls: Int,
    val totalTokens: Long,
    val durationMs: Long
)

/** Aggregate of one questionnaire instrument. */
data class SurveySummary(
    val instrument: SurveyInstrument,
    val responses: Long,
    val avgScore: Double
)

/** One stored questionnaire response together with its item answers. */
data class SurveyResponseRecord(
    val nim: String,
    val instrument: SurveyInstrument,
    val submittedAt: Instant,
    val score: Double,
    val susScore: Double? = null,
    val puScore: Double? = null,
    val peouScore: Double? = null,
    val answers: Map<String, Int>
)
