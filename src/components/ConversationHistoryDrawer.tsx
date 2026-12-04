import React, { useState } from 'react';
import { MessageSquareHeart, Trash2, Volume2, X } from 'lucide-react';
import type { ConversationHistoryEntry, LanguageMode } from '../types/humdam';
import { CONVERSATION_STYLES } from '../utils/smartConversationEngine';
import { speakText } from '../utils/deviceTimeAndAccess';
import { LiquidGlassCard } from './LiquidGlass';

interface ConversationHistoryDrawerProps {
  isOpen: boolean;
  language: LanguageMode;
  entries: ConversationHistoryEntry[];
  onDeleteEntry: (id: string) => void;
  onClearAll: () => void;
  onClose: () => void;
}

export const ConversationHistoryDrawer: React.FC<ConversationHistoryDrawerProps> = ({
  isOpen,
  language,
  entries,
  onDeleteEntry,
  onClearAll,
  onClose,
}) => {
  const [confirmClear, setConfirmClear] = useState(false);

  if (!isOpen) return null;

  const periodLabel = (period: string) => {
    switch (period) {
      case 'morning':
        return language === 'en' ? 'Morning' : 'صبح';
      case 'afternoon':
        return language === 'en' ? 'Afternoon' : 'دوپہر';
      case 'evening':
        return language === 'en' ? 'Evening' : 'شام';
      case 'night':
        return language === 'en' ? 'Night' : 'رات';
      default:
        return period;
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-end sm:items-center justify-center p-0 sm:p-4"
      onClick={onClose}
    >
      <div
        className="w-full sm:max-w-2xl max-h-[86vh] flex flex-col"
        onClick={(e) => e.stopPropagation()}
      >
        <LiquidGlassCard className="p-5 sm:p-6 rounded-b-none sm:rounded-3xl flex flex-col max-h-[86vh] space-y-4">
          <div className="flex items-center justify-between gap-3">
            <div className="flex items-center gap-2.5">
              <MessageSquareHeart className="h-5 w-5 humdam-accent-text shrink-0" />
              <div>
                <h2 className="text-base sm:text-lg font-bold text-slate-900 dark:text-white">
                  {language === 'en' ? 'Humdam Conversation History' : 'ہمدم سے گفتگو کی ہسٹری'}
                </h2>
                <p className="text-xs text-slate-600 dark:text-slate-300">
                  {language === 'en'
                    ? `${entries.length} offline check-ins saved locally`
                    : `${entries.length} محفوظ چیک ان · 100% آف لائن`}
                </p>
              </div>
            </div>

            <div className="flex items-center gap-2">
              {entries.length > 0 && !confirmClear && (
                <button
                  type="button"
                  onClick={() => setConfirmClear(true)}
                  className="min-h-[38px] px-3 rounded-xl bg-rose-600/12 border border-rose-600/30 text-rose-700 dark:text-rose-300 text-xs font-semibold"
                >
                  {language === 'en' ? 'Clear All' : 'سب صاف کریں'}
                </button>
              )}
              <button
                type="button"
                onClick={onClose}
                aria-label="Close history"
                className="min-h-[40px] min-w-[40px] rounded-xl bg-white/65 dark:bg-white/10 border border-white/80 dark:border-white/20 flex items-center justify-center text-slate-700 dark:text-slate-200"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
          </div>

          {confirmClear && (
            <div className="p-3.5 rounded-2xl bg-rose-600/12 border border-rose-600/30 flex flex-wrap items-center justify-between gap-3">
              <p className="text-xs font-medium text-rose-800 dark:text-rose-200">
                {language === 'en'
                  ? 'Clear all saved check-ins? Your diary and letters stay safe.'
                  : 'تمام محفوظ چیک ان ہٹا دیے جائیں؟ آپ کی ڈائری اور خطوط محفوظ رہیں گے۔'}
              </p>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => setConfirmClear(false)}
                  className="min-h-[34px] px-3 rounded-xl bg-white/75 dark:bg-white/10 text-xs font-semibold"
                >
                  {language === 'en' ? 'Cancel' : 'منسوخ'}
                </button>
                <button
                  type="button"
                  onClick={() => {
                    onClearAll();
                    setConfirmClear(false);
                  }}
                  className="min-h-[34px] px-3 rounded-xl bg-rose-600 text-white text-xs font-semibold"
                >
                  {language === 'en' ? 'Confirm' : 'صاف کریں'}
                </button>
              </div>
            </div>
          )}

          <div className="flex-1 overflow-y-auto space-y-3 pe-1">
            {entries.length === 0 ? (
              <div className="p-6 rounded-2xl bg-white/55 dark:bg-white/8 border border-white/80 dark:border-white/15 text-center text-sm text-slate-600 dark:text-slate-300">
                {language === 'en'
                  ? 'No check-ins saved yet. Reply to Humdam on Home to start your private history.'
                  : 'ابھی کوئی چیک ان محفوظ نہیں۔ ہوم اسکرین سے ہمدم کو اپنا حال بتائیں۔'}
              </div>
            ) : (
              entries.map((entry) => {
                const styleMeta = CONVERSATION_STYLES.find((s) => s.id === entry.styleId);
                const dt = new Date(entry.timestamp).toLocaleString(
                  language === 'en' ? 'en-US' : 'ur-PK',
                  { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }
                );
                return (
                  <div
                    key={entry.id}
                    className="p-4 rounded-2xl bg-white/60 dark:bg-white/8 border border-white/85 dark:border-white/15 space-y-2.5"
                  >
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <div className="text-xs font-bold humdam-accent-text">
                          {periodLabel(entry.period)} ·{' '}
                          {language === 'en'
                            ? styleMeta?.titleEn ?? entry.styleId
                            : styleMeta?.titleUr ?? entry.styleId}
                        </div>
                        <div className="text-[11px] text-slate-500 dark:text-slate-400" dir="ltr">
                          {dt}
                        </div>
                      </div>
                      <div className="flex items-center gap-1.5">
                        <button
                          type="button"
                          onClick={() =>
                            speakText(
                              language === 'en' ? entry.humdamReplyEn : entry.humdamReplyUr,
                              language !== 'en'
                            )
                          }
                          aria-label={language === 'en' ? 'Listen' : 'سنیں'}
                          className="min-h-[34px] min-w-[34px] rounded-xl bg-white/75 dark:bg-white/10 border border-white/80 dark:border-white/20 flex items-center justify-center humdam-accent-text"
                        >
                          <Volume2 className="h-4 w-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() => onDeleteEntry(entry.id)}
                          aria-label={language === 'en' ? 'Delete' : 'حذف کریں'}
                          className="min-h-[34px] min-w-[34px] rounded-xl bg-white/75 dark:bg-white/10 border border-white/80 dark:border-white/20 flex items-center justify-center text-slate-600 dark:text-slate-300 hover:text-rose-600"
                        >
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>
                    </div>

                    <div className="p-2.5 rounded-xl bg-white/65 dark:bg-white/8 border border-white/80 dark:border-white/15 text-xs">
                      <span className="font-semibold text-slate-900 dark:text-white">
                        {language === 'en'
                          ? `You: ${entry.userChoiceEn}`
                          : `آپ: ${entry.userChoiceUr}`}
                      </span>
                      {entry.userNote && (
                        <p className="mt-1 text-slate-600 dark:text-slate-300 italic">
                          "{entry.userNote}"
                        </p>
                      )}
                    </div>

                    <p className="text-xs sm:text-sm text-slate-800 dark:text-slate-100 leading-relaxed">
                      {language === 'en' ? entry.humdamReplyEn : entry.humdamReplyUr}
                    </p>
                  </div>
                );
              })
            )}
          </div>
        </LiquidGlassCard>
      </div>
    </div>
  );
};
