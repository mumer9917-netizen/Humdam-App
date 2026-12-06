import type {
  AccentPaletteId,
  DisabilityCategoryId,
  EnglishTypographyStyle,
  MoodId,
  QuoteCategoryId,
} from '../types/humdam';

export interface DisabilityCategoryMeta {
  id: DisabilityCategoryId;
  titleUr: string;
  titleEn: string;
  descUr: string;
  descEn: string;
  mappedQuoteCategory: QuoteCategoryId;
}

export const DISABILITY_CATEGORIES: DisabilityCategoryMeta[] = [
  {
    id: 'visual',
    titleUr: 'بصری',
    titleEn: 'Visual',
    descUr: 'زیادہ واضح اور بڑے کارڈز، فوری آواز میں ڈائری اور بٹن دبانے پر سننے کی سہولت۔',
    descEn: 'High-contrast clarity, large readable cards, voice-note journaling, and on-demand audio reading.',
    mappedQuoteCategory: 'humdam-reflections',
  },
  {
    id: 'hearing_speech',
    titleUr: 'سماعت و گویائی',
    titleEn: 'Hearing & Speech',
    descUr: 'بصری اشارے، اسکرین گلو اور وائبریشن الرٹس، متحرک ٹائمر اور فوری اظہار کارڈز۔',
    descEn: 'Visual-first cues, screen-flash & custom haptic vibration alerts, animated exercise timers, and quick expression cards.',
    mappedQuoteCategory: 'self-belief',
  },
  {
    id: 'physical',
    titleUr: 'جسمانی',
    titleEn: 'Physical',
    descUr: 'کم تھکن والے آسان کنٹرولز، آرام دہ توانائی ٹریکر اور سانس و جوڑوں کی ہلکی مشقیں۔',
    descEn: 'Low-fatigue daily pacing, one-handed easy-reach controls, and gentle mobility & breathing routines.',
    mappedQuoteCategory: 'comfort',
  },
  {
    id: 'wheelchair',
    titleUr: 'وہیل چیئر یوزرز',
    titleEn: 'Wheelchair Users',
    descUr: 'پوزیشن اور اسٹریچ ریفریش ٹائمر، بیٹھے بیٹھے گردن، کندھوں اور اوپری جسم کی مشقیں۔',
    descEn: 'Seated upper-body, neck, shoulder, and posture-relief exercises, seated hydration pacing, and posture refresh timers.',
    mappedQuoteCategory: 'morning',
  },
];

export interface AccentPaletteMeta {
  id: AccentPaletteId;
  nameEn: string;
  nameUr: string;
  baseHex: string;
  swatchHex: string;
  darkSwatchHex: string;
  sparkHex: string;
}

export const ACCENT_PALETTES: AccentPaletteMeta[] = [
  {
    id: 'jet_cherry',
    nameEn: 'Obsidian Crimson',
    nameUr: 'اوبسیڈین کرمسن',
    baseHex: '#070608',
    swatchHex: '#C82B52',
    darkSwatchHex: '#9E1B3B',
    sparkHex: '#FF6B8B',
  },
  {
    id: 'cobalt_lime',
    nameEn: 'Crystal Sapphire',
    nameUr: 'کرسٹل سفائر',
    baseHex: '#060A14',
    swatchHex: '#2563EB',
    darkSwatchHex: '#1558C9',
    sparkHex: '#7CB2FF',
  },
  {
    id: 'sage_burgundy',
    nameEn: 'Burgundy Rose',
    nameUr: 'برگنڈی روز',
    baseHex: '#0D0609',
    swatchHex: '#9E1B3B',
    darkSwatchHex: '#6F0F28',
    sparkHex: '#F47292',
  },
  {
    id: 'emerald_tangerine',
    nameEn: 'Feather Emerald',
    nameUr: 'فیدر ایمرالڈ',
    baseHex: '#050C0A',
    swatchHex: '#0F7657',
    darkSwatchHex: '#084D38',
    sparkHex: '#36D399',
  },
  {
    id: 'orchid_eggplant',
    nameEn: 'Orchid Prism',
    nameUr: 'آرکید پرزم',
    baseHex: '#0C0512',
    swatchHex: '#9333EA',
    darkSwatchHex: '#6B21A8',
    sparkHex: '#E780DE',
  },
  {
    id: 'navy_coral',
    nameEn: 'Hydro Coral',
    nameUr: 'ہائیڈرو کورل',
    baseHex: '#070B14',
    swatchHex: '#DC3F35',
    darkSwatchHex: '#9F261F',
    sparkHex: '#FF7D73',
  },
];

