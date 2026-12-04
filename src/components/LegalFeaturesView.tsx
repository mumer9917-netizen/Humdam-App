import React, { useEffect, useState } from 'react';
import {
  ArrowLeft,
  Gavel,
  ShieldCheck,
  Sparkles,
  Volume2,
  VolumeX,
} from 'lucide-react';
import pkg from '../../package.json';
import type { LanguageMode } from '../types/humdam';
import { LiquidGlassCard, LiquidGlassInset } from './LiquidGlass';

export type LegalSectionId = 'terms' | 'privacy' | 'features';

interface PolicyClause {
  titleEn: string;
  titleUr: string;
  bodyEn: string;
  bodyUr: string;
}

interface FeatureBlock {
  titleEn: string;
  titleUr: string;
  bulletsEn: string[];
  bulletsUr: string[];
}

interface LegalFeaturesViewProps {
  initialSection: LegalSectionId;
  language: LanguageMode;
  onBack: () => void;
}

export const LegalFeaturesView: React.FC<LegalFeaturesViewProps> = ({
  initialSection,
  language,
  onBack,
}) => {
  const [section, setSection] = useState<LegalSectionId>(initialSection);
  const [isSpeaking, setIsSpeaking] = useState(false);
  const isEn = language === 'en';
  const installedVersion = `v${pkg.version}`;

  useEffect(() => {
    setSection(initialSection);
  }, [initialSection]);

  useEffect(() => {
    return () => {
      if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
        window.speechSynthesis.cancel();
      }
    };
  }, []);

  const termsClauses: PolicyClause[] = [
    {
      titleEn: '1. Purpose & Acceptance of Terms',
      titleUr: '1. ایپ کا مقصد اور شرائط کی منظوری',
      bodyEn:
        'Humdam is a private, offline-first personal wellness companion and digital sanctuary. By onboarding onto or continuing to use Humdam, you agree to these Terms & Conditions for personal, lawful, non-commercial use on your own device.',
      bodyUr:
        'ہمدم ایک نجی اور مکمل آف لائن ذاتی نگہداشت و روزنامچہ ایپ ہے۔ ایپ کے آغاز یا استعمال سے آپ اپنے ذاتی ڈیوائس پر ذمہ دارانہ اور غیر تجارتی استعمال کی ان شرائط سے اتفاق کرتے ہیں۔',
    },
    {
      titleEn: '2. Important Non-Medical Disclaimer',
      titleUr: '2. اہم غیر طبی وضاحت',
      bodyEn:
        'Humdam is NOT a medical device, clinical service, psychological therapy provider, or emergency responder. Daily mood logs, wellness check-ins, adaptive exercises, quotes, and Weekly Progress Reports are supportive self-reflection aids only and never constitute medical diagnosis, treatment, or professional advice. Always consult a qualified physician or specialist for health concerns.',
      bodyUr:
        'ہمدم کوئی طبی آلہ، ڈاکٹری مشورہ، نفسیاتی علاج یا ہنگامی طبی سروس نہیں ہے۔ ایپ میں موجود موڈ ٹریکر، روزانہ چیک ان، مشقیں، اقوال اور ہفتہ وار رپورٹ محض ذاتی آگاہی اور سہولت کے لیے ہیں؛ کسی بھی طبی یا ذہنی صحت کے مسئلے کے لیے مستند ڈاکٹر سے ضرور رجوع کریں۔',
    },
    {
      titleEn: '3. Local Ownership, User Control & Backups',
      titleUr: '3. مقامی ملکیت، صارف کا اختیار اور بیک اپ',
      bodyEn:
        'You retain 100% ownership of every diary note, voice recording, Time Capsule letter, mood log, timeline item, and trusted contact created inside Humdam. Because no cloud servers exist, deleting app data, uninstalling, or forgetting an offline PIN without your Recovery Key/Question permanently removes access unless you previously exported an offline JSON backup.',
      bodyUr:
        'ایپ میں لکھی گئی ہر تحریر، صوتی ریکارڈنگ، ٹائم کیپسول، موڈ ریکارڈ اور رابطے کے مکمل مالک آپ خود ہیں۔ چونکہ کوئی کلاؤڈ سرور نہیں ہے، اس لیے ایپ ہٹانے یا بیک اپ کے بغیر ڈیٹا مٹانے کی صورت میں ریکارڈ واپس نہیں آ سکے گا۔',
    },
    {
      titleEn: '4. Trusted Contacts & Device Actions',
      titleUr: '4. بااعتماد رابطے اور ڈیوائس کی ذمہ داری',
      bodyEn:
        'Humdam never places calls or sends SMS messages automatically. Selecting Call or Message on a Trusted Contact or helpline opens your own phone dialer or messaging application after explicit confirmation.',
      bodyUr:
        'ہمدم خودکار طریقے سے کوئی فون کال یا میسج نہیں بھیجتا۔ کسی رابطے پر کلک اور تصدیق کے بعد صرف آپ کے فون کا ڈائلر یا میسج ایپ کھلتی ہے۔',
    },
    {
      titleEn: '5. Intellectual Property & Creator Attribution',
      titleUr: '5. دانشورانہ حقوق اور تخلیق کار',
      bodyEn:
        'Humdam’s interface, offline companion logic, typography styling, and curated content are authored for Humdam by Muhammad Aliyaan Umar. Updates may refine accessibility, security, or features cleanly without altering your private local ownership.',
      bodyUr:
        'ہمدم کا ڈیزائن، آف لائن نظام اور مواد تخلیق کار محمد عالیان عمر کی کاوش ہے۔ وقتاً فوقتاً ایپ کو مزید بہتر اور محفوظ بنانے کے لیے اپ ڈیٹس فراہم کی جا سکتی ہیں۔',
    },
  ];

  const privacyClauses: PolicyClause[] = [
    {
      titleEn: '1. Strict 100% Offline Architecture (Zero Internet)',
      titleUr: '1. سو فیصد آف لائن نظام (انٹرنیٹ کی صفر اجازت)',
      bodyEn:
        'Humdam Android does not request or declare the android.permission.INTERNET permission in AndroidManifest.xml. The app includes zero analytics SDKs, zero advertising libraries, zero crash telemetry, zero external APIs, and zero cloud servers. Nothing leaves your phone automatically.',
      bodyUr:
        'ہمدم اینڈرائیڈ ایپ اپنے AndroidManifest.xml میں انٹرنیٹ (INTERNET) کی اجازت شامل ہی نہیں کرتی۔ اس میں کوئی اشتہار، اینالیٹکس، ٹریکنگ یا کلاؤڈ سرور موجود نہیں۔ آپ کی کوئی معلومات خودکار طریقے سے فون سے باہر نہیں جاتیں۔',
    },
    {
      titleEn: '2. What Data Is Stored Strictly On Your Device',
      titleUr: '2. آپ کے ڈیوائس پر محفوظ ہونے والا مقامی ڈیٹا',
      bodyEn:
        'All personal records remain inside private device storage: on Android inside Room SQLite database (humdam_self_care.db), DataStore preferences with salted PBKDF2-style SHA-256 PIN/recovery hashes, and private internal voice_notes/*.m4a files; in browser preview inside local device storage/IndexedDB.',
      bodyUr:
        'آپ کا تمام ذاتی ڈیٹا صرف ڈیوائس کی نجی اسٹوریج میں رہتا ہے: اینڈرائیڈ پر Room ڈیٹا بیس (humdam_self_care.db)، محفوظ پن ہیش کے ساتھ DataStore ترتیبات، اور نجی voice_notes/*.m4a فائلیں؛ اور پریویو میں صرف مقامی براؤزر اسٹوریج۔',
    },
    {
      titleEn: '3. Exact Android Permissions Explained',
      titleUr: '3. ایپ کی ہر اینڈرائیڈ اجازت کی شفاف وضاحت',
      bodyEn:
        '• RECORD_AUDIO: Requested only when you tap Record in Diary or Smart Voice Diary.\n• USE_BIOMETRIC: Optional fingerprint/biometric unlock on supported devices.\n• POST_NOTIFICATIONS & RECEIVE_BOOT_COMPLETED: Optional offline WorkManager check-in and Time Capsule reminders.\n• VIBRATE: Optional gentle tactile cues for Hearing/Speech routines.\nNo location, camera, contacts list, or background network permissions are requested.',
      bodyUr:
        '• RECORD_AUDIO: صرف اس وقت مانگی جاتی ہے جب آپ ڈائری یا صوتی ڈائری میں ریکارڈ دبائیں۔\n• USE_BIOMETRIC: اختیاری فنگرپرنٹ ان لاک کے لیے۔\n• POST_NOTIFICATIONS اور RECEIVE_BOOT_COMPLETED: صرف آف لائن یاددہانیوں اور ٹائم کیپسول کے وقت پر اطلاع دینے کے لیے۔\n• VIBRATE: سماعت و گویائی کی مشقوں میں ہلکی وائبریشن کے لیے۔\nایپ لوکیشن، کیمرا یا فون بک کی فہرست تک رسائی نہیں مانگتی۔',
    },
    {
      titleEn: '4. User-Initiated Exports & System Hand-Offs',
      titleUr: '4. صارف کے اختیار سے بیک اپ، PDF اور کال شارٹ کٹ',
      bodyEn:
        'Data leaves private app storage only when you explicitly trigger: (a) Offline JSON Backup export; (b) Offline Weekly Report PDF export; (c) Tapping Call or Message on a Trusted Contact (after confirmation), opening your device Dialer or SMS app; or (d) Tapping optional device Text-to-Speech ("Listen"), using your device TTS engine.',
      bodyUr:
        'ڈیٹا صرف اسی وقت ایپ سے باہر جاتا ہے جب آپ خود چاہیں: (الف) آف لائن JSON بیک اپ محفوظ کریں؛ (ب) ہفتہ وار PDF رپورٹ برآمد کریں؛ (ج) کسی بااعتماد رابطے پر تصدیق کے بعد فون ڈائلر یا میسج ایپ کھولیں؛ یا (د) "سنیں" بٹن دبائیں جو فون کا اپنا اسپیچ انجن استعمال کرتا ہے۔',
    },
    {
      titleEn: '5. Global Privacy Alignment (GDPR & CCPA/CPRA)',
      titleUr: '5. عالمی پرائیویسی حقوق (GDPR اور CCPA/CPRA)',
      bodyEn:
        '• Right of Access & Portability (GDPR Art. 15 & 20): Inspect all records inside the app and export portable JSON/PDF files anytime.\n• Right to Rectification & Erasure (GDPR Art. 16 & 17): Edit or delete individual entries anytime, or wipe all data via Settings -> Reset App.\n• CCPA / CPRA Notice: Humdam sells zero personal data, shares zero personal data for cross-context advertising, and collects zero sensitive personal data on external servers.',
      bodyUr:
        '• رسائی اور منتقلی کا حق (GDPR): آپ ایپ میں اپنا تمام ڈیٹا دیکھ سکتے ہیں اور جب چاہیں JSON یا PDF میں برآمد کر سکتے ہیں۔\n• ترمیم اور مکمل حذف کا حق: آپ کسی بھی تحریر کو تبدیل یا حذف کر سکتے ہیں، یا Settings -> Reset App سے تمام ڈیٹا مستقل مٹا سکتے ہیں۔\n• CCPA / CPRA وضاحت: ہمدم کوئی ذاتی ڈیٹا فروخت یا شیئر نہیں کرتی اور نہ کسی بیرونی سرور پر جمع کرتی ہے۔',
    },
    {
      titleEn: '6. Data Controller & Transparency',
      titleUr: '6. ڈیٹا کنٹرولر اور شفافیت',
      bodyEn: `Because all data stays strictly on your own device, you act as the sole custodian of your records. Application version: ${installedVersion} · Creator: Muhammad Aliyaan Umar.`,
      bodyUr: `چونکہ تمام ڈیٹا صرف آپ کے اپنے فون میں رہتا ہے، اس لیے اس کے واحد نگران آپ خود ہیں۔ ایپ ورژن: ${installedVersion} · تخلیق کار: محمد عالیان عمر۔`,
    },
  ];

  const featureBlocks: FeatureBlock[] = [
    {
      titleEn: '1. Offline Smart Companion & Quotes',
      titleUr: '1. آف لائن اسمارٹ ساتھی اور روزانہ اقوال',
      bulletsEn: [
        '4-period device-clock greetings (Morning, Afternoon, Evening, Night) with gentle check-in prompts and 3 adaptive reply styles.',
        'Conversation History drawer saving check-in reflections locally with delete & clear-all controls.',
        '100 curated motivational quotes with 365-day mapping, Saved & Past Quotes library, search, filters, and Listen speech playback.',
      ],
      bulletsUr: [
        'ڈیوائس کے وقت کے مطابق صبح، دوپہر، شام اور رات کے 4 اوقات میں حال احوال اور گفتگو کے 3 انداز۔',
        'گفتگو کی ہسٹری جہاں آپ کے چیک ان جوابات مقامی طور پر محفوظ رہتے ہیں اور حذف بھی کیے جا سکتے ہیں۔',
        '100 منتخب حوصلہ افزا اقوال، 365 دن کا نظام، محفوظ اقوال کی لائبریری، تلاش اور اختیاری "سنیں" وائس سہولت۔',
      ],
    },
    {
      titleEn: '2. Daily Care & Adaptive Accessibility',
      titleUr: '2. روزانہ نگہداشت اور خصوصی سہولیات',
      bulletsEn: [
        'Hydration tracker (up to 20 glasses), meal check-ins, gentle posture timer, energy check-in, and Micro-Wins.',
        '4 adaptive profiles (Visual, Hearing/Speech, Physical, Wheelchair Users) unlocking specialized Quick Expression Cards and tactile cues.',
        'Guided Exercise player with circular countdown ring, step highlighting, Listen button, and vibration pulses.',
      ],
      bulletsUr: [
        'پانی کے گلاسوں کا حساب، تین وقت کے کھانے، آرام/پوزیشن ٹائمر، توانائی کی کیفیت اور آج کی چھوٹی کامیابیاں۔',
        '4 خصوصی شعبے (بصری، سماعت و گویائی، جسمانی، وہیل چیئر) جن کے ساتھ فوری اظہار کارڈز اور وائبریشن اشارے شامل ہیں۔',
        'گول ٹائمر، مرحلہ وار رہنمائی اور وائبریشن کے ساتھ محفوظ اور آسان ورزشوں کا پلیئر۔',
      ],
    },
    {
      titleEn: '3. Diary, Smart Voice Studio & Time Capsules',
      titleUr: '3. ڈائری، صوتی اسٹوڈیو اور ٹائم کیپسول',
      bulletsEn: [
        'Personal Diary with prompts, mood tags, edit/delete, search, and inline voice recording.',
        'Smart Voice Diary studio with record, pause, resume, playback slider, date timeline, rename, and transcript keyword search.',
        'Time Capsule Future Letters locked until your chosen future date with live countdowns and optional offline reminders.',
      ],
      bulletsUr: [
        'ذاتی روزنامچہ جس میں تحریری خیالات، موڈ ٹیگز، ترمیم/حذف، تلاش اور صوتی نوٹ کی ریکارڈنگ شامل ہے۔',
        'اسمارٹ صوتی ڈائری اسٹوڈیو جس میں ریکارڈ، وقفہ، دوبارہ شروع، آڈیو پلے بیک اور تاریخ کے مطابق تلاش موجود ہے۔',
        'ٹائم کیپسول خطوط جو مقررہ تاریخ تک مقفل رہتے ہیں اور کھلنے کی تاریخ یاد دلاتے ہیں۔',
      ],
    },
    {
      titleEn: '4. Mood Tracker, Timeline, Weekly PDF & Support',
      titleUr: '4. موڈ ٹریکر، ٹائم لائن، ہفتہ وار رپورٹ اور رابطے',
      bulletsEn: [
        'Mood Tracker with 6 emotions, calendar heatmap view, weekly/monthly trend charts, and full CRUD.',
        'Daily Timeline combining moods, diary, voice notes, exercises, check-ins, and custom/important events by date.',
        'Weekly Progress Report with interactive summary metrics, clean print/PDF export, and Trusted Contacts quick dialer/SMS confirmation.',
      ],
      bulletsUr: [
        '6 کیفیات والا موڈ ٹریکر، کیلنڈر ویو، ہفتہ وار و ماہانہ چارٹس اور مکمل ترمیم/حذف۔',
        'روزانہ ٹائم لائن جو موڈ، ڈائری، صوتی نوٹس، مشقوں، گفتگو اور اہم واقعات کو تاریخ وار دکھاتی ہے۔',
        'ہفتہ وار کارکردگی رپورٹ PDF ایکسپورٹ کے ساتھ، اور بااعتماد رابطوں کے لیے تصدیق شدہ ڈائلر/میسج شارٹ کٹس۔',
      ],
    },
    {
      titleEn: '5. Security, AMOLED Dark Mode, Bilingual RTL & Offline Backup',
      titleUr: '5. سیکیورٹی، خالص ڈارک موڈ، اردو RTL اور آف لائن بیک اپ',
      bulletsEn: [
        'App Lock with salted PIN hashing, optional Android Biometric unlock, Security Question, and one-time 8-character Recovery Key.',
        'Pure AMOLED Dark Mode (#000000) with purple accents alongside soft Light Mode, 5 palettes, 4 text scales, and High Contrast borders.',
        'Full English LTR and Urdu RTL layout switching plus portable JSON backup & merge/replace restore.',
      ],
      bulletsUr: [
        'محفوظ پن ہیشنگ، اختیاری فنگرپرنٹ لاک، حفاظتی سوال اور آف لائن ریکوری کلید۔',
        'خالص AMOLED سیاہ ڈارک موڈ (#000000) پرپل تھیم کے ساتھ، آرام دہ لائٹ موڈ، 5 رنگ اور 4 ٹیکسٹ سائز۔',
        'مکمل انگریزی LTR اور اردو RTL ترتیب اور محفوظ JSON بیک اپ و بحالی۔',
      ],
    },
  ];

  const headerTitle =
    section === 'terms'
      ? isEn
        ? 'Terms & Conditions'
        : 'شرائط و ضوابط'
      : section === 'privacy'
      ? isEn
        ? 'Privacy Policy'
        : 'پرائیویسی پالیسی'
      : isEn
      ? 'App Features'
      : 'ایپ کی مکمل خصوصیات';

  const headerSubtitle =
    section === 'terms'
      ? isEn
        ? 'Clear, honest terms for private offline personal wellness use'
        : 'ذمہ دارانہ، غیر طبی اور آف لائن ذاتی استعمال کے واضح اصول'
      : section === 'privacy'
      ? isEn
        ? 'Zero Internet · Zero Tracking · Local-Only Storage (GDPR & CCPA Aligned)'
        : 'صفر انٹرنیٹ · صفر ٹریکنگ · مکمل مقامی تحفظ (GDPR و CCPA اصولوں سے ہم آہنگ)'
      : isEn
      ? 'Complete inventory of every real offline tool built inside Humdam'
      : 'ہمدم میں موجود تمام حقیقی آف لائن سہولیات کا مکمل جائزہ';

  const handleToggleSpeak = () => {
    if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
    if (isSpeaking) {
      window.speechSynthesis.cancel();
      setIsSpeaking(false);
      return;
    }
    const text =
      section === 'terms'
        ? termsClauses.map((c) => `${isEn ? c.titleEn : c.titleUr}. ${isEn ? c.bodyEn : c.bodyUr}`).join(' ')
        : section === 'privacy'
        ? privacyClauses.map((c) => `${isEn ? c.titleEn : c.titleUr}. ${isEn ? c.bodyEn : c.bodyUr}`).join(' ')
        : featureBlocks
            .map(
              (f) =>
                `${isEn ? f.titleEn : f.titleUr}. ${(isEn ? f.bulletsEn : f.bulletsUr).join(' ')}`
            )
            .join(' ');
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.lang = isEn ? 'en-US' : 'ur-PK';
    utterance.onend = () => setIsSpeaking(false);
    utterance.onerror = () => setIsSpeaking(false);
    window.speechSynthesis.cancel();
    window.speechSynthesis.speak(utterance);
    setIsSpeaking(true);
  };

  return (
    <div className="max-w-4xl mx-auto space-y-5 pb-24 md:pb-8">
      {/* Header Row with Back & Optional Read Aloud */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3 min-w-0">
          <button
            type="button"
            onClick={() => {
              if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
                window.speechSynthesis.cancel();
              }
              setIsSpeaking(false);
              onBack();
            }}
            aria-label={isEn ? 'Back to Settings' : 'ترتیبات پر واپس جائیں'}
            className="min-h-[48px] min-w-[48px] rounded-2xl bg-white/75 dark:bg-white/10 border border-[#493052]/15 dark:border-[#B9A5D6]/25 flex items-center justify-center text-[#302538] dark:text-[#F5F0F7] shrink-0 hover:bg-white dark:hover:bg-white/20 transition-colors"
          >
            <ArrowLeft className="h-5 w-5 rtl:rotate-180" />
          </button>
          <div className="min-w-0">
            <h1
              className={`text-xl sm:text-2xl font-bold text-[#302538] dark:text-[#F5F0F7] leading-snug ${
                !isEn ? 'font-urdu' : ''
              }`}
            >
              {headerTitle}
            </h1>
            <p
              className={`text-xs sm:text-sm text-[#5C4F66] dark:text-[#CBC2D6] leading-relaxed ${
                !isEn ? 'font-urdu' : ''
              }`}
            >
              {headerSubtitle}
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={handleToggleSpeak}
          className="min-h-[48px] px-4 rounded-2xl bg-white/75 dark:bg-white/10 border border-[#493052]/15 dark:border-[#B9A5D6]/25 text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7] flex items-center gap-2 hover:bg-white dark:hover:bg-white/20 transition-colors shrink-0"
        >
          {isSpeaking ? (
            <VolumeX className="h-4 w-4 humdam-accent-text" />
          ) : (
            <Volume2 className="h-4 w-4 humdam-accent-text" />
          )}
          <span>
            {isSpeaking
              ? isEn
                ? 'Stop'
                : 'بند کریں'
              : isEn
              ? 'Listen'
              : 'سنیں'}
          </span>
        </button>
      </div>

      {/* Section Switcher Pills */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
        <button
          type="button"
          onClick={() => setSection('terms')}
          className={`min-h-[48px] px-4 rounded-2xl border text-xs sm:text-sm font-semibold flex items-center justify-center gap-2 transition-colors ${
            section === 'terms'
              ? 'humdam-accent-btn'
              : 'bg-white/70 dark:bg-white/8 border-[#493052]/15 dark:border-[#B9A5D6]/22 text-[#302538] dark:text-[#F5F0F7] hover:bg-white dark:hover:bg-white/15'
          }`}
        >
          <Gavel className="h-4 w-4 shrink-0" />
          <span>{isEn ? 'Terms & Conditions' : 'شرائط و ضوابط'}</span>
        </button>

        <button
          type="button"
          onClick={() => setSection('privacy')}
          className={`min-h-[48px] px-4 rounded-2xl border text-xs sm:text-sm font-semibold flex items-center justify-center gap-2 transition-colors ${
            section === 'privacy'
              ? 'humdam-accent-btn'
              : 'bg-white/70 dark:bg-white/8 border-[#493052]/15 dark:border-[#B9A5D6]/22 text-[#302538] dark:text-[#F5F0F7] hover:bg-white dark:hover:bg-white/15'
          }`}
        >
          <ShieldCheck className="h-4 w-4 shrink-0" />
          <span>{isEn ? 'Privacy Policy' : 'پرائیویسی پالیسی'}</span>
        </button>

        <button
          type="button"
          onClick={() => setSection('features')}
          className={`min-h-[48px] px-4 rounded-2xl border text-xs sm:text-sm font-semibold flex items-center justify-center gap-2 transition-colors ${
            section === 'features'
              ? 'humdam-accent-btn'
              : 'bg-white/70 dark:bg-white/8 border-[#493052]/15 dark:border-[#B9A5D6]/22 text-[#302538] dark:text-[#F5F0F7] hover:bg-white dark:hover:bg-white/15'
          }`}
        >
          <Sparkles className="h-4 w-4 shrink-0" />
          <span>{isEn ? 'App Features' : 'ایپ کی خصوصیات'}</span>
        </button>
      </div>

      {/* Main Content */}
      {section === 'features' ? (
        <div className="space-y-4">
          {featureBlocks.map((block) => (
            <LiquidGlassCard key={block.titleEn} as="section" className="p-5 sm:p-6 space-y-3">
              <h2
                className={`text-base sm:text-lg font-bold humdam-accent-text ${
                  !isEn ? 'font-urdu' : ''
                }`}
              >
                {isEn ? block.titleEn : block.titleUr}
              </h2>
              <div className="space-y-2.5">
                {(isEn ? block.bulletsEn : block.bulletsUr).map((bullet, i) => (
                  <LiquidGlassInset key={i} className="p-3.5">
                    <p
                      className={`text-xs sm:text-sm text-[#302538] dark:text-[#F5F0F7] leading-relaxed ${
                        !isEn ? 'font-urdu' : ''
                      }`}
                    >
                      {bullet}
                    </p>
                  </LiquidGlassInset>
                ))}
              </div>
            </LiquidGlassCard>
          ))}
        </div>
      ) : (
        <div className="space-y-4">
          {(section === 'terms' ? termsClauses : privacyClauses).map((clause) => (
            <LiquidGlassCard key={clause.titleEn} as="section" className="p-5 sm:p-6 space-y-2.5">
              <h2
                className={`text-base sm:text-lg font-bold humdam-accent-text ${
                  !isEn ? 'font-urdu' : ''
                }`}
              >
                {isEn ? clause.titleEn : clause.titleUr}
              </h2>
              <p
                className={`text-xs sm:text-sm text-[#302538] dark:text-[#F5F0F7] leading-relaxed whitespace-pre-line ${
                  !isEn ? 'font-urdu' : ''
                }`}
              >
                {isEn ? clause.bodyEn : clause.bodyUr}
              </p>
            </LiquidGlassCard>
          ))}
        </div>
      )}

      {/* Honest Creator & Version Footer */}
      <LiquidGlassCard className="p-4 sm:p-5 flex flex-wrap items-center justify-between gap-3">
        <div className="space-y-0.5">
          <div className="text-xs font-bold humdam-accent-text">
            {isEn ? 'Humdam · ہمدم' : 'ہمدم · Humdam'}
          </div>
          <div className="text-xs sm:text-sm font-semibold text-[#302538] dark:text-[#F5F0F7]">
            {isEn
              ? 'Created by Muhammad Aliyaan Umar'
              : 'تخلیق کار: محمد عالیان عمر'}
          </div>
        </div>
        <span
          dir="ltr"
          className="px-3 py-1.5 rounded-xl bg-[#A8C9B5]/25 border border-[#2E5E48]/30 dark:border-[#A8C9B5]/40 text-xs font-bold tabular-nums text-[#2E5E48] dark:text-[#A8C9B5]"
        >
          {installedVersion}
        </span>
      </LiquidGlassCard>
    </div>
  );
};
