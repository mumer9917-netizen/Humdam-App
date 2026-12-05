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
    <Tag className={`liquid-glass-card rounded-3xl transition-colors duration-200 ${className}`}>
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
    <div className={`liquid-glass-inset rounded-2xl transition-colors duration-150 ${className}`}>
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
      className={`liquid-glass-fab fixed z-30 flex h-14 w-14 items-center justify-center rounded-2xl text-white transition-transform duration-150 active:scale-95 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--humdam-accent)] dark:focus-visible:outline-[var(--humdam-accent-light)] ${className}`}
    >
      <Plus className="h-6 w-6 stroke-[2.5]" />
    </button>
  );
};

export interface FloatingNavTabItem<T extends string> {
  id: T;
  label: string;
  icon: React.ComponentType<{ className?: string }>;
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
      <div className="liquid-glass-floating-nav rounded-[28px] p-1.5 grid grid-cols-4 gap-1 items-center">
        {items.map((item) => {
          const Icon = item.icon;
          const active = activeId === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => onSelect(item.id)}
              aria-current={active ? 'page' : undefined}
              className={`relative min-h-[58px] px-1 py-1.5 rounded-[22px] flex flex-col items-center justify-center gap-0.5 transition-all duration-150 ${
                active
                  ? 'humdam-accent-soft humdam-accent-text font-bold shadow-xs'
                  : 'text-slate-600 dark:text-slate-300 hover:bg-white/50 dark:hover:bg-white/10'
              }`}
            >
              {active && (
                <span
                  aria-hidden="true"
                  className="absolute top-1 left-1/2 -translate-x-1/2 h-0.5 w-6 rounded-full"
                  style={{ backgroundColor: 'var(--humdam-accent-spark)' }}
                />
              )}
              <Icon className="h-5 w-5 shrink-0" />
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
      ? 'h-9 w-9 p-0.5 rounded-xl'
      : size === 'lg'
      ? 'h-20 w-20 p-1 rounded-3xl'
      : size === 'xl'
      ? 'h-28 w-28 p-1.5 rounded-[28px]'
      : 'h-12 w-12 p-0.5 rounded-2xl';

  return (
    <div
      className={`${boxDims} ${className} shrink-0 flex items-center justify-center border shadow-md overflow-hidden`}
      style={{
        background: 'linear-gradient(135deg, var(--humdam-accent), var(--humdam-accent-dark))',
        borderColor: 'color-mix(in srgb, var(--humdam-accent-spark) 55%, rgba(255,255,255,0.65))',
      }}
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
      className={`${className} shrink-0 rounded-2xl humdam-accent-soft border flex items-center justify-center humdam-accent-text`}
      aria-hidden="true"
    >
      {disabilityType === 'wheelchair' || variant === 0 ? (
        <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round">
          <circle cx="11" cy="5.5" r="2" />
          <path d="M11 9v5.5l4.5 1.5v4" />
          <path d="M7.5 12a4.5 4.5 0 1 0 5.5 6.5" />
          <path d="M11 10.5l4-2" />
        </svg>
      ) : variant === 1 ? (
        <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round">
          <path d="M3 9c2.5-2.5 5-2.5 7.5 0s5 2.5 7.5 0 3-1 3-1" />
          <path d="M3 14c2.5-2.5 5-2.5 7.5 0s5 2.5 7.5 0 3-1 3-1" />
          <path d="M7 18.5h10" />
        </svg>
      ) : variant === 2 ? (
        <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round">
          <circle cx="12" cy="7" r="2.2" />
          <path d="M6.5 19c.8-3.2 2.8-5 5.5-5s4.7 1.8 5.5 5" />
          <path d="M5 10a7 7 0 0 1 14 0" strokeDasharray="2 2.5" />
          <path d="M17.5 7.5L19 10l2-1.8" />
        </svg>
      ) : (
        <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round">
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
    info: 'humdam-accent-soft border humdam-accent-text',
    success: 'bg-[#A8C9B5]/25 border-[#2E5E48]/35 dark:border-[#A8C9B5]/45 text-[#2E5E48] dark:text-[#A8C9B5]',
    warning: 'bg-amber-500/15 border-amber-600/40 text-amber-900 dark:text-amber-100',
    error: 'bg-rose-600/15 border-rose-600/40 text-rose-900 dark:text-rose-100',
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
      className={`px-4 py-3 rounded-2xl border flex items-center justify-between gap-3 text-xs sm:text-sm font-medium ${toneStyles[tone]} ${className}`}
    >
      <div className="flex items-center gap-2.5 min-w-0">
        <ToneIcon className="h-4 w-4 shrink-0" />
        <span className="leading-snug">{message}</span>
      </div>
      {onDismiss && (
        <button
          type="button"
          onClick={onDismiss}
          aria-label="Dismiss message"
          className="min-h-[34px] min-w-[34px] rounded-xl flex items-center justify-center hover:bg-black/5 dark:hover:bg-white/10 shrink-0"
        >
          <X className="h-4 w-4" />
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
      className={`relative inline-flex h-8 w-14 shrink-0 cursor-pointer items-center rounded-full border-2 p-0.5 transition-colors duration-150 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--humdam-accent)] dark:focus-visible:outline-[var(--humdam-accent-light)] ${
        checked
          ? 'border-transparent'
          : 'bg-slate-300/80 dark:bg-slate-700/80 border-slate-500/45 dark:border-white/30'
      }`}
      style={checked ? { backgroundColor: 'var(--humdam-accent)' } : undefined}
    >
      <span
        className={`inline-block h-6 w-6 transform rounded-full bg-white shadow-sm transition-transform duration-150 ${
          checked
            ? 'translate-x-6 rtl:-translate-x-6'
            : 'translate-x-0'
        }`}
      />
    </button>
  );
};
