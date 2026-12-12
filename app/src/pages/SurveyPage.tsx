import { useState } from 'react';
import { gooeyToast } from 'goey-toast';
import { submitSurvey } from '../api/monitoring';
import { useAuth } from '../auth/AuthContext';
import { PortalLayout } from '../components/PortalLayout';
import { errorMessage } from '../utils/error';

type Instrument = 'TAM' | 'SUS';

interface SurveyItem {
  code: string;
  text: string;
  /** Subskala TAM, untuk pengelompokan tampilan. */
  group?: string;
}

// Pernyataan baku SUS (terjemahan umum berbahasa Indonesia, makna tidak diubah).
const SUS_ITEMS: SurveyItem[] = [
  { code: 'SUS01', text: 'Saya merasa ingin sering menggunakan sistem ini.' },
  { code: 'SUS02', text: 'Saya merasa sistem ini terlalu rumit.' },
  { code: 'SUS03', text: 'Saya merasa sistem ini mudah digunakan.' },
  { code: 'SUS04', text: 'Saya merasa perlu bantuan orang teknis untuk dapat menggunakan sistem ini.' },
  { code: 'SUS05', text: 'Saya merasa fungsi-fungsi dalam sistem ini terpadu dengan baik.' },
  { code: 'SUS06', text: 'Saya merasa ada banyak hal yang tidak konsisten dalam sistem ini.' },
  { code: 'SUS07', text: 'Saya merasa sebagian besar orang akan belajar menggunakan sistem ini dengan cepat.' },
  { code: 'SUS08', text: 'Saya merasa sistem ini sangat sulit untuk digunakan.' },
  { code: 'SUS09', text: 'Saya merasa percaya diri saat menggunakan sistem ini.' },
  { code: 'SUS10', text: 'Saya perlu mempelajari banyak hal sebelum dapat menggunakan sistem ini.' },
];

// Item baku TAM: PU1 sampai PU4 untuk perceived usefulness, PEOU1 sampai PEOU4
// untuk perceived ease of use. Kode item harus persis seperti yang dibaca SurveyScoring.
const TAM_ITEMS: SurveyItem[] = [
  { code: 'PU1', group: 'Kebermanfaatan yang dirasakan', text: 'Menggunakan sistem ini meningkatkan efektivitas saya dalam menyusun KRS.' },
  { code: 'PU2', group: 'Kebermanfaatan yang dirasakan', text: 'Menggunakan sistem ini meningkatkan produktivitas saya dalam menyusun KRS.' },
  { code: 'PU3', group: 'Kebermanfaatan yang dirasakan', text: 'Menggunakan sistem ini bermanfaat bagi saya dalam menyusun KRS.' },
  { code: 'PU4', group: 'Kebermanfaatan yang dirasakan', text: 'Menggunakan sistem ini membantu saya menyelesaikan penyusunan KRS dengan lebih cepat.' },
  { code: 'PEOU1', group: 'Kemudahan penggunaan yang dirasakan', text: 'Belajar mengoperasikan sistem ini mudah bagi saya.' },
  { code: 'PEOU2', group: 'Kemudahan penggunaan yang dirasakan', text: 'Interaksi saya dengan sistem ini jelas dan mudah dipahami.' },
  { code: 'PEOU3', group: 'Kemudahan penggunaan yang dirasakan', text: 'Sistem ini fleksibel untuk digunakan.' },
  { code: 'PEOU4', group: 'Kemudahan penggunaan yang dirasakan', text: 'Mudah bagi saya menjadi terampil menggunakan sistem ini.' },
];

const SCALE_LABELS = ['Sangat tidak setuju', 'Tidak setuju', 'Netral', 'Setuju', 'Sangat setuju'];

