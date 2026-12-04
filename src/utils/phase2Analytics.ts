import type {
  ConversationHistoryEntry,
  DailyHabitLog,
  ExerciseItem,
  ExerciseLogItem,
  JournalEntry,
  MoodEntry,
  Phase2MoodKey,
  TimelineEvent,
} from '../types/humdam';

export interface Phase2MoodMeta {
  key: Phase2MoodKey;
  labelEn: string;
  labelUr: string;
  score: number;
  colorHex: string;
}

export const PHASE2_MOOD_OPTIONS: Phase2MoodMeta[] = [
  { key: 'happy', labelEn: 'Happy', labelUr: 'خوش', score: 6, colorHex: '#3E8E6E' },
  { key: 'calm', labelEn: 'Calm', labelUr: 'پرسکون', score: 5, colorHex: '#7BA891' },
  { key: 'normal', labelEn: 'Normal', labelUr: 'معمول کے مطابق', score: 4, colorHex: '#8A7A99' },
  { key: 'tired', labelEn: 'Tired', labelUr: 'تھکا ہوا', score: 3, colorHex: '#D49A42' },
  { key: 'sad', labelEn: 'Sad', labelUr: 'اداس', score: 2, colorHex: '#957EB8' },
  { key: 'stressed', labelEn: 'Stressed', labelUr: 'دباؤ میں', score: 1, colorHex: '#CA6652' },
];

export function findMoodMeta(key: Phase2MoodKey): Phase2MoodMeta {
  return PHASE2_MOOD_OPTIONS.find((m) => m.key === key) ?? PHASE2_MOOD_OPTIONS[2];
}

export interface OfficialEmergencyService {
  id: string;
  number: string;
  titleEn: string;
  titleUr: string;
  descriptionEn: string;
  descriptionUr: string;
}

export const OFFICIAL_EMERGENCY_SERVICES: OfficialEmergencyService[] = [
  {
    id: 'rescue_1122',
    number: '1122',
    titleEn: 'Rescue 1122 (Medical & Fire)',
    titleUr: 'ریسکیو 1122 (ایمرجنسی و طبی مدد)',
    descriptionEn: 'Official emergency medical and rescue helpline in Pakistan.',
    descriptionUr: 'پاکستان میں سرکاری ایمرجنسی میڈیکل اور ریسکیو سروس۔',
  },
  {
    id: 'police_15',
    number: '15',
    titleEn: 'Police Helpline 15',
    titleUr: 'پولیس ہیلپ لائن 15',
    descriptionEn: 'Official emergency police assistance.',
    descriptionUr: 'فوری حفاظتی اور پولیس امداد کے لیے سرکاری نمبر۔',
  },
  {
    id: 'edhi_115',
    number: '115',
    titleEn: 'Edhi Ambulance 115',
    titleUr: 'ایدھی ایمبولینس 115',
    descriptionEn: '24/7 ambulance and humanitarian support.',
    descriptionUr: 'چوبیس گھنٹے ایمبولینس اور فلاحی مدد۔',
  },
];

export function formatDateKey(date: Date): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function addDaysToDateKey(dateKey: string, deltaDays: number): string {
  const base = new Date(`${dateKey}T12:00:00`);
  base.setDate(base.getDate() + deltaDays);
  return formatDateKey(base);
}

export function formatEpochTime(timestamp: number): string {
  const d = new Date(timestamp);
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
}

export function combineDateAndTimeEpoch(dateKey: string, hour: number, minute: number): number {
  const d = new Date(`${dateKey}T00:00:00`);
  d.setHours(hour, minute, 0, 0);
  return d.getTime();
}

export function normalizePhoneInput(raw: string): string {
  const trimmed = raw.trim();
  const hasLeadingPlus = trimmed.startsWith('+');
  const digits = trimmed.replace(/\D/g, '');
  return hasLeadingPlus && digits.length > 0 ? `+${digits}` : digits;
}

export function isValidTrustedPhone(phone: string): boolean {
  const digits = phone.replace(/\D/g, '');
  return digits.length >= 3 && digits.length <= 16;
}

export interface MoodDailyTrendPoint {
  date: string;
  count: number;
  averageScore: number | null;
  dominantMood: Phase2MoodKey | null;
}

export interface MoodTrendSummary {
  totalEntries: number;
  points: MoodDailyTrendPoint[];
  distribution: Record<Phase2MoodKey, number>;
  dominantMood: Phase2MoodKey | null;
  averageScore: number | null;
}

