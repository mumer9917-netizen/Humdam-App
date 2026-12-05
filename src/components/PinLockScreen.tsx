import React, { useEffect, useState } from 'react';
import { Delete, KeyRound, Lock, ShieldQuestion, X } from 'lucide-react';
import type { LanguageMode, UserPreferences } from '../types/humdam';
import {
  hasRecoveryConfigured,
  verifyUserPin,
  verifyUserRecoveryAnswer,
  verifyUserRecoveryKey,
} from '../utils/offlineStorage';
import {
  BiText,
  BrandEmblem,
  LiquidGlassCard,
  LiquidGlassStatusBanner,
} from './LiquidGlass';

interface PinLockScreenProps {
  language: LanguageMode;
  preferences: UserPreferences;
  onUnlock: () => void;
  onRecoverPin: (newPin: string) => void;
}

const MAX_ATTEMPTS = 5;
const COOLDOWN_SECONDS = 30;

export const PinLockScreen: React.FC<PinLockScreenProps> = ({
  language,
  preferences,
  onUnlock,
  onRecoverPin,
}) => {
  const { preferredName } = preferences;
  const [entered, setEntered] = useState('');
  const [error, setError] = useState(false);
  const [failedAttempts, setFailedAttempts] = useState(0);
  const [cooldownSec, setCooldownSec] = useState(0);

  // Offline PIN Recovery modal state
  const [showRecoveryModal, setShowRecoveryModal] = useState(false);
  const [recoveryMethod, setRecoveryMethod] = useState<'question' | 'key'>(() =>
    preferences.pinRecoveryQuestion && preferences.pinRecoveryAnswerHash ? 'question' : 'key'
  );
  const [answerInput, setAnswerInput] = useState('');
  const [keyInput, setKeyInput] = useState('');
  const [recoveryVerified, setRecoveryVerified] = useState(false);
  const [newPinInput, setNewPinInput] = useState('');
  const [confirmPinInput, setConfirmPinInput] = useState('');
  const [recoveryError, setRecoveryError] = useState('');

  useEffect(() => {
    if (cooldownSec <= 0) return;
    const t = window.setTimeout(() => {
      setCooldownSec((s) => {
        if (s <= 1) {
          setFailedAttempts(0);
          return 0;
        }
        return s - 1;
      });
    }, 1000);
    return () => window.clearTimeout(t);
  }, [cooldownSec]);

  const handleDigit = (digit: string) => {
    if (cooldownSec > 0 || entered.length >= 4) return;
    const next = entered + digit;
    setError(false);
    setEntered(next);
    if (next.length === 4) {
      if (verifyUserPin(preferences, next)) {
        setFailedAttempts(0);
        onUnlock();
      } else {
        setTimeout(() => {
          setError(true);
          setEntered('');
          setFailedAttempts((prev) => {
            const updated = prev + 1;
            if (updated >= MAX_ATTEMPTS) {
              setCooldownSec(COOLDOWN_SECONDS);
            }
            return updated;
          });
        }, 160);
      }
    }
  };

  const handleBackspace = () => {
    if (cooldownSec > 0) return;
    setError(false);
    setEntered((prev) => prev.slice(0, -1));
  };

  const openRecovery = () => {
    setRecoveryMethod(
      preferences.pinRecoveryQuestion && preferences.pinRecoveryAnswerHash ? 'question' : 'key'
    );
    setAnswerInput('');
    setKeyInput('');
    setRecoveryVerified(false);
    setNewPinInput('');
    setConfirmPinInput('');
    setRecoveryError('');
    setShowRecoveryModal(true);
  };

  const handleVerifyRecovery = (e: React.FormEvent) => {
    e.preventDefault();
    setRecoveryError('');
    const ok =
      recoveryMethod === 'question'
        ? verifyUserRecoveryAnswer(preferences, answerInput)
        : verifyUserRecoveryKey(preferences, keyInput);
    if (ok) {
      setRecoveryVerified(true);
    } else {
      setRecoveryError(
        language === 'en'
          ? 'Verification did not match our offline record. Please check carefully.'
          : 'تصدیق محفوظ ریکارڈ سے مطابقت نہیں رکھتی۔ براہ کرم درست تفصیل درج کریں۔'
      );
    }
  };

  const handleSaveRecoveredPin = (e: React.FormEvent) => {
    e.preventDefault();
    setRecoveryError('');
    if (!/^\d{4}$/.test(newPinInput)) {
      setRecoveryError(
        language === 'en'
          ? 'Please enter a valid 4-digit numeric PIN.'
          : 'براہ کرم 4 ہندسوں کا نیا پن کوڈ درج کریں۔'
      );
      return;
    }
    if (newPinInput !== confirmPinInput) {
      setRecoveryError(
        language === 'en'
          ? 'New PIN confirmation does not match.'
          : 'دونوں پن کوڈ آپس میں نہیں ملتے۔'
      );
      return;
    }
    onRecoverPin(newPinInput);
    setShowRecoveryModal(false);
    onUnlock();
  };

  const digits = ['1', '2', '3', '4', '5', '6', '7', '8', '9'];
  const recoveryAvailable = hasRecoveryConfigured(preferences);
  const hasQuestionOption = Boolean(
    preferences.pinRecoveryQuestion && preferences.pinRecoveryAnswerHash
  );
  const hasKeyOption = Boolean(preferences.pinRecoveryKeyHash);

  return (
    <div className="humdam-ambient-bg min-h-screen w-full flex items-center justify-center p-4 sm:p-6">
      <LiquidGlassCard className="w-full max-w-md p-6 sm:p-8 text-center">
        <div className="flex flex-col items-center gap-2.5 mb-6">
          <BrandEmblem size="lg" />
          <div className="flex items-center gap-1.5 text-slate-600 dark:text-slate-300 text-xs font-medium">
            <Lock className="h-4 w-4" strokeWidth={1.75} />
            <span className={language === 'ur' ? 'font-urdu text-sm' : ''}>
              {language === 'ur' ? 'ہمدم' : 'Humdam'}
            </span>
          </div>
          <h1 className="text-xl font-semibold text-slate-900 dark:text-white text-balance">
            <BiText
              language={language}
              ur={preferredName ? `خوش آمدید، ${preferredName}` : 'ذاتی پن کوڈ درج کریں'}
              en={preferredName ? `Welcome back, ${preferredName}` : 'Enter your private PIN'}
            />
          </h1>
          <p className="text-sm text-slate-600 dark:text-slate-300">
            <BiText
              language={language}
              ur="آپ کی ڈائری اور مستقبل کے خطوط محفوظ ہیں"
              en="Your diary and future letters stay locked locally"
            />
          </p>
        </div>

        {/* 4-dot PIN progress indicator */}
        <div className="flex items-center justify-center gap-4 my-5" dir="ltr" aria-label="PIN digits">
          {[0, 1, 2, 3].map((idx) => {
            const filled = idx < entered.length;
            return (
              <div
                key={idx}
                className={`h-3.5 w-3.5 rounded-full border transition-all duration-150 ease-out ${
                  error || cooldownSec > 0
                    ? 'border-rose-500 bg-rose-500/40'
                    : filled
                    ? 'border-[#1E293B] bg-[#1E293B] dark:border-slate-200 dark:bg-slate-200 scale-110'
                    : 'border-slate-300 dark:border-slate-600 bg-transparent'
                }`}
              />
            );
          })}
        </div>

        {cooldownSec > 0 ? (
          <LiquidGlassStatusBanner
            tone="warning"
            className="mb-4 text-start"
            message={
              language === 'en'
                ? `Too many attempts. Please wait ${cooldownSec}s before trying again.`
                : `کئی غلط کوششوں کی وجہ سے ${cooldownSec} سیکنڈ انتظار کریں۔`
            }
          />
        ) : (
          error && (
            <LiquidGlassStatusBanner
              tone="error"
              className="mb-4 text-start"
              message={
                language === 'en'
                  ? `Incorrect PIN (${failedAttempts}/${MAX_ATTEMPTS} attempts).`
                  : `غلط پن کوڈ (${failedAttempts}/${MAX_ATTEMPTS} کوششیں)۔`
              }
            />
          )
        )}

        <div className="grid grid-cols-3 gap-2.5 max-w-[264px] mx-auto" dir="ltr">
          {digits.map((d) => (
            <button
              key={d}
              type="button"
              disabled={cooldownSec > 0}
              onClick={() => handleDigit(d)}
              className="min-h-[54px] rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] hover:bg-slate-200 dark:hover:bg-[#2A303C] text-lg font-semibold text-slate-900 dark:text-white tabular-nums transition-colors duration-150 ease-out active:scale-95 disabled:opacity-45 focus-visible:outline-2 focus-visible:outline-[#1E293B] dark:focus-visible:outline-slate-200"
            >
              {d}
            </button>
          ))}
          <div />
          <button
            type="button"
            disabled={cooldownSec > 0}
            onClick={() => handleDigit('0')}
            className="min-h-[54px] rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] hover:bg-slate-200 dark:hover:bg-[#2A303C] text-lg font-semibold text-slate-900 dark:text-white tabular-nums transition-colors duration-150 ease-out active:scale-95 disabled:opacity-45 focus-visible:outline-2 focus-visible:outline-[#1E293B] dark:focus-visible:outline-slate-200"
          >
            0
          </button>
          <button
            type="button"
            disabled={cooldownSec > 0}
            onClick={handleBackspace}
            aria-label="Delete digit"
            className="min-h-[54px] rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] hover:bg-slate-200 dark:hover:bg-[#2A303C] flex items-center justify-center text-slate-700 dark:text-slate-200 transition-colors duration-150 ease-out active:scale-95 disabled:opacity-45 focus-visible:outline-2 focus-visible:outline-[#1E293B] dark:focus-visible:outline-slate-200"
          >
            <Delete className="h-5 w-5" strokeWidth={1.75} />
          </button>
        </div>

        <div className="mt-6 pt-4 border-t border-[#E5E7EB] dark:border-[#262A34] flex justify-center">
          <button
            type="button"
            onClick={openRecovery}
            className="min-h-[42px] px-4 rounded-lg text-xs sm:text-sm font-semibold humdam-accent-text hover:bg-[#F1F5F9] dark:hover:bg-[#21252F] flex items-center gap-1.5 transition-colors duration-150 ease-out"
          >
            <KeyRound className="h-4 w-4" strokeWidth={1.75} />
            <span>{language === 'en' ? 'Forgot PIN?' : 'پن بھول گئے؟'}</span>
          </button>
        </div>
      </LiquidGlassCard>

      {/* Offline PIN Recovery Modal */}
      {showRecoveryModal && (
        <div
          className="fixed inset-0 z-50 bg-slate-950/50 flex items-center justify-center p-4"
          onClick={() => setShowRecoveryModal(false)}
        >
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-md text-start">
            <LiquidGlassCard className="p-6 space-y-4">
              <div className="flex items-start justify-between gap-3">
                <div className="space-y-1">
                  <h2 className="text-lg font-bold text-slate-900 dark:text-white">
                    {language === 'en' ? 'Offline PIN Recovery' : 'آف لائن پن بحالی'}
                  </h2>
                  <p className="text-xs text-slate-600 dark:text-slate-300">
                    {language === 'en'
                      ? 'Recover access locally using your saved Security Question or 8-character Recovery Key.'
                      : 'اپنے محفوظ حفاظتی سوال یا 8 حروف کی ریکوری کلید سے رسائی بحال کریں۔'}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => setShowRecoveryModal(false)}
                  aria-label="Close recovery"
                  className="min-h-[36px] min-w-[36px] rounded-lg flex items-center justify-center text-slate-600 dark:text-slate-300 hover:bg-[#F1F5F9] dark:hover:bg-[#21252F]"
                >
                  <X className="h-4 w-4" strokeWidth={1.75} />
                </button>
              </div>

              {!recoveryAvailable ? (
                <LiquidGlassStatusBanner
                  tone="info"
                  message={
                    language === 'en'
                      ? 'No offline Security Question or Recovery Key has been set up yet. After unlocking, configure PIN Recovery inside Settings for emergencies.'
                      : 'ابھی تک کوئی حفاظتی سوال یا ریکوری کلید سیٹ نہیں کی گئی۔ ان لاک کرنے کے بعد سیٹنگز سے پن ریکوری ترتیب دیں۔'
                  }
                />
              ) : !recoveryVerified ? (
                <form onSubmit={handleVerifyRecovery} className="space-y-4">
                  {hasQuestionOption && hasKeyOption && (
                    <div className="grid grid-cols-2 gap-2">
                      <button
                        type="button"
                        onClick={() => {
                          setRecoveryMethod('question');
                          setRecoveryError('');
                        }}
                        className={`min-h-[40px] px-3 rounded-lg text-xs font-semibold flex items-center justify-center gap-1.5 transition-colors duration-150 ease-out ${
                          recoveryMethod === 'question'
                            ? 'humdam-accent-btn'
                            : 'bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-100'
                        }`}
                      >
                        <ShieldQuestion className="h-4 w-4" strokeWidth={1.75} />
                        <span>{language === 'en' ? 'Security Question' : 'حفاظتی سوال'}</span>
                      </button>
                      <button
                        type="button"
                        onClick={() => {
                          setRecoveryMethod('key');
                          setRecoveryError('');
                        }}
                        className={`min-h-[40px] px-3 rounded-lg text-xs font-semibold flex items-center justify-center gap-1.5 transition-colors duration-150 ease-out ${
                          recoveryMethod === 'key'
                            ? 'humdam-accent-btn'
                            : 'bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-100'
                        }`}
                      >
                        <KeyRound className="h-4 w-4" strokeWidth={1.75} />
                        <span>{language === 'en' ? 'Recovery Key' : 'ریکوری کلید'}</span>
                      </button>
                    </div>
                  )}

                  {recoveryMethod === 'question' && hasQuestionOption ? (
                    <div className="space-y-2">
                      <div className="p-3 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] text-xs sm:text-sm font-semibold text-slate-900 dark:text-white">
                        {preferences.pinRecoveryQuestion}
                      </div>
                      <input
                        type="text"
                        value={answerInput}
                        onChange={(e) => setAnswerInput(e.target.value)}
                        placeholder={
                          language === 'en' ? 'Enter your secret answer...' : 'اپنا جواب درج کریں...'
                        }
                        className="w-full min-h-[44px] px-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm text-slate-900 dark:text-white"
                      />
                    </div>
                  ) : (
                    <div className="space-y-1.5">
                      <label className="block text-xs font-semibold text-slate-700 dark:text-slate-200">
                        {language === 'en'
                          ? '8-Character Recovery Key (e.g. H7K9-M4P2)'
                          : '8 حروف کی ریکوری کلید'}
                      </label>
                      <input
                        type="text"
                        dir="ltr"
                        value={keyInput}
                        onChange={(e) => setKeyInput(e.target.value.toUpperCase())}
                        placeholder="XXXX-XXXX"
                        className="w-full min-h-[44px] px-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm font-mono tracking-wider text-slate-900 dark:text-white"
                      />
                    </div>
                  )}

                  {recoveryError && (
                    <LiquidGlassStatusBanner tone="error" message={recoveryError} />
                  )}

                  <div className="flex justify-end gap-2">
                    <button
                      type="button"
                      onClick={() => setShowRecoveryModal(false)}
                      className="min-h-[40px] px-4 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold text-slate-800 dark:text-slate-100"
                    >
                      {language === 'en' ? 'Cancel' : 'منسوخ'}
                    </button>
                    <button
                      type="submit"
                      className="min-h-[40px] px-5 rounded-lg humdam-accent-btn text-xs font-semibold"
                    >
                      {language === 'en' ? 'Verify Offline' : 'تصدیق کریں'}
                    </button>
                  </div>
                </form>
              ) : (
                <form onSubmit={handleSaveRecoveredPin} className="space-y-4">
                  <LiquidGlassStatusBanner
                    tone="success"
                    message={
                      language === 'en'
                        ? 'Verified! Choose a new 4-digit PIN below.'
                        : 'تصدیق مکمل! نیچے نیا 4 ہندسوں کا پن منتخب کریں۔'
                    }
                  />
                  <input
                    type="password"
                    inputMode="numeric"
                    maxLength={4}
                    dir="ltr"
                    value={newPinInput}
                    onChange={(e) => setNewPinInput(e.target.value.replace(/\D/g, '').slice(0, 4))}
                    placeholder={language === 'en' ? 'New 4-digit PIN' : 'نیا 4 ہندسوں کا پن'}
                    className="w-full min-h-[44px] px-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm tracking-[0.3em] tabular-nums"
                  />
                  <input
                    type="password"
                    inputMode="numeric"
                    maxLength={4}
                    dir="ltr"
                    value={confirmPinInput}
                    onChange={(e) =>
                      setConfirmPinInput(e.target.value.replace(/\D/g, '').slice(0, 4))
                    }
                    placeholder={language === 'en' ? 'Confirm new PIN' : 'نئے پن کی تصدیق کریں'}
                    className="w-full min-h-[44px] px-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm tracking-[0.3em] tabular-nums"
                  />
                  {recoveryError && (
                    <LiquidGlassStatusBanner tone="error" message={recoveryError} />
                  )}
                  <div className="flex justify-end gap-2">
                    <button
                      type="submit"
                      className="min-h-[44px] px-5 rounded-lg humdam-accent-btn text-xs sm:text-sm font-semibold"
                    >
                      {language === 'en' ? 'Reset PIN & Unlock' : 'پن محفوظ کریں اور کھولیں'}
                    </button>
                  </div>
                </form>
              )}
            </LiquidGlassCard>
          </div>
        </div>
      )}
    </div>
  );
};
