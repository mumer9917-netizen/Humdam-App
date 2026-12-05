import React, { useState } from 'react';
import { AlertTriangle, CheckCircle2, Info, Plus, X, XCircle } from 'lucide-react';
import type { DisabilityCategoryId, LanguageMode } from '../types/humdam';

interface LiquidGlassCardProps {
  children: React.ReactNode;
  className?: string;
  as?: 'div' | 'section' | 'article';
}

export const LiquidGlassCard: React.FC<LiquidGlassCardProps> = ({
  children,
  className = '',
  as: Tag = 'div',
}) => {
  return (
    <Tag className={`liquid-glass-card rounded-2xl transition-colors duration-200 ease-out ${className}`}>
      {children}
    </Tag>
  );
};

interface LiquidGlassInsetProps {
  children: React.ReactNode;
  className?: string;
}

export const LiquidGlassInset: React.FC<LiquidGlassInsetProps> = ({
  children,
  className = '',
}) => {
  return (
    <div className={`liquid-glass-inset rounded-lg transition-colors duration-150 ease-out ${className}`}>
      {children}
    </div>
  );
};

interface LiquidGlassFabProps {
  onClick: () => void;
  ariaLabel: string;
  className?: string;
}

export const LiquidGlassFab: React.FC<LiquidGlassFabProps> = ({
  onClick,
  ariaLabel,
  className = '',
}) => {
  return (
    <button
      type="button"
      onClick={onClick}
      aria-label={ariaLabel}
      className={`liquid-glass-fab fixed z-30 flex h-12 w-12 items-center justify-center rounded-xl text-white active:scale-95 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#1E293B] dark:focus-visible:outline-slate-200 ${className}`}
    >
      <Plus className="h-5 w-5" strokeWidth={1.75} />
    </button>
  );
};

export interface FloatingNavTabItem<T extends string> {
  id: T;
  label: string;
  icon: React.ComponentType<{ className?: string; strokeWidth?: number }>;
}

interface FloatingGlassNavBarProps<T extends string> {
  items: FloatingNavTabItem<T>[];
  activeId: T;
  onSelect: (id: T) => void;
  className?: string;
}

export function FloatingGlassNavBar<T extends string>({
  items,
  activeId,
  onSelect,
  className = '',
}: FloatingGlassNavBarProps<T>) {
  return (
    <nav
      aria-label="Mobile navigation"
      className={`md:hidden fixed bottom-3 left-3 right-3 z-40 max-w-md mx-auto ${className}`}
    >
      <div className="liquid-glass-floating-nav rounded-2xl p-2 grid grid-cols-4 gap-2 items-center">
        {items.map((item) => {
          const Icon = item.icon;
          const active = activeId === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => onSelect(item.id)}
              aria-current={active ? 'page' : undefined}
              className={`min-h-[52px] px-1 py-1.5 rounded-lg flex flex-col items-center justify-center gap-1 transition-colors duration-150 ease-out ${
                active
                  ? 'bg-[#1E293B] text-white font-semibold dark:border dark:border-slate-700'
                  : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-[#21252F]'
              }`}
            >
              <Icon className="h-5 w-5 shrink-0" strokeWidth={1.75} />
              <span className="text-[11px] leading-tight whitespace-nowrap truncate max-w-full">
                {item.label}
              </span>
            </button>
          );
        })}
      </div>
    </nav>
  );
}

interface HumdamLogoBadgeProps {
  size?: 'sm' | 'md' | 'lg' | 'xl';
  className?: string;
}

export const HumdamLogoBadge: React.FC<HumdamLogoBadgeProps> = ({
  size = 'md',
  className = '',
}) => {
  const [imgError, setImgError] = useState(false);

  const boxDims =
    size === 'sm'
      ? 'h-9 w-9 p-0.5 rounded-lg'
      : size === 'lg'
      ? 'h-16 w-16 p-1 rounded-xl'
      : size === 'xl'
      ? 'h-24 w-24 p-1.5 rounded-2xl'
      : 'h-11 w-11 p-0.5 rounded-xl';

  return (
    <div
      className={`${boxDims} ${className} shrink-0 flex items-center justify-center bg-[#1E293B] border border-[#1E293B] dark:border-slate-700 overflow-hidden`}
    >
      {imgError ? (
        <span className="font-urdu text-xl font-bold text-white leading-none">ہ</span>
      ) : (
        <img
          src="/assets/aistudio/humdam_emblem.png"
          alt="Humdam — ہمدم"
          referrerPolicy="no-referrer"
          onError={() => setImgError(true)}
          className="h-full w-full object-contain rounded-[inherit]"
        />
      )}
    </div>
  );
};

export const BrandEmblem = HumdamLogoBadge;

interface ExerciseVectorIconProps {
  disabilityType: DisabilityCategoryId;
  exerciseId?: number;
  className?: string;
}

