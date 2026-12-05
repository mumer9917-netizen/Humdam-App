import React, { useMemo, useState } from 'react';
import {
  AlertTriangle,
  ArrowLeft,
  MessageSquare,
  Pencil,
  Phone,
  PhoneCall,
  Plus,
  ShieldAlert,
  Star,
  Trash2,
  UserCheck,
  X,
} from 'lucide-react';
import type { LanguageMode, TrustedContact } from '../types/humdam';
import {
  isValidTrustedPhone,
  normalizePhoneInput,
  OFFICIAL_EMERGENCY_SERVICES,
} from '../utils/phase2Analytics';
import { BiText, LiquidGlassCard, LiquidGlassStatusBanner } from './LiquidGlass';

interface TrustedContactsViewProps {
  language: LanguageMode;
  contacts: TrustedContact[];
  onAddContact: (contact: TrustedContact) => void;
  onUpdateContact: (contact: TrustedContact) => void;
  onDeleteContact: (id: string) => void;
  onBack: () => void;
}

type PendingAction =
  | {
      kind: 'call' | 'sms';
      label: string;
      phoneNumber: string;
      isEmergency: boolean;
    }
  | null;

export const TrustedContactsView: React.FC<TrustedContactsViewProps> = ({
  language,
  contacts,
  onAddContact,
  onUpdateContact,
  onDeleteContact,
  onBack,
}) => {
  const isEn = language === 'en';
  const [showForm, setShowForm] = useState(false);
  const [editingContact, setEditingContact] = useState<TrustedContact | null>(null);
  const [name, setName] = useState('');
  const [phoneInput, setPhoneInput] = useState('');
  const [relationship, setRelationship] = useState('');
  const [notes, setNotes] = useState('');
  const [isPrimary, setIsPrimary] = useState(false);
  const [formError, setFormError] = useState('');
  const [confirmDeleteId, setConfirmDeleteId] = useState<string | null>(null);
  const [pendingAction, setPendingAction] = useState<PendingAction>(null);
  const [banner, setBanner] = useState<string | null>(null);

  const sortedContacts = useMemo(
    () =>
      [...contacts].sort((a, b) => {
        if (a.isPrimary !== b.isPrimary) return a.isPrimary ? -1 : 1;
        return b.createdAt - a.createdAt;
      }),
    [contacts]
  );

  const resetForm = () => {
    setEditingContact(null);
    setName('');
    setPhoneInput('');
    setRelationship('');
    setNotes('');
    setIsPrimary(false);
    setFormError('');
  };

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    setFormError('');
    const normalizedPhone = normalizePhoneInput(phoneInput);
    if (!name.trim()) {
      setFormError(isEn ? 'Please enter a contact name.' : 'براہِ کرم رابطہ کا نام لکھیں۔');
      return;
    }
    if (!isValidTrustedPhone(normalizedPhone)) {
      setFormError(
        isEn
          ? 'Please enter a valid phone number (3 to 16 digits).'
          : 'براہِ کرم درست فون نمبر درج کریں۔'
      );
      return;
    }

    if (editingContact) {
      onUpdateContact({
        ...editingContact,
        name: name.trim(),
        phoneNumber: normalizedPhone,
        relationship: relationship.trim() || undefined,
        notes: notes.trim() || undefined,
        isPrimary,
      });
      setBanner(isEn ? 'Trusted contact updated.' : 'قابلِ اعتماد رابطہ اپ ڈیٹ ہو گیا۔');
    } else {
      onAddContact({
        id: `tc_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
        name: name.trim(),
        phoneNumber: normalizedPhone,
        relationship: relationship.trim() || undefined,
        notes: notes.trim() || undefined,
        isPrimary,
        createdAt: Date.now(),
      });
      setBanner(isEn ? 'Trusted contact saved privately.' : 'قابلِ اعتماد رابطہ محفوظ ہو گیا۔');
    }
    resetForm();
    setShowForm(false);
  };

  const launchConfirmedIntent = (action: NonNullable<PendingAction>) => {
    const clean = normalizePhoneInput(action.phoneNumber);
    const uri = action.kind === 'call' ? `tel:${clean}` : `sms:${clean}`;
    const anchor = document.createElement('a');
    anchor.href = uri;
    anchor.rel = 'noopener noreferrer';
    document.body.appendChild(anchor);
    anchor.click();
    anchor.remove();
    setPendingAction(null);
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3 px-1">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onBack}
            aria-label={isEn ? 'Back' : 'واپس'}
            className="min-h-[42px] min-w-[42px] rounded-lg bg-white dark:bg-[#181B22] border border-[#E5E7EB] dark:border-[#262A34] flex items-center justify-center text-slate-800 dark:text-slate-100 hover:bg-slate-50 dark:hover:bg-[#21252F] transition-colors duration-150 ease-out"
          >
            <ArrowLeft className={`h-4 w-4 ${!isEn ? 'rotate-180' : ''}`} strokeWidth={1.75} />
          </button>
          <div className="space-y-0.5">
            <h1 className="text-xl sm:text-2xl font-bold text-slate-900 dark:text-slate-50">
              <BiText language={language} en="Trusted Contacts" ur="قابلِ اعتماد رابطے" />
            </h1>
            <p className="text-xs sm:text-sm text-slate-500 dark:text-slate-400">
              <BiText
                language={language}
                en="Quick access to people you trust, separate from official emergency services."
                ur="آپ کے ذاتی قابلِ اعتماد افراد، سرکاری ہنگامی نمبروں سے الگ اور محفوظ۔"
              />
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={() => {
            if (showForm) {
              resetForm();
              setShowForm(false);
            } else {
              resetForm();
              setShowForm(true);
            }
          }}
          className="min-h-[42px] px-4 rounded-lg humdam-accent-btn text-xs sm:text-sm font-semibold flex items-center gap-1.5"
        >
          {showForm ? <X className="h-4 w-4" strokeWidth={1.75} /> : <Plus className="h-4 w-4" strokeWidth={1.75} />}
          <span>
            {showForm
              ? isEn
                ? 'Close'
                : 'بند کریں'
              : isEn
              ? 'Add Contact'
              : 'نیا رابطہ'}
          </span>
        </button>
      </div>

      <LiquidGlassCard className="p-4 flex items-start gap-3">
        <AlertTriangle className="h-4 w-4 text-amber-600 dark:text-amber-400 shrink-0 mt-0.5" strokeWidth={1.75} />
        <p className="text-xs text-slate-600 dark:text-slate-300 leading-relaxed">
          <BiText
            language={language}
            en="Manual Consent Always Required: Humdam never calls, messages, or shares your location automatically. Every call or SMS opens your device dialer/messaging app only after your explicit confirmation."
            ur="مکمل انسانی کنٹرول: ہمدم کبھی خودکار کال، میسج یا لوکیشن شیئر نہیں کرتا۔ ہر کال یا پیغام صرف آپ کی واضح تصدیق کے بعد کھلتا ہے۔"
          />
        </p>
      </LiquidGlassCard>

      {banner && (
        <LiquidGlassStatusBanner
          tone="success"
          message={banner}
          onDismiss={() => setBanner(null)}
        />
      )}

      {showForm && (
        <LiquidGlassCard className="p-5 sm:p-6 space-y-4">
          <h2 className="text-base font-bold text-slate-900 dark:text-slate-50">
            {editingContact
              ? isEn
                ? 'Edit Trusted Contact'
                : 'رابطہ میں ترمیم'
              : isEn
              ? 'Add Personal Trusted Contact'
              : 'ذاتی قابلِ اعتماد رابطہ شامل کریں'}
          </h2>
          <form onSubmit={handleSave} className="space-y-3.5">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <input
                type="text"
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder={isEn ? 'Full Name *' : 'مکمل نام *'}
                className="w-full min-h-[42px] px-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm text-slate-900 dark:text-slate-100"
              />
              <input
                type="tel"
                value={phoneInput}
                onChange={(e) => setPhoneInput(e.target.value)}
                dir="ltr"
                placeholder={isEn ? 'Phone Number *' : 'فون نمبر *'}
                className="w-full min-h-[42px] px-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm text-slate-900 dark:text-slate-100"
              />
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <input
                type="text"
                value={relationship}
                onChange={(e) => setRelationship(e.target.value)}
                placeholder={
                  isEn ? 'Relationship (e.g., Sister, Caregiver, Friend)' : 'رشتہ (مثلاً بھائی، دوست، نگہداشت)'
                }
                className="w-full min-h-[42px] px-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm text-slate-900 dark:text-slate-100"
              />
              <label className="min-h-[42px] px-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] flex items-center gap-2.5 text-xs font-semibold text-slate-800 dark:text-slate-200 cursor-pointer">
                <input
                  type="checkbox"
                  checked={isPrimary}
                  onChange={(e) => setIsPrimary(e.target.checked)}
                  className="h-4 w-4 accent-[#1E293B] dark:accent-slate-300"
                />
                <span>{isEn ? 'Pin as Primary Contact' : 'بنیادی رابطہ بنائیں'}</span>
              </label>
            </div>

            <textarea
              rows={2}
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
              placeholder={isEn ? 'Optional note...' : 'اختیاری نوٹ...'}
              className="w-full p-3.5 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] border border-[#E5E7EB] dark:border-[#262A34] text-sm text-slate-900 dark:text-slate-100"
            />

            {formError && <LiquidGlassStatusBanner tone="warning" message={formError} />}

            <div className="flex justify-end">
              <button
                type="submit"
                className="min-h-[44px] px-5 rounded-lg humdam-accent-btn text-xs sm:text-sm font-semibold"
              >
                {editingContact
                  ? isEn
                    ? 'Save Changes'
                    : 'تبدیلیاں محفوظ کریں'
                  : isEn
                  ? 'Save Contact'
                  : 'رابطہ محفوظ کریں'}
              </button>
            </div>
          </form>
        </LiquidGlassCard>
      )}

      {/* SECTION 1: PERSONAL TRUSTED CONTACTS */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <div className="flex items-center gap-2">
          <UserCheck className="h-5 w-5 humdam-accent-text" strokeWidth={1.75} />
          <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-slate-50">
            {isEn
              ? `Personal Support Circle (${sortedContacts.length})`
              : `ذاتی معاون حلقہ (${sortedContacts.length})`}
          </h2>
        </div>

        {sortedContacts.length === 0 ? (
          <p className="text-xs sm:text-sm text-slate-500 dark:text-slate-400 py-3">
            {isEn
              ? 'No trusted personal contacts saved yet. Tap "Add Contact" to save someone close to you.'
              : 'ابھی تک کوئی ذاتی رابطہ محفوظ نہیں۔ کسی قابلِ اعتماد فرد کو شامل کرنے کے لیے "نیا رابطہ" دبائیں۔'}
          </p>
        ) : (
          <div className="divide-y divide-[#E5E7EB] dark:divide-[#262A34]">
            {sortedContacts.map((contact) => (
              <div key={contact.id} className="py-4 first:pt-1 last:pb-1 space-y-3">
                <div className="flex items-start justify-between gap-3">
                  <div className="space-y-1 min-w-0">
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="text-base font-bold text-slate-900 dark:text-slate-100">
                        {contact.name}
                      </span>
                      {contact.isPrimary && (
                        <span className="px-2 py-0.5 rounded bg-[#F1F5F9] dark:bg-[#21252F] humdam-accent-text text-[11px] font-bold flex items-center gap-1">
                          <Star className="h-3 w-3 fill-current" strokeWidth={1.75} />
                          <span>{isEn ? 'Primary' : 'بنیادی'}</span>
                        </span>
                      )}
                      {contact.relationship && (
                        <span className="text-xs text-slate-500 dark:text-slate-400">
                          · {contact.relationship}
                        </span>
                      )}
                    </div>
                    <div dir="ltr" className="text-sm font-semibold tabular-nums humdam-accent-text">
                      {contact.phoneNumber}
                    </div>
                    {contact.notes && (
                      <p className="text-xs text-slate-600 dark:text-slate-300">{contact.notes}</p>
                    )}
                  </div>

                  {confirmDeleteId === contact.id ? (
                    <div className="flex items-center gap-1.5 shrink-0">
                      <button
                        type="button"
                        onClick={() => {
                          onDeleteContact(contact.id);
                          setConfirmDeleteId(null);
                        }}
                        className="min-h-[34px] px-3 rounded-lg bg-rose-600 text-white text-xs font-semibold"
                      >
                        {isEn ? 'Delete' : 'حذف'}
                      </button>
                      <button
                        type="button"
                        onClick={() => setConfirmDeleteId(null)}
                        className="min-h-[34px] px-2.5 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold"
                      >
                        {isEn ? 'Cancel' : 'منسوخ'}
                      </button>
                    </div>
                  ) : (
                    <div className="flex items-center gap-1 shrink-0">
                      <button
                        type="button"
                        onClick={() => {
                          setEditingContact(contact);
                          setName(contact.name);
                          setPhoneInput(contact.phoneNumber);
                          setRelationship(contact.relationship ?? '');
                          setNotes(contact.notes ?? '');
                          setIsPrimary(contact.isPrimary);
                          setShowForm(true);
                          window.scrollTo({ top: 0, behavior: 'smooth' });
                        }}
                        aria-label="Edit contact"
                        className="min-h-[36px] min-w-[36px] rounded-lg text-slate-500 hover:text-slate-900 dark:hover:text-slate-100 hover:bg-[#F1F5F9] dark:hover:bg-[#21252F] flex items-center justify-center transition-colors duration-150 ease-out"
                      >
                        <Pencil className="h-4 w-4" strokeWidth={1.75} />
                      </button>
                      <button
                        type="button"
                        onClick={() => setConfirmDeleteId(contact.id)}
                        aria-label="Delete contact"
                        className="min-h-[36px] min-w-[36px] rounded-lg text-slate-500 hover:text-rose-600 hover:bg-rose-50 dark:hover:bg-rose-950/35 flex items-center justify-center transition-colors duration-150 ease-out"
                      >
                        <Trash2 className="h-4 w-4" strokeWidth={1.75} />
                      </button>
                    </div>
                  )}
                </div>

                <div className="flex flex-wrap items-center gap-2">
                  <button
                    type="button"
                    onClick={() =>
                      setPendingAction({
                        kind: 'call',
                        label: contact.name,
                        phoneNumber: contact.phoneNumber,
                        isEmergency: false,
                      })
                    }
                    className="min-h-[40px] px-4 rounded-lg humdam-accent-btn text-xs font-semibold flex items-center gap-1.5"
                  >
                    <Phone className="h-4 w-4" strokeWidth={1.75} />
                    <span>{isEn ? 'Call Shortcut' : 'کال شارٹ کٹ'}</span>
                  </button>
                  <button
                    type="button"
                    onClick={() =>
                      setPendingAction({
                        kind: 'sms',
                        label: contact.name,
                        phoneNumber: contact.phoneNumber,
                        isEmergency: false,
                      })
                    }
                    className="min-h-[40px] px-4 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold text-slate-800 dark:text-slate-200 flex items-center gap-1.5 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
                  >
                    <MessageSquare className="h-4 w-4 humdam-accent-text" strokeWidth={1.75} />
                    <span>{isEn ? 'Message Shortcut' : 'پیغام شارٹ کٹ'}</span>
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </LiquidGlassCard>

      {/* SECTION 2: OFFICIAL EMERGENCY HELPLINES */}
      <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-4">
        <div className="flex items-start gap-2.5">
          <ShieldAlert className="h-5 w-5 text-rose-600 dark:text-rose-400 shrink-0 mt-0.5" strokeWidth={1.75} />
          <div className="space-y-0.5">
            <h2 className="text-base sm:text-lg font-bold text-rose-700 dark:text-rose-300">
              {isEn ? 'Official Emergency Services' : 'سرکاری ہنگامی امدادی نمبرز'}
            </h2>
            <p className="text-xs text-slate-600 dark:text-slate-300">
              {isEn
                ? 'Separate from your personal trusted contacts. Dial only for genuine emergencies after confirmation.'
                : 'یہ آپ کے ذاتی رابطوں سے الگ سرکاری ہنگامی خدمات ہیں۔ صرف حقیقی ہنگامی صورت حال میں استعمال کریں۔'}
            </p>
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
          {OFFICIAL_EMERGENCY_SERVICES.map((svc) => (
            <div
              key={svc.id}
              className="p-4 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] space-y-3 flex flex-col justify-between"
            >
              <div className="space-y-1">
                <div className="flex items-center justify-between gap-2">
                  <span className="text-sm font-bold text-slate-900 dark:text-slate-100">
                    {isEn ? svc.titleEn : svc.titleUr}
                  </span>
                  <span
                    dir="ltr"
                    className="px-2 py-0.5 rounded bg-rose-600 text-white text-xs font-bold tabular-nums"
                  >
                    {svc.number}
                  </span>
                </div>
                <p className="text-xs text-slate-600 dark:text-slate-300">
                  {isEn ? svc.descriptionEn : svc.descriptionUr}
                </p>
              </div>
              <button
                type="button"
                onClick={() =>
                  setPendingAction({
                    kind: 'call',
                    label: isEn ? svc.titleEn : svc.titleUr,
                    phoneNumber: svc.number,
                    isEmergency: true,
                  })
                }
                className="w-full min-h-[38px] px-3 rounded-lg bg-rose-600 hover:bg-rose-700 text-white text-xs font-semibold flex items-center justify-center gap-1.5 transition-colors duration-150 ease-out"
              >
                <PhoneCall className="h-4 w-4" strokeWidth={1.75} />
                <span>{isEn ? `Dial ${svc.number}` : `${svc.number} ڈائل کریں`}</span>
              </button>
            </div>
          ))}
        </div>
      </LiquidGlassCard>

      {/* Confirmation Dialog */}
      {pendingAction && (
        <div
          className="fixed inset-0 z-50 bg-slate-950/50 flex items-center justify-center p-4"
          onClick={() => setPendingAction(null)}
        >
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-sm">
            <LiquidGlassCard className="p-6 space-y-4">
              <h3 className="text-base font-bold text-slate-900 dark:text-slate-50">
                {pendingAction.kind === 'call'
                  ? isEn
                    ? 'Open Phone Dialer?'
                    : 'فون ڈائلر کھولیں؟'
                  : isEn
                  ? 'Open Messaging App?'
                  : 'میسج ایپ کھولیں؟'}
              </h3>
              <p className="text-xs sm:text-sm text-slate-600 dark:text-slate-300 leading-relaxed">
                {isEn
                  ? `You are about to open ${
                      pendingAction.kind === 'call' ? 'your phone dialer' : 'your SMS composer'
                    } for ${pendingAction.label} (${pendingAction.phoneNumber}). Nothing is sent automatically.`
                  : `آپ ${pendingAction.label} (${pendingAction.phoneNumber}) کے لیے ${
                      pendingAction.kind === 'call' ? 'فون ڈائلر' : 'ایس ایم ایس ایپ'
                    } کھولنے لگے ہیں۔ کوئی کال یا میسج خودکار نہیں بھیجا جاتا۔`}
              </p>
              <div className="flex justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setPendingAction(null)}
                  className="min-h-[40px] px-3.5 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-xs font-semibold text-slate-800 dark:text-slate-200"
                >
                  {isEn ? 'Cancel' : 'منسوخ'}
                </button>
                <button
                  type="button"
                  onClick={() => launchConfirmedIntent(pendingAction)}
                  className={`min-h-[40px] px-4 rounded-lg text-xs font-semibold ${
                    pendingAction.isEmergency ? 'bg-rose-600 text-white' : 'humdam-accent-btn'
                  }`}
                >
                  {isEn ? 'Continue' : 'جاری رکھیں'}
                </button>
              </div>
            </LiquidGlassCard>
          </div>
        </div>
      )}
    </div>
  );
};
