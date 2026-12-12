package id.andreasmlbngaol.kra.agent.presentation

import ai.koog.prompt.llm.LLModel
import id.andreasmlbngaol.kra.academic.domain.repository.KrsRepository
import id.andreasmlbngaol.kra.academic.domain.usecase.CourseUseCase
import id.andreasmlbngaol.kra.academic.domain.usecase.KrsUseCase
import id.andreasmlbngaol.kra.academic.domain.usecase.StudentUseCase
import id.andreasmlbngaol.kra.agent.data.KrsAgent
import id.andreasmlbngaol.kra.agent.data.session.SessionTokenRegistry
import id.andreasmlbngaol.kra.agent.domain.model.AgentToolCallLog
import id.andreasmlbngaol.kra.agent.domain.model.EvaluationCase
import id.andreasmlbngaol.kra.agent.domain.model.EvaluationRunResult
import id.andreasmlbngaol.kra.agent.domain.model.TurnMetrics
import id.andreasmlbngaol.kra.agent.domain.repository.ChatHistoryRepository
import id.andreasmlbngaol.kra.agent.domain.repository.ToolCallLogRepository
import id.andreasmlbngaol.kra.agent.domain.usecase.EvaluationUseCase
import id.andreasmlbngaol.kra.agent.presentation.dto.EvaluationCaseDto
import id.andreasmlbngaol.kra.agent.presentation.dto.EvaluationCaseListResponse
import id.andreasmlbngaol.kra.agent.presentation.dto.EvaluationCaseRequest
import id.andreasmlbngaol.kra.agent.presentation.dto.EvaluationCaseSavedResponse
import id.andreasmlbngaol.kra.agent.presentation.dto.EvaluationRunBatchResponse
import id.andreasmlbngaol.kra.agent.presentation.dto.EvaluationRunDto
import id.andreasmlbngaol.kra.agent.presentation.dto.EvaluationRunListResponse
import id.andreasmlbngaol.kra.agent.presentation.dto.EvaluationRunRequest
import id.andreasmlbngaol.kra.agent.presentation.dto.EvaluationRunResponse
import id.andreasmlbngaol.kra.agent.presentation.dto.EvaluationSummaryResponse
import id.andreasmlbngaol.kra.agent.presentation.dto.SurveyAnswerDto
import id.andreasmlbngaol.kra.agent.presentation.dto.SurveyResponseDto
import id.andreasmlbngaol.kra.agent.presentation.dto.SurveyResponseListResponse
import id.andreasmlbngaol.kra.agent.presentation.dto.SurveySubmitRequest
import id.andreasmlbngaol.kra.agent.presentation.dto.SurveySubmitResponse
import id.andreasmlbngaol.kra.agent.presentation.dto.SurveySummaryDto
import id.andreasmlbngaol.kra.agent.presentation.dto.SurveySummaryResponse
import id.andreasmlbngaol.kra.core.error.BadRequestException
import kotlinx.coroutines.runBlocking
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.Collections
import java.util.UUID

/**
 * Evaluation endpoints (INTENTIONALLY WITHOUT AUTH - used internally by the researcher):
 * authoring ground-truth cases, measuring a turn against a case, and reading the aggregate
 * accuracy / tool metrics plus the TAM-SUS acceptance results.
 */
