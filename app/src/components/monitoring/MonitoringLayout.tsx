import { useEffect, useState, type FormEvent } from 'react';
import type { ReactNode } from 'react';
import { Link, useLocation } from 'react-router-dom';
import {
  IconArrowLeft,
  IconChat,
  IconClose,
  IconEvaluation,
  IconMenu,
  IconOverview,
  IconSolver,
  IconToken,
  IconTool,
} from './icons';

type NavItem = {
  to: string;
  label: string;
  icon: (props: { size?: number }) => ReactNode;
  end?: boolean;
};

const NAV: NavItem[] = [
  { to: '/monitoring', label: 'Ringkasan', icon: IconOverview, end: true },
  { to: '/monitoring/chat', label: 'Riwayat', icon: IconChat },
  { to: '/monitoring/token', label: 'Token', icon: IconToken },
  { to: '/monitoring/tools', label: 'Tool', icon: IconTool },
  { to: '/monitoring/solver', label: 'Solver', icon: IconSolver },
  { to: '/monitoring/evaluation', label: 'Evaluasi', icon: IconEvaluation },
];

function isActive(pathname: string, item: NavItem): boolean {
  return item.end ? pathname === item.to : pathname.startsWith(item.to);
}

function Brand({ compact = false }: { compact?: boolean }) {
  return (
    <div className="flex items-center gap-2.5">
      <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-2xl bg-usu text-white">
        <svg viewBox="0 0 24 24" width="19" height="19" fill="none" stroke="currentColor" strokeWidth={1.8} strokeLinecap="round" strokeLinejoin="round">
          <path d="M22 10 12 5 2 10l10 5 10-5Z" />
          <path d="M6 12v5c3 1.8 9 1.8 12 0v-5" />
        </svg>
      </span>
      {!compact && (
        <div className="leading-tight">
          <div className="text-[13px] font-semibold tracking-wide text-neutral-900">KRS Agent</div>
          <div className="text-[10.5px] uppercase tracking-[0.16em] text-neutral-400">Monitoring</div>
        </div>
      )}
    </div>
  );
}

/**
 * Route-level gate for monitoring pages. Pages must not mount (and therefore must not
 * fetch) before the monitoring token exists, so this wrapper renders the lock form
 * instead of its children until the researcher unlocks with the monitoring password.
 * Mounting pages only after unlocking also prevents a first-load fetch without the
 * monitoring header whose error state would otherwise stick until a manual reload.
 */
export function MonitoringGate({ children }: { children: ReactNode }) {
  const [unlocked, setUnlocked] = useState(() => sessionStorage.getItem('kra-monitoring-token') !== null);
  const [password, setPassword] = useState('');
  const [passwordError, setPasswordError] = useState('');
  const [unlocking, setUnlocking] = useState(false);

  const submitPassword = async (event: FormEvent) => {
    event.preventDefault();
    setUnlocking(true);
    setPasswordError('');
    try {
      const res = await fetch('/api/monitoring/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ password }),
      });
      if (!res.ok) {
        setPasswordError(res.status === 503 ? 'Password monitoring belum dikonfigurasi di server.' : 'Password salah.');
        return;
      }
      const data = (await res.json()) as { token: string };
      sessionStorage.setItem('kra-monitoring-token', data.token);
      setUnlocked(true);
    } catch {
      setPasswordError('Tidak bisa menghubungi server.');
    } finally {
      setUnlocking(false);
    }
  };

  if (!unlocked) {
    return (
      <div className="grid min-h-screen place-items-center bg-page px-4">
        <div className="w-full max-w-sm rounded-xl border border-neutral-200 bg-white p-6 shadow-sm">
          <h1 className="text-lg font-bold text-neutral-900">Monitoring terkunci</h1>
          <p className="mt-1 text-sm text-neutral-600">
            Area ini hanya untuk peneliti. Masukkan password monitoring untuk membuka.
          </p>
          <form onSubmit={submitPassword} className="mt-4 flex flex-col gap-3">
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Password monitoring"
              autoFocus
              required
              className="w-full rounded-lg border border-neutral-300 px-3 py-2 text-sm focus:border-usu focus:outline-hidden focus:ring-2 focus:ring-usu/30"
            />
            {passwordError && <p className="text-sm text-red-600">{passwordError}</p>}
            <button
              type="submit"
              disabled={unlocking || !password}
              className="rounded-lg bg-usu px-4 py-2 text-sm font-semibold text-white transition hover:bg-usu-dark disabled:opacity-60"
            >
              {unlocking ? 'Memeriksa...' : 'Masuk'}
            </button>
          </form>
        </div>
      </div>
    );
  }

  return <>{children}</>;
}