export function SurveyPage() {
  const { nim } = useAuth();
  const [instrument, setInstrument] = useState<Instrument>('SUS');
  const [answers, setAnswers] = useState<Record<string, number>>({});
  const [submitted, setSubmitted] = useState(false);
  const [sending, setSending] = useState(false);

  const items = instrument === 'SUS' ? SUS_ITEMS : TAM_ITEMS;
  const complete = items.every((item) => answers[item.code] != null);

  const chooseInstrument = (next: Instrument) => {
    if (next === instrument) return;
    setInstrument(next);
    setAnswers({});
  };

  const submit = async () => {
    if (!nim || !complete || sending) return;
    setSending(true);
    try {
      await submitSurvey({ nim, instrument, answers });
      setSubmitted(true);
    } catch (err) {
      gooeyToast.error(errorMessage(err, 'Gagal mengirim kuesioner. Coba lagi ya.'));
    } finally {
      setSending(false);
    }
  };

  const itemRows = items.map((item, index) => {
    const groupHeader =
      item.group && item.group !== items[index - 1]?.group ? item.group : null;
    return (
      <div key={item.code}>
        {groupHeader && (
          <h3 className="mb-2 mt-5 text-xs font-semibold uppercase tracking-wide text-neutral-400">
            {groupHeader}
          </h3>
        )}
        <div className="flex flex-wrap items-center justify-between gap-3 border-b border-neutral-100 py-3">
          <p className="min-w-56 flex-1 text-sm text-neutral-700">{item.text}</p>
          <div className="flex items-center gap-1.5" role="radiogroup" aria-label={item.text}>
            {[1, 2, 3, 4, 5].map((value) => (
              <button
                key={value}
                type="button"
                role="radio"
                aria-checked={answers[item.code] === value}
                aria-label={`${value}, ${SCALE_LABELS[value - 1]}`}
                title={SCALE_LABELS[value - 1]}
                onClick={() => setAnswers({ ...answers, [item.code]: value })}
                className={`h-9 w-9 rounded-full text-xs font-semibold transition ${
                  answers[item.code] === value
                    ? 'bg-usu text-white'
                    : 'border border-neutral-200 bg-white text-neutral-600 hover:border-usu hover:text-usu-dark'
                }`}
              >
                {value}
              </button>
            ))}
          </div>
        </div>
      </div>
    );
  });

  return (
    <PortalLayout>
      <div className="mx-auto max-w-3xl">
        <h1 className="text-[26px] font-semibold leading-tight tracking-tight text-neutral-900">
          Kuesioner
        </h1>
        <p className="mt-1 text-sm text-neutral-500">
          Jawaban Anda membantu menilai layanan asisten KRS ini. Pilih satu skala untuk setiap
          pernyataan, lalu kirim bila sudah lengkap.
        </p>

        {submitted ? (
          <div className="mt-6 rounded-2xl border border-neutral-200/90 bg-white px-6 py-10 text-center shadow-[0_1px_2px_rgba(16,24,40,0.04)]">
            <p className="text-base font-semibold text-neutral-900">Terima kasih.</p>
            <p className="mt-1 text-sm text-neutral-500">
              Jawaban kuesioner Anda sudah terkirim dan akan digunakan untuk perbaikan layanan.
            </p>
          </div>
        ) : (
          <div className="mt-6 rounded-2xl border border-neutral-200/90 bg-white px-5 py-5 shadow-[0_1px_2px_rgba(16,24,40,0.04)] sm:px-6">
            <div className="inline-flex rounded-full border border-neutral-200 bg-white p-1">
              {(
                [
                  { key: 'SUS', label: 'SUS (kemudahan pakai)' },
                  { key: 'TAM', label: 'TAM (penerimaan)' },
                ] as Array<{ key: Instrument; label: string }>
              ).map((option) => (
                <button
                  key={option.key}
                  type="button"
                  onClick={() => chooseInstrument(option.key)}
                  className={`rounded-full px-4 py-1.5 text-xs font-semibold transition ${
                    instrument === option.key
                      ? 'bg-usu text-white'
                      : 'text-neutral-500 hover:text-neutral-800'
                  }`}
                >
                  {option.label}
                </button>
              ))}
            </div>

            <div className="mt-4 flex flex-wrap gap-x-4 gap-y-1 text-[11px] text-neutral-400">
              {SCALE_LABELS.map((label, index) => (
                <span key={label}>
                  {index + 1} {label}
                </span>
              ))}
            </div>

            <div className="mt-2">{itemRows}</div>

            <div className="mt-5 flex items-center gap-3">
              <button
                type="button"
                disabled={!complete || !nim || sending}
                onClick={() => void submit()}
                className="rounded-lg bg-usu px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-usu-dark disabled:cursor-not-allowed disabled:opacity-60"
              >
                {sending ? 'Mengirim...' : 'Kirim kuesioner'}
              </button>
              {!complete && (
                <span className="text-xs text-neutral-400">
                  Jawab semua pernyataan terlebih dahulu.
                </span>
              )}
            </div>
          </div>
        )}
      </div>
    </PortalLayout>
  );
}
