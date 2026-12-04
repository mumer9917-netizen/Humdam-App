import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  Accessibility,
  BarChart3,
  Bell,
  BookHeart,
  BookOpen,
  CalendarClock,
  Home,
  Mail,
  Mic,
  Moon,
  PhoneCall,
  Settings,
  Smile,
  Sun,
  X,
} from 'lucide-react';
import quotesRaw from './data/motivational_quotes_100.json';
import quotes365Raw from './data/quotes_365.json';
import exercisesRaw from './data/exercises_by_disability.json';
import { FRIENDLY_OFFLINE_NOTIFICATIONS } from './data/contentCatalog';
import type {
  CheckInReplyCategoryId,
  ConversationHistoryEntry,
  DailyHabitLog,
  ExerciseItem,
  FutureLetter,
  HumdamAppState,
  JournalEntry,
  LanguageMode,
  MoodEntry,
  MoodId,
  MotivationalQuote,
  Quote365Item,
  TimeOfDaySlot,
  TimelineEvent,
  TrustedContact,
  UserPreferences,
} from './types/humdam';
import {
  clearAllOfflineData,
  createDefaultHabitForDate,
  createInitialMicroWinsForDate,
  getTodayKey,
  hasConfiguredPin,
  loadAppState,
  saveAppState,
} from './utils/offlineStorage';
import { hashSecret } from './utils/pinSecurity';
import { getDeviceTimeSlot } from './utils/deviceTimeAndAccess';
import {
  CHECK_IN_REPLY_CATEGORIES,
  formatPromptForPeriod,
  generateSmartReply,
} from './utils/smartConversationEngine';
import {
  FloatingGlassNavBar,
  HumdamLogoBadge,
  LiquidGlassCard,
  LiquidGlassFab,
} from './components/LiquidGlass';
import { OnboardingFlow } from './components/OnboardingFlow';
import { PinLockScreen } from './components/PinLockScreen';
import { HomeDashboard } from './components/HomeDashboard';
import { ExerciseView } from './components/ExerciseView';
import { JournalVoiceView } from './components/JournalVoiceView';
import { FutureLettersView } from './components/FutureLettersView';
import { SettingsBackupView } from './components/SettingsBackupView';
import { ConversationHistoryDrawer } from './components/ConversationHistoryDrawer';
import { VersionDownloadCenter } from './components/VersionDownloadCenter';
import { MoodTrackerView } from './components/MoodTrackerView';
import { DailyTimelineView } from './components/DailyTimelineView';
import { SmartVoiceDiaryView } from './components/SmartVoiceDiaryView';
import { WeeklyReportView } from './components/WeeklyReportView';
import { TrustedContactsView } from './components/TrustedContactsView';
import { LegalFeaturesView, type LegalSectionId } from './components/LegalFeaturesView';

const MOTIVATIONAL_QUOTES = quotesRaw as MotivationalQuote[];
const QUOTES_365 = quotes365Raw as Quote365Item[];
const EXERCISES = exercisesRaw as ExerciseItem[];

type NavTab = 'home' | 'exercises' | 'journal' | 'capsules' | 'settings';
type PrimaryTab = Exclude<NavTab, 'settings'>;
type HubScreen =
  | 'mood_tracker'
  | 'daily_timeline'
  | 'smart_voice'
  | 'weekly_report'
  | 'trusted_contacts'
  | null;

