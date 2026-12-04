import React, { useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  Check,
  HeartHandshake,
  ShieldCheck,
  Sparkles,
  Volume2,
} from 'lucide-react';
import { DISABILITY_CATEGORIES } from '../data/contentCatalog';
import type {
  DisabilityCategoryId,
  LanguageMode,
  UserPreferences,
} from '../types/humdam';
import { speakText, vibratePulse } from '../utils/deviceTimeAndAccess';
import { BiText, HumdamLogoBadge, LiquidGlassCard } from './LiquidGlass';

interface OnboardingFlowProps {
  initialPrefs: UserPreferences;
  onLiveLanguageChange: (lang: LanguageMode) => void;
  onComplete: (prefs: UserPreferences) => void;
}

export const OnboardingFlow: React.FC<OnboardingFlowProps> = ({
  initialPrefs,
  onLiveLanguageChange,
  onComplete,
}) => {
  const [step, setStep] = useState<1 | 2 | 3>(1);
  const [agreedToRules, setAgreedToRules] = useState(false);
  const [selectedDisabilities, setSelectedDisabilities] = useState<DisabilityCategoryId[]>(
    initialPrefs.selectedDisabilities.length > 0
      ? initialPrefs.selectedDisabilities
      : ['wheelchair']
  );
  const [preferredName, setPreferredName] = useState(initialPrefs.preferredName);
  const [language, setLanguage] = useState<LanguageMode>(initialPrefs.language);

  const isRtl = language === 'ur';

  const handleLanguageSelect = (nextLang: LanguageMode) => {
    setLanguage(nextLang);
    onLiveLanguageChange(nextLang);
  };

  const toggleDisability = (id: DisabilityCategoryId) => {
    setSelectedDisabilities((prev) => {
      const exists = prev.includes(id);
      if (exists) {
        return prev.length > 1 ? prev.filter((item) => item !== id) : prev;
      }
      if (id === 'hearing_speech') {
        vibratePulse(true);
      }
      return [...prev, id];
    });
  };

  const handleFinish = () => {
    if (!agreedToRules) return;
    onComplete({
      ...initialPrefs,
      isOnboardingCompleted: true,
      selectedDisabilities,
      preferredName: preferredName.trim(),
      language,
      agreedToRules: true,
    });
  };

  return (
    <div
      dir={isRtl ? 'rtl' : 'ltr'}
      className="humdam-ambient-bg min-h-screen w-full py-6 px-4 sm:px-6 lg:px-8 flex flex-col items-center justify-center"
    >
      <div className="w-full max-w-4xl space-y-5">
        {/* Top Utility Strip */}
        <div className="flex flex-wrap items-center justify-between gap-4 px-1">
          <div className="flex items-center gap-2">
            <span className="text-xs font-semibold text-slate-600 dark:text-slate-300 tabular-nums">
              {language === 'en' ? `Step ${step} of 3` : `مرحلہ ${step} / 3`}
            </span>
          </div>

          <div className="flex items-center gap-1 p-1 rounded-xl bg-white/60 dark:bg-white/10 border border-white/75 dark:border-white/20">
            {(['en', 'ur'] as LanguageMode[]).map((mode) => (
              <button
                key={mode}
                type="button"
                onClick={() => handleLanguageSelect(mode)}
                className={`px-3.5 py-1.5 min-h-[36px] rounded-lg text-xs font-semibold whitespace-nowrap transition-colors ${
                  language === mode
                    ? 'humdam-accent-btn'
                    : 'text-slate-700 dark:text-slate-200 hover:bg-white/60 dark:hover:bg-white/10'
                } ${mode === 'ur' ? 'font-urdu' : ''}`}
              >
                {mode === 'en' ? 'English' : 'اردو'}
              </button>
            ))}
          </div>
        </div>

        {/* SCREEN 1: Branded Logo Splash & Welcome */}
        {step === 1 && (
          <LiquidGlassCard className="p-8 sm:p-12 flex flex-col items-center text-center space-y-6">
            <HumdamLogoBadge size="xl" />

            <div className="space-y-2.5 max-w-xl">
              <h1
                className={`font-bold text-slate-900 dark:text-white tracking-tight text-balance ${
                  language === 'ur'
                    ? 'font-urdu text-4xl sm:text-5xl'
                    : 'text-3xl sm:text-4xl'
                }`}
              >
                {language === 'ur' ? 'ہمدم' : 'Humdam'}
              </h1>
              <p className="text-sm sm:text-base text-slate-700 dark:text-slate-200 leading-relaxed">
                <BiText
                  language={language}
                  en="Your calm, 100% offline personal care companion & daily diary—built with warmth, dignity, and zero clutter."
                  ur="آپ کا پرسکون، 100% آف لائن ذاتی نگہداشت اور روزنامچے کا ساتھی—سادہ، باوقار اور بغیر کسی انٹرنیٹ کے۔"
                />
              </p>
            </div>

            <div className="flex flex-wrap items-center justify-center gap-3 pt-2">
              <button
                type="button"
                onClick={() => setStep(2)}
                className="min-h-[50px] px-8 py-3 rounded-2xl humdam-accent-btn font-semibold text-sm sm:text-base flex items-center gap-2 transition-all active:scale-[0.98] whitespace-nowrap"
              >
                <span>{language === 'en' ? 'Continue' : 'آگے بڑھیں'}</span>
                {isRtl ? <ArrowLeft className="h-4 w-4" /> : <ArrowRight className="h-4 w-4" />}
              </button>

              <button
                type="button"
                onClick={() =>
                  speakText(
                    language === 'en'
                      ? 'Welcome to Humdam, your offline personal care and daily diary companion.'
                      : 'ہمدم میں خوش آمدید۔ یہ آپ کا سو فیصد آف لائن ذاتی نگہداشت اور روزنامچے کا ساتھی ہے۔',
                    language !== 'en'
                  )
                }
                className="min-h-[50px] px-4 rounded-2xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/20 text-xs sm:text-sm font-semibold text-slate-800 dark:text-slate-100 flex items-center gap-2 hover:bg-white/85 dark:hover:bg-white/20 whitespace-nowrap"
              >
                <Volume2 className="h-4 w-4 humdam-accent-text" />
                <span>{language === 'en' ? 'Listen' : 'سنیں'}</span>
              </button>
            </div>
          </LiquidGlassCard>
        )}

        {/* SCREEN 2: Terms, Conditions & Offline Privacy Agreement */}
        {step === 2 && (
          <LiquidGlassCard className="p-6 sm:p-8 space-y-6">
            <div className="flex items-start justify-between gap-3">
              <div className="flex items-start gap-3">
                <ShieldCheck className="h-6 w-6 humdam-accent-text shrink-0 mt-1" />
                <div className="space-y-1">
                  <h1 className="text-xl sm:text-2xl font-bold text-slate-900 dark:text-white text-balance">
                    <BiText
                      language={language}
                      en="Privacy Promise & Companion Guidelines"
                      ur="پرائیویسی کا وعدہ اور استعمال کے اصول"
                    />
                  </h1>
                  <p className="text-sm text-slate-600 dark:text-slate-300">
                    <BiText
                      language={language}
                      en="Clear, honest terms before we personalize your space."
                      ur="اپنے ذاتی تجربے کے آغاز سے پہلے ان نکات کو پڑھ لیں۔"
                    />
                  </p>
                </div>
              </div>

              <button
                type="button"
                onClick={() =>
                  speakText(
                    language === 'en'
                      ? 'Humdam is 100 percent offline with zero data collection and zero internet permission. It is a personal care companion and daily diary, not a medical or clinical app.'
                      : 'ہمدم سو فیصد آف لائن ہے، اس میں کوئی انٹرنیٹ پرمیشن یا ڈیٹا کلیکشن نہیں۔ یہ طبی یا کلینیکل ایپ نہیں بلکہ آپ کی نگہداشت اور روزنامچے کا ساتھی ہے۔',
                    language !== 'en'
                  )
                }
                className="min-h-[42px] px-3.5 rounded-xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/20 text-xs font-semibold humdam-accent-text flex items-center gap-1.5 shrink-0"
              >
                <Volume2 className="h-4 w-4" />
                <span>{language === 'en' ? 'Listen' : 'سنیں'}</span>
              </button>
            </div>

            <div className="max-h-[340px] overflow-y-auto space-y-4 pe-1">
              <div className="p-4 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/80 dark:border-white/15 space-y-1.5">
                <h2 className="text-sm sm:text-base font-bold text-slate-900 dark:text-white">
                  <BiText
                    language={language}
                    en="1. 100% Offline & Zero Data Collection"
                    ur="1. مکمل آف لائن اور صفر ڈیٹا کلیکشن"
                  />
                </h2>
                <p className="text-xs sm:text-sm text-slate-700 dark:text-slate-200 leading-relaxed">
                  <BiText
                    language={language}
                    en="Humdam collects zero personal data, includes zero internet permissions, uses no external servers, and keeps every diary entry, voice note, and preference strictly on your device."
                    ur="ہمدم آپ کا کوئی ذاتی ڈیٹا جمع نہیں کرتا، اس میں انٹرنیٹ کی کوئی اجازت موجود نہیں، اور نہ کوئی سرور ہے۔ آپ کی ڈائری، آوازیں اور ترتیبات صرف آپ کے اپنے ڈیوائس میں رہتی ہیں۔"
                  />
                </p>
              </div>

              <div className="p-4 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/80 dark:border-white/15 space-y-1.5">
                <h2 className="text-sm sm:text-base font-bold text-slate-900 dark:text-white">
                  <BiText
                    language={language}
                    en="2. Non-Medical Companion Disclaimer"
                    ur="2. غیر طبی ساتھی کی وضاحت (نگہداشت اور روزنامچہ)"
                  />
                </h2>
                <p className="text-xs sm:text-sm text-slate-700 dark:text-slate-200 leading-relaxed">
                  <BiText
                    language={language}
                    en="Humdam is not a medical or clinical app. It is a warm personal care companion and daily diary designed to support your day like a caring best friend—not a replacement for licensed healthcare."
                    ur="ہمدم کوئی طبی یا کلینیکل ایپ نہیں ہے؛ یہ صرف نگہداشت اور روزنامچے کا ایک مخلص ساتھی ہے جو ایک اچھے دوست کی طرح آپ کا ساتھ دیتا ہے۔ طبی مشورے کے لیے ہمیشہ معالج سے رجوع کریں۔"
                  />
                </p>
              </div>

              <div className="p-4 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/80 dark:border-white/15 space-y-1.5">
                <h2 className="text-sm sm:text-base font-bold text-slate-900 dark:text-white">
                  <BiText
                    language={language}
                    en="3. Respectful Daily Care Guidelines"
                    ur="3. باوقار اور محفوظ روزمرہ رہنمائی"
                  />
                </h2>
                <p className="text-xs sm:text-sm text-slate-700 dark:text-slate-200 leading-relaxed">
                  <BiText
                    language={language}
                    en="Move gently at your own comfort pace. Pause immediately if any stretch feels uncomfortable, and hydrate or rest whenever your body asks."
                    ur="ہر مشق اپنی آسانی اور آرام کے مطابق کریں۔ اگر کہیں بھی کھنچاؤ یا تکلیف محسوس ہو تو فوراً رک جائیں اور آرام کریں۔"
                  />
                </p>
              </div>
            </div>

            <label className="flex items-start gap-3 p-4 rounded-2xl humdam-accent-soft border cursor-pointer">
              <input
                type="checkbox"
                checked={agreedToRules}
                onChange={(e) => setAgreedToRules(e.target.checked)}
                className="mt-1 h-5 w-5 rounded border-slate-400 accent-[#493052] dark:accent-[#B9A5D6] focus:ring-[#493052] dark:focus:ring-[#B9A5D6] shrink-0"
              />
              <span className="text-sm font-semibold text-slate-900 dark:text-white">
                <BiText
                  language={language}
                  en="I Agree & Sign — Start with 100% Offline Privacy"
                  ur="میں متفق ہوں اور دستخط کرتا/کرتی ہوں — مکمل آف لائن پرائیویسی کے ساتھ آگے بڑھیں"
                />
              </span>
            </label>

            <div className="flex items-center justify-between gap-3 pt-1">
              <button
                type="button"
                onClick={() => setStep(1)}
                className="min-h-[46px] px-5 py-2.5 rounded-2xl bg-white/60 dark:bg-white/10 border border-white/80 dark:border-white/20 text-slate-800 dark:text-slate-100 text-sm font-medium flex items-center gap-2 hover:bg-white/85 dark:hover:bg-white/20 whitespace-nowrap"
              >
                {isRtl ? <ArrowRight className="h-4 w-4" /> : <ArrowLeft className="h-4 w-4" />}
                <span>{language === 'en' ? 'Back' : 'واپس'}</span>
              </button>

              <button
                type="button"
                disabled={!agreedToRules}
                onClick={() => setStep(3)}
                className="min-h-[48px] px-6 py-3 rounded-2xl humdam-accent-btn font-semibold text-sm flex items-center gap-2 disabled:opacity-45 disabled:cursor-not-allowed transition-all whitespace-nowrap"
              >
                <span>{language === 'en' ? 'Continue' : 'آگے بڑھیں'}</span>
                {isRtl ? <ArrowLeft className="h-4 w-4" /> : <ArrowRight className="h-4 w-4" />}
              </button>
            </div>
          </LiquidGlassCard>
        )}

        {/* SCREEN 3: Personalized Category Selection */}
        {step === 3 && (
          <LiquidGlassCard className="p-6 sm:p-8 space-y-6">
            <div className="flex flex-wrap items-start justify-between gap-3">
              <div className="space-y-1.5 max-w-2xl">
                <div className="flex items-center gap-2 text-xs font-semibold humdam-accent-text">
                  <HeartHandshake className="h-4 w-4" />
                  <span>{language === 'en' ? 'Tailored to Your Routine' : 'آپ کے روزمرہ کے مطابق'}</span>
                </div>
                <h1 className="text-xl sm:text-2xl font-bold text-slate-900 dark:text-white text-balance">
                  <BiText
                    language={language}
                    en="How would you like Humdam to tailor your space?"
                    ur="ہمدم آپ کے لیے اپنا ڈیش بورڈ کس طرح ترتیب دے؟"
                  />
                </h1>
                <p className="text-sm text-slate-600 dark:text-slate-300">
                  <BiText
                    language={language}
                    en="Choose the profile that fits you best—each unlocks dedicated tools and exercises. You can switch anytime in Settings."
                    ur="اپنا موزوں شعبہ منتخب کریں—ہر شعبے کے ساتھ مخصوص سہولیات اور مشقیں خودکار طور پر کھل جائیں گی۔"
                  />
                </p>
              </div>

              <button
                type="button"
                onClick={() =>
                  speakText(
                    language === 'en'
                      ? 'Choose your personalized category: Visual, Hearing and Speech, Physical, or Wheelchair Users.'
                      : 'اپنا موزوں شعبہ منتخب کریں: بصری، سماعت و گویائی، جسمانی، یا وہیل چیئر یوزرز۔',
                    language !== 'en'
                  )
                }
                className="min-h-[42px] px-3.5 rounded-xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/20 text-xs font-semibold humdam-accent-text flex items-center gap-1.5 shrink-0"
              >
                <Volume2 className="h-4 w-4" />
                <span>{language === 'en' ? 'Listen' : 'سنیں'}</span>
              </button>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {DISABILITY_CATEGORIES.map((cat) => {
                const selected = selectedDisabilities.includes(cat.id);
                return (
                  <button
                    key={cat.id}
                    type="button"
                    onClick={() => toggleDisability(cat.id)}
                    aria-pressed={selected}
                    className={`text-start p-5 rounded-2xl border transition-all duration-150 min-h-[112px] flex items-start justify-between gap-3 focus-visible:outline-2 focus-visible:outline-[#493052] dark:focus-visible:outline-[#B9A5D6] ${
                      selected
                        ? 'humdam-accent-soft shadow-sm'
                        : 'bg-white/55 dark:bg-white/8 border-white/75 dark:border-white/15 hover:bg-white/80 dark:hover:bg-white/15'
                    }`}
                  >
                    <div className="space-y-1.5">
                      <div className={`font-bold text-slate-900 dark:text-white ${language === 'ur' ? 'font-urdu text-lg' : 'text-base'}`}>
                        {language === 'en' ? cat.titleEn : cat.titleUr}
                      </div>
                      <p className="text-xs sm:text-sm text-slate-700 dark:text-slate-200 leading-relaxed">
                        <BiText language={language} en={cat.descEn} ur={cat.descUr} />
                      </p>
                    </div>
                    <span
                      className={`mt-1 flex h-6 w-6 shrink-0 items-center justify-center rounded-lg border transition-colors ${
                        selected
                          ? 'humdam-accent-btn'
                          : 'border-slate-400/60 dark:border-white/30 bg-white/60 dark:bg-white/5'
                      }`}
                    >
                      {selected && <Check className="h-4 w-4" />}
                    </span>
                  </button>
                );
              })}
            </div>

            <div className="space-y-2 pt-2 border-t border-slate-400/20 dark:border-white/15">
              <label
                htmlFor="onboarding-name"
                className="block text-xs sm:text-sm font-semibold text-slate-800 dark:text-slate-100"
              >
                <BiText
                  language={language}
                  en="What should Humdam call you? (Optional)"
                  ur="ہمدم آپ کو کس پیارے نام سے پکارے؟ (اختیاری)"
                />
              </label>
              <input
                id="onboarding-name"
                type="text"
                value={preferredName}
                onChange={(e) => setPreferredName(e.target.value)}
                placeholder={language === 'en' ? 'e.g., Aliyaan, Sara, or Friend' : 'مثلاً: عالیان، سارہ یا دوست'}
                className="w-full max-w-md min-h-[46px] px-4 rounded-2xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/25 text-sm text-slate-900 dark:text-white placeholder:text-slate-500 focus:outline-2 focus:outline-[#493052] dark:focus:outline-[#B9A5D6]"
              />
            </div>

            <div className="flex flex-wrap items-center justify-between gap-3 pt-1">
              <button
                type="button"
                onClick={() => setStep(2)}
                className="min-h-[46px] px-5 py-2.5 rounded-2xl bg-white/60 dark:bg-white/10 border border-white/80 dark:border-white/20 text-slate-800 dark:text-slate-100 text-sm font-medium flex items-center gap-2 hover:bg-white/85 dark:hover:bg-white/20 whitespace-nowrap"
              >
                {isRtl ? <ArrowRight className="h-4 w-4" /> : <ArrowLeft className="h-4 w-4" />}
                <span>{language === 'en' ? 'Back' : 'واپس'}</span>
              </button>

              <button
                type="button"
                onClick={handleFinish}
                className="min-h-[50px] px-7 py-3 rounded-2xl humdam-accent-btn font-semibold text-sm flex items-center gap-2 transition-all active:scale-[0.98] whitespace-nowrap"
              >
                <Sparkles className="h-4 w-4" />
                <span>
                  {language === 'en' ? 'Open My Dashboard' : 'میرا ڈیش بورڈ کھولیں'}
                </span>
              </button>
            </div>
          </LiquidGlassCard>
        )}
      </div>
    </div>
  );
};
