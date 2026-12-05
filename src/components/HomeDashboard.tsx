import React, { useEffect, useMemo, useState } from 'react';
import {
  Activity,
  BarChart3,
  BookMarked,
  BookOpen,
  CalendarClock,
  Check,
  Droplets,
  Heart,
  History,
  Mail,
  MessageSquareHeart,
  Mic,
  Minus,
  PhoneCall,
  Plus,
  RefreshCw,
  Send,
  Smile,
  Timer,
  Utensils,
  Vibrate,
  Volume2,
} from 'lucide-react';
import {
  DISABILITY_CATEGORIES,
  MOOD_OPTIONS,
  QUICK_EXPRESSION_CARDS,
} from '../data/contentCatalog';
import type {
  CheckInReplyCategoryId,
  ConversationHistoryEntry,
  DailyCheckIn,
  DailyHabitLog,
  ExerciseItem,
  FutureLetter,
  LanguageMode,
  MicroWinItem,
  MoodId,
  MotivationalQuote,
  Quote365Item,
  TimeOfDaySlot,
  UserPreferences,
} from '../types/humdam';
import {
  formatDeviceClock,
  getDayOfYear,
  getDeviceTimeSlot,
  getTimeGreeting,
  speakText,
  vibratePulse,
} from '../utils/deviceTimeAndAccess';
import {
  CHECK_IN_REPLY_CATEGORIES,
  CONVERSATION_STYLES,
  formatPromptForPeriod,
  getFollowUpForMessageId,
} from '../utils/smartConversationEngine';
import { daysUntilUnlock } from '../utils/offlineStorage';
import { BiText, ExerciseVectorIcon, LiquidGlassCard } from './LiquidGlass';
import { SavedQuotesDrawer } from './SavedQuotesDrawer';