export function computeMoodTrends(
  entries: MoodEntry[],
  endDate: string,
  days: number
): MoodTrendSummary {
  const startDate = addDaysToDateKey(endDate, -(days - 1));
  const filtered = entries.filter((e) => e.date >= startDate && e.date <= endDate);

  const dist: Record<Phase2MoodKey, number> = {
    happy: 0,
    calm: 0,
    normal: 0,
    sad: 0,
    stressed: 0,
    tired: 0,
  };
  let scoreSum = 0;
  for (const e of filtered) {
    dist[e.moodKey] = (dist[e.moodKey] ?? 0) + 1;
    scoreSum += findMoodMeta(e.moodKey).score;
  }

  const byDate: Record<string, MoodEntry[]> = {};
  for (const e of filtered) {
    if (!byDate[e.date]) byDate[e.date] = [];
    byDate[e.date].push(e);
  }

  const points: MoodDailyTrendPoint[] = [];
  for (let offset = days - 1; offset >= 0; offset--) {
    const dk = addDaysToDateKey(endDate, -offset);
    const dayItems = byDate[dk] ?? [];
    if (dayItems.length === 0) {
      points.push({ date: dk, count: 0, averageScore: null, dominantMood: null });
    } else {
      const avg =
        dayItems.reduce((acc, item) => acc + findMoodMeta(item.moodKey).score, 0) /
        dayItems.length;
      const counts = new Map<Phase2MoodKey, number>();
      for (const item of dayItems) {
        counts.set(item.moodKey, (counts.get(item.moodKey) ?? 0) + 1);
      }
      let dom: Phase2MoodKey | null = null;
      let maxCount = -1;
      for (const [k, c] of counts.entries()) {
        if (c > maxCount) {
          maxCount = c;
          dom = k;
        }
      }
      points.push({
        date: dk,
        count: dayItems.length,
        averageScore: avg,
        dominantMood: dom,
      });
    }
  }

  let dominantMood: Phase2MoodKey | null = null;
  let maxDist = 0;
  for (const opt of PHASE2_MOOD_OPTIONS) {
    if (dist[opt.key] > maxDist) {
      maxDist = dist[opt.key];
      dominantMood = opt.key;
    }
  }

  return {
    totalEntries: filtered.length,
    points,
    distribution: dist,
    dominantMood,
    averageScore: filtered.length > 0 ? scoreSum / filtered.length : null,
  };
}

export type UnifiedTimelineItemType =
  | 'mood'
  | 'diary'
  | 'voice'
  | 'exercise'
  | 'checkin'
  | 'important_event'
  | 'custom_event';

export interface UnifiedTimelineItem {
  id: string;
  sourceId: string;
  date: string;
  timestamp: number;
  type: UnifiedTimelineItemType;
  titleEn: string;
  titleUr: string;
  subtitleEn: string;
  subtitleUr: string;
  isEditable: boolean;
}

