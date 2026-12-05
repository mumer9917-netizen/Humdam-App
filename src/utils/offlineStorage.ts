import type {
  AccentPaletteId,
  DailyHabitLog,
  FontScaleTier,
  HumdamAppState,
  LanguageMode,
  MicroWinItem,
  UserPreferences,
} from '../types/humdam';
import { SUGGESTED_MICRO_WINS } from '../data/contentCatalog';
import {
  hashSecret,
  normalizeRecoveryAnswer,
  normalizeRecoveryKey,
  verifySecret,
} from './pinSecurity';

function normalizeLanguageMode(raw: unknown): LanguageMode {
  return raw === 'ur' || raw === 'bilingual' ? 'ur' : 'en';
}

export function normalizeFontScale(raw: unknown): FontScaleTier {
  const num = Number(raw);
  if (num === 0.9 || num === 1 || num === 1.15 || num === 1.3) {
    return num;
  }
  return 1;
}

export function hasConfiguredPin(prefs: Partial<UserPreferences>): boolean {
  return (
    Boolean(prefs.pinHash && prefs.pinSalt) ||
    Boolean(prefs.pinCode && /^\d{4}$/.test(prefs.pinCode))
  );
}

export function hasRecoveryConfigured(prefs: Partial<UserPreferences>): boolean {
  const hasQuestion = Boolean(
    prefs.pinRecoveryQuestion?.trim() &&
      prefs.pinRecoveryAnswerHash &&
      prefs.pinRecoveryAnswerSalt
  );
  const hasKey = Boolean(prefs.pinRecoveryKeyHash && prefs.pinRecoveryKeySalt);
  return hasQuestion || hasKey;
}

export function verifyUserPin(prefs: Partial<UserPreferences>, candidate: string): boolean {
  if (!/^\d{4}$/.test(candidate)) return false;
  if (prefs.pinHash && prefs.pinSalt) {
    return verifySecret(candidate, prefs.pinHash, prefs.pinSalt);
  }
  return Boolean(prefs.pinCode && prefs.pinCode === candidate);
}

export function verifyUserRecoveryAnswer(
  prefs: Partial<UserPreferences>,
  candidateAnswer: string
): boolean {
  const norm = normalizeRecoveryAnswer(candidateAnswer);
  if (!norm || !prefs.pinRecoveryAnswerHash || !prefs.pinRecoveryAnswerSalt) return false;
  return verifySecret(norm, prefs.pinRecoveryAnswerHash, prefs.pinRecoveryAnswerSalt);
}

export function verifyUserRecoveryKey(
  prefs: Partial<UserPreferences>,
  candidateKey: string
): boolean {
  const norm = normalizeRecoveryKey(candidateKey);
  if (!norm || !prefs.pinRecoveryKeyHash || !prefs.pinRecoveryKeySalt) return false;
  return verifySecret(norm, prefs.pinRecoveryKeyHash, prefs.pinRecoveryKeySalt);
}

function normalizeAccentPalette(raw: unknown): AccentPaletteId {
  if (
    raw === 'cobalt_lime' ||
    raw === 'orchid_eggplant' ||
    raw === 'sage_burgundy' ||
    raw === 'emerald_tangerine' ||
    raw === 'navy_coral' ||
    raw === 'jet_cherry'
  ) {
    return raw;
  }
  return 'cobalt_lime';
}

export function migrateLegacyPinPreferences(prefs: UserPreferences): UserPreferences {
  const normalizedScale = normalizeFontScale(prefs.fontScale);
  const normalizedLang = normalizeLanguageMode(prefs.language);
  const normalizedAccent = normalizeAccentPalette(prefs.accentPalette);
  let next: UserPreferences = {
    ...prefs,
    language: normalizedLang,
    accentPalette: normalizedAccent,
    fontScale: normalizedScale,
    highContrast: Boolean(prefs.highContrast),
    reducedMotion: Boolean(prefs.reducedMotion),
  };

  if (next.pinCode && /^\d{4}$/.test(next.pinCode) && (!next.pinHash || !next.pinSalt)) {
    const hashed = hashSecret(next.pinCode);
    next = {
      ...next,
      pinHash: hashed.hash,
      pinSalt: hashed.salt,
      pinCode: '',
    };
  } else if (next.pinCode) {
    next = { ...next, pinCode: '' };
  }
  return next;
}

