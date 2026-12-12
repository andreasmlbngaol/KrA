package id.andreasmlbngaol.kra.agent.domain.usecase

import id.andreasmlbngaol.kra.academic.domain.repository.KrsRepository
import id.andreasmlbngaol.kra.academic.domain.usecase.CourseUseCase
import id.andreasmlbngaol.kra.academic.domain.usecase.KrsValidationUseCase
import id.andreasmlbngaol.kra.academic.domain.usecase.StudentUseCase
import id.andreasmlbngaol.kra.agent.domain.model.AcquisitionChecker
import id.andreasmlbngaol.kra.agent.domain.model.ChatMetrics
import id.andreasmlbngaol.kra.agent.domain.model.EvaluationCase
import id.andreasmlbngaol.kra.agent.domain.model.EvaluationMetrics
import id.andreasmlbngaol.kra.agent.domain.model.EvaluationRunRecord
import id.andreasmlbngaol.kra.agent.domain.model.EvaluationRunResult
import id.andreasmlbngaol.kra.agent.domain.model.EvaluationSummary
import id.andreasmlbngaol.kra.agent.domain.model.ExpectedInstance
import id.andreasmlbngaol.kra.agent.domain.model.InstanceAccuracy
import id.andreasmlbngaol.kra.agent.domain.model.SurveyInstrument
import id.andreasmlbngaol.kra.agent.domain.model.SurveyResponseRecord
import id.andreasmlbngaol.kra.agent.domain.model.SurveyScoring
import id.andreasmlbngaol.kra.agent.domain.model.SurveySummary
import id.andreasmlbngaol.kra.agent.domain.model.ToolCallExpectation
import id.andreasmlbngaol.kra.agent.domain.repository.EvaluationRepository
import id.andreasmlbngaol.kra.agent.domain.repository.SurveyRepository
import id.andreasmlbngaol.kra.core.error.BadRequestException
import kotlinx.serialization.json.Json
import org.springframework.stereotype.Service

/**
 * Evaluation of the agent as described in the proposal: solution accuracy against
 * ground-truth cases, tool invocation precision/recall/F1, and TAM/SUS acceptance.
 *
 * The metric arithmetic itself lives in [EvaluationMetrics] (pure, unit-tested); this class
 * only assembles the case, the recorded turn, and the persistence call.
 */