export function buildDailyTimeline(params: {
  dateKey: string;
  moodEntries: MoodEntry[];
  diaryEntries: JournalEntry[];
  exerciseLogs: ExerciseLogItem[];
  exercises: ExerciseItem[];
  conversations: ConversationHistoryEntry[];
  customEvents: TimelineEvent[];
}): UnifiedTimelineItem[] {
  const {
    dateKey,
    moodEntries,
    diaryEntries,
    exerciseLogs,
    exercises,
    conversations,
    customEvents,
  } = params;
  const exerciseMap = new Map<number, ExerciseItem>(exercises.map((e) => [e.id, e]));
  const items: UnifiedTimelineItem[] = [];

  for (const m of moodEntries) {
    if (m.date !== dateKey) continue;
    const meta = findMoodMeta(m.moodKey);
    items.push({
      id: `mood:${m.id}`,
      sourceId: m.id,
      date: m.date,
      timestamp: m.timestamp,
      type: 'mood',
      titleEn: `Mood: ${meta.labelEn}`,
      titleUr: `موڈ: ${meta.labelUr}`,
      subtitleEn: m.note?.trim() || 'Logged daily mood reflection',
      subtitleUr: m.note?.trim() || 'روزانہ موڈ درج کیا گیا',
      isEditable: false,
    });
  }

  for (const d of diaryEntries) {
    const entryDate = formatDateKey(new Date(d.createdAt));
    if (entryDate !== dateKey) continue;
    const isVoice = d.hasVoiceNote;
    const trimmedContent = d.content.trim();
    const preview = trimmedContent || d.transcriptNote?.trim() || '';
    items.push({
      id: `diary:${d.id}`,
      sourceId: d.id,
      date: entryDate,
      timestamp: d.createdAt,
      type: isVoice ? 'voice' : 'diary',
      titleEn:
        d.title.trim() || (isVoice ? 'Voice Diary Recording' : 'Diary Reflection'),
      titleUr: d.title.trim() || (isVoice ? 'صوتی ڈائری' : 'ذاتی ڈائری'),
      subtitleEn: preview || (isVoice ? 'Private local voice note' : 'Saved diary note'),
      subtitleUr: preview || (isVoice ? 'محفوظ صوتی پیغام' : 'ذاتی تحریر محفوظ'),
      isEditable: false,
    });
  }

  for (const ex of exerciseLogs) {
    if (ex.date !== dateKey) continue;
    const info = exerciseMap.get(ex.exerciseId);
    items.push({
      id: `exercise:${ex.exerciseId}:${ex.completedAt}`,
      sourceId: String(ex.exerciseId),
      date: ex.date,
      timestamp: ex.completedAt,
      type: 'exercise',
      titleEn: info?.title_en || 'Adaptive Exercise Completed',
      titleUr: info?.title_ur || 'موزوں مشق مکمل کی گئی',
      subtitleEn: 'Completed guided wellness exercise',
      subtitleUr: 'مشق کامیابی سے مکمل ہوئی',
      isEditable: false,
    });
  }

  for (const conv of conversations) {
    if (conv.date !== dateKey) continue;
    items.push({
      id: `conv:${conv.id}`,
      sourceId: conv.id,
      date: conv.date,
      timestamp: conv.timestamp,
      type: 'checkin',
      titleEn: `Check-In · ${conv.userChoiceEn}`,
      titleUr: `روزانہ حال · ${conv.userChoiceUr}`,
      subtitleEn: conv.userNote?.trim() || conv.humdamReplyEn,
      subtitleUr: conv.userNote?.trim() || conv.humdamReplyUr,
      isEditable: false,
    });
  }

  for (const ev of customEvents) {
    if (ev.date !== dateKey) continue;
    const isImportant = ev.category === 'important';
    items.push({
      id: `event:${ev.id}`,
      sourceId: ev.id,
      date: ev.date,
      timestamp: ev.timestamp,
      type: isImportant ? 'important_event' : 'custom_event',
      titleEn: ev.title,
      titleUr: ev.title,
      subtitleEn:
        ev.description?.trim() || (isImportant ? 'Important milestone' : 'Personal event'),
      subtitleUr:
        ev.description?.trim() || (isImportant ? 'اہم واقعہ' : 'ذاتی سرگرمی'),
      isEditable: true,
    });
  }

  return items.sort((a, b) => a.timestamp - b.timestamp);
}

export interface DailyReportRow {
  date: string;
  moodCount: number;
  dominantMood: Phase2MoodKey | null;
  diaryAndVoiceCount: number;
  exerciseCount: number;
  checkInCount: number;
  waterGlasses: number;
  mealsDone: number;
}

export interface WeeklyProgressReport {
  weekStartDate: string;
  weekEndDate: string;
  hasSufficientData: boolean;
  totalMoodEntries: number;
  dominantMood: Phase2MoodKey | null;
  averageMoodScore: number | null;
  moodDistribution: Record<Phase2MoodKey, number>;
  diaryEntriesCount: number;
  voiceDiaryCount: number;
  exercisesCompletedCount: number;
  dailyCheckInsCount: number;
  importantEventsCount: number;
  activeDaysCount: number;
  averageWaterGlasses: number;
  totalMealsLogged: number;
  dailyBreakdown: DailyReportRow[];
}

export function getMondayStartOfWeek(dateKey: string): string {
  const d = new Date(`${dateKey}T12:00:00`);
  const day = d.getDay(); // 0=Sun..6=Sat
  const diffToMon = day === 0 ? -6 : 1 - day;
  d.setDate(d.getDate() + diffToMon);
  return formatDateKey(d);
}

export function availableWeekStarts(todayDateKey: string, count = 8): string[] {
  const currentMonday = getMondayStartOfWeek(todayDateKey);
  const res: string[] = [];
  for (let i = 0; i < count; i++) {
    res.push(addDaysToDateKey(currentMonday, -7 * i));
  }
  return res;
}