export const ENGLISH_FONT_OPTIONS: {
  id: EnglishTypographyStyle;
  nameEn: string;
  nameUr: string;
  sample: string;
}[] = [
  {
    id: 'modern',
    nameEn: 'Modern Sans',
    nameUr: 'ماڈرن سانس',
    sample: 'Clean & Crisp',
  },
  {
    id: 'rounded',
    nameEn: 'Rounded Soft',
    nameUr: 'نرم گولائی',
    sample: 'Warm & Friendly',
  },
  {
    id: 'editorial',
    nameEn: 'Classic Editorial',
    nameUr: 'کلاسک ادب',
    sample: 'Calm & Bookish',
  },
];

export const QUICK_EXPRESSION_CARDS: {
  id: string;
  labelEn: string;
  labelUr: string;
}[] = [
  { id: 'calm_now', labelEn: 'Feeling calm today', labelUr: 'آج طبیعت پرسکون ہے' },
  { id: 'need_water', labelEn: 'Need a water break', labelUr: 'پانی پینے کا وقفہ' },
  { id: 'resting_quietly', labelEn: 'Taking quiet rest', labelUr: 'خاموشی سے آرام' },
  { id: 'stretch_good', labelEn: 'Stretch felt refreshing', labelUr: 'اسٹریچ سے راحت ملی' },
  { id: 'grateful_moment', labelEn: 'Grateful for right now', labelUr: 'اس لمحے پر شکرگزار' },
  { id: 'low_energy', labelEn: 'Going slow & gentle', labelUr: 'آہستہ اور آرام سے' },
];

export interface FriendlyNotificationCopy {
  type: 'water' | 'meal' | 'exercise';
  titleEn: string;
  titleUr: string;
  bodyEn: string;
  bodyUr: string;
}

export const FRIENDLY_OFFLINE_NOTIFICATIONS: FriendlyNotificationCopy[] = [
  {
    type: 'water',
    titleEn: 'Hydration Buddy',
    titleUr: 'پانی کی یاددہانی',
    bodyEn: 'Even houseplants get watered—time for a refreshing glass of water, friend.',
    bodyUr: 'پودوں کو تو پانی مل گیا، اب خود کو بھی ایک گلاس تازہ پانی پلا دیں۔',
  },
  {
    type: 'meal',
    titleEn: 'Mealtime Check-In',
    titleUr: 'کھانے کا وقت',
    bodyEn: 'A gentle reminder—time to enjoy a nourishing meal.',
    bodyUr: 'پیار بھری یاددہانی—اب کچھ اچھا سا کھانے کا وقت ہو گیا ہے۔',
  },
  {
    type: 'exercise',
    titleEn: 'Gentle Stretch Break',
    titleUr: 'ہلکی ورزش کا وقفہ',
    bodyEn: 'Two minutes of gentle movement? Your shoulders and back will thank you.',
    bodyUr: 'صرف 2 منٹ کی ہلکی پھلکی حرکت؟ آپ کا جسم آرام محسوس کرے گا۔',
  },
];

export const QUOTE_CATEGORIES: {
  id: QuoteCategoryId | 'all' | 'favorites';
  titleUr: string;
  titleEn: string;
}[] = [
  { id: 'all', titleUr: 'تمام اقوال', titleEn: 'All Quotes' },
  { id: 'morning', titleUr: 'صبح کا آغاز', titleEn: 'Morning Start' },
  { id: 'self-belief', titleUr: 'خود اعتمادی', titleEn: 'Self-Belief' },
  { id: 'comfort', titleUr: 'سکون اور راحت', titleEn: 'Comfort' },
  { id: 'micro-wins', titleUr: 'چھوٹی کامیابیاں', titleEn: 'Small Steps' },
  { id: 'humdam-reflections', titleUr: 'ہمدم کی باتیں', titleEn: 'Friend Notes' },
  { id: 'favorites', titleUr: 'محفوظ اقوال', titleEn: 'Saved' },
];

