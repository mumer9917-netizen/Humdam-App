import React, { useEffect, useMemo, useState } from 'react';
import {
  CheckCircle2,
  Pause,
  Play,
  RotateCcw,
  Square,
  Vibrate,
  Volume2,
  X,
} from 'lucide-react';
import { DISABILITY_CATEGORIES } from '../data/contentCatalog';
import type {
  DisabilityCategoryId,
  ExerciseItem,
  LanguageMode,
} from '../types/humdam';
import {
  getDeviceTimeSlot,
  speakText,
  stopSpeaking,
  vibratePulse,
} from '../utils/deviceTimeAndAccess';
import {
  BiText,
  ExerciseVectorIcon,
  LiquidGlassCard,
  LiquidGlassInset,
  LiquidGlassStatusBanner,
} from './LiquidGlass';

function formatExerciseTimeSlot(slot: string, lang: LanguageMode): string {
  switch (slot) {
    case 'morning':
      return lang === 'en' ? 'Morning' : 'صبح';
    case 'afternoon':
      return lang === 'en' ? 'Afternoon' : 'دوپہر';
    case 'evening':
      return lang === 'en' ? 'Evening' : 'شام';
    case 'night':
      return lang === 'en' ? 'Night' : 'رات';
    default:
      return lang === 'en' ? 'Anytime' : 'کسی بھی وقت';
  }
}

function getExerciseDisabilityTitle(ex: ExerciseItem, lang: LanguageMode): string {
  if (lang === 'en') {
    return (
      ex.disability_title_en ??
      DISABILITY_CATEGORIES.find((c) => c.id === ex.disability_type)?.titleEn ??
      ex.disability_title_ur
    );
  }
  return ex.disability_title_ur;
}

interface ExerciseViewProps {
  language: LanguageMode;
  selectedDisabilities: DisabilityCategoryId[];
  exercises: ExerciseItem[];
  completedExerciseIdsToday: number[];
  initialExerciseId?: number | null;
  onCompleteExercise: (exercise: ExerciseItem) => void;
}