const STORAGE_KEY = 'humdam_self_care_state_v3';
const LEGACY_KEYS = ['humdam_self_care_state_v2', 'humdam_self_care_state_v1'];
const DB_NAME = 'humdam_self_care_db';
const DB_VERSION = 1;
const VOICE_STORE = 'voice_notes';

export function getTodayKey(date = new Date()): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function createDefaultHabitForDate(dateKey: string): DailyHabitLog {
  return {
    date: dateKey,
    waterGlasses: 0,
    waterGoal: 8,
    mealsDone: {
      breakfast: false,
      lunch: false,
      dinner: false,
    },
    postureRefreshes: 0,
    energyLevel: 'steady',
    expressionLogs: [],
  };
}

export function createInitialMicroWinsForDate(dateKey: string): MicroWinItem[] {
  return SUGGESTED_MICRO_WINS.map((item, idx) => ({
    id: `win-${dateKey}-${idx}`,
    date: dateKey,
    titleUr: item.titleUr,
    titleEn: item.titleEn,
    completed: false,
    isCustom: false,
    createdAt: Date.now() + idx,
  }));
}

export function createDefaultState(): HumdamAppState {
  const today = getTodayKey();
  return {
    preferences: {
      isOnboardingCompleted: false,
      selectedDisabilities: ['wheelchair'],
      preferredName: '',
      // First launch starts in English cleanly
      language: 'en',
      theme: 'system',
      accentPalette: 'cobalt_lime',
      englishFont: 'modern',
      conversationStyle: 'friendly',
      fontScale: 1,
      highContrast: false,
      reducedMotion: false,
      checkInsEnabled: true,
      morningCheckInEnabled: true,
      afternoonCheckInEnabled: true,
      eveningCheckInEnabled: true,
      nightCheckInEnabled: true,
      morningCheckInTime: '09:00',
      afternoonCheckInTime: '14:00',
      eveningCheckInTime: '18:30',
      nightCheckInTime: '21:30',
      quietHoursEnabled: false,
      quietHoursStart: '22:30',
      quietHoursEnd: '07:00',
      notifPermissionPromptShown: false,
      morningReminderTime: '09:00',
      eveningReminderTime: '18:30',
      eveningReminderEnabled: true,
      waterRemindersEnabled: true,
      mealRemindersEnabled: true,
      exerciseRemindersEnabled: true,
      pinEnabled: false,
      pinCode: '',
      agreedToRules: false,
      recentPromptIds: [],
    },
    favoriteQuoteIds: [],
    readQuoteIds: [],
    dailyHabits: {
      [today]: createDefaultHabitForDate(today),
    },
    microWins: createInitialMicroWinsForDate(today),
    checkIns: [],
    conversationHistory: [],
    journalEntries: [],
    futureLetters: [],
    exerciseLogs: [],
    moodEntries: [],
    timelineEvents: [],
    trustedContacts: [],
  };
}

export function loadAppState(): HumdamAppState {
  try {
    let raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      for (const key of LEGACY_KEYS) {
        const found = localStorage.getItem(key);
        if (found) {
          raw = found;
          break;
        }
      }
    }
    if (!raw) {
      return createDefaultState();
    }
    const parsed = JSON.parse(raw) as Partial<HumdamAppState>;
    const base = createDefaultState();
    const today = getTodayKey();
    const habits = parsed.dailyHabits && typeof parsed.dailyHabits === 'object' ? parsed.dailyHabits : {};
    if (!habits[today]) {
      habits[today] = createDefaultHabitForDate(today);
    }
    const mergedPrefs = migrateLegacyPinPreferences({
      ...base.preferences,
      ...(parsed.preferences ?? {}),
    });
    return {
      preferences: mergedPrefs,
      favoriteQuoteIds: Array.isArray(parsed.favoriteQuoteIds) ? parsed.favoriteQuoteIds : [],
      readQuoteIds: Array.isArray(parsed.readQuoteIds) ? parsed.readQuoteIds : [],
      dailyHabits: habits,
      microWins: Array.isArray(parsed.microWins) ? parsed.microWins : base.microWins,
      checkIns: Array.isArray(parsed.checkIns) ? parsed.checkIns : [],
      conversationHistory: Array.isArray(parsed.conversationHistory) ? parsed.conversationHistory : [],
      journalEntries: Array.isArray(parsed.journalEntries) ? parsed.journalEntries : [],
      futureLetters: Array.isArray(parsed.futureLetters) ? parsed.futureLetters : [],
      exerciseLogs: Array.isArray(parsed.exerciseLogs) ? parsed.exerciseLogs : [],
      moodEntries: Array.isArray(parsed.moodEntries) ? parsed.moodEntries : [],
      timelineEvents: Array.isArray(parsed.timelineEvents) ? parsed.timelineEvents : [],
      trustedContacts: Array.isArray(parsed.trustedContacts) ? parsed.trustedContacts : [],
    };
  } catch {
    return createDefaultState();
  }
}

