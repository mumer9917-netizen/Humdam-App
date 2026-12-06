import React, { useEffect, useRef, useState } from 'react';
import { AlertTriangle, CheckCircle2, Info, Plus, X, XCircle } from 'lucide-react';
import { ACCENT_PALETTES } from '../data/contentCatalog';
import type { AccentPaletteId, DisabilityCategoryId, LanguageMode } from '../types/humdam';

interface LiquidGlassBackdropProps {
  dark: boolean;
  accentPalette: AccentPaletteId;
  reducedMotion?: boolean;
  highContrast?: boolean;
}

function hexToRgb(hex: string): [number, number, number] {
  const clean = hex.replace('#', '');
  const num = parseInt(clean, 16);
  return [(num >> 16) & 255, (num >> 8) & 255, num & 255];
}

export const LiquidGlassBackdrop: React.FC<LiquidGlassBackdropProps> = ({
  dark,
  accentPalette,
  reducedMotion = false,
  highContrast = false,
}) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d', { alpha: false });
    if (!ctx) return;

    const palette =
      ACCENT_PALETTES.find((p) => p.id === accentPalette) ?? ACCENT_PALETTES[0];
    const [ar, ag, ab] = hexToRgb(palette.swatchHex);
    const [dr, dg, db] = hexToRgb(palette.darkSwatchHex);

    let rafId = 0;
    let time = 0;

    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 1.5);
      canvas.width = Math.max(1, Math.floor(window.innerWidth * dpr));
      canvas.height = Math.max(1, Math.floor(window.innerHeight * dpr));
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };

    const drawFrame = (t: number) => {
      const w = window.innerWidth;
      const h = window.innerHeight;
      const cx = w * 0.5;

      if (highContrast) {
        ctx.fillStyle = dark ? '#050508' : '#F4F5F8';
        ctx.fillRect(0, 0, w, h);
        return;
      }

      if (dark) {
        // Liquid Glass v3.0 — Obsidian Silk Aura
        ctx.fillStyle = '#070608';
        ctx.fillRect(0, 0, w, h);

        ctx.save();
        ctx.globalCompositeOperation = 'screen';
        const ribbons = [
          {
            c1: `rgba(${dr},${dg},${db},0.85)`,
            c2: `rgba(${ar},${ag},${ab},0.92)`,
            yBase: h * 0.34,
            amp: Math.min(76, h * 0.09),
            freq: 0.0036,
            speed: 0.45,
            lw: Math.min(120, h * 0.16),
          },
          {
            c1: `rgba(${Math.max(20, Math.floor(dr * 0.65))},${Math.max(12, Math.floor(dg * 0.65))},${Math.max(18, Math.floor(db * 0.65))},0.78)`,
            c2: `rgba(${ar},${ag},${ab},0.65)`,
            yBase: h * 0.60,
            amp: Math.min(88, h * 0.11),
            freq: 0.0031,
            speed: -0.35,
            lw: Math.min(136, h * 0.18),
          },
          {
            c1: 'rgba(210, 210, 224, 0.24)',
            c2: 'rgba(255, 255, 255, 0.32)',
            yBase: h * 0.48,
            amp: Math.min(54, h * 0.07),
            freq: 0.0044,
            speed: 0.55,
            lw: 24,
          },
        ];

        for (const r of ribbons) {
          const g = ctx.createLinearGradient(0, 0, w, 0);
          g.addColorStop(0, r.c1);
          g.addColorStop(0.5, r.c2);
          g.addColorStop(1, r.c1);
          ctx.strokeStyle = g;
          ctx.lineWidth = r.lw;
          ctx.lineCap = 'round';
          ctx.beginPath();
          for (let x = -40; x <= w + 40; x += 28) {
            const y =
              r.yBase +
              Math.sin(x * r.freq + t * r.speed) * r.amp +
              Math.cos(x * r.freq * 1.6 - t * r.speed * 0.6) * (r.amp * 0.35);
            if (x === -40) ctx.moveTo(x, y);
            else ctx.lineTo(x, y);
          }
          ctx.stroke();
        }
        ctx.restore();

        // Subtle optical diffusion vignette so card contrast stays crisp
        const vig = ctx.createRadialGradient(cx, h * 0.45, Math.min(w, h) * 0.12, cx, h * 0.5, Math.max(w, h) * 0.78);
        vig.addColorStop(0, 'rgba(7, 6, 8, 0.16)');
        vig.addColorStop(1, 'rgba(4, 4, 6, 0.62)');
        ctx.fillStyle = vig;
        ctx.fillRect(0, 0, w, h);
      } else {
        // Liquid Glass v3.0 — Daylight Pearl
        ctx.fillStyle = '#F2F2F6';
        ctx.fillRect(0, 0, w, h);

        const driftX = Math.sin(t * 0.35) * 32;
        const gWarm = ctx.createRadialGradient(
          cx - 140 + driftX,
          h * 0.32,
          0,
          cx - 140 + driftX,
          h * 0.32,
          Math.max(w, h) * 0.48
        );
        gWarm.addColorStop(0, `rgba(${ar}, ${ag}, ${ab}, 0.16)`);
        gWarm.addColorStop(1, 'rgba(242, 242, 246, 0)');
        ctx.fillStyle = gWarm;
        ctx.fillRect(0, 0, w, h);

        const gCool = ctx.createRadialGradient(
          cx + 180 - driftX,
          h * 0.68,
          0,
          cx + 180 - driftX,
          h * 0.68,
          Math.max(w, h) * 0.42
        );
        gCool.addColorStop(0, 'rgba(18, 18, 28, 0.10)');
        gCool.addColorStop(1, 'rgba(242, 242, 246, 0)');
        ctx.fillStyle = gCool;
        ctx.fillRect(0, 0, w, h);

        // Delicate architectural hairline grid behind translucent pearl cards
        const step = 48;
        ctx.strokeStyle = 'rgba(14, 14, 18, 0.05)';
        ctx.lineWidth = 1;
        ctx.beginPath();
        for (let x = ((cx % step) + step) % step; x < w; x += step) {
          ctx.moveTo(x, 0);
          ctx.lineTo(x, h);
        }
        for (let y = (h % step) * 0.5; y < h; y += step) {
          ctx.moveTo(0, y);
          ctx.lineTo(w, y);
        }
        ctx.stroke();
      }
    };

    resize();
    drawFrame(0);
    window.addEventListener('resize', resize);

    let last = performance.now();
    const loop = (now: number) => {
      const dt = Math.min(0.05, (now - last) / 1000);
      last = now;
      if (!reducedMotion && !highContrast) {
        time += dt * 0.85;
        drawFrame(time);
      }
      rafId = window.requestAnimationFrame(loop);
    };

    if (!reducedMotion && !highContrast) {
      rafId = window.requestAnimationFrame(loop);
    }

    return () => {
      window.removeEventListener('resize', resize);
      if (rafId) window.cancelAnimationFrame(rafId);
    };
  }, [dark, accentPalette, reducedMotion, highContrast]);

  return (
    <canvas
      ref={canvasRef}
      id="lg-bg"
      aria-hidden="true"
      className="fixed inset-0 w-full h-full pointer-events-none z-0"
    />
  );
};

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
    <Tag
      className={`liquid-glass-card rounded-3xl transition-all duration-200 ease-out ${className}`}
    >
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
    <div
      className={`liquid-glass-inset rounded-2xl transition-colors duration-150 ease-out ${className}`}
    >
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
      className={`liquid-glass-fab fixed z-30 flex h-[52px] w-[52px] items-center justify-center rounded-full text-white active:scale-95 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--humdam-accent)] ${className}`}
    >
      <Plus className="h-5 w-5" strokeWidth={2} />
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
  isRtl?: boolean;
  className?: string;
}

