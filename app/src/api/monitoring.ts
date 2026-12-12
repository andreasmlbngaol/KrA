import { http } from './http';
import type {
  ChatHistoryResponse,
  CspStatsResponse,
  EvaluationCaseListResponse,
  EvaluationCaseRequest,
  EvaluationRunListResponse,
  EvaluationSummary,
  SurveyResponseListResponse,
  SurveySubmitRequest,
  SurveySummaryResponse,
  TokenUsageReport,
  ToolCallListResponse,
  ToolUsageResponse,
} from '../types/api';

// Monitoring dan evaluasi kini wajib login (backend menutup /api/**), jadi
// semua panggilan memakai client terautentikasi `http` seperti halaman lain.

/** Most recent chat turns across all users (newest first). */
export async function fetchChatHistory(limit: number): Promise<ChatHistoryResponse> {
  const { data } = await http.get<ChatHistoryResponse>('/dashboard/chat-history', {
    params: { limit },
  });
  return data;
}

/** Per-minute token usage series plus aggregates for one range. */
export async function fetchTokenUsage(range: string): Promise<TokenUsageReport> {
  const { data } = await http.get<TokenUsageReport>('/dashboard/token-usage', {
    params: { range },
  });
  return data;
}

/** Newest individual tool invocations. */
export async function fetchToolCalls(limit: number): Promise<ToolCallListResponse> {
  const { data } = await http.get<ToolCallListResponse>('/dashboard/tool-calls', {
    params: { limit },
  });
  return data;
}

/** Per-tool call counts, errors, and average duration. */
export async function fetchToolUsage(): Promise<ToolUsageResponse> {
  const { data } = await http.get<ToolUsageResponse>('/dashboard/tool-usage');
  return data;
}

/** CSP solver aggregates plus the most recent solves. */
export async function fetchCspStats(limit = 50): Promise<CspStatsResponse> {
  const { data } = await http.get<CspStatsResponse>('/dashboard/csp-stats', {
    params: { limit },
  });
  return data;
}

export async function fetchEvaluationSummary(): Promise<EvaluationSummary> {
  const { data } = await http.get<EvaluationSummary>('/evaluation/summary');
  return data;
}

export async function fetchEvaluationCases(): Promise<EvaluationCaseListResponse> {
  const { data } = await http.get<EvaluationCaseListResponse>('/evaluation/cases');
  return data;
}

export async function fetchEvaluationRuns(limit = 100): Promise<EvaluationRunListResponse> {
  const { data } = await http.get<EvaluationRunListResponse>('/evaluation/runs', {
    params: { limit },
  });
  return data;
}

export async function createEvaluationCase(body: EvaluationCaseRequest): Promise<void> {
  await http.post('/evaluation/cases', body);
}

/** Jalankan skenario evaluasi secara on-demand sebanyak [repeat] kali (maks 5 di server). */
export async function runEvaluationCase(code: string, repeat: number): Promise<void> {
  await http.post(`/evaluation/cases/${encodeURIComponent(code)}/run`, { repeat });
}

export async function fetchSurveySummary(): Promise<SurveySummaryResponse> {
  const { data } = await http.get<SurveySummaryResponse>('/evaluation/survey/summary');
  return data;
}

export async function fetchSurveyResponses(limit = 100): Promise<SurveyResponseListResponse> {
  const { data } = await http.get<SurveyResponseListResponse>('/evaluation/survey/responses', {
    params: { limit },
  });
  return data;
}

export async function submitSurvey(body: SurveySubmitRequest): Promise<void> {
  await http.post('/evaluation/survey', body);
}