export function saveAppState(state: HumdamAppState): void {
  try {
    const sanitized: HumdamAppState = {
      ...state,
      preferences: migrateLegacyPinPreferences(state.preferences),
    };
    localStorage.setItem(STORAGE_KEY, JSON.stringify(sanitized));
  } catch {
    // Storage quota fallback silently ignored
  }
}

export async function clearAllOfflineData(): Promise<HumdamAppState> {
  try {
    localStorage.removeItem(STORAGE_KEY);
    for (const k of LEGACY_KEYS) localStorage.removeItem(k);
    if (typeof indexedDB !== 'undefined') {
      await new Promise<void>((resolve) => {
        const req = indexedDB.deleteDatabase(DB_NAME);
        req.onsuccess = () => resolve();
        req.onerror = () => resolve();
        req.onblocked = () => resolve();
      });
    }
  } catch {
    // ignore
  }
  const fresh = createDefaultState();
  saveAppState(fresh);
  return fresh;
}

function openVoiceDb(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    if (typeof indexedDB === 'undefined') {
      reject(new Error('IndexedDB unavailable'));
      return;
    }
    const request = indexedDB.open(DB_NAME, DB_VERSION);
    request.onupgradeneeded = () => {
      const db = request.result;
      if (!db.objectStoreNames.contains(VOICE_STORE)) {
        db.createObjectStore(VOICE_STORE);
      }
    };
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });
}

export async function saveVoiceBlob(entryId: string, blob: Blob): Promise<void> {
  const db = await openVoiceDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(VOICE_STORE, 'readwrite');
    const store = tx.objectStore(VOICE_STORE);
    store.put(blob, entryId);
    tx.oncomplete = () => {
      db.close();
      resolve();
    };
    tx.onerror = () => {
      db.close();
      reject(tx.error);
    };
  });
}

export async function getVoiceBlob(entryId: string): Promise<Blob | null> {
  try {
    const db = await openVoiceDb();
    return await new Promise((resolve, reject) => {
      const tx = db.transaction(VOICE_STORE, 'readonly');
      const store = tx.objectStore(VOICE_STORE);
      const req = store.get(entryId);
      req.onsuccess = () => {
        db.close();
        resolve((req.result as Blob | undefined) ?? null);
      };
      req.onerror = () => {
        db.close();
        reject(req.error);
      };
    });
  } catch {
    return null;
  }
}

export async function deleteVoiceBlob(entryId: string): Promise<void> {
  try {
    const db = await openVoiceDb();
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction(VOICE_STORE, 'readwrite');
      const store = tx.objectStore(VOICE_STORE);
      store.delete(entryId);
      tx.oncomplete = () => {
        db.close();
        resolve();
      };
      tx.onerror = () => {
        db.close();
        reject(tx.error);
      };
    });
  } catch {
    // ignore
  }
}

async function blobToBase64(blob: Blob): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onloadend = () => resolve(typeof reader.result === 'string' ? reader.result : '');
    reader.onerror = () => reject(reader.error);
    reader.readAsDataURL(blob);
  });
}

async function base64ToBlob(dataUrl: string): Promise<Blob> {
  const res = await fetch(dataUrl);
  return res.blob();
}

export interface HumdamBackupBundle {
  app: 'Humdam';
  schemaVersion: number;
  exportedAt: string;
  state: HumdamAppState;
  voiceNotesBase64: Record<string, string>;
}

export interface BackupPreviewSummary {
  schemaVersion: number;
  exportedAt: string;
  diaryCount: number;
  capsuleCount: number;
  voiceNotesCount: number;
  conversationCount: number;
  moodEntriesCount: number;
  timelineEventsCount: number;
  trustedContactsCount: number;
  bundle: HumdamBackupBundle;
}