export const ExerciseView: React.FC<ExerciseViewProps> = ({
  language,
  selectedDisabilities,
  exercises,
  completedExerciseIdsToday,
  initialExerciseId = null,
  onCompleteExercise,
}) => {
  const [activeCategory, setActiveCategory] = useState<DisabilityCategoryId>(
    selectedDisabilities[0] ?? 'wheelchair'
  );
  const [activeExercise, setActiveExercise] = useState<ExerciseItem | null>(() =>
    initialExerciseId ? exercises.find((e) => e.id === initialExerciseId) ?? null : null
  );
  const [remainingSeconds, setRemainingSeconds] = useState<number>(
    activeExercise ? activeExercise.duration_seconds : 0
  );
  const [isRunning, setIsRunning] = useState(false);
  const [statusBanner, setStatusBanner] = useState<{
    tone: 'info' | 'success';
    message: string;
  } | null>(null);

  const timeSlot = getDeviceTimeSlot();
  const isHearingSpeechMode =
    activeCategory === 'hearing_speech' ||
    selectedDisabilities.includes('hearing_speech');

  useEffect(() => {
    if (initialExerciseId) {
      const target = exercises.find((e) => e.id === initialExerciseId);
      if (target) {
        setActiveCategory(target.disability_type);
        setActiveExercise(target);
        setRemainingSeconds(target.duration_seconds);
        setIsRunning(false);
        setStatusBanner(null);
      }
    }
  }, [initialExerciseId, exercises]);

  useEffect(() => {
    if (!isRunning || !activeExercise) return;
    if (remainingSeconds <= 0) {
      setIsRunning(false);
      if (isHearingSpeechMode) vibratePulse(true);
      onCompleteExercise(activeExercise);
      setStatusBanner({
        tone: 'success',
        message:
          language === 'en'
            ? `Great job completing "${activeExercise.title_en}"!`
            : `"${activeExercise.title_ur}" مشق مکمل کرنے پر شاباش!`,
      });
      return;
    }

    const timer = window.setTimeout(() => {
      const next = remainingSeconds - 1;
      setRemainingSeconds(next);
      if (next > 0 && next % 15 === 0 && isHearingSpeechMode) {
        vibratePulse(false);
      }
    }, 1000);

    return () => window.clearTimeout(timer);
  }, [isRunning, remainingSeconds, activeExercise, isHearingSpeechMode, onCompleteExercise, language]);

  const filteredExercises = useMemo(
    () => exercises.filter((e) => e.disability_type === activeCategory),
    [exercises, activeCategory]
  );

  const startExercise = (ex: ExerciseItem) => {
    setActiveExercise(ex);
    setRemainingSeconds(ex.duration_seconds);
    setIsRunning(true);
    setStatusBanner(null);
    if (isHearingSpeechMode) vibratePulse(false);
  };

  const progressFraction = activeExercise
    ? 1 - remainingSeconds / Math.max(1, activeExercise.duration_seconds)
    : 0;
  const activeSteps = activeExercise
    ? language === 'en'
      ? activeExercise.steps_en
      : activeExercise.steps_ur
    : [];
  const activeStepIndex =
    isRunning && activeSteps.length > 0
      ? Math.min(
          activeSteps.length - 1,
          Math.floor(Math.max(0, Math.min(0.999, progressFraction)) * activeSteps.length)
        )
      : -1;
  const circleRadius = 46;
  const circumference = 2 * Math.PI * circleRadius;
  const dashOffset = circumference * (1 - Math.min(1, Math.max(0, progressFraction)));

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4 px-1">
        <div className="space-y-1">
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
            <BiText
              language={language}
              en="Adaptive Wellness Exercises"
              ur="آسان اور محفوظ ورزشیں"
            />
          </h1>
          <p className="text-sm text-slate-600 dark:text-slate-300">
            <BiText
              language={language}
              en={`Tailored for ${timeSlot.titleEn} · Gentle, pain-free guided routines`}
              ur={`${timeSlot.titleUr} کے لیے موزوں · بغیر دباؤ کی ہلکی مشقیں`}
            />
          </p>
        </div>

        {isHearingSpeechMode && (
          <span className="flex items-center gap-1.5 text-xs font-semibold humdam-accent-text">
            <Vibrate className="h-4 w-4" strokeWidth={1.75} />
            <span>{language === 'en' ? 'Visual + Haptics' : 'بصری و وائبریشن'}</span>
          </span>
        )}
      </div>

      {statusBanner && (
        <LiquidGlassStatusBanner
          tone={statusBanner.tone}
          message={statusBanner.message}
          onDismiss={() => setStatusBanner(null)}
        />
      )}

      {/* Category Switcher (16px outer / 8px padding -> 8px inner radius) */}
      <LiquidGlassCard className="p-2">
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
          {DISABILITY_CATEGORIES.map((cat) => {
            const active = activeCategory === cat.id;
            return (
              <button
                key={cat.id}
                type="button"
                onClick={() => setActiveCategory(cat.id)}
                className={`min-h-[42px] px-3 py-2 rounded-lg text-xs font-semibold text-center transition-colors duration-150 ease-out ${
                  active
                    ? 'humdam-accent-btn'
                    : 'text-slate-700 dark:text-slate-200 hover:bg-[#F1F5F9] dark:hover:bg-[#21252F]'
                }`}
              >
                {language === 'en' ? cat.titleEn : cat.titleUr}
              </button>
            );
          })}
        </div>
      </LiquidGlassCard>

      {/* Active Guided Player */}
      {activeExercise && (
        <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-5">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div className="flex items-center gap-3">
              <ExerciseVectorIcon
                disabilityType={activeExercise.disability_type}
                exerciseId={activeExercise.id}
                className="h-11 w-11"
              />
              <div className="space-y-0.5">
                <p className={`text-xs font-semibold humdam-accent-text ${language === 'ur' ? 'font-urdu' : ''}`}>
                  {getExerciseDisabilityTitle(activeExercise, language)} ·{' '}
                  {language === 'en'
                    ? (activeExercise.accessibility_cue_en ?? activeExercise.accessibility_cue_ur)
                    : activeExercise.accessibility_cue_ur}
                </p>
                <h2 className="text-xl font-bold text-slate-900 dark:text-white">
                  <BiText
                    language={language}
                    ur={activeExercise.title_ur}
                    en={activeExercise.title_en}
                  />
                </h2>
              </div>
            </div>

            <button
              type="button"
              onClick={() =>
                speakText(
                  (language === 'en' ? activeExercise.steps_en : activeExercise.steps_ur).join(
                    '. '
                  ),
                  language !== 'en'
                )
              }
              className="min-h-[40px] px-3.5 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold humdam-accent-text flex items-center gap-1.5 hover:bg-slate-200 dark:hover:bg-[#2A303C] transition-colors duration-150 ease-out"
            >
              <Volume2 className="h-4 w-4" strokeWidth={1.75} />
              <span>{language === 'en' ? 'Listen' : 'سنیں'}</span>
            </button>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-12 gap-6 items-center">
            <div className="md:col-span-4 flex flex-col items-center justify-center">
              <div className="relative h-32 w-32 flex items-center justify-center">
                <svg className="h-32 w-32 -rotate-90" viewBox="0 0 110 110">
                  <circle
                    cx="55"
                    cy="55"
                    r={circleRadius}
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="8"
                    className="text-slate-200 dark:text-slate-700"
                  />
                  <circle
                    cx="55"
                    cy="55"
                    r={circleRadius}
                    fill="none"
                    stroke={
                      remainingSeconds <= 10 && isRunning
                        ? '#15803D'
                        : 'var(--humdam-accent)'
                    }
                    strokeWidth="8"
                    strokeLinecap="round"
                    strokeDasharray={circumference}
                    strokeDashoffset={dashOffset}
                    className="transition-all duration-200 ease-out"
                  />
                </svg>
                <span className="absolute text-2xl font-bold text-slate-900 dark:text-white tabular-nums">
                  {remainingSeconds}s
                </span>
              </div>
              <p className="text-xs text-slate-600 dark:text-slate-300 mt-2">
                {isRunning
                  ? remainingSeconds <= 10
                    ? language === 'en'
                      ? 'Almost complete'
                      : 'آخری لمحات'
                    : language === 'en'
                    ? 'Breathe steadily'
                    : 'آہستہ سانس لیں'
                  : language === 'en'
                  ? 'Paused'
                  : 'توقف'}
              </p>
            </div>

            <div className="md:col-span-8 space-y-3">
              <LiquidGlassInset className="p-3.5">
                <ol className="space-y-1.5">
                  {activeSteps.map((stepText, idx) => {
                    const isStepActive = idx === activeStepIndex;
                    return (
                      <li
                        key={idx}
                        className={`text-sm sm:text-base leading-relaxed rounded-lg px-2.5 py-1.5 transition-colors duration-150 ease-out ${
                          isStepActive
                            ? 'bg-[#1E293B] text-white font-semibold'
                            : 'text-slate-800 dark:text-slate-100'
                        }`}
                      >
                        <span className={`font-bold tabular-nums me-2 ${isStepActive ? 'text-slate-200' : 'humdam-accent-text'}`}>
                          {idx + 1}.
                        </span>
                        <span>{stepText}</span>
                      </li>
                    );
                  })}
                </ol>
              </LiquidGlassInset>

              <p className={`text-xs text-slate-600 dark:text-slate-300 pt-2 border-t border-[#E5E7EB] dark:border-[#262A34] ${language === 'ur' ? 'font-urdu text-sm' : ''}`}>
                {language === 'en'
                  ? (activeExercise.safety_note_en ?? activeExercise.safety_note_ur)
                  : activeExercise.safety_note_ur}
              </p>

              <div className="flex flex-wrap items-center gap-2 pt-1">
                <button
                  type="button"
                  onClick={() => {
                    if (!isRunning && remainingSeconds === 0) {
                      setRemainingSeconds(activeExercise.duration_seconds);
                    }
                    setStatusBanner(null);
                    setIsRunning((r) => !r);
                    if (isHearingSpeechMode) vibratePulse(false);
                  }}
                  className="min-h-[42px] px-5 rounded-lg humdam-accent-btn text-sm font-semibold flex items-center gap-2"
                >
                  {isRunning ? (
                    <Pause className="h-4 w-4" strokeWidth={1.75} />
                  ) : (
                    <Play className="h-4 w-4" strokeWidth={1.75} />
                  )}
                  <span>
                    {isRunning
                      ? language === 'en'
                        ? 'Pause'
                        : 'توقف'
                      : remainingSeconds < activeExercise.duration_seconds
                      ? language === 'en'
                        ? 'Resume'
                        : 'جاری رکھیں'
                      : language === 'en'
                      ? 'Start'
                      : 'شروع کریں'}
                  </span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setIsRunning(false);
                    stopSpeaking();
                    setRemainingSeconds(activeExercise.duration_seconds);
                    setStatusBanner({
                      tone: 'info',
                      message:
                        language === 'en'
                          ? 'Session stopped safely. Restart whenever you feel comfortable.'
                          : 'مشق حفاظت سے روک دی گئی۔ جب آرام محسوس ہو دوبارہ شروع کریں۔',
                    });
                  }}
                  className="min-h-[42px] px-4 rounded-lg bg-rose-50 dark:bg-rose-950/35 border border-rose-200 dark:border-rose-800/60 text-rose-700 dark:text-rose-300 text-sm font-semibold flex items-center gap-1.5 transition-colors duration-150 ease-out"
                >
                  <Square className="h-4 w-4" strokeWidth={1.75} />
                  <span>{language === 'en' ? 'Stop' : 'روکیں'}</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setIsRunning(false);
                    setStatusBanner(null);
                    setRemainingSeconds(activeExercise.duration_seconds);
                  }}
                  className="min-h-[42px] px-4 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-100 text-sm font-medium flex items-center gap-1.5 hover:bg-slate-200 dark:hover:bg-[#2A303C] transition-colors duration-150 ease-out"
                >
                  <RotateCcw className="h-4 w-4" strokeWidth={1.75} />
                  <span>{language === 'en' ? 'Reset' : 'دوبارہ'}</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setIsRunning(false);
                    stopSpeaking();
                    setActiveExercise(null);
                  }}
                  className="min-h-[42px] px-4 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-100 text-sm font-medium flex items-center gap-1.5 hover:bg-slate-200 dark:hover:bg-[#2A303C] transition-colors duration-150 ease-out"
                >
                  <X className="h-4 w-4" strokeWidth={1.75} />
                  <span>{language === 'en' ? 'Close' : 'بند کریں'}</span>
                </button>
              </div>
            </div>
          </div>
        </LiquidGlassCard>
      )}

      {/* Exercises Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {filteredExercises.map((ex) => {
          const isTimeMatch = ex.time_of_day === timeSlot.slot;
          const isCompleted = completedExerciseIdsToday.includes(ex.id);
          return (
            <LiquidGlassCard key={ex.id} as="article" className="p-5 flex flex-col justify-between gap-4">
              <div className="space-y-3">
                <div className="flex items-start justify-between gap-3">
                  <div className="flex items-center gap-3 min-w-0">
                    <ExerciseVectorIcon disabilityType={ex.disability_type} exerciseId={ex.id} />
                    <div className="min-w-0 space-y-0.5">
                      <div className="text-xs flex items-center gap-1.5">
                        <span
                          className={
                            isTimeMatch
                              ? 'font-bold humdam-accent-text'
                              : 'text-slate-500 dark:text-slate-400'
                          }
                        >
                          <span className="tabular-nums">{ex.duration_seconds}s</span>
                          <span aria-hidden="true" className="mx-1.5">·</span>
                          <span>{formatExerciseTimeSlot(ex.time_of_day, language)}</span>
                        </span>
                      </div>
                      <h3 className="text-base sm:text-lg font-bold text-slate-900 dark:text-white">
                        <BiText language={language} ur={ex.title_ur} en={ex.title_en} />
                      </h3>
                    </div>
                  </div>

                  {isCompleted && (
                    <span className="flex items-center gap-1 text-emerald-700 dark:text-emerald-400 text-xs font-semibold shrink-0">
                      <CheckCircle2 className="h-4 w-4" strokeWidth={1.75} />
                      <span>{language === 'en' ? 'Done' : 'مکمل'}</span>
                    </span>
                  )}
                </div>

                <p className={`text-xs sm:text-sm text-slate-600 dark:text-slate-300 ${language === 'ur' ? 'font-urdu' : ''}`}>
                  {language === 'en'
                    ? (ex.accessibility_cue_en ?? ex.accessibility_cue_ur)
                    : ex.accessibility_cue_ur}
                </p>
              </div>

              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => startExercise(ex)}
                  className="min-h-[42px] flex-1 rounded-lg humdam-accent-btn text-xs sm:text-sm font-semibold"
                >
                  {language === 'en' ? 'Begin Guided Exercise' : 'مشق شروع کریں'}
                </button>
                <button
                  type="button"
                  onClick={() =>
                    speakText(
                      (language === 'en' ? ex.steps_en : ex.steps_ur).join('. '),
                      language !== 'en'
                    )
                  }
                  aria-label="Listen to steps"
                  className="min-h-[42px] min-w-[42px] rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] flex items-center justify-center humdam-accent-text hover:bg-slate-200 dark:hover:bg-[#2A303C] transition-colors duration-150 ease-out"
                >
                  <Volume2 className="h-4 w-4" strokeWidth={1.75} />
                </button>
              </div>
            </LiquidGlassCard>
          );
        })}
      </div>
    </div>
  );
};
