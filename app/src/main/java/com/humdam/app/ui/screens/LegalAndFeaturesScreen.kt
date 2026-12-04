package com.humdam.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.humdam.app.data.AccentPalette
import com.humdam.app.data.LanguageMode
import com.humdam.app.ui.theme.HumdamColors
import com.humdam.app.ui.theme.HumdamSpacing
import com.humdam.app.ui.theme.LiquidGlassCard
import com.humdam.app.ui.theme.LiquidGlassChip
import com.humdam.app.ui.theme.LiquidGlassInsetSurface
import com.humdam.app.ui.theme.LiquidGlassOutlinedButton
import com.humdam.app.ui.theme.UrduSafeText
import com.humdam.app.ui.theme.accentPrimaryColor
import com.humdam.app.util.HumdamAccessibilityHelper

enum class LegalSection {
    TERMS,
    PRIVACY,
    FEATURES
}

private data class PolicyClause(
    val titleEn: String,
    val titleUr: String,
    val bodyEn: String,
    val bodyUr: String
)

private data class FeatureCategoryBlock(
    val titleEn: String,
    val titleUr: String,
    val bulletsEn: List<String>,
    val bulletsUr: List<String>
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LegalAndFeaturesScreen(
    initialSection: LegalSection,
    darkTheme: Boolean,
    languageMode: LanguageMode,
    accentPalette: AccentPalette,
    installedVersion: String,
    accessibilityHelper: HumdamAccessibilityHelper? = null,
    onBack: () -> Unit
) {
    val isUrdu = languageMode == LanguageMode.URDU
    val accentPrimary = accentPrimaryColor(accentPalette, darkTheme)
    val mintAccent = if (darkTheme) HumdamColors.SageMint else HumdamColors.SageMintDeep
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
    val scroll = rememberScrollState()

    val headerTitle = when (activeSection) {
        LegalSection.TERMS -> if (isUrdu) "شرائط و ضوابط" else "Terms & Conditions"
        LegalSection.PRIVACY -> if (isUrdu) "پرائیویسی پالیسی" else "Privacy Policy"
        LegalSection.FEATURES -> if (isUrdu) "ایپ کی مکمل خصوصیات" else "App Features"
    }

    val headerSubtitle = when (activeSection) {
        LegalSection.TERMS -> if (isUrdu) {
            "ذمہ دارانہ، غیر طبی اور آف لائن ذاتی استعمال کے واضح اصول"
        } else {
            "Clear, honest terms for private offline personal wellness use"
        }
        LegalSection.PRIVACY -> if (isUrdu) {
            "صفر انٹرنیٹ · صفر ٹریکنگ · مکمل مقامی تحفظ (GDPR و CCPA اصولوں سے ہم آہنگ)"
        } else {
            "Zero Internet · Zero Tracking · Local-Only Storage (GDPR & CCPA Aligned)"
        }
        LegalSection.FEATURES -> if (isUrdu) {
            "ہمدم میں موجود تمام حقیقی آف لائن سہولیات کا مکمل جائزہ"
        } else {
            "Complete inventory of every real offline tool built inside Humdam"
        }
    }

    val termsClauses = remember {
        listOf(
            PolicyClause(
                titleEn = "1. Purpose & Non-Medical Companion Disclaimer",
                titleUr = "1. مقصد اور غیر طبی ساتھی کی وضاحت",
                bodyEn = "Humdam is a private offline wellness companion, daily reflection journal, routine tracker, and adaptive self-care utility. It does NOT provide medical advice, psychiatric or clinical diagnosis, therapy, prescription guidance, or emergency monitoring. Always consult a qualified healthcare professional regarding any physical or mental health concern.",
                bodyUr = "ہمدم ایک ذاتی، آف لائن فلاحی ساتھی، روزنامچہ، معمولات کا ٹریکر اور آسان نگہداشت کی ایپ ہے۔ یہ کوئی طبی، نفسیاتی یا کلینیکل تشخیص، علاج، دوا کی تجویز یا ہنگامی نگرانی فراہم نہیں کرتی۔ کسی بھی جسمانی یا ذہنی صحت کے معاملے میں ہمیشہ مستند معالج سے رجوع کریں۔"
            ),
            PolicyClause(
                titleEn = "2. Eligibility & Guided Exercise Safety",
                titleUr = "2. اہلیت اور ورزش کے محفوظ استعمال کی شرائط",
                bodyEn = "Move only within your personal comfort zone when trying any adaptive breathing or mobility routine. Stop immediately if you feel pain, dizziness, or strain. Users under the local age of digital consent should use Humdam with parent or guardian guidance.",
                bodyUr = "کسی بھی سانس یا ہلکی جسمانی مشق کے دوران صرف اپنی جسمانی آسانی کے دائرے میں رہیں۔ اگر درد، چکر یا کھنچاؤ محسوس ہو تو فوراً رک جائیں۔ کم عمر صارفین اپنے والدین یا سرپرست کی رہنمائی میں ایپ استعمال کریں۔"
            ),
            PolicyClause(
                titleEn = "3. Offline Data Control, PIN & Backups",
                titleUr = "3. آف لائن ڈیٹا کا اختیار، پن اور بیک اپ",
                bodyEn = "Because Humdam operates 100% locally with zero cloud accounts, only you control your device records. You are responsible for remembering your Privacy PIN, saving your offline PIN Recovery Key/Security Question, and keeping exported JSON backups or Weekly PDF reports stored safely.",
                bodyUr = "چونکہ ہمدم سو فیصد آپ کے ڈیوائس پر کام کرتی ہے اور کوئی کلاؤڈ اکاؤنٹ نہیں بناتی، اس لیے آپ کے ڈیٹا کا مکمل اختیار آپ کے پاس ہے۔ اپنا پرائیویسی پن، آف لائن ریکوری کی/سوال اور برآمد شدہ JSON بیک اپ یا PDF رپورٹس محفوظ رکھنا آپ کی ذمہ داری ہے۔"
            ),
            PolicyClause(
                titleEn = "4. Trusted Contacts & OS Dialer / SMS Handoff",
                titleUr = "4. بااعتماد رابطے اور فون ڈائلر / میسج کا استعمال",
                bodyEn = "Trusted Contacts and official helpline cards inside Humdam never place calls, send SMS messages, or share location automatically. Every call or message action requires explicit confirmation and hands off strictly to your Android system Dialer or Messaging app; standard carrier charges may apply.",
                bodyUr = "بااعتماد رابطے یا ہنگامی نمبر خودکار طور پر کال، میسج یا لوکیشن شیئر نہیں کرتے۔ ہر کارروائی آپ کی واضح تصدیق کے بعد صرف آپ کے فون کی ڈائلر یا میسج ایپ کھولتی ہے، جس پر آپ کے موبائل نیٹ ورک کے عام چارجز لاگو ہو سکتے ہیں۔"
            ),
            PolicyClause(
                titleEn = "5. Intellectual Property & Attribution",
                titleUr = "5. تخلیقی حقوق اور انتساب",
                bodyEn = "Humdam application design, curated offline bilingual content, and adaptive workflows are created by Muhammad Aliyaan Umar for respectful personal, non-commercial wellness support. Redistribution or removal of creator attribution without permission is prohibited.",
                bodyUr = "ہمدم ایپ کا ڈیزائن، دو لسانی مواد اور تمام معاون سہولیات محمد عالیان عمر کی تخلیق ہیں، جو ذاتی و باوقار فلاحی استعمال کے لیے بنائی گئی ہیں۔ اجازت کے بغیر ایپ کا مواد تبدیل کرنا یا تخلیق کار کا نام ہٹانا ممنوع ہے۔"
            ),
            PolicyClause(
                titleEn = "6. Limitation of Liability & Updates",
                titleUr = "6. ذمہ داری کی حدود اور اپ ڈیٹس",
                bodyEn = "Humdam is provided 'as-is' as an offline companion utility. We work diligently to keep data storage reliable, yet device damage, OS uninstallations, or forgotten passcodes without backups cannot be recovered remotely because we hold zero user data. Material updates to these terms are reflected inside new app releases.",
                bodyUr = "ہمدم ایک آف لائن معاون سہولت کے طور پر فراہم کی جاتی ہے۔ اگر فون خراب ہو جائے، ایپ ڈیلیٹ ہو جائے یا بیک اپ کے بغیر پن بھول جائے تو ہم دور سے ڈیٹا بحال نہیں کر سکتے کیونکہ ہمارے پاس آپ کا کوئی ڈیٹا محفوظ نہیں ہوتا۔ شرائط میں تبدیلیاں ایپ کے نئے ورژن میں شامل کی جاتی ہیں۔"
            )
        )
    }

    val privacyClauses = remember {
        listOf(
            PolicyClause(
                titleEn = "1. Strict 100% Offline Architecture (Zero Internet)",
                titleUr = "1. سو فیصد آف لائن نظام (انٹرنیٹ کی صفر اجازت)",
                bodyEn = "Humdam Android does not request or declare the android.permission.INTERNET permission in AndroidManifest.xml. The app includes zero analytics SDKs, zero advertising libraries, zero crash telemetry, zero external APIs, and zero cloud servers. Nothing leaves your phone automatically.",
                bodyUr = "ہمدم اینڈرائیڈ ایپ اپنے AndroidManifest.xml میں انٹرنیٹ (INTERNET) کی اجازت شامل ہی نہیں کرتی۔ اس میں کوئی اشتہار، اینالیٹکس، ٹریکنگ یا کلاؤڈ سرور موجود نہیں۔ آپ کی کوئی معلومات خودکار طریقے سے فون سے باہر نہیں جاتیں۔"
            ),
            PolicyClause(
                titleEn = "2. What Data Is Stored Strictly On Your Device",
                titleUr = "2. آپ کے ڈیوائس پر محفوظ ہونے والا مقامی ڈیٹا",
                bodyEn = "All personal records remain inside private app storage: (a) Room SQLite database (humdam_self_care.db) storing diary entries, voice note metadata, Time Capsules, mood logs, timeline events, daily habits, micro-wins, check-in replies, and trusted contacts; (b) Android DataStore storing theme, language, accessibility choices, and salted PBKDF2-style SHA-256 hashes of your PIN and recovery secrets; (c) Internal app directory voice_notes/*.m4a containing audio recordings you make.",
                bodyUr = "آپ کا تمام ذاتی ڈیٹا صرف فون کی نجی اسٹوریج میں رہتا ہے: (الف) Room ڈیٹا بیس (humdam_self_care.db) جس میں ڈائری، صوتی نوٹس کی تفصیل، ٹائم کیپسول، موڈ، ٹائم لائن، روزانہ عادات، گفتگو ہسٹری اور بااعتماد رابطے شامل ہیں؛ (ب) DataStore ترتیبات اور پن/ریکوری کے محفوظ ہیش؛ (ج) صوتی ریکارڈنگز کی داخلی آڈیو فائلیں (voice_notes/*.m4a)۔"
            ),
            PolicyClause(
                titleEn = "3. Exact Android Permissions Explained",
                titleUr = "3. ایپ کی ہر اینڈرائیڈ اجازت کی شفاف وضاحت",
                bodyEn = "• RECORD_AUDIO: Requested only when you tap Record in Diary or Smart Voice Diary.\n• USE_BIOMETRIC: Optional fingerprint/biometric unlock on devices that support it.\n• POST_NOTIFICATIONS & RECEIVE_BOOT_COMPLETED: Optional offline WorkManager check-in and Time Capsule reminders.\n• VIBRATE: Optional gentle tactile cues for Hearing/Speech routines.\nNo location, camera, contacts list, or background network permissions are requested.",
                bodyUr = "• RECORD_AUDIO: صرف اس وقت مانگی جاتی ہے جب آپ ڈائری یا صوتی ڈائری میں ریکارڈ دبائیں۔\n• USE_BIOMETRIC: اختیاری فنگرپرنٹ ان لاک کے لیے۔\n• POST_NOTIFICATIONS اور RECEIVE_BOOT_COMPLETED: صرف آف لائن یاددہانیوں اور ٹائم کیپسول کے وقت پر اطلاع دینے کے لیے۔\n• VIBRATE: سماعت و گویائی کی مشقوں میں ہلکی وائبریشن کے لیے۔\nایپ لوکیشن، کیمرا یا فون بک کی فہرست تک رسائی نہیں مانگتی۔"
            ),
            PolicyClause(
                titleEn = "4. User-Initiated Exports & System Hand-Offs",
                titleUr = "4. صارف کے اختیار سے بیک اپ، PDF اور کال شارٹ کٹ",
                bodyEn = "Data leaves private app storage only when you explicitly trigger: (a) Offline JSON Backup export via Android Document Picker; (b) Offline Weekly Report PDF export; (c) Tapping Call or Message on a Trusted Contact (after a confirmation prompt), which opens your device Dialer or SMS app; or (d) Tapping optional device Text-to-Speech ('Listen'), which uses your device's built-in TTS engine.",
                bodyUr = "ڈیٹا صرف اسی وقت ایپ سے باہر جاتا ہے جب آپ خود چاہیں: (الف) آف لائن JSON بیک اپ محفوظ کریں؛ (ب) ہفتہ وار PDF رپورٹ برآمد کریں؛ (ج) کسی بااعتماد رابطے پر تصدیق کے بعد فون ڈائلر یا میسج ایپ کھولیں؛ یا (د) 'سنیں' بٹن دبائیں جو فون کا اپنا اسپیچ انجن استعمال کرتا ہے۔"
            ),
            PolicyClause(
                titleEn = "5. Global Privacy Alignment (GDPR & CCPA/CPRA)",
                titleUr = "5. عالمی پرائیویسی حقوق (GDPR اور CCPA/CPRA)",
                bodyEn = "• Right of Access & Portability (GDPR Art. 15 & 20): Inspect all records inside the app and export portable JSON/PDF files anytime.\n• Right to Rectification & Erasure (GDPR Art. 16 & 17): Edit or delete individual entries anytime, or perform a complete wipe via Settings -> Reset Options.\n• CCPA / CPRA Notice: Humdam sells zero personal data, shares zero personal data for cross-context advertising, and collects zero sensitive personal data on external servers.\n• Children's Privacy: Suitable for family-guided personal journaling with zero third-party data harvesting.",
                bodyUr = "• رسائی اور منتقلی کا حق (GDPR): آپ ایپ میں اپنا تمام ڈیٹا دیکھ سکتے ہیں اور جب چاہیں JSON یا PDF میں برآمد کر سکتے ہیں۔\n• ترمیم اور مکمل حذف کا حق: آپ کسی بھی تحریر کو تبدیل یا حذف کر سکتے ہیں، یا Settings -> Reset Options سے تمام ڈیٹا مستقل مٹا سکتے ہیں۔\n• CCPA / CPRA وضاحت: ہمدم کوئی ذاتی ڈیٹا فروخت یا شیئر نہیں کرتی اور نہ کسی بیرونی سرور پر جمع کرتی ہے۔"
            ),
            PolicyClause(
                titleEn = "6. Data Controller & Contact Transparency",
                titleUr = "6. ڈیٹا کنٹرولر اور شفافیت",
                bodyEn = "Because all data stays strictly on your own device, you act as the sole custodian of your records. Application version: $installedVersion · Creator: Muhammad Aliyaan Umar.",
                bodyUr = "چونکہ تمام ڈیٹا صرف آپ کے اپنے فون میں رہتا ہے، اس لیے اس کے واحد نگران آپ خود ہیں۔ ایپ ورژن: $installedVersion · تخلیق کار: محمد عالیان عمر۔"
            )
        )
    }

    val featureBlocks = remember {
        listOf(
            FeatureCategoryBlock(
                titleEn = "1. Offline Smart Companion & Quotes",
                titleUr = "1. آف لائن اسمارٹ ساتھی اور روزانہ اقوال",
                bulletsEn = listOf(
                    "4-period device-clock greetings (Morning, Afternoon, Evening, Night) with gentle check-in prompts and adaptive reply styles (Gentle & Warm, Short & Direct, Encouraging).",
                    "Conversation History drawer saving check-in reflections locally with delete & clear-all controls.",
                    "100 curated motivational quotes paired with 365-day mapping, Saved & Past Quotes library, search, category filters, and optional on-demand 'Listen' speech playback."
                ),
                bulletsUr = listOf(
                    "ڈیوائس کے وقت کے مطابق صبح، دوپہر، شام اور رات کے 4 اوقات میں حال احوال اور گفتگو کے 3 انداز (نرم و مخلص، مختصر و براہِ راست، حوصلہ افزا)۔",
                    "گفتگو کی ہسٹری جہاں آپ کے چیک ان جوابات مقامی طور پر محفوظ رہتے ہیں اور حذف بھی کیے جا سکتے ہیں۔",
                    "100 منتخب حوصلہ افزا اقوال، 365 دن کا نظام، محفوظ اقوال کی لائبریری، تلاش اور اختیاری 'سنیں' وائس سہولت۔"
                )
            ),
            FeatureCategoryBlock(
                titleEn = "2. Daily Care & Adaptive Accessibility",
                titleUr = "2. روزانہ نگہداشت اور خصوصی سہولیات",
                bulletsEn = listOf(
                    "Hydration tracker (up to 20 glasses), Morning/Afternoon/Evening meal check-ins, gentle posture timer, low/medium/steady energy check-in, and Micro-Wins.",
                    "4 adaptive disability profiles (Visual, Hearing/Speech, Physical, Wheelchair Users) unlocking specialized cards like 5-tile Quick Expression Board and visual/vibration cues.",
                    "Guided Exercise player with circular countdown ring, step highlighting, Listen button, and vibration pulses."
                ),
                bulletsUr = listOf(
                    "پانی کے گلاسوں کا حساب، تین وقت کے کھانے، ہلکے آرام/پوزیشن کا ٹائمر، توانائی کی کیفیت اور آج کی چھوٹی کامیابیاں۔",
                    "4 خصوصی شعبے (بصری، سماعت و گویائی، جسمانی، وہیل چیئر) جن کے ساتھ فوری اظہار کارڈز اور وائبریشن اشارے شامل ہیں۔",
                    "گول ٹائمر، مرحلہ وار رہنمائی اور وائبریشن کے ساتھ محفوظ اور آسان ورزشوں کا پلیئر۔"
                )
            ),
            FeatureCategoryBlock(
                titleEn = "3. Diary, Smart Voice Studio & Time Capsules",
                titleUr = "3. ڈائری، صوتی اسٹوڈیو اور ٹائم کیپسول",
                bulletsEn = listOf(
                    "Personal Diary with writing prompts, mood tags, edit/delete, search, and inline voice note recording.",
                    "Smart Voice Diary studio featuring start, pause, resume, playback slider, date-grouped timeline, rename/description, and transcript keywords search.",
                    "Time Capsule Future Letters locked until your chosen future date with live countdowns and optional offline unlock reminders."
                ),
                bulletsUr = listOf(
                    "ذاتی روزنامچہ جس میں تحریری خیالات، موڈ ٹیگز، ترمیم/حذف، تلاش اور صوتی نوٹ کی ریکارڈنگ شامل ہے۔",
                    "اسمارٹ صوتی ڈائری اسٹوڈیو جس میں ریکارڈ، وقفہ، دوبارہ شروع، آڈیو پلے بیک، نام کی تبدیلی اور تاریخ کے مطابق تلاش موجود ہے۔",
                    "ٹائم کیپسول خطوط جو مقررہ تاریخ تک مقفل رہتے ہیں اور کھلنے کی تاریخ یاد دلاتے ہیں۔"
                )
            ),
            FeatureCategoryBlock(
                titleEn = "4. Mood Tracker, Timeline, Weekly PDF & Support",
                titleUr = "4. موڈ ٹریکر، ٹائم لائن، ہفتہ وار رپورٹ اور رابطے",
                bulletsEn = listOf(
                    "Mood Tracker (Happy, Calm, Normal, Sad, Stressed, Tired) with personal notes, interactive calendar view, and 7-day / 30-day charts (non-medical reflection tool).",
                    "Chronological Daily Timeline merging moods, diary entries, voice logs, completed exercises, check-ins, and custom milestones.",
                    "Weekly Progress Report computed strictly from real stored logs with offline PDF file export.",
                    "Trusted Contacts directory separate from official emergency helplines, using confirmation before opening your system Dialer or Messages app."
                ),
                bulletsUr = listOf(
                    "6 کیفیات والا موڈ ٹریکر، ذاتی نوٹ، انٹرایکٹو کیلنڈر اور 7/30 دن کے حقیقی چارٹس (صرف ذاتی آگاہی کے لیے)۔",
                    "روزانہ ٹائم لائن جو موڈ، ڈائری، ورزش، گفتگو اور ذاتی اہم واقعات کو وقت کی ترتیب سے اکٹھا دکھاتی ہے۔",
                    "صرف حقیقی محفوظ ریکارڈز پر مبنی ہفتہ وار کارکردگی رپورٹ اور آف لائن PDF فائل کی برآمدگی۔",
                    "ذاتی بااعتماد رابطے (سرکاری امدادی نمبروں سے الگ) جو آپ کی تصدیق کے بعد فون ڈائلر یا میسج کھولتے ہیں۔"
                )
            ),
            FeatureCategoryBlock(
                titleEn = "5. Themes, RTL/LTR, Privacy Lock & Offline Backup",
                titleUr = "5. تھیم، اردو/انگریزی، پرائیویسی لاک اور بیک اپ",
                bulletsEn = listOf(
                    "Pure AMOLED Black (#000000) Dark Mode & soft Daylight Light Mode paired with 5 accent palettes, adjustable font sizes, high contrast, and reduced motion.",
                    "Full bilingual Urdu (RTL with Noto Naskh Arabic font) and English (LTR) switching across every screen.",
                    "4-digit Privacy PIN, optional Biometric unlock, offline Security Question & 8-character Recovery Key, plus full JSON Backup & Merge/Replace Restore."
                ),
                bulletsUr = listOf(
                    "خالص AMOLED سیاہ (#000000) ڈارک موڈ اور نرم لائٹ موڈ، 5 رنگوں کی تھیمز، فونٹ سائز، ہائی کنٹراسٹ اور کم حرکت کے اختیارات۔",
                    "مکمل اردو (RTL نستعلیق/نسخ فونٹ) اور انگریزی (LTR) کی فوری تبدیلی تمام اسکرینز پر۔",
                    "4 ہندسوں کا پرائیویسی پن، بائیومیٹرک ان لاک، آف لائن سیکیورٹی سوال و ریکوری کی، اور مکمل JSON بیک اپ و بحالی۔"
                )
            )
        )
    }

    val speakFullSection = {
        val text = when (activeSection) {
            LegalSection.TERMS -> termsClauses.joinToString(". ") {
                if (isUrdu) "${it.titleUr}. ${it.bodyUr}" else "${it.titleEn}. ${it.bodyEn}"
            }
            LegalSection.PRIVACY -> privacyClauses.joinToString(". ") {
                if (isUrdu) "${it.titleUr}. ${it.bodyUr}" else "${it.titleEn}. ${it.bodyEn}"
            }
            LegalSection.FEATURES -> featureBlocks.joinToString(". ") { block ->
                val title = if (isUrdu) block.titleUr else block.titleEn
                val bullets = (if (isUrdu) block.bulletsUr else block.bulletsEn).joinToString(". ")
                "$title. $bullets"
            }
        }
        accessibilityHelper?.speak(text, preferUrdu = isUrdu)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(scroll)
            .padding(horizontal = HumdamSpacing.lg, vertical = HumdamSpacing.md),
        verticalArrangement = Arrangement.spacedBy(HumdamSpacing.lg)
    ) {
        // Header Row with 48dp Back & Listen
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
        ) {
            LiquidGlassInsetSurface(
                darkTheme = darkTheme,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = {
                        accessibilityHelper?.stopSpeaking()
                        onBack()
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isUrdu) "واپس" else "Back",
                        tint = accentPrimary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                UrduSafeText(
                    text = headerTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                UrduSafeText(
                    text = headerSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (accessibilityHelper != null) {
                LiquidGlassInsetSurface(
                    darkTheme = darkTheme,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(48.dp)
                        .semantics {
                            contentDescription = if (isUrdu) "صفحہ سنیں" else "Listen to page"
                        }
                ) {
                    IconButton(
                        onClick = { speakFullSection() },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = accentPrimary
                        )
                    }
                }
            }
        }

        // Page Switcher Strip
        LiquidGlassCard(
            darkTheme = darkTheme,
            contentPadding = PaddingValues(HumdamSpacing.md)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)
            ) {
                LiquidGlassChip(
                    label = if (isUrdu) "شرائط و ضوابط" else "Terms",
                    selected = activeSection == LegalSection.TERMS,
                    onClick = {
                        accessibilityHelper?.stopSpeaking()
                        activeSection = LegalSection.TERMS
                    },
                    darkTheme = darkTheme,
                    accentPalette = accentPalette
                )
                LiquidGlassChip(
                    label = if (isUrdu) "پرائیویسی پالیسی" else "Privacy Policy",
                    selected = activeSection == LegalSection.PRIVACY,
                    onClick = {
                        accessibilityHelper?.stopSpeaking()
                        activeSection = LegalSection.PRIVACY
                    },
                    darkTheme = darkTheme,
                    accentPalette = accentPalette
                )
                LiquidGlassChip(
                    label = if (isUrdu) "ایپ خصوصیات" else "App Features",
                    selected = activeSection == LegalSection.FEATURES,
                    onClick = {
                        accessibilityHelper?.stopSpeaking()
                        activeSection = LegalSection.FEATURES
                    },
                    darkTheme = darkTheme,
                    accentPalette = accentPalette
                )
            }
        }

        // Section Banner Summary Card
        LiquidGlassCard(
            darkTheme = darkTheme,
            accentHighlight = if (activeSection == LegalSection.PRIVACY) mintAccent else accentPrimary
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.md)
            ) {
                Icon(
                    imageVector = when (activeSection) {
                        LegalSection.TERMS -> Icons.Rounded.Gavel
                        LegalSection.PRIVACY -> Icons.Rounded.PrivacyTip
                        LegalSection.FEATURES -> Icons.Rounded.AutoAwesome
                    },
                    contentDescription = null,
                    tint = if (activeSection == LegalSection.PRIVACY) mintAccent else accentPrimary,
                    modifier = Modifier.size(26.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    UrduSafeText(
                        text = when (activeSection) {
                            LegalSection.TERMS -> if (isUrdu) "شفاف، آسان اور ذمہ دارانہ معاہدہ" else "Honest Personal Wellness Companion Terms"
                            LegalSection.PRIVACY -> if (isUrdu) "مکمل مقامی تحفظ — صفر کلاؤڈ کلیکشن" else "100% On-Device Privacy — Zero Server Collection"
                            LegalSection.FEATURES -> if (isUrdu) "آپ کی روزمرہ نگہداشت کا مکمل آف لائن نظام" else "Every Tool Built Inside Humdam"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    UrduSafeText(
                        text = if (isUrdu) {
                            "ورژن $installedVersion · تخلیق کار: محمد عالیان عمر"
                        } else {
                            "Version $installedVersion · Created by Muhammad Aliyaan Umar"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (activeSection == LegalSection.PRIVACY) mintAccent else accentPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Body Content
        when (activeSection) {
            LegalSection.TERMS -> {
                termsClauses.forEach { clause ->
                    LiquidGlassCard(darkTheme = darkTheme) {
                        UrduSafeText(
                            text = if (isUrdu) clause.titleUr else clause.titleEn,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = accentPrimary,
                            modifier = Modifier.semantics { heading() }
                        )
                        Spacer(Modifier.height(HumdamSpacing.sm))
                        UrduSafeText(
                            text = if (isUrdu) clause.bodyUr else clause.bodyEn,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            LegalSection.PRIVACY -> {
                privacyClauses.forEach { clause ->
                    LiquidGlassCard(darkTheme = darkTheme) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(HumdamSpacing.sm),
                            modifier = Modifier.semantics { heading() }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = mintAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            UrduSafeText(
                                text = if (isUrdu) clause.titleUr else clause.titleEn,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = accentPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(HumdamSpacing.sm))
                        UrduSafeText(
                            text = if (isUrdu) clause.bodyUr else clause.bodyEn,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            LegalSection.FEATURES -> {
                featureBlocks.forEach { block ->
                    LiquidGlassCard(darkTheme = darkTheme) {
                        UrduSafeText(
                            text = if (isUrdu) block.titleUr else block.titleEn,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = accentPrimary,
                            modifier = Modifier.semantics { heading() }
                        )
                        Spacer(Modifier.height(HumdamSpacing.sm))
                        Column(verticalArrangement = Arrangement.spacedBy(HumdamSpacing.sm)) {
                            val items = if (isUrdu) block.bulletsUr else block.bulletsEn
                            items.forEach { bullet ->
                                LiquidGlassInsetSurface(
                                    darkTheme = darkTheme,
                                    contentPadding = PaddingValues(HumdamSpacing.md),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    UrduSafeText(
                                        text = "• $bullet",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        LiquidGlassOutlinedButton(
            text = if (isUrdu) "ترتیبات پر واپس جائیں" else "Back to Settings",
            onClick = {
                accessibilityHelper?.stopSpeaking()
                onBack()
            },
            darkTheme = darkTheme,
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(HumdamSpacing.navClearance))
    }
}
