import React, { useRef, useState } from 'react';
import {
  AlertTriangle,
  Bell,
  Check,
  Copy,
  Download,
  Eye,
  FileText,
  Gavel,
  History,
  Info,
  KeyRound,
  Lock,
  MessageSquareHeart,
  MoonStar,
  Palette,
  RotateCcw,
  Shield,
  ShieldCheck,
  ShieldQuestion,
  Sparkles,
  Type,
  Upload,
  X,
} from 'lucide-react';
import pkg from '../../package.json';
import {
  ACCENT_PALETTES,
  DISABILITY_CATEGORIES,
  ENGLISH_FONT_OPTIONS,
  FRIENDLY_OFFLINE_NOTIFICATIONS,
} from '../data/contentCatalog';
import { CONVERSATION_STYLES } from '../utils/smartConversationEngine';
import type {
  DisabilityCategoryId,
  FontScaleTier,
  HumdamAppState,
  LanguageMode,
  ThemePreference,
  UserPreferences,
} from '../types/humdam';
import {
  type BackupPreviewSummary,
  createOfflineBackupBundle,
  getTodayKey,
  hasConfiguredPin,
  hasRecoveryConfigured,
  parseBackupPreview,
  restoreOfflineBackupBundle,
} from '../utils/offlineStorage';
import {
  generateRecoveryKey,
  hashSecret,
  normalizeRecoveryAnswer,
  normalizeRecoveryKey,
} from '../utils/pinSecurity';
import {
  BiText,
  HumdamLogoBadge,
  HumdamSwitch,
  LiquidGlassCard,
  LiquidGlassStatusBanner,
} from './LiquidGlass';
import type { LegalSectionId } from './LegalFeaturesView';

interface SettingsBackupViewProps {
  appState: HumdamAppState;
  onUpdatePreferences: (prefs: Partial<UserPreferences>) => void;
  onRestoreState: (nextState: HumdamAppState) => void;
  onLockNow: () => void;
  onResetOnboardingOnly: () => void;
  onFullResetApp: () => Promise<void>;
  onPreviewNotification: (type: 'water' | 'meal' | 'exercise' | 'checkin') => void;
  onOpenConversationHistory: () => void;
  onOpenLegalSection: (section: LegalSectionId) => void;
}

const FONT_SIZE_TIERS: { scale: FontScaleTier; en: string; ur: string }[] = [
  { scale: 0.9, en: 'Compact', ur: 'چھوٹا' },
  { scale: 1, en: 'Standard', ur: 'معیاری' },
  { scale: 1.15, en: 'Large', ur: 'بڑا' },
  { scale: 1.3, en: 'Extra Large', ur: 'بہت بڑا' },
];

