import React, { useMemo, useState } from 'react';
import {
  Activity,
  ArrowLeft,
  BarChart3,
  BookOpen,
  CalendarRange,
  ChevronLeft,
  ChevronRight,
  Download,
  Droplets,
  MessageSquareHeart,
  Mic,
  Smile,
} from 'lucide-react';
import type {
  ConversationHistoryEntry,
  DailyHabitLog,
  ExerciseLogItem,
  JournalEntry,
  LanguageMode,
  MoodEntry,
  TimelineEvent,
} from '../types/humdam';
import { formatReadableDate, getTodayKey } from '../utils/offlineStorage';
import {
  availableWeekStarts,
  computeWeeklyReport,
  findMoodMeta,
  generateWeeklyReportPdfBlob,
  PHASE2_MOOD_OPTIONS,
} from '../utils/phase2Analytics';
import { BiText, LiquidGlassCard, LiquidGlassStatusBanner } from './LiquidGlass';

interface WeeklyReportViewProps {
  language: LanguageMode;
  moodEntries: MoodEntry[];
  diaryEntries: JournalEntry[];
  exerciseLogs: ExerciseLogItem[];
  conversations: ConversationHistoryEntry[];
  dailyHabits: Record<string, DailyHabitLog>;
  timelineEvents: TimelineEvent[];
  onBack: () => void;
}