export const SUGGESTED_MICRO_WINS: { titleUr: string; titleEn: string }[] = [
  { titleUr: 'ایک گلاس تازہ پانی پیا', titleEn: 'Drank a glass of fresh water' },
  { titleUr: 'تین گہرے اور پرسکون سانس لیے', titleEn: 'Took three slow, calming breaths' },
  { titleUr: 'چند منٹ کھلی فضا یا دھوپ میں گزارے', titleEn: 'Spent a few minutes near daylight or fresh air' },
  { titleUr: 'بغیر کسی دباؤ کے آرام کیا', titleEn: 'Rested gently without guilt' },
  { titleUr: 'اپنے دل کی دو سطریں لکھیں یا ریکارڈ کیں', titleEn: 'Wrote or recorded a quiet reflection' },
];

export interface MoodOption {
  id: MoodId;
  labelUr: string;
  labelEn: string;
  responseUr: string;
  responseEn: string;
}

export const MOOD_OPTIONS: MoodOption[] = [
  {
    id: 'calm',
    labelUr: 'پرسکون',
    labelEn: 'Calm',
    responseUr: 'ماشاءاللہ، یہ خاموش سکون بہت قیمتی ہے۔ آج اسی نرمی کے ساتھ چلیں۔',
    responseEn: 'That quiet steadiness feels good. Enjoy this calm rhythm without rushing.',
  },
  {
    id: 'hopeful',
    labelUr: 'پرامید',
    labelEn: 'Hopeful',
    responseUr: 'آپ کی یہ ہلکی سی مسکراہٹ اور امید دن کو خوبصورت بنا دیتی ہے۔',
    responseEn: 'A light spark of hope brightens the whole room—carry it gently today.',
  },
  {
    id: 'tired',
    labelUr: 'تھکا ہوا',
    labelEn: 'Tired',
    responseUr: 'تھکن محسوس ہونا بالکل عام سی بات ہے۔ آج خود کو آرام کا پورا موقع دیں۔',
    responseEn: 'Feeling tired is completely normal. Give yourself permission to slow down and recharge.',
  },
  {
    id: 'heavy',
    labelUr: 'بوجھل دل',
    labelEn: 'Heavy',
    responseUr: 'ہر دن ہلکا پھلکا نہیں ہوتا، اور یہ بالکل ٹھیک ہے۔ آپ کا دوست ہمدم یہیں ہے۔',
    responseEn: 'Not every day feels light, and that is okay. Take one quiet hour at a time.',
  },
  {
    id: 'grateful',
    labelUr: 'شکرگزار',
    labelEn: 'Grateful',
    responseUr: 'چھوٹی چھوٹی نعمتوں پر شکر دل کو تازگی دیتا ہے—چاہیں تو ڈائری میں لکھ لیں۔',
    responseEn: 'Gratitude keeps the heart warm. Save a quick note in your diary if you feel like it.',
  },
];

export const JOURNAL_PROMPTS: { ur: string; en: string }[] = [
  {
    ur: 'آج کون سی چھوٹی بات آپ کے چہرے پر ہلکی سی مسکراہٹ لائی؟',
    en: 'What small moment brought a tiny smile or relief to your day?',
  },
  {
    ur: 'اگر آپ اپنے کسی اچھے دوست سے ابھی چائے پر بات کر رہے ہوتے تو کیا کہتے؟',
    en: 'If you were chatting with a close friend over tea right now, what would you share?',
  },
  {
    ur: 'آج کے دن کا کون سا لمحہ آپ پرسکون ہو کر یاد رکھنا چاہیں گے؟',
    en: 'Which quiet moment from today would you like to remember?',
  },
  {
    ur: 'کل کے لیے خود سے کوئی آسان اور پیارا سا وعدہ کریں۔',
    en: 'What is one kind, simple promise you can make to yourself for tomorrow?',
  },
];