/**
 * Material Design 3 style navigation rail: a fixed 88px column with icon + label,
 * an active indicator pill, and a modal drawer below the medium breakpoint.
 */
export function MonitoringLayout({ children }: { children: ReactNode }) {
  const { pathname } = useLocation();
  const [drawerOpen, setDrawerOpen] = useState(false);

  useEffect(() => {
    setDrawerOpen(false);
  }, [pathname]);

  useEffect(() => {
    if (!drawerOpen) return;
    const previous = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    return () => {
      document.body.style.overflow = previous;
    };
  }, [drawerOpen]);

  const [unlocked, setUnlocked] = useState(() => sessionStorage.getItem('kra-monitoring-token') !== null);
  const [password, setPassword] = useState('');
  const [passwordError, setPasswordError] = useState('');
  const [unlocking, setUnlocking] = useState(false);

  const submitPassword = async (event: FormEvent) => {
    event.preventDefault();
    setUnlocking(true);
    setPasswordError('');
    try {
      const res = await fetch('/api/monitoring/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ password }),
      });
      if (!res.ok) {
        setPasswordError(res.status === 503 ? 'Password monitoring belum dikonfigurasi di server.' : 'Password salah.');
        return;
      }
      const data = (await res.json()) as { token: string };
      sessionStorage.setItem('kra-monitoring-token', data.token);
      setUnlocked(true);
    } catch {
      setPasswordError('Tidak bisa menghubungi server.');
    } finally {
      setUnlocking(false);
    }
  };

  if (!unlocked) {
    return (
      <div className="grid min-h-screen place-items-center bg-page px-4">
        <div className="w-full max-w-sm rounded-xl border border-neutral-200 bg-white p-6 shadow-sm">
          <h1 className="text-lg font-bold text-neutral-900">Monitoring terkunci</h1>
          <p className="mt-1 text-sm text-neutral-600">
            Area ini hanya untuk peneliti. Masukkan password monitoring untuk membuka.
          </p>
          <form onSubmit={submitPassword} className="mt-4 flex flex-col gap-3">
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Password monitoring"
              autoFocus
              required
              className="w-full rounded-lg border border-neutral-300 px-3 py-2 text-sm focus:border-usu focus:outline-hidden focus:ring-2 focus:ring-usu/30"
            />
            {passwordError && <p className="text-sm text-red-600">{passwordError}</p>}
            <button
              type="submit"
              disabled={unlocking || !password}
              className="rounded-lg bg-usu px-4 py-2 text-sm font-semibold text-white transition hover:bg-usu-dark disabled:opacity-60"
            >
              {unlocking ? 'Memeriksa...' : 'Masuk'}
            </button>
          </form>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#f6f8f7] text-neutral-900">
      {/* Top app bar (compact + medium screens) */}
      <header className="sticky top-0 z-30 flex h-14 items-center gap-2 border-b border-neutral-200/80 bg-[#f6f8f7]/90 px-3 backdrop-blur-sm md:hidden">
        <button
          type="button"
          onClick={() => setDrawerOpen(true)}
          aria-label="Buka menu monitoring"
          className="flex h-10 w-10 items-center justify-center rounded-full text-neutral-600 transition hover:bg-neutral-200/60"
        >
          <IconMenu size={22} />
        </button>
        <Brand />
        <button
          type="button"
          onClick={() => {
            sessionStorage.removeItem('kra-monitoring-token');
            window.location.reload();
          }}
          aria-label="Kunci monitoring"
          className="ml-auto flex h-10 w-10 items-center justify-center rounded-full text-neutral-600 transition hover:bg-neutral-200/60"
        >
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" strokeWidth={1.8} strokeLinecap="round" strokeLinejoin="round">
            <rect x="5" y="11" width="14" height="9" rx="2" />
            <path d="M8 11V7a4 4 0 0 1 8 0v4" />
          </svg>
        </button>
      </header>

      {/* Navigation rail (expanded screens) */}
      <aside className="fixed inset-y-0 left-0 z-30 hidden w-[88px] flex-col items-center border-r border-neutral-200/80 bg-white py-5 md:flex">
        <Link to="/monitoring" aria-label="Ringkasan monitoring" className="mb-6">
          <Brand compact />
        </Link>
        <nav className="flex w-full flex-1 flex-col items-center gap-1">
          {NAV.map((item) => {
            const active = isActive(pathname, item);
            const Icon = item.icon;
            return (
              <Link
                key={item.to}
                to={item.to}
                aria-current={active ? 'page' : undefined}
                className="group flex w-full flex-col items-center gap-1 py-1.5 outline-hidden"
              >
                <span
                  className={`flex h-8 w-14 items-center justify-center rounded-full transition ${
                    active
                      ? 'bg-usu-light text-usu-dark'
                      : 'text-neutral-500 group-hover:bg-neutral-100 group-hover:text-neutral-800'
                  }`}
                >
                  <Icon size={21} />
                </span>
                <span
                  className={`text-[10.5px] font-medium leading-none ${
                    active ? 'text-usu-dark' : 'text-neutral-500 group-hover:text-neutral-700'
                  }`}
                >
                  {item.label}
                </span>
              </Link>
            );
          })}
        </nav>
        <Link
          to="/dashboard"
          title="Kembali ke portal mahasiswa"
          className="mt-4 flex w-14 flex-col items-center gap-1 rounded-full py-2 text-neutral-400 transition hover:bg-neutral-100 hover:text-neutral-700"
        >
          <IconArrowLeft size={18} />
          <span className="text-[10px] font-medium">Portal</span>
        </Link>
        <button
          type="button"
          onClick={() => {
            sessionStorage.removeItem('kra-monitoring-token');
            window.location.reload();
          }}
          title="Kunci monitoring"
          className="mt-2 flex w-14 flex-col items-center gap-1 rounded-full py-2 text-neutral-400 transition hover:bg-neutral-100 hover:text-neutral-700"
        >
          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth={1.8} strokeLinecap="round" strokeLinejoin="round">
            <rect x="5" y="11" width="14" height="9" rx="2" />
            <path d="M8 11V7a4 4 0 0 1 8 0v4" />
          </svg>
          <span className="text-[10px] font-medium">Kunci</span>
        </button>
      </aside>

      {/* Modal drawer (compact screens) */}
      {drawerOpen && (
        <div className="fixed inset-0 z-40 md:hidden" role="dialog" aria-modal="true">
          <div className="absolute inset-0 bg-neutral-900/40" onClick={() => setDrawerOpen(false)} />
          <aside className="absolute inset-y-0 left-0 flex w-[280px] max-w-[84%] flex-col bg-white shadow-xl">
            <div className="flex h-16 items-center justify-between border-b border-neutral-100 px-4">
              <Brand />
              <button
                type="button"
                onClick={() => setDrawerOpen(false)}
                aria-label="Tutup menu"
                className="flex h-9 w-9 items-center justify-center rounded-full text-neutral-500 transition hover:bg-neutral-100"
              >
                <IconClose size={20} />
              </button>
            </div>
            <nav className="flex-1 overflow-y-auto py-3">
              {NAV.map((item) => {
                const active = isActive(pathname, item);
                const Icon = item.icon;
                return (
                  <Link
                    key={item.to}
                    to={item.to}
                    aria-current={active ? 'page' : undefined}
                    className={`mx-2 flex items-center gap-3 rounded-full px-4 py-2.5 text-sm transition ${
                      active
                        ? 'bg-usu-light font-semibold text-usu-dark'
                        : 'text-neutral-600 hover:bg-neutral-50'
                    }`}
                  >
                    <Icon size={20} />
                    {item.label}
                  </Link>
                );
              })}
            </nav>
            <Link
              to="/dashboard"
              className="m-3 flex items-center gap-3 rounded-full px-4 py-2.5 text-sm text-neutral-500 transition hover:bg-neutral-50"
            >
              <IconArrowLeft size={18} />
              Kembali ke portal
            </Link>
          </aside>
        </div>
      )}

      <main className="md:pl-[88px]">
        <div className="mx-auto w-full max-w-[1400px] px-4 pb-16 pt-6 sm:px-6 md:pt-8 lg:px-8">
          {children}
        </div>
      </main>
    </div>
  );
}
