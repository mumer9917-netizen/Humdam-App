import React, { useEffect, useMemo, useRef, useState } from 'react';
import { Mic, Pause, Pencil, Play, RefreshCw, Search, Square, Trash2, X } from 'lucide-react';
import { JOURNAL_PROMPTS, MOOD_OPTIONS } from '../data/contentCatalog';
import type { JournalEntry, LanguageMode, MoodId } from '../types/humdam';
import {
  deleteVoiceBlob,
  formatReadableDate,
  getVoiceBlob,
  saveVoiceBlob,
} from '../utils/offlineStorage';
import { BiText, LiquidGlassCard, LiquidGlassStatusBanner } from './LiquidGlass';

const MOOD_TAG_STYLES: Record<MoodId, string> = {
  calm: 'bg-emerald-500/14 text-emerald-800 dark:text-emerald-300 border border-emerald-500/25',
  hopeful: 'liquid-glass-inset text-[#0E0E12] dark:text-white',
  tired: 'bg-amber-500/14 text-amber-800 dark:text-amber-300 border border-amber-500/25',
  heavy: 'liquid-glass-inset text-[#525260] dark:text-white/80',
  grateful: 'liquid-glass-inset text-[#0E0E12] dark:text-white',
};

function formatTimeMMSS(totalSec: number): string {
  const safe = Math.max(0, Math.floor(totalSec));
  return `${Math.floor(safe / 60)}:${String(safe % 60).padStart(2, '0')}`;
}

interface VoicePlayerProps {
  entryId: string;
  durationSec?: number;
  language: LanguageMode;
}

const VoiceNotePlayer: React.FC<VoicePlayerProps> = ({ entryId, durationSec, language }) => {
  const [audioUrl, setAudioUrl] = useState<string | null>(null);
  const [isPlaying, setIsPlaying] = useState(false);
  const [currentSec, setCurrentSec] = useState(0);
  const [totalSec, setTotalSec] = useState(durationSec ?? 0);
  const audioRef = useRef<HTMLAudioElement | null>(null);

  useEffect(() => {
    let active = true;
    let createdUrl: string | null = null;
    getVoiceBlob(entryId).then((blob) => {
      if (active && blob) {
        createdUrl = URL.createObjectURL(blob);
        setAudioUrl(createdUrl);
      }
    });
    return () => {
      active = false;
      if (createdUrl) URL.revokeObjectURL(createdUrl);
    };
  }, [entryId]);

  const togglePlay = () => {
    const el = audioRef.current;
    if (!el) return;
    if (isPlaying) {
      el.pause();
      setIsPlaying(false);
    } else {
      el.play().catch(() => setIsPlaying(false));
      setIsPlaying(true);
    }
  };

  if (!audioUrl) {
    return (
      <span className="text-xs text-slate-500 dark:text-slate-400">
        {language === 'en' ? 'Voice recording unavailable' : 'صوتی ریکارڈنگ دستیاب نہیں'}
      </span>
    );
  }

  const effectiveTotal = totalSec > 0 ? totalSec : durationSec ?? 0;
  const pct =
    effectiveTotal > 0 ? Math.min(100, Math.round((currentSec / effectiveTotal) * 100)) : 0;

  return (
    <div className="pt-2 space-y-2">
      <audio
        ref={audioRef}
        src={audioUrl}
        onLoadedMetadata={(e) => {
          const d = e.currentTarget.duration;
          if (Number.isFinite(d) && d > 0) setTotalSec(Math.round(d));
        }}
        onTimeUpdate={(e) => {
          setCurrentSec(Math.floor(e.currentTarget.currentTime));
        }}
        onEnded={() => {
          setIsPlaying(false);
          setCurrentSec(0);
        }}
        className="hidden"
      />
      <div className="flex flex-wrap items-center gap-3">
        <button
          type="button"
          onClick={togglePlay}
          className="min-h-[40px] px-4 rounded-full liquid-glass-inset liquid-glass-inset-interactive humdam-accent-text text-xs font-semibold flex items-center gap-2 whitespace-nowrap shrink-0"
        >
          {isPlaying ? (
            <Pause className="h-4 w-4" strokeWidth={1.75} />
          ) : (
            <Play className="h-4 w-4" strokeWidth={1.75} />
          )}
          <span>
            {language === 'en'
              ? isPlaying
                ? 'Pause Voice'
                : 'Play Voice Note'
              : isPlaying
              ? 'روکیں'
              : 'آواز سنیں'}
          </span>
        </button>

        <div className="flex-1 min-w-[140px] flex items-center gap-2.5">
          <div className="h-2 flex-1 rounded-full bg-black/10 dark:bg-white/15 overflow-hidden">
            <div
              className="h-full rounded-full transition-all duration-200 ease-out"
              style={{ width: `${pct}%`, backgroundColor: 'var(--humdam-accent)' }}
            />
          </div>
          <span
            dir="ltr"
            className="text-xs font-semibold tabular-nums text-[#525260] dark:text-white/70 shrink-0"
          >
            {formatTimeMMSS(currentSec)} / {formatTimeMMSS(effectiveTotal)}
          </span>
        </div>
      </div>
    </div>
  );
};

