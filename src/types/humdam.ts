export type LanguageMode = 'ur' | 'en';

export type ThemePreference = 'light' | 'dark' | 'system';

export type AccentPaletteId =
  | 'cobalt_lime'
  | 'orchid_eggplant'
  | 'sage_burgundy'
  | 'emerald_tangerine'
  | 'navy_coral'
  | 'jet_cherry';

export type EnglishTypographyStyle = 'modern' | 'rounded' | 'editorial';

export type ConversationStyleId = 'friendly' | 'caring' | 'motivational' | 'calm';

export type FontScaleTier = 0.9 | 1 | 1.15 | 1.3;

export type CheckInReplyCategoryId =
  | 'very_good'
  | 'okay'
  | 'not_good'
  | 'worried'
  | 'want_to_talk'
  | 'need_help';

export type DisabilityCategoryId =
  | 'visual'
  | 'physical'
  | 'hearing_speech'
  | 'wheelchair';

export type TimeOfDaySlot = 'morning' | 'afternoon' | 'evening' | 'night';

export type QuoteCategoryId =
  | 'morning'
  | 'self-belief'
  | 'comfort'
  | 'micro-wins'
  | 'humdam-reflections';

export interface MotivationalQuote {
  id: number;
  category: QuoteCategoryId;
  category_title_ur: string;
  category_title_en: string;
  quote_ur: string;
  quote_en: string;
  humdam_comment_ur: string;
  humdam_comment_en: string;
}

export interface Quote365Item {
  day_of_year: number;
  quote_id: number;
  category: QuoteCategoryId;
}

export interface ExerciseItem {
  id: number;
  disability_type: DisabilityCategoryId;
  disability_title_ur: string;
  disability_title_en?: string;
  time_of_day: TimeOfDaySlot | 'anytime';
  title_ur: string;
  title_en: string;
  duration_seconds: number;
  steps_ur: string[];
  steps_en: string[];
  accessibility_cue_ur: string;
  accessibility_cue_en?: string;
  safety_note_ur: string;
  safety_note_en?: string;
}

export interface ConversationHistoryEntry {
  id: string;
  date: string; // YYYY-MM-DD
  timestamp: number;
  period: TimeOfDaySlot;
  replyCategory: CheckInReplyCategoryId;
  userChoiceEn: string;
  userChoiceUr: string;
  userNote?: string;
  humdamReplyEn: string;
  humdamReplyUr: string;
  styleId: ConversationStyleId;
  messageId: string;
  source: 'dashboard' | 'notification';
}

export interface UserPreferences {
  isOnboardingCompleted: boolean;
  selectedDisabilities: DisabilityCategoryId[];
  preferredName: string;
  language: LanguageMode;
  theme: ThemePreference;
  accentPalette: AccentPaletteId;
  englishFont: EnglishTypographyStyle;
  conversationStyle: ConversationStyleId;
  fontScale: FontScaleTier;
  highContrast: boolean;
  reducedMotion: boolean;
  checkInsEnabled: boolean;
  morningCheckInEnabled: boolean;
  afternoonCheckInEnabled: boolean;
  eveningCheckInEnabled: boolean;
  nightCheckInEnabled: boolean;
  morningCheckInTime: string;
  afternoonCheckInTime: string;
  eveningCheckInTime: string;
  nightCheckInTime: string;
  quietHoursEnabled: boolean;
  quietHoursStart: string;
  quietHoursEnd: string;
  notifPermissionPromptShown: boolean;
  morningReminderTime: string;
  eveningReminderTime: string;
  eveningReminderEnabled: boolean;
  waterRemindersEnabled: boolean;
  mealRemindersEnabled: boolean;
  exerciseRemindersEnabled: boolean;
  pinEnabled: boolean;
  pinCode: string; // Legacy migration slot only; always cleared once hashed
  pinHash?: string;
  pinSalt?: string;
  pinRecoveryQuestion?: string;
  pinRecoveryAnswerHash?: string;
  pinRecoveryAnswerSalt?: string;
  pinRecoveryKeyHash?: string;
  pinRecoveryKeySalt?: string;
  agreedToRules: boolean;
  recentPromptIds: string[];
}

export interface DailyHabitLog {
  date: string; // YYYY-MM-DD
  waterGlasses: number;
  waterGoal: number;
  mealsDone: {
    breakfast: boolean;
    lunch: boolean;
    dinner: boolean;
  };
  postureRefreshes: number;
  energyLevel?: 'gentle' | 'steady' | 'resting';
  expressionLogs: {
    id: string;
    labelEn: string;
    labelUr: string;
    timestamp: number;
  }[];
}

export interface MicroWinItem {
  id: string;
  date: string; // YYYY-MM-DD
  titleUr: string;
  titleEn: string;
  completed: boolean;
  isCustom?: boolean;
  createdAt: number;
}

export type MoodId = 'calm' | 'hopeful' | 'tired' | 'heavy' | 'grateful';

export interface DailyCheckIn {
  date: string; // YYYY-MM-DD
  mood: MoodId;
  updatedAt: number;
}

export type Phase2MoodKey = 'happy' | 'calm' | 'normal' | 'sad' | 'stressed' | 'tired';

export interface MoodEntry {
  id: string;
  date: string; // YYYY-MM-DD
  timestamp: number;
  moodKey: Phase2MoodKey;
  note?: string;
}

export interface TimelineEvent {
  id: string;
  date: string; // YYYY-MM-DD
  timestamp: number;
  title: string;
  description?: string;
  category: 'important' | 'custom';
}

export interface TrustedContact {
  id: string;
  name: string;
  phoneNumber: string;
  relationship?: string;
  isPrimary: boolean;
  notes?: string;
  createdAt: number;
}

export interface JournalEntry {
  id: string;
  title: string;
  content: string;
  mood?: MoodId;
  createdAt: number;
  updatedAt: number;
  hasVoiceNote: boolean;
  voiceNoteDurationSec?: number;
  voiceMimeType?: string;
  transcriptNote?: string;
}

export interface FutureLetter {
  id: string;
  title: string;
  content: string;
  createdAt: number;
  unlockDate: string; // YYYY-MM-DD
  openedAt?: number;
  reminderEnabled?: boolean;
}

export interface ExerciseLogItem {
  exerciseId: number;
  date: string; // YYYY-MM-DD
  completedAt: number;
}

export interface HumdamAppState {
  preferences: UserPreferences;
  favoriteQuoteIds: number[];
  readQuoteIds: number[];
  dailyHabits: Record<string, DailyHabitLog>;
  microWins: MicroWinItem[];
  checkIns: DailyCheckIn[];
  conversationHistory: ConversationHistoryEntry[];
  journalEntries: JournalEntry[];
  futureLetters: FutureLetter[];
  exerciseLogs: ExerciseLogItem[];
  moodEntries: MoodEntry[];
  timelineEvents: TimelineEvent[];
  trustedContacts: TrustedContact[];
}
