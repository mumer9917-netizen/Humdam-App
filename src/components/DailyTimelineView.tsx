import React, { useMemo, useState } from 'react';
import {
  Activity,
  ArrowLeft,
  BookOpen,
  Calendar,
  ChevronLeft,
  ChevronRight,
  MessageSquareHeart,
  Mic,
  Pencil,
  Plus,
  Smile,
  Star,
  Trash2,
  X,
} from 'lucide-react';
import type {
  ConversationHistoryEntry,
  ExerciseItem,
  ExerciseLogItem,
  JournalEntry,
  LanguageMode,
  MoodEntry,
  TimelineEvent,
} from '../types/humdam';
import { formatReadableDate, getTodayKey } from '../utils/offlineStorage';
import {
  addDaysToDateKey,
  buildDailyTimeline,
  combineDateAndTimeEpoch,
  formatEpochTime,
  type UnifiedTimelineItemType,
} from '../utils/phase2Analytics';
import { BiText, LiquidGlassCard, LiquidGlassStatusBanner } from './LiquidGlass';

interface DailyTimelineViewProps {
  language: LanguageMode;
  moodEntries: MoodEntry[];
  diaryEntries: JournalEntry[];
  exerciseLogs: ExerciseLogItem[];
  exercises: ExerciseItem[];
  conversations: ConversationHistoryEntry[];
  customEvents: TimelineEvent[];
  onAddEvent: (event: TimelineEvent) => void;
  onUpdateEvent: (event: TimelineEvent) => void;
  onDeleteEvent: (id: string) => void;
  onBack: () => void;
}

type TimelineFilter = 'all' | 'mood' | 'diary' | 'exercise' | 'events';