interface JournalVoiceViewProps {
  language: LanguageMode;
  entries: JournalEntry[];
  openComposerInitially?: boolean;
  startVoiceImmediately?: boolean;
  onAddEntry: (entry: JournalEntry) => void;
  onUpdateEntry?: (entry: JournalEntry) => void;
  onDeleteEntry: (id: string) => void;
}

export const JournalVoiceView: React.FC<JournalVoiceViewProps> = ({
  language,
  entries,
  openComposerInitially = false,
  startVoiceImmediately = false,
  onAddEntry,
  onUpdateEntry,
  onDeleteEntry,
}) => {
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [mood, setMood] = useState<MoodId | undefined>(undefined);
  const [editingEntry, setEditingEntry] = useState<JournalEntry | null>(null);
  const [promptIdx, setPromptIdx] = useState(0);
  const [showComposer, setShowComposer] = useState(openComposerInitially || entries.length === 0);
  const [confirmDeleteId, setConfirmDeleteId] = useState<string | null>(null);
  const [showDiscardConfirm, setShowDiscardConfirm] = useState(false);
  const [statusBanner, setStatusBanner] = useState<{
    tone: 'success' | 'info' | 'warning';
    message: string;
  } | null>(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [moodFilter, setMoodFilter] = useState<MoodId | 'all'>('all');

  // Voice recording state
  const [isRecording, setIsRecording] = useState(false);
  const [recordSeconds, setRecordSeconds] = useState(0);
  const [recordedBlob, setRecordedBlob] = useState<Blob | null>(null);
  const [recordedPreviewUrl, setRecordedPreviewUrl] = useState<string | null>(null);
  const [micError, setMicError] = useState('');
  const mediaRecorderRef = useRef<MediaRecorder | null>(null);
  const chunksRef = useRef<BlobPart[]>([]);
  const timerRef = useRef<number | null>(null);

  useEffect(() => {
    if (openComposerInitially || startVoiceImmediately) {
      setShowComposer(true);
    }
  }, [openComposerInitially, startVoiceImmediately]);

  useEffect(() => {
    return () => {
      if (timerRef.current) window.clearInterval(timerRef.current);
      if (recordedPreviewUrl) URL.revokeObjectURL(recordedPreviewUrl);
    };
  }, [recordedPreviewUrl]);

  const startRecording = async () => {
    setMicError('');
    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
      setMicError(
        language === 'en'
          ? 'Audio recording is not supported in this browser.'
          : 'اس براؤزر میں وائس ریکارڈنگ دستیاب نہیں ہے۔'
      );
      return;
    }
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      const recorder = new MediaRecorder(stream);
      chunksRef.current = [];
      recorder.ondataavailable = (ev) => {
        if (ev.data.size > 0) chunksRef.current.push(ev.data);
      };
      recorder.onstop = () => {
        const blob = new Blob(chunksRef.current, { type: recorder.mimeType || 'audio/webm' });
        setRecordedBlob(blob);
        if (recordedPreviewUrl) URL.revokeObjectURL(recordedPreviewUrl);
        setRecordedPreviewUrl(URL.createObjectURL(blob));
        stream.getTracks().forEach((t) => t.stop());
      };
      mediaRecorderRef.current = recorder;
      recorder.start();
      setRecordSeconds(0);
      setIsRecording(true);
      timerRef.current = window.setInterval(() => {
        setRecordSeconds((s) => s + 1);
      }, 1000);
    } catch {
      setMicError(
        language === 'en'
          ? 'Microphone permission was not granted. You can still write privately below.'
          : 'مائیکروفون کی اجازت نہیں ملی۔ آپ نیچے تحریری روزنامچہ لکھ سکتے ہیں۔'
      );
    }
  };

  const stopRecording = () => {
    if (timerRef.current) {
      window.clearInterval(timerRef.current);
      timerRef.current = null;
    }
    if (mediaRecorderRef.current && mediaRecorderRef.current.state !== 'inactive') {
      mediaRecorderRef.current.stop();
    }
    setIsRecording(false);
  };

  const discardRecording = () => {
    if (recordedPreviewUrl) URL.revokeObjectURL(recordedPreviewUrl);
    setRecordedPreviewUrl(null);
    setRecordedBlob(null);
    setRecordSeconds(0);
  };

  const handleSaveEntry = async (e: React.FormEvent) => {
    e.preventDefault();
    if (editingEntry) {
      if (!content.trim() && !editingEntry.hasVoiceNote) return;
      const updatedEntry: JournalEntry = {
        ...editingEntry,
        title:
          title.trim() ||
          (language === 'en' ? 'Personal Reflection' : 'ذاتی تحریر'),
        content: content.trim(),
        mood,
        updatedAt: Date.now(),
      };
      onUpdateEntry?.(updatedEntry);
      setEditingEntry(null);
      setTitle('');
      setContent('');
      setMood(undefined);
      setShowComposer(false);
      setStatusBanner({
        tone: 'success',
        message: language === 'en' ? 'Diary entry updated privately.' : 'ڈائری کی تحریر اپ ڈیٹ ہو گئی۔',
      });
      return;
    }

    if (!content.trim() && !recordedBlob) return;

    const id = `journal-${Date.now()}`;
    if (recordedBlob) {
      try {
        await saveVoiceBlob(id, recordedBlob);
      } catch {
        // fallback if IDB blocked
      }
    }

    const newEntry: JournalEntry = {
      id,
      title:
        title.trim() ||
        (language === 'en' ? 'Personal Reflection' : 'ذاتی تحریر'),
      content: content.trim(),
      mood,
      createdAt: Date.now(),
      updatedAt: Date.now(),
      hasVoiceNote: Boolean(recordedBlob),
      voiceNoteDurationSec: recordedBlob ? recordSeconds : undefined,
      voiceMimeType: recordedBlob?.type,
    };

    onAddEntry(newEntry);
    setTitle('');
    setContent('');
    setMood(undefined);
    discardRecording();
    setShowComposer(false);
    setStatusBanner({
      tone: 'success',
      message: language === 'en' ? 'Diary entry saved locally.' : 'تحریر مقامی طور پر محفوظ ہو گئی۔',
    });
  };

  const handleDelete = async (id: string) => {
    await deleteVoiceBlob(id);
    onDeleteEntry(id);
    setConfirmDeleteId(null);
    setStatusBanner({
      tone: 'info',
      message: language === 'en' ? 'Entry removed.' : 'تحریر حذف کر دی گئی۔',
    });
  };

  const hasUnsavedDraft =
    Boolean(title.trim()) || Boolean(content.trim()) || Boolean(recordedBlob) || isRecording;

  const requestCloseComposer = () => {
    if (showComposer && hasUnsavedDraft) {
      setShowDiscardConfirm(true);
    } else {
      setEditingEntry(null);
      setShowComposer((v) => !v);
    }
  };

  const confirmDiscardDraft = () => {
    if (isRecording) stopRecording();
    discardRecording();
    setEditingEntry(null);
    setTitle('');
    setContent('');
    setMood(undefined);
    setShowDiscardConfirm(false);
    setShowComposer(false);
  };

  const filteredEntries = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return entries.filter((entry) => {
      const moodOk = moodFilter === 'all' || entry.mood === moodFilter;
      const textOk =
        !q ||
        entry.title.toLowerCase().includes(q) ||
        entry.content.toLowerCase().includes(q);
      return moodOk && textOk;
    });
  }, [entries, searchQuery, moodFilter]);

  const currentPrompt = JOURNAL_PROMPTS[promptIdx % JOURNAL_PROMPTS.length];

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4 px-1">
        <div className="space-y-1">
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
            <BiText
              language={language}
              en="Personal Diary & Voice Notes"
              ur="ذاتی روزنامچہ اور صوتی یادداشتیں"
            />
          </h1>
          <p className="text-sm text-slate-600 dark:text-slate-300">
            <BiText
              language={language}
              en="A calm, private timeline stored strictly on your device."
              ur="آپ کے خیالات اور آواز صرف آپ کے اپنے ڈیوائس میں محفوظ رہتے ہیں"
            />
          </p>
        </div>

        <button
          type="button"
          onClick={requestCloseComposer}
          className="min-h-[42px] px-5 py-2 rounded-full humdam-accent-btn text-xs sm:text-sm font-semibold whitespace-nowrap shrink-0"
        >
          {showComposer
            ? language === 'en'
              ? 'Close Editor'
              : 'بند کریں'
            : language === 'en'
            ? 'New Reflection'
            : 'نئی تحریر لکھیں'}
        </button>
      </div>

      {statusBanner && (
        <LiquidGlassStatusBanner
          tone={statusBanner.tone}
          message={statusBanner.message}
          onDismiss={() => setStatusBanner(null)}
        />
      )}

      {showComposer && (
        <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-5">
          {editingEntry && (
            <div className="px-4 py-2.5 rounded-2xl liquid-glass-inset flex items-center justify-between gap-2 text-xs font-semibold humdam-accent-text">
              <span>{language === 'en' ? 'Editing saved entry' : 'تحریر میں ترمیم جاری ہے'}</span>
              <button
                type="button"
                onClick={() => {
                  setEditingEntry(null);
                  setTitle('');
                  setContent('');
                  setMood(undefined);
                }}
                aria-label="Cancel edit"
                className="min-h-[30px] min-w-[30px] rounded-full hover:bg-black/5 dark:hover:bg-white/10 flex items-center justify-center"
              >
                <X className="h-4 w-4" strokeWidth={1.75} />
              </button>
            </div>
          )}
          <div className="flex flex-wrap items-center justify-between gap-2.5 pb-3 border-b border-black/10 dark:border-white/12">
            <p className="text-xs sm:text-sm text-[#0E0E12] dark:text-white/90">
              <BiText language={language} ur={currentPrompt.ur} en={currentPrompt.en} />
            </p>
            <button
              type="button"
              onClick={() => setPromptIdx((i) => i + 1)}
              className="min-h-[36px] px-3.5 rounded-full liquid-glass-inset liquid-glass-inset-interactive text-xs font-semibold humdam-accent-text flex items-center gap-1.5 whitespace-nowrap shrink-0"
            >
              <RefreshCw className="h-4 w-4" strokeWidth={1.75} />
              <span>{language === 'en' ? 'Another Prompt' : 'نیا خیال'}</span>
            </button>
          </div>

          <form onSubmit={handleSaveEntry} className="space-y-4">
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder={
                language === 'en' ? 'Entry title (optional)...' : 'اختیاری عنوان...'
              }
              className="w-full min-h-[44px] px-4 rounded-2xl lg-input text-sm font-medium"
            />

            <textarea
              rows={5}
              value={content}
              onChange={(e) => setContent(e.target.value)}
              placeholder={
                language === 'en'
                  ? 'Write freely like talking to a trusted friend...'
                  : 'بغیر کسی جھجک کے اپنے دل کی بات لکھیں...'
              }
              className="w-full p-4 rounded-2xl lg-input text-sm leading-relaxed"
            />

            {/* Voice Note Recorder */}
            <div className="pt-3.5 border-t border-black/10 dark:border-white/12 space-y-3">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex flex-wrap items-center gap-2.5">
                  {!isRecording ? (
                    <button
                      type="button"
                      onClick={startRecording}
                      className="min-h-[42px] px-4 rounded-full liquid-glass-inset liquid-glass-inset-interactive text-[#0E0E12] dark:text-white text-xs font-semibold flex items-center gap-2 whitespace-nowrap shrink-0"
                    >
                      <Mic className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
                      <span>
                        {language === 'en' ? 'Record Voice' : 'آواز ریکارڈ کریں'}
                      </span>
                    </button>
                  ) : (
                    <div className="flex items-center gap-3">
                      <button
                        type="button"
                        onClick={stopRecording}
                        className="min-h-[42px] px-4 rounded-full bg-rose-600 text-white text-xs font-semibold flex items-center gap-2 hover:bg-rose-700 transition-colors duration-150 ease-out whitespace-nowrap shrink-0"
                      >
                        <Square className="h-4 w-4" strokeWidth={1.75} />
                        <span>{language === 'en' ? 'Stop' : 'روکیں'}</span>
                        <span className="tabular-nums">
                          {Math.floor(recordSeconds / 60)}:{String(recordSeconds % 60).padStart(2, '0')}
                        </span>
                      </button>

                      <span className="inline-flex items-center gap-1.5 text-xs font-semibold text-rose-600 dark:text-rose-400">
                        <span className="h-2 w-2 rounded-full bg-rose-600 dark:bg-rose-400" />
                        <span>{language === 'en' ? 'Recording' : 'ریکارڈنگ جاری ہے'}</span>
                      </span>
                    </div>
                  )}

                  {recordedPreviewUrl && !isRecording && (
                    <div className="flex items-center gap-2">
                      <audio controls src={recordedPreviewUrl} className="h-9 max-w-[220px]" />
                      <button
                        type="button"
                        onClick={discardRecording}
                        aria-label="Discard voice note"
                        className="min-h-[38px] min-w-[38px] rounded-full text-rose-600 dark:text-rose-400 hover:bg-rose-500/12 flex items-center justify-center transition-colors duration-150 ease-out"
                      >
                        <Trash2 className="h-4 w-4" strokeWidth={1.75} />
                      </button>
                    </div>
                  )}
                </div>

                {/* Mood Selector */}
                <div className="flex items-center gap-2 flex-wrap">
                  {MOOD_OPTIONS.map((m) => (
                    <button
                      key={m.id}
                      type="button"
                      onClick={() => setMood(mood === m.id ? undefined : m.id)}
                      className={`min-h-[36px] px-3.5 rounded-full text-xs font-semibold whitespace-nowrap transition-all duration-150 ease-out ${
                        mood === m.id
                          ? 'humdam-accent-btn'
                          : 'liquid-glass-inset liquid-glass-inset-interactive text-[#0E0E12] dark:text-white/90'
                      }`}
                    >
                      {language === 'en' ? m.labelEn : m.labelUr}
                    </button>
                  ))}
                </div>
              </div>

              {micError && <LiquidGlassStatusBanner tone="warning" message={micError} />}
            </div>

            <div className="flex flex-wrap justify-end gap-2.5 pt-1">
              {editingEntry && (
                <button
                  type="button"
                  onClick={() => {
                    setEditingEntry(null);
                    setTitle('');
                    setContent('');
                    setMood(undefined);
                    setShowComposer(false);
                  }}
                  className="min-h-[44px] px-5 rounded-full liquid-glass-inset liquid-glass-inset-interactive text-sm font-semibold text-[#0E0E12] dark:text-white whitespace-nowrap shrink-0"
                >
                  {language === 'en' ? 'Cancel' : 'منسوخ'}
                </button>
              )}
              <button
                type="submit"
                disabled={!content.trim() && !recordedBlob && !editingEntry?.hasVoiceNote}
                className="min-h-[44px] px-6 rounded-full humdam-accent-btn text-sm font-semibold whitespace-nowrap shrink-0 disabled:opacity-45 disabled:cursor-not-allowed"
              >
                {editingEntry
                  ? language === 'en'
                    ? 'Update Entry'
                    : 'اپ ڈیٹ کریں'
                  : language === 'en'
                  ? 'Save Privately'
                  : 'محفوظ کریں'}
              </button>
            </div>
          </form>
        </LiquidGlassCard>
      )}

      {/* Search & Mood Filter Bar */}
      {entries.length > 0 && (
        <LiquidGlassCard className="p-4 sm:p-5 space-y-3">
          <div className="relative">
            <Search className="h-4 w-4 text-[#525260] dark:text-white/50 absolute top-1/2 -translate-y-1/2 start-3.5 pointer-events-none" strokeWidth={1.75} />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder={
                language === 'en' ? 'Search your diary timeline...' : 'اپنی ڈائری میں تلاش کریں...'
              }
              className="w-full min-h-[42px] ps-10 pe-4 rounded-2xl lg-input text-sm"
            />
          </div>
          <div className="flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={() => setMoodFilter('all')}
              className={`min-h-[34px] px-3.5 rounded-full text-xs font-semibold whitespace-nowrap transition-all duration-150 ease-out ${
                moodFilter === 'all'
                  ? 'humdam-accent-btn'
                  : 'liquid-glass-inset liquid-glass-inset-interactive text-[#0E0E12] dark:text-white/90'
              }`}
            >
              {language === 'en' ? 'All Moods' : 'تمام کیفیات'}
            </button>
            {MOOD_OPTIONS.map((m) => (
              <button
                key={m.id}
                type="button"
                onClick={() => setMoodFilter(m.id)}
                className={`min-h-[34px] px-3.5 rounded-full text-xs font-semibold whitespace-nowrap transition-all duration-150 ease-out ${
                  moodFilter === m.id
                    ? 'humdam-accent-btn'
                    : 'liquid-glass-inset liquid-glass-inset-interactive text-[#0E0E12] dark:text-white/90'
                }`}
              >
                {language === 'en' ? m.labelEn : m.labelUr}
              </button>
            ))}
          </div>
        </LiquidGlassCard>
      )}

      {/* Timeline Cards */}
      {filteredEntries.length === 0 ? (
        <LiquidGlassCard className="p-8 text-center text-sm text-[#525260] dark:text-white/70">
          <BiText
            language={language}
            en={
              entries.length === 0
                ? 'No entries yet. Use the editor above whenever you feel ready to write or record.'
                : 'No entries match your search or mood filter.'
            }
            ur={
              entries.length === 0
                ? 'ابھی تک کوئی تحریر محفوظ نہیں۔ اوپر سے نئی تحریر یا صوتی نوٹ شروع کریں۔'
                : 'تلاش کے مطابق کوئی تحریر نہیں ملی۔'
            }
          />
        </LiquidGlassCard>
      ) : (
        <div className="space-y-4">
          {filteredEntries.map((entry) => {
            const moodMeta = MOOD_OPTIONS.find((m) => m.id === entry.mood);
            return (
              <LiquidGlassCard key={entry.id} as="article" className="p-5 sm:p-6 space-y-3">
                <div className="flex items-start justify-between gap-3">
                  <div className="space-y-1">
                    <div className="flex flex-wrap items-center gap-2">
                      <h2 className="text-base sm:text-lg font-bold text-[#0E0E12] dark:text-white">
                        {entry.title}
                      </h2>
                      {moodMeta && (
                        <span
                          className={`px-2.5 py-0.5 rounded-full text-[11px] font-semibold ${
                            MOOD_TAG_STYLES[moodMeta.id]
                          }`}
                        >
                          {language === 'en' ? moodMeta.labelEn : moodMeta.labelUr}
                        </span>
                      )}
                    </div>
                    <div className="text-xs text-[#525260] dark:text-white/60">
                      <span>{formatReadableDate(entry.createdAt, language)}</span>
                    </div>
                  </div>

                  {confirmDeleteId === entry.id ? (
                    <div className="flex items-center gap-1.5">
                      <button
                        type="button"
                        onClick={() => handleDelete(entry.id)}
                        className="min-h-[34px] px-3.5 rounded-full bg-rose-600 text-white text-xs font-semibold whitespace-nowrap"
                      >
                        {language === 'en' ? 'Confirm' : 'حذف کریں'}
                      </button>
                      <button
                        type="button"
                        onClick={() => setConfirmDeleteId(null)}
                        className="min-h-[34px] px-3.5 rounded-full liquid-glass-inset liquid-glass-inset-interactive text-xs font-medium text-[#0E0E12] dark:text-white whitespace-nowrap"
                      >
                        {language === 'en' ? 'Cancel' : 'منسوخ'}
                      </button>
                    </div>
                  ) : (
                    <div className="flex items-center gap-1">
                      <button
                        type="button"
                        onClick={() => {
                          setEditingEntry(entry);
                          setTitle(entry.title);
                          setContent(entry.content);
                          setMood(entry.mood);
                          setShowComposer(true);
                          window.scrollTo({ top: 0, behavior: 'smooth' });
                        }}
                        aria-label="Edit entry"
                        className="min-h-[38px] min-w-[38px] rounded-full text-[#525260] dark:text-white/70 hover:humdam-accent-text hover:bg-black/5 dark:hover:bg-white/10 flex items-center justify-center transition-colors duration-150 ease-out"
                      >
                        <Pencil className="h-4 w-4" strokeWidth={1.75} />
                      </button>
                      <button
                        type="button"
                        onClick={() => setConfirmDeleteId(entry.id)}
                        aria-label="Delete entry"
                        className="min-h-[38px] min-w-[38px] rounded-full text-[#525260] dark:text-white/70 hover:text-rose-600 hover:bg-rose-500/12 dark:hover:text-rose-300 flex items-center justify-center transition-colors duration-150 ease-out"
                      >
                        <Trash2 className="h-4 w-4" strokeWidth={1.75} />
                      </button>
                    </div>
                  )}
                </div>

                {entry.content && (
                  <p className="text-sm text-[#0E0E12] dark:text-white/90 whitespace-pre-wrap leading-relaxed">
                    {entry.content}
                  </p>
                )}

                {entry.hasVoiceNote && (
                  <VoiceNotePlayer
                    entryId={entry.id}
                    durationSec={entry.voiceNoteDurationSec}
                    language={language}
                  />
                )}
              </LiquidGlassCard>
            );
          })}
        </div>
      )}

      {/* Unsaved Draft Discard Confirm Dialog */}
      {showDiscardConfirm && (
        <div
          className="fixed inset-0 z-50 bg-black/55 backdrop-blur-sm flex items-center justify-center p-4"
          onClick={() => setShowDiscardConfirm(false)}
        >
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-sm">
            <LiquidGlassCard className="p-5 sm:p-6 space-y-4">
              <h2 className="text-base font-bold text-[#0E0E12] dark:text-white">
                {language === 'en' ? 'Discard unsaved entry?' : 'غیر محفوظ تحریر ضائع کریں؟'}
              </h2>
              <p className="text-xs sm:text-sm text-[#525260] dark:text-white/70">
                {language === 'en'
                  ? 'You have unsaved notes or voice recording in the editor.'
                  : 'ایڈیٹر میں آپ کی تحریر یا صوتی ریکارڈنگ ابھی محفوظ نہیں ہوئی۔'}
              </p>
              <div className="flex justify-end gap-2.5">
                <button
                  type="button"
                  onClick={() => setShowDiscardConfirm(false)}
                  className="min-h-[40px] px-4 rounded-full liquid-glass-inset liquid-glass-inset-interactive text-xs font-semibold text-[#0E0E12] dark:text-white whitespace-nowrap"
                >
                  {language === 'en' ? 'Keep Writing' : 'جاری رکھیں'}
                </button>
                <button
                  type="button"
                  onClick={confirmDiscardDraft}
                  className="min-h-[40px] px-4 rounded-full bg-rose-600 text-white text-xs font-semibold whitespace-nowrap"
                >
                  {language === 'en' ? 'Discard' : 'ضائع کریں'}
                </button>
              </div>
            </LiquidGlassCard>
          </div>
        </div>
      )}
    </div>
  );
};