@Service
class EvaluationUseCase(
    private val evaluationRepository: EvaluationRepository,
    private val surveyRepository: SurveyRepository,
    private val studentUseCase: StudentUseCase,
    private val krsRepository: KrsRepository,
    private val krsValidationUseCase: KrsValidationUseCase,
    private val courseUseCase: CourseUseCase
) {

    /** Creates or updates a ground-truth case (identified by its code). */
    fun saveCase(case: EvaluationCase): String {
        if (case.code.isBlank()) throw BadRequestException("Kode case tidak boleh kosong")
        if (studentUseCase.getStudentByNim(case.nim) == null) {
            throw BadRequestException("Mahasiswa dengan NIM ${case.nim} tidak ditemukan")
        }
        if (case.semester !in SEMESTER_RANGE) {
            throw BadRequestException("Semester harus ${SEMESTER_RANGE.first}..${SEMESTER_RANGE.last}")
        }
        val min = case.expectedMinSks
        val max = case.expectedMaxSks
        if (min != null && max != null && min > max) {
            throw BadRequestException("expectedMinSks tidak boleh lebih besar dari expectedMaxSks")
        }
        // Fail at authoring time: a malformed expectation would otherwise be scored as a
        // miss and silently depress the metric.
        case.expectedTools.forEach { raw ->
            try {
                ToolCallExpectation.parse(raw)
            } catch (e: IllegalArgumentException) {
                throw BadRequestException("expectedTools tidak valid: undefined")
            }
        }
        // expectedInstance arrives as JSON (typed in the DTO); parse it back so a malformed
        // instance fails at authoring time instead of being scored as a silent miss.
        case.expectedInstance?.let { instance ->
            try {
                val raw = Json.encodeToString(ExpectedInstance.serializer(), instance)
                val decoded = Json.decodeFromString(ExpectedInstance.serializer(), raw)
                require(decoded == instance) { "instance berubah setelah diparsing" }
            } catch (e: Exception) {
                throw BadRequestException("expectedInstance tidak valid: ${e.message}")
            }
        }
        return evaluationRepository.saveCase(case)
    }

    fun listCases(): List<EvaluationCase> = evaluationRepository.listCases()

    fun findCase(code: String): EvaluationCase? = evaluationRepository.findCase(code)

    /**
     * Measures one agent run against its case and stores the result.
     *
     * [courseCodes] are the courses present in the agent's final KRS proposal, used to check
     * that the solution contains every course the case expects.
     */
    fun recordRun(
        caseCode: String,
        chatId: String?,
        feasible: Boolean,
        totalSks: Int,
        courseCodes: List<String>,
        notes: String? = null,
        systemClaimed: Boolean = feasible,
        durationMs: Long? = null,
        llmCalls: Int? = null,
        toolCalls: Int? = null,
        totalTokens: Long? = null,
        questionsAsked: Int = 0,
        acquisitionScore: Double? = null,
        allChatIds: List<String> = emptyList()
    ): EvaluationRunResult {
        val case = evaluationRepository.findCase(caseCode)
            ?: throw BadRequestException("Case evaluasi '$caseCode' tidak ditemukan")

        // Driven multi-turn runs span several chat rows: score the tool calls of every
        // turn in order. Single-turn callers keep using [chatId] alone.
        val chatIds = if (allChatIds.isNotEmpty()) allChatIds else listOfNotNull(chatId)
        val actualCalls = chatIds.flatMap { evaluationRepository.toolCallsForChat(it) }
        val expectedCalls = case.expectedTools.map { ToolCallExpectation.parse(it) }
        val scores = EvaluationMetrics.nameOnlyScores(expectedCalls, actualCalls)
        val argAccuracy = EvaluationMetrics.argAccuracy(expectedCalls, actualCalls)
        val actualTools = actualCalls.map { it.tool }.distinct()

        val lastSolveArgs = actualCalls.lastOrNull { it.tool.equals("solveKrs", ignoreCase = true) }
            ?.arguments.orEmpty()
        val instanceScores = InstanceAccuracy.score(case.expectedInstance, lastSolveArgs)

        val (draftValid, validatorIssues) = draftValidity(case.nim, case.semester)

        val metrics = if (llmCalls == null || toolCalls == null || totalTokens == null || durationMs == null) {
            chatIds.mapNotNull { evaluationRepository.chatMetricsForChat(it) }
                .takeIf { it.isNotEmpty() }
                ?.let { list ->
                    ChatMetrics(
                        llmCalls = list.sumOf { it.llmCalls },
                        toolCalls = list.sumOf { it.toolCalls },
                        totalTokens = list.sumOf { it.totalTokens },
                        durationMs = list.sumOf { it.durationMs }
                    )
                }
        } else {
            null
        }

        val result = EvaluationRunResult(
            caseCode = case.code,
            chatId = chatId,
            feasible = feasible,
            totalSks = totalSks,
            precision = scores.precision,
            recall = scores.recall,
            f1 = scores.f1,
            solutionCorrect = isSolutionCorrect(case, feasible, totalSks, courseCodes),
            expectedTools = case.expectedTools,
            actualTools = actualTools,
            argAccuracy = argAccuracy,
            instanceAccuracy = instanceScores?.accuracy,
            overActivation = instanceScores?.overActivation ?: 0,
            underActivation = instanceScores?.underActivation ?: 0,
            draftValid = draftValid,
            systemClaimed = systemClaimed,
            validatorIssues = validatorIssues,
            acquisitionScore = acquisitionScore,
            questionsAsked = questionsAsked,
            durationMs = durationMs ?: metrics?.durationMs,
            llmCalls = llmCalls ?: metrics?.llmCalls,
            toolCalls = toolCalls ?: metrics?.toolCalls,
            totalTokens = totalTokens ?: metrics?.totalTokens
        )
        evaluationRepository.recordRun(result, notes)
        return result
    }

    /**
     * Outcome of one scripted multi-turn repetition, produced by the caller's drive
     * lambda (the controller, which owns the agent). [feasible], [totalSks] and
     * [courseCodes] describe the draft actually saved, so [recordRun] can score the
     * solution without knowing how the turns were produced.
     */
    data class DrivenOutcome(
        val transcriptAssistant: List<String>,
        val chatIds: List<String>,
        val draftSaved: Boolean,
        val durationMs: Long,
        val feasible: Boolean,
        val totalSks: Int,
        val courseCodes: List<String>
    )

    /**
     * Runs a case [repeat] times through [drive] and records every repetition.
     *
     * This class never calls the LLM itself: [drive] is supplied by the controller and
     * replays `case.scriptedTurns` through the public chat path. The only callers are
     * the on-demand `POST /cases/{code}/run` endpoint; nothing here runs at startup,
     * seeding, or page load.
     */
    suspend fun runDriven(
        caseCode: String,
        repeat: Int,
        drive: suspend (turns: List<String>) -> DrivenOutcome
    ): List<EvaluationRunResult> {
        if (repeat !in 1..5) throw BadRequestException("repeat harus dalam rentang 1 sampai 5")
        val case = evaluationRepository.findCase(caseCode)
            ?: throw BadRequestException("Case evaluasi '$caseCode' tidak ditemukan")
        if (case.scriptedTurns.isEmpty()) {
            throw BadRequestException("Case '$caseCode' belum memiliki scriptedTurns untuk dijalankan")
        }
        val electiveCodes = courseUseCase.getSemesterElectives(case.semester).map { it.code }.toSet()

        return (1..repeat).map {
            val outcome = drive(case.scriptedTurns)
            val questionsAsked = outcome.transcriptAssistant.count { it.contains('?') }
            val allCalls = outcome.chatIds.flatMap { id -> evaluationRepository.toolCallsForChat(id) }
            val lastSolveArgs = allCalls.lastOrNull { it.tool.equals("solveKrs", ignoreCase = true) }?.arguments
            val acquisitionScore = AcquisitionChecker.score(
                hidden = case.hiddenConstraints,
                transcriptAssistant = outcome.transcriptAssistant,
                lastSolveArgs = lastSolveArgs,
                expected = case.expectedInstance,
                electiveCodes = electiveCodes
            )
            val turnMetrics = outcome.chatIds.mapNotNull { evaluationRepository.chatMetricsForChat(it) }
            recordRun(
                caseCode = case.code,
                chatId = outcome.chatIds.lastOrNull(),
                feasible = outcome.feasible,
                totalSks = outcome.totalSks,
                courseCodes = outcome.courseCodes,
                systemClaimed = outcome.draftSaved,
                durationMs = outcome.durationMs.takeIf { it > 0 }
                    ?: turnMetrics.sumOf { it.durationMs }.takeIf { it > 0 },
                llmCalls = turnMetrics.sumOf { it.llmCalls }.takeIf { turnMetrics.isNotEmpty() },
                toolCalls = turnMetrics.sumOf { it.toolCalls }.takeIf { turnMetrics.isNotEmpty() },
                totalTokens = turnMetrics.sumOf { it.totalTokens }.takeIf { turnMetrics.isNotEmpty() },
                questionsAsked = questionsAsked,
                acquisitionScore = acquisitionScore,
                allChatIds = outcome.chatIds
            )
        }
    }

    /**
     * Independent verdict on the draft the agent actually saved for the case student: the
     * stored draft is re-validated with the same rules used to save it. An empty (or
     * unreadable) draft counts as one issue and never as valid.
     */
    private fun draftValidity(nim: String, semester: Int): Pair<Boolean, Int> = runCatching {
        val draft = krsRepository.getKrsByNim(nim, semester)
        if (draft.isEmpty()) {
            false to 1
        } else {
            val validation = krsValidationUseCase.validateDraft(nim, semester, draft.map { it.classOfferingId })
            val issues = validation.scheduleConflicts.size +
                validation.prerequisiteViolations.size +
                validation.duplicateCourses.size +
                if (validation.remainingSks < 0) 1 else 0 +
                if (!validation.electiveRequirement.satisfied) 1 else 0
            (issues == 0) to issues
        }
    }.getOrElse { false to 1 }

    fun summary(): EvaluationSummary = evaluationRepository.summary()

    /** Newest recorded runs, newest first, for the evaluation dashboard. */
    fun listRuns(limit: Int): List<EvaluationRunRecord> = evaluationRepository.listRuns(limit)

    /** Validates and stores one questionnaire; returns the computed score. */
    fun submitSurvey(nim: String, instrument: String, answers: Map<String, Int>): Double {
        if (studentUseCase.getStudentByNim(nim) == null) {
            throw BadRequestException("Mahasiswa dengan NIM $nim tidak ditemukan")
        }
        val parsed = runCatching { SurveyInstrument.valueOf(instrument.trim().uppercase()) }
            .getOrElse {
                throw BadRequestException(
                    "Instrumen harus salah satu dari: ${SurveyInstrument.entries.joinToString()}"
                )
            }
        val scores = try {
            SurveyScoring.score(parsed, answers)
        } catch (e: IllegalArgumentException) {
            throw BadRequestException(e.message ?: "Jawaban kuesioner tidak valid")
        }
        surveyRepository.save(nim, parsed, answers, scores)
        return scores.overall
    }

    fun surveySummary(): List<SurveySummary> = surveyRepository.summary()

    /** Newest questionnaire responses with every answer, newest first. */
    fun listSurveyResponses(limit: Int): List<SurveyResponseRecord> =
        surveyRepository.listResponses(limit)

    /**
     * A run is correct when the feasibility verdict matches, the SKS total is inside the
     * expected range, and every expected course is present in the proposed KRS.
     */
    private fun isSolutionCorrect(
        case: EvaluationCase,
        feasible: Boolean,
        totalSks: Int,
        courseCodes: List<String>
    ): Boolean {
        if (feasible != case.expectedFeasible) return false
        if (case.expectedMinSks != null && totalSks < case.expectedMinSks) return false
        if (case.expectedMaxSks != null && totalSks > case.expectedMaxSks) return false
        val proposed = courseCodes.toSet()
        return case.expectedCourseCodes.all { it in proposed }
    }

    private companion object {
        val SEMESTER_RANGE = 1..9
    }
}