function formatTimeSlotLabel(slot: string, lang: LanguageMode): string {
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

interface HomeDashboardProps {
  preferences: UserPreferences;
  quotes: MotivationalQuote[];
  quotes365: Quote365Item[];
  exercises: ExerciseItem[];
  favoriteQuoteIds: number[];
  readQuoteIds: number[];
  todayHabit: DailyHabitLog;
  completedExerciseIdsToday: number[];
  todayMicroWins: MicroWinItem[];
  todayCheckIn?: DailyCheckIn;
  journalCount: number;
  futureLetters: FutureLetter[];
  conversationHistory: ConversationHistoryEntry[];
  onToggleFavorite: (quoteId: number) => void;
  onMarkRead: (quoteId: number) => void;
  onAdjustWater: (delta: number) => void;
  onToggleMeal: (meal: 'breakfast' | 'lunch' | 'dinner') => void;
  onLogPostureRefresh: () => void;
  onSetEnergyLevel: (level: 'gentle' | 'steady' | 'resting') => void;
  onLogQuickExpression: (card: { id: string; labelEn: string; labelUr: string }) => void;
  onToggleMicroWin: (id: string) => void;
  onSelectMood: (mood: MoodId) => void;
  onRecordCheckIn: (
    period: TimeOfDaySlot,
    category: CheckInReplyCategoryId,
    userNote: string
  ) => void;
  onPromptShown: (promptId: string) => void;
  onOpenConversationHistory: () => void;
  onStartRecommendedExercise: (exerciseId: number) => void;
  onNavigateTab: (tab: 'home' | 'exercises' | 'journal' | 'capsules' | 'settings') => void;
  onOpenVoiceRecorder: () => void;
  moodEntriesCount: number;
  voiceNotesCount: number;
  timelineEventsCount: number;
  trustedContactsCount: number;
  onOpenMoodTracker: () => void;
  onOpenDailyTimeline: () => void;
  onOpenSmartVoiceDiary: () => void;
  onOpenWeeklyReport: () => void;
  onOpenTrustedContacts: () => void;
}

export const HomeDashboard: React.FC<HomeDashboardProps> = ({
  preferences,
  quotes,
  quotes365,
  exercises,
  favoriteQuoteIds,
  readQuoteIds,
  todayHabit,
  completedExerciseIdsToday,
  todayMicroWins,
  todayCheckIn,
  journalCount,
  futureLetters,
  conversationHistory,
  onToggleFavorite,
  onMarkRead,
  onAdjustWater,
  onToggleMeal,
  onLogPostureRefresh,
  onSetEnergyLevel,
  onLogQuickExpression,
  onToggleMicroWin,
  onSelectMood,
  onRecordCheckIn,
  onPromptShown,
  onOpenConversationHistory,
  onStartRecommendedExercise,
  onNavigateTab,
  onOpenVoiceRecorder,
  moodEntriesCount,
  voiceNotesCount,
  timelineEventsCount,
  trustedContactsCount,
  onOpenMoodTracker,
  onOpenDailyTimeline,
  onOpenSmartVoiceDiary,
  onOpenWeeklyReport,
  onOpenTrustedContacts,
}) => {
  const { language, preferredName, selectedDisabilities } = preferences;
  const primaryId = selectedDisabilities[0] ?? 'wheelchair';
  const isVisual = selectedDisabilities.includes('visual');
  const isWheelchair = selectedDisabilities.includes('wheelchair');
  const isHearingSpeech = selectedDisabilities.includes('hearing_speech');
  const isPhysical = selectedDisabilities.includes('physical');

  const [now, setNow] = useState(() => new Date());
  const [activeProgressTab, setActiveProgressTab] = useState<
    'water' | 'meals' | 'exercises' | 'reflection'
  >('water');
  const [showSavedQuotesSheet, setShowSavedQuotesSheet] = useState(false);
  const [screenFlashCue, setScreenFlashCue] = useState(false);
  const [postureSecondsLeft, setPostureSecondsLeft] = useState(1800);
  const [postureTimerActive, setPostureTimerActive] = useState(false);
  const [pendingNoteCategory, setPendingNoteCategory] = useState<CheckInReplyCategoryId | null>(
    null
  );
  const [checkInNoteDraft, setCheckInNoteDraft] = useState('');

  useEffect(() => {
    const id = window.setInterval(() => setNow(new Date()), 60000);
    return () => window.clearInterval(id);
  }, []);

  useEffect(() => {
    if (!postureTimerActive) return;
    if (postureSecondsLeft <= 0) {
      setPostureTimerActive(false);
      setPostureSecondsLeft(1800);
      vibratePulse(true);
      return;
    }
    const t = window.setTimeout(() => setPostureSecondsLeft((s) => s - 1), 1000);
    return () => window.clearTimeout(t);
  }, [postureTimerActive, postureSecondsLeft]);

  const triggerVisualHapticFeedback = () => {
    if (isHearingSpeech) {
      vibratePulse(false);
      setScreenFlashCue(true);
      window.setTimeout(() => setScreenFlashCue(false), 240);
    }
  };

  const timeSlot = getDeviceTimeSlot(now);
  const greeting = getTimeGreeting(preferredName, timeSlot.slot);
  const clockText = formatDeviceClock(now);
  const dayOfYear = getDayOfYear(now);

  const displayedPrompt = useMemo(
    () => formatPromptForPeriod(timeSlot.slot, preferredName, preferences.recentPromptIds),
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [timeSlot.slot, todayHabit.date, preferredName]
  );

  useEffect(() => {
    onPromptShown(displayedPrompt.id);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [displayedPrompt.id]);

  const latestTodayCheckIn = useMemo(
    () => conversationHistory.find((entry) => entry.date === todayHabit.date),
    [conversationHistory, todayHabit.date]
  );

  const activeStyleMeta = useMemo(
    () =>
      CONVERSATION_STYLES.find((s) => s.id === preferences.conversationStyle) ??
      CONVERSATION_STYLES[0],
    [preferences.conversationStyle]
  );

  const primaryDisability =
    DISABILITY_CATEGORIES.find((d) => d.id === primaryId) ?? DISABILITY_CATEGORIES[3];

  const prioritizedQuotes = useMemo(() => {
    const timeMatched = quotes.filter((q) => q.category === timeSlot.recommendedCategory);
    return timeMatched.length > 0 ? timeMatched : quotes;
  }, [quotes, timeSlot.recommendedCategory]);

  const dailyMapped = useMemo(
    () => quotes365.find((d) => d.day_of_year === dayOfYear),
    [quotes365, dayOfYear]
  );

  const [quoteOffset, setQuoteOffset] = useState(0);
  const currentQuote = useMemo(() => {
    if (quoteOffset === 0 && dailyMapped) {
      const exact = prioritizedQuotes.find((q) => q.id === dailyMapped.quote_id);
      if (exact) return exact;
    }
    return prioritizedQuotes[(dayOfYear + quoteOffset) % prioritizedQuotes.length] ?? quotes[0];
  }, [quoteOffset, dailyMapped, prioritizedQuotes, dayOfYear, quotes]);

  const categoryExercises = useMemo(() => {
    const list = exercises.filter((ex) => selectedDisabilities.includes(ex.disability_type));
    const fallback = exercises.filter((ex) => ex.disability_type === primaryId);
    const source = list.length > 0 ? list : fallback;
    return [...source].sort((a, b) => {
      const aMatch = a.time_of_day === timeSlot.slot ? 0 : 1;
      const bMatch = b.time_of_day === timeSlot.slot ? 0 : 1;
      return aMatch - bMatch;
    });
  }, [exercises, selectedDisabilities, primaryId, timeSlot.slot]);

  const mealsDoneCount =
    Number(todayHabit.mealsDone.breakfast) +
    Number(todayHabit.mealsDone.lunch) +
    Number(todayHabit.mealsDone.dinner);
  const waterPercent = Math.min(
    100,
    Math.round((todayHabit.waterGlasses / Math.max(1, todayHabit.waterGoal)) * 100)
  );
  const mealsPercent = Math.round((mealsDoneCount / 3) * 100);
  const exercisesPercent = Math.min(
    100,
    Math.round((completedExerciseIdsToday.length / Math.max(1, categoryExercises.length)) * 100)
  );
  const completedWinsCount = todayMicroWins.filter((w) => w.completed).length;

  const readyLettersCount = futureLetters.filter(
    (l) => !l.openedAt && daysUntilUnlock(l.unlockDate) <= 0
  ).length;
  const activeMoodMeta = MOOD_OPTIONS.find((m) => m.id === todayCheckIn?.mood);
  const isFav = favoriteQuoteIds.includes(currentQuote.id);
  const isRead = readQuoteIds.includes(currentQuote.id);
  const latestFollowUp = latestTodayCheckIn
    ? getFollowUpForMessageId(latestTodayCheckIn.messageId)
    : null;

  return (
    <div
      className={`space-y-6 transition-all duration-200 ease-out ${
        screenFlashCue ? 'ring-2 ring-[#1E293B] dark:ring-slate-300 rounded-2xl' : ''
      }`}
    >
      {/* Greeting & Active Profile Strip */}
      <div className="flex flex-wrap items-end justify-between gap-3 px-1">
        <div className="space-y-1">
          <h1
            className={`${
              isVisual ? 'text-2xl sm:text-3xl' : 'text-xl sm:text-2xl'
            } font-bold text-slate-900 dark:text-slate-50 text-balance`}
          >
            <BiText language={language} ur={greeting.ur} en={greeting.en} />
          </h1>
          <div className="text-xs sm:text-sm text-slate-600 dark:text-slate-400 flex flex-wrap items-center gap-2">
            <span>{language === 'en' ? timeSlot.titleEn : timeSlot.titleUr}</span>
            <span aria-hidden="true">·</span>
            <span className="tabular-nums" dir="ltr">
              {clockText}
            </span>
            <span aria-hidden="true">·</span>
            <span className="font-semibold text-[#1E293B] dark:text-slate-200">
              {language === 'en' ? primaryDisability.titleEn : primaryDisability.titleUr}
            </span>
          </div>
        </div>
      </div>

      {/* 1. SMART COMPANION CHECK-IN CARD */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2.5">
            <MessageSquareHeart className="h-5 w-5 humdam-accent-text shrink-0" strokeWidth={1.75} />
            <div className="space-y-0.5">
              <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-slate-50">
                {language === 'en' ? displayedPrompt.titleEn : displayedPrompt.titleUr}
              </h2>
              <p className="text-xs font-medium text-slate-500 dark:text-slate-400">
                {language === 'en'
                  ? `${formatTimeSlotLabel(timeSlot.slot, 'en')} · ${activeStyleMeta.titleEn} Style`
                  : `${formatTimeSlotLabel(timeSlot.slot, 'ur')} · ${activeStyleMeta.titleUr} انداز`}
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={onOpenConversationHistory}
            className="min-h-[38px] px-3 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold text-slate-800 dark:text-slate-200 flex items-center gap-1.5 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
          >
            <History className="h-4 w-4" strokeWidth={1.75} />
            <span>
              {language === 'en'
                ? `History (${conversationHistory.length})`
                : `ہسٹری (${conversationHistory.length})`}
            </span>
          </button>
        </div>

        <p className="text-sm sm:text-base font-medium text-slate-800 dark:text-slate-100 leading-relaxed">
          <BiText
            language={language}
            en={displayedPrompt.promptEn}
            ur={displayedPrompt.promptUr}
          />
        </p>

        <div className="flex flex-wrap gap-2">
          {CHECK_IN_REPLY_CATEGORIES.map((category) => {
            const selected =
              pendingNoteCategory === category.id ||
              (pendingNoteCategory === null &&
                latestTodayCheckIn?.replyCategory === category.id);
            return (
              <button
                key={category.id}
                type="button"
                onClick={() => {
                  if (category.allowsOptionalNote) {
                    setPendingNoteCategory(category.id);
                  } else {
                    setPendingNoteCategory(null);
                    setCheckInNoteDraft('');
                    onRecordCheckIn(timeSlot.slot, category.id, '');
                    triggerVisualHapticFeedback();
                  }
                }}
                className={`min-h-[40px] px-3.5 rounded-lg text-xs sm:text-sm font-semibold flex items-center gap-1.5 transition-colors duration-150 ease-out ${
                  selected
                    ? 'bg-[#1E293B] text-white dark:border dark:border-slate-700'
                    : 'bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700'
                }`}
              >
                {selected && <Check className="h-4 w-4 shrink-0" strokeWidth={1.75} />}
                <span>{language === 'en' ? category.labelEn : category.labelUr}</span>
              </button>
            );
          })}
        </div>

        {pendingNoteCategory && (
          <div className="pt-4 border-t border-[#E5E7EB] dark:border-[#262A34] space-y-3">
            {(() => {
              const catMeta = CHECK_IN_REPLY_CATEGORIES.find(
                (c) => c.id === pendingNoteCategory
              );
              return (
                <>
                  <p className="text-xs sm:text-sm font-semibold text-slate-800 dark:text-slate-200">
                    {language === 'en'
                      ? `${catMeta?.labelEn ?? ''} — Add a short private note (optional)`
                      : `${catMeta?.labelUr ?? ''} — اگر چاہیں تو مختصر بات لکھیں (اختیاری)`}
                  </p>
                  <textarea
                    rows={2}
                    value={checkInNoteDraft}
                    onChange={(e) => setCheckInNoteDraft(e.target.value)}
                    placeholder={
                      language === 'en'
                        ? 'What is on your mind right now?'
                        : 'آج دل میں کیا بات ہے؟'
                    }
                    className="w-full px-3.5 py-2.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm text-slate-900 dark:text-slate-100 focus:outline-2 focus:outline-[#1E293B] dark:focus:outline-slate-400"
                  />
                  <div className="flex flex-wrap items-center gap-2.5">
                    <button
                      type="button"
                      onClick={() => {
                        const chosen = pendingNoteCategory;
                        setPendingNoteCategory(null);
                        setCheckInNoteDraft('');
                        onRecordCheckIn(timeSlot.slot, chosen, '');
                        triggerVisualHapticFeedback();
                      }}
                      className="min-h-[42px] px-4 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold text-slate-800 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
                    >
                      {language === 'en' ? 'Quick Check-In' : 'بغیر نوٹ کے درج کریں'}
                    </button>
                    <button
                      type="button"
                      onClick={() => {
                        const chosen = pendingNoteCategory;
                        const trimmed = checkInNoteDraft.trim();
                        setPendingNoteCategory(null);
                        setCheckInNoteDraft('');
                        onRecordCheckIn(timeSlot.slot, chosen, trimmed);
                        triggerVisualHapticFeedback();
                      }}
                      className="min-h-[42px] px-4 rounded-lg humdam-accent-btn text-xs font-semibold flex items-center gap-1.5"
                    >
                      <Send className="h-4 w-4" strokeWidth={1.75} />
                      <span>{language === 'en' ? 'Send Reply' : 'ہمدم کو بتائیں'}</span>
                    </button>
                  </div>
                </>
              );
            })()}
          </div>
        )}

        {latestTodayCheckIn && (
          <div className="p-4 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] space-y-2.5">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <span className="text-xs font-bold humdam-accent-text">
                {language === 'en'
                  ? `Humdam Replied · ${latestTodayCheckIn.userChoiceEn}`
                  : `ہمدم کا جواب · ${latestTodayCheckIn.userChoiceUr}`}
              </span>
              <span className="text-[11px] font-semibold text-emerald-700 dark:text-emerald-400">
                {latestTodayCheckIn.source === 'notification'
                  ? language === 'en'
                    ? 'Via Notification'
                    : 'نوٹیفکیشن سے'
                  : language === 'en'
                  ? 'Checked In Today'
                  : 'آج درج ہوا'}
              </span>
            </div>

            {latestTodayCheckIn.userNote && (
              <p className="text-xs text-slate-600 dark:text-slate-400 italic">
                "{latestTodayCheckIn.userNote}"
              </p>
            )}

            <p className="text-sm text-slate-900 dark:text-slate-100 leading-relaxed">
              <BiText
                language={language}
                en={latestTodayCheckIn.humdamReplyEn}
                ur={latestTodayCheckIn.humdamReplyUr}
              />
            </p>

            <div className="flex flex-wrap items-center gap-2 pt-1">
              <button
                type="button"
                onClick={() =>
                  speakText(
                    language === 'en'
                      ? latestTodayCheckIn.humdamReplyEn
                      : latestTodayCheckIn.humdamReplyUr,
                    language !== 'en'
                  )
                }
                className="min-h-[38px] px-3.5 rounded-lg bg-white dark:bg-[#181B22] border border-[#E5E7EB] dark:border-[#262A34] text-slate-800 dark:text-slate-200 text-xs font-semibold flex items-center gap-1.5 hover:bg-slate-50 dark:hover:bg-[#262A34] transition-colors duration-150 ease-out"
              >
                <Volume2 className="h-4 w-4" strokeWidth={1.75} />
                <span>{language === 'en' ? 'Listen' : 'سنیں'}</span>
              </button>

              {latestFollowUp && latestFollowUp.suggestionId !== 'none' && (
                <button
                  type="button"
                  onClick={() => {
                    switch (latestFollowUp.suggestionId) {
                      case 'exercise':
                        onNavigateTab('exercises');
                        break;
                      case 'diary':
                        onNavigateTab('journal');
                        break;
                      case 'voice':
                        onOpenVoiceRecorder();
                        break;
                      case 'water':
                        onAdjustWater(1);
                        break;
                    }
                  }}
                  className="min-h-[38px] px-3.5 rounded-lg humdam-accent-btn text-xs font-semibold"
                >
                  {language === 'en'
                    ? latestFollowUp.suggestionEn
                    : latestFollowUp.suggestionUr}
                </button>
              )}
            </div>
          </div>
        )}
      </LiquidGlassCard>

      {/* 2. DAILY CARE & PROGRESS */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-slate-50">
            <BiText
              language={language}
              en="Daily Care & Progress"
              ur="آج کی روزمرہ نگہداشت"
            />
          </h2>
          <div className="flex items-center gap-1.5 p-2 rounded-2xl bg-[#F4F5F8] dark:bg-[#21252F] w-full sm:w-auto">
            {(
              [
                { id: 'water', en: 'Water', ur: 'پانی', icon: Droplets },
                { id: 'meals', en: 'Meals', ur: 'کھانا', icon: Utensils },
                { id: 'exercises', en: 'Exercise', ur: 'ورزش', icon: Activity },
                { id: 'reflection', en: 'Diary', ur: 'ڈائری', icon: BookOpen },
              ] as const
            ).map((tab) => {
              const Icon = tab.icon;
              const active = activeProgressTab === tab.id;
              return (
                <button
                  key={tab.id}
                  type="button"
                  onClick={() => setActiveProgressTab(tab.id)}
                  className={`flex-1 min-h-[36px] px-2 sm:px-3 rounded-lg text-[11px] sm:text-xs font-semibold flex items-center justify-center gap-1.5 whitespace-nowrap transition-colors duration-150 ease-out ${
                    active
                      ? 'bg-[#1E293B] text-white'
                      : 'text-slate-600 dark:text-slate-300 hover:bg-slate-200/60 dark:hover:bg-[#181B22]'
                  }`}
                >
                  <Icon className="h-4 w-4 shrink-0" strokeWidth={1.75} />
                  <span>{language === 'en' ? tab.en : tab.ur}</span>
                </button>
              );
            })}
          </div>
        </div>

        {/* Flat Borderless Summary Grid (no nested bordered cards) */}
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-3">
          {/* Water */}
          <button
            type="button"
            onClick={() => setActiveProgressTab('water')}
            className={`p-3.5 rounded-lg text-start transition-colors duration-150 ease-out space-y-2 ${
              activeProgressTab === 'water'
                ? 'bg-[#E2E8F0]/70 dark:bg-[#262D3A]'
                : 'bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-[#F1F5F9] dark:hover:bg-[#262B37]'
            }`}
          >
            <div className="flex items-center justify-between">
              <Droplets className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
              <span className="text-xs font-bold tabular-nums text-slate-900 dark:text-slate-100">
                {todayHabit.waterGlasses}/{todayHabit.waterGoal}
              </span>
            </div>
            <div className="text-xs font-semibold text-slate-800 dark:text-slate-200">
              {language === 'en' ? 'Water Intake' : 'پانی کے گلاس'}
            </div>
            <div className="h-1.5 w-full rounded-full bg-slate-200 dark:bg-slate-700 overflow-hidden">
              <div
                className="h-full rounded-full transition-all duration-200 ease-out bg-[#1E293B] dark:bg-slate-300"
                style={{ width: `${waterPercent}%` }}
              />
            </div>
          </button>

          {/* Meals */}
          <button
            type="button"
            onClick={() => setActiveProgressTab('meals')}
            className={`p-3.5 rounded-lg text-start transition-colors duration-150 ease-out space-y-2 ${
              activeProgressTab === 'meals'
                ? 'bg-[#E2E8F0]/70 dark:bg-[#262D3A]'
                : 'bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-[#F1F5F9] dark:hover:bg-[#262B37]'
            }`}
          >
            <div className="flex items-center justify-between">
              <Utensils className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
              <span className="text-xs font-bold tabular-nums text-slate-900 dark:text-slate-100">
                {mealsDoneCount}/3
              </span>
            </div>
            <div className="text-xs font-semibold text-slate-800 dark:text-slate-200">
              {language === 'en' ? 'Meals Check-in' : 'کھانے کی ترتیب'}
            </div>
            <div className="h-1.5 w-full rounded-full bg-slate-200 dark:bg-slate-700 overflow-hidden">
              <div
                className="h-full rounded-full transition-all duration-200 ease-out bg-[#1E293B] dark:bg-slate-300"
                style={{ width: `${mealsPercent}%` }}
              />
            </div>
          </button>

          {/* Exercise */}
          <button
            type="button"
            onClick={() => setActiveProgressTab('exercises')}
            className={`p-3.5 rounded-lg text-start transition-colors duration-150 ease-out space-y-2 ${
              activeProgressTab === 'exercises'
                ? 'bg-[#E2E8F0]/70 dark:bg-[#262D3A]'
                : 'bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-[#F1F5F9] dark:hover:bg-[#262B37]'
            }`}
          >
            <div className="flex items-center justify-between">
              <Activity className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
              <span className="text-xs font-bold tabular-nums text-slate-900 dark:text-slate-100">
                {completedExerciseIdsToday.length}/{categoryExercises.length}
              </span>
            </div>
            <div className="text-xs font-semibold text-slate-800 dark:text-slate-200">
              {language === 'en' ? 'Routines Today' : 'آج کی ورزش'}
            </div>
            <div className="h-1.5 w-full rounded-full bg-slate-200 dark:bg-slate-700 overflow-hidden">
              <div
                className="h-full rounded-full transition-all duration-200 ease-out bg-[#1E293B] dark:bg-slate-300"
                style={{ width: `${exercisesPercent}%` }}
              />
            </div>
          </button>

          {/* Reflection */}
          <button
            type="button"
            onClick={() => setActiveProgressTab('reflection')}
            className={`p-3.5 rounded-lg text-start transition-colors duration-150 ease-out space-y-2 ${
              activeProgressTab === 'reflection'
                ? 'bg-[#E2E8F0]/70 dark:bg-[#262D3A]'
                : 'bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-[#F1F5F9] dark:hover:bg-[#262B37]'
            }`}
          >
            <div className="flex items-center justify-between">
              <BookOpen className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
              <span className="text-xs font-bold tabular-nums text-slate-900 dark:text-slate-100">
                {journalCount}
              </span>
            </div>
            <div className="text-xs font-semibold text-slate-800 dark:text-slate-200">
              {language === 'en' ? 'Daily Reflection' : 'ذاتی ڈائری'}
            </div>
            <div className="text-[11px] text-slate-500 dark:text-slate-400 truncate">
              {activeMoodMeta
                ? language === 'en'
                  ? activeMoodMeta.labelEn
                  : activeMoodMeta.labelUr
                : language === 'en'
                ? 'Check in gently'
                : 'احساس درج کریں'}
            </div>
          </button>
        </div>

        {/* Active Interactive Controls Separated by 1px Divider */}
        <div className="pt-4 border-t border-[#E5E7EB] dark:border-[#262A34]">
          {activeProgressTab === 'water' && (
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="space-y-0.5">
                <p className="text-sm font-bold text-slate-900 dark:text-slate-100">
                  {language === 'en'
                    ? `${todayHabit.waterGlasses} of ${todayHabit.waterGoal} glasses today`
                    : `آج ${todayHabit.waterGlasses} از ${todayHabit.waterGoal} گلاس پانی`}
                </p>
                <p className="text-xs text-slate-500 dark:text-slate-400">
                  {language === 'en'
                    ? 'Tap +1 Glass each time you hydrate.'
                    : 'جب بھی پانی پیئں، +1 گلاس دبائیں۔'}
                </p>
              </div>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => {
                    onAdjustWater(-1);
                    triggerVisualHapticFeedback();
                  }}
                  aria-label="Decrease water"
                  className="min-h-[42px] min-w-[42px] rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] flex items-center justify-center text-slate-800 dark:text-slate-100 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
                >
                  <Minus className="h-4 w-4" strokeWidth={1.75} />
                </button>
                <button
                  type="button"
                  onClick={() => {
                    onAdjustWater(1);
                    triggerVisualHapticFeedback();
                  }}
                  className="min-h-[42px] px-4 rounded-lg humdam-accent-btn text-xs sm:text-sm font-semibold flex items-center gap-1.5"
                >
                  <Plus className="h-4 w-4" strokeWidth={1.75} />
                  <span>{language === 'en' ? '+1 Glass' : '+1 گلاس'}</span>
                </button>
              </div>
            </div>
          )}

          {activeProgressTab === 'meals' && (
            <div className="flex flex-wrap gap-2.5">
              {(
                [
                  { key: 'breakfast', en: 'Breakfast', ur: 'ناشتہ' },
                  { key: 'lunch', en: 'Lunch', ur: 'دوپہر کا کھانا' },
                  { key: 'dinner', en: 'Dinner', ur: 'رات کا کھانا' },
                ] as const
              ).map((meal) => {
                const done = todayHabit.mealsDone[meal.key];
                return (
                  <button
                    key={meal.key}
                    type="button"
                    onClick={() => {
                      onToggleMeal(meal.key);
                      triggerVisualHapticFeedback();
                    }}
                    className={`flex-1 min-w-[108px] min-h-[44px] px-3 py-2 rounded-lg text-xs font-semibold flex items-center justify-center gap-1.5 transition-colors duration-150 ease-out ${
                      done
                        ? 'humdam-accent-btn'
                        : 'bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700'
                    }`}
                  >
                    {done && <Check className="h-4 w-4 shrink-0" strokeWidth={1.75} />}
                    <span>{language === 'en' ? meal.en : meal.ur}</span>
                  </button>
                );
              })}
            </div>
          )}

          {activeProgressTab === 'exercises' && (
            <div className="flex flex-wrap items-center justify-between gap-3">
              <p className="text-sm font-medium text-slate-800 dark:text-slate-200">
                {language === 'en'
                  ? `Completed ${completedExerciseIdsToday.length} adaptive routines today.`
                  : `آج ${completedExerciseIdsToday.length} آسان مشقیں مکمل ہو چکی ہیں۔`}
              </p>
              <button
                type="button"
                onClick={() => onNavigateTab('exercises')}
                className="min-h-[42px] px-4 rounded-lg humdam-accent-btn text-xs font-semibold"
              >
                {language === 'en' ? 'Open Exercises' : 'تمام مشقیں دیکھیں'}
              </button>
            </div>
          )}

          {activeProgressTab === 'reflection' && (
            <div className="space-y-3">
              <div className="flex flex-wrap items-center gap-2">
                {MOOD_OPTIONS.map((mood) => {
                  const active = todayCheckIn?.mood === mood.id;
                  return (
                    <button
                      key={mood.id}
                      type="button"
                      onClick={() => onSelectMood(mood.id)}
                      className={`min-h-[38px] px-3.5 rounded-lg text-xs font-semibold transition-colors duration-150 ease-out ${
                        active
                          ? 'humdam-accent-btn'
                          : 'bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700'
                      }`}
                    >
                      {language === 'en' ? mood.labelEn : mood.labelUr}
                    </button>
                  );
                })}
              </div>
              {activeMoodMeta && (
                <p className="text-xs sm:text-sm text-slate-600 dark:text-slate-300">
                  <BiText language={language} en={activeMoodMeta.responseEn} ur={activeMoodMeta.responseUr} />
                </p>
              )}
            </div>
          )}
        </div>
      </LiquidGlassCard>

      {/* 3. CATEGORY-SPECIFIC TAILORED WIDGETS */}
      {isWheelchair && (
        <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-2.5">
              <Timer className="h-5 w-5 humdam-accent-text shrink-0" strokeWidth={1.75} />
              <div className="space-y-0.5">
                <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-slate-50">
                  <BiText
                    language={language}
                    en="Posture & Stretch Refresh"
                    ur="پوزیشن اور اسٹریچ ریفریش"
                  />
                </h2>
                <p className="text-xs text-slate-500 dark:text-slate-400">
                  <BiText
                    language={language}
                    en="Gentle 30-minute seated shoulder & pressure-relief reminder"
                    ur="ہر 30 منٹ بعد کندھوں اور بیٹھنے کی پوزیشن تازہ کرنے کا ٹائمر"
                  />
                </p>
              </div>
            </div>
            <span className="text-sm font-bold humdam-accent-text tabular-nums">
              {todayHabit.postureRefreshes}{' '}
              {language === 'en' ? 'refreshes today' : 'بار ریفریش'}
            </span>
          </div>

          <div className="pt-4 border-t border-[#E5E7EB] dark:border-[#262A34] space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="text-lg font-bold tabular-nums text-slate-900 dark:text-slate-50" dir="ltr">
                {String(Math.floor(postureSecondsLeft / 60)).padStart(2, '0')}:
                {String(postureSecondsLeft % 60).padStart(2, '0')}
              </div>
              <div className="flex flex-wrap items-center gap-2">
                <button
                  type="button"
                  onClick={() => setPostureTimerActive((v) => !v)}
                  className="min-h-[40px] px-4 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold text-slate-900 dark:text-slate-100 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
                >
                  {postureTimerActive
                    ? language === 'en'
                      ? 'Pause'
                      : 'روکیں'
                    : language === 'en'
                    ? 'Start 30m'
                    : '30 منٹ چلائیں'}
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setPostureTimerActive(false);
                    setPostureSecondsLeft(1800);
                  }}
                  className="min-h-[40px] px-3.5 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold text-slate-700 dark:text-slate-300 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
                >
                  {language === 'en' ? 'Reset' : 'دوبارہ'}
                </button>
                <button
                  type="button"
                  onClick={() => {
                    onLogPostureRefresh();
                    setPostureTimerActive(false);
                    setPostureSecondsLeft(1800);
                  }}
                  className="min-h-[40px] px-4 rounded-lg humdam-accent-btn text-xs font-semibold flex items-center gap-1.5"
                >
                  <Check className="h-4 w-4" strokeWidth={1.75} />
                  <span>{language === 'en' ? 'Posture Refreshed' : 'پوزیشن ریفریش ہو گئی'}</span>
                </button>
              </div>
            </div>
            <div className="h-1.5 w-full rounded-full bg-slate-200 dark:bg-slate-700 overflow-hidden">
              <div
                className="h-full rounded-full transition-all duration-200 ease-out bg-[#1E293B] dark:bg-slate-300"
                style={{
                  width: `${Math.min(100, Math.round(((1800 - postureSecondsLeft) / 1800) * 100))}%`,
                }}
              />
            </div>
          </div>
        </LiquidGlassCard>
      )}

      {isVisual && (
        <LiquidGlassCard as="section" className="p-6 space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div className="space-y-1">
              <h2 className="text-lg sm:text-xl font-bold text-slate-900 dark:text-slate-50">
                <BiText language={language} en="One-Tap Voice Diary" ur="آواز میں ڈائری" />
              </h2>
              <p className="text-sm text-slate-600 dark:text-slate-400">
                <BiText
                  language={language}
                  en="Large high-contrast button to record your thoughts offline without typing."
                  ur="بغیر ٹائپ کیے ایک کلک میں اپنی آواز میں ذاتی بات محفوظ کریں۔"
                />
              </p>
            </div>

            <button
              type="button"
              onClick={onOpenVoiceRecorder}
              className="min-h-[52px] px-6 rounded-lg humdam-accent-btn text-base font-bold flex items-center gap-2.5 shrink-0"
            >
              <Mic className="h-5 w-5" strokeWidth={1.75} />
              <span>{language === 'en' ? 'Record Voice Diary' : 'آواز ریکارڈ کریں'}</span>
            </button>
          </div>
        </LiquidGlassCard>
      )}

      {isHearingSpeech && (
        <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-2">
              <MessageSquareHeart className="h-5 w-5 humdam-accent-text" strokeWidth={1.75} />
              <div className="space-y-0.5">
                <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-slate-50">
                  <BiText
                    language={language}
                    en="Quick Expression Cards"
                    ur="فوری اظہار کارڈز"
                  />
                </h2>
                <p className="text-xs text-slate-500 dark:text-slate-400">
                  <BiText
                    language={language}
                    en="Tap a card to log or flash your current feeling with gentle haptic feedback"
                    ur="بغیر بولے ایک ٹیپ میں اپنا احساس یا ضرورت درج کریں"
                  />
                </p>
              </div>
            </div>
            <span className="flex items-center gap-1.5 text-xs font-semibold humdam-accent-text">
              <Vibrate className="h-4 w-4" strokeWidth={1.75} />
              <span>{language === 'en' ? 'Visual + Haptics' : 'بصری و وائبریشن'}</span>
            </span>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-3 gap-2.5">
            {QUICK_EXPRESSION_CARDS.map((card) => (
              <button
                key={card.id}
                type="button"
                onClick={() => {
                  onLogQuickExpression(card);
                  triggerVisualHapticFeedback();
                }}
                className="min-h-[48px] p-3 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] text-xs sm:text-sm font-semibold text-slate-900 dark:text-slate-100 hover:bg-[#E2E8F0] dark:hover:bg-[#262D3A] transition-colors duration-150 ease-out text-start"
              >
                {language === 'en' ? card.labelEn : card.labelUr}
              </button>
            ))}
          </div>

          {todayHabit.expressionLogs.length > 0 && (
            <div className="text-xs text-slate-500 dark:text-slate-400 pt-1">
              <span>{language === 'en' ? 'Latest logged:' : 'تازہ ترین اظہار:'} </span>
              <span className="font-semibold text-slate-900 dark:text-slate-100">
                {language === 'en'
                  ? todayHabit.expressionLogs[0].labelEn
                  : todayHabit.expressionLogs[0].labelUr}
              </span>
            </div>
          )}
        </LiquidGlassCard>
      )}

      {isPhysical && (
        <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
          <div className="space-y-1">
            <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-slate-50">
              <BiText
                language={language}
                en="Gentle Energy & Comfort Pacing"
                ur="آرام دہ توانائی ٹریکر"
              />
            </h2>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              <BiText
                language={language}
                en="Pick today's natural energy level so there is never any pressure to overdo things."
                ur="اپنی آج کی توانائی منتخب کریں تاکہ ہر کام آپ کے آرام کے مطابق رہے۔"
              />
            </p>
          </div>

          <div className="flex flex-wrap gap-2.5">
            {(
              [
                { id: 'resting', en: 'Resting Slowly', ur: 'آرام کا موڈ' },
                { id: 'gentle', en: 'Light & Easy', ur: 'ہلکی پھلکی رفتار' },
                { id: 'steady', en: 'Steady Comfort', ur: 'متوازن اور پرسکون' },
              ] as const
            ).map((opt) => {
              const active = todayHabit.energyLevel === opt.id;
              return (
                <button
                  key={opt.id}
                  type="button"
                  onClick={() => onSetEnergyLevel(opt.id)}
                  className={`flex-1 min-w-[116px] min-h-[46px] px-3 rounded-lg text-xs sm:text-sm font-semibold transition-colors duration-150 ease-out ${
                    active
                      ? 'humdam-accent-btn'
                      : 'bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700'
                  }`}
                >
                  {language === 'en' ? opt.en : opt.ur}
                </button>
              );
            })}
          </div>
        </LiquidGlassCard>
      )}

      {/* 4. TODAY'S DAILY QUOTE */}
      <LiquidGlassCard as="section" className="p-6 space-y-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="text-xs sm:text-sm font-bold humdam-accent-text">
            <span>{language === 'en' ? 'Daily Quote' : 'ڈیلی کوٹ'}</span>
            <span aria-hidden="true" className="mx-2 opacity-50">·</span>
            <span>
              {language === 'en' ? currentQuote.category_title_en : currentQuote.category_title_ur}
            </span>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={() =>
                speakText(
                  language === 'en'
                    ? `${currentQuote.quote_en}. ${currentQuote.humdam_comment_en}`
                    : `${currentQuote.quote_ur}. ${currentQuote.humdam_comment_ur}`,
                  language !== 'en'
                )
              }
              className="min-h-[40px] px-3.5 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-200 flex items-center gap-1.5 text-xs font-semibold hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
            >
              <Volume2 className="h-4 w-4" strokeWidth={1.75} />
              <span>{language === 'en' ? 'Listen' : 'سنیں'}</span>
            </button>

            <button
              type="button"
              onClick={() => onToggleFavorite(currentQuote.id)}
              aria-label={isFav ? 'Remove from saved' : 'Save quote'}
              className={`min-h-[40px] px-3.5 rounded-lg flex items-center gap-1.5 text-xs font-semibold transition-colors duration-150 ease-out ${
                isFav
                  ? 'bg-rose-50 dark:bg-rose-950/40 text-rose-700 dark:text-rose-300'
                  : 'bg-[#F1F5F9] dark:bg-[#21252F] text-slate-700 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700'
              }`}
            >
              <Heart className={`h-4 w-4 ${isFav ? 'fill-current' : ''}`} strokeWidth={1.75} />
              <span>{language === 'en' ? (isFav ? 'Saved' : 'Save') : isFav ? 'محفوظ' : 'پسندیدہ'}</span>
            </button>

            <button
              type="button"
              onClick={() => setQuoteOffset((o) => o + 1)}
              className="min-h-[40px] px-3.5 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-200 text-xs font-semibold flex items-center gap-1.5 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
            >
              <RefreshCw className="h-4 w-4" strokeWidth={1.75} />
              <span>{language === 'en' ? 'Next' : 'اگلا'}</span>
            </button>
          </div>
        </div>

        <blockquote
          className={`${
            isVisual ? 'text-xl sm:text-2xl' : 'text-lg sm:text-xl'
          } font-semibold text-slate-900 dark:text-slate-50 leading-relaxed`}
        >
          <BiText
            language={language}
            ur={currentQuote.quote_ur}
            en={currentQuote.quote_en}
          />
        </blockquote>

        <div className="pt-4 border-t border-[#E5E7EB] dark:border-[#262A34] flex flex-wrap items-end justify-between gap-4">
          <div className="space-y-1 max-w-2xl">
            <p className="text-xs font-bold humdam-accent-text">
              {language === 'en' ? 'From your friend Humdam' : 'آپ کے دوست ہمدم کی بات'}
            </p>
            <p className="text-sm text-slate-700 dark:text-slate-200">
              <BiText
                language={language}
                ur={currentQuote.humdam_comment_ur}
                en={currentQuote.humdam_comment_en}
              />
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={() => setShowSavedQuotesSheet(true)}
              className="min-h-[40px] px-3.5 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold text-slate-800 dark:text-slate-200 flex items-center gap-1.5 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
            >
              <BookMarked className="h-4 w-4" strokeWidth={1.75} />
              <span>{language === 'en' ? 'Saved / Past Quotes' : 'محفوظ اقوال'}</span>
            </button>

            <button
              type="button"
              onClick={() => onMarkRead(currentQuote.id)}
              className={`min-h-[40px] px-4 rounded-lg text-xs font-semibold flex items-center gap-1.5 transition-colors duration-150 ease-out ${
                isRead
                  ? 'bg-emerald-50 dark:bg-emerald-950/40 text-emerald-700 dark:text-emerald-300'
                  : 'humdam-accent-btn'
              }`}
            >
              <Check className="h-4 w-4" strokeWidth={1.75} />
              <span>
                {language === 'en'
                  ? isRead
                    ? 'Read Today'
                    : 'Mark Read'
                  : isRead
                  ? 'پڑھ لیا'
                  : 'مکمل کریں'}
              </span>
            </button>
          </div>
        </div>
      </LiquidGlassCard>

      {/* 5. TODAY'S EXERCISES SECTION */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="space-y-0.5">
            <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-slate-50">
              <BiText
                language={language}
                en={`Today's Exercises · ${primaryDisability.titleEn}`}
                ur={`آج کی ورزش · ${primaryDisability.titleUr}`}
              />
            </h2>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              {language === 'en'
                ? `Matched to ${timeSlot.titleEn} on your device clock`
                : `${timeSlot.titleUr} کے مطابق محفوظ اور آسان مشقیں`}
            </p>
          </div>
          <button
            type="button"
            onClick={() => onNavigateTab('exercises')}
            className="min-h-[36px] px-3 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold humdam-accent-text hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
          >
            {language === 'en' ? 'View All' : 'سب دیکھیں'}
          </button>
        </div>

        <div className="divide-y divide-[#E5E7EB] dark:divide-[#262A34]">
          {categoryExercises.slice(0, 4).map((ex) => {
            const done = completedExerciseIdsToday.includes(ex.id);
            return (
              <div
                key={ex.id}
                className="py-3 first:pt-1 last:pb-1 flex items-center justify-between gap-3"
              >
                <div className="flex items-center gap-3 min-w-0">
                  <ExerciseVectorIcon disabilityType={ex.disability_type} exerciseId={ex.id} />
                  <div className="min-w-0 space-y-0.5">
                    <h3 className="text-sm font-bold text-slate-900 dark:text-slate-50 truncate">
                      {language === 'en' ? ex.title_en : ex.title_ur}
                    </h3>
                    <div className="text-xs text-slate-500 dark:text-slate-400 flex items-center gap-1.5">
                      <span className="tabular-nums">{ex.duration_seconds}s</span>
                      <span aria-hidden="true">·</span>
                      <span>{formatTimeSlotLabel(ex.time_of_day, language)}</span>
                      {done && (
                        <>
                          <span aria-hidden="true">·</span>
                          <span className="text-emerald-700 dark:text-emerald-400 font-semibold">
                            {language === 'en' ? 'Done' : 'مکمل'}
                          </span>
                        </>
                      )}
                    </div>
                  </div>
                </div>

                <button
                  type="button"
                  onClick={() => onStartRecommendedExercise(ex.id)}
                  className="min-h-[38px] px-3.5 rounded-lg humdam-accent-btn text-xs font-semibold shrink-0 whitespace-nowrap"
                >
                  {language === 'en' ? 'Start' : 'شروع'}
                </button>
              </div>
            );
          })}
        </div>
      </LiquidGlassCard>

      {/* 6. Small Steps + Diary & Time Capsule */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        <LiquidGlassCard className="lg:col-span-7 p-5 sm:p-6 space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="text-sm sm:text-base font-bold text-slate-900 dark:text-slate-50">
              {language === 'en' ? 'Small Wins Today' : 'آج کی چھوٹی کامیابیاں'}
            </h2>
            <span className="text-xs font-bold humdam-accent-text tabular-nums">
              {completedWinsCount}/{todayMicroWins.length}
            </span>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
            {todayMicroWins.slice(0, 4).map((win) => (
              <button
                key={win.id}
                type="button"
                onClick={() => onToggleMicroWin(win.id)}
                className="min-h-[44px] px-3 py-2 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] flex items-center gap-2.5 text-start hover:bg-[#F1F5F9] dark:hover:bg-[#262B37] transition-colors duration-150 ease-out"
              >
                <span
                  className={`h-5 w-5 rounded border flex items-center justify-center shrink-0 transition-colors duration-150 ease-out ${
                    win.completed
                      ? 'bg-[#1E293B] border-[#1E293B] text-white'
                      : 'bg-white dark:bg-[#181B22] border-slate-300 dark:border-slate-600'
                  }`}
                >
                  {win.completed && <Check className="h-3.5 w-3.5" strokeWidth={2} />}
                </span>
                <span
                  className={`text-xs font-medium ${
                    win.completed ? 'line-through opacity-55' : 'text-slate-800 dark:text-slate-200'
                  }`}
                >
                  {language === 'en' ? win.titleEn : win.titleUr}
                </span>
              </button>
            ))}
          </div>
        </LiquidGlassCard>

        <LiquidGlassCard className="lg:col-span-5 p-5 sm:p-6 grid grid-cols-2 gap-3">
          <button
            type="button"
            onClick={() => onNavigateTab('journal')}
            className="min-h-[82px] p-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-[#F1F5F9] dark:hover:bg-[#262B37] text-start flex flex-col justify-between transition-colors duration-150 ease-out"
          >
            <div className="flex items-center justify-between humdam-accent-text">
              <BookOpen className="h-4 w-4" strokeWidth={1.75} />
              <span className="text-base font-bold tabular-nums">{journalCount}</span>
            </div>
            <span className="text-xs font-semibold text-slate-800 dark:text-slate-200">
              {language === 'en' ? 'Personal Diary' : 'ذاتی روزنامچہ'}
            </span>
          </button>

          <button
            type="button"
            onClick={() => onNavigateTab('capsules')}
            className="min-h-[82px] p-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-[#F1F5F9] dark:hover:bg-[#262B37] text-start flex flex-col justify-between transition-colors duration-150 ease-out"
          >
            <div className="flex items-center justify-between humdam-accent-text">
              <Mail className="h-4 w-4" strokeWidth={1.75} />
              <span className="text-base font-bold tabular-nums">{futureLetters.length}</span>
            </div>
            <span className="text-xs font-semibold text-slate-800 dark:text-slate-200">
              {readyLettersCount > 0
                ? language === 'en'
                  ? `${readyLettersCount} Ready`
                  : `${readyLettersCount} خط تیار`
                : language === 'en'
                ? 'Time Capsule'
                : 'ٹائم کیپسول'}
            </span>
          </button>
        </LiquidGlassCard>
      </div>

      {/* 7. WELLNESS & SUPPORT HUB */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <div className="space-y-1">
          <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-slate-50">
            <BiText
              language={language}
              en="Wellness & Support Hub"
              ur="فلاحی و معاون مرکز"
            />
          </h2>
          <p className="text-xs text-slate-500 dark:text-slate-400">
            <BiText
              language={language}
              en="Track moods, browse your daily timeline, record voice notes, view weekly progress, or reach trusted contacts."
              ur="اپنے موڈ، روزانہ ٹائم لائن، صوتی ڈائری، ہفتہ وار رپورٹ اور قابلِ اعتماد رابطوں تک فوری رسائی۔"
            />
          </p>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3">
          <button
            type="button"
            onClick={onOpenMoodTracker}
            className="min-h-[86px] p-4 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-[#F1F5F9] dark:hover:bg-[#262B37] text-start flex flex-col justify-between transition-colors duration-150 ease-out"
          >
            <div className="flex items-center justify-between humdam-accent-text">
              <Smile className="h-5 w-5" strokeWidth={1.75} />
              <span className="text-sm font-bold tabular-nums">{moodEntriesCount}</span>
            </div>
            <div className="space-y-0.5">
              <div className="text-xs sm:text-sm font-bold text-slate-900 dark:text-slate-100">
                {language === 'en' ? 'Mood Tracker' : 'موڈ ٹریکر'}
              </div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">
                {language === 'en' ? 'Calendar & trends' : 'کیلنڈر اور رجحانات'}
              </div>
            </div>
          </button>

          <button
            type="button"
            onClick={onOpenDailyTimeline}
            className="min-h-[86px] p-4 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-[#F1F5F9] dark:hover:bg-[#262B37] text-start flex flex-col justify-between transition-colors duration-150 ease-out"
          >
            <div className="flex items-center justify-between humdam-accent-text">
              <CalendarClock className="h-5 w-5" strokeWidth={1.75} />
              <span className="text-sm font-bold tabular-nums">{timelineEventsCount}</span>
            </div>
            <div className="space-y-0.5">
              <div className="text-xs sm:text-sm font-bold text-slate-900 dark:text-slate-100">
                {language === 'en' ? 'Daily Timeline' : 'روزانہ ٹائم لائن'}
              </div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">
                {language === 'en' ? 'Day activity flow' : 'دن بھر کی ترتیب'}
              </div>
            </div>
          </button>

          <button
            type="button"
            onClick={onOpenSmartVoiceDiary}
            className="min-h-[86px] p-4 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-[#F1F5F9] dark:hover:bg-[#262B37] text-start flex flex-col justify-between transition-colors duration-150 ease-out"
          >
            <div className="flex items-center justify-between humdam-accent-text">
              <Mic className="h-5 w-5" strokeWidth={1.75} />
              <span className="text-sm font-bold tabular-nums">{voiceNotesCount}</span>
            </div>
            <div className="space-y-0.5">
              <div className="text-xs sm:text-sm font-bold text-slate-900 dark:text-slate-100">
                {language === 'en' ? 'Smart Voice Diary' : 'اسمارٹ صوتی ڈائری'}
              </div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">
                {language === 'en' ? 'Pause & resume studio' : 'محفوظ صوتی نوٹس'}
              </div>
            </div>
          </button>

          <button
            type="button"
            onClick={onOpenWeeklyReport}
            className="min-h-[86px] p-4 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-[#F1F5F9] dark:hover:bg-[#262B37] text-start flex flex-col justify-between transition-colors duration-150 ease-out"
          >
            <div className="flex items-center justify-between humdam-accent-text">
              <BarChart3 className="h-5 w-5" strokeWidth={1.75} />
            </div>
            <div className="space-y-0.5">
              <div className="text-xs sm:text-sm font-bold text-slate-900 dark:text-slate-100">
                {language === 'en' ? 'Weekly Report' : 'ہفتہ وار رپورٹ'}
              </div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">
                {language === 'en' ? 'Real stats & export' : 'اعداد و شمار اور پی ڈی ایف'}
              </div>
            </div>
          </button>

          <button
            type="button"
            onClick={onOpenTrustedContacts}
            className="min-h-[86px] p-4 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-[#F1F5F9] dark:hover:bg-[#262B37] text-start flex flex-col justify-between transition-colors duration-150 ease-out sm:col-span-2 lg:col-span-1"
          >
            <div className="flex items-center justify-between humdam-accent-text">
              <PhoneCall className="h-5 w-5" strokeWidth={1.75} />
              <span className="text-sm font-bold tabular-nums">{trustedContactsCount}</span>
            </div>
            <div className="space-y-0.5">
              <div className="text-xs sm:text-sm font-bold text-slate-900 dark:text-slate-100">
                {language === 'en' ? 'Trusted Contacts' : 'قابلِ اعتماد رابطے'}
              </div>
              <div className="text-[11px] text-slate-500 dark:text-slate-400">
                {language === 'en' ? 'Safe support shortcuts' : 'محفوظ رابطے و مدد'}
              </div>
            </div>
          </button>
        </div>
      </LiquidGlassCard>

      {/* Saved & Past Quotes Modal/Drawer */}
      <SavedQuotesDrawer
        isOpen={showSavedQuotesSheet}
        language={language}
        quotes={quotes}
        favoriteQuoteIds={favoriteQuoteIds}
        readQuoteIds={readQuoteIds}
        onToggleFavorite={onToggleFavorite}
        onClose={() => setShowSavedQuotesSheet(false)}
      />
    </div>
  );
};
