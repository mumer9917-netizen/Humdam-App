import React, { useMemo, useState } from 'react';
import {
  ArrowLeft,
  CalendarDays,
  ChevronLeft,
  ChevronRight,
  Info,
  Pencil,
  Plus,
  Smile,
  Trash2,
  TrendingUp,
  X,
} from 'lucide-react';
import type { LanguageMode, MoodEntry, Phase2MoodKey } from '../types/humdam';
import { formatReadableDate, getTodayKey } from '../utils/offlineStorage';
import {
  combineDateAndTimeEpoch,
  computeMoodTrends,
  findMoodMeta,
  formatDateKey,
  formatEpochTime,
  PHASE2_MOOD_OPTIONS,
} from '../utils/phase2Analytics';
import { BiText, LiquidGlassCard, LiquidGlassStatusBanner } from './LiquidGlass';

interface MoodTrackerViewProps {
  language: LanguageMode;
  entries: MoodEntry[];
  onAddMoodEntry: (entry: MoodEntry) => void;
  onUpdateMoodEntry: (entry: MoodEntry) => void;
  onDeleteMoodEntry: (id: string) => void;
  onBack: () => void;
}

export const MoodTrackerView: React.FC<MoodTrackerViewProps> = ({
  language,
  entries,
  onAddMoodEntry,
  onUpdateMoodEntry,
  onDeleteMoodEntry,
  onBack,
}) => {
  const isEn = language === 'en';
  const todayKey = getTodayKey();

  const [selectedMood, setSelectedMood] = useState<Phase2MoodKey>('calm');
  const [note, setNote] = useState('');
  const [dateKey, setDateKey] = useState(todayKey);
  const [timeStr, setTimeStr] = useState(() => {
    const now = new Date();
    return `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
  });
  const [editingEntry, setEditingEntry] = useState<MoodEntry | null>(null);
  const [confirmDeleteId, setConfirmDeleteId] = useState<string | null>(null);
  const [trendRange, setTrendRange] = useState<'weekly' | 'monthly'>('weekly');
  const [calendarMonth, setCalendarMonth] = useState(() => {
    const d = new Date();
    return new Date(d.getFullYear(), d.getMonth(), 1);
  });
  const [calendarSelectedDay, setCalendarSelectedDay] = useState<string | null>(todayKey);
  const [banner, setBanner] = useState<{ tone: 'success' | 'info'; message: string } | null>(null);

  const sortedEntries = useMemo(
    () => [...entries].sort((a, b) => b.timestamp - a.timestamp),
    [entries]
  );

  const trendSummary = useMemo(
    () => computeMoodTrends(entries, todayKey, trendRange === 'weekly' ? 7 : 30),
    [entries, todayKey, trendRange]
  );

  const entriesByDate = useMemo(() => {
    const map: Record<string, MoodEntry[]> = {};
    for (const item of sortedEntries) {
      if (!map[item.date]) map[item.date] = [];
      map[item.date].push(item);
    }
    return map;
  }, [sortedEntries]);

  const calendarDays = useMemo(() => {
    const year = calendarMonth.getFullYear();
    const month = calendarMonth.getMonth();
    const firstDay = new Date(year, month, 1);
    const totalDays = new Date(year, month + 1, 0).getDate();
    const startOffset = firstDay.getDay();
    const cells: (string | null)[] = [];
    for (let i = 0; i < startOffset; i++) cells.push(null);
    for (let d = 1; d <= totalDays; d++) {
      cells.push(formatDateKey(new Date(year, month, d)));
    }
    while (cells.length % 7 !== 0) cells.push(null);
    return cells;
  }, [calendarMonth]);

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    const [hh, mm] = timeStr.split(':').map((n) => Number(n));
    const safeH = Number.isFinite(hh) ? Math.max(0, Math.min(23, hh)) : 12;
    const safeM = Number.isFinite(mm) ? Math.max(0, Math.min(59, mm)) : 0;
    const timestamp = combineDateAndTimeEpoch(dateKey || todayKey, safeH, safeM);

    if (editingEntry) {
      onUpdateMoodEntry({
        ...editingEntry,
        moodKey: selectedMood,
        note: note.trim() || undefined,
        date: dateKey || todayKey,
        timestamp,
      });
      setEditingEntry(null);
      setNote('');
      setBanner({
        tone: 'success',
        message: isEn ? 'Mood entry updated.' : 'موڈ کا اندراج اپ ڈیٹ ہو گیا۔',
      });
      return;
    }

    onAddMoodEntry({
      id: `mood_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
      date: dateKey || todayKey,
      timestamp,
      moodKey: selectedMood,
      note: note.trim() || undefined,
    });
    setNote('');
    setCalendarSelectedDay(dateKey || todayKey);
    setBanner({
      tone: 'success',
      message: isEn ? 'Mood saved privately on your device.' : 'موڈ آپ کے ڈیوائس میں محفوظ ہو گیا۔',
    });
  };

  const startEdit = (item: MoodEntry) => {
    setEditingEntry(item);
    setSelectedMood(item.moodKey);
    setNote(item.note ?? '');
    setDateKey(item.date);
    setTimeStr(formatEpochTime(item.timestamp));
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const daySelectedEntries = calendarSelectedDay ? entriesByDate[calendarSelectedDay] ?? [] : [];
  const monthLabel = calendarMonth.toLocaleDateString(isEn ? 'en-US' : 'ur-PK', {
    year: 'numeric',
    month: 'long',
  });

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-3 px-1">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onBack}
            aria-label={isEn ? 'Back' : 'واپس'}
            className="min-h-[42px] min-w-[42px] rounded-full liquid-glass-inset liquid-glass-inset-interactive flex items-center justify-center text-[#0E0E12] dark:text-white"
          >
            <ArrowLeft className={`h-4 w-4 ${!isEn ? 'rotate-180' : ''}`} strokeWidth={1.75} />
          </button>
          <div className="space-y-0.5">
            <h1 className="text-xl sm:text-2xl font-bold text-[#0E0E12] dark:text-white">
              <BiText language={language} en="Mood Tracker" ur="موڈ ٹریکر" />
            </h1>
            <p className="text-xs sm:text-sm text-[#525260] dark:text-white/65">
              <BiText
                language={language}
                en="Track your daily emotions, notes, calendar history, and trends."
                ur="اپنے روزانہ جذبات، نوٹس، کیلنڈر ہسٹری اور رجحانات کا ریکارڈ رکھیں۔"
              />
            </p>
          </div>
        </div>
      </div>

      {/* Mandatory Non-Medical Disclaimer */}
      <LiquidGlassCard className="p-4 flex items-start gap-3">
        <Info className="h-4 w-4 humdam-accent-text shrink-0 mt-0.5" strokeWidth={1.75} />
        <p className="text-xs text-[#525260] dark:text-white/75 leading-relaxed">
          <BiText
            language={language}
            en="Personal Reflection Only: Humdam Mood Tracker helps you notice emotional patterns for self-care and does not provide medical, psychological, or clinical diagnosis."
            ur="صرف ذاتی آگاہی کے لیے: ہمدم کا موڈ ٹریکر ذاتی غور و فکر کے لیے ہے اور یہ کوئی طبی یا نفسیاتی تشخیص پیش نہیں کرتا۔"
          />
        </p>
      </LiquidGlassCard>

      {banner && (
        <LiquidGlassStatusBanner
          tone={banner.tone}
          message={banner.message}
          onDismiss={() => setBanner(null)}
        />
      )}

      {/* Check-in Composer Card */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <Smile className="h-5 w-5 humdam-accent-text" strokeWidth={1.75} />
            <h2 className="text-base sm:text-lg font-bold text-[#0E0E12] dark:text-white">
              {editingEntry
                ? isEn
                  ? 'Edit Mood Entry'
                  : 'موڈ اندراج میں ترمیم'
                : isEn
                ? 'How are you feeling?'
                : 'آج آپ کیسا محسوس کر رہے ہیں؟'}
            </h2>
          </div>
          {editingEntry && (
            <button
              type="button"
              onClick={() => {
                setEditingEntry(null);
                setNote('');
                setDateKey(todayKey);
              }}
              className="min-h-[34px] px-3.5 rounded-full liquid-glass-inset liquid-glass-inset-interactive text-xs font-semibold flex items-center gap-1 text-[#0E0E12] dark:text-white whitespace-nowrap"
            >
              <X className="h-4 w-4" strokeWidth={1.75} />
              <span>{isEn ? 'Cancel' : 'منسوخ'}</span>
            </button>
          )}
        </div>

        <form onSubmit={handleSave} className="space-y-4">
          {/* 6 Mood Options */}
          <div className="grid grid-cols-2 sm:grid-cols-3 gap-2.5">
            {PHASE2_MOOD_OPTIONS.map((opt) => {
              const active = selectedMood === opt.key;
              return (
                <button
                  key={opt.key}
                  type="button"
                  onClick={() => setSelectedMood(opt.key)}
                  className={`min-h-[46px] px-3.5 rounded-2xl text-xs sm:text-sm font-semibold flex items-center gap-2.5 transition-all duration-150 ease-out ${
                    active
                      ? 'humdam-accent-btn'
                      : 'liquid-glass-inset liquid-glass-inset-interactive text-[#0E0E12] dark:text-white'
                  }`}
                >
                  <span
                    className="h-2.5 w-2.5 rounded-full shrink-0"
                    style={{ backgroundColor: opt.colorHex }}
                  />
                  <span>{isEn ? opt.labelEn : opt.labelUr}</span>
                </button>
              );
            })}
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <label className="space-y-1 text-xs font-semibold text-[#525260] dark:text-white/75">
              <span>{isEn ? 'Date' : 'تاریخ'}</span>
              <input
                type="date"
                value={dateKey}
                onChange={(e) => setDateKey(e.target.value)}
                dir="ltr"
                className="w-full min-h-[42px] px-3.5 rounded-2xl lg-input text-sm"
              />
            </label>
            <label className="space-y-1 text-xs font-semibold text-[#525260] dark:text-white/75">
              <span>{isEn ? 'Time' : 'وقت'}</span>
              <input
                type="time"
                value={timeStr}
                onChange={(e) => setTimeStr(e.target.value)}
                dir="ltr"
                className="w-full min-h-[42px] px-3.5 rounded-2xl lg-input text-sm"
              />
            </label>
          </div>

          <textarea
            rows={2}
            value={note}
            onChange={(e) => setNote(e.target.value)}
            placeholder={
              isEn
                ? 'Optional personal note about how you feel...'
                : 'اپنی کیفیت کے بارے میں اختیاری ذاتی نوٹ...'
            }
            className="w-full p-3.5 rounded-2xl lg-input text-sm"
          />

          <div className="flex justify-end">
            <button
              type="submit"
              className="min-h-[44px] px-5 rounded-full humdam-accent-btn text-sm font-semibold flex items-center gap-2 whitespace-nowrap"
            >
              <Plus className="h-4 w-4" strokeWidth={1.75} />
              <span>
                {editingEntry
                  ? isEn
                    ? 'Update Mood'
                    : 'اپ ڈیٹ کریں'
                  : isEn
                  ? 'Save Mood Check-In'
                  : 'موڈ محفوظ کریں'}
              </span>
            </button>
          </div>
        </form>
      </LiquidGlassCard>

      {/* Weekly / Monthly Trends & Charts */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2">
            <TrendingUp className="h-5 w-5 humdam-accent-text" strokeWidth={1.75} />
            <h2 className="text-base sm:text-lg font-bold text-[#0E0E12] dark:text-white">
              {isEn ? 'Mood Trends & Charts' : 'موڈ کے رجحانات اور چارٹ'}
            </h2>
          </div>

          <div className="lg-pill-group rounded-full p-1 flex items-center gap-1">
            <button
              type="button"
              onClick={() => setTrendRange('weekly')}
              className={`min-h-[34px] px-3.5 rounded-full text-xs font-semibold whitespace-nowrap transition-all duration-150 ease-out ${
                trendRange === 'weekly'
                  ? 'humdam-accent-btn'
                  : 'text-[#525260] dark:text-white/75 hover:text-[#0E0E12] dark:hover:text-white'
              }`}
            >
              {isEn ? 'Weekly (7d)' : 'ہفتہ وار (7 دن)'}
            </button>
            <button
              type="button"
              onClick={() => setTrendRange('monthly')}
              className={`min-h-[34px] px-3.5 rounded-full text-xs font-semibold whitespace-nowrap transition-all duration-150 ease-out ${
                trendRange === 'monthly'
                  ? 'humdam-accent-btn'
                  : 'text-[#525260] dark:text-white/75 hover:text-[#0E0E12] dark:hover:text-white'
              }`}
            >
              {isEn ? 'Monthly (30d)' : 'ماہانہ (30 دن)'}
            </button>
          </div>
        </div>

        {trendSummary.totalEntries === 0 ? (
          <p className="text-xs sm:text-sm text-[#525260] dark:text-white/65 py-4 text-center">
            {isEn
              ? 'No mood entries recorded in this range yet. Add a check-in above to see real trend charts.'
              : 'اس مدت میں ابھی تک کوئی موڈ درج نہیں کیا گیا۔ چارٹ دیکھنے کے لیے اوپر اندراج کریں۔'}
          </p>
        ) : (
          <div className="space-y-4">
            <div className="grid grid-cols-2 sm:grid-cols-3 gap-3 text-xs">
              <div className="p-3.5 rounded-2xl liquid-glass-inset space-y-0.5">
                <div className="text-[#525260] dark:text-white/65">
                  {isEn ? 'Logged Check-Ins' : 'کل اندراجات'}
                </div>
                <div className="text-lg font-bold text-[#0E0E12] dark:text-white tabular-nums">
                  {trendSummary.totalEntries}
                </div>
              </div>
              <div className="p-3.5 rounded-2xl liquid-glass-inset space-y-0.5">
                <div className="text-[#525260] dark:text-white/65">
                  {isEn ? 'Most Frequent Mood' : 'سب سے زیادہ موڈ'}
                </div>
                <div className="text-base font-bold text-[#0E0E12] dark:text-white">
                  {trendSummary.dominantMood
                    ? isEn
                      ? findMoodMeta(trendSummary.dominantMood).labelEn
                      : findMoodMeta(trendSummary.dominantMood).labelUr
                    : '—'}
                </div>
              </div>
              <div className="col-span-2 sm:col-span-1 p-3.5 rounded-2xl liquid-glass-inset space-y-0.5">
                <div className="text-[#525260] dark:text-white/65">
                  {isEn ? 'Average Balance (1–6)' : 'اوسط موڈ اسکور'}
                </div>
                <div className="text-lg font-bold text-[#0E0E12] dark:text-white tabular-nums">
                  {trendSummary.averageScore !== null ? trendSummary.averageScore.toFixed(1) : '—'}
                </div>
              </div>
            </div>

            {/* Daily Trend Bar Chart */}
            <div className="p-4 rounded-2xl liquid-glass-inset space-y-2">
              <div className="text-xs font-semibold text-[#0E0E12] dark:text-white/85">
                {trendRange === 'weekly'
                  ? isEn
                    ? 'Last 7 Days Emotional Pattern'
                    : 'پچھلے 7 دنوں کا موڈ چارٹ'
                  : isEn
                  ? 'Last 30 Days Emotional Pattern'
                  : 'پچھلے 30 دنوں کا موڈ چارٹ'}
              </div>
              <div className="h-32 flex items-end gap-1 sm:gap-1.5 pt-2" dir="ltr">
                {trendSummary.points.map((pt) => {
                  const heightPct =
                    pt.averageScore !== null
                      ? Math.max(18, Math.round((pt.averageScore / 6) * 100))
                      : 8;
                  const meta = pt.dominantMood ? findMoodMeta(pt.dominantMood) : null;
                  return (
                    <div
                      key={pt.date}
                      title={`${pt.date}: ${
                        meta ? (isEn ? meta.labelEn : meta.labelUr) : 'No log'
                      } (${pt.count})`}
                      className="flex-1 h-full flex flex-col justify-end items-center gap-1"
                    >
                      <div
                        className="w-full rounded-t-sm transition-all duration-200 ease-out"
                        style={{
                          height: `${heightPct}%`,
                          backgroundColor: meta ? meta.colorHex : 'rgba(148,163,184,0.3)',
                        }}
                      />
                      {trendRange === 'weekly' && (
                        <span className="text-[10px] text-[#525260] dark:text-white/60 tabular-nums">
                          {pt.date.slice(8)}
                        </span>
                      )}
                    </div>
                  );
                })}
              </div>
            </div>

            {/* Mood Distribution */}
            <div className="space-y-2 pt-2">
              {PHASE2_MOOD_OPTIONS.map((opt) => {
                const count = trendSummary.distribution[opt.key] ?? 0;
                const pct =
                  trendSummary.totalEntries > 0
                    ? Math.round((count / trendSummary.totalEntries) * 100)
                    : 0;
                return (
                  <div key={opt.key} className="flex items-center gap-3 text-xs">
                    <span className="w-24 font-semibold text-[#0E0E12] dark:text-white/90 shrink-0">
                      {isEn ? opt.labelEn : opt.labelUr}
                    </span>
                    <div className="flex-1 h-2 rounded-full bg-black/10 dark:bg-white/15 overflow-hidden">
                      <div
                        className="h-full rounded-full transition-all duration-200 ease-out"
                        style={{ width: `${pct}%`, backgroundColor: opt.colorHex }}
                      />
                    </div>
                    <span className="w-12 text-end font-semibold tabular-nums text-[#525260] dark:text-white/75">
                      {count} ({pct}%)
                    </span>
                  </div>
                );
              })}
            </div>
          </div>
        )}
      </LiquidGlassCard>

      {/* Interactive Calendar View */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <CalendarDays className="h-5 w-5 humdam-accent-text" strokeWidth={1.75} />
            <h2 className="text-base sm:text-lg font-bold text-[#0E0E12] dark:text-white">
              {isEn ? 'Mood Calendar' : 'موڈ کیلنڈر'}
            </h2>
          </div>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() =>
                setCalendarMonth((m) => new Date(m.getFullYear(), m.getMonth() - 1, 1))
              }
              aria-label="Previous month"
              className="min-h-[36px] min-w-[36px] rounded-full liquid-glass-inset liquid-glass-inset-interactive flex items-center justify-center text-[#0E0E12] dark:text-white"
            >
              <ChevronLeft className="h-4 w-4" strokeWidth={1.75} />
            </button>
            <span className="text-xs sm:text-sm font-bold text-[#0E0E12] dark:text-white min-w-[120px] text-center">
              {monthLabel}
            </span>
            <button
              type="button"
              onClick={() =>
                setCalendarMonth((m) => new Date(m.getFullYear(), m.getMonth() + 1, 1))
              }
              aria-label="Next month"
              className="min-h-[36px] min-w-[36px] rounded-full liquid-glass-inset liquid-glass-inset-interactive flex items-center justify-center text-[#0E0E12] dark:text-white"
            >
              <ChevronRight className="h-4 w-4" strokeWidth={1.75} />
            </button>
          </div>
        </div>

        <div className="grid grid-cols-7 gap-1.5 text-center text-[11px] font-semibold text-[#525260] dark:text-white/60">
          {['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'].map((d) => (
            <div key={d}>{d}</div>
          ))}
        </div>

        <div className="grid grid-cols-7 gap-1.5" dir="ltr">
          {calendarDays.map((dk, idx) => {
            if (!dk) return <div key={`empty-${idx}`} className="min-h-[44px]" />;
            const dayLogs = entriesByDate[dk] ?? [];
            const topMood = dayLogs[0] ? findMoodMeta(dayLogs[0].moodKey) : null;
            const selected = calendarSelectedDay === dk;
            const isToday = dk === todayKey;
            return (
              <button
                key={dk}
                type="button"
                onClick={() => setCalendarSelectedDay(dk)}
                className={`min-h-[44px] rounded-xl flex flex-col items-center justify-center gap-1 transition-all duration-150 ease-out ${
                  selected
                    ? 'humdam-accent-btn'
                    : isToday
                    ? 'liquid-glass-inset border-[rgba(var(--humdam-accent-rgb),0.45)] text-[#0E0E12] dark:text-white'
                    : 'liquid-glass-inset liquid-glass-inset-interactive text-[#0E0E12] dark:text-white'
                }`}
              >
                <span className="text-xs font-semibold tabular-nums">
                  {Number(dk.slice(8))}
                </span>
                <span
                  className="h-2 w-2 rounded-full"
                  style={{
                    backgroundColor: topMood ? topMood.colorHex : 'transparent',
                  }}
                />
              </button>
            );
          })}
        </div>

        {calendarSelectedDay && (
          <div className="p-3.5 rounded-2xl liquid-glass-inset space-y-2">
            <div className="text-xs font-bold text-[#0E0E12] dark:text-white">
              {formatReadableDate(calendarSelectedDay, language)}
            </div>
            {daySelectedEntries.length === 0 ? (
              <p className="text-xs text-[#525260] dark:text-white/65">
                {isEn
                  ? 'No mood logged on this date.'
                  : 'اس تاریخ کو کوئی موڈ درج نہیں ہوا۔'}
              </p>
            ) : (
              <div className="space-y-1.5">
                {daySelectedEntries.map((item) => {
                  const meta = findMoodMeta(item.moodKey);
                  return (
                    <div
                      key={item.id}
                      className="text-xs flex items-center justify-between gap-2 text-[#0E0E12] dark:text-white/90"
                    >
                      <div className="flex items-center gap-2 min-w-0">
                        <span
                          className="h-2.5 w-2.5 rounded-full shrink-0"
                          style={{ backgroundColor: meta.colorHex }}
                        />
                        <span className="font-semibold">{isEn ? meta.labelEn : meta.labelUr}</span>
                        {item.note && (
                          <span className="text-[#525260] dark:text-white/65 truncate">
                            · {item.note}
                          </span>
                        )}
                      </div>
                      <span className="tabular-nums text-[#525260] dark:text-white/65 shrink-0">
                        {formatEpochTime(item.timestamp)}
                      </span>
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        )}
      </LiquidGlassCard>

      {/* Mood History List */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <h2 className="text-base sm:text-lg font-bold text-[#0E0E12] dark:text-white">
          {isEn ? `Mood History (${sortedEntries.length})` : `موڈ ہسٹری (${sortedEntries.length})`}
        </h2>

        {sortedEntries.length === 0 ? (
          <p className="text-xs sm:text-sm text-[#525260] dark:text-white/65 py-4 text-center">
            {isEn
              ? 'Your mood history is empty. Log how you feel whenever you like.'
              : 'موڈ ہسٹری ابھی خالی ہے۔ جب چاہیں اپنا احساس درج کریں۔'}
          </p>
        ) : (
          <div className="divide-y divide-black/10 dark:divide-white/12">
            {sortedEntries.map((entry) => {
              const meta = findMoodMeta(entry.moodKey);
              return (
                <div
                  key={entry.id}
                  className="py-3.5 first:pt-1 last:pb-1 flex items-start justify-between gap-3"
                >
                  <div className="space-y-1 min-w-0">
                    <div className="flex flex-wrap items-center gap-2">
                      <span
                        className="h-2.5 w-2.5 rounded-full shrink-0"
                        style={{ backgroundColor: meta.colorHex }}
                      />
                      <span className="text-sm font-bold text-[#0E0E12] dark:text-white">
                        {isEn ? meta.labelEn : meta.labelUr}
                      </span>
                      <span className="text-xs text-[#525260] dark:text-white/60 tabular-nums">
                        {formatReadableDate(entry.date, language)} · {formatEpochTime(entry.timestamp)}
                      </span>
                    </div>
                    {entry.note && (
                      <p className="text-xs sm:text-sm text-[#525260] dark:text-white/75 leading-relaxed">
                        {entry.note}
                      </p>
                    )}
                  </div>

                  {confirmDeleteId === entry.id ? (
                    <div className="flex items-center gap-1.5 shrink-0">
                      <button
                        type="button"
                        onClick={() => {
                          onDeleteMoodEntry(entry.id);
                          setConfirmDeleteId(null);
                        }}
                        className="min-h-[34px] px-3.5 rounded-full bg-rose-600 text-white text-xs font-semibold whitespace-nowrap"
                      >
                        {isEn ? 'Delete' : 'حذف'}
                      </button>
                      <button
                        type="button"
                        onClick={() => setConfirmDeleteId(null)}
                        className="min-h-[34px] px-3 rounded-full liquid-glass-inset liquid-glass-inset-interactive text-xs font-semibold text-[#0E0E12] dark:text-white whitespace-nowrap"
                      >
                        {isEn ? 'Cancel' : 'منسوخ'}
                      </button>
                    </div>
                  ) : (
                    <div className="flex items-center gap-1 shrink-0">
                      <button
                        type="button"
                        onClick={() => startEdit(entry)}
                        aria-label="Edit mood"
                        className="min-h-[36px] min-w-[36px] rounded-full text-[#525260] dark:text-white/70 hover:text-[#0E0E12] dark:hover:text-white hover:bg-black/5 dark:hover:bg-white/10 flex items-center justify-center transition-colors duration-150 ease-out"
                      >
                        <Pencil className="h-4 w-4" strokeWidth={1.75} />
                      </button>
                      <button
                        type="button"
                        onClick={() => setConfirmDeleteId(entry.id)}
                        aria-label="Delete mood"
                        className="min-h-[36px] min-w-[36px] rounded-full text-[#525260] dark:text-white/70 hover:text-rose-600 hover:bg-rose-500/12 flex items-center justify-center transition-colors duration-150 ease-out"
                      >
                        <Trash2 className="h-4 w-4" strokeWidth={1.75} />
                      </button>
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        )}
      </LiquidGlassCard>
    </div>
  );
};
