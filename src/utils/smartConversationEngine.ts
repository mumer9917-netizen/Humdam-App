import type {
  CheckInReplyCategoryId,
  ConversationHistoryEntry,
  ConversationStyleId,
  TimeOfDaySlot,
} from '../types/humdam';

export interface CheckInReplyCategoryMeta {
  id: CheckInReplyCategoryId;
  labelEn: string;
  labelUr: string;
  mappedMood: 'calm' | 'hopeful' | 'tired' | 'heavy' | 'grateful';
  allowsOptionalNote?: boolean;
}

export const CHECK_IN_REPLY_CATEGORIES: CheckInReplyCategoryMeta[] = [
  {
    id: 'very_good',
    labelEn: 'Very Good',
    labelUr: 'بہت اچھا',
    mappedMood: 'hopeful',
  },
  {
    id: 'okay',
    labelEn: "I'm Okay",
    labelUr: 'ٹھیک ہوں',
    mappedMood: 'calm',
  },
  {
    id: 'not_good',
    labelEn: 'Not Feeling Good Today',
    labelUr: 'آج اچھا محسوس نہیں کر رہا',
    mappedMood: 'tired',
  },
  {
    id: 'worried',
    labelEn: 'Feeling Worried / Anxious',
    labelUr: 'پریشان ہوں',
    mappedMood: 'heavy',
    allowsOptionalNote: true,
  },
  {
    id: 'want_to_talk',
    labelEn: 'Want to Talk',
    labelUr: 'بات کرنا چاہتا ہوں',
    mappedMood: 'calm',
    allowsOptionalNote: true,
  },
  {
    id: 'need_help',
    labelEn: 'Need Help / Support',
    labelUr: 'مدد چاہیے',
    mappedMood: 'heavy',
    allowsOptionalNote: true,
  },
];

export const CONVERSATION_STYLES: {
  id: ConversationStyleId;
  titleEn: string;
  titleUr: string;
  descEn: string;
  descUr: string;
}[] = [
  {
    id: 'friendly',
    titleEn: 'Friendly',
    titleUr: 'دوستانہ',
    descEn: 'Warm, cheerful everyday companion',
    descUr: 'پُرخلوص، خوشگوار اور دوست جیسا انداز',
  },
  {
    id: 'caring',
    titleEn: 'Caring',
    titleUr: 'ہمدردانہ',
    descEn: 'Gentle, comforting, and protective',
    descUr: 'نرم دل، تسلی دینے والا اور خیال رکھنے والا',
  },
  {
    id: 'motivational',
    titleEn: 'Motivational',
    titleUr: 'حوصلہ افزا',
    descEn: 'Encouraging steady confidence',
    descUr: 'ہمت، امید اور اعتماد بڑھانے والا انداز',
  },
  {
    id: 'calm',
    titleEn: 'Calm / Peaceful',
    titleUr: 'پُرسکون',
    descEn: 'Unhurried, soothing, and grounded',
    descUr: 'دھیما، اطمینان بخش اور پُرسکون انداز',
  },
];

interface PromptVariant {
  id: string;
  period: TimeOfDaySlot;
  titleEn: string;
  titleUr: string;
  promptEn: string;
  promptUr: string;
}