export function computeWeeklyReport(params: {
  weekStartDate: string;
  moodEntries: MoodEntry[];
  diaryEntries: JournalEntry[];
  exerciseLogs: ExerciseLogItem[];
  conversations: ConversationHistoryEntry[];
  dailyHabits: Record<string, DailyHabitLog>;
  timelineEvents: TimelineEvent[];
}): WeeklyProgressReport {
  const {
    weekStartDate,
    moodEntries,
    diaryEntries,
    exerciseLogs,
    conversations,
    dailyHabits,
    timelineEvents,
  } = params;
  const weekDates = Array.from({ length: 7 }, (_, i) => addDaysToDateKey(weekStartDate, i));
  const weekDateSet = new Set(weekDates);
  const weekEndDate = weekDates[6];

  const weekMoods = moodEntries.filter((m) => weekDateSet.has(m.date));
  const weekDiary = diaryEntries.filter((d) =>
    weekDateSet.has(formatDateKey(new Date(d.createdAt)))
  );
  const weekExercises = exerciseLogs.filter((e) => weekDateSet.has(e.date));
  const weekConvs = conversations.filter((c) => weekDateSet.has(c.date));
  const weekEvents = timelineEvents.filter((ev) => weekDateSet.has(ev.date));
  const weekHabits = Object.values(dailyHabits).filter((h) => weekDateSet.has(h.date));

  const habitMap = new Map<string, DailyHabitLog>(weekHabits.map((h) => [h.date, h]));

  const dist: Record<Phase2MoodKey, number> = {
    happy: 0,
    calm: 0,
    normal: 0,
    sad: 0,
    stressed: 0,
    tired: 0,
  };
  let scoreSum = 0;
  for (const m of weekMoods) {
    dist[m.moodKey] = (dist[m.moodKey] ?? 0) + 1;
    scoreSum += findMoodMeta(m.moodKey).score;
  }

  let dominantMood: Phase2MoodKey | null = null;
  let maxCount = 0;
  for (const opt of PHASE2_MOOD_OPTIONS) {
    if (dist[opt.key] > maxCount) {
      maxCount = dist[opt.key];
      dominantMood = opt.key;
    }
  }

  const dailyBreakdown: DailyReportRow[] = weekDates.map((date) => {
    const dayMoods = weekMoods.filter((m) => m.date === date);
    const dayDiary = weekDiary.filter((d) => formatDateKey(new Date(d.createdAt)) === date);
    const dayEx = weekExercises.filter((e) => e.date === date);
    const dayConv = weekConvs.filter((c) => c.date === date);
    const habit = habitMap.get(date);
    const mealsDone = habit
      ? Number(habit.mealsDone.breakfast) +
        Number(habit.mealsDone.lunch) +
        Number(habit.mealsDone.dinner)
      : 0;

    let dom: Phase2MoodKey | null = null;
    if (dayMoods.length > 0) {
      const mCounts = new Map<Phase2MoodKey, number>();
      for (const m of dayMoods) {
        mCounts.set(m.moodKey, (mCounts.get(m.moodKey) ?? 0) + 1);
      }
      let top = -1;
      for (const [k, c] of mCounts.entries()) {
        if (c > top) {
          top = c;
          dom = k;
        }
      }
    }

    return {
      date,
      moodCount: dayMoods.length,
      dominantMood: dom,
      diaryAndVoiceCount: dayDiary.length,
      exerciseCount: dayEx.length,
      checkInCount: dayConv.length,
      waterGlasses: habit?.waterGlasses ?? 0,
      mealsDone,
    };
  });

  const activeDaysCount = dailyBreakdown.filter(
    (d) =>
      d.moodCount > 0 ||
      d.diaryAndVoiceCount > 0 ||
      d.exerciseCount > 0 ||
      d.checkInCount > 0 ||
      d.waterGlasses > 0 ||
      d.mealsDone > 0
  ).length;

  const voiceCount = weekDiary.filter((d) => d.hasVoiceNote).length;
  const totalWater = dailyBreakdown.reduce((acc, d) => acc + d.waterGlasses, 0);
  const totalMeals = dailyBreakdown.reduce((acc, d) => acc + d.mealsDone, 0);

  const hasSufficientData =
    weekMoods.length > 0 ||
    weekDiary.length > 0 ||
    weekExercises.length > 0 ||
    weekConvs.length > 0 ||
    totalWater > 0 ||
    totalMeals > 0;

  return {
    weekStartDate,
    weekEndDate,
    hasSufficientData,
    totalMoodEntries: weekMoods.length,
    dominantMood,
    averageMoodScore: weekMoods.length > 0 ? scoreSum / weekMoods.length : null,
    moodDistribution: dist,
    diaryEntriesCount: weekDiary.length,
    voiceDiaryCount: voiceCount,
    exercisesCompletedCount: weekExercises.length,
    dailyCheckInsCount: weekConvs.length,
    importantEventsCount: weekEvents.length,
    activeDaysCount,
    averageWaterGlasses: activeDaysCount > 0 ? totalWater / activeDaysCount : 0,
    totalMealsLogged: totalMeals,
    dailyBreakdown,
  };
}