export function parseBackupPreview(rawText: string): BackupPreviewSummary {
  const parsed = JSON.parse(rawText) as HumdamBackupBundle;
  if (!parsed || parsed.app !== 'Humdam' || !parsed.state) {
    throw new Error('Invalid Humdam backup file');
  }
  const diaryCount = Array.isArray(parsed.state.journalEntries)
    ? parsed.state.journalEntries.length
    : 0;
  const capsuleCount = Array.isArray(parsed.state.futureLetters)
    ? parsed.state.futureLetters.length
    : 0;
  const voiceNotesCount =
    parsed.voiceNotesBase64 && typeof parsed.voiceNotesBase64 === 'object'
      ? Object.keys(parsed.voiceNotesBase64).length
      : 0;
  const conversationCount = Array.isArray(parsed.state.conversationHistory)
    ? parsed.state.conversationHistory.length
    : 0;
  const moodEntriesCount = Array.isArray(parsed.state.moodEntries)
    ? parsed.state.moodEntries.length
    : 0;
  const timelineEventsCount = Array.isArray(parsed.state.timelineEvents)
    ? parsed.state.timelineEvents.length
    : 0;
  const trustedContactsCount = Array.isArray(parsed.state.trustedContacts)
    ? parsed.state.trustedContacts.length
    : 0;

  return {
    schemaVersion: Number(parsed.schemaVersion) || 5,
    exportedAt: parsed.exportedAt || '',
    diaryCount,
    capsuleCount,
    voiceNotesCount,
    conversationCount,
    moodEntriesCount,
    timelineEventsCount,
    trustedContactsCount,
    bundle: parsed,
  };
}

export async function createOfflineBackupBundle(state: HumdamAppState): Promise<HumdamBackupBundle> {
  const sanitizedState: HumdamAppState = {
    ...state,
    preferences: migrateLegacyPinPreferences(state.preferences),
  };
  const voiceNotesBase64: Record<string, string> = {};
  for (const entry of sanitizedState.journalEntries) {
    if (entry.hasVoiceNote) {
      const blob = await getVoiceBlob(entry.id);
      if (blob) {
        voiceNotesBase64[entry.id] = await blobToBase64(blob);
      }
    }
  }
  return {
    app: 'Humdam',
    schemaVersion: 7,
    exportedAt: new Date().toISOString(),
    state: sanitizedState,
    voiceNotesBase64,
  };
}