export const DailyTimelineView: React.FC<DailyTimelineViewProps> = ({
  language,
  moodEntries,
  diaryEntries,
  exerciseLogs,
  exercises,
  conversations,
  customEvents,
  onAddEvent,
  onUpdateEvent,
  onDeleteEvent,
  onBack,
}) => {
  const isEn = language === 'en';
  const todayKey = getTodayKey();
  const [selectedDate, setSelectedDate] = useState(todayKey);
  const [filter, setFilter] = useState<TimelineFilter>('all');
  const [showForm, setShowForm] = useState(false);
  const [editingEvent, setEditingEvent] = useState<TimelineEvent | null>(null);
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [category, setCategory] = useState<'custom' | 'important'>('custom');
  const [timeStr, setTimeStr] = useState('12:00');
  const [confirmDeleteId, setConfirmDeleteId] = useState<string | null>(null);
  const [banner, setBanner] = useState<string | null>(null);

  const mergedItems = useMemo(
    () =>
      buildDailyTimeline({
        dateKey: selectedDate,
        moodEntries,
        diaryEntries,
        exerciseLogs,
        exercises,
        conversations,
        customEvents,
      }),
    [selectedDate, moodEntries, diaryEntries, exerciseLogs, exercises, conversations, customEvents]
  );

  const visibleItems = useMemo(() => {
    return mergedItems.filter((item) => {
      switch (filter) {
        case 'mood':
          return item.type === 'mood' || item.type === 'checkin';
        case 'diary':
          return item.type === 'diary' || item.type === 'voice';
        case 'exercise':
          return item.type === 'exercise';
        case 'events':
          return item.type === 'important_event' || item.type === 'custom_event';
        default:
          return true;
      }
    });
  }, [mergedItems, filter]);

  const handleSaveEvent = (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim()) return;
    const [hh, mm] = timeStr.split(':').map((n) => Number(n));
    const safeH = Number.isFinite(hh) ? Math.max(0, Math.min(23, hh)) : 12;
    const safeM = Number.isFinite(mm) ? Math.max(0, Math.min(59, mm)) : 0;
    const ts = combineDateAndTimeEpoch(selectedDate, safeH, safeM);

    if (editingEvent) {
      onUpdateEvent({
        ...editingEvent,
        title: title.trim(),
        description: description.trim() || undefined,
        category,
        date: selectedDate,
        timestamp: ts,
      });
      setBanner(isEn ? 'Timeline event updated.' : 'ٹائم لائن سرگرمی اپ ڈیٹ ہو گئی۔');
    } else {
      onAddEvent({
        id: `evt_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
        date: selectedDate,
        timestamp: ts,
        title: title.trim(),
        description: description.trim() || undefined,
        category,
      });
      setBanner(isEn ? 'Event added to timeline.' : 'ٹائم لائن میں سرگرمی شامل ہو گئی۔');
    }

    setEditingEvent(null);
    setTitle('');
    setDescription('');
    setCategory('custom');
    setShowForm(false);
  };

  const renderIcon = (type: UnifiedTimelineItemType) => {
    switch (type) {
      case 'mood':
        return <Smile className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />;
      case 'diary':
        return <BookOpen className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />;
      case 'voice':
        return <Mic className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />;
      case 'exercise':
        return <Activity className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />;
      case 'checkin':
        return <MessageSquareHeart className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />;
      case 'important_event':
        return <Star className="h-4 w-4 text-amber-600 dark:text-amber-400" strokeWidth={1.75} />;
      default:
        return <Calendar className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />;
    }
  };

  const typeLabel = (type: UnifiedTimelineItemType) => {
    switch (type) {
      case 'mood':
        return isEn ? 'Mood' : 'موڈ';
      case 'diary':
        return isEn ? 'Diary' : 'ڈائری';
      case 'voice':
        return isEn ? 'Voice Diary' : 'صوتی ڈائری';
      case 'exercise':
        return isEn ? 'Exercise' : 'ورزش';
      case 'checkin':
        return isEn ? 'Check-In' : 'حال احوال';
      case 'important_event':
        return isEn ? 'Important' : 'اہم واقعہ';
      default:
        return isEn ? 'Custom Event' : 'ذاتی سرگرمی';
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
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
              <BiText language={language} en="Daily Timeline" ur="روزانہ ٹائم لائن" />
            </h1>
            <p className="text-xs sm:text-sm text-slate-500 dark:text-slate-400">
              <BiText
                language={language}
                en="Chronological view merging moods, diary, exercises, and personal milestones."
                ur="موڈ، ڈائری، مشقیں اور اہم واقعات ایک ہی ٹائم لائن میں وقت کی ترتیب سے۔"
              />
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={() => {
            setEditingEvent(null);
            setTitle('');
            setDescription('');
            const now = new Date();
            setTimeStr(
              `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
            );
            setShowForm((v) => !v);
          }}
          className="min-h-[42px] px-4 rounded-lg humdam-accent-btn text-xs sm:text-sm font-semibold flex items-center gap-1.5"
        >
          {showForm ? <X className="h-4 w-4" strokeWidth={1.75} /> : <Plus className="h-4 w-4" strokeWidth={1.75} />}
          <span>
            {showForm
              ? isEn
                ? 'Close'
                : 'بند کریں'
              : isEn
              ? 'Add Event'
              : 'نیا واقعہ شامل کریں'}
          </span>
        </button>
      </div>

      {banner && (
        <LiquidGlassStatusBanner
          tone="success"
          message={banner}
          onDismiss={() => setBanner(null)}
        />
      )}

      {/* Date Navigation Card */}
      <LiquidGlassCard className="p-4 space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <button
            type="button"
            onClick={() => setSelectedDate((d) => addDaysToDateKey(d, -1))}
            aria-label="Previous day"
            className="min-h-[38px] px-3 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold flex items-center gap-1 text-slate-800 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
          >
            <ChevronLeft className="h-4 w-4" strokeWidth={1.75} />
            <span>{isEn ? 'Prev Day' : 'پچھلا دن'}</span>
          </button>

          <div className="flex items-center gap-2">
            <input
              type="date"
              value={selectedDate}
              onChange={(e) => e.target.value && setSelectedDate(e.target.value)}
              dir="ltr"
              className="min-h-[38px] px-3 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-xs sm:text-sm font-bold text-slate-900 dark:text-slate-100"
            />
            {selectedDate !== todayKey && (
              <button
                type="button"
                onClick={() => setSelectedDate(todayKey)}
                className="min-h-[38px] px-3 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold humdam-accent-text"
              >
                {isEn ? 'Today' : 'آج'}
              </button>
            )}
          </div>

          <button
            type="button"
            onClick={() => setSelectedDate((d) => addDaysToDateKey(d, 1))}
            aria-label="Next day"
            className="min-h-[38px] px-3 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold flex items-center gap-1 text-slate-800 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
          >
            <span>{isEn ? 'Next Day' : 'اگلا دن'}</span>
            <ChevronRight className="h-4 w-4" strokeWidth={1.75} />
          </button>
        </div>

        {/* Category Filters */}
        <div className="flex items-center gap-1.5 overflow-x-auto pb-0.5">
          {(
            [
              { id: 'all', en: `All (${mergedItems.length})`, ur: `سب (${mergedItems.length})` },
              { id: 'mood', en: 'Mood & Check-In', ur: 'موڈ اور حال' },
              { id: 'diary', en: 'Diary & Voice', ur: 'ڈائری و آواز' },
              { id: 'exercise', en: 'Exercises', ur: 'ورزش' },
              { id: 'events', en: 'Custom Events', ur: 'اہم واقعات' },
            ] as const
          ).map((f) => (
            <button
              key={f.id}
              type="button"
              onClick={() => setFilter(f.id)}
              className={`min-h-[34px] px-3 rounded-lg text-xs font-semibold whitespace-nowrap transition-colors duration-150 ease-out ${
                filter === f.id
                  ? 'humdam-accent-btn'
                  : 'bg-[#F8FAFC] dark:bg-[#21252F] text-slate-700 dark:text-slate-300 hover:bg-[#F1F5F9] dark:hover:bg-[#262B37]'
              }`}
            >
              {isEn ? f.en : f.ur}
            </button>
          ))}
        </div>
      </LiquidGlassCard>

      {/* Add / Edit Custom or Important Event Form */}
      {showForm && (
        <LiquidGlassCard className="p-5 sm:p-6 space-y-4">
          <h2 className="text-base font-bold text-slate-900 dark:text-slate-50">
            {editingEvent
              ? isEn
                ? 'Edit Timeline Event'
                : 'واقعہ میں ترمیم کریں'
              : isEn
              ? `Add Event for ${formatReadableDate(selectedDate, language)}`
              : `${formatReadableDate(selectedDate, language)} کا نیا واقعہ`}
          </h2>
          <form onSubmit={handleSaveEvent} className="space-y-3.5">
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
              <div className="sm:col-span-2">
                <input
                  type="text"
                  required
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder={isEn ? 'Event title...' : 'واقعہ یا سرگرمی کا عنوان...'}
                  className="w-full min-h-[42px] px-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm text-slate-900 dark:text-slate-100"
                />
              </div>
              <input
                type="time"
                value={timeStr}
                onChange={(e) => setTimeStr(e.target.value)}
                dir="ltr"
                className="w-full min-h-[42px] px-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm text-slate-900 dark:text-slate-100"
              />
            </div>

            <textarea
              rows={2}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder={
                isEn ? 'Optional details or milestone note...' : 'اختیاری تفصیل یا نوٹ...'
              }
              className="w-full p-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm text-slate-900 dark:text-slate-100"
            />

            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => setCategory('custom')}
                  className={`min-h-[38px] px-3.5 rounded-lg text-xs font-semibold transition-colors duration-150 ease-out ${
                    category === 'custom'
                      ? 'humdam-accent-btn'
                      : 'bg-[#F1F5F9] dark:bg-[#21252F] text-slate-700 dark:text-slate-300'
                  }`}
                >
                  {isEn ? 'Personal Event' : 'ذاتی سرگرمی'}
                </button>
                <button
                  type="button"
                  onClick={() => setCategory('important')}
                  className={`min-h-[38px] px-3.5 rounded-lg text-xs font-semibold flex items-center gap-1.5 transition-colors duration-150 ease-out ${
                    category === 'important'
                      ? 'humdam-accent-btn'
                      : 'bg-[#F1F5F9] dark:bg-[#21252F] text-slate-700 dark:text-slate-300'
                  }`}
                >
                  <Star className="h-4 w-4" strokeWidth={1.75} />
                  <span>{isEn ? 'Important Milestone' : 'اہم سنگِ میل'}</span>
                </button>
              </div>

              <button
                type="submit"
                className="min-h-[42px] px-5 rounded-lg humdam-accent-btn text-xs sm:text-sm font-semibold"
              >
                {editingEvent
                  ? isEn
                    ? 'Update Event'
                    : 'اپ ڈیٹ کریں'
                  : isEn
                  ? 'Save Event'
                  : 'محفوظ کریں'}
              </button>
            </div>
          </form>
        </LiquidGlassCard>
      )}

      {/* Chronological Timeline List (Single Card with 1px dividers) */}
      {visibleItems.length === 0 ? (
        <LiquidGlassCard className="p-8 text-center space-y-2">
          <p className="text-sm font-semibold text-slate-800 dark:text-slate-200">
            {isEn
              ? `No activities recorded for ${formatReadableDate(selectedDate, 'en')}`
              : `${formatReadableDate(selectedDate, 'ur')} کے لیے کوئی سرگرمی درج نہیں`}
          </p>
          <p className="text-xs text-slate-500 dark:text-slate-400">
            {isEn
              ? 'Moods, diary entries, completed exercises, and custom events appear here automatically in chronological order.'
              : 'موڈ، ڈائری، مکمل شدہ ورزشیں اور ذاتی واقعات خودکار طور پر یہاں وقت کی ترتیب سے نظر آئیں گے۔'}
          </p>
        </LiquidGlassCard>
      ) : (
        <LiquidGlassCard className="p-5 sm:p-6">
          <div className="divide-y divide-[#E5E7EB] dark:divide-[#262A34]">
            {visibleItems.map((item) => {
              const matchedCustom = item.isEditable
                ? customEvents.find((e) => e.id === item.sourceId)
                : undefined;
              return (
                <div key={item.id} className="py-3.5 first:pt-1 last:pb-1 flex items-start justify-between gap-3">
                  <div className="flex items-start gap-3 min-w-0">
                    <div className="min-h-[36px] min-w-[36px] rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] flex items-center justify-center shrink-0 mt-0.5">
                      {renderIcon(item.type)}
                    </div>
                    <div className="space-y-1 min-w-0">
                      <div className="flex flex-wrap items-center gap-2">
                        <span
                          dir="ltr"
                          className="text-xs font-bold tabular-nums humdam-accent-text"
                        >
                          {formatEpochTime(item.timestamp)}
                        </span>
                        <span className="px-2 py-0.5 rounded bg-[#F1F5F9] dark:bg-[#21252F] text-[11px] font-semibold text-slate-700 dark:text-slate-300">
                          {typeLabel(item.type)}
                        </span>
                      </div>
                      <h3 className="text-sm sm:text-base font-bold text-slate-900 dark:text-slate-100">
                        {isEn ? item.titleEn : item.titleUr}
                      </h3>
                      <p className="text-xs sm:text-sm text-slate-600 dark:text-slate-300 leading-relaxed">
                        {isEn ? item.subtitleEn : item.subtitleUr}
                      </p>
                    </div>
                  </div>

                  {matchedCustom && (
                    confirmDeleteId === matchedCustom.id ? (
                      <div className="flex items-center gap-1.5 shrink-0">
                        <button
                          type="button"
                          onClick={() => {
                            onDeleteEvent(matchedCustom.id);
                            setConfirmDeleteId(null);
                          }}
                          className="min-h-[34px] px-3 rounded-lg bg-rose-600 text-white text-xs font-semibold"
                        >
                          {isEn ? 'Delete' : 'حذف'}
                        </button>
                        <button
                          type="button"
                          onClick={() => setConfirmDeleteId(null)}
                          className="min-h-[34px] px-2.5 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold"
                        >
                          {isEn ? 'Cancel' : 'منسوخ'}
                        </button>
                      </div>
                    ) : (
                      <div className="flex items-center gap-1 shrink-0">
                        <button
                          type="button"
                          onClick={() => {
                            setEditingEvent(matchedCustom);
                            setTitle(matchedCustom.title);
                            setDescription(matchedCustom.description ?? '');
                            setCategory(matchedCustom.category);
                            setTimeStr(formatEpochTime(matchedCustom.timestamp));
                            setShowForm(true);
                            window.scrollTo({ top: 0, behavior: 'smooth' });
                          }}
                          aria-label="Edit event"
                          className="min-h-[36px] min-w-[36px] rounded-lg text-slate-500 hover:text-slate-900 dark:hover:text-slate-100 hover:bg-[#F1F5F9] dark:hover:bg-[#21252F] flex items-center justify-center transition-colors duration-150 ease-out"
                        >
                          <Pencil className="h-4 w-4" strokeWidth={1.75} />
                        </button>
                        <button
                          type="button"
                          onClick={() => setConfirmDeleteId(matchedCustom.id)}
                          aria-label="Delete event"
                          className="min-h-[36px] min-w-[36px] rounded-lg text-slate-500 hover:text-rose-600 hover:bg-rose-50 dark:hover:bg-rose-950/35 flex items-center justify-center transition-colors duration-150 ease-out"
                        >
                          <Trash2 className="h-4 w-4" strokeWidth={1.75} />
                        </button>
                      </div>
                    )
                  )}
                </div>
              );
            })}
          </div>
        </LiquidGlassCard>
      )}
    </div>
  );
};
