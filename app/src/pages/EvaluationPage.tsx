import { useState } from 'react';
import { gooeyToast } from 'goey-toast';
import {
  createEvaluationCase,
  fetchEvaluationCases,
  fetchEvaluationRuns,
  fetchEvaluationSummary,
  fetchSurveyResponses,
  fetchSurveySummary,
  runEvaluationCase,
} from '../api/monitoring';
import { MonitoringLayout } from '../components/monitoring/MonitoringLayout';
import {
  Badge,
  Card,
  EmptyState,
  PageHeader,
  Select,
  StatTile,
  StatusBadge,
  ToolbarButton,
} from '../components/monitoring/primitives';
import { IconCheck, IconEvaluation, IconRefresh } from '../components/monitoring/icons';
import { useResource } from '../components/monitoring/useResource';
import { formatDateTime } from '../utils/datetime';
import { errorMessage } from '../utils/error';
import { formatDecimal, formatInt as num, formatPercent as pct } from '../utils/number';
import type { ExpectedInstance } from '../types/api';

const REFRESH_MS = 60_000;

const LIMIT_OPTIONS = [
  { value: 50, label: '50 data' },
  { value: 100, label: '100 data' },
  { value: 200, label: '200 data' },
  { value: 500, label: '500 data' },
];

type Tab = 'runs' | 'survey';

const INPUT_CLS =
  'w-full rounded-lg border border-neutral-200 bg-white px-3 py-2 text-xs text-neutral-700 outline-hidden transition focus:border-usu';
const LABEL_CLS = 'block text-[11px] font-semibold text-neutral-500';

const EMPTY_FORM = {
  code: '',
  nim: '',
  semester: '',
  description: '',
  expectedFeasible: true,
  minSks: '',
  maxSks: '',
  tools: '',
  courses: '',
  scripted: '',
  hidden: '',
  instance: '',
};

/** Pecah textarea menjadi satu entri per baris (format expectedTools dan scriptedTurns backend). */
function toLines(text: string): string[] {
  return text
    .split('\n')
    .map((line) => line.trim())
    .filter(Boolean);
}

/** Pecah input koma menjadi daftar kode. */
function toList(text: string): string[] {
  return text
    .split(',')
    .map((part) => part.trim())
    .filter(Boolean);
}

/** Persen dari nilai 0..1, atau strip bila metrik belum tersedia. */
function pctOrDash(value: number | null | undefined): string {
  return value == null ? '-' : pct(value * 100);
}

/** Durasi singkat: milidetik di bawah 1 detik, selain itu detik. */
function formatDuration(ms: number | null | undefined): string {
  if (ms == null) return '-';
  return ms < 1000 ? `${num(ms)} ms` : `${formatDecimal(ms / 1000)} dtk`;
}

