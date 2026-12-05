import React, { useEffect, useState } from 'react';
import { Bell, BellOff, Calendar, Clock, Lock, MailOpen, Trash2 } from 'lucide-react';
import type { FutureLetter, LanguageMode } from '../types/humdam';
import {
  addDaysToToday,
  countdownPartsUntilUnlock,
  daysUntilUnlock,
  formatReadableDate,
  getTodayKey,
} from '../utils/offlineStorage';
import { BiText, LiquidGlassCard, LiquidGlassStatusBanner } from './LiquidGlass';

interface FutureLettersViewProps {
  language: LanguageMode;
  letters: FutureLetter[];
  openComposerInitially?: boolean;
  onAddLetter: (letter: FutureLetter) => void;
  onOpenLetter: (id: string) => void;
  onDeleteLetter: (id: string) => void;
  onToggleReminder?: (id: string) => void;
}

export const FutureLettersView: React.FC<FutureLettersViewProps> = ({
  language,
  letters,
  openComposerInitially = false,
  onAddLetter,
  onOpenLetter,
  onDeleteLetter,
  onToggleReminder,
}) => {
  const [showComposer, setShowComposer] = useState(openComposerInitially || letters.length === 0);
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [unlockDate, setUnlockDate] = useState(addDaysToToday(30));
  const [reminderOnSeal, setReminderOnSeal] = useState(true);
  const [filterMode, setFilterMode] = useState<'all' | 'ready' | 'sealed'>('all');
  const [activeLetterId, setActiveLetterId] = useState<string | null>(null);
  const [confirmDeleteId, setConfirmDeleteId] = useState<string | null>(null);
  const [statusBanner, setStatusBanner] = useState<{
    tone: 'success' | 'warning';
    message: string;
  } | null>(null);
  const [, setTick] = useState(0);

  useEffect(() => {
    if (openComposerInitially) {
      setShowComposer(true);
    }
  }, [openComposerInitially]);

  useEffect(() => {
    const id = window.setInterval(() => setTick((t) => t + 1), 60000);
    return () => window.clearInterval(id);
  }, []);

  const today = getTodayKey();

  const handleSealLetter = (e: React.FormEvent) => {
    e.preventDefault();
    if (!content.trim()) {
      setStatusBanner({
        tone: 'warning',
        message:
          language === 'en'
            ? 'Please write a short message before sealing the capsule.'
            : 'کیپسول مقفل کرنے سے پہلے خط میں کچھ تحریر کریں۔',
      });
      return;
    }
    if (!unlockDate || unlockDate < today) {
      setStatusBanner({
        tone: 'warning',
        message:
          language === 'en'
            ? 'Please select today or a future unlock date.'
            : 'براہ کرم آج یا آنے والے کل کی تاریخ منتخب کریں۔',
      });
      return;
    }
    const newLetter: FutureLetter = {
      id: `letter-${Date.now()}`,
      title:
        title.trim() ||
        (language === 'en' ? 'A Letter to My Future Self' : 'مستقبل کے اپنے نام ایک خط'),
      content: content.trim(),
      createdAt: Date.now(),
      unlockDate,
      reminderEnabled: reminderOnSeal,
    };
    onAddLetter(newLetter);
    setTitle('');
    setContent('');
    setUnlockDate(addDaysToToday(30));
    setReminderOnSeal(true);
    setShowComposer(false);
    setStatusBanner({
      tone: 'success',
      message:
        language === 'en'
          ? `Time Capsule sealed until ${unlockDate}.`
          : `ٹائم کیپسول ${unlockDate} تک محفوظ کر دیا گیا۔`,
    });
  };

  const presets = [
    { days: 7, ur: '1 ہفتہ', en: '1 Week' },
    { days: 30, ur: '1 ماہ', en: '1 Month' },
    { days: 90, ur: '3 ماہ', en: '3 Months' },
    { days: 180, ur: '6 ماہ', en: '6 Months' },
    { days: 365, ur: '1 سال', en: '1 Year' },
  ];

  const readyLetters = letters.filter((l) => daysUntilUnlock(l.unlockDate) <= 0);
  const sealedLetters = letters.filter((l) => daysUntilUnlock(l.unlockDate) > 0);
  const viewingLetter = letters.find((l) => l.id === activeLetterId);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4 px-1">
        <div className="space-y-1">
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
            <BiText
              language={language}
              en="Time Capsule — Future Letters"
              ur="ٹائم کیپسول — مستقبل کے نام خطوط"
            />
          </h1>
          <p className="text-sm text-slate-600 dark:text-slate-300">
            <BiText
              language={language}
              en="Seal warm notes inside private capsules until your chosen day arrives."
              ur="آنے والے کل کے لیے پیار بھرے خطوط تاریخ مقرر کر کے مقفل کریں"
            />
          </p>
        </div>

        <button
          type="button"
          onClick={() => setShowComposer((v) => !v)}
          className="min-h-[42px] px-4 py-2 rounded-lg humdam-accent-btn text-xs sm:text-sm font-semibold whitespace-nowrap"
        >
          {showComposer
            ? language === 'en'
              ? 'Close'
              : 'بند کریں'
            : language === 'en'
            ? 'Write Future Letter'
            : 'نیا خط لکھیں'}
        </button>
      </div>

      {statusBanner && (
        <LiquidGlassStatusBanner
          tone={statusBanner.tone}
          message={statusBanner.message}
          onDismiss={() => setStatusBanner(null)}
        />
      )}

      {/* Filter Bar (All / Ready / Sealed) */}
      {letters.length > 0 && (
        <LiquidGlassCard className="p-2">
          <div className="grid grid-cols-3 gap-2">
            {(
              [
                {
                  id: 'all',
                  en: `All (${letters.length})`,
                  ur: `سب (${letters.length})`,
                },
                {
                  id: 'ready',
                  en: `Ready (${readyLetters.length})`,
                  ur: `تیار (${readyLetters.length})`,
                },
                {
                  id: 'sealed',
                  en: `Sealed (${sealedLetters.length})`,
                  ur: `مقفل (${sealedLetters.length})`,
                },
              ] as const
            ).map((tab) => (
              <button
                key={tab.id}
                type="button"
                onClick={() => setFilterMode(tab.id)}
                className={`min-h-[38px] px-2.5 rounded-lg text-xs font-semibold text-center transition-colors duration-150 ease-out ${
                  filterMode === tab.id
                    ? 'humdam-accent-btn'
                    : 'text-slate-700 dark:text-slate-200 hover:bg-[#F1F5F9] dark:hover:bg-[#21252F]'
                }`}
              >
                {language === 'en' ? tab.en : tab.ur}
              </button>
            ))}
          </div>
        </LiquidGlassCard>
      )}

      {showComposer && (
        <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
          <form onSubmit={handleSealLetter} className="space-y-4">
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder={
                language === 'en'
                  ? 'Letter title (e.g., To me next season)'
                  : 'خط کا عنوان (مثلاً: اگلے موسم کے میرے نام)'
              }
              className="w-full min-h-[44px] px-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm font-medium text-slate-900 dark:text-white placeholder:text-slate-400 focus:outline-2 focus:outline-[#1E293B] dark:focus:outline-slate-200"
            />

            <textarea
              rows={5}
              value={content}
              onChange={(e) => setContent(e.target.value)}
              placeholder={
                language === 'en'
                  ? 'Dear future me, hope your day is calm and bright...'
                  : 'پیارے مستقبل کے میں، امید ہے آج تم مسکرا رہے ہو...'
              }
              className="w-full p-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm text-slate-900 dark:text-white placeholder:text-slate-400 focus:outline-2 focus:outline-[#1E293B] dark:focus:outline-slate-200 leading-relaxed"
            />

            <div className="space-y-2.5 pt-1">
              <div className="flex items-center gap-2 text-xs sm:text-sm font-semibold text-slate-800 dark:text-slate-100">
                <Calendar className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
                <span>
                  {language === 'en' ? 'Choose Unlock Date' : 'خط کھلنے کی تاریخ منتخب کریں'}
                </span>
              </div>

              <div className="flex flex-wrap items-center gap-2">
                {presets.map((p) => {
                  const target = addDaysToToday(p.days);
                  const active = unlockDate === target;
                  return (
                    <button
                      key={p.days}
                      type="button"
                      onClick={() => setUnlockDate(target)}
                      className={`min-h-[38px] px-3 rounded-lg text-xs font-semibold transition-colors duration-150 ease-out whitespace-nowrap ${
                        active
                          ? 'humdam-accent-btn'
                          : 'bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-100 hover:bg-slate-200 dark:hover:bg-[#2A303C]'
                      }`}
                    >
                      {language === 'en' ? p.en : p.ur}
                    </button>
                  );
                })}

                <input
                  type="date"
                  min={today}
                  value={unlockDate}
                  onChange={(e) => setUnlockDate(e.target.value)}
                  className="min-h-[38px] px-3 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-xs font-medium text-slate-900 dark:text-white tabular-nums"
                />
              </div>

              <div className="pt-1">
                <button
                  type="button"
                  onClick={() => setReminderOnSeal((v) => !v)}
                  className={`min-h-[38px] px-3.5 rounded-lg text-xs font-semibold inline-flex items-center gap-2 transition-colors duration-150 ease-out ${
                    reminderOnSeal
                      ? 'humdam-accent-btn'
                      : 'bg-[#F1F5F9] dark:bg-[#21252F] text-slate-700 dark:text-slate-200'
                  }`}
                >
                  {reminderOnSeal ? (
                    <Bell className="h-4 w-4" strokeWidth={1.75} />
                  ) : (
                    <BellOff className="h-4 w-4" strokeWidth={1.75} />
                  )}
                  <span>
                    {language === 'en'
                      ? reminderOnSeal
                        ? 'Unlock Reminder: On'
                        : 'Unlock Reminder: Off'
                      : reminderOnSeal
                      ? 'کھلنے کی یاددہانی: آن'
                      : 'کھلنے کی یاددہانی: بند'}
                  </span>
                </button>
              </div>
            </div>

            <div className="flex justify-end pt-2">
              <button
                type="submit"
                disabled={!content.trim()}
                className="min-h-[44px] px-6 rounded-lg humdam-accent-btn text-sm font-semibold disabled:opacity-45 disabled:cursor-not-allowed"
              >
                {language === 'en' ? 'Seal Time Capsule' : 'ٹائم کیپسول مقفل کریں'}
              </button>
            </div>
          </form>
        </LiquidGlassCard>
      )}

      {/* Reveal Card when Opened */}
      {viewingLetter && (
        <LiquidGlassCard as="article" className="p-6 sm:p-7 space-y-4 border-emerald-500/50">
          <div className="flex items-start justify-between gap-3 border-b border-[#E5E7EB] dark:border-[#262A34] pb-3">
            <div className="space-y-1">
              <div className="flex items-center gap-1.5 text-xs font-bold text-emerald-700 dark:text-emerald-400">
                <MailOpen className="h-4 w-4" strokeWidth={1.75} />
                <span>{language === 'en' ? 'Time Capsule Revealed' : 'ٹائم کیپسول کھل گیا'}</span>
              </div>
              <h2 className="text-lg font-bold text-slate-900 dark:text-white">
                {viewingLetter.title}
              </h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">
                {language === 'en' ? 'Written on' : 'تحریر کی تاریخ'}{' '}
                {formatReadableDate(viewingLetter.createdAt, language)}
              </p>
            </div>
            <button
              type="button"
              onClick={() => setActiveLetterId(null)}
              className="min-h-[38px] px-3.5 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold text-slate-800 dark:text-slate-100"
            >
              {language === 'en' ? 'Close' : 'بند کریں'}
            </button>
          </div>
          <p className="text-sm sm:text-base text-slate-800 dark:text-slate-100 whitespace-pre-wrap leading-relaxed">
            {viewingLetter.content}
          </p>
        </LiquidGlassCard>
      )}

      {/* Ready to Open Capsules */}
      {filterMode !== 'sealed' && readyLetters.length > 0 && (
        <div className="space-y-3">
          <h2 className="text-sm font-bold text-slate-800 dark:text-slate-100 px-1">
            <BiText language={language} en="Unlocked Capsules" ur="کھلنے کے لیے تیار خطوط" />
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {readyLetters.map((letter) => (
              <LiquidGlassCard key={letter.id} className="p-5 flex items-center justify-between gap-3 border-emerald-500/40">
                <div className="space-y-1 min-w-0">
                  <div className="flex items-center gap-2 text-emerald-700 dark:text-emerald-400 text-xs font-bold">
                    <MailOpen className="h-4 w-4 shrink-0" strokeWidth={1.75} />
                    <span>
                      {letter.openedAt
                        ? language === 'en'
                          ? 'Opened'
                          : 'کھولا جا چکا'
                        : language === 'en'
                        ? 'Ready to Reveal'
                        : 'کھلنے کے لیے تیار'}
                    </span>
                  </div>
                  <h3 className="text-base font-bold text-slate-900 dark:text-white truncate">
                    {letter.title}
                  </h3>
                  <p className="text-xs text-slate-500 dark:text-slate-400">
                    {formatReadableDate(letter.createdAt, language)}
                  </p>
                </div>

                <div className="flex items-center gap-1.5 shrink-0">
                  <button
                    type="button"
                    onClick={() => {
                      onOpenLetter(letter.id);
                      setActiveLetterId(letter.id);
                    }}
                    className="min-h-[38px] px-4 rounded-lg humdam-accent-btn text-xs font-semibold whitespace-nowrap"
                  >
                    {language === 'en' ? 'Reveal' : 'کھولیں'}
                  </button>
                  <button
                    type="button"
                    onClick={() =>
                      confirmDeleteId === letter.id
                        ? onDeleteLetter(letter.id)
                        : setConfirmDeleteId(letter.id)
                    }
                    aria-label="Delete letter"
                    className="min-h-[38px] min-w-[38px] rounded-lg text-slate-500 hover:text-rose-600 dark:text-slate-300 flex items-center justify-center transition-colors duration-150 ease-out"
                  >
                    <Trash2 className="h-4 w-4" strokeWidth={1.75} />
                  </button>
                </div>
              </LiquidGlassCard>
            ))}
          </div>
        </div>
      )}

      {/* Sealed Envelope Cards */}
      {filterMode !== 'ready' && (
        <div className="space-y-3">
          <h2 className="text-sm font-bold text-slate-800 dark:text-slate-100 px-1">
            <BiText language={language} en="Sealed Time Capsules" ur="مقفل ٹائم کیپسول" />
          </h2>
          {sealedLetters.length === 0 ? (
            <LiquidGlassCard className="p-7 text-center text-sm text-slate-600 dark:text-slate-300">
              <BiText
                language={language}
                en="No sealed capsules yet. Write a cheerful note to greet your future self."
                ur="کوئی مقفل خط موجود نہیں۔ مستقبل کے اپنے آپ کے لیے ایک خوشگوار خط لکھیں۔"
              />
            </LiquidGlassCard>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {sealedLetters.map((letter) => {
                const cd = countdownPartsUntilUnlock(letter.unlockDate);
                const reminderOn = letter.reminderEnabled !== false;
                return (
                  <LiquidGlassCard key={letter.id} className="p-5 space-y-3">
                    <div className="flex items-start justify-between gap-3">
                      <div className="space-y-1 min-w-0">
                        <div className="flex items-center gap-2 text-xs font-bold humdam-accent-text">
                          <Lock className="h-4 w-4 shrink-0" strokeWidth={1.75} />
                          <span>{language === 'en' ? 'Sealed Envelope' : 'مقفل لفافہ'}</span>
                        </div>
                        <h3 className="text-base font-bold text-slate-900 dark:text-white truncate">
                          {letter.title}
                        </h3>
                      </div>

                      {confirmDeleteId === letter.id ? (
                        <div className="flex items-center gap-1 shrink-0">
                          <button
                            type="button"
                            onClick={() => {
                              onDeleteLetter(letter.id);
                              setConfirmDeleteId(null);
                            }}
                            className="min-h-[34px] px-2.5 rounded-lg bg-rose-600 text-white text-xs font-semibold"
                          >
                            {language === 'en' ? 'Delete' : 'حذف'}
                          </button>
                          <button
                            type="button"
                            onClick={() => setConfirmDeleteId(null)}
                            className="min-h-[34px] px-2.5 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs"
                          >
                            {language === 'en' ? 'Cancel' : 'نہیں'}
                          </button>
                        </div>
                      ) : (
                        <div className="flex items-center gap-1 shrink-0">
                          {onToggleReminder && (
                            <button
                              type="button"
                              onClick={() => onToggleReminder(letter.id)}
                              aria-label={
                                reminderOn ? 'Disable capsule reminder' : 'Enable capsule reminder'
                              }
                              title={
                                language === 'en'
                                  ? reminderOn
                                    ? 'Reminder On'
                                    : 'Reminder Off'
                                  : reminderOn
                                  ? 'یاددہانی آن'
                                  : 'یاددہانی بند'
                              }
                              className={`min-h-[36px] min-w-[36px] rounded-lg flex items-center justify-center transition-colors duration-150 ease-out ${
                                reminderOn
                                  ? 'bg-[#F1F5F9] dark:bg-[#21252F] humdam-accent-text'
                                  : 'text-slate-400 dark:text-slate-500 hover:text-slate-700'
                              }`}
                            >
                              {reminderOn ? (
                                <Bell className="h-4 w-4" strokeWidth={1.75} />
                              ) : (
                                <BellOff className="h-4 w-4" strokeWidth={1.75} />
                              )}
                            </button>
                          )}
                          <button
                            type="button"
                            onClick={() => setConfirmDeleteId(letter.id)}
                            aria-label="Delete sealed letter"
                            className="min-h-[36px] min-w-[36px] rounded-lg text-slate-500 hover:text-rose-600 dark:text-slate-300 flex items-center justify-center transition-colors duration-150 ease-out"
                          >
                            <Trash2 className="h-4 w-4" strokeWidth={1.75} />
                          </button>
                        </div>
                      )}
                    </div>

                    <div className="flex flex-wrap items-center justify-between gap-2 pt-2.5 border-t border-[#E5E7EB] dark:border-[#262A34]">
                      <div className="flex items-center gap-1.5 px-2.5 py-1 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-bold humdam-accent-text tabular-nums" dir="ltr">
                        <Clock className="h-4 w-4" strokeWidth={1.75} />
                        <span>
                          {cd.days}d : {cd.hours}h : {cd.mins}m
                        </span>
                      </div>
                      <span className="text-xs text-slate-500 dark:text-slate-400 tabular-nums" dir="ltr">
                        {language === 'en' ? 'Unlocks' : 'تاریخ'}: {letter.unlockDate}
                      </span>
                    </div>
                  </LiquidGlassCard>
                );
              })}
            </div>
          )}
        </div>
      )}
    </div>
  );
};
