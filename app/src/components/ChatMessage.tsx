import { useState } from 'react';
import type { ChatMessageItem } from '../types/ui';
import { Markdown } from './Markdown';

function StepList({ steps, streaming }: { steps: string[]; streaming: boolean }) {
  return (
    <ul className="flex flex-col gap-2">
      {steps.map((step, i) => {
        const isCurrent = streaming && i === steps.length - 1;
        return (
          <li key={`${i}-${step}`} className="flex items-center gap-2.5 text-sm">
            {isCurrent ? (
              <span className="ai-step-spinner shrink-0" aria-hidden="true" />
            ) : (
              <svg
                className="shrink-0 text-usu"
                viewBox="0 0 24 24"
                width="16"
                height="16"
                fill="none"
                stroke="currentColor"
                strokeWidth={2.5}
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
              >
                <path d="M20 6 9 17l-5-5" />
              </svg>
            )}
            <span className={isCurrent ? 'ai-thinking-text font-semibold' : 'text-neutral-500'}>
              {step}
            </span>
          </li>
        );
      })}
    </ul>
  );
}

export function ChatMessage({ message }: { message: ChatMessageItem }) {
  const [expanded, setExpanded] = useState(false);
  const isUser = message.role === 'user';
  const steps = message.steps ?? [];
  const isStreaming = !isUser && !message.content && !message.isError;

  const bubble = isUser
    ? 'bg-usu text-white'
    : message.isError
      ? 'border border-red-200 bg-red-50 text-red-700'
      : 'border border-neutral-200 bg-white text-neutral-800 md:border-0 md:bg-transparent md:px-0 md:shadow-none';
  const maxWidth = isUser ? 'max-w-[85%] md:max-w-[70%]' : 'max-w-[85%] md:max-w-full';

  return (
    <div role="group" aria-label={isUser ? 'Kamu' : 'KRS Agent'} className={`flex flex-col ${isUser ? 'items-end' : 'items-start'}`}>
      {isUser ? (
        <div className={`${maxWidth} rounded-xl px-4 py-3 shadow-xs ${bubble}`}>
          <p className="whitespace-pre-wrap">{message.content}</p>
        </div>
      ) : isStreaming ? (
        <div className="rounded-xl bg-white px-4 py-3 shadow-xs">
          {steps.length === 0 ? (
            <span className="ai-thinking-text text-sm font-semibold">
              KRS Agent sedang berpikir…
            </span>
          ) : (
            <StepList steps={steps} streaming />
          )}
        </div>
      ) : (
        <div className={`${maxWidth} rounded-xl px-4 py-3 shadow-xs ${bubble}`}>
          {steps.length > 0 && (
            <div className="mb-2">
              <button
                type="button"
                onClick={() => setExpanded((v) => !v)}
                aria-expanded={expanded}
                className="inline-flex items-center gap-1.5 text-xs font-medium text-neutral-500 transition hover:text-neutral-800 hover:underline hover:underline-offset-2"
              >
                <svg
                  className="shrink-0 text-neutral-400"
                  viewBox="0 0 24 24"
                  width="14"
                  height="14"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth={2}
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  aria-hidden="true"
                >
                  <path d="M4 6h16M4 12h16M4 18h16" />
                </svg>
                {steps.length} langkah pemanggilan tool
                <svg
                  className={`transition-transform ${expanded ? 'rotate-180' : ''}`}
                  viewBox="0 0 24 24"
                  width="14"
                  height="14"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth={2}
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  aria-hidden="true"
                >
                  <path d="m6 9 6 6 6-6" />
                </svg>
              </button>
              {expanded && (
                <div className="mt-2">
                  <StepList steps={steps} streaming={false} />
                </div>
              )}
            </div>
          )}
          <Markdown content={message.content} />
        </div>
      )}
    </div>
  );
}
