import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowLeft,
  Mic,
  Pause,
  Pencil,
  Play,
  Save,
  Search,
  ShieldCheck,
  Square,
  Trash2,
  X,
} from 'lucide-react';
import type { JournalEntry, LanguageMode } from '../types/humdam';
import {
  deleteVoiceBlob,
  formatReadableDate,
  getVoiceBlob,
  saveVoiceBlob,
} from '../utils/offlineStorage';
import { formatDateKey, formatEpochTime } from '../utils/phase2Analytics';
import { BiText, LiquidGlassCard, LiquidGlassStatusBanner } from './LiquidGlass';

function formatMMSS(sec: number): string {
  const safe = Math.max(0, Math.floor(sec));
  return `${String(Math.floor(safe / 60)).padStart(2, '0')}:${String(safe % 60).padStart(2, '0')}`;
}

interface AudioPlayerBoxProps {
  entryId: string;
  durationSec?: number;
  language: LanguageMode;
}

const AudioPlayerBox: React.FC<AudioPlayerBoxProps> = ({ entryId, durationSec, language }) => {
  const isEn = language === 'en';
  const [audioUrl, setAudioUrl] = useState<string | null>(null);
  const [isPlaying, setIsPlaying] = useState(false);
  const [currentSec, setCurrentSec] = useState(0);
  const [totalSec, setTotalSec] = useState(durationSec ?? 0);
  const audioRef = useRef<HTMLAudioElement | null>(null);

  useEffect(() => {
    let mounted = true;
    let url: string | null = null;
    getVoiceBlob(entryId).then((blob) => {
      if (mounted && blob) {
        url = URL.createObjectURL(blob);
        setAudioUrl(url);
      }
    });
    return () => {
      mounted = false;
      if (url) URL.revokeObjectURL(url);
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
      <p className="text-xs text-slate-500 dark:text-slate-400">
        {isEn ? 'Audio clip unavailable on this browser.' : 'آڈیو کلپ دستیاب نہیں ہے۔'}
      </p>
    );
  }

  const effectiveTotal = totalSec > 0 ? totalSec : durationSec ?? 0;

  return (
    <div className="p-3 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/80 dark:border-white/15 space-y-2">
      <audio
        ref={audioRef}
        src={audioUrl}
        onLoadedMetadata={(e) => {
          const d = e.currentTarget.duration;
          if (Number.isFinite(d) && d > 0) setTotalSec(Math.round(d));
        }}
        onTimeUpdate={(e) => setCurrentSec(Math.floor(e.currentTarget.currentTime))}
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
          className="min-h-[40px] px-3.5 rounded-xl humdam-accent-btn text-xs font-semibold flex items-center gap-1.5 shrink-0"
        >
          {isPlaying ? <Pause className="h-3.5 w-3.5" /> : <Play className="h-3.5 w-3.5" />}
          <span>
            {isPlaying ? (isEn ? 'Pause' : 'روکیں') : isEn ? 'Play Recording' : 'چلائیں'}
          </span>
        </button>

        <input
          type="range"
          min={0}
          max={Math.max(1, effectiveTotal)}
          value={Math.min(currentSec, Math.max(1, effectiveTotal))}
          onChange={(e) => {
            const val = Number(e.target.value);
            if (audioRef.current) {
              audioRef.current.currentTime = val;
            }
            setCurrentSec(val);
          }}
          dir="ltr"
          aria-label="Audio playback progress"
          className="flex-1 min-w-[120px] accent-[#493052] dark:accent-[#B9A5D6]"
        />

        <span dir="ltr" className="text-xs font-bold tabular-nums text-slate-700 dark:text-slate-200">
          {formatMMSS(currentSec)} / {formatMMSS(effectiveTotal)}
        </span>
      </div>
    </div>
  );
};

interface SmartVoiceDiaryViewProps {
  language: LanguageMode;
  entries: JournalEntry[];
  onAddEntry: (entry: JournalEntry) => void;
  onUpdateEntry: (entry: JournalEntry) => void;
  onDeleteEntry: (id: string) => void;
  onBack: () => void;
}

export const SmartVoiceDiaryView: React.FC<SmartVoiceDiaryViewProps> = ({
  language,
  entries,
  onAddEntry,
  onUpdateEntry,
  onDeleteEntry,
  onBack,
}) => {
  const isEn = language === 'en';
  const voiceEntries = useMemo(
    () =>
      entries
        .filter((e) => e.hasVoiceNote)
        .sort((a, b) => b.createdAt - a.createdAt),
    [entries]
  );

  // Recording state
  const [recordState, setRecordState] = useState<'idle' | 'recording' | 'paused' | 'ready'>('idle');
  const [elapsedSec, setElapsedSec] = useState(0);
  const [recordedBlob, setRecordedBlob] = useState<Blob | null>(null);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [transcriptNote, setTranscriptNote] = useState('');
  const [editingEntry, setEditingEntry] = useState<JournalEntry | null>(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [confirmDeleteId, setConfirmDeleteId] = useState<string | null>(null);
  const [micError, setMicError] = useState('');
  const [statusBanner, setStatusBanner] = useState<{ tone: 'success' | 'info'; message: string } | null>(
    null
  );
  const [sttActive, setSttActive] = useState(false);

  const recorderRef = useRef<MediaRecorder | null>(null);
  const chunksRef = useRef<BlobPart[]>([]);
  const timerRef = useRef<number | null>(null);
  const streamRef = useRef<MediaStream | null>(null);
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const speechRecRef = useRef<any>(null);

  useEffect(() => {
    return () => {
      if (timerRef.current) window.clearInterval(timerRef.current);
      if (previewUrl) URL.revokeObjectURL(previewUrl);
      streamRef.current?.getTracks().forEach((t) => t.stop());
      try {
        speechRecRef.current?.stop();
      } catch {
        // ignore
      }
    };
  }, [previewUrl]);

  const stopTimer = () => {
    if (timerRef.current) {
      window.clearInterval(timerRef.current);
      timerRef.current = null;
    }
  };

  const startTimer = () => {
    stopTimer();
    timerRef.current = window.setInterval(() => {
      setElapsedSec((s) => s + 1);
    }, 1000);
  };

  const startNewRecording = async () => {
    setMicError('');
    if (!navigator.mediaDevices?.getUserMedia) {
      setMicError(
        isEn
          ? 'Audio recording is not supported in this browser.'
          : 'اس براؤزر میں آواز کی ریکارڈنگ دستیاب نہیں ہے۔'
      );
      return;
    }
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      streamRef.current = stream;
      const recorder = new MediaRecorder(stream);
      chunksRef.current = [];
      recorder.ondataavailable = (ev) => {
        if (ev.data.size > 0) chunksRef.current.push(ev.data);
      };
      recorder.onstop = () => {
        const blob = new Blob(chunksRef.current, { type: recorder.mimeType || 'audio/webm' });
        setRecordedBlob(blob);
        if (previewUrl) URL.revokeObjectURL(previewUrl);
        setPreviewUrl(URL.createObjectURL(blob));
        stream.getTracks().forEach((t) => t.stop());
        streamRef.current = null;
        setRecordState('ready');
      };
      recorderRef.current = recorder;
      recorder.start();
      setElapsedSec(0);
      setRecordedBlob(null);
      setRecordState('recording');
      startTimer();
    } catch {
      setMicError(
        isEn
          ? 'Microphone permission was declined. Please grant mic access to record voice notes locally.'
          : 'مائیکروفون کی اجازت نہیں ملی۔ مقامی آواز ریکارڈ کرنے کے لیے اجازت دیں۔'
      );
    }
  };

  const pauseRecording = () => {
    const rec = recorderRef.current;
    if (rec && rec.state === 'recording') {
      if (typeof rec.pause === 'function') {
        rec.pause();
      }
      stopTimer();
      setRecordState('paused');
    }
  };

  const resumeRecording = () => {
    const rec = recorderRef.current;
    if (rec && rec.state === 'paused') {
      if (typeof rec.resume === 'function') {
        rec.resume();
      }
      startTimer();
      setRecordState('recording');
    }
  };

  const finishRecording = () => {
    stopTimer();
    if (recorderRef.current && recorderRef.current.state !== 'inactive') {
      recorderRef.current.stop();
    } else {
      setRecordState('idle');
    }
  };

  const discardRecording = () => {
    stopTimer();
    if (recorderRef.current && recorderRef.current.state !== 'inactive') {
      recorderRef.current.onstop = null;
      recorderRef.current.stop();
    }
    streamRef.current?.getTracks().forEach((t) => t.stop());
    if (previewUrl) URL.revokeObjectURL(previewUrl);
    setPreviewUrl(null);
    setRecordedBlob(null);
    setElapsedSec(0);
    setRecordState('idle');
  };

  const toggleOptionalSpeechNote = () => {
    if (sttActive) {
      try {
        speechRecRef.current?.stop();
      } catch {
        // ignore
      }
      setSttActive(false);
      return;
    }

    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    const w = window as any;
    const SpeechRecognitionCtor = w.SpeechRecognition || w.webkitSpeechRecognition;
    if (!SpeechRecognitionCtor) {
      setMicError(
        isEn
          ? 'Browser Speech Recognition is unavailable here. You can type a local transcript note below instead.'
          : 'براؤزر اسپیچ ٹو ٹیکسٹ یہاں دستیاب نہیں۔ آپ نیچے دستی ٹرانسکرپٹ لکھ سکتے ہیں۔'
      );
      return;
    }

    const rec = new SpeechRecognitionCtor();
    rec.lang = isEn ? 'en-US' : 'ur-PK';
    rec.continuous = true;
    rec.interimResults = false;
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    rec.onresult = (event: any) => {
      const chunks: string[] = [];
      for (let i = event.resultIndex; i < event.results.length; i++) {
        if (event.results[i].isFinal) {
          chunks.push(event.results[i][0].transcript);
        }
      }
      if (chunks.length > 0) {
        setTranscriptNote((prev) => [prev.trim(), chunks.join(' ')].filter(Boolean).join(' '));
      }
    };
    rec.onerror = () => setSttActive(false);
    rec.onend = () => setSttActive(false);
    speechRecRef.current = rec;
    rec.start();
    setSttActive(true);
  };

  const handleSaveRecording = async (e: React.FormEvent) => {
    e.preventDefault();
    if (editingEntry) {
      onUpdateEntry({
        ...editingEntry,
        title: title.trim() || (isEn ? 'Voice Diary Entry' : 'صوتی ڈائری'),
        content: description.trim(),
        transcriptNote: transcriptNote.trim() || undefined,
        updatedAt: Date.now(),
      });
      setEditingEntry(null);
      setTitle('');
      setDescription('');
      setTranscriptNote('');
      setStatusBanner({
        tone: 'success',
        message: isEn ? 'Voice diary metadata updated.' : 'صوتی ڈائری کی تفصیل اپ ڈیٹ ہو گئی۔',
      });
      return;
    }

    if (!recordedBlob) return;
    const id = `voice_${Date.now()}`;
    await saveVoiceBlob(id, recordedBlob);
    onAddEntry({
      id,
      title:
        title.trim() ||
        (isEn
          ? `Voice Diary · ${formatEpochTime(Date.now())}`
          : `صوتی ڈائری · ${formatEpochTime(Date.now())}`),
      content: description.trim(),
      transcriptNote: transcriptNote.trim() || undefined,
      createdAt: Date.now(),
      updatedAt: Date.now(),
      hasVoiceNote: true,
      voiceNoteDurationSec: elapsedSec,
      voiceMimeType: recordedBlob.type,
    });
    setTitle('');
    setDescription('');
    setTranscriptNote('');
    discardRecording();
    setStatusBanner({
      tone: 'success',
      message: isEn ? 'Voice diary saved strictly on your device.' : 'صوتی ڈائری مقامی طور پر محفوظ ہو گئی۔',
    });
  };

  const handleDelete = async (id: string) => {
    await deleteVoiceBlob(id);
    onDeleteEntry(id);
    setConfirmDeleteId(null);
    setStatusBanner({
      tone: 'info',
      message: isEn ? 'Voice diary recording deleted.' : 'صوتی ریکارڈنگ حذف کر دی گئی۔',
    });
  };

  const filteredGroupedByDate = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    const filtered = voiceEntries.filter((e) => {
      if (!q) return true;
      return (
        e.title.toLowerCase().includes(q) ||
        e.content.toLowerCase().includes(q) ||
        (e.transcriptNote?.toLowerCase().includes(q) ?? false)
      );
    });
    const groups: { date: string; items: JournalEntry[] }[] = [];
    for (const item of filtered) {
      const dk = formatDateKey(new Date(item.createdAt));
      const existing = groups.find((g) => g.date === dk);
      if (existing) existing.items.push(item);
      else groups.push({ date: dk, items: [item] });
    }
    return groups;
  }, [voiceEntries, searchQuery]);

  return (
    <div className="space-y-5">
      {/* Header */}
      <div className="flex flex-wrap items-center justify-between gap-3 px-1">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onBack}
            aria-label={isEn ? 'Back' : 'واپس'}
            className="min-h-[42px] min-w-[42px] rounded-2xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 flex items-center justify-center text-slate-800 dark:text-white"
          >
            <ArrowLeft className={`h-4 w-4 ${!isEn ? 'rotate-180' : ''}`} />
          </button>
          <div>
            <h1 className="text-xl sm:text-2xl font-bold text-slate-900 dark:text-white">
              <BiText language={language} en="Smart Voice Diary" ur="اسمارٹ صوتی ڈائری" />
            </h1>
            <p className="text-xs sm:text-sm text-slate-600 dark:text-slate-300">
              <BiText
                language={language}
                en="Record, pause/resume, playback, organize by date, and search privately."
                ur="آواز ریکارڈ کریں، روک کر دوبارہ شروع کریں، سنیں، اور تاریخ کے لحاظ سے تلاش کریں۔"
              />
            </p>
          </div>
        </div>
      </div>

      {/* Privacy & Local vs External STT Transparency */}
      <LiquidGlassCard className="p-4 flex items-start gap-3 border-[#2E5E48]/30 dark:border-[#A8C9B5]/35 bg-[#A8C9B5]/18">
        <ShieldCheck className="h-5 w-5 text-[#2E5E48] dark:text-[#A8C9B5] shrink-0 mt-0.5" />
        <p className="text-xs text-slate-700 dark:text-slate-200 leading-relaxed">
          <BiText
            language={language}
            en="100% Local Audio Storage: Voice recordings are stored only inside your browser/device IndexedDB and are never uploaded. Optional live Speech-to-Text uses your browser's speech engine only when you explicitly tap it."
            ur="مکمل مقامی تحفظ: آپ کی صوتی ریکارڈنگ صرف آپ کے ڈیوائس میں محفوظ رہتی ہے اور کبھی اپ لوڈ نہیں ہوتی۔ اختیاری اسپیچ ٹو ٹیکسٹ صرف آپ کے بٹن دبانے پر براؤزر انجن استعمال کرتا ہے۔"
          />
        </p>
      </LiquidGlassCard>

      {statusBanner && (
        <LiquidGlassStatusBanner
          tone={statusBanner.tone}
          message={statusBanner.message}
          onDismiss={() => setStatusBanner(null)}
        />
      )}

      {/* Recorder & Metadata Studio */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-white">
            {editingEntry
              ? isEn
                ? 'Rename / Edit Voice Note'
                : 'صوتی نوٹ میں ترمیم'
              : isEn
              ? 'Voice Recorder Studio'
              : 'صوتی ریکارڈنگ اسٹوڈیو'}
          </h2>
          {editingEntry && (
            <button
              type="button"
              onClick={() => {
                setEditingEntry(null);
                setTitle('');
                setDescription('');
                setTranscriptNote('');
              }}
              className="min-h-[34px] px-3 rounded-xl bg-white/70 dark:bg-white/10 border border-white/80 dark:border-white/20 text-xs font-semibold flex items-center gap-1"
            >
              <X className="h-3.5 w-3.5" />
              <span>{isEn ? 'Cancel Edit' : 'ترمیم منسوخ'}</span>
            </button>
          )}
        </div>

        {!editingEntry && (
          <div className="p-4 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/80 dark:border-white/15 space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="flex items-center gap-3">
                <div
                  dir="ltr"
                  className="text-2xl font-bold tabular-nums text-slate-900 dark:text-white"
                >
                  {formatMMSS(elapsedSec)}
                </div>
                {recordState === 'recording' && (
                  <div className="flex items-end gap-1 h-6" aria-hidden="true">
                    {[0, 110, 220, 70, 170].map((delayMs, i) => (
                      <span
                        key={i}
                        className="voice-bar w-1.5 h-6 rounded-full"
                        style={{
                          animationDelay: `${delayMs}ms`,
                          backgroundColor: 'var(--humdam-accent)',
                        }}
                      />
                    ))}
                  </div>
                )}
                {recordState === 'paused' && (
                  <span className="text-xs font-bold text-amber-700 dark:text-amber-300">
                    {isEn ? 'Paused' : 'رکا ہوا'}
                  </span>
                )}
              </div>

              <div className="flex flex-wrap items-center gap-2">
                {recordState === 'idle' && (
                  <button
                    type="button"
                    onClick={startNewRecording}
                    className="min-h-[44px] px-4 rounded-2xl humdam-accent-btn text-xs sm:text-sm font-semibold flex items-center gap-2"
                  >
                    <Mic className="h-4 w-4" />
                    <span>{isEn ? 'Start Recording' : 'ریکارڈنگ شروع کریں'}</span>
                  </button>
                )}

                {recordState === 'recording' && (
                  <>
                    <button
                      type="button"
                      onClick={pauseRecording}
                      className="min-h-[42px] px-4 rounded-xl bg-amber-500/20 border border-amber-500/40 text-amber-900 dark:text-amber-200 text-xs font-semibold flex items-center gap-1.5"
                    >
                      <Pause className="h-4 w-4" />
                      <span>{isEn ? 'Pause' : 'توقف'}</span>
                    </button>
                    <button
                      type="button"
                      onClick={finishRecording}
                      className="min-h-[42px] px-4 rounded-xl bg-rose-600 text-white text-xs font-semibold flex items-center gap-1.5"
                    >
                      <Square className="h-3.5 w-3.5 fill-current" />
                      <span>{isEn ? 'Stop' : 'ختم کریں'}</span>
                    </button>
                  </>
                )}

                {recordState === 'paused' && (
                  <>
                    <button
                      type="button"
                      onClick={resumeRecording}
                      className="min-h-[42px] px-4 rounded-xl humdam-accent-btn text-xs font-semibold flex items-center gap-1.5"
                    >
                      <Play className="h-4 w-4" />
                      <span>{isEn ? 'Resume' : 'دوبارہ چلائیں'}</span>
                    </button>
                    <button
                      type="button"
                      onClick={finishRecording}
                      className="min-h-[42px] px-4 rounded-xl bg-rose-600 text-white text-xs font-semibold flex items-center gap-1.5"
                    >
                      <Square className="h-3.5 w-3.5 fill-current" />
                      <span>{isEn ? 'Done' : 'مکمل'}</span>
                    </button>
                  </>
                )}

                {recordState === 'ready' && previewUrl && (
                  <div className="flex flex-wrap items-center gap-2">
                    <audio controls src={previewUrl} className="h-9 max-w-[230px]" />
                    <button
                      type="button"
                      onClick={discardRecording}
                      aria-label="Discard recording"
                      className="min-h-[38px] px-3 rounded-xl text-rose-600 dark:text-rose-300 bg-rose-500/10 text-xs font-semibold flex items-center gap-1"
                    >
                      <Trash2 className="h-3.5 w-3.5" />
                      <span>{isEn ? 'Discard' : 'ختم'}</span>
                    </button>
                  </div>
                )}
              </div>
            </div>

            {micError && <LiquidGlassStatusBanner tone="warning" message={micError} />}
          </div>
        )}

        <form onSubmit={handleSaveRecording} className="space-y-3">
          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder={
              isEn ? 'Voice note title (optional)...' : 'صوتی نوٹ کا عنوان (اختیاری)...'
            }
            className="w-full min-h-[42px] px-3.5 rounded-xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 text-sm text-slate-900 dark:text-white"
          />

          <textarea
            rows={2}
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder={
              isEn ? 'Optional description or context...' : 'اختیاری تفصیل یا یادداشت...'
            }
            className="w-full p-3.5 rounded-xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 text-sm text-slate-900 dark:text-white"
          />

          <div className="space-y-1.5">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <span className="text-xs font-semibold text-slate-700 dark:text-slate-200">
                {isEn
                  ? 'Optional Transcript / Keywords Note'
                  : 'اختیاری تحریری خلاصہ (ٹرانسکرپٹ)'}
              </span>
              <button
                type="button"
                onClick={toggleOptionalSpeechNote}
                className={`min-h-[32px] px-3 rounded-xl text-xs font-semibold border ${
                  sttActive
                    ? 'bg-rose-600 text-white border-rose-600'
                    : 'bg-white/70 dark:bg-white/10 border-white/80 dark:border-white/20 humdam-accent-text'
                }`}
              >
                {sttActive
                  ? isEn
                    ? 'Stop Speech-to-Text'
                    : 'اسپیچ ٹو ٹیکسٹ روکیں'
                  : isEn
                  ? 'Use Browser Speech-to-Text (External Engine)'
                  : 'براؤزر اسپیچ ٹو ٹیکسٹ (بیرونی انجن)'}
              </button>
            </div>
            <textarea
              rows={2}
              value={transcriptNote}
              onChange={(e) => setTranscriptNote(e.target.value)}
              placeholder={
                isEn
                  ? 'Write keywords or optional transcript locally so you can search easily later...'
                  : 'تلاش میں آسانی کے لیے الفاظ یا خلاصہ مقامی طور پر لکھیں...'
              }
              className="w-full p-3.5 rounded-xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 text-xs sm:text-sm text-slate-900 dark:text-white"
            />
          </div>

          <div className="flex justify-end">
            <button
              type="submit"
              disabled={!editingEntry && !recordedBlob}
              className="min-h-[44px] px-5 rounded-2xl humdam-accent-btn text-xs sm:text-sm font-semibold flex items-center gap-2 disabled:opacity-45 disabled:cursor-not-allowed"
            >
              <Save className="h-4 w-4" />
              <span>
                {editingEntry
                  ? isEn
                    ? 'Update Voice Entry'
                    : 'اپ ڈیٹ کریں'
                  : isEn
                  ? 'Save Voice Diary'
                  : 'صوتی ڈائری محفوظ کریں'}
              </span>
            </button>
          </div>
        </form>
      </LiquidGlassCard>

      {/* Search Bar */}
      {voiceEntries.length > 0 && (
        <LiquidGlassCard className="p-4">
          <div className="relative">
            <Search className="h-4 w-4 text-slate-400 absolute top-1/2 -translate-y-1/2 start-3.5 pointer-events-none" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder={
                isEn
                  ? 'Search voice recordings by title, description, or note...'
                  : 'عنوان، تفصیل یا نوٹ کے ذریعے صوتی ریکارڈنگ تلاش کریں...'
              }
              className="w-full min-h-[42px] ps-10 pe-4 rounded-2xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 text-sm text-slate-900 dark:text-white"
            />
          </div>
        </LiquidGlassCard>
      )}

      {/* Date-Grouped Voice Notes List */}
      {filteredGroupedByDate.length === 0 ? (
        <LiquidGlassCard className="p-8 text-center text-sm text-slate-600 dark:text-slate-300">
          {voiceEntries.length === 0
            ? isEn
              ? 'No voice recordings yet. Tap "Start Recording" above whenever you want to speak privately.'
              : 'ابھی تک کوئی صوتی ریکارڈنگ محفوظ نہیں۔ اوپر سے نئی ریکارڈنگ شروع کریں۔'
            : isEn
            ? 'No voice recordings match your search.'
            : 'آپ کی تلاش کے مطابق کوئی صوتی نوٹ نہیں ملا۔'}
        </LiquidGlassCard>
      ) : (
        <div className="space-y-5">
          {filteredGroupedByDate.map((group) => (
            <div key={group.date} className="space-y-3">
              <h3 className="text-xs font-bold uppercase tracking-wide humdam-accent-text px-1">
                {formatReadableDate(group.date, language)} ({group.items.length})
              </h3>
              {group.items.map((item) => (
                <LiquidGlassCard key={item.id} className="p-4 sm:p-5 space-y-3">
                  <div className="flex items-start justify-between gap-3">
                    <div className="space-y-1 min-w-0">
                      <h4 className="text-base font-bold text-slate-900 dark:text-white">
                        {item.title}
                      </h4>
                      <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums">
                        {formatEpochTime(item.createdAt)} ·{' '}
                        {formatMMSS(item.voiceNoteDurationSec ?? 0)}
                      </div>
                    </div>

                    {confirmDeleteId === item.id ? (
                      <div className="flex items-center gap-1.5 shrink-0">
                        <button
                          type="button"
                          onClick={() => handleDelete(item.id)}
                          className="min-h-[34px] px-3 rounded-xl bg-rose-600 text-white text-xs font-semibold"
                        >
                          {isEn ? 'Delete' : 'حذف'}
                        </button>
                        <button
                          type="button"
                          onClick={() => setConfirmDeleteId(null)}
                          className="min-h-[34px] px-2.5 rounded-xl bg-white/70 dark:bg-white/10 text-xs font-semibold"
                        >
                          {isEn ? 'Cancel' : 'منسوخ'}
                        </button>
                      </div>
                    ) : (
                      <div className="flex items-center gap-1 shrink-0">
                        <button
                          type="button"
                          onClick={() => {
                            setEditingEntry(item);
                            setTitle(item.title);
                            setDescription(item.content);
                            setTranscriptNote(item.transcriptNote ?? '');
                            window.scrollTo({ top: 0, behavior: 'smooth' });
                          }}
                          aria-label="Rename or edit voice entry"
                          className="min-h-[38px] min-w-[38px] rounded-xl text-slate-500 hover:humdam-accent-text flex items-center justify-center"
                        >
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() => setConfirmDeleteId(item.id)}
                          aria-label="Delete voice entry"
                          className="min-h-[38px] min-w-[38px] rounded-xl text-slate-500 hover:text-rose-600 flex items-center justify-center"
                        >
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>
                    )}
                  </div>

                  {item.content && (
                    <p className="text-xs sm:text-sm text-slate-700 dark:text-slate-200 leading-relaxed">
                      {item.content}
                    </p>
                  )}

                  {item.transcriptNote && (
                    <div className="p-3 rounded-xl bg-white/55 dark:bg-white/6 border border-white/75 dark:border-white/15 text-xs text-slate-700 dark:text-slate-200">
                      <span className="font-bold humdam-accent-text">
                        {isEn ? 'Transcript Note: ' : 'تحریری خلاصہ: '}
                      </span>
                      {item.transcriptNote}
                    </div>
                  )}

                  <AudioPlayerBox
                    entryId={item.id}
                    durationSec={item.voiceNoteDurationSec}
                    language={language}
                  />
                </LiquidGlassCard>
              ))}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