export default function App() {
  const [appState, setAppState] = useState<HumdamAppState>(() => loadAppState());
  const [activeTab, setActiveTab] = useState<NavTab>('home');
  const [activeHub, setActiveHub] = useState<HubScreen>(null);
  const [legalSection, setLegalSection] = useState<LegalSectionId | null>(null);
  const [isLocked, setIsLocked] = useState<boolean>(() => {
    const initial = loadAppState();
    return (
      initial.preferences.isOnboardingCompleted &&
      initial.preferences.pinEnabled &&
      hasConfiguredPin(initial.preferences)
    );
  });
  const [showQuickActionSheet, setShowQuickActionSheet] = useState(false);
  const [showHistoryDrawer, setShowHistoryDrawer] = useState(false);
  const [showDownloadModal, setShowDownloadModal] = useState<boolean>(() => {
    if (typeof window === 'undefined') return false;
    return new URLSearchParams(window.location.search).get('owner') === '1';
  });
  const [journalComposerSeed, setJournalComposerSeed] = useState(false);
  const [startVoiceSeed, setStartVoiceSeed] = useState(false);
  const [capsuleComposerSeed, setCapsuleComposerSeed] = useState(false);
  const [selectedExerciseId, setSelectedExerciseId] = useState<number | null>(null);
  const [resolvedDark, setResolvedDark] = useState(false);
  const [reminderBanner, setReminderBanner] = useState<{
    title: string;
    body: string;
  } | null>(null);

  const brandTapTimesRef = useRef<number[]>([]);

  const { preferences } = appState;
  const {
    language,
    theme,
    accentPalette,
    englishFont,
    fontScale,
    highContrast,
    reducedMotion,
  } = preferences;

  useEffect(() => {
    saveAppState(appState);
  }, [appState]);

  useEffect(() => {
    const today = getTodayKey();
    const hasTodayWins = appState.microWins.some((w) => w.date === today);
    const hasTodayHabit = Boolean(appState.dailyHabits?.[today]);
    if (!hasTodayWins || !hasTodayHabit) {
      setAppState((prev) => ({
        ...prev,
        microWins: hasTodayWins
          ? prev.microWins
          : [...createInitialMicroWinsForDate(today), ...prev.microWins],
        dailyHabits: hasTodayHabit
          ? prev.dailyHabits
          : {
              ...prev.dailyHabits,
              [today]: createDefaultHabitForDate(today),
            },
      }));
    }
  }, [appState.microWins, appState.dailyHabits]);

  useEffect(() => {
    const root = document.documentElement;
    const applyTheme = (dark: boolean) => {
      root.classList.toggle('dark', dark);
      setResolvedDark(dark);
    };

    if (theme === 'dark') {
      applyTheme(true);
      return;
    }
    if (theme === 'light') {
      applyTheme(false);
      return;
    }
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    applyTheme(mq.matches);
    const handler = (e: MediaQueryListEvent) => applyTheme(e.matches);
    mq.addEventListener('change', handler);
    return () => mq.removeEventListener('change', handler);
  }, [theme]);

  useEffect(() => {
    const root = document.documentElement;
    root.lang = language === 'en' ? 'en' : 'ur';
    root.dir = language === 'en' ? 'ltr' : 'rtl';
  }, [language]);

  useEffect(() => {
    const root = document.documentElement;
    root.setAttribute('data-accent', accentPalette || 'plum');
    root.setAttribute('data-en-font', englishFont || 'modern');
    root.setAttribute('data-font-scale', String(fontScale ?? 1));
    root.setAttribute('data-high-contrast', highContrast ? 'true' : 'false');
    root.setAttribute('data-reduced-motion', reducedMotion ? 'true' : 'false');
  }, [accentPalette, englishFont, fontScale, highContrast, reducedMotion]);

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if ((e.ctrlKey || e.metaKey) && e.shiftKey && e.key.toLowerCase() === 'd') {
        e.preventDefault();
        setShowDownloadModal((v) => !v);
      }
    };
    const handleOwnerEvt = () => setShowDownloadModal(true);
    window.addEventListener('keydown', handleKeyDown);
    window.addEventListener('humdam-open-owner-downloads', handleOwnerEvt);
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
      window.removeEventListener('humdam-open-owner-downloads', handleOwnerEvt);
    };
  }, []);

  const handleSecretBrandTap = () => {
    const now = Date.now();
    const recent = brandTapTimesRef.current.filter((t) => now - t < 2500);
    recent.push(now);
    brandTapTimesRef.current = recent;
    if (recent.length >= 5) {
      brandTapTimesRef.current = [];
      setShowDownloadModal(true);
    }
  };

  const todayKey = getTodayKey();
  const todayHabit: DailyHabitLog = useMemo(
    () => appState.dailyHabits?.[todayKey] ?? createDefaultHabitForDate(todayKey),
    [appState.dailyHabits, todayKey]
  );
  const todayMicroWins = useMemo(
    () => appState.microWins.filter((w) => w.date === todayKey),
    [appState.microWins, todayKey]
  );
  const todayCheckIn = useMemo(
    () => appState.checkIns.find((c) => c.date === todayKey),
    [appState.checkIns, todayKey]
  );
  const completedExerciseIdsToday = useMemo(
    () =>
      appState.exerciseLogs
        .filter((log) => log.date === todayKey)
        .map((log) => log.exerciseId),
    [appState.exerciseLogs, todayKey]
  );

  const updatePreferences = (patch: Partial<UserPreferences>) => {
    setAppState((prev) => ({
      ...prev,
      preferences: { ...prev.preferences, ...patch },
    }));
  };

  const updateTodayHabit = (updater: (habit: DailyHabitLog) => DailyHabitLog) => {
    setAppState((prev) => {
      const current = prev.dailyHabits?.[todayKey] ?? createDefaultHabitForDate(todayKey);
      return {
        ...prev,
        dailyHabits: {
          ...prev.dailyHabits,
          [todayKey]: updater(current),
        },
      };
    });
  };

  const handleToggleFavorite = (quoteId: number) => {
    setAppState((prev) => {
      const exists = prev.favoriteQuoteIds.includes(quoteId);
      return {
        ...prev,
        favoriteQuoteIds: exists
          ? prev.favoriteQuoteIds.filter((id) => id !== quoteId)
          : [...prev.favoriteQuoteIds, quoteId],
      };
    });
  };

  const handleMarkRead = (quoteId: number) => {
    setAppState((prev) => {
      if (prev.readQuoteIds.includes(quoteId)) return prev;
      return {
        ...prev,
        readQuoteIds: [...prev.readQuoteIds, quoteId],
      };
    });
  };

  const handleToggleMicroWin = (id: string) => {
    setAppState((prev) => ({
      ...prev,
      microWins: prev.microWins.map((w) =>
        w.id === id ? { ...w, completed: !w.completed } : w
      ),
    }));
  };

  const handleSelectMood = (mood: MoodId) => {
    setAppState((prev) => {
      const others = prev.checkIns.filter((c) => c.date !== todayKey);
      return {
        ...prev,
        checkIns: [{ date: todayKey, mood, updatedAt: Date.now() }, ...others],
      };
    });
  };

  const handleCompleteExercise = (ex: ExerciseItem) => {
    setAppState((prev) => ({
      ...prev,
      exerciseLogs: [
        { exerciseId: ex.id, date: todayKey, completedAt: Date.now() },
        ...prev.exerciseLogs,
      ],
    }));
  };

  const handleAddJournalEntry = (entry: JournalEntry) => {
    setJournalComposerSeed(false);
    setStartVoiceSeed(false);
    setAppState((prev) => ({
      ...prev,
      journalEntries: [entry, ...prev.journalEntries],
    }));
  };

  const handleUpdateJournalEntry = (updated: JournalEntry) => {
    setAppState((prev) => ({
      ...prev,
      journalEntries: prev.journalEntries.map((e) => (e.id === updated.id ? updated : e)),
    }));
  };

  const handleDeleteJournalEntry = (id: string) => {
    setAppState((prev) => ({
      ...prev,
      journalEntries: prev.journalEntries.filter((e) => e.id !== id),
    }));
  };

  const handleAddFutureLetter = (letter: FutureLetter) => {
    setCapsuleComposerSeed(false);
    setAppState((prev) => ({
      ...prev,
      futureLetters: [letter, ...prev.futureLetters],
    }));
  };

  const handleOpenFutureLetter = (id: string) => {
    setAppState((prev) => ({
      ...prev,
      futureLetters: prev.futureLetters.map((l) =>
        l.id === id && !l.openedAt ? { ...l, openedAt: Date.now() } : l
      ),
    }));
  };

  const handleDeleteFutureLetter = (id: string) => {
    setAppState((prev) => ({
      ...prev,
      futureLetters: prev.futureLetters.filter((l) => l.id !== id),
    }));
  };

  const handleToggleFutureLetterReminder = (id: string) => {
    setAppState((prev) => ({
      ...prev,
      futureLetters: prev.futureLetters.map((l) =>
        l.id === id ? { ...l, reminderEnabled: l.reminderEnabled === false } : l
      ),
    }));
  };

  const handleAddMoodEntry = (entry: MoodEntry) => {
    setAppState((prev) => ({
      ...prev,
      moodEntries: [entry, ...(prev.moodEntries ?? [])],
    }));
  };

  const handleUpdateMoodEntry = (updated: MoodEntry) => {
    setAppState((prev) => ({
      ...prev,
      moodEntries: (prev.moodEntries ?? []).map((m) => (m.id === updated.id ? updated : m)),
    }));
  };

  const handleDeleteMoodEntry = (id: string) => {
    setAppState((prev) => ({
      ...prev,
      moodEntries: (prev.moodEntries ?? []).filter((m) => m.id !== id),
    }));
  };

  const handleAddTimelineEvent = (event: TimelineEvent) => {
    setAppState((prev) => ({
      ...prev,
      timelineEvents: [event, ...(prev.timelineEvents ?? [])],
    }));
  };

  const handleUpdateTimelineEvent = (updated: TimelineEvent) => {
    setAppState((prev) => ({
      ...prev,
      timelineEvents: (prev.timelineEvents ?? []).map((e) => (e.id === updated.id ? updated : e)),
    }));
  };

  const handleDeleteTimelineEvent = (id: string) => {
    setAppState((prev) => ({
      ...prev,
      timelineEvents: (prev.timelineEvents ?? []).filter((e) => e.id !== id),
    }));
  };

  const handleAddTrustedContact = (contact: TrustedContact) => {
    setAppState((prev) => {
      const existing = prev.trustedContacts ?? [];
      const cleared = contact.isPrimary
        ? existing.map((c) => ({ ...c, isPrimary: false }))
        : existing;
      return {
        ...prev,
        trustedContacts: [contact, ...cleared],
      };
    });
  };

  const handleUpdateTrustedContact = (updated: TrustedContact) => {
    setAppState((prev) => {
      const existing = prev.trustedContacts ?? [];
      const next = existing.map((c) => {
        if (c.id === updated.id) return updated;
        return updated.isPrimary ? { ...c, isPrimary: false } : c;
      });
      return {
        ...prev,
        trustedContacts: next,
      };
    });
  };

  const handleDeleteTrustedContact = (id: string) => {
    setAppState((prev) => ({
      ...prev,
      trustedContacts: (prev.trustedContacts ?? []).filter((c) => c.id !== id),
    }));
  };

  const handlePreviewNotification = (type: 'water' | 'meal' | 'exercise' | 'checkin') => {
    if (type === 'checkin') {
      const slot = getDeviceTimeSlot(new Date()).slot;
      const prompt = formatPromptForPeriod(
        slot,
        preferences.preferredName,
        preferences.recentPromptIds
      );
      const title = language === 'en' ? `${prompt.titleEn} — Humdam` : `${prompt.titleUr} — ہمدم`;
      const body = language === 'en' ? prompt.promptEn : prompt.promptUr;
      setReminderBanner({ title, body });
      window.setTimeout(() => setReminderBanner(null), 6500);
      return;
    }
    const copy = FRIENDLY_OFFLINE_NOTIFICATIONS.find((n) => n.type === type);
    if (!copy) return;
    const title = language === 'en' ? copy.titleEn : copy.titleUr;
    const body = language === 'en' ? copy.bodyEn : copy.bodyUr;
    setReminderBanner({ title, body });
    window.setTimeout(() => setReminderBanner(null), 6000);
  };

  const handlePromptShown = (promptId: string) => {
    setAppState((prev) => {
      if (prev.preferences.recentPromptIds[0] === promptId) return prev;
      const updated = [
        promptId,
        ...prev.preferences.recentPromptIds.filter((id) => id !== promptId),
      ].slice(0, 16);
      return {
        ...prev,
        preferences: { ...prev.preferences, recentPromptIds: updated },
      };
    });
  };

  const handleRecordCheckIn = (
    period: TimeOfDaySlot,
    category: CheckInReplyCategoryId,
    userNote: string
  ) => {
    const categoryMeta =
      CHECK_IN_REPLY_CATEGORIES.find((c) => c.id === category) ?? CHECK_IN_REPLY_CATEGORIES[1];
    setAppState((prev) => {
      const recentMessageIds = prev.conversationHistory.slice(0, 12).map((h) => h.messageId);
      const previousEntry = prev.conversationHistory[0];
      const result = generateSmartReply({
        period,
        category,
        style: prev.preferences.conversationStyle,
        preferredName: prev.preferences.preferredName,
        userNote,
        previousEntry,
        recentMessageIds,
      });
      const nowMs = Date.now();
      const newEntry: ConversationHistoryEntry = {
        id: `chk_${nowMs}`,
        date: todayKey,
        timestamp: nowMs,
        period,
        replyCategory: category,
        userChoiceEn: categoryMeta.labelEn,
        userChoiceUr: categoryMeta.labelUr,
        userNote: userNote.trim() || undefined,
        humdamReplyEn: result.replyEn,
        humdamReplyUr: result.replyUr,
        styleId: prev.preferences.conversationStyle,
        messageId: result.messageId,
        source: 'dashboard',
      };
      const otherMoods = prev.checkIns.filter((c) => c.date !== todayKey);
      return {
        ...prev,
        conversationHistory: [newEntry, ...prev.conversationHistory],
        checkIns: [{ date: todayKey, mood: categoryMeta.mappedMood, updatedAt: nowMs }, ...otherMoods],
      };
    });
  };

  const ownerModal = showDownloadModal ? (
    <div
      className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4 overflow-y-auto"
      onClick={() => setShowDownloadModal(false)}
    >
      <div className="w-full max-w-3xl relative" onClick={(e) => e.stopPropagation()}>
        <button
          type="button"
          onClick={() => setShowDownloadModal(false)}
          aria-label="Close downloads"
          className="absolute top-4 end-4 z-10 min-h-[40px] min-w-[40px] rounded-xl bg-white/70 dark:bg-[#0D0B12] border border-white/70 dark:border-white/20 flex items-center justify-center text-slate-700 dark:text-slate-200"
        >
          <X className="h-5 w-5" />
        </button>
        <VersionDownloadCenter language={language} />
      </div>
    </div>
  ) : null;

  if (!preferences.isOnboardingCompleted) {
    return (
      <>
        <OnboardingFlow
          initialPrefs={preferences}
          onLiveLanguageChange={(nextLang: LanguageMode) =>
            updatePreferences({ language: nextLang })
          }
          onComplete={(completedPrefs) => {
            setAppState((prev) => ({ ...prev, preferences: completedPrefs }));
            setIsLocked(false);
          }}
        />
        {ownerModal}
      </>
    );
  }

  if (isLocked && preferences.pinEnabled && hasConfiguredPin(preferences)) {
    return (
      <>
        <PinLockScreen
          language={language}
          preferences={preferences}
          onUnlock={() => setIsLocked(false)}
          onRecoverPin={(newPin) => {
            const hashed = hashSecret(newPin);
            updatePreferences({
              pinEnabled: true,
              pinCode: '',
              pinHash: hashed.hash,
              pinSalt: hashed.salt,
            });
          }}
        />
        {ownerModal}
      </>
    );
  }

  const navItems: {
    id: PrimaryTab;
    ur: string;
    en: string;
    icon: React.ComponentType<{ className?: string }>;
  }[] = [
    { id: 'home', ur: 'گھر', en: 'Home', icon: Home },
    { id: 'exercises', ur: 'مشقیں', en: 'Exercise', icon: Accessibility },
    { id: 'journal', ur: 'ڈائری', en: 'Diary', icon: BookOpen },
    { id: 'capsules', ur: 'کیپسول', en: 'Capsule', icon: Mail },
  ];

  const floatingNavItems = navItems.map((item) => ({
    id: item.id,
    label: language === 'en' ? item.en : item.ur,
    icon: item.icon,
  }));

  const isRtl = language === 'ur';
  const isUrduHeader = language === 'ur';

  return (
    <div
      dir={isRtl ? 'rtl' : 'ltr'}
      className="humdam-ambient-bg min-h-screen w-full flex flex-col"
    >
      {/* Floating Glass Top Bar */}
      <header className="sticky top-2.5 z-30 px-3 sm:px-6 pt-2.5">
        <div className="liquid-glass-bar max-w-6xl mx-auto rounded-3xl min-h-[60px] px-3 sm:px-5 flex items-center justify-between gap-3">
          <button
            type="button"
            onClick={() => {
              setLegalSection(null);
              setActiveHub(null);
              setActiveTab('home');
              handleSecretBrandTap();
            }}
            className="flex items-center gap-2 text-[#302538] dark:text-[#F5F0F7] font-bold text-base sm:text-lg whitespace-nowrap shrink-0"
          >
            <HumdamLogoBadge size="sm" />
            <span className={isUrduHeader ? 'font-urdu text-lg leading-none' : 'font-latin'}>
              {isUrduHeader ? 'ہمدم' : 'Humdam'}
            </span>
          </button>

          {/* Desktop Floating Bar Navigation Links */}
          <nav
            aria-label="Primary navigation"
            className="hidden md:flex items-center gap-2 text-sm font-semibold"
          >
            {navItems.map((item) => {
              const active = activeTab === item.id && activeHub === null && legalSection === null;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => {
                    setLegalSection(null);
                    setActiveHub(null);
                    setActiveTab(item.id);
                  }}
                  className={`min-h-[38px] px-3.5 rounded-2xl transition-all whitespace-nowrap shrink-0 ${
                    active
                      ? 'humdam-accent-soft humdam-accent-text font-bold border'
                      : 'text-slate-600 dark:text-slate-300 hover:bg-white/55 dark:hover:bg-white/10'
                  }`}
                >
                  {language === 'en' ? item.en : item.ur}
                </button>
              );
            })}
          </nav>

          {/* Language, Theme & Settings Controls */}
          <div className="flex items-center gap-1.5 sm:gap-2 shrink-0">
            <div className="flex items-center p-0.5 rounded-full bg-white/70 dark:bg-white/10 border border-white/85 dark:border-white/20">
              <button
                type="button"
                onClick={() => updatePreferences({ language: 'en' })}
                className={`min-h-[32px] px-2.5 rounded-full text-[11px] font-semibold transition-colors whitespace-nowrap ${
                  language === 'en'
                    ? 'humdam-accent-btn'
                    : 'text-slate-700 dark:text-slate-200'
                }`}
              >
                EN
              </button>
              <button
                type="button"
                onClick={() => updatePreferences({ language: 'ur' })}
                className={`min-h-[32px] px-2.5 rounded-full text-[11px] font-semibold font-urdu transition-colors whitespace-nowrap ${
                  language === 'ur'
                    ? 'humdam-accent-btn'
                    : 'text-slate-700 dark:text-slate-200'
                }`}
              >
                اردو
              </button>
            </div>

            <div className="flex items-center p-0.5 rounded-full bg-white/70 dark:bg-white/10 border border-white/85 dark:border-white/20">
              <button
                type="button"
                onClick={() => updatePreferences({ theme: 'light' })}
                aria-label="Light theme"
                className={`min-h-[32px] px-2 rounded-full flex items-center justify-center transition-colors ${
                  !resolvedDark
                    ? 'humdam-accent-btn'
                    : 'text-slate-700 dark:text-slate-200'
                }`}
              >
                <Sun className="h-3.5 w-3.5" />
              </button>
              <button
                type="button"
                onClick={() => updatePreferences({ theme: 'dark' })}
                aria-label="Dark theme"
                className={`min-h-[32px] px-2 rounded-full flex items-center justify-center transition-colors ${
                  resolvedDark
                    ? 'humdam-accent-btn'
                    : 'text-slate-700 dark:text-slate-200'
                }`}
              >
                <Moon className="h-3.5 w-3.5" />
              </button>
            </div>

            <button
              type="button"
              onClick={() => {
                if (legalSection !== null) {
                  setLegalSection(null);
                  setActiveTab('settings');
                } else {
                  setActiveHub(null);
                  setActiveTab((prev) => (prev === 'settings' ? 'home' : 'settings'));
                }
              }}
              aria-label={language === 'en' ? 'Settings' : 'ترتیبات'}
              className={`min-h-[40px] min-w-[40px] rounded-2xl border flex items-center justify-center transition-colors shrink-0 ${
                activeTab === 'settings' && legalSection === null
                  ? 'humdam-accent-btn'
                  : 'bg-white/70 dark:bg-white/10 border-white/85 dark:border-white/20 text-slate-800 dark:text-slate-100 hover:bg-white dark:hover:bg-white/20'
              }`}
            >
              <Settings className="h-4 w-4" />
            </button>
          </div>
        </div>
      </header>

      {/* Friendly Notification Preview Banner */}
      {reminderBanner && (
        <div className="max-w-3xl w-full mx-auto px-4 pt-4">
          <LiquidGlassCard className="p-4 flex items-center justify-between gap-3 ring-2 ring-[#493052]/35 dark:ring-[#B9A5D6]/45">
            <div className="flex items-start gap-3">
              <Bell className="h-5 w-5 humdam-accent-text shrink-0 mt-0.5" />
              <div>
                <p className="text-xs font-bold humdam-accent-text">{reminderBanner.title}</p>
                <p className="text-xs sm:text-sm font-medium text-slate-900 dark:text-white">
                  {reminderBanner.body}
                </p>
              </div>
            </div>
            <button
              type="button"
              onClick={() => setReminderBanner(null)}
              aria-label="Dismiss reminder"
              className="min-h-[32px] min-w-[32px] rounded-lg flex items-center justify-center text-slate-500"
            >
              <X className="h-4 w-4" />
            </button>
          </LiquidGlassCard>
        </div>
      )}

      <main className="flex-1 w-full max-w-6xl mx-auto px-4 sm:px-6 pt-5 pb-32 md:pb-14">
        {legalSection !== null ? (
          <LegalFeaturesView
            initialSection={legalSection}
            language={language}
            onBack={() => setLegalSection(null)}
          />
        ) : activeHub === 'mood_tracker' && activeTab !== 'settings' ? (
          <MoodTrackerView
            language={language}
            entries={appState.moodEntries ?? []}
            onAddMoodEntry={handleAddMoodEntry}
            onUpdateMoodEntry={handleUpdateMoodEntry}
            onDeleteMoodEntry={handleDeleteMoodEntry}
            onBack={() => setActiveHub(null)}
          />
        ) : activeHub === 'daily_timeline' && activeTab !== 'settings' ? (
          <DailyTimelineView
            language={language}
            moodEntries={appState.moodEntries ?? []}
            diaryEntries={appState.journalEntries}
            exerciseLogs={appState.exerciseLogs}
            exercises={EXERCISES}
            conversations={appState.conversationHistory}
            customEvents={appState.timelineEvents ?? []}
            onAddEvent={handleAddTimelineEvent}
            onUpdateEvent={handleUpdateTimelineEvent}
            onDeleteEvent={handleDeleteTimelineEvent}
            onBack={() => setActiveHub(null)}
          />
        ) : activeHub === 'smart_voice' && activeTab !== 'settings' ? (
          <SmartVoiceDiaryView
            language={language}
            entries={appState.journalEntries}
            onAddEntry={handleAddJournalEntry}
            onUpdateEntry={handleUpdateJournalEntry}
            onDeleteEntry={handleDeleteJournalEntry}
            onBack={() => setActiveHub(null)}
          />
        ) : activeHub === 'weekly_report' && activeTab !== 'settings' ? (
          <WeeklyReportView
            language={language}
            moodEntries={appState.moodEntries ?? []}
            diaryEntries={appState.journalEntries}
            exerciseLogs={appState.exerciseLogs}
            conversations={appState.conversationHistory}
            dailyHabits={appState.dailyHabits}
            timelineEvents={appState.timelineEvents ?? []}
            onBack={() => setActiveHub(null)}
          />
        ) : activeHub === 'trusted_contacts' && activeTab !== 'settings' ? (
          <TrustedContactsView
            language={language}
            contacts={appState.trustedContacts ?? []}
            onAddContact={handleAddTrustedContact}
            onUpdateContact={handleUpdateTrustedContact}
            onDeleteContact={handleDeleteTrustedContact}
            onBack={() => setActiveHub(null)}
          />
        ) : (
          <>
            {activeTab === 'home' && (
              <HomeDashboard
                preferences={preferences}
                quotes={MOTIVATIONAL_QUOTES}
                quotes365={QUOTES_365}
                exercises={EXERCISES}
                favoriteQuoteIds={appState.favoriteQuoteIds}
                readQuoteIds={appState.readQuoteIds}
                todayHabit={todayHabit}
                completedExerciseIdsToday={completedExerciseIdsToday}
                todayMicroWins={todayMicroWins}
                todayCheckIn={todayCheckIn}
                journalCount={appState.journalEntries.length}
                futureLetters={appState.futureLetters}
                conversationHistory={appState.conversationHistory}
                onToggleFavorite={handleToggleFavorite}
                onMarkRead={handleMarkRead}
                onAdjustWater={(delta) =>
                  updateTodayHabit((h) => ({
                    ...h,
                    waterGlasses: Math.max(0, Math.min(20, h.waterGlasses + delta)),
                  }))
                }
                onToggleMeal={(meal) =>
                  updateTodayHabit((h) => ({
                    ...h,
                    mealsDone: { ...h.mealsDone, [meal]: !h.mealsDone[meal] },
                  }))
                }
                onLogPostureRefresh={() =>
                  updateTodayHabit((h) => ({
                    ...h,
                    postureRefreshes: h.postureRefreshes + 1,
                  }))
                }
                onSetEnergyLevel={(level) =>
                  updateTodayHabit((h) => ({ ...h, energyLevel: level }))
                }
                onLogQuickExpression={(card) =>
                  updateTodayHabit((h) => ({
                    ...h,
                    expressionLogs: [
                      { ...card, timestamp: Date.now() },
                      ...h.expressionLogs.slice(0, 9),
                    ],
                  }))
                }
                onToggleMicroWin={handleToggleMicroWin}
                onSelectMood={handleSelectMood}
                onRecordCheckIn={handleRecordCheckIn}
                onPromptShown={handlePromptShown}
                onOpenConversationHistory={() => setShowHistoryDrawer(true)}
                onStartRecommendedExercise={(exerciseId) => {
                  setSelectedExerciseId(exerciseId);
                  setActiveTab('exercises');
                }}
                onNavigateTab={setActiveTab}
                onOpenVoiceRecorder={() => setActiveHub('smart_voice')}
                moodEntriesCount={(appState.moodEntries ?? []).length}
                voiceNotesCount={appState.journalEntries.filter((e) => e.hasVoiceNote).length}
                timelineEventsCount={(appState.timelineEvents ?? []).length}
                trustedContactsCount={(appState.trustedContacts ?? []).length}
                onOpenMoodTracker={() => setActiveHub('mood_tracker')}
                onOpenDailyTimeline={() => setActiveHub('daily_timeline')}
                onOpenSmartVoiceDiary={() => setActiveHub('smart_voice')}
                onOpenWeeklyReport={() => setActiveHub('weekly_report')}
                onOpenTrustedContacts={() => setActiveHub('trusted_contacts')}
              />
            )}

            {activeTab === 'exercises' && (
              <ExerciseView
                language={language}
                selectedDisabilities={preferences.selectedDisabilities}
                exercises={EXERCISES}
                completedExerciseIdsToday={completedExerciseIdsToday}
                initialExerciseId={selectedExerciseId}
                onCompleteExercise={handleCompleteExercise}
              />
            )}

            {activeTab === 'journal' && (
              <JournalVoiceView
                language={language}
                entries={appState.journalEntries}
                openComposerInitially={journalComposerSeed}
                startVoiceImmediately={startVoiceSeed}
                onAddEntry={handleAddJournalEntry}
                onUpdateEntry={handleUpdateJournalEntry}
                onDeleteEntry={handleDeleteJournalEntry}
              />
            )}

            {activeTab === 'capsules' && (
              <FutureLettersView
                language={language}
                letters={appState.futureLetters}
                openComposerInitially={capsuleComposerSeed}
                onAddLetter={handleAddFutureLetter}
                onOpenLetter={handleOpenFutureLetter}
                onDeleteLetter={handleDeleteFutureLetter}
                onToggleReminder={handleToggleFutureLetterReminder}
              />
            )}

            {activeTab === 'settings' && (
              <SettingsBackupView
                appState={appState}
                onUpdatePreferences={updatePreferences}
                onRestoreState={(next) => setAppState(next)}
                onLockNow={() => setIsLocked(true)}
                onResetOnboardingOnly={() => {
                  updatePreferences({ isOnboardingCompleted: false, agreedToRules: false });
                  setActiveTab('home');
                }}
                onFullResetApp={async () => {
                  const fresh = await clearAllOfflineData();
                  setAppState(fresh);
                  setActiveTab('home');
                }}
                onPreviewNotification={handlePreviewNotification}
                onOpenConversationHistory={() => setShowHistoryDrawer(true)}
                onOpenLegalSection={(sec) => setLegalSection(sec)}
              />
            )}
          </>
        )}
      </main>

      {activeTab !== 'settings' && legalSection === null && (
        <LiquidGlassFab
          ariaLabel={language === 'en' ? 'Quick actions' : 'فوری عمل'}
          onClick={() => setShowQuickActionSheet(true)}
          className={`bottom-24 md:bottom-8 ${isRtl ? 'left-5 sm:left-8' : 'right-5 sm:right-8'}`}
        />
      )}

      {showQuickActionSheet && (
        <div
          className="fixed inset-0 z-50 bg-black/75 backdrop-blur-md flex items-end sm:items-center justify-center p-0 sm:p-4"
          onClick={() => setShowQuickActionSheet(false)}
        >
          <LiquidGlassCard className="w-full sm:max-w-lg rounded-t-[28px] rounded-b-none sm:rounded-3xl p-5 sm:p-6 space-y-4">
            <div className="space-y-4" onClick={(e) => e.stopPropagation()}>
              <div className="flex justify-center sm:hidden -mt-1">
                <span
                  aria-hidden="true"
                  className="h-1.5 w-11 rounded-full bg-[#493052]/25 dark:bg-[#B9A5D6]/35"
                />
              </div>

              <div className="flex items-center justify-between gap-3">
                <div className="flex items-center gap-2.5">
                  <HumdamLogoBadge size="sm" />
                  <div>
                    <h2 className="text-base font-bold text-[#302538] dark:text-[#F5F0F7]">
                      {language === 'en' ? 'Quick Actions' : 'فوری عمل'}
                    </h2>
                    <p className="text-[11px] text-[#5C4F66] dark:text-[#C8BED1]">
                      {language === 'en'
                        ? 'Jump straight to any offline companion tool'
                        : 'کسی بھی آف لائن سہولت پر فوراً جائیں'}
                    </p>
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => setShowQuickActionSheet(false)}
                  aria-label="Close"
                  className="min-h-[38px] min-w-[38px] rounded-xl bg-white/60 dark:bg-white/10 border border-[#493052]/15 dark:border-[#B9A5D6]/25 flex items-center justify-center text-[#5C4F66] dark:text-[#C8BED1]"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>

              <div className="grid grid-cols-2 gap-2.5">
                <button
                  type="button"
                  onClick={() => {
                    setActiveHub('mood_tracker');
                    setShowQuickActionSheet(false);
                  }}
                  className="min-h-[60px] p-3.5 rounded-2xl bg-[#F7F4F8]/90 dark:bg-white/8 border border-[#493052]/12 dark:border-[#B9A5D6]/20 hover:humdam-accent-soft flex items-center gap-3 text-start text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] transition-all"
                >
                  <span className="h-9 w-9 rounded-xl humdam-accent-soft border flex items-center justify-center shrink-0">
                    <Smile className="h-4 w-4 humdam-accent-text" />
                  </span>
                  <span className="leading-snug">{language === 'en' ? 'Log Mood' : 'موڈ درج کریں'}</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setActiveHub('daily_timeline');
                    setShowQuickActionSheet(false);
                  }}
                  className="min-h-[60px] p-3.5 rounded-2xl bg-[#F7F4F8]/90 dark:bg-white/8 border border-[#493052]/12 dark:border-[#B9A5D6]/20 hover:humdam-accent-soft flex items-center gap-3 text-start text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] transition-all"
                >
                  <span className="h-9 w-9 rounded-xl humdam-accent-soft border flex items-center justify-center shrink-0">
                    <CalendarClock className="h-4 w-4 humdam-accent-text" />
                  </span>
                  <span className="leading-snug">{language === 'en' ? 'Daily Timeline' : 'ٹائم لائن'}</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setActiveHub('smart_voice');
                    setShowQuickActionSheet(false);
                  }}
                  className="min-h-[60px] p-3.5 rounded-2xl bg-[#F7F4F8]/90 dark:bg-white/8 border border-[#493052]/12 dark:border-[#B9A5D6]/20 hover:humdam-accent-soft flex items-center gap-3 text-start text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] transition-all"
                >
                  <span className="h-9 w-9 rounded-xl humdam-accent-soft border flex items-center justify-center shrink-0">
                    <Mic className="h-4 w-4 humdam-accent-text" />
                  </span>
                  <span className="leading-snug">{language === 'en' ? 'Voice Diary' : 'صوتی ڈائری'}</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setActiveHub('weekly_report');
                    setShowQuickActionSheet(false);
                  }}
                  className="min-h-[60px] p-3.5 rounded-2xl bg-[#F7F4F8]/90 dark:bg-white/8 border border-[#493052]/12 dark:border-[#B9A5D6]/20 hover:humdam-accent-soft flex items-center gap-3 text-start text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] transition-all"
                >
                  <span className="h-9 w-9 rounded-xl humdam-accent-soft border flex items-center justify-center shrink-0">
                    <BarChart3 className="h-4 w-4 humdam-accent-text" />
                  </span>
                  <span className="leading-snug">{language === 'en' ? 'Weekly Report' : 'ہفتہ وار رپورٹ'}</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setActiveHub('trusted_contacts');
                    setShowQuickActionSheet(false);
                  }}
                  className="min-h-[60px] p-3.5 rounded-2xl bg-[#F7F4F8]/90 dark:bg-white/8 border border-[#493052]/12 dark:border-[#B9A5D6]/20 hover:humdam-accent-soft flex items-center gap-3 text-start text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] transition-all"
                >
                  <span className="h-9 w-9 rounded-xl humdam-accent-soft border flex items-center justify-center shrink-0">
                    <PhoneCall className="h-4 w-4 humdam-accent-text" />
                  </span>
                  <span className="leading-snug">{language === 'en' ? 'Trusted Contacts' : 'قابلِ اعتماد رابطے'}</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setActiveHub(null);
                    setActiveTab('exercises');
                    setShowQuickActionSheet(false);
                  }}
                  className="min-h-[60px] p-3.5 rounded-2xl bg-[#F7F4F8]/90 dark:bg-white/8 border border-[#493052]/12 dark:border-[#B9A5D6]/20 hover:humdam-accent-soft flex items-center gap-3 text-start text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] transition-all"
                >
                  <span className="h-9 w-9 rounded-xl humdam-accent-soft border flex items-center justify-center shrink-0">
                    <Accessibility className="h-4 w-4 humdam-accent-text" />
                  </span>
                  <span className="leading-snug">{language === 'en' ? 'Start Exercise' : 'آسان مشق شروع کریں'}</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setActiveHub(null);
                    setJournalComposerSeed(true);
                    setActiveTab('journal');
                    setShowQuickActionSheet(false);
                  }}
                  className="min-h-[60px] p-3.5 rounded-2xl bg-[#F7F4F8]/90 dark:bg-white/8 border border-[#493052]/12 dark:border-[#B9A5D6]/20 hover:humdam-accent-soft flex items-center gap-3 text-start text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] transition-all"
                >
                  <span className="h-9 w-9 rounded-xl humdam-accent-soft border flex items-center justify-center shrink-0">
                    <BookHeart className="h-4 w-4 humdam-accent-text" />
                  </span>
                  <span className="leading-snug">{language === 'en' ? 'Write Diary' : 'ڈائری میں لکھیں'}</span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setActiveHub(null);
                    setCapsuleComposerSeed(true);
                    setActiveTab('capsules');
                    setShowQuickActionSheet(false);
                  }}
                  className="min-h-[60px] p-3.5 rounded-2xl bg-[#F7F4F8]/90 dark:bg-white/8 border border-[#493052]/12 dark:border-[#B9A5D6]/20 hover:humdam-accent-soft flex items-center gap-3 text-start text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] transition-all"
                >
                  <span className="h-9 w-9 rounded-xl humdam-accent-soft border flex items-center justify-center shrink-0">
                    <Mail className="h-4 w-4 humdam-accent-text" />
                  </span>
                  <span className="leading-snug">{language === 'en' ? 'Future Letter' : 'مستقبل کے نام خط'}</span>
                </button>
              </div>
            </div>
          </LiquidGlassCard>
        </div>
      )}

      {ownerModal}

      {/* Conversation History Sheet / Drawer */}
      <ConversationHistoryDrawer
        isOpen={showHistoryDrawer}
        language={language}
        entries={appState.conversationHistory}
        onDeleteEntry={(id) =>
          setAppState((prev) => ({
            ...prev,
            conversationHistory: prev.conversationHistory.filter((item) => item.id !== id),
          }))
        }
        onClearAll={() =>
          setAppState((prev) => ({
            ...prev,
            conversationHistory: [],
          }))
        }
        onClose={() => setShowHistoryDrawer(false)}
      />

      {/* Warm Notification Permission Explainer Modal (First Launch after Onboarding) */}
      {!preferences.notifPermissionPromptShown && !isLocked && (
        <div className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="w-full max-w-md">
            <LiquidGlassCard className="p-6 space-y-4">
              <div className="flex items-start gap-3">
                <Bell className="h-6 w-6 humdam-accent-text shrink-0 mt-0.5" />
                <div className="space-y-1.5">
                  <h2 className="text-lg font-bold text-slate-900 dark:text-white">
                    {language === 'en'
                      ? 'Gentle Offline Check-Ins from Humdam'
                      : 'ہمدم کی پیاری آف لائن یاددہانیاں'}
                  </h2>
                  <p className="text-xs sm:text-sm text-slate-600 dark:text-slate-300 leading-relaxed">
                    {language === 'en'
                      ? 'Humdam can softly check how you are feeling in the Morning, Afternoon, Evening, and Night, plus gentle water & posture reminders — 100% offline with zero internet.'
                      : 'ہمدم صبح، دوپہر، شام اور رات کو آپ کا حال پوچھنے اور پانی و آرام کی پیاری یاددہانی بھیج سکتا ہے — مکمل طور پر آف لائن، بغیر کسی انٹرنیٹ کے۔'}
                  </p>
                </div>
              </div>
              <div className="flex flex-wrap items-center justify-end gap-2.5 pt-2">
                <button
                  type="button"
                  onClick={() => updatePreferences({ notifPermissionPromptShown: true })}
                  className="min-h-[40px] px-4 rounded-xl bg-white/70 dark:bg-white/10 border border-white/80 dark:border-white/20 text-xs font-semibold text-slate-700 dark:text-slate-200"
                >
                  {language === 'en' ? 'Not Now' : 'ابھی نہیں'}
                </button>
                <button
                  type="button"
                  onClick={async () => {
                    updatePreferences({ notifPermissionPromptShown: true });
                    if (typeof window !== 'undefined' && 'Notification' in window) {
                      try {
                        await Notification.requestPermission();
                      } catch {
                        // Browser permission dialog ignored/blocked
                      }
                    }
                  }}
                  className="min-h-[40px] px-4 rounded-xl humdam-accent-btn text-xs font-semibold"
                >
                  {language === 'en' ? 'Continue & Allow' : 'جاری رکھیں اور اجازت دیں'}
                </button>
              </div>
            </LiquidGlassCard>
          </div>
        </div>
      )}

      {/* Mobile Floating Glass Navigation Bar */}
      {activeTab !== 'settings' && legalSection === null && (
        <FloatingGlassNavBar
          items={floatingNavItems}
          activeId={activeHub ? 'home' : activeTab}
          onSelect={(tab) => {
            setLegalSection(null);
            setActiveHub(null);
            setActiveTab(tab);
          }}
        />
      )}
    </div>
  );
}