@RestController
@RequestMapping("/api/evaluation")
class EvaluationController(
    private val evaluationUseCase: EvaluationUseCase,
    private val krsAgent: KrsAgent,
    private val studentUseCase: StudentUseCase,
    private val sessionTokens: SessionTokenRegistry,
    private val chatHistory: ChatHistoryRepository,
    private val toolCallLog: ToolCallLogRepository,
    private val llModel: LLModel,
    private val krsRepository: KrsRepository,
    private val krsUseCase: KrsUseCase,
    private val courseUseCase: CourseUseCase
) {

    /** Creates or updates a ground-truth case (upsert by [EvaluationCaseRequest.code]). */
    @PostMapping("/cases")
    fun saveCase(@RequestBody request: EvaluationCaseRequest): EvaluationCaseSavedResponse {
        val id = evaluationUseCase.saveCase(
            EvaluationCase(
                code = request.code,
                nim = request.nim,
                semester = request.semester,
                description = request.description,
                expectedFeasible = request.expectedFeasible,
                expectedMinSks = request.expectedMinSks,
                expectedMaxSks = request.expectedMaxSks,
                expectedTools = request.expectedTools,
                expectedCourseCodes = request.expectedCourseCodes,
                expectedInstance = request.expectedInstance,
                scriptedTurns = request.scriptedTurns,
                hiddenConstraints = request.hiddenConstraints
            )
        )
        return EvaluationCaseSavedResponse(id = id, code = request.code)
    }

    @GetMapping("/cases")
    fun listCases(): EvaluationCaseListResponse {
        val cases = evaluationUseCase.listCases()
        return EvaluationCaseListResponse(
            count = cases.size,
            cases = cases.map {
                EvaluationCaseDto(
                    code = it.code,
                    nim = it.nim,
                    semester = it.semester,
                    description = it.description,
                    expectedFeasible = it.expectedFeasible,
                    expectedMinSks = it.expectedMinSks,
                    expectedMaxSks = it.expectedMaxSks,
                    expectedTools = it.expectedTools,
                    expectedCourseCodes = it.expectedCourseCodes,
                    active = it.active,
                    createdAt = it.createdAt.toString(),
                    expectedInstance = it.expectedInstance,
                    scriptedTurns = it.scriptedTurns,
                    hiddenConstraints = it.hiddenConstraints
                )
            }
        )
    }

    /**
     * Measures a case. With [EvaluationRunRequest.chatId] it scores one already observed
     * turn (the original behaviour, response shape unchanged). Without a chatId it drives
     * the case script itself through the public chat path, [EvaluationRunRequest.repeat]
     * times (default 1, at most 5), and returns every repetition. This endpoint is the
     * only place that ever runs the agent for evaluation.
     */
    @PostMapping("/cases/{code}/run")
    fun recordRun(
        @PathVariable code: String,
        @RequestBody request: EvaluationRunRequest
    ): Any = runBlocking {
        if (request.chatId != null) {
            val feasible = request.feasible
                ?: throw BadRequestException("feasible wajib diisi bila chatId diisi")
            val totalSks = request.totalSks
                ?: throw BadRequestException("totalSks wajib diisi bila chatId diisi")
            evaluationUseCase.recordRun(
                caseCode = code,
                chatId = request.chatId,
                feasible = feasible,
                totalSks = totalSks,
                courseCodes = request.courseCodes,
                notes = request.notes,
                systemClaimed = request.systemClaimed ?: feasible,
                durationMs = request.durationMs,
                llmCalls = request.llmCalls,
                toolCalls = request.toolCalls,
                totalTokens = request.totalTokens,
                questionsAsked = request.questionsAsked,
                acquisitionScore = request.acquisitionScore
            ).toResponse()
        } else {
            val case = evaluationUseCase.findCase(code)
                ?: throw BadRequestException("Case evaluasi '$code' tidak ditemukan")
            val semester = studentUseCase.getStudentByNim(case.nim)?.semester ?: case.semester
            val results = evaluationUseCase.runDriven(code, request.repeat ?: 1) { turns ->
                driveScript(case.nim, case.semester, semester, turns)
            }
            EvaluationRunBatchResponse(count = results.size, runs = results.map { it.toResponse() })
        }
    }

    /**
     * Replays [turns] for the case student through the same chat path as the public chat
     * endpoint (contextual token message, question guard, turn recording), starting from
     * an empty draft so repetitions cannot inherit each other's leftovers.
     */
    private suspend fun driveScript(
        nim: String,
        draftSemester: Int,
        promptSemester: Int,
        turns: List<String>
    ): EvaluationUseCase.DrivenOutcome {
        krsRepository.getKrsByNim(nim, draftSemester).forEach { entry ->
            krsRepository.deleteDraftItem(nim, entry.classOfferingId, draftSemester)
        }
        val sessionId = UUID.randomUUID().toString()
        val token = sessionTokens.issue(nim, sessionId)
        val startedAt = System.currentTimeMillis()
        val transcript = mutableListOf<String>()
        val chatIds = mutableListOf<String>()
        var draftSaved = false

        for (message in turns) {
            val turnStartedAt = System.currentTimeMillis()
            val steps = Collections.synchronizedList(mutableListOf<String>())
            val metrics = TurnMetrics()
            val response = krsAgent.run(
                agentInput = buildContextualMessage(token, message),
                sessionId = sessionId,
                semester = promptSemester,
                metrics = metrics,
                onStep = { steps.add(it) },
                onDraftSaved = { draftSaved = true }
            )
            val finalResponse = ensureQuestionAnswered(
                agent = krsAgent,
                sessionToken = token,
                message = message,
                response = response,
                semester = promptSemester,
                sessionId = sessionId,
                metrics = metrics
            )
            chatIds += recordTurn(nim, sessionId, message, finalResponse, turnStartedAt, steps, metrics)
            transcript += finalResponse
        }

        val draftItems = krsUseCase.getKrsDraftDetails(nim, draftSemester)
        val courseCodes = draftItems.map { it.courseCode }
        return EvaluationUseCase.DrivenOutcome(
            transcriptAssistant = transcript,
            chatIds = chatIds,
            draftSaved = draftSaved,
            durationMs = System.currentTimeMillis() - startedAt,
            feasible = draftItems.isNotEmpty(),
            totalSks = courseUseCase.getTotalSksByCodes(courseCodes),
            courseCodes = courseCodes
        )
    }

    /** Records one driven turn plus its tool calls, mirroring the public chat endpoint. */
    private fun recordTurn(
        nim: String,
        sessionId: String,
        message: String,
        response: String,
        startedAt: Long,
        steps: List<String>,
        metrics: TurnMetrics
    ): String {
        val chatId = chatHistory.record(
            nim = nim,
            sessionId = sessionId,
            request = message,
            response = response,
            status = "final",
            streamed = false,
            durationMs = System.currentTimeMillis() - startedAt,
            steps = steps.toList(),
            metrics = metrics,
            model = llModel.id
        )
        toolCallLog.recordAll(
            metrics.toolCalls.map {
                AgentToolCallLog(
                    chatId = chatId,
                    nim = nim,
                    sessionId = sessionId,
                    seq = it.seq,
                    toolName = it.toolName,
                    arguments = it.arguments,
                    status = it.status,
                    durationMs = it.durationMs,
                    resultSize = it.resultSize,
                    timestamp = it.timestamp
                )
            }
        )
        return chatId
    }

    private fun EvaluationRunResult.toResponse(): EvaluationRunResponse = EvaluationRunResponse(
        caseCode = caseCode,
        feasible = feasible,
        totalSks = totalSks,
        precision = precision,
        recall = recall,
        f1 = f1,
        solutionCorrect = solutionCorrect,
        expectedTools = expectedTools,
        actualTools = actualTools,
        argAccuracy = argAccuracy,
        instanceAccuracy = instanceAccuracy,
        overActivation = overActivation,
        underActivation = underActivation,
        draftValid = draftValid,
        systemClaimed = systemClaimed,
        validatorIssues = validatorIssues,
        acquisitionScore = acquisitionScore,
        questionsAsked = questionsAsked,
        durationMs = durationMs,
        llmCalls = llmCalls,
        toolCalls = toolCalls,
        totalTokens = totalTokens
    )

    @GetMapping("/summary")
    fun summary(): EvaluationSummaryResponse {
        val s = evaluationUseCase.summary()
        return EvaluationSummaryResponse(
            totalRuns = s.totalRuns,
            correctRuns = s.correctRuns,
            solutionAccuracy = s.solutionAccuracy,
            avgPrecision = s.avgPrecision,
            avgRecall = s.avgRecall,
            avgF1 = s.avgF1,
            argAccuracyAvg = s.argAccuracyAvg,
            instanceAccuracyAvg = s.instanceAccuracyAvg,
            falseFeasibleRate = s.falseFeasibleRate,
            acquisitionAvg = s.acquisitionAvg,
            tokenAvg = s.tokenAvg,
            tokenStddev = s.tokenStddev,
            callAvg = s.callAvg,
            callStddev = s.callStddev,
            durationAvgMs = s.durationAvgMs
        )
    }

    /** Newest recorded runs, including the tools expected vs actually used. */
    @GetMapping("/runs")
    fun listRuns(@RequestParam(defaultValue = "100") limit: Int): EvaluationRunListResponse {
        val runs = evaluationUseCase.listRuns(limit.coerceIn(1, 500))
        return EvaluationRunListResponse(
            count = runs.size,
            runs = runs.map {
                EvaluationRunDto(
                    caseCode = it.caseCode,
                    chatId = it.chatId,
                    timestamp = it.timestamp.toString(),
                    feasible = it.feasible,
                    totalSks = it.totalSks,
                    precision = it.precision,
                    recall = it.recall,
                    f1 = it.f1,
                    solutionCorrect = it.solutionCorrect,
                    expectedTools = it.expectedTools,
                    actualTools = it.actualTools,
                    notes = it.notes,
                    argAccuracy = it.argAccuracy,
                    instanceAccuracy = it.instanceAccuracy,
                    overActivation = it.overActivation,
                    underActivation = it.underActivation,
                    draftValid = it.draftValid,
                    systemClaimed = it.systemClaimed,
                    validatorIssues = it.validatorIssues,
                    acquisitionScore = it.acquisitionScore,
                    questionsAsked = it.questionsAsked,
                    durationMs = it.durationMs,
                    llmCalls = it.llmCalls,
                    toolCalls = it.toolCalls,
                    totalTokens = it.totalTokens
                )
            }
        )
    }

    /** Stores one TAM or SUS questionnaire; returns the computed score. */
    @PostMapping("/survey")
    fun submitSurvey(@RequestBody request: SurveySubmitRequest, auth: Authentication): SurveySubmitResponse {
        val score = evaluationUseCase.submitSurvey(
            nim = auth.name,
            instrument = request.instrument,
            answers = request.answers
        )
        return SurveySubmitResponse(instrument = request.instrument.uppercase(), score = score)
    }

    @GetMapping("/survey/summary")
    fun surveySummary(): SurveySummaryResponse = SurveySummaryResponse(
        instruments = evaluationUseCase.surveySummary().map {
            SurveySummaryDto(it.instrument.name, it.responses, it.avgScore)
        }
    )

    /** Newest questionnaire responses with every item answer. */
    @GetMapping("/survey/responses")
    fun surveyResponses(@RequestParam(defaultValue = "100") limit: Int): SurveyResponseListResponse {
        val responses = evaluationUseCase.listSurveyResponses(limit.coerceIn(1, 500))
        return SurveyResponseListResponse(
            count = responses.size,
            responses = responses.map {
                SurveyResponseDto(
                    nim = it.nim,
                    instrument = it.instrument.name,
                    submittedAt = it.submittedAt.toString(),
                    score = it.score,
                    susScore = it.susScore,
                    puScore = it.puScore,
                    peouScore = it.peouScore,
                    answers = it.answers.map { (item, likert) -> SurveyAnswerDto(item, likert) }
                        .sortedBy { it.itemCode }
                )
            }
        )
    }
}