export function EvaluationPage() {
  const [tab, setTab] = useState<Tab>('runs');
  const [limit, setLimit] = useState(100);
  const [openRun, setOpenRun] = useState<string | null>(null);
  const [openSurvey, setOpenSurvey] = useState<string | null>(null);
  const [showCaseForm, setShowCaseForm] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [savingCase, setSavingCase] = useState(false);
  const [repeatByCase, setRepeatByCase] = useState<Record<string, number>>({});
  const [runningCode, setRunningCode] = useState<string | null>(null);

  const resource = useResource(
    () =>
      Promise.all([
        fetchEvaluationSummary(),
        fetchEvaluationCases(),
        fetchEvaluationRuns(limit),
        fetchSurveySummary(),
        fetchSurveyResponses(limit),
      ]).then(([summary, cases, runs, surveySummary, responses]) => ({
        summary,
        cases,
        runs,
        surveySummary,
        responses,
      })),
    [limit],
    REFRESH_MS,
  );

  const submitCase = async () => {
    setSavingCase(true);
    try {
      let expectedInstance: ExpectedInstance | null = null;
      if (form.instance.trim()) {
        expectedInstance = JSON.parse(form.instance) as ExpectedInstance;
      }
      await createEvaluationCase({
        code: form.code.trim(),
        nim: form.nim.trim(),
        semester: Number(form.semester),
        description: form.description.trim(),
        expectedFeasible: form.expectedFeasible,
        expectedMinSks: form.minSks.trim() ? Number(form.minSks) : null,
        expectedMaxSks: form.maxSks.trim() ? Number(form.maxSks) : null,
        expectedTools: toLines(form.tools),
        expectedCourseCodes: toList(form.courses),
        expectedInstance,
        scriptedTurns: toLines(form.scripted),
        hiddenConstraints: toList(form.hidden),
      });
      gooeyToast.success(`Case ${form.code.trim()} tersimpan.`);
      setForm(EMPTY_FORM);
      setShowCaseForm(false);
      void resource.reload();
    } catch (err) {
      gooeyToast.error(errorMessage(err, 'Gagal menyimpan case evaluasi. Periksa kembali isian formulir.'));
    } finally {
      setSavingCase(false);
    }
  };

  const runCase = async (code: string) => {
    setRunningCode(code);
    try {
      await runEvaluationCase(code, repeatByCase[code] ?? 3);
      gooeyToast.success(`Evaluasi ${code} selesai dijalankan.`);
      void resource.reload();
    } catch (err) {
      gooeyToast.error(errorMessage(err, 'Gagal menjalankan evaluasi.'));
    } finally {
      setRunningCode(null);
    }
  };

  const d = resource.data;
  const summary = d?.summary;
  const runs = d?.runs.runs ?? [];
  const cases = d?.cases.cases ?? [];
  const responses = d?.responses.responses ?? [];

  return (
    <MonitoringLayout>
      <PageHeader
        eyebrow="Monitoring"
        title="Evaluasi Agent"
        description="Akurasi solusi terhadap skenario ground truth, kualitas pemanggilan tool, dan hasil kuesioner TAM/SUS."
        actions={
          <>
            <Select value={limit} onChange={(v) => setLimit(Number(v))} options={LIMIT_OPTIONS} />
            <ToolbarButton onClick={resource.reload} title="Muat ulang">
              <IconRefresh size={15} />
              Muat ulang
            </ToolbarButton>
          </>
        }
      />

      {resource.error && (
        <div className="mb-5 rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          {resource.error}
        </div>
      )}

      <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
        <StatTile
          label="Akurasi solusi"
          value={pct((summary?.solutionAccuracy ?? 0) * 100)}
          hint={`${num(summary?.correctRuns ?? 0)} dari ${num(summary?.totalRuns ?? 0)} run`}
          icon={<IconCheck size={17} />}
          tone="success"
        />
        <StatTile label="Tool precision" value={pct((summary?.avgPrecision ?? 0) * 100)} />
        <StatTile label="Tool recall" value={pct((summary?.avgRecall ?? 0) * 100)} />
        <StatTile label="Tool F1" value={pct((summary?.avgF1 ?? 0) * 100)} />
      </div>

      <div className="mt-3 grid grid-cols-2 gap-3 lg:grid-cols-5">
        <StatTile label="Argumen accuracy" value={pctOrDash(summary?.argAccuracyAvg)} />
        <StatTile label="Instance accuracy" value={pctOrDash(summary?.instanceAccuracyAvg)} />
        <StatTile
          label="False-feasible rate"
          value={pctOrDash(summary?.falseFeasibleRate)}
          hint="Run diklaim layak padahal draf tidak valid"
        />
        <StatTile label="Akuisisi constraint" value={pctOrDash(summary?.acquisitionAvg)} />
        <StatTile
          label="Token rata-rata per run"
          value={summary?.tokenAvg == null ? '-' : num(summary.tokenAvg)}
          hint={
            summary?.tokenStddev == null
              ? undefined
              : `simpangan baku ${num(summary.tokenStddev)}`
          }
        />
      </div>

      <div className="mt-6 inline-flex rounded-full border border-neutral-200 bg-white p-1">
        {(
          [
            { key: 'runs', label: `Evaluasi solusi (${num(runs.length)})` },
            { key: 'survey', label: `Kuesioner (${num(responses.length)})` },
          ] as Array<{ key: Tab; label: string }>
        ).map((item) => (
          <button
            key={item.key}
            type="button"
            onClick={() => setTab(item.key)}
            className={`rounded-full px-4 py-1.5 text-xs font-semibold transition ${
              tab === item.key ? 'bg-usu text-white' : 'text-neutral-500 hover:text-neutral-800'
            }`}
          >
            {item.label}
          </button>
        ))}
      </div>

      {tab === 'runs' ? (
        <>
          <Card
            className="mt-4"
            title="Case evaluasi baru"
            description="Isi skenario ground truth, lalu jalankan kapan saja lewat tombol Jalankan pada tabel di bawah."
            action={
              <ToolbarButton onClick={() => setShowCaseForm((open) => !open)}>
                {showCaseForm ? 'Tutup formulir' : 'Tambah case'}
              </ToolbarButton>
            }
          >
            {!showCaseForm ? (
              <p className="text-xs text-neutral-400">
                Formulir tertutup. Klik Tambah case untuk membuat skenario baru.
              </p>
            ) : (
              <form
                className="grid gap-4 sm:grid-cols-2"
                onSubmit={(event) => {
                  event.preventDefault();
                  void submitCase();
                }}
              >
                <label className="block">
                  <span className={LABEL_CLS}>Kode case</span>
                  <input
                    required
                    className={INPUT_CLS}
                    value={form.code}
                    onChange={(e) => setForm({ ...form, code: e.target.value })}
                    placeholder="mis. SEM5-LAYAK-01"
                  />
                </label>
                <label className="block">
                  <span className={LABEL_CLS}>NIM mahasiswa</span>
                  <input
                    required
                    className={INPUT_CLS}
                    value={form.nim}
                    onChange={(e) => setForm({ ...form, nim: e.target.value })}
                    placeholder="mis. 230001"
                  />
                </label>
                <label className="block">
                  <span className={LABEL_CLS}>Semester</span>
                  <input
                    required
                    type="number"
                    min={1}
                    max={14}
                    className={INPUT_CLS}
                    value={form.semester}
                    onChange={(e) => setForm({ ...form, semester: e.target.value })}
                    placeholder="mis. 5"
                  />
                </label>
                <label className="flex items-end gap-2 pb-2">
                  <input
                    type="checkbox"
                    checked={form.expectedFeasible}
                    onChange={(e) =>
                      setForm({ ...form, expectedFeasible: e.target.checked })
                    }
                  />
                  <span className="text-xs font-semibold text-neutral-600">
                    Hasil yang diharapkan layak (feasible)
                  </span>
                </label>
                <label className="block sm:col-span-2">
                  <span className={LABEL_CLS}>Deskripsi skenario</span>
                  <textarea
                    required
                    rows={2}
                    className={INPUT_CLS}
                    value={form.description}
                    onChange={(e) => setForm({ ...form, description: e.target.value })}
                    placeholder="Jelaskan situasi mahasiswa pada skenario ini."
                  />
                </label>
                <label className="block">
                  <span className={LABEL_CLS}>SKS minimum yang diharapkan</span>
                  <input
                    type="number"
                    min={0}
                    className={INPUT_CLS}
                    value={form.minSks}
                    onChange={(e) => setForm({ ...form, minSks: e.target.value })}
                    placeholder="boleh kosong"
                  />
                </label>
                <label className="block">
                  <span className={LABEL_CLS}>SKS maksimum yang diharapkan</span>
                  <input
                    type="number"
                    min={0}
                    className={INPUT_CLS}
                    value={form.maxSks}
                    onChange={(e) => setForm({ ...form, maxSks: e.target.value })}
                    placeholder="boleh kosong"
                  />
                </label>
                <label className="block">
                  <span className={LABEL_CLS}>Tool diharapkan (satu tool per baris)</span>
                  <textarea
                    rows={4}
                    className={`${INPUT_CLS} font-mono`}
                    value={form.tools}
                    onChange={(e) => setForm({ ...form, tools: e.target.value })}
                    placeholder={'getKhs\ngetKhs?semester=5\nsolveKrs'}
                  />
                  <span className="mt-1 block text-[10.5px] text-neutral-400">
                    Nama tool saja, atau nama diikuti argumen wajib setelah tanda tanya.
                  </span>
                </label>
                <label className="block">
                  <span className={LABEL_CLS}>Mata kuliah diharapkan (pisahkan koma)</span>
                  <textarea
                    rows={4}
                    className={`${INPUT_CLS} font-mono`}
                    value={form.courses}
                    onChange={(e) => setForm({ ...form, courses: e.target.value })}
                    placeholder="ILK1111, ILK1112"
                  />
                </label>
                <label className="block">
                  <span className={LABEL_CLS}>Giliran naskah terjadwal (satu giliran per baris)</span>
                  <textarea
                    rows={3}
                    className={INPUT_CLS}
                    value={form.scripted}
                    onChange={(e) => setForm({ ...form, scripted: e.target.value })}
                    placeholder="Bantu isi KRS semester ini"
                  />
                </label>
                <label className="block">
                  <span className={LABEL_CLS}>Batasan tersembunyi (pisahkan koma)</span>
                  <textarea
                    rows={3}
                    className={INPUT_CLS}
                    value={form.hidden}
                    onChange={(e) => setForm({ ...form, hidden: e.target.value })}
                    placeholder="mis. tidak bisa Selasa pagi"
                  />
                </label>
                <label className="block sm:col-span-2">
                  <span className={LABEL_CLS}>Instance diharapkan (JSON, boleh kosong)</span>
                  <textarea
                    rows={3}
                    className={`${INPUT_CLS} font-mono`}
                    value={form.instance}
                    onChange={(e) => setForm({ ...form, instance: e.target.value })}
                    placeholder={'{"requiredCodes":["ILK1111"],"targetSks":20}'}
                  />
                  <span className="mt-1 block text-[10.5px] text-neutral-400">
                    Field yang boleh diisi: requiredCodes, excludedCodes, targetSks,
                    mbkmMode, kom, interestProvided.
                  </span>
                </label>
                <div className="flex items-center gap-2 sm:col-span-2">
                  <button
                    type="submit"
                    disabled={savingCase}
                    className="rounded-lg bg-usu px-4 py-2 text-xs font-semibold text-white transition hover:bg-usu-dark disabled:cursor-not-allowed disabled:opacity-60"
                  >
                    {savingCase ? 'Menyimpan...' : 'Simpan case'}
                  </button>
                  <button
                    type="button"
                    onClick={() => setShowCaseForm(false)}
                    className="rounded-lg border border-neutral-200 px-4 py-2 text-xs font-semibold text-neutral-600 transition hover:bg-neutral-50"
                  >
                    Batal
                  </button>
                </div>
              </form>
            )}
          </Card>

          <Card
            className="mt-4"
            title="Skenario ground truth"
            description="Case yang dipakai sebagai pembanding saat mengukur jawaban agent."
            bodyClassName="px-0 py-0"
          >
            {cases.length === 0 ? (
              <EmptyState
                title="Belum ada case evaluasi"
                description="Tambahkan lewat POST /api/evaluation/cases sebelum menjalankan evaluasi."
                icon={<IconEvaluation size={26} />}
              />
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full min-w-[900px] text-xs">
                  <thead>
                    <tr className="border-b border-neutral-100 text-left text-[10px] uppercase tracking-[0.08em] text-neutral-400">
                      <th className="px-5 py-2.5 font-semibold">Kode</th>
                      <th className="px-3 py-2.5 font-semibold">NIM</th>
                      <th className="px-3 py-2.5 text-center font-semibold">Sem</th>
                      <th className="px-3 py-2.5 font-semibold">Deskripsi</th>
                      <th className="px-3 py-2.5 text-center font-semibold">Layak</th>
                      <th className="px-3 py-2.5 text-center font-semibold">Rentang SKS</th>
                      <th className="px-3 py-2.5 font-semibold">Tool diharapkan</th>
                      <th className="px-3 py-2.5 font-semibold">Matkul diharapkan</th>
                      <th className="px-3 py-2.5 font-semibold">Dibuat</th>
                      <th className="px-5 py-2.5 font-semibold">Aksi</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-neutral-100">
                    {cases.map((item) => (
                      <tr key={item.code} className="transition hover:bg-neutral-50">
                        <td className="px-5 py-2 font-mono text-[11px] font-semibold text-neutral-700">
                          {item.code}
                        </td>
                        <td className="px-3 py-2 font-mono text-[10.5px] text-neutral-600">{item.nim}</td>
                        <td className="px-3 py-2 text-center text-neutral-500">{item.semester}</td>
                        <td className="max-w-[260px] px-3 py-2 text-neutral-600">{item.description}</td>
                        <td className="px-3 py-2 text-center">
                          {item.expectedFeasible ? (
                            <Badge tone="success">ya</Badge>
                          ) : (
                            <Badge tone="danger">tidak</Badge>
                          )}
                        </td>
                        <td className="px-3 py-2 text-center text-neutral-500">
                          {item.expectedMinSks ?? '-'} - {item.expectedMaxSks ?? '-'}
                        </td>
                        <td className="px-3 py-2">
                          <div className="flex flex-wrap gap-1">
                            {item.expectedTools.length === 0 ? (
                              <span className="text-neutral-300">-</span>
                            ) : (
                              item.expectedTools.map((tool) => (
                                <Badge key={tool} tone="info">
                                  {tool}
                                </Badge>
                              ))
                            )}
                          </div>
                        </td>
                        <td className="px-3 py-2">
                          <div className="flex flex-wrap gap-1">
                            {item.expectedCourseCodes.length === 0 ? (
                              <span className="text-neutral-300">-</span>
                            ) : (
                              item.expectedCourseCodes.map((code) => (
                                <Badge key={code} tone="neutral">
                                  {code}
                                </Badge>
                              ))
                            )}
                          </div>
                        </td>
                        <td className="whitespace-nowrap px-3 py-2 text-[10.5px] text-neutral-400">
                          {item.createdAt ? formatDateTime(item.createdAt) : '-'}
                        </td>
                        <td className="px-5 py-2">
                          <div className="flex items-center gap-1.5">
                            <input
                              type="number"
                              min={1}
                              max={5}
                              title="Jumlah repetisi (maksimum 5)"
                              aria-label={`Repetisi untuk case ${item.code}`}
                              className="w-14 rounded-lg border border-neutral-200 px-2 py-1.5 text-[11px] text-neutral-700 outline-hidden focus:border-usu"
                              value={repeatByCase[item.code] ?? 3}
                              onChange={(e) =>
                                setRepeatByCase({
                                  ...repeatByCase,
                                  [item.code]: Number(e.target.value),
                                })
                              }
                            />
                            <button
                              type="button"
                              disabled={runningCode === item.code}
                              onClick={() => void runCase(item.code)}
                              className="rounded-lg bg-usu px-3 py-1.5 text-[11px] font-semibold text-white transition hover:bg-usu-dark disabled:cursor-not-allowed disabled:opacity-60"
                            >
                              {runningCode === item.code ? 'Berjalan...' : 'Jalankan'}
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </Card>

          <Card
            className="mt-5"
            title="Riwayat run evaluasi"
            description="Setiap run membandingkan satu jawaban agent dengan skenarionya."
            bodyClassName="px-0 py-0"
          >
            {runs.length === 0 ? (
              <EmptyState
                title="Belum ada run evaluasi"
                description="Jalankan POST /api/evaluation/cases/{code}/run setelah agent menjawab."
                icon={<IconEvaluation size={26} />}
              />
            ) : (
              <ul className="divide-y divide-neutral-100">
                {runs.map((run) => {
                  const id = `${run.caseCode}-${run.timestamp}`;
                  const open = openRun === id;
                  return (
                    <li key={id}>
                      <button
                        type="button"
                        onClick={() => setOpenRun(open ? null : id)}
                        aria-expanded={open}
                        className="flex w-full flex-wrap items-center gap-x-3 gap-y-1.5 px-5 py-3 text-left transition hover:bg-neutral-50"
                      >
                        <span className="w-32 shrink-0 font-mono text-[11px] font-semibold text-neutral-700">
                          {run.caseCode}
                        </span>
                        <StatusBadge status={run.solutionCorrect ? 'OK' : 'ERROR'} />
                        <span className="text-[11px] text-neutral-500">
                          {run.feasible ? 'layak' : 'tidak layak'} | {run.totalSks} SKS
                        </span>
                        <span className="ml-auto flex flex-wrap items-center gap-x-3 gap-y-1 text-[10.5px] text-neutral-500">
                          <span>P {pct(run.precision * 100)}</span>
                          <span>R {pct(run.recall * 100)}</span>
                          <span>F1 {pct(run.f1 * 100)}</span>
                          <span>ArgAcc {pctOrDash(run.argAccuracy)}</span>
                          <span>InstAcc {pctOrDash(run.instanceAccuracy)}</span>
                          <span>
                            Valid {run.draftValid == null ? '-' : run.draftValid ? 'ya' : 'tidak'}
                          </span>
                          <span>Acq {pctOrDash(run.acquisitionScore)}</span>
                          <span>{formatDuration(run.durationMs)}</span>
                          <span className="hidden w-32 text-right text-neutral-400 sm:inline">
                            {formatDateTime(run.timestamp)}
                          </span>
                        </span>
                      </button>
                      {open && (
                        <div className="space-y-3 border-t border-neutral-100 bg-neutral-50 px-5 py-3 text-[11px]">
                          <div className="grid gap-3 sm:grid-cols-2">
                            <div>
                              <div className="mb-1 font-semibold uppercase tracking-wide text-neutral-400">
                                Tool diharapkan
                              </div>
                              <div className="flex flex-wrap gap-1">
                                {run.expectedTools.length === 0 ? (
                                  <span className="text-neutral-400">-</span>
                                ) : (
                                  run.expectedTools.map((tool) => (
                                    <Badge key={tool} tone="info">
                                      {tool}
                                    </Badge>
                                  ))
                                )}
                              </div>
                            </div>
                            <div>
                              <div className="mb-1 font-semibold uppercase tracking-wide text-neutral-400">
                                Tool yang dipakai
                              </div>
                              <div className="flex flex-wrap gap-1">
                                {run.actualTools.length === 0 ? (
                                  <span className="text-neutral-400">-</span>
                                ) : (
                                  run.actualTools.map((tool) => (
                                    <Badge key={tool} tone="neutral">
                                      {tool}
                                    </Badge>
                                  ))
                                )}
                              </div>
                            </div>
                          </div>
                          <div className="flex flex-wrap gap-x-4 gap-y-1 text-neutral-500">
                            <span>chat {run.chatId?.slice(0, 8) ?? '-'}</span>
                            <span>
                              precision {formatDecimal(run.precision)} | recall{' '}
                              {formatDecimal(run.recall)} | F1 {formatDecimal(run.f1)}
                            </span>
                            <span>
                              argumen {pctOrDash(run.argAccuracy)} | instance{' '}
                              {pctOrDash(run.instanceAccuracy)}
                            </span>
                            <span>
                              over {num(run.overActivation)} | under {num(run.underActivation)}
                            </span>
                            <span>
                              draf valid{' '}
                              {run.draftValid == null ? '-' : run.draftValid ? 'ya' : 'tidak'} |
                              isu validator {num(run.validatorIssues)}
                            </span>
                            <span>
                              akuisisi {pctOrDash(run.acquisitionScore)} | pertanyaan{' '}
                              {num(run.questionsAsked)}
                            </span>
                            <span>
                              durasi {formatDuration(run.durationMs)} | panggilan LLM{' '}
                              {run.llmCalls == null ? '-' : num(run.llmCalls)} | tool{' '}
                              {run.toolCalls == null ? '-' : num(run.toolCalls)} | token{' '}
                              {run.totalTokens == null ? '-' : num(run.totalTokens)}
                            </span>
                          </div>
                          {run.notes && (
                            <p className="rounded-xl bg-white p-2.5 text-neutral-600 ring-1 ring-neutral-200">
                              {run.notes}
                            </p>
                          )}
                        </div>
                      )}
                    </li>
                  );
                })}
              </ul>
            )}
          </Card>
        </>
      ) : (
        <>
          <div className="mt-4 grid grid-cols-1 gap-3 sm:grid-cols-2">
            {(d?.surveySummary.instruments ?? []).map((instrument) => (
              <Card
                key={instrument.instrument}
                title={instrument.instrument === 'SUS' ? 'System Usability Scale' : 'Technology Acceptance Model'}
                description={
                  instrument.instrument === 'SUS'
                    ? 'Skor 0 sampai 100, makin tinggi makin baik.'
                    : 'Rata-rata perceived usefulness dan perceived ease of use.'
                }
              >
                <div className="flex items-end justify-between">
                  <div>
                    <div className="text-3xl font-semibold text-neutral-900">
                      {formatDecimal(instrument.avgScore)}
                    </div>
                    <div className="text-[11px] text-neutral-400">
                      {num(instrument.responses)} responden
                    </div>
                  </div>
                  <Badge tone="info">{instrument.instrument}</Badge>
                </div>
              </Card>
            ))}
            {(d?.surveySummary.instruments.length ?? 0) === 0 && (
              <Card className="sm:col-span-2">
                <EmptyState title="Belum ada instrumen" icon={<IconEvaluation size={26} />} />
              </Card>
            )}
          </div>

          <Card
            className="mt-5"
            title="Respons kuesioner"
            description="Setiap jawaban per item, dikelompokkan per responden."
            bodyClassName="px-0 py-0"
          >
            {responses.length === 0 ? (
              <EmptyState
                title="Belum ada respons"
                description="Kirim kuesioner lewat POST /api/evaluation/survey."
                icon={<IconEvaluation size={26} />}
              />
            ) : (
              <ul className="divide-y divide-neutral-100">
                {responses.map((response) => {
                  const id = `${response.nim}-${response.submittedAt}`;
                  const open = openSurvey === id;
                  return (
                    <li key={id}>
                      <button
                        type="button"
                        onClick={() => setOpenSurvey(open ? null : id)}
                        aria-expanded={open}
                        className="flex w-full flex-wrap items-center gap-x-3 gap-y-1.5 px-5 py-3 text-left transition hover:bg-neutral-50"
                      >
                        <span className="w-28 shrink-0 font-mono text-[11px] font-semibold text-neutral-700">
                          {response.nim}
                        </span>
                        <Badge tone={response.instrument === 'SUS' ? 'info' : 'success'}>
                          {response.instrument}
                        </Badge>
                        <span className="text-[11px] text-neutral-500">
                          skor {formatDecimal(response.score)}
                        </span>
                        <span className="ml-auto text-[10.5px] text-neutral-400">
                          {formatDateTime(response.submittedAt)}
                        </span>
                      </button>
                      {open && (
                        <div className="space-y-2 border-t border-neutral-100 bg-neutral-50 px-5 py-3">
                          <div className="flex flex-wrap gap-2 text-[10.5px] text-neutral-500">
                            {response.susScore != null && (
                              <span>Skor SUS {formatDecimal(response.susScore)}</span>
                            )}
                            {response.puScore != null && (
                              <span>PU {formatDecimal(response.puScore)}</span>
                            )}
                            {response.peouScore != null && (
                              <span>PEOU {formatDecimal(response.peouScore)}</span>
                            )}
                          </div>
                          <div className="flex flex-wrap gap-1.5">
                          {response.answers.map((answer) => (
                            <span
                              key={answer.itemCode}
                              className="rounded-full bg-white px-2.5 py-1 text-[10.5px] text-neutral-600 ring-1 ring-neutral-200"
                            >
                              <span className="font-mono font-semibold">{answer.itemCode}</span>
                              <span className="ml-1.5 text-neutral-400">{answer.likert}</span>
                            </span>
                          ))}
                          </div>
                        </div>
                      )}
                    </li>
                  );
                })}
              </ul>
            )}
          </Card>
        </>
      )}

      <p className="mt-5 text-[11px] text-neutral-400">
        Data berasal dari tabel evaluation_case, evaluation_run, survey_response, dan survey_answer.
      </p>
    </MonitoringLayout>
  );
}