export const ExerciseVectorIcon: React.FC<ExerciseVectorIconProps> = ({
  disabilityType,
  exerciseId = 1,
  className = 'h-10 w-10',
}) => {
  const variant = exerciseId % 4;

  return (
    <div
      className={`${className} shrink-0 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] flex items-center justify-center text-[#1E293B] dark:text-slate-200`}
      aria-hidden="true"
    >
      {disabilityType === 'wheelchair' || variant === 0 ? (
        <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round">
          <circle cx="11" cy="5.5" r="2" />
          <path d="M11 9v5.5l4.5 1.5v4" />
          <path d="M7.5 12a4.5 4.5 0 1 0 5.5 6.5" />
          <path d="M11 10.5l4-2" />
        </svg>
      ) : variant === 1 ? (
        <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round">
          <path d="M3 9c2.5-2.5 5-2.5 7.5 0s5 2.5 7.5 0 3-1 3-1" />
          <path d="M3 14c2.5-2.5 5-2.5 7.5 0s5 2.5 7.5 0 3-1 3-1" />
          <path d="M7 18.5h10" />
        </svg>
      ) : variant === 2 ? (
        <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round">
          <circle cx="12" cy="7" r="2.2" />
          <path d="M6.5 19c.8-3.2 2.8-5 5.5-5s4.7 1.8 5.5 5" />
          <path d="M5 10a7 7 0 0 1 14 0" strokeDasharray="2 2.5" />
          <path d="M17.5 7.5L19 10l2-1.8" />
        </svg>
      ) : (
        <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round">
          <circle cx="12" cy="5.5" r="2" />
          <path d="M6 9.5c2 1.5 4 2 6 2s4-.5 6-2" />
          <path d="M12 11.5v6.5" />
          <path d="M9 21l3-3 3 3" />
        </svg>
      )}
    </div>
  );
};

interface BiTextProps {
  language: LanguageMode;
  ur: string;
  en: string;
  urClassName?: string;
  enClassName?: string;
}

export const BiText: React.FC<BiTextProps> = ({
  language,
  ur,
  en,
  urClassName = '',
  enClassName = '',
}) => {
  if (language === 'ur') {
    return (
      <span dir="rtl" className={`font-urdu-scaled block ${urClassName}`}>
        {ur}
      </span>
    );
  }
  return (
    <span dir="ltr" className={`font-latin block ${enClassName}`}>
      {en}
    </span>
  );
};

export type HumdamBannerTone = 'info' | 'success' | 'warning' | 'error';

interface LiquidGlassStatusBannerProps {
  tone?: HumdamBannerTone;
  message: string;
  onDismiss?: () => void;
  className?: string;
}

export const LiquidGlassStatusBanner: React.FC<LiquidGlassStatusBannerProps> = ({
  tone = 'info',
  message,
  onDismiss,
  className = '',
}) => {
  const toneStyles: Record<HumdamBannerTone, string> = {
    info: 'bg-white dark:bg-[#181B22] border-[#E5E7EB] dark:border-[#262A34] text-[#1E293B] dark:text-slate-100',
    success: 'bg-emerald-50 dark:bg-emerald-950/35 border-emerald-200 dark:border-emerald-800/60 text-emerald-900 dark:text-emerald-200',
    warning: 'bg-amber-50 dark:bg-amber-950/35 border-amber-200 dark:border-amber-800/60 text-amber-900 dark:text-amber-200',
    error: 'bg-rose-50 dark:bg-rose-950/35 border-rose-200 dark:border-rose-800/60 text-rose-900 dark:text-rose-200',
  };

  const ToneIcon =
    tone === 'success'
      ? CheckCircle2
      : tone === 'warning'
      ? AlertTriangle
      : tone === 'error'
      ? XCircle
      : Info;

  return (
    <div
      role={tone === 'error' || tone === 'warning' ? 'alert' : 'status'}
      className={`p-3.5 rounded-2xl border flex items-center justify-between gap-3 text-xs sm:text-sm font-medium ${toneStyles[tone]} ${className}`}
    >
      <div className="flex items-center gap-2.5 min-w-0">
        <ToneIcon className="h-4 w-4 shrink-0" strokeWidth={1.75} />
        <span className="leading-snug">{message}</span>
      </div>
      {onDismiss && (
        <button
          type="button"
          onClick={onDismiss}
          aria-label="Dismiss message"
          className="min-h-[32px] min-w-[32px] rounded-lg flex items-center justify-center hover:bg-black/5 dark:hover:bg-white/10 shrink-0 transition-colors duration-150 ease-out"
        >
          <X className="h-4 w-4" strokeWidth={1.75} />
        </button>
      )}
    </div>
  );
};

interface HumdamSwitchProps {
  checked: boolean;
  onChange: (checked: boolean) => void;
  ariaLabel: string;
}

export const HumdamSwitch: React.FC<HumdamSwitchProps> = ({
  checked,
  onChange,
  ariaLabel,
}) => {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={ariaLabel}
      onClick={() => onChange(!checked)}
      className={`relative inline-flex h-7 w-12 shrink-0 cursor-pointer items-center rounded-full border p-0.5 transition-colors duration-150 ease-out focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#1E293B] dark:focus-visible:outline-slate-200 ${
        checked
          ? 'bg-[#1E293B] border-[#1E293B] dark:border-slate-600'
          : 'bg-slate-200 dark:bg-[#262A34] border-slate-300 dark:border-slate-600'
      }`}
    >
      <span
        className={`inline-block h-5 w-5 transform rounded-full bg-white transition-transform duration-150 ease-out ${
          checked
            ? 'translate-x-5 rtl:-translate-x-5'
            : 'translate-x-0'
        }`}
      />
    </button>
  );
};