const PROMPT_VARIANTS: PromptVariant[] = [
  {
    id: 'pm_m1',
    period: 'morning',
    titleEn: 'Morning Check-In',
    titleUr: 'صبح کا حال احوال',
    promptEn: 'Assalam-o-Alaikum {name}! How is your morning feeling as the day begins?',
    promptUr: 'السلام علیکم {name}! نئی صبح کا آغاز آپ کے لیے کیسا محسوس ہو رہا ہے؟',
  },
  {
    id: 'pm_m2',
    period: 'morning',
    titleEn: 'Gentle Morning Greeting',
    titleUr: 'صبح کی پیاری بات',
    promptEn: 'Good morning, {name}. Before any rush starts, how is your heart and energy today?',
    promptUr: 'صبح بخیر {name}۔ دن کی مصروفیات سے پہلے، آج آپ کا دل اور طبیعت کیسی ہے؟',
  },
  {
    id: 'pm_m3',
    period: 'morning',
    titleEn: 'Fresh Start Check-In',
    titleUr: 'نئے دن کی دستک',
    promptEn: 'A quiet hello for your morning, {name}—take a sip of water and tell me how you woke up.',
    promptUr: '{name}، صبح کا پُرسکون سلام! ایک گھونٹ پانی پی لیں اور بتائیں آج صبح کیسا لگ رہا ہے؟',
  },
  {
    id: 'pm_a1',
    period: 'afternoon',
    titleEn: 'Afternoon Check-In',
    titleUr: 'دوپہر کی خبر گیری',
    promptEn: 'Checking in gently this afternoon, {name}—how is the middle of your day treating you?',
    promptUr: 'دوپہر بخیر {name}—آج دن کا یہ درمیانی حصہ آپ کے ساتھ کیسا گزر رہا ہے؟',
  },
  {
    id: 'pm_a2',
    period: 'afternoon',
    titleEn: 'Midday Pause',
    titleUr: 'دوپہر کا مختصر وقفہ',
    promptEn: 'Pause for ten calm seconds, {name}. Are your shoulders relaxed, and how do you feel right now?',
    promptUr: '{name}، ذرا دس سیکنڈ کے لیے سانس سیدھی کریں—ابھی آپ کی طبیعت کیسی ہے؟',
  },
  {
    id: 'pm_a3',
    period: 'afternoon',
    titleEn: 'Midday Companion Note',
    titleUr: 'دوپہر کا ساتھ',
    promptEn: 'Your friend Humdam is right here, {name}. How is your comfort and energy this afternoon?',
    promptUr: 'آپ کا دوست ہمدم یہیں ہے، {name}۔ دوپہر کے اس وقت آپ خود کو کیسا محسوس کر رہے ہیں؟',
  },
  {
    id: 'pm_e1',
    period: 'evening',
    titleEn: 'Evening Check-In',
    titleUr: 'شام کا سکون',
    promptEn: 'As daylight softens this evening, {name}, how are you feeling inside?',
    promptUr: 'شام کے اس دھیمے وقت میں، {name}، ابھی آپ کا دل اور ذہن کیسا محسوس کر رہا ہے؟',
  },
  {
    id: 'pm_e2',
    period: 'evening',
    titleEn: 'Unwind Together',
    titleUr: 'شام کی ہلکی بات چیت',
    promptEn: 'Good evening, {name}. You carried today step by step—how does your mind feel now?',
    promptUr: 'شام بخیر {name}۔ آپ نے آج کا دن اپنے حوصلے سے نبھایا—اب اس وقت کیسا لگ رہا ہے؟',
  },
  {
    id: 'pm_e3',
    period: 'evening',
    titleEn: 'Evening Reflection Check',
    titleUr: 'شام کا پیارا حال',
    promptEn: 'Stopping by before dinner settles in, {name}. Would you like a quiet chat or just a check-in?',
    promptUr: 'شام کا سلام {name}۔ بس یہ پوچھنا تھا کہ ابھی آپ کی طبیعت کیسی ہے؟',
  },
  {
    id: 'pm_n1',
    period: 'night',
    titleEn: 'Night Check-In',
    titleUr: 'رات کا آرام دہ سلام',
    promptEn: 'The day is winding down, {name}. How is your heart before you rest tonight?',
    promptUr: 'رات کا پُرسکون وقت آ گیا ہے، {name}۔ سونے سے پہلے آج کا دل کیسا ہے؟',
  },
  {
    id: 'pm_n2',
    period: 'night',
    titleEn: 'Quiet Night Greeting',
    titleUr: 'شب بخیر کی بات',
    promptEn: 'Good night ahead, {name}. You did enough today—how do you feel as night settles?',
    promptUr: 'شب بخیر {name}۔ آج آپ نے جتنا کیا وہ کافی ہے—اب رات کے وقت کیسا محسوس ہو رہا ہے؟',
  },
  {
    id: 'pm_n3',
    period: 'night',
    titleEn: 'Bedtime Peace Check',
    titleUr: 'آرام سے پہلے حال احوال',
    promptEn: 'Before closing your eyes for rest, {name}, want to share one honest feeling with me?',
    promptUr: 'آرام کرنے سے پہلے، {name}، آج کے دن کا ایک سچا احساس ہمدم کے ساتھ بانٹنا چاہیں گے؟',
  },
];