function escapePdfText(raw: string): string {
  // Replace non-ASCII characters safely with fallback so Helvetica PDF never breaks
  const ascii = raw.replace(/[^\x20-\x7E]/g, '-');
  return ascii.replace(/\\/g, '\\\\').replace(/\(/g, '\\(').replace(/\)/g, '\\)');
}

/**
 * Generates a self-contained single-page valid PDF 1.4 Blob completely offline
 * (no popups, no window.open, works safely in iframes via anchor download).
 */
export function generateWeeklyReportPdfBlob(report: WeeklyProgressReport): Blob {
  const domMeta = report.dominantMood ? findMoodMeta(report.dominantMood) : null;
  const lines: { text: string; size: number; bold?: boolean }[] = [
    { text: 'Humdam — Weekly Progress Report (Offline Personal Summary)', size: 16, bold: true },
    { text: `Week: ${report.weekStartDate} to ${report.weekEndDate}`, size: 11 },
    {
      text: 'Generated strictly from local device records. Non-clinical reflection summary.',
      size: 9,
    },
    { text: ' ', size: 8 },
    { text: 'Summary Statistics', size: 13, bold: true },
    { text: `Active Days Logged: ${report.activeDaysCount} / 7`, size: 11 },
    { text: `Mood Check-Ins: ${report.totalMoodEntries}`, size: 11 },
    {
      text: `Most Frequent Mood: ${domMeta ? domMeta.labelEn : 'No mood entries'}`,
      size: 11,
    },
    {
      text: `Average Mood Index (1-6): ${
        report.averageMoodScore !== null ? report.averageMoodScore.toFixed(1) : 'N/A'
      }`,
      size: 11,
    },
    {
      text: `Diary Entries: ${report.diaryEntriesCount} (Voice Notes: ${report.voiceDiaryCount})`,
      size: 11,
    },
    { text: `Exercises Completed: ${report.exercisesCompletedCount}`, size: 11 },
    { text: `Daily Companion Check-Ins: ${report.dailyCheckInsCount}`, size: 11 },
    {
      text: `Average Water Intake: ${report.averageWaterGlasses.toFixed(1)} glasses/active day`,
      size: 11,
    },
    { text: `Meals Logged: ${report.totalMealsLogged}`, size: 11 },
    { text: ' ', size: 8 },
    { text: 'Mood Breakdown', size: 13, bold: true },
    ...PHASE2_MOOD_OPTIONS.map((opt) => ({
      text: `  - ${opt.labelEn}: ${report.moodDistribution[opt.key] ?? 0} check-in(s)`,
      size: 10,
    })),
    { text: ' ', size: 8 },
    { text: 'Daily Activity Breakdown', size: 13, bold: true },
    ...report.dailyBreakdown.map((day) => ({
      text: `  ${day.date} | Moods: ${day.moodCount} | Diary/Voice: ${day.diaryAndVoiceCount} | Exercises: ${day.exerciseCount} | Water: ${day.waterGlasses}`,
      size: 10,
    })),
  ];

  const streamOps: string[] = [];
  let y = 760;
  for (const line of lines) {
    const fontKey = line.bold ? 'F2' : 'F1';
    streamOps.push(`BT /${fontKey} ${line.size} Tf 48 ${y} Td (${escapePdfText(line.text)}) Tj ET`);
    y -= line.size + 8;
    if (y < 48) break;
  }
  const streamData = streamOps.join('\n');

  const objects: string[] = [
    '1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj',
    '2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj',
    '3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Contents 4 0 R /Resources << /Font << /F1 5 0 R /F2 6 0 R >> >> >> endobj',
    `4 0 obj << /Length ${streamData.length} >>\nstream\n${streamData}\nendstream\nendobj`,
    '5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj',
    '6 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >> endobj',
  ];

  let pdf = '%PDF-1.4\n';
  const offsets: number[] = [0];
  for (const obj of objects) {
    offsets.push(pdf.length);
    pdf += obj + '\n';
  }
  const xrefOffset = pdf.length;
  pdf += `xref\n0 ${objects.length + 1}\n`;
  pdf += '0000000000 65535 f \n';
  for (let i = 1; i <= objects.length; i++) {
    pdf += `${String(offsets[i]).padStart(10, '0')} 00000 n \n`;
  }
  pdf += `trailer << /Size ${objects.length + 1} /Root 1 0 R >>\nstartxref\n${xrefOffset}\n%%EOF`;

  return new Blob([pdf], { type: 'application/pdf' });
}