export function FloatingGlassNavBar<T extends string>({
  items,
  activeId,
  onSelect,
  isRtl = false,
  className = '',
}: FloatingGlassNavBarProps<T>) {
  const activeIdx = Math.max(
    0,
    items.findIndex((i) => i.id === activeId)
  );
  const count = Math.max(1, items.length);

  return (
    <nav
      aria-label="Mobile navigation"
      className={`md:hidden fixed bottom-3 left-3 right-3 z-40 max-w-md mx-auto ${className}`}
    >
      <div className="liquid-glass-floating-nav rounded-[32px] p-1.5 relative">
        <div
          className="relative grid items-center"
          style={{ gridTemplateColumns: `repeat(${count}, minmax(0, 1fr))` }}
        >
          {/* Animated Spring-Sliding Refractive Lens Bubble */}
          <div
            aria-hidden="true"
            className="lg-dock-bubble absolute top-0 bottom-0 rounded-full pointer-events-none transition-transform duration-300"
            style={{
              width: `${100 / count}%`,
              transitionTimingFunction: 'cubic-bezier(0.22, 1.25, 0.36, 1)',
              transform: `translateX(${isRtl ? -activeIdx * 100 : activeIdx * 100}%)`,
            }}
          />

          {items.map((item) => {
            const Icon = item.icon;
            const active = activeId === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onSelect(item.id)}
                aria-current={active ? 'page' : undefined}
                className={`relative z-10 min-h-[54px] px-1.5 py-1.5 rounded-full flex flex-col items-center justify-center gap-0.5 transition-transform duration-200 ease-out ${
                  active
                    ? 'text-white font-bold scale-[1.03]'
                    : 'text-[#525260] dark:text-white/70 hover:text-[#0E0E12] dark:hover:text-white'
                }`}
              >
                <Icon className="h-[19px] w-[19px] shrink-0" strokeWidth={active ? 2.1 : 1.75} />
                <span className="text-[11px] leading-tight whitespace-nowrap truncate max-w-full">
                  {item.label}
                </span>
              </button>
            );
          })}
        </div>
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
      ? 'h-16 w-16 p-1 rounded-2xl'
      : size === 'xl'
      ? 'h-24 w-24 p-1.5 rounded-3xl'
      : 'h-11 w-11 p-0.5 rounded-2xl';

  return (
    <div
      className={`${boxDims} ${className} shrink-0 flex items-center justify-center overflow-hidden shadow-[inset_0_1px_0_rgba(255,255,255,0.4),0_6px_16px_rgba(var(--humdam-accent-rgb),0.28)] border border-white/25`}
      style={{
        background:
          'linear-gradient(145deg, var(--humdam-accent) 0%, var(--humdam-accent-dark) 100%)',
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
      className={`${className} shrink-0 rounded-xl liquid-glass-inset flex items-center justify-center humdam-accent-text`}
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
    info: 'liquid-glass-inset text-[#0E0E12] dark:text-white border-[rgba(var(--humdam-accent-rgb),0.34)]',
    success:
      'bg-emerald-500/12 dark:bg-emerald-500/16 border-emerald-500/35 text-emerald-900 dark:text-emerald-200 backdrop-blur-md',
    warning:
      'bg-amber-500/12 dark:bg-amber-500/16 border-amber-500/35 text-amber-900 dark:text-amber-200 backdrop-blur-md',
    error:
      'bg-rose-500/12 dark:bg-rose-500/16 border-rose-500/35 text-rose-900 dark:text-rose-200 backdrop-blur-md',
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
          className="min-h-[32px] min-w-[32px] rounded-full flex items-center justify-center hover:bg-black/5 dark:hover:bg-white/10 shrink-0 transition-colors duration-150 ease-out"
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
      className={`relative inline-flex h-8 w-14 shrink-0 cursor-pointer items-center rounded-full border p-1 transition-all duration-200 ease-out focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--humdam-accent)] ${
        checked
          ? 'border-white/30 shadow-[inset_0_1px_0_rgba(255,255,255,0.35),0_4px_14px_rgba(var(--humdam-accent-rgb),0.32)]'
          : 'liquid-glass-inset'
      }`}
      style={
        checked
          ? {
              background:
                'linear-gradient(180deg, var(--humdam-accent) 0%, var(--humdam-accent-dark) 100%)',
            }
          : undefined
      }
    >
      <span
        className={`inline-flex h-6 w-6 transform items-center justify-center rounded-full bg-white shadow-[0_2px_8px_rgba(0,0,0,0.22),inset_0_1px_0_rgba(255,255,255,0.9)] transition-transform duration-200 ${
          checked ? 'translate-x-6 rtl:-translate-x-6' : 'translate-x-0'
        }`}
        style={{ transitionTimingFunction: 'cubic-bezier(0.22, 1.25, 0.36, 1)' }}
      >
        <span
          className={`h-2 w-2 rounded-full transition-colors duration-150 ${
            checked ? 'bg-[var(--humdam-accent)]' : 'bg-slate-300 dark:bg-slate-500'
          }`}
        />
      </span>
    </button>
  );
};