interface ReplyTemplate {
  id: string;
  style: ConversationStyleId;
  category: CheckInReplyCategoryId;
  en: string;
  ur: string;
  suggestionId?: 'none' | 'exercise' | 'diary' | 'voice' | 'water';
  suggestionEn?: string;
  suggestionUr?: string;
}

const REPLY_TEMPLATES: ReplyTemplate[] = [
  {
    id: 'vg_fr_1',
    style: 'friendly',
    category: 'very_good',
    en: 'Hearing that makes me genuinely smile, {name}! Hold onto this bright energy and celebrate even the tiniest good moment today.',
    ur: 'یہ سن کر دل بہت خوش ہوا، {name}! اس خوشگوار احساس کو سنبھال کر رکھیں اور آج کے چھوٹے لمحوں کا مزہ لیں۔',
    suggestionId: 'diary',
    suggestionEn: 'Save a happy line',
    suggestionUr: 'خوشی کی بات لکھیں',
  },
  {
    id: 'vg_fr_2',
    style: 'friendly',
    category: 'very_good',
    en: 'That is wonderful news, {name}! May this light, cheerful rhythm stay with you through the rest of your {periodEn}.',
    ur: 'ماشاءاللہ، بہت عمدہ بات ہے {name}! دعا ہے یہ ہلکا پھلکا اور پیارا احساس باقی {periodUr} میں بھی برقرار رہے۔',
  },
  {
    id: 'vg_ca_1',
    style: 'caring',
    category: 'very_good',
    en: 'I am so glad you are feeling well, {name}. Remember to still take gentle water breaks so your comfort stays steady.',
    ur: 'یہ جان کر دل کو بہت تسلی ملی، {name}۔ اپنی اس اچھی حالت میں بھی تھوڑا پانی اور آرام ساتھ رکھیے گا۔',
  },
  {
    id: 'vg_mo_1',
    style: 'motivational',
    category: 'very_good',
    en: 'That steady spirit suits you, {name}! Let this good momentum carry one gentle goal or stretch today.',
    ur: 'یہ مضبوط اور خوشگوار جذبہ آپ پر خوب جچتا ہے، {name}! آج اسی اعتماد کے ساتھ ایک چھوٹی سی مشق ضرور آزمائیں۔',
    suggestionId: 'exercise',
    suggestionEn: 'Try a Gentle Routine',
    suggestionUr: 'ہلکی مشق کریں',
  },
  {
    id: 'vg_cm_1',
    style: 'calm',
    category: 'very_good',
    en: 'What a peaceful blessing, {name}. Breathe slowly, savor this ease without hurrying, and let the {periodEn} unfold softly.',
    ur: 'کتنی پُرسکون نعمت ہے، {name}۔ بغیر کسی جلدی کے ایک آرام دہ سانس لیں اور اس راحت کو محسوس کریں۔',
  },

  {
    id: 'ok_fr_1',
    style: 'friendly',
    category: 'okay',
    en: 'Okay is completely honest and welcome, {name}! Even steady, ordinary days count as real progress.',
    ur: 'ٹھیک ہونا بھی ایک سچی اور اچھی بات ہے، {name}! عام اور متوازن دن بھی زندگی کا خوبصورت حصہ ہوتے ہیں۔',
  },
  {
    id: 'ok_fr_2',
    style: 'friendly',
    category: 'okay',
    en: 'Thanks for checking in, {name}. Want a fresh glass of water or a quick light stretch to freshen up your {periodEn}?',
    ur: 'بتانے کا شکریہ، {name}۔ اگر چاہیں تو ایک گلاس تازہ پانی پی لیں یا دو منٹ کندھوں کو ہلکا سا آرام دیں۔',
    suggestionId: 'exercise',
    suggestionEn: '2-Min Refresh',
    suggestionUr: '2 منٹ کی تازگی',
  },
  {
    id: 'ok_ca_1',
    style: 'caring',
    category: 'okay',
    en: 'I hear you, {name}. You do not have to feel sparkling every hour—steady and gentle is more than enough.',
    ur: 'میں سمجھتا ہوں، {name}۔ ہر وقت غیر معمولی محسوس کرنا ضروری نہیں—آپ کا متوازن اور پُرسکون رہنا ہی کافی ہے۔',
  },
  {
    id: 'ok_mo_1',
    style: 'motivational',
    category: 'okay',
    en: 'Steady footing is how strong journeys happen, {name}. One small win today can gently lift your spirits.',
    ur: 'متوازن قدم ہی آگے کا راستہ بناتے ہیں، {name}۔ آج کی ایک چھوٹی سی کامیابی آپ کے دن میں نیا رنگ بھر سکتی ہے۔',
  },
  {
    id: 'ok_cm_1',
    style: 'calm',
    category: 'okay',
    en: 'Quietly steady is a peaceful place to rest, {name}. Unclench your jaw, drop your shoulders, and just breathe.',
    ur: 'یہ پُرسکون ٹھہراؤ بھی اچھی جگہ ہے، {name}۔ کندھوں کو ڈھیلا چھوڑیں اور ایک لمبا، نرم سانس لیں۔',
  },

  {
    id: 'ng_fr_1',
    style: 'friendly',
    category: 'not_good',
    en: 'I am sorry today feels rough, {name}. On heavy hours like this, zero expectations—just rest and sip a little water.',
    ur: 'یہ سن کر افسوس ہوا کہ آج طبیعت اچھی نہیں لگ رہی، {name}۔ ایسے دن میں خود سے کوئی سخت امید نہ رکھیں—بس آرام کریں۔',
  },
  {
    id: 'ng_ca_1',
    style: 'caring',
    category: 'not_good',
    en: 'Oh {name}, please wrap yourself in comfort right now. Let your body rest slowly; your only task right now is to be gentle with yourself.',
    ur: 'پیارے {name}، ابھی خود کو پورا آرام دیں۔ اس وقت آپ کی واحد ذمہ داری صرف اپنی راحت اور نرمی کا خیال رکھنا ہے۔',
  },
  {
    id: 'ng_mo_1',
    style: 'motivational',
    category: 'not_good',
    en: 'Even low-battery days eventually pass, {name}. Surviving a tiring hour with patience is a quiet victory on its own.',
    ur: 'کمزوری اور تھکن کے یہ لمحے بھی گزر جائیں گے، {name}۔ مشکل گھڑی کو صبر سے کاٹ لینا بھی اپنے آپ میں ایک بڑی جیت ہے۔',
  },
  {
    id: 'ng_cm_1',
    style: 'calm',
    category: 'not_good',
    en: 'Close your eyes for a few slow breaths, {name}. Imagine setting down anything heavy beside your chair for a little while.',
    ur: 'چند لمحوں کے لیے آنکھیں بند کر کے آہستہ سانس لیں، {name}۔ تصور کریں کہ ہر بوجھ تھوڑی دیر کے لیے نیچے رکھ دیا ہے۔',
    suggestionId: 'exercise',
    suggestionEn: 'Calm Breathing',
    suggestionUr: 'پرسکون سانس کی مشق',
  },

  {
    id: 'wr_fr_1',
    style: 'friendly',
    category: 'worried',
    en: 'Worry feels loud in our heads, {name}, especially when we carry it alone. Want to write what is bothering you in your offline diary?',
    ur: 'پریشانی اکیلے بیٹھ کر اور زیادہ بڑی لگتی ہے، {name}۔ کیا آپ دل کی بات آف لائن ڈائری میں اتارنا چاہیں گے؟',
    suggestionId: 'diary',
    suggestionEn: 'Open Private Diary',
    suggestionUr: 'ذاتی ڈائری کھولیں',
  },
  {
    id: 'wr_ca_1',
    style: 'caring',
    category: 'worried',
    en: 'I wish I could lift that weight right off your chest, {name}. You are safe right here; take three slow breaths and let your shoulders drop.',
    ur: 'کاش آپ کے دل کا یہ بوجھ فوراً ہلکا ہو جائے، {name}۔ آپ محفوظ ہیں؛ تین آہستہ سانسیں لیں اور کندھوں کو نیچے چھوڑ دیں۔',
    suggestionId: 'exercise',
    suggestionEn: 'Slow Breathing Relief',
    suggestionUr: 'سانس کا سکون',
  },
  {
    id: 'wr_mo_1',
    style: 'motivational',
    category: 'worried',
    en: 'You have weathered worried nights and hard mornings before, {name}, and you are still here. Step by step, calm returns.',
    ur: 'آپ پہلے بھی مشکل اور پریشان لمحوں سے گزر کر یہاں تک آئے ہیں، {name}۔ آہستہ آہستہ اطمینان ضرور لوٹ آئے گا۔',
  },
  {
    id: 'wr_cm_1',
    style: 'calm',
    category: 'worried',
    en: 'Inhale gently for four counts, hold softly, and exhale slowly for six, {name}. Let the breath quiet the storm inside.',
    ur: 'چار گن کر آہستہ سانس اندر لیں، ہلکا سا روکیں، اور چھ گن کر باہر نکالیں، {name}۔ سانس کے ساتھ ذہن کا شور تھمے گا۔',
    suggestionId: 'exercise',
    suggestionEn: 'Breathing Exercise',
    suggestionUr: 'سانس کی مشق شروع کریں',
  },

  {
    id: 'tk_fr_1',
    style: 'friendly',
    category: 'want_to_talk',
    en: 'I am all ears, {name}! Write whatever is on your heart below or pour it into your private offline diary—nobody else ever sees it.',
    ur: 'میں پوری توجہ سے سن رہا ہوں، {name}! جو دل میں ہے نیچے لکھیں یا اپنی خفیہ آف لائن ڈائری میں محفوظ کریں—یہ صرف آپ کے پاس رہے گا۔',
    suggestionId: 'diary',
    suggestionEn: 'Write in Diary',
    suggestionUr: 'ڈائری میں لکھیں',
  },
  {
    id: 'tk_ca_1',
    style: 'caring',
    category: 'want_to_talk',
    en: 'You never have to hold everything silently inside, {name}. Share a few words here, or record your voice gently in your diary.',
    ur: 'آپ کو ہر بات دل میں دبا کر رکھنے کی ضرورت نہیں، {name}۔ چاہیں تو یہاں چند الفاظ لکھیں یا اپنی آواز میں بات محفوظ کر لیں۔',
    suggestionId: 'voice',
    suggestionEn: 'Record Voice Note',
    suggestionUr: 'آواز میں بات ریکارڈ کریں',
  },
  {
    id: 'tk_mo_1',
    style: 'motivational',
    category: 'want_to_talk',
    en: 'Putting thoughts into honest words takes real clarity, {name}. Write it down gently so your mind does not have to carry it all night.',
    ur: 'احساسات کو الفاظ میں ڈھالنا بھی خود اعتمادی ہے، {name}۔ بات لکھ لیں تاکہ ذہن کو سارا بوجھ اکیلے نہ اٹھانا پڑے۔',
  },
  {
    id: 'tk_cm_1',
    style: 'calm',
    category: 'want_to_talk',
    en: 'Take an unhurried breath, {name}, and speak or write slowly—there is no rush and no judgment anywhere here.',
    ur: 'بغیر کسی جلدی کے سانس لیں، {name}، اور آہستہ آہستہ جو کہنا چاہتے ہیں لکھیں یا ڈائری میں اتار دیں۔',
  },

  {
    id: 'hp_fr_1',
    style: 'friendly',
    category: 'need_help',
    en: 'You reached out instead of staying stuck alone—that really matters, {name}. Let us try a calming breath first, or talk to someone you trust nearby.',
    ur: 'آپ نے اکیلے رہنے کے بجائے بات کی، یہ بہت اچھا قدم ہے، {name}۔ پہلے آرام سے سانس لیں، اور اگر ضرورت ہو تو گھر یا کسی قریبی قابلِ اعتماد فرد سے ضرور بات کریں۔',
    suggestionId: 'exercise',
    suggestionEn: 'Start Calm Breathing',
    suggestionUr: 'پرسکون سانس کی مشق',
  },
  {
    id: 'hp_ca_1',
    style: 'caring',
    category: 'need_help',
    en: 'I hear that things feel overwhelming right now, {name}. Humdam stays right with you offline—if you feel unwell physically or deeply distressed, please call a loved one or healthcare helper too.',
    ur: 'میں محسوس کر سکتا ہوں کہ ابھی حالات بھاری لگ رہے ہیں، {name}۔ ہمدم ہمیشہ آپ کے ساتھ ہے، مگر اگر جسمانی تکلیف یا شدید گھبراہٹ ہو تو اپنے کسی پیارے یا ڈاکٹر سے فوراً مدد ضرور لیں۔',
    suggestionId: 'diary',
    suggestionEn: 'Put Thoughts in Diary',
    suggestionUr: 'دل کی بات ڈائری میں لکھیں',
  },
  {
    id: 'hp_mo_1',
    style: 'motivational',
    category: 'need_help',
    en: 'Asking for help is genuine strength, not weakness, {name}. Start with one grounding minute right here, then lean on your support circle.',
    ur: 'مدد مانگنا کمزوری نہیں بلکہ سمجھداری اور طاقت کی علامت ہے، {name}۔ ایک منٹ پُرسکون سانس لیں اور پھر اپنے قریبی لوگوں کا ساتھ لیں۔',
  },
  {
    id: 'hp_cm_1',
    style: 'calm',
    category: 'need_help',
    en: 'Pause everything else, {name}. Slow down your breathing, soften your shoulders, and take comfort one gentle minute at a time.',
    ur: 'باقی سب کام ابھی روک دیں، {name}۔ سانس دھیمی کریں، کندھوں کو آرام دیں، اور صرف ایک ایک منٹ سکون سے گزاریں۔',
    suggestionId: 'exercise',
    suggestionEn: 'Open Gentle Exercise',
    suggestionUr: 'آسان مشق کھولیں',
  },
];