export const SettingsBackupView: React.FC<SettingsBackupViewProps> = ({
  appState,
  onUpdatePreferences,
  onRestoreState,
  onLockNow,
  onResetOnboardingOnly,
  onFullResetApp,
  onPreviewNotification,
  onOpenConversationHistory,
  onOpenLegalSection,
}) => {
  const { preferences } = appState;
  const { language } = preferences;
  const [nameInput, setNameInput] = useState(preferences.preferredName);
  const [pinInput, setPinInput] = useState('');
  const [recoveryQuestionInput, setRecoveryQuestionInput] = useState(
    preferences.pinRecoveryQuestion ?? ''
  );
  const [recoveryAnswerInput, setRecoveryAnswerInput] = useState('');
  const [generatedRecoveryKey, setGeneratedRecoveryKey] = useState<string | null>(null);
  const [copiedRecoveryKey, setCopiedRecoveryKey] = useState(false);

  const [pendingBackupPreview, setPendingBackupPreview] =
    useState<BackupPreviewSummary | null>(null);
  const [isBackupBusy, setIsBackupBusy] = useState(false);

  const [statusMsg, setStatusMsg] = useState('');
  const [errorMsg, setErrorMsg] = useState('');
  const [browserNotifPermission, setBrowserNotifPermission] = useState<string>(() => {
    if (typeof window === 'undefined' || !('Notification' in window)) return 'unsupported';
    return Notification.permission;
  });

  // 2-Step Reset Confirmation Dialog State
  const [resetDialogStep, setResetDialogStep] = useState<0 | 1 | 2>(0);
  const [resetMode, setResetMode] = useState<'onboarding' | 'wipe'>('onboarding');

  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const tapTimesRef = useRef<number[]>([]);

  const toggleDisabilityCategory = (id: DisabilityCategoryId) => {
    const current = preferences.selectedDisabilities;
    if (current.includes(id)) {
      if (current.length <= 1) return;
      onUpdatePreferences({ selectedDisabilities: current.filter((c) => c !== id) });
    } else {
      onUpdatePreferences({ selectedDisabilities: [...current, id] });
    }
  };

  const handleSaveNameAndPin = (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMsg('');
    setStatusMsg('');

    const pinAlreadySet = hasConfiguredPin(preferences);
    if (preferences.pinEnabled) {
      if (pinInput.length > 0 && !/^\d{4}$/.test(pinInput)) {
        setErrorMsg(
          language === 'en'
            ? 'Please enter a valid 4-digit numeric PIN.'
            : 'براہ کرم 4 ہندسوں کا درست پن کوڈ درج کریں۔'
        );
        return;
      }
      if (!pinAlreadySet && !/^\d{4}$/.test(pinInput)) {
        setErrorMsg(
          language === 'en'
            ? 'Please enter a 4-digit PIN to enable PIN Lock.'
            : 'پن لاک فعال کرنے کے لیے 4 ہندسوں کا پن کوڈ درج کریں۔'
        );
        return;
      }
    }

    const patch: Partial<UserPreferences> = {
      preferredName: nameInput.trim(),
      pinCode: '',
    };

    if (preferences.pinEnabled && /^\d{4}$/.test(pinInput)) {
      const hashed = hashSecret(pinInput);
      patch.pinHash = hashed.hash;
      patch.pinSalt = hashed.salt;
      setPinInput('');
    } else if (!preferences.pinEnabled) {
      patch.pinHash = undefined;
      patch.pinSalt = undefined;
      setPinInput('');
    }

    onUpdatePreferences(patch);
    setStatusMsg(
      language === 'en' ? 'Settings saved securely on your device.' : 'ترتیبات محفوظ طریقے سے سیو ہو گئیں۔'
    );
  };

  const handleSaveRecoveryQuestion = () => {
    setErrorMsg('');
    setStatusMsg('');
    const q = recoveryQuestionInput.trim();
    const normA = normalizeRecoveryAnswer(recoveryAnswerInput);
    if (!q || !normA) {
      setErrorMsg(
        language === 'en'
          ? 'Please enter both a security question and your secret answer.'
          : 'براہ کرم حفاظتی سوال اور اس کا جواب دونوں درج کریں۔'
      );
      return;
    }
    const hashed = hashSecret(normA);
    onUpdatePreferences({
      pinRecoveryQuestion: q,
      pinRecoveryAnswerHash: hashed.hash,
      pinRecoveryAnswerSalt: hashed.salt,
    });
    setRecoveryAnswerInput('');
    setStatusMsg(
      language === 'en'
        ? 'Offline recovery question saved.'
        : 'آف لائن حفاظتی سوال محفوظ کر لیا گیا۔'
    );
  };

  const handleGenerateRecoveryKey = () => {
    const newKey = generateRecoveryKey();
    const hashed = hashSecret(normalizeRecoveryKey(newKey));
    onUpdatePreferences({
      pinRecoveryKeyHash: hashed.hash,
      pinRecoveryKeySalt: hashed.salt,
    });
    setCopiedRecoveryKey(false);
    setGeneratedRecoveryKey(newKey);
  };

  const handleExportBackup = async () => {
    setErrorMsg('');
    setIsBackupBusy(true);
    try {
      const bundle = await createOfflineBackupBundle(appState);
      const blob = new Blob([JSON.stringify(bundle, null, 2)], {
        type: 'application/json',
      });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `humdam_self_care_backup_${getTodayKey()}.json`;
      a.click();
      URL.revokeObjectURL(url);
      setStatusMsg(
        language === 'en'
          ? 'Offline backup downloaded to your device.'
          : 'آف لائن بیک اپ فائل آپ کے ڈیوائس میں محفوظ ہو گئی۔'
      );
    } finally {
      setIsBackupBusy(false);
    }
  };

  const handleSelectBackupFile = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setErrorMsg('');
    try {
      const text = await file.text();
      const preview = parseBackupPreview(text);
      setPendingBackupPreview(preview);
    } catch {
      setErrorMsg(
        language === 'en'
          ? 'Could not read file. Please select a valid Humdam JSON backup.'
          : 'فائل پڑھی نہیں جا سکی۔ براہ کرم درست ہمدم بیک اپ فائل منتخب کریں۔'
      );
    } finally {
      e.target.value = '';
    }
  };

  const handleConfirmBackupRestore = async (mergeWithExisting: boolean) => {
    if (!pendingBackupPreview) return;
    setIsBackupBusy(true);
    setErrorMsg('');
    try {
      const restored = await restoreOfflineBackupBundle(pendingBackupPreview.bundle, {
        mergeWithExisting,
        currentState: appState,
      });
      onRestoreState(restored);
      setNameInput(restored.preferences.preferredName);
      setPinInput('');
      setPendingBackupPreview(null);
      setStatusMsg(
        language === 'en'
          ? mergeWithExisting
            ? 'Backup merged with your current records.'
            : 'Offline backup restored cleanly.'
          : mergeWithExisting
          ? 'بیک اپ موجودہ ڈیٹا کے ساتھ ضم ہو گیا۔'
          : 'آف لائن بیک اپ کامیابی سے بحال ہو گیا۔'
      );
    } catch {
      setErrorMsg(
        language === 'en'
          ? 'Could not restore backup bundle.'
          : 'بیک اپ بحال نہیں ہو سکا۔'
      );
    } finally {
      setIsBackupBusy(false);
    }
  };

  const handleSecretOwnerTap = () => {
    const now = Date.now();
    const recent = tapTimesRef.current.filter((t) => now - t < 2500);
    recent.push(now);
    tapTimesRef.current = recent;
    if (recent.length >= 5) {
      tapTimesRef.current = [];
      window.dispatchEvent(new CustomEvent('humdam-open-owner-downloads'));
    }
  };

  return (
    <div className="space-y-6">
      <div className="px-1 space-y-1">
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
          <BiText
            language={language}
            en="Settings & Personalization"
            ur="ترتیبات اور ذاتی انتخاب"
          />
        </h1>
        <p className="text-sm text-slate-600 dark:text-slate-300">
          <BiText
            language={language}
            en="Customize accent colors, theme, typography, accessibility category, friendly reminders, and offline backups."
            ur="رنگ، تھیم، انگریزی فونٹ، اپنا شعبہ، پیاری یاددہانیاں اور آف لائن بیک اپ ترتیب دیں۔"
          />
        </p>
      </div>

      {statusMsg && (
        <LiquidGlassStatusBanner
          tone="success"
          message={statusMsg}
          onDismiss={() => setStatusMsg('')}
        />
      )}
      {errorMsg && (
        <LiquidGlassStatusBanner
          tone="error"
          message={errorMsg}
          onDismiss={() => setErrorMsg('')}
        />
      )}

      {/* 1. Accent Palette, Theme & Typography */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-6">
        <div className="space-y-3">
          <div className="space-y-0.5">
            <div className="flex items-center gap-2 text-sm font-bold text-slate-900 dark:text-white">
              <Palette className="h-4 w-4 humdam-accent-text" />
              <span>
                {language === 'en' ? 'App Theme Palettes (6 Options)' : 'ایپ تھیم پیلیٹس (6 آپشنز)'}
              </span>
            </div>
            <p className="text-xs text-slate-600 dark:text-slate-300">
              {language === 'en'
                ? 'Each tri-color palette transforms backgrounds, cards, buttons, and highlights across the app.'
                : 'ہر تھیم میں 3 منتخب رنگ شامل ہیں جو پوری ایپ کے بٹن، کارڈز اور بیک گراؤنڈ پر لاگو ہوتے ہیں۔'}
            </p>
          </div>
          <div className="grid grid-cols-2 sm:grid-cols-3 gap-2.5">
            {ACCENT_PALETTES.map((palette) => {
              const active = preferences.accentPalette === palette.id;
              return (
                <button
                  key={palette.id}
                  type="button"
                  onClick={() => onUpdatePreferences({ accentPalette: palette.id })}
                  className={`min-h-[64px] p-3 rounded-2xl border text-start transition-all flex flex-col justify-between gap-2 ${
                    active
                      ? 'humdam-accent-soft shadow-sm ring-1 ring-current'
                      : 'bg-white/65 dark:bg-white/8 border-white/85 dark:border-white/15 hover:bg-white/90 dark:hover:bg-white/15'
                  }`}
                >
                  <div className="w-full flex items-center justify-between gap-2">
                    <div className="flex items-center -space-x-1.5 rtl:space-x-reverse">
                      <span
                        className="h-5 w-5 rounded-full border border-black/15 dark:border-white/45 shadow-xs"
                        style={{ backgroundColor: palette.baseHex }}
                      />
                      <span
                        className="h-5 w-5 rounded-full border border-black/15 dark:border-white/45 shadow-xs"
                        style={{ backgroundColor: palette.swatchHex }}
                      />
                      <span
                        className="h-5 w-5 rounded-full border border-black/15 dark:border-white/45 shadow-xs"
                        style={{ backgroundColor: palette.sparkHex }}
                      />
                    </div>
                    {active && (
                      <span
                        className="h-5 w-5 rounded-full flex items-center justify-center text-white shrink-0"
                        style={{ backgroundColor: 'var(--humdam-accent)' }}
                      >
                        <Check className="h-3 w-3" />
                      </span>
                    )}
                  </div>
                  <span className="text-xs font-semibold text-slate-900 dark:text-slate-100 leading-tight">
                    {language === 'en' ? palette.nameEn : palette.nameUr}
                  </span>
                </button>
              );
            })}
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-5 pt-4 border-t border-slate-400/20 dark:border-white/15">
          {/* Theme Mode */}
          <div className="space-y-2">
            <span className="block text-sm font-bold text-slate-900 dark:text-white">
              {language === 'en' ? 'Theme Mode' : 'تھیم موڈ'}
            </span>
            <div className="grid grid-cols-3 gap-2">
              {(
                [
                  { id: 'light', en: 'Light', ur: 'لائٹ' },
                  { id: 'dark', en: 'Dark', ur: 'ڈارک' },
                  { id: 'system', en: 'System', ur: 'سسٹم' },
                ] as { id: ThemePreference; en: string; ur: string }[]
              ).map((opt) => (
                <button
                  key={opt.id}
                  type="button"
                  onClick={() => onUpdatePreferences({ theme: opt.id })}
                  className={`min-h-[44px] px-3 rounded-xl text-xs font-semibold border transition-colors whitespace-nowrap ${
                    preferences.theme === opt.id
                      ? 'humdam-accent-btn'
                      : 'bg-white/60 dark:bg-white/10 text-slate-800 dark:text-slate-100 border-white/80 dark:border-white/20'
                  }`}
                >
                  {language === 'en' ? opt.en : opt.ur}
                </button>
              ))}
            </div>
          </div>

          {/* Language Mode */}
          <div className="space-y-2">
            <span className="block text-sm font-bold text-slate-900 dark:text-white">
              {language === 'en' ? 'Display Language' : 'زبان'}
            </span>
            <div className="grid grid-cols-2 gap-2">
              {(
                [
                  { id: 'en', label: 'English' },
                  { id: 'ur', label: 'اردو (RTL)' },
                ] as { id: LanguageMode; label: string }[]
              ).map((opt) => (
                <button
                  key={opt.id}
                  type="button"
                  onClick={() => onUpdatePreferences({ language: opt.id })}
                  className={`min-h-[44px] px-3 rounded-xl text-xs font-semibold border transition-colors whitespace-nowrap ${
                    preferences.language === opt.id
                      ? 'humdam-accent-btn'
                      : 'bg-white/60 dark:bg-white/10 text-slate-800 dark:text-slate-100 border-white/80 dark:border-white/20'
                  } ${opt.id === 'ur' ? 'font-urdu' : ''}`}
                >
                  {opt.label}
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* English Typography Selector */}
        <div className="space-y-2.5 pt-4 border-t border-slate-400/20 dark:border-white/15">
          <div className="flex items-center gap-2 text-sm font-bold text-slate-900 dark:text-white">
            <Type className="h-4 w-4 humdam-accent-text" />
            <span>
              {language === 'en' ? 'English Typography Style' : 'انگریزی لکھائی کا انداز'}
            </span>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
            {ENGLISH_FONT_OPTIONS.map((opt) => {
              const active = preferences.englishFont === opt.id;
              return (
                <button
                  key={opt.id}
                  type="button"
                  onClick={() => onUpdatePreferences({ englishFont: opt.id })}
                  className={`min-h-[54px] p-3.5 rounded-2xl border text-start transition-colors flex items-center justify-between gap-2 ${
                    active
                      ? 'humdam-accent-soft'
                      : 'bg-white/60 dark:bg-white/8 border-white/80 dark:border-white/15'
                  }`}
                >
                  <div>
                    <div className="text-xs font-bold text-slate-900 dark:text-white">
                      {language === 'en' ? opt.nameEn : opt.nameUr}
                    </div>
                    <div className="text-[11px] text-slate-600 dark:text-slate-300">
                      {opt.sample}
                    </div>
                  </div>
                  {active && <Check className="h-4 w-4 humdam-accent-text shrink-0" />}
                </button>
              );
            })}
          </div>
        </div>

        {/* Adjustable Font Size & Accessibility Switches */}
        <div className="space-y-4 pt-4 border-t border-slate-400/20 dark:border-white/15">
          <div className="space-y-2">
            <span className="block text-sm font-bold text-slate-900 dark:text-white">
              {language === 'en' ? 'Reading Text Size' : 'لکھائی کا سائز'}
            </span>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
              {FONT_SIZE_TIERS.map((tier) => {
                const active = (preferences.fontScale ?? 1) === tier.scale;
                return (
                  <button
                    key={tier.scale}
                    type="button"
                    onClick={() => onUpdatePreferences({ fontScale: tier.scale })}
                    className={`min-h-[44px] px-3 rounded-xl text-xs font-semibold border transition-colors ${
                      active
                        ? 'humdam-accent-btn'
                        : 'bg-white/60 dark:bg-white/10 text-slate-800 dark:text-slate-100 border-white/80 dark:border-white/20'
                    }`}
                  >
                    {language === 'en' ? tier.en : tier.ur}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            <div className="p-3.5 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/80 dark:border-white/15 flex items-center justify-between gap-3">
              <div className="flex items-start gap-2.5 min-w-0">
                <Eye className="h-4 w-4 humdam-accent-text shrink-0 mt-0.5" />
                <div className="space-y-0.5">
                  <p className="text-xs sm:text-sm font-bold text-slate-900 dark:text-white">
                    {language === 'en' ? 'High Contrast Borders' : 'زیادہ واضح بارڈرز'}
                  </p>
                  <p className="text-[11px] text-slate-600 dark:text-slate-300">
                    {language === 'en'
                      ? 'Stronger card edges and crisp focus outlines.'
                      : 'زیادہ گہرے کنارے اور واضح فریم۔'}
                  </p>
                </div>
              </div>
              <HumdamSwitch
                checked={Boolean(preferences.highContrast)}
                onChange={(next) => onUpdatePreferences({ highContrast: next })}
                ariaLabel={language === 'en' ? 'High contrast mode' : 'ہائی کنٹراسٹ موڈ'}
              />
            </div>

            <div className="p-3.5 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/80 dark:border-white/15 flex items-center justify-between gap-3">
              <div className="flex items-start gap-2.5 min-w-0">
                <Sparkles className="h-4 w-4 humdam-accent-text shrink-0 mt-0.5" />
                <div className="space-y-0.5">
                  <p className="text-xs sm:text-sm font-bold text-slate-900 dark:text-white">
                    {language === 'en' ? 'Reduced Motion' : 'کم حرکت (اسکرین سکون)'}
                  </p>
                  <p className="text-[11px] text-slate-600 dark:text-slate-300">
                    {language === 'en'
                      ? 'Disable decorative screen transitions & animations.'
                      : 'اسکرین کی اینیمیشنز اور حرکت بند کریں۔'}
                  </p>
                </div>
              </div>
              <HumdamSwitch
                checked={Boolean(preferences.reducedMotion)}
                onChange={(next) => onUpdatePreferences({ reducedMotion: next })}
                ariaLabel={language === 'en' ? 'Reduced motion' : 'کم حرکت'}
              />
            </div>
          </div>
        </div>
      </LiquidGlassCard>

      {/* 2. Category Switcher, Name & Privacy PIN */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-5">
        <div className="space-y-2.5">
          <span className="block text-sm font-bold text-slate-900 dark:text-white">
            <BiText
              language={language}
              en="Personal Accessibility Profile (Switch Anytime)"
              ur="آپ کا منتخب شعبہ (کسی بھی وقت تبدیل کریں)"
            />
          </span>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
            {DISABILITY_CATEGORIES.map((cat) => {
              const active = preferences.selectedDisabilities.includes(cat.id);
              return (
                <button
                  key={cat.id}
                  type="button"
                  onClick={() => toggleDisabilityCategory(cat.id)}
                  className={`min-h-[48px] px-4 py-2.5 rounded-2xl text-xs sm:text-sm font-semibold border flex items-center justify-between gap-2 transition-colors ${
                    active
                      ? 'humdam-accent-btn'
                      : 'bg-white/60 dark:bg-white/10 text-slate-800 dark:text-slate-100 border-white/80 dark:border-white/20'
                  }`}
                >
                  <span>{language === 'en' ? cat.titleEn : cat.titleUr}</span>
                  {active && <Check className="h-4 w-4 shrink-0" />}
                </button>
              );
            })}
          </div>
        </div>

        <form
          onSubmit={handleSaveNameAndPin}
          className="space-y-4 pt-4 border-t border-slate-400/20 dark:border-white/15"
        >
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="space-y-1.5">
              <label
                htmlFor="settings-name"
                className="block text-sm font-semibold text-slate-800 dark:text-slate-100"
              >
                {language === 'en' ? 'Preferred Name' : 'آپ کا نام'}
              </label>
              <input
                id="settings-name"
                type="text"
                value={nameInput}
                onChange={(e) => setNameInput(e.target.value)}
                className="w-full min-h-[46px] px-4 rounded-2xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 text-sm text-slate-900 dark:text-white focus:outline-2 focus:outline-[#493052] dark:focus:outline-[#B9A5D6]"
              />
            </div>

            <div className="space-y-2">
              <div className="flex items-center justify-between gap-2">
                <span className="text-sm font-semibold text-slate-900 dark:text-white flex items-center gap-1.5">
                  <Lock className="h-4 w-4 humdam-accent-text" />
                  <span>{language === 'en' ? '4-Digit PIN Lock' : '4 ہندسوں کا پن لاک'}</span>
                </span>
                <div className="flex items-center gap-2.5">
                  {preferences.pinEnabled && hasConfiguredPin(preferences) && (
                    <button
                      type="button"
                      onClick={onLockNow}
                      className="min-h-[34px] px-3 rounded-xl bg-white/70 dark:bg-white/10 border border-white/80 dark:border-white/20 text-xs font-semibold"
                    >
                      {language === 'en' ? 'Lock Now' : 'لاک کریں'}
                    </button>
                  )}
                  <HumdamSwitch
                    checked={preferences.pinEnabled}
                    onChange={(next) => onUpdatePreferences({ pinEnabled: next })}
                    ariaLabel={language === 'en' ? 'Toggle PIN lock' : 'پن لاک آن یا آف'}
                  />
                </div>
              </div>

              {preferences.pinEnabled && (
                <div className="space-y-1.5">
                  <input
                    type="password"
                    inputMode="numeric"
                    maxLength={4}
                    dir="ltr"
                    value={pinInput}
                    onChange={(e) => setPinInput(e.target.value.replace(/\D/g, '').slice(0, 4))}
                    placeholder={
                      hasConfiguredPin(preferences)
                        ? language === 'en'
                          ? '•••• (enter new 4 digits to update)'
                          : '•••• (تبدیل کرنے کے لیے نیا پن لکھیں)'
                        : language === 'en'
                        ? 'Enter 4-digit PIN'
                        : '4 ہندسوں کا پن درج کریں'
                    }
                    className="w-full min-h-[46px] px-4 rounded-2xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 text-sm tracking-[0.2em] tabular-nums"
                  />
                  {hasConfiguredPin(preferences) && (
                    <p className="text-[11px] text-[#2E5E48] dark:text-[#A8C9B5] font-medium">
                      {language === 'en'
                        ? 'Salted offline PIN hash active.'
                        : 'محفوظ آف لائن پن لاک فعال ہے۔'}
                    </p>
                  )}
                </div>
              )}
            </div>
          </div>

          <div className="flex justify-end">
            <button
              type="submit"
              className="min-h-[46px] px-6 rounded-2xl humdam-accent-btn text-sm font-semibold"
            >
              {language === 'en' ? 'Save Profile & PIN' : 'تبدیلیاں اور پن محفوظ کریں'}
            </button>
          </div>
        </form>

        {/* Offline PIN Recovery Setup */}
        {preferences.pinEnabled && (
          <div className="space-y-4 pt-4 border-t border-slate-400/20 dark:border-white/15">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <ShieldQuestion className="h-4 w-4 humdam-accent-text" />
                <h3 className="text-sm font-bold text-slate-900 dark:text-white">
                  {language === 'en'
                    ? 'Offline PIN Recovery Setup'
                    : 'آف لائن پن بحالی کی ترتیب'}
                </h3>
              </div>
              <span className="text-[11px] font-semibold humdam-accent-text">
                {hasRecoveryConfigured(preferences)
                  ? language === 'en'
                    ? 'Configured'
                    : 'محفوظ شدہ'
                  : language === 'en'
                  ? 'Recommended'
                  : 'تجویز کردہ'}
              </span>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              <input
                type="text"
                value={recoveryQuestionInput}
                onChange={(e) => setRecoveryQuestionInput(e.target.value)}
                placeholder={
                  language === 'en'
                    ? 'Security Question (e.g. Childhood friend?)'
                    : 'حفاظتی سوال (مثلاً: بچپن کے دوست کا نام؟)'
                }
                className="w-full min-h-[44px] px-4 rounded-xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 text-xs sm:text-sm text-slate-900 dark:text-white"
              />
              <input
                type="text"
                value={recoveryAnswerInput}
                onChange={(e) => setRecoveryAnswerInput(e.target.value)}
                placeholder={
                  preferences.pinRecoveryAnswerHash
                    ? language === 'en'
                      ? 'Answer saved (enter new answer to change)'
                      : 'جواب محفوظ ہے (تبدیلی کے لیے نیا لکھیں)'
                    : language === 'en'
                    ? 'Secret recovery answer...'
                    : 'خفیہ جواب درج کریں...'
                }
                className="w-full min-h-[44px] px-4 rounded-xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 text-xs sm:text-sm text-slate-900 dark:text-white"
              />
            </div>

            <div className="flex flex-wrap items-center gap-2.5">
              <button
                type="button"
                onClick={handleSaveRecoveryQuestion}
                className="min-h-[42px] px-4 rounded-xl humdam-accent-soft border humdam-accent-text text-xs font-semibold"
              >
                {language === 'en' ? 'Save Security Question' : 'حفاظتی سوال محفوظ کریں'}
              </button>

              <button
                type="button"
                onClick={handleGenerateRecoveryKey}
                className="min-h-[42px] px-4 rounded-xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 text-xs font-semibold text-slate-800 dark:text-slate-100 flex items-center gap-1.5"
              >
                <KeyRound className="h-3.5 w-3.5 humdam-accent-text" />
                <span>
                  {preferences.pinRecoveryKeyHash
                    ? language === 'en'
                      ? 'Regenerate 8-Char Recovery Key'
                      : 'نئی ریکوری کلید بنائیں'
                    : language === 'en'
                    ? 'Generate 8-Char Recovery Key'
                    : '8 حروف کی ریکوری کلید بنائیں'}
                </span>
              </button>
            </div>
          </div>
        )}
      </LiquidGlassCard>

      {/* 2.5 Smart Companion Style & Check-In Schedule */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2">
            <MessageSquareHeart className="h-4 w-4 humdam-accent-text" />
            <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-white">
              <BiText
                language={language}
                en="Smart Offline Companion Style"
                ur="ہمدم کی گفتگو کا انداز"
              />
            </h2>
          </div>

          <button
            type="button"
            onClick={onOpenConversationHistory}
            className="min-h-[38px] px-3.5 rounded-xl bg-white/70 dark:bg-white/10 border border-white/85 dark:border-white/20 text-xs font-semibold text-slate-800 dark:text-slate-100 flex items-center gap-1.5"
          >
            <History className="h-3.5 w-3.5 humdam-accent-text" />
            <span>
              {language === 'en'
                ? `View History (${appState.conversationHistory.length})`
                : `ہسٹری دیکھیں (${appState.conversationHistory.length})`}
            </span>
          </button>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-2.5">
          {CONVERSATION_STYLES.map((style) => {
            const active = preferences.conversationStyle === style.id;
            return (
              <button
                key={style.id}
                type="button"
                onClick={() => onUpdatePreferences({ conversationStyle: style.id })}
                className={`min-h-[68px] p-3.5 rounded-2xl border text-start transition-all space-y-1 ${
                  active
                    ? 'humdam-accent-soft ring-1 ring-current'
                    : 'bg-white/60 dark:bg-white/8 border-white/80 dark:border-white/15'
                }`}
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="text-xs font-bold text-slate-900 dark:text-white">
                    {language === 'en' ? style.titleEn : style.titleUr}
                  </span>
                  {active && <Check className="h-3.5 w-3.5 humdam-accent-text shrink-0" />}
                </div>
                <p className="text-[11px] text-slate-600 dark:text-slate-300 leading-snug">
                  {language === 'en' ? style.descEn : style.descUr}
                </p>
              </button>
            );
          })}
        </div>
      </LiquidGlassCard>

      {/* 3. Notification Permission Status, Daily Check-In Schedule & Reminders */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2">
            <Bell className="h-4 w-4 humdam-accent-text" />
            <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-white">
              <BiText
                language={language}
                en="Daily Check-In Notifications & Care Reminders"
                ur="روزمرہ حال احوال اور نگہداشت کے نوٹیفکیشن"
              />
            </h2>
          </div>

          <button
            type="button"
            onClick={() => onPreviewNotification('checkin')}
            className="min-h-[36px] px-3 rounded-xl bg-white/75 dark:bg-white/12 border border-white/85 dark:border-white/20 text-xs font-semibold text-slate-800 dark:text-slate-100"
          >
            {language === 'en' ? 'Preview Check-In' : 'چیک ان دیکھیں'}
          </button>
        </div>

        {/* Truthful Permission Status */}
        <div className="p-4 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/80 dark:border-white/15 flex flex-wrap items-center justify-between gap-3">
          <div className="space-y-0.5">
            <p className="text-xs font-bold text-slate-900 dark:text-white">
              {browserNotifPermission === 'granted'
                ? language === 'en'
                  ? 'Notification Permission: Allowed'
                  : 'نوٹیفکیشن اجازت: فعال'
                : browserNotifPermission === 'denied'
                ? language === 'en'
                  ? 'Notification Permission: Denied by Browser / OS Settings'
                  : 'نوٹیفکیشن اجازت: براؤزر یا فون سیٹنگز سے بند ہے'
                : browserNotifPermission === 'default'
                ? language === 'en'
                  ? 'Notification Permission: Not Requested Yet'
                  : 'نوٹیفکیشن اجازت: ابھی اجازت نہیں لی گئی'
                : language === 'en'
                ? 'Notification Permission: Using In-App Banner Mode'
                : 'نوٹیفکیشن: ایپ کے اندر یاددہانی دستیاب ہے'}
            </p>
            <p className="text-[11px] text-slate-600 dark:text-slate-300">
              {language === 'en'
                ? 'On Android, Humdam shows exact Android Notification Settings status and respects Quiet Hours.'
                : 'اینڈرائیڈ فون میں ہمدم سسٹم کی اصل نوٹیفکیشن اجازت چیک کرتا ہے اور خاموش اوقات کا خیال رکھتا ہے۔'}
            </p>
          </div>
          {browserNotifPermission === 'default' && (
            <button
              type="button"
              onClick={async () => {
                if (typeof window !== 'undefined' && 'Notification' in window) {
                  const res = await Notification.requestPermission();
                  setBrowserNotifPermission(res);
                }
              }}
              className="min-h-[38px] px-3.5 rounded-xl humdam-accent-btn text-xs font-semibold"
            >
              {language === 'en' ? 'Allow Notifications' : 'اجازت دیں'}
            </button>
          )}
        </div>

        {/* Master Check-In Schedule & 4 Periods */}
        <div className="p-4 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/80 dark:border-white/15 space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <p className="text-sm font-bold text-slate-900 dark:text-white">
                {language === 'en' ? 'Daily Check-In Schedule' : 'روزمرہ حال احوال کا وقت'}
              </p>
              <p className="text-xs text-slate-600 dark:text-slate-300">
                {language === 'en'
                  ? 'Customize Morning, Afternoon, Evening & Night greetings.'
                  : 'صبح، دوپہر، شام اور رات کی پیاری باتوں کا وقت خود طے کریں۔'}
              </p>
            </div>
            <button
              type="button"
              onClick={() =>
                onUpdatePreferences({ checkInsEnabled: !preferences.checkInsEnabled })
              }
              className={`min-h-[34px] px-3 rounded-xl text-xs font-semibold border ${
                preferences.checkInsEnabled
                  ? 'humdam-accent-btn'
                  : 'bg-white/65 dark:bg-white/10 text-slate-700 dark:text-slate-200 border-white/80 dark:border-white/20'
              }`}
            >
              {preferences.checkInsEnabled
                ? language === 'en'
                  ? 'Enabled'
                  : 'فعال'
                : language === 'en'
                ? 'Paused'
                : 'بند'}
            </button>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-2.5">
            {(
              [
                {
                  keyEnabled: 'morningCheckInEnabled',
                  keyTime: 'morningCheckInTime',
                  en: 'Morning',
                  ur: 'صبح',
                },
                {
                  keyEnabled: 'afternoonCheckInEnabled',
                  keyTime: 'afternoonCheckInTime',
                  en: 'Afternoon',
                  ur: 'دوپہر',
                },
                {
                  keyEnabled: 'eveningCheckInEnabled',
                  keyTime: 'eveningCheckInTime',
                  en: 'Evening',
                  ur: 'شام',
                },
                {
                  keyEnabled: 'nightCheckInEnabled',
                  keyTime: 'nightCheckInTime',
                  en: 'Night',
                  ur: 'رات',
                },
              ] as const
            ).map((slot) => {
              const enabled = Boolean(preferences[slot.keyEnabled]);
              const timeValue = String(preferences[slot.keyTime]);
              return (
                <div
                  key={slot.keyEnabled}
                  className="p-3 rounded-xl bg-white/70 dark:bg-white/8 border border-white/85 dark:border-white/15 space-y-2"
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-xs font-bold text-slate-900 dark:text-white">
                      {language === 'en' ? slot.en : slot.ur}
                    </span>
                    <button
                      type="button"
                      onClick={() => onUpdatePreferences({ [slot.keyEnabled]: !enabled })}
                      className={`min-h-[26px] px-2 rounded-lg text-[11px] font-semibold border ${
                        enabled
                          ? 'humdam-accent-btn'
                          : 'bg-white/60 dark:bg-white/10 text-slate-600 dark:text-slate-300 border-white/70 dark:border-white/20'
                      }`}
                    >
                      {enabled
                        ? language === 'en'
                          ? 'On'
                          : 'آن'
                        : language === 'en'
                        ? 'Off'
                        : 'بند'}
                    </button>
                  </div>
                  <input
                    type="time"
                    dir="ltr"
                    value={timeValue}
                    onChange={(e) => onUpdatePreferences({ [slot.keyTime]: e.target.value })}
                    className="w-full min-h-[36px] px-2.5 rounded-lg bg-white/85 dark:bg-[#0D0B12] border border-white/90 dark:border-white/20 text-xs font-semibold tabular-nums text-slate-900 dark:text-white"
                  />
                </div>
              );
            })}
          </div>
        </div>

        {/* Quiet Hours */}
        <div className="p-4 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/80 dark:border-white/15 space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="flex items-center gap-2">
              <MoonStar className="h-4 w-4 humdam-accent-text shrink-0" />
              <div>
                <p className="text-sm font-bold text-slate-900 dark:text-white">
                  {language === 'en' ? 'Quiet Hours' : 'خاموش اوقات (آرام کا وقت)'}
                </p>
                <p className="text-xs text-slate-600 dark:text-slate-300">
                  {language === 'en'
                    ? 'Silence non-essential reminders during rest hours.'
                    : 'آرام کے اوقات میں غیر ضروری یاددہانیاں خودکار روک دی جائیں گی۔'}
                </p>
              </div>
            </div>
            <button
              type="button"
              onClick={() =>
                onUpdatePreferences({ quietHoursEnabled: !preferences.quietHoursEnabled })
              }
              className={`min-h-[34px] px-3 rounded-xl text-xs font-semibold border ${
                preferences.quietHoursEnabled
                  ? 'humdam-accent-btn'
                  : 'bg-white/65 dark:bg-white/10 text-slate-700 dark:text-slate-200 border-white/80 dark:border-white/20'
              }`}
            >
              {preferences.quietHoursEnabled
                ? language === 'en'
                  ? 'Active'
                  : 'فعال'
                : language === 'en'
                ? 'Off'
                : 'بند'}
            </button>
          </div>

          {preferences.quietHoursEnabled && (
            <div className="grid grid-cols-2 gap-3">
              <label className="space-y-1 text-xs font-semibold text-slate-700 dark:text-slate-200">
                <span>{language === 'en' ? 'Starts At' : 'شروع وقت'}</span>
                <input
                  type="time"
                  dir="ltr"
                  value={preferences.quietHoursStart}
                  onChange={(e) => onUpdatePreferences({ quietHoursStart: e.target.value })}
                  className="w-full min-h-[38px] px-3 rounded-xl bg-white/85 dark:bg-[#0D0B12] border border-white/90 dark:border-white/20 text-xs font-semibold tabular-nums text-slate-900 dark:text-white"
                />
              </label>
              <label className="space-y-1 text-xs font-semibold text-slate-700 dark:text-slate-200">
                <span>{language === 'en' ? 'Ends At' : 'اختتام وقت'}</span>
                <input
                  type="time"
                  dir="ltr"
                  value={preferences.quietHoursEnd}
                  onChange={(e) => onUpdatePreferences({ quietHoursEnd: e.target.value })}
                  className="w-full min-h-[38px] px-3 rounded-xl bg-white/85 dark:bg-[#0D0B12] border border-white/90 dark:border-white/20 text-xs font-semibold tabular-nums text-slate-900 dark:text-white"
                />
              </label>
            </div>
          )}
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
          {FRIENDLY_OFFLINE_NOTIFICATIONS.map((item) => {
            const isEnabled =
              item.type === 'water'
                ? preferences.waterRemindersEnabled
                : item.type === 'meal'
                ? preferences.mealRemindersEnabled
                : preferences.exerciseRemindersEnabled;

            const toggle = () => {
              if (item.type === 'water') {
                onUpdatePreferences({ waterRemindersEnabled: !isEnabled });
              } else if (item.type === 'meal') {
                onUpdatePreferences({ mealRemindersEnabled: !isEnabled });
              } else {
                onUpdatePreferences({ exerciseRemindersEnabled: !isEnabled });
              }
            };

            return (
              <div
                key={item.type}
                className="p-4 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/80 dark:border-white/15 flex flex-col justify-between gap-3"
              >
                <div className="space-y-1.5">
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-xs font-bold humdam-accent-text">
                      {language === 'en' ? item.titleEn : item.titleUr}
                    </span>
                    <button
                      type="button"
                      onClick={toggle}
                      className={`min-h-[30px] px-2.5 rounded-lg text-[11px] font-semibold border ${
                        isEnabled
                          ? 'humdam-accent-btn'
                          : 'bg-white/60 dark:bg-white/10 text-slate-600 dark:text-slate-300 border-white/70 dark:border-white/20'
                      }`}
                    >
                      {isEnabled
                        ? language === 'en'
                          ? 'Active'
                          : 'آن'
                        : language === 'en'
                        ? 'Paused'
                        : 'بند'}
                    </button>
                  </div>
                  <p className="text-xs text-slate-700 dark:text-slate-200 leading-relaxed">
                    {language === 'en' ? item.bodyEn : item.bodyUr}
                  </p>
                </div>

                <button
                  type="button"
                  onClick={() => onPreviewNotification(item.type)}
                  className="min-h-[38px] px-3 rounded-xl bg-white/75 dark:bg-white/12 border border-white/85 dark:border-white/20 text-xs font-semibold text-slate-800 dark:text-slate-100 hover:bg-white dark:hover:bg-white/20"
                >
                  {language === 'en' ? 'Test Reminder' : 'یاددہانی دیکھیں'}
                </button>
              </div>
            );
          })}
        </div>
      </LiquidGlassCard>

      {/* 4. Offline JSON Backup & Restore */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <div className="space-y-1">
          <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-white">
            <BiText
              language={language}
              en="Offline Backup & Restore"
              ur="آف لائن بیک اپ اور بحالی"
            />
          </h2>
          <p className="text-xs sm:text-sm text-slate-600 dark:text-slate-300">
            <BiText
              language={language}
              en="Save or restore your diary, voice notes, future letters, and daily habits in one local JSON file."
              ur="اپنی ڈائری، آوازیں، مستقبل کے خطوط اور روزمرہ عادات ایک مقامی JSON فائل میں محفوظ یا بحال کریں۔"
            />
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <button
            type="button"
            disabled={isBackupBusy}
            onClick={handleExportBackup}
            className="min-h-[46px] px-4 rounded-2xl humdam-accent-btn text-xs sm:text-sm font-semibold flex items-center gap-2 disabled:opacity-50"
          >
            <Download className="h-4 w-4" />
            <span>
              {language === 'en' ? 'Export Offline Backup' : 'آف لائن بیک اپ محفوظ کریں'}
            </span>
          </button>

          <input
            ref={fileInputRef}
            type="file"
            accept=".json,application/json"
            onChange={handleSelectBackupFile}
            className="hidden"
          />
          <button
            type="button"
            disabled={isBackupBusy}
            onClick={() => fileInputRef.current?.click()}
            className="min-h-[46px] px-4 rounded-2xl bg-white/70 dark:bg-white/10 border border-white/85 dark:border-white/25 text-slate-800 dark:text-slate-100 text-xs sm:text-sm font-semibold flex items-center gap-2 hover:bg-white dark:hover:bg-white/20 transition-colors disabled:opacity-50"
          >
            <Upload className="h-4 w-4" />
            <span>
              {language === 'en' ? 'Restore from File' : 'فائل سے بحال کریں'}
            </span>
          </button>
        </div>
      </LiquidGlassCard>

      {/* 5. Clean About Hamdam Section (Creator + Dynamic App Version, No Phone) */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <div
          onClick={handleSecretOwnerTap}
          className="flex flex-wrap items-center justify-between gap-4 select-none"
        >
          <div className="flex items-center gap-3.5">
            <HumdamLogoBadge size="md" />
            <div className="space-y-0.5">
              <div className="flex items-center gap-1.5 text-xs font-bold humdam-accent-text">
                <Info className="h-3.5 w-3.5" />
                <span>{language === 'en' ? 'About Hamdam' : 'ہمدم کے بارے میں'}</span>
              </div>
              <h2
                className={`text-base sm:text-lg font-bold text-[#302538] dark:text-[#F5F0F7] ${
                  language === 'ur' ? 'font-urdu text-lg' : ''
                }`}
              >
                {language === 'en' ? 'Humdam · ہمدم' : 'ہمدم · Humdam'}
              </h2>
            </div>
          </div>

          <span
            dir="ltr"
            className="px-3 py-1.5 rounded-xl bg-[#A8C9B5]/25 border border-[#2E5E48]/30 dark:border-[#A8C9B5]/40 text-xs font-bold tabular-nums text-[#2E5E48] dark:text-[#A8C9B5]"
          >
            {language === 'en' ? `App Version: v${pkg.version}` : `ایپ ورژن: v${pkg.version}`}
          </span>
        </div>

        <p className="text-xs sm:text-sm text-[#5C4F66] dark:text-[#C8BED1] leading-relaxed">
          {language === 'en'
            ? 'Humdam is an offline-first personal companion with daily reflection prompts, adaptive exercises, Mood Tracker, Daily Timeline, Smart Voice Diary, Weekly Reports, Time Capsule, and Trusted Contacts — stored privately on your device.'
            : 'ہمدم ایک مکمل آف لائن ذاتی ساتھی ہے جس میں روزانہ کے اقوال، آسان ورزشیں، موڈ ٹریکر، ٹائم لائن، صوتی ڈائری، ہفتہ وار رپورٹ، ٹائم کیپسول اور قابلِ اعتماد رابطے شامل ہیں — تمام ڈیٹا صرف آپ کے ڈیوائس میں محفوظ رہتا ہے۔'}
        </p>

        <div className="pt-3 border-t border-[#493052]/15 dark:border-[#B9A5D6]/20 flex flex-wrap items-center justify-between gap-2 text-xs sm:text-sm text-[#302538] dark:text-[#F5F0F7]">
          <span className="font-semibold">
            {language === 'en'
              ? 'Created by: Muhammad Aliyaan Umar'
              : 'تخلیق کار: محمد عالیان عمر'}
          </span>
          <span className="flex items-center gap-1.5 text-xs text-[#2E5E48] dark:text-[#A8C9B5] font-semibold">
            <ShieldCheck className="h-4 w-4 shrink-0" />
            <span>
              {language === 'en'
                ? '100% Local Storage · Zero Internet'
                : '100% مقامی اسٹوریج · صفر انٹرنیٹ'}
            </span>
          </span>
        </div>
      </LiquidGlassCard>

      {/* 6. Legal, Privacy & Features Links */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <div className="space-y-1">
          <div className="flex items-center gap-2 text-base font-bold text-[#302538] dark:text-[#F5F0F7]">
            <Shield className="h-5 w-5 humdam-accent-text shrink-0" />
            <h2>
              {language === 'en'
                ? 'Legal, Privacy & Features'
                : 'قانونی معلومات، پرائیویسی اور خصوصیات'}
            </h2>
          </div>
          <p className="text-xs sm:text-sm text-[#5C4F66] dark:text-[#CBC2D6]">
            {language === 'en'
              ? 'Read clear terms, our zero-internet Privacy Policy, and the full offline feature guide.'
              : 'شرائط و ضوابط، آف لائن پرائیویسی پالیسی اور تمام خصوصیات کی مکمل فہرست کسی بھی وقت پڑھیں۔'}
          </p>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
          <button
            type="button"
            onClick={() => onOpenLegalSection('terms')}
            className="min-h-[48px] px-4 rounded-2xl bg-white/70 dark:bg-white/8 border border-[#493052]/15 dark:border-[#B9A5D6]/25 text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] flex items-center justify-center gap-2 hover:bg-white dark:hover:bg-white/15 transition-colors"
          >
            <Gavel className="h-4 w-4 humdam-accent-text shrink-0" />
            <span>{language === 'en' ? 'Terms & Conditions' : 'شرائط و ضوابط'}</span>
          </button>
          <button
            type="button"
            onClick={() => onOpenLegalSection('privacy')}
            className="min-h-[48px] px-4 rounded-2xl bg-white/70 dark:bg-white/8 border border-[#493052]/15 dark:border-[#B9A5D6]/25 text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] flex items-center justify-center gap-2 hover:bg-white dark:hover:bg-white/15 transition-colors"
          >
            <FileText className="h-4 w-4 humdam-accent-text shrink-0" />
            <span>{language === 'en' ? 'Privacy Policy' : 'پرائیویسی پالیسی'}</span>
          </button>
          <button
            type="button"
            onClick={() => onOpenLegalSection('features')}
            className="min-h-[48px] px-4 rounded-2xl bg-white/70 dark:bg-white/8 border border-[#493052]/15 dark:border-[#B9A5D6]/25 text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] flex items-center justify-center gap-2 hover:bg-white dark:hover:bg-white/15 transition-colors"
          >
            <Sparkles className="h-4 w-4 humdam-accent-text shrink-0" />
            <span>{language === 'en' ? 'App Features' : 'ایپ کی خصوصیات'}</span>
          </button>
        </div>
      </LiquidGlassCard>

      {/* 7. Reset App Section (2-Step Confirmation Dialog) */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 flex flex-wrap items-center justify-between gap-4">
        <div className="space-y-1">
          <h2 className="text-base font-bold text-slate-900 dark:text-white">
            <BiText language={language} en="Reset App" ur="ایپ ری سیٹ کریں" />
          </h2>
          <p className="text-xs sm:text-sm text-slate-600 dark:text-slate-300">
            <BiText
              language={language}
              en="Restart onboarding & category setup, or clear all local device data cleanly."
              ur="ابتدائی تعارف اور شعبہ دوبارہ منتخب کریں یا تمام مقامی ڈیٹا صاف کریں۔"
            />
          </p>
        </div>

        <button
          type="button"
          onClick={() => setResetDialogStep(1)}
          className="min-h-[44px] px-4 rounded-2xl bg-rose-600/12 border border-rose-600/35 text-rose-700 dark:text-rose-300 text-xs sm:text-sm font-semibold flex items-center gap-2 hover:bg-rose-600/20 transition-colors"
        >
          <RotateCcw className="h-4 w-4" />
          <span>{language === 'en' ? 'Reset App' : 'ایپ ری سیٹ کریں'}</span>
        </button>
      </LiquidGlassCard>

      {/* 2-Step Reset Confirmation Dialog */}
      {resetDialogStep > 0 && (
        <div
          className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4"
          onClick={() => setResetDialogStep(0)}
        >
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-md">
            <LiquidGlassCard className="p-6 space-y-5">
              <div className="flex items-start gap-3">
                <AlertTriangle className="h-6 w-6 text-rose-600 dark:text-rose-400 shrink-0 mt-0.5" />
                <div className="space-y-1">
                  <h3 className="text-lg font-bold text-slate-900 dark:text-white">
                    {resetDialogStep === 1
                      ? language === 'en'
                        ? 'Step 1 of 2: Choose Reset Type'
                        : 'مرحلہ 1 / 2: ری سیٹ کی قسم منتخب کریں'
                      : language === 'en'
                      ? 'Step 2 of 2: Final Confirmation'
                      : 'مرحلہ 2 / 2: حتمی تصدیق'}
                  </h3>
                  <p className="text-xs sm:text-sm text-slate-600 dark:text-slate-300">
                    {resetDialogStep === 1
                      ? language === 'en'
                        ? 'Would you like to revisit setup & category selection, or clear all local data?'
                        : 'کیا آپ صرف ابتدائی تعارف و شعبہ دوبارہ کھولنا چاہتے ہیں یا تمام مقامی ڈیٹا حذف کرنا ہے؟'
                      : resetMode === 'wipe'
                      ? language === 'en'
                        ? 'All diary entries, voice notes, future letters, and habits on this device will be permanently cleared.'
                        : 'آپ کی تمام ڈائری تحریریں، صوتی نوٹس اور مستقبل کے خطوط مستقل طور پر صاف ہو جائیں گے۔'
                      : language === 'en'
                      ? 'Onboarding will restart so you can re-sign guidelines and pick your category. Your diary and letters stay safe.'
                      : 'ابتدائی تعارف دوبارہ شروع ہوگا تاکہ آپ نیا شعبہ منتخب کر سکیں۔ آپ کی ڈائری اور خطوط محفوظ رہیں گے۔'}
                  </p>
                </div>
              </div>

              {resetDialogStep === 1 ? (
                <div className="space-y-2.5">
                  <button
                    type="button"
                    onClick={() => {
                      setResetMode('onboarding');
                      setResetDialogStep(2);
                    }}
                    className="w-full min-h-[48px] px-4 rounded-2xl bg-white/70 dark:bg-white/10 border border-white/85 dark:border-white/20 text-start text-xs sm:text-sm font-semibold text-slate-900 dark:text-white hover:bg-white dark:hover:bg-white/20"
                  >
                    {language === 'en'
                      ? 'Reset Onboarding & Category Only (Keep Diary & Letters)'
                      : 'صرف تعارف اور شعبہ ری سیٹ کریں (ڈائری محفوظ رہے گی)'}
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setResetMode('wipe');
                      setResetDialogStep(2);
                    }}
                    className="w-full min-h-[48px] px-4 rounded-2xl bg-rose-600/12 border border-rose-600/35 text-start text-xs sm:text-sm font-semibold text-rose-700 dark:text-rose-300 hover:bg-rose-600/20"
                  >
                    {language === 'en'
                      ? 'Clear All Local Data & Full Reset'
                      : 'تمام مقامی ڈیٹا صاف کریں اور مکمل ری سیٹ کریں'}
                  </button>
                </div>
              ) : (
                <div className="flex items-center justify-end gap-2.5">
                  <button
                    type="button"
                    onClick={() => setResetDialogStep(1)}
                    className="min-h-[42px] px-4 rounded-xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/20 text-xs font-semibold"
                  >
                    {language === 'en' ? 'Go Back' : 'واپس'}
                  </button>
                  <button
                    type="button"
                    onClick={async () => {
                      setResetDialogStep(0);
                      if (resetMode === 'onboarding') {
                        onResetOnboardingOnly();
                      } else {
                        await onFullResetApp();
                      }
                    }}
                    className="min-h-[42px] px-4 rounded-xl bg-rose-600 text-white text-xs font-semibold hover:bg-rose-700"
                  >
                    {language === 'en' ? 'Confirm Reset' : 'ری سیٹ کی تصدیق کریں'}
                  </button>
                </div>
              )}

              {resetDialogStep === 1 && (
                <div className="flex justify-end">
                  <button
                    type="button"
                    onClick={() => setResetDialogStep(0)}
                    className="min-h-[40px] px-4 rounded-xl text-xs font-medium text-slate-600 dark:text-slate-300"
                  >
                    {language === 'en' ? 'Cancel' : 'منسوخ'}
                  </button>
                </div>
              )}
            </LiquidGlassCard>
          </div>
        </div>
      )}

      {/* One-Time Generated Recovery Key Modal */}
      {generatedRecoveryKey && (
        <div
          className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4"
          onClick={() => setGeneratedRecoveryKey(null)}
        >
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-md">
            <LiquidGlassCard className="p-6 space-y-4">
              <div className="flex items-start justify-between gap-2">
                <div className="space-y-1">
                  <h3 className="text-lg font-bold text-slate-900 dark:text-white">
                    {language === 'en' ? 'Save Your Recovery Key' : 'اپنی ریکوری کلید محفوظ کریں'}
                  </h3>
                  <p className="text-xs sm:text-sm text-slate-600 dark:text-slate-300">
                    {language === 'en'
                      ? 'Write this key down safely. Only a salted hash is stored on your device, so it cannot be viewed again after closing.'
                      : 'یہ کلید محفوظ جگہ لکھ لیں۔ ڈیوائس پر صرف خفیہ ہیش محفوظ رہتا ہے۔'}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => setGeneratedRecoveryKey(null)}
                  aria-label="Close"
                  className="min-h-[36px] min-w-[36px] rounded-xl flex items-center justify-center text-slate-500"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>

              <div
                dir="ltr"
                className="p-4 rounded-2xl humdam-accent-soft border text-center font-mono text-2xl font-bold tracking-widest humdam-accent-text select-all"
              >
                {generatedRecoveryKey}
              </div>

              <div className="flex items-center justify-end gap-2.5">
                <button
                  type="button"
                  onClick={async () => {
                    try {
                      await navigator.clipboard.writeText(generatedRecoveryKey);
                      setCopiedRecoveryKey(true);
                    } catch {
                      setCopiedRecoveryKey(false);
                    }
                  }}
                  className="min-h-[42px] px-4 rounded-xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 text-xs font-semibold flex items-center gap-1.5"
                >
                  {copiedRecoveryKey ? (
                    <Check className="h-4 w-4 text-[#2E5E48] dark:text-[#A8C9B5]" />
                  ) : (
                    <Copy className="h-4 w-4" />
                  )}
                  <span>
                    {copiedRecoveryKey
                      ? language === 'en'
                        ? 'Copied'
                        : 'کاپی ہو گیا'
                      : language === 'en'
                      ? 'Copy Key'
                      : 'کاپی کریں'}
                  </span>
                </button>
                <button
                  type="button"
                  onClick={() => setGeneratedRecoveryKey(null)}
                  className="min-h-[42px] px-4 rounded-xl humdam-accent-btn text-xs font-semibold"
                >
                  {language === 'en' ? 'Done' : 'مکمل'}
                </button>
              </div>
            </LiquidGlassCard>
          </div>
        </div>
      )}

      {/* Backup Preview Summary & Merge/Replace Restore Modal */}
      {pendingBackupPreview && (
        <div
          className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4"
          onClick={() => !isBackupBusy && setPendingBackupPreview(null)}
        >
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-md">
            <LiquidGlassCard className="p-6 space-y-4">
              <div className="space-y-1">
                <h3 className="text-lg font-bold text-slate-900 dark:text-white">
                  {language === 'en' ? 'Backup Summary & Restore' : 'بیک اپ کی تفصیل اور بحالی'}
                </h3>
                <p className="text-xs text-slate-600 dark:text-slate-300">
                  {language === 'en'
                    ? `Schema v${pendingBackupPreview.schemaVersion} · Review contents before restoring:`
                    : `بیک اپ v${pendingBackupPreview.schemaVersion} · بحال کرنے سے پہلے تفصیل دیکھیں:`}
                </p>
              </div>

              <div className="grid grid-cols-2 gap-2.5 text-xs">
                <div className="p-3 rounded-xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/15">
                  <div className="text-slate-500 dark:text-slate-400">
                    {language === 'en' ? 'Diary Entries' : 'ڈائری تحریریں'}
                  </div>
                  <div className="text-base font-bold text-slate-900 dark:text-white tabular-nums">
                    {pendingBackupPreview.diaryCount}
                  </div>
                </div>
                <div className="p-3 rounded-xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/15">
                  <div className="text-slate-500 dark:text-slate-400">
                    {language === 'en' ? 'Time Capsules' : 'ٹائم کیپسول'}
                  </div>
                  <div className="text-base font-bold text-slate-900 dark:text-white tabular-nums">
                    {pendingBackupPreview.capsuleCount}
                  </div>
                </div>
                <div className="p-3 rounded-xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/15">
                  <div className="text-slate-500 dark:text-slate-400">
                    {language === 'en' ? 'Voice Notes' : 'صوتی نوٹس'}
                  </div>
                  <div className="text-base font-bold text-slate-900 dark:text-white tabular-nums">
                    {pendingBackupPreview.voiceNotesCount}
                  </div>
                </div>
                <div className="p-3 rounded-xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/15">
                  <div className="text-slate-500 dark:text-slate-400">
                    {language === 'en' ? 'Conversations' : 'گفتگو ہسٹری'}
                  </div>
                  <div className="text-base font-bold text-slate-900 dark:text-white tabular-nums">
                    {pendingBackupPreview.conversationCount}
                  </div>
                </div>
                <div className="p-3 rounded-xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/15">
                  <div className="text-slate-500 dark:text-slate-400">
                    {language === 'en' ? 'Mood Check-Ins' : 'موڈ اندراج'}
                  </div>
                  <div className="text-base font-bold text-slate-900 dark:text-white tabular-nums">
                    {pendingBackupPreview.moodEntriesCount}
                  </div>
                </div>
                <div className="p-3 rounded-xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/15">
                  <div className="text-slate-500 dark:text-slate-400">
                    {language === 'en' ? 'Timeline Events' : 'ٹائم لائن'}
                  </div>
                  <div className="text-base font-bold text-slate-900 dark:text-white tabular-nums">
                    {pendingBackupPreview.timelineEventsCount}
                  </div>
                </div>
                <div className="col-span-2 p-3 rounded-xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/15 flex items-center justify-between">
                  <span className="text-slate-500 dark:text-slate-400">
                    {language === 'en' ? 'Trusted Contacts' : 'قابلِ اعتماد رابطے'}
                  </span>
                  <span className="text-base font-bold text-slate-900 dark:text-white tabular-nums">
                    {pendingBackupPreview.trustedContactsCount}
                  </span>
                </div>
              </div>

              <div className="space-y-2 pt-1">
                <button
                  type="button"
                  disabled={isBackupBusy}
                  onClick={() => handleConfirmBackupRestore(true)}
                  className="w-full min-h-[46px] px-4 rounded-2xl humdam-accent-btn text-xs sm:text-sm font-semibold"
                >
                  {language === 'en'
                    ? 'Merge with Existing Data (Recommended)'
                    : 'موجودہ ڈیٹا میں ضم کریں (تجویز کردہ)'}
                </button>
                <button
                  type="button"
                  disabled={isBackupBusy}
                  onClick={() => handleConfirmBackupRestore(false)}
                  className="w-full min-h-[46px] px-4 rounded-2xl bg-rose-600/12 border border-rose-600/35 text-rose-700 dark:text-rose-300 text-xs sm:text-sm font-semibold"
                >
                  {language === 'en'
                    ? 'Replace Current Device Data'
                    : 'موجودہ ڈیٹا کی جگہ بحال کریں'}
                </button>
                <button
                  type="button"
                  disabled={isBackupBusy}
                  onClick={() => setPendingBackupPreview(null)}
                  className="w-full min-h-[40px] rounded-xl text-xs font-medium text-slate-600 dark:text-slate-300"
                >
                  {language === 'en' ? 'Cancel' : 'منسوخ'}
                </button>
              </div>
            </LiquidGlassCard>
          </div>
        </div>
      )}
    </div>
  );
};