export async function restoreOfflineBackupBundle(
  bundle: HumdamBackupBundle,
  options: { mergeWithExisting?: boolean; currentState?: HumdamAppState } = {}
): Promise<HumdamAppState> {
  if (!bundle || bundle.app !== 'Humdam' || !bundle.state) {
    throw new Error('Invalid Humdam backup file');
  }
  const { mergeWithExisting = false, currentState } = options;
  const base = createDefaultState();
  const incomingPrefs = migrateLegacyPinPreferences({
    ...base.preferences,
    ...(bundle.state.preferences ?? {}),
  });

  const incomingJournal = Array.isArray(bundle.state.journalEntries)
    ? bundle.state.journalEntries
    : [];
  const incomingLetters = Array.isArray(bundle.state.futureLetters)
    ? bundle.state.futureLetters
    : [];
  const incomingWins = Array.isArray(bundle.state.microWins) ? bundle.state.microWins : [];
  const incomingCheckIns = Array.isArray(bundle.state.checkIns) ? bundle.state.checkIns : [];
  const incomingConv = Array.isArray(bundle.state.conversationHistory)
    ? bundle.state.conversationHistory
    : [];
  const incomingExercises = Array.isArray(bundle.state.exerciseLogs)
    ? bundle.state.exerciseLogs
    : [];
  const incomingMoodEntries = Array.isArray(bundle.state.moodEntries)
    ? bundle.state.moodEntries
    : [];
  const incomingTimelineEvents = Array.isArray(bundle.state.timelineEvents)
    ? bundle.state.timelineEvents
    : [];
  const incomingTrustedContacts = Array.isArray(bundle.state.trustedContacts)
    ? bundle.state.trustedContacts
    : [];
  const incomingFavs = Array.isArray(bundle.state.favoriteQuoteIds)
    ? bundle.state.favoriteQuoteIds
    : [];
  const incomingReads = Array.isArray(bundle.state.readQuoteIds) ? bundle.state.readQuoteIds : [];
  const incomingHabits =
    bundle.state.dailyHabits && typeof bundle.state.dailyHabits === 'object'
      ? bundle.state.dailyHabits
      : base.dailyHabits;

  let nextState: HumdamAppState;
  if (mergeWithExisting && currentState) {
    const mergeById = <T extends { id: string }>(existing: T[], incoming: T[]): T[] => {
      const seen = new Set(existing.map((i) => i.id));
      return [...incoming.filter((i) => !seen.has(i.id)), ...existing];
    };
    const mergedHabits = { ...incomingHabits, ...currentState.dailyHabits };
    const mergedCheckIns = [
      ...currentState.checkIns,
      ...incomingCheckIns.filter((ci) => !currentState.checkIns.some((e) => e.date === ci.date)),
    ];
    const exSeen = new Set(
      currentState.exerciseLogs.map((l) => `${l.exerciseId}-${l.date}-${l.completedAt}`)
    );
    const mergedExercises = [
      ...currentState.exerciseLogs,
      ...incomingExercises.filter(
        (l) => !exSeen.has(`${l.exerciseId}-${l.date}-${l.completedAt}`)
      ),
    ];

    nextState = {
      preferences: {
        ...incomingPrefs,
        ...currentState.preferences,
        pinEnabled: currentState.preferences.pinEnabled || incomingPrefs.pinEnabled,
      },
      favoriteQuoteIds: Array.from(
        new Set([...currentState.favoriteQuoteIds, ...incomingFavs])
      ),
      readQuoteIds: Array.from(new Set([...currentState.readQuoteIds, ...incomingReads])),
      dailyHabits: mergedHabits,
      microWins: mergeById(currentState.microWins, incomingWins),
      checkIns: mergedCheckIns,
      conversationHistory: mergeById(currentState.conversationHistory, incomingConv),
      journalEntries: mergeById(currentState.journalEntries, incomingJournal),
      futureLetters: mergeById(currentState.futureLetters, incomingLetters),
      exerciseLogs: mergedExercises,
      moodEntries: mergeById(currentState.moodEntries ?? [], incomingMoodEntries),
      timelineEvents: mergeById(currentState.timelineEvents ?? [], incomingTimelineEvents),
      trustedContacts: mergeById(currentState.trustedContacts ?? [], incomingTrustedContacts),
    };
  } else {
    nextState = {
      preferences: incomingPrefs,
      favoriteQuoteIds: incomingFavs,
      readQuoteIds: incomingReads,
      dailyHabits: incomingHabits,
      microWins: incomingWins,
      checkIns: incomingCheckIns,
      conversationHistory: incomingConv,
      journalEntries: incomingJournal,
      futureLetters: incomingLetters,
      exerciseLogs: incomingExercises,
      moodEntries: incomingMoodEntries,
      timelineEvents: incomingTimelineEvents,
      trustedContacts: incomingTrustedContacts,
    };
  }

  saveAppState(nextState);
  if (bundle.voiceNotesBase64) {
    for (const [id, dataUrl] of Object.entries(bundle.voiceNotesBase64)) {
      if (dataUrl.startsWith('data:')) {
        const blob = await base64ToBlob(dataUrl);
        await saveVoiceBlob(id, blob);
      }
    }
  }
  return nextState;
}

export function formatReadableDate(timestampOrIso: number | string, lang: LanguageMode): string {
  const date = typeof timestampOrIso === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(timestampOrIso)
    ? new Date(`${timestampOrIso}T12:00:00`)
    : new Date(timestampOrIso);

  if (lang === 'ur') {
    return date.toLocaleDateString('ur-PK', { year: 'numeric', month: 'short', day: 'numeric' });
  }
  return date.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
}

export function daysUntilUnlock(unlockDateStr: string): number {
  const today = new Date(`${getTodayKey()}T00:00:00`);
  const unlock = new Date(`${unlockDateStr}T00:00:00`);
  const diffMs = unlock.getTime() - today.getTime();
  return Math.ceil(diffMs / (1000 * 60 * 60 * 24));
}

export function countdownPartsUntilUnlock(unlockDateStr: string): {
  days: number;
  hours: number;
  mins: number;
  isUnlocked: boolean;
} {
  const now = new Date();
  const target = new Date(`${unlockDateStr}T00:00:00`);
  const diffMs = target.getTime() - now.getTime();
  if (diffMs <= 0) {
    return { days: 0, hours: 0, mins: 0, isUnlocked: true };
  }
  const totalMins = Math.floor(diffMs / 60000);
  const days = Math.floor(totalMins / (60 * 24));
  const hours = Math.floor((totalMins % (60 * 24)) / 60);
  const mins = totalMins % 60;
  return { days, hours, mins, isUnlocked: false };
}

export function addDaysToToday(days: number): string {
  const d = new Date();
  d.setDate(d.getDate() + days);
  return getTodayKey(d);
}