export function formatPromptForPeriod(
  period: TimeOfDaySlot,
  preferredName: string,
  recentPromptIds: string[]
): PromptVariant {
  const candidates = PROMPT_VARIANTS.filter((p) => p.period === period);
  const fresh = candidates.filter((p) => !recentPromptIds.includes(p.id));
  const picked = fresh[0] ?? candidates[0];
  const cleanName = typeof preferredName === 'string' ? preferredName.trim() : '';
  const enName = cleanName || 'friend';
  const urName = cleanName || 'دوست';
  return {
    ...picked,
    promptEn: picked.promptEn.replace(/\{name\}/g, enName),
    promptUr: picked.promptUr.replace(/\{name\}/g, urName),
  };
}

export function getFollowUpForMessageId(messageId: string): {
  suggestionId: 'none' | 'exercise' | 'diary' | 'voice' | 'water';
  suggestionEn: string;
  suggestionUr: string;
} {
  const found = REPLY_TEMPLATES.find((t) => t.id === messageId);
  return {
    suggestionId: found?.suggestionId ?? 'none',
    suggestionEn: found?.suggestionEn ?? '',
    suggestionUr: found?.suggestionUr ?? '',
  };
}

export function generateSmartReply(params: {
  period: TimeOfDaySlot;
  category: CheckInReplyCategoryId;
  style: ConversationStyleId;
  preferredName: string;
  userNote?: string;
  previousEntry?: ConversationHistoryEntry;
  recentMessageIds?: string[];
}) {
  const { period, category, style, preferredName, userNote = '', previousEntry, recentMessageIds = [] } = params;
  const enName = preferredName.trim() || 'friend';
  const urName = preferredName.trim() || 'دوست';

  const exactPool = REPLY_TEMPLATES.filter((t) => t.category === category && t.style === style);
  const categoryPool = REPLY_TEMPLATES.filter((t) => t.category === category);
  const pool = exactPool.length > 0 ? exactPool : categoryPool;

  const fresh = pool.filter((t) => !recentMessageIds.includes(t.id));
  const chosen = fresh[0] ?? pool[recentMessageIds.length % pool.length];

  const periodUrMap: Record<TimeOfDaySlot, string> = {
    morning: 'صبح',
    afternoon: 'دوپہر',
    evening: 'شام',
    night: 'رات',
  };

  let replyEn = chosen.en
    .replace(/\{name\}/g, enName)
    .replace(/\{periodEn\}/g, period);
  let replyUr = chosen.ur
    .replace(/\{name\}/g, urName)
    .replace(/\{periodUr\}/g, periodUrMap[period]);

  if (previousEntry) {
    const prevHard =
      previousEntry.replyCategory === 'not_good' ||
      previousEntry.replyCategory === 'worried' ||
      previousEntry.replyCategory === 'need_help';
    const nowBetter = category === 'very_good' || category === 'okay';
    if (prevHard && nowBetter) {
      replyEn += ' I remember earlier felt heavier for you—seeing you steady now brings real relief.';
      replyUr += ' مجھے یاد ہے پہلے وقت تھوڑا بھاری تھا—اب آپ کو بہتر دیکھ کر واقعی اطمینان ہوا۔';
    } else if (prevHard && (category === 'not_good' || category === 'worried')) {
      replyEn += ' Since earlier felt tough too, please give yourself extra rest right now without guilt.';
      replyUr += ' چونکہ پہلے بھی طبیعت بوجھل تھی، اس لیے ابھی خود کو معمول سے زیادہ آرام دیں۔';
    }
  }

  const trimmedNote = userNote.trim();
  if (trimmedNote) {
    const lower = trimmedNote.toLowerCase();
    const mentionsRest =
      lower.includes('tired') ||
      lower.includes('sleep') ||
      lower.includes('exhaust') ||
      trimmedNote.includes('تھک') ||
      trimmedNote.includes('نیند');
    const mentionsPain =
      lower.includes('pain') ||
      lower.includes('ache') ||
      trimmedNote.includes('درد') ||
      trimmedNote.includes('تکلیف');
    const mentionsLonely =
      lower.includes('alone') ||
      lower.includes('lonely') ||
      trimmedNote.includes('تنہا') ||
      trimmedNote.includes('اکیل');

    if (mentionsPain) {
      replyEn += ' If your body is aching, please pause any strain, change posture gently, and ask someone close if discomfort grows.';
      replyUr += ' اگر جسم میں درد یا کھنچاؤ ہے تو بالکل زور نہ ڈالیں، پوزیشن ہلکی بدلیں اور ضرورت ہو تو کسی قریبی فرد کو بتائیں۔';
    } else if (mentionsRest) {
      replyEn += ' Sounds like real tiredness—rest your eyes, sip water, and let chores wait.';
      replyUr += ' آپ کے الفاظ سے گہری تھکن لگ رہی ہے—ابھی آنکھوں اور جسم کو آرام دیں، باقی کام بعد میں ہو جائیں گے۔';
    } else if (mentionsLonely) {
      replyEn += ' Feeling alone hurts—remember your words matter here, and reaching out with one message to a loved one can help.';
      replyUr += ' تنہائی دل کو اداس کرتی ہے—آپ کی بات قیمتی ہے، اور چاہیں تو کسی پیارے کو ایک مختصر پیغام یا کال کر کے دل ہلکا کریں۔';
    } else {
      replyEn += ' Thank you for trusting me with your note—your feelings are heard and safely saved here on your device.';
      replyUr += ' اپنے دل کی بات بانٹنے کا شکریہ—آپ کا یہ پیغام محفوظ اور عزت کے ساتھ صرف آپ کے اپنے موبائل میں محفوظ ہے۔';
    }
  }

  return {
    messageId: chosen.id,
    replyEn,
    replyUr,
    suggestionId: chosen.suggestionId ?? 'none',
    suggestionEn: chosen.suggestionEn ?? '',
    suggestionUr: chosen.suggestionUr ?? '',
  };
}