export const WeeklyReportView: React.FC<WeeklyReportViewProps> = ({
  language,
  moodEntries,
  diaryEntries,
  exerciseLogs,
  conversations,
  dailyHabits,
  timelineEvents,
  onBack,
}) => {
  const isEn = language === 'en';
  const todayKey = getTodayKey();
  const weekStarts = useMemo(() => availableWeekStarts(todayKey, 12), [todayKey]);
  const [weekIdx, setWeekIdx] = useState(0);
  const [exportBanner, setExportBanner] = useState<string | null>(null);

  const selectedWeekStart = weekStarts[weekIdx] ?? weekStarts[0];

  const report = useMemo(
    () =>
      computeWeeklyReport({
        weekStartDate: selectedWeekStart,
        moodEntries,
        diaryEntries,
        exerciseLogs,
        conversations,
        dailyHabits,
        timelineEvents,
      }),
    [selectedWeekStart, moodEntries, diaryEntries, exerciseLogs, conversations, dailyHabits, timelineEvents]
  );

  const handleExportPdf = () => {
    const blob = generateWeeklyReportPdfBlob(report);
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `humdam_weekly_report_${report.weekStartDate}.pdf`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);
    setExportBanner(
      isEn
        ? `Weekly PDF report downloaded (${report.weekStartDate}).`
        : `ہفتہ وار پی ڈی ایف رپورٹ ڈاؤن لوڈ ہو گئی (${report.weekStartDate})۔`
    );
  };

  const maxDailyActivity = Math.max(
    1,
    ...report.dailyBreakdown.map(
      (d) => d.moodCount + d.diaryAndVoiceCount + d.exerciseCount + d.checkInCount
    )
  );

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3 px-1">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onBack}
            aria-label={isEn ? 'Back' : 'واپس'}
            className="min-h-[42px] min-w-[42px] rounded-lg bg-white dark:bg-[#181B22] border border-[#E5E7EB] dark:border-[#262A34] flex items-center justify-center text-slate-800 dark:text-slate-100 hover:bg-slate-50 dark:hover:bg-[#21252F] transition-colors duration-150 ease-out"
          >
            <ArrowLeft className={`h-4 w-4 ${!isEn ? 'rotate-180' : ''}`} strokeWidth={1.75} />
          </button>
          <div className="space-y-0.5">
            <h1 className="text-xl sm:text-2xl font-bold text-slate-900 dark:text-slate-50">
              <BiText language={language} en="Weekly Progress Report" ur="ہفتہ وار کارکردگی رپورٹ" />
            </h1>
            <p className="text-xs sm:text-sm text-slate-500 dark:text-slate-400">
              <BiText
                language={language}
                en="Calculated strictly from your real stored records — never estimated."
                ur="صرف آپ کے حقیقی محفوظ ڈیٹا پر مبنی ہفتہ وار خلاصہ۔"
              />
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={handleExportPdf}
          disabled={!report.hasSufficientData}
          className="min-h-[42px] px-4 rounded-lg humdam-accent-btn text-xs sm:text-sm font-semibold flex items-center gap-2 disabled:opacity-45 disabled:cursor-not-allowed"
        >
          <Download className="h-4 w-4" strokeWidth={1.75} />
          <span>{isEn ? 'Export PDF' : 'پی ڈی ایف برآمد کریں'}</span>
        </button>
      </div>

      {exportBanner && (
        <LiquidGlassStatusBanner
          tone="success"
          message={exportBanner}
          onDismiss={() => setExportBanner(null)}
        />
      )}

      <LiquidGlassCard className="p-4 flex flex-wrap items-center justify-between gap-3">
        <button
          type="button"
          disabled={weekIdx >= weekStarts.length - 1}
          onClick={() => setWeekIdx((i) => Math.min(weekStarts.length - 1, i + 1))}
          className="min-h-[38px] px-3 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold flex items-center gap-1 text-slate-800 dark:text-slate-200 disabled:opacity-40"
        >
          <ChevronLeft className="h-4 w-4" strokeWidth={1.75} />
          <span>{isEn ? 'Older Week' : 'پچھلا ہفتہ'}</span>
        </button>

        <div className="flex items-center gap-2 text-xs sm:text-sm font-bold text-slate-900 dark:text-slate-100">
          <CalendarRange className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
          <span>
            {formatReadableDate(report.weekStartDate, language)} –{' '}
            {formatReadableDate(report.weekEndDate, language)}
          </span>
          {weekIdx === 0 && (
            <span className="px-2 py-0.5 rounded bg-[#F1F5F9] dark:bg-[#21252F] humdam-accent-text text-[11px]">
              {isEn ? 'This Week' : 'اس ہفتے'}
            </span>
          )}
        </div>

        <button
          type="button"
          disabled={weekIdx <= 0}
          onClick={() => setWeekIdx((i) => Math.max(0, i - 1))}
          className="min-h-[38px] px-3 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold flex items-center gap-1 text-slate-800 dark:text-slate-200 disabled:opacity-40"
        >
          <span>{isEn ? 'Newer Week' : 'اگلا ہفتہ'}</span>
          <ChevronRight className="h-4 w-4" strokeWidth={1.75} />
        </button>
      </LiquidGlassCard>

      {!report.hasSufficientData ? (
        <LiquidGlassCard className="p-8 text-center space-y-2">
          <BarChart3 className="h-7 w-7 humdam-accent-text mx-auto opacity-80" strokeWidth={1.75} />
          <h2 className="text-base font-bold text-slate-900 dark:text-slate-50">
            {isEn
              ? 'Not enough activity recorded for this week'
              : 'اس ہفتے کے لیے ابھی کافی ریکارڈ موجود نہیں'}
          </h2>
          <p className="text-xs sm:text-sm text-slate-500 dark:text-slate-400 max-w-md mx-auto">
            {isEn
              ? 'Humdam only displays genuine data from your mood check-ins, diary, exercises, and daily habits. Log activities during this week to generate real charts and summaries.'
              : 'ہمدم صرف آپ کے حقیقی موڈ، ڈائری، مشقوں اور روزانہ عادات کا ڈیٹا دکھاتا ہے۔ کوئی فرضی اعداد و شمار نہیں دکھائے جاتے۔'}
          </p>
        </LiquidGlassCard>
      ) : (
        <>
          <LiquidGlassCard className="p-5 sm:p-6">
            <div className="grid grid-cols-2 lg:grid-cols-3 gap-3">
              <div className="p-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] space-y-1">
                <div className="flex items-center justify-between text-xs text-slate-500 dark:text-slate-400">
                  <span>{isEn ? 'Mood Check-Ins' : 'موڈ اندراجات'}</span>
                  <Smile className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
                </div>
                <div className="text-2xl font-bold text-slate-900 dark:text-slate-100 tabular-nums">
                  {report.totalMoodEntries}
                </div>
                <div className="text-xs text-slate-600 dark:text-slate-300">
                  {report.dominantMood
                    ? isEn
                      ? `Most frequent: ${findMoodMeta(report.dominantMood).labelEn}`
                      : `زیادہ تر: ${findMoodMeta(report.dominantMood).labelUr}`
                    : isEn
                    ? 'No mood logged'
                    : 'کوئی موڈ نہیں'}
                </div>
              </div>

              <div className="p-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] space-y-1">
                <div className="flex items-center justify-between text-xs text-slate-500 dark:text-slate-400">
                  <span>{isEn ? 'Diary & Voice' : 'ڈائری و صوتی نوٹس'}</span>
                  <BookOpen className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
                </div>
                <div className="text-2xl font-bold text-slate-900 dark:text-slate-100 tabular-nums">
                  {report.diaryEntriesCount}
                </div>
                <div className="text-xs text-slate-600 dark:text-slate-300 flex items-center gap-1">
                  <Mic className="h-3.5 w-3.5 humdam-accent-text" strokeWidth={1.75} />
                  <span>
                    {isEn
                      ? `${report.voiceDiaryCount} voice note(s)`
                      : `${report.voiceDiaryCount} صوتی نوٹس`}
                  </span>
                </div>
              </div>

              <div className="p-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] space-y-1">
                <div className="flex items-center justify-between text-xs text-slate-500 dark:text-slate-400">
                  <span>{isEn ? 'Exercises Done' : 'مکمل مشقیں'}</span>
                  <Activity className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
                </div>
                <div className="text-2xl font-bold text-slate-900 dark:text-slate-100 tabular-nums">
                  {report.exercisesCompletedCount}
                </div>
                <div className="text-xs text-slate-600 dark:text-slate-300">
                  {isEn
                    ? `${report.activeDaysCount} active day(s) of 7`
                    : `7 میں سے ${report.activeDaysCount} فعال دن`}
                </div>
              </div>

              <div className="p-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] space-y-1">
                <div className="flex items-center justify-between text-xs text-slate-500 dark:text-slate-400">
                  <span>{isEn ? 'Daily Check-Ins' : 'ہمدم گفتگو'}</span>
                  <MessageSquareHeart className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
                </div>
                <div className="text-2xl font-bold text-slate-900 dark:text-slate-100 tabular-nums">
                  {report.dailyCheckInsCount}
                </div>
                <div className="text-xs text-slate-600 dark:text-slate-300">
                  {isEn
                    ? `${report.importantEventsCount} timeline milestone(s)`
                    : `${report.importantEventsCount} ٹائم لائن واقعات`}
                </div>
              </div>

              <div className="p-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] space-y-1 col-span-2 lg:col-span-2">
                <div className="flex items-center justify-between text-xs text-slate-500 dark:text-slate-400">
                  <span>{isEn ? 'Hydration & Meals Average' : 'پانی اور کھانے کا اوسط'}</span>
                  <Droplets className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
                </div>
                <div className="flex flex-wrap items-baseline gap-4 pt-1">
                  <div>
                    <span className="text-2xl font-bold text-slate-900 dark:text-slate-100 tabular-nums">
                      {report.averageWaterGlasses.toFixed(1)}
                    </span>{' '}
                    <span className="text-xs text-slate-600 dark:text-slate-300">
                      {isEn ? 'avg water glasses / active day' : 'اوسط گلاس پانی روزانہ'}
                    </span>
                  </div>
                  <div>
                    <span className="text-2xl font-bold text-slate-900 dark:text-slate-100 tabular-nums">
                      {report.totalMealsLogged}
                    </span>{' '}
                    <span className="text-xs text-slate-600 dark:text-slate-300">
                      {isEn ? 'total meals logged' : 'کل کھانے درج ہوئے'}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </LiquidGlassCard>

          <LiquidGlassCard className="p-5 sm:p-6 space-y-4">
            <h2 className="text-base font-bold text-slate-900 dark:text-slate-50">
              {isEn ? '7-Day Activity Chart' : 'سات دنوں کی سرگرمی کا چارٹ'}
            </h2>
            <div className="h-36 flex items-end gap-2 pt-2" dir="ltr">
              {report.dailyBreakdown.map((day) => {
                const total =
                  day.moodCount + day.diaryAndVoiceCount + day.exerciseCount + day.checkInCount;
                const heightPct = total > 0 ? Math.max(18, Math.round((total / maxDailyActivity) * 100)) : 8;
                const domMeta = day.dominantMood ? findMoodMeta(day.dominantMood) : null;
                return (
                  <div
                    key={day.date}
                    className="flex-1 h-full flex flex-col justify-end items-center gap-1.5"
                  >
                    <span className="text-[11px] font-bold tabular-nums text-slate-700 dark:text-slate-300">
                      {total > 0 ? total : ''}
                    </span>
                    <div
                      className="w-full max-w-[38px] rounded-t-sm transition-all duration-200 ease-out"
                      style={{
                        height: `${heightPct}%`,
                        backgroundColor: domMeta
                          ? domMeta.colorHex
                          : total > 0
                          ? 'var(--humdam-accent)'
                          : 'rgba(148,163,184,0.3)',
                      }}
                    />
                    <span className="text-[11px] text-slate-500 dark:text-slate-400 tabular-nums">
                      {day.date.slice(5)}
                    </span>
                  </div>
                );
              })}
            </div>
          </LiquidGlassCard>

          {report.totalMoodEntries > 0 && (
            <LiquidGlassCard className="p-5 sm:p-6 space-y-3">
              <h2 className="text-base font-bold text-slate-900 dark:text-slate-50">
                {isEn ? 'Weekly Mood Statistics' : 'ہفتہ وار موڈ کے اعداد و شمار'}
              </h2>
              {PHASE2_MOOD_OPTIONS.map((opt) => {
                const count = report.moodDistribution[opt.key] ?? 0;
                const pct = Math.round((count / report.totalMoodEntries) * 100);
                return (
                  <div key={opt.key} className="flex items-center gap-3 text-xs">
                    <span className="w-24 font-semibold text-slate-800 dark:text-slate-200 shrink-0">
                      {isEn ? opt.labelEn : opt.labelUr}
                    </span>
                    <div className="flex-1 h-2 rounded-full bg-slate-200 dark:bg-slate-700 overflow-hidden">
                      <div
                        className="h-full rounded-full"
                        style={{ width: `${pct}%`, backgroundColor: opt.colorHex }}
                      />
                    </div>
                    <span className="w-16 text-end font-semibold tabular-nums">
                      {count} ({pct}%)
                    </span>
                  </div>
                );
              })}
            </LiquidGlassCard>
          )}

          <LiquidGlassCard className="p-5 sm:p-6 space-y-3">
            <h2 className="text-base font-bold text-slate-900 dark:text-slate-50">
              {isEn ? 'Day-by-Day Summary' : 'ہر دن کی تفصیل'}
            </h2>
            <div className="divide-y divide-[#E5E7EB] dark:divide-[#262A34]">
              {report.dailyBreakdown.map((day) => {
                const domMeta = day.dominantMood ? findMoodMeta(day.dominantMood) : null;
                return (
                  <div
                    key={day.date}
                    className="py-3 first:pt-1 last:pb-1 flex flex-wrap items-center justify-between gap-2 text-xs"
                  >
                    <div className="flex items-center gap-2 font-bold text-slate-900 dark:text-slate-100">
                      <span>{formatReadableDate(day.date, language)}</span>
                      {domMeta && (
                        <span
                          className="px-2 py-0.5 rounded text-[11px] font-semibold text-white"
                          style={{ backgroundColor: domMeta.colorHex }}
                        >
                          {isEn ? domMeta.labelEn : domMeta.labelUr}
                        </span>
                      )}
                    </div>
                    <div className="text-slate-500 dark:text-slate-400 flex flex-wrap items-center gap-3 tabular-nums">
                      <span>
                        {isEn ? 'Moods' : 'موڈ'}: {day.moodCount}
                      </span>
                      <span>
                        {isEn ? 'Diary' : 'ڈائری'}: {day.diaryAndVoiceCount}
                      </span>
                      <span>
                        {isEn ? 'Exercises' : 'ورزش'}: {day.exerciseCount}
                      </span>
                      <span>
                        {isEn ? 'Water' : 'پانی'}: {day.waterGlasses}
                      </span>
                    </div>
                  </div>
                );
              })}
            </div>
          </LiquidGlassCard>
        </>
      )}
    </div>
  );
};
