import React, { useMemo, useState } from 'react';
import { BookMarked, Heart, Search, Volume2, X } from 'lucide-react';
import { QUOTE_CATEGORIES } from '../data/contentCatalog';
import type { LanguageMode, MotivationalQuote, QuoteCategoryId } from '../types/humdam';
import { speakText } from '../utils/deviceTimeAndAccess';
import { BiText, LiquidGlassCard } from './LiquidGlass';

interface SavedQuotesDrawerProps {
  isOpen: boolean;
  language: LanguageMode;
  quotes: MotivationalQuote[];
  favoriteQuoteIds: number[];
  readQuoteIds: number[];
  onToggleFavorite: (quoteId: number) => void;
  onClose: () => void;
}

export const SavedQuotesDrawer: React.FC<SavedQuotesDrawerProps> = ({
  isOpen,
  language,
  quotes,
  favoriteQuoteIds,
  readQuoteIds,
  onToggleFavorite,
  onClose,
}) => {
  const [filter, setFilter] = useState<'favorites' | 'past' | QuoteCategoryId | 'all'>('favorites');
  const [search, setSearch] = useState('');

  const filteredQuotes = useMemo(() => {
    const term = search.trim().toLowerCase();
    return quotes.filter((q) => {
      const catMatch =
        filter === 'all'
          ? true
          : filter === 'favorites'
          ? favoriteQuoteIds.includes(q.id)
          : filter === 'past'
          ? readQuoteIds.includes(q.id)
          : q.category === filter;

      const textMatch =
        !term ||
        q.quote_ur.toLowerCase().includes(term) ||
        q.quote_en.toLowerCase().includes(term) ||
        q.humdam_comment_ur.toLowerCase().includes(term) ||
        q.humdam_comment_en.toLowerCase().includes(term);

      return catMatch && textMatch;
    });
  }, [quotes, filter, search, favoriteQuoteIds, readQuoteIds]);

  if (!isOpen) return null;

  return (
    <div
      className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-end sm:items-center justify-center p-0 sm:p-4"
      onClick={onClose}
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="w-full sm:max-w-2xl max-h-[86vh] flex flex-col"
      >
        <LiquidGlassCard className="rounded-b-none sm:rounded-3xl p-5 sm:p-6 flex flex-col max-h-[86vh] space-y-4">
          <div className="flex items-center justify-between gap-3">
            <div className="flex items-center gap-2">
              <BookMarked className="h-5 w-5 humdam-accent-text" />
              <h2 className="text-lg font-bold text-slate-900 dark:text-white">
                {language === 'en' ? 'Saved & Past Quotes' : 'محفوظ اور پچھلے اقوال'}
              </h2>
            </div>
            <button
              type="button"
              onClick={onClose}
              aria-label="Close quotes drawer"
              className="min-h-[40px] min-w-[40px] rounded-xl bg-white/60 dark:bg-white/10 border border-white/80 dark:border-white/20 flex items-center justify-center text-slate-700 dark:text-slate-200"
            >
              <X className="h-5 w-5" />
            </button>
          </div>

          <div className="relative">
            <Search className="h-4 w-4 text-slate-400 absolute top-1/2 -translate-y-1/2 start-3.5 pointer-events-none" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder={
                language === 'en' ? 'Search quotes...' : 'اقوال میں تلاش کریں...'
              }
              className="w-full min-h-[42px] ps-10 pe-4 rounded-2xl bg-white/75 dark:bg-white/10 border border-white/85 dark:border-white/20 text-sm text-slate-900 dark:text-white placeholder:text-slate-500 focus:outline-2 focus:outline-[#493052] dark:focus:outline-[#B9A5D6]"
            />
          </div>

          <div className="flex items-center gap-1.5 overflow-x-auto pb-1">
            <button
              type="button"
              onClick={() => setFilter('favorites')}
              className={`min-h-[38px] px-3.5 rounded-xl text-xs font-semibold whitespace-nowrap shrink-0 border ${
                filter === 'favorites'
                  ? 'humdam-accent-btn'
                  : 'bg-white/60 dark:bg-white/10 border-white/80 dark:border-white/20 text-slate-800 dark:text-slate-100'
              }`}
            >
              {language === 'en' ? `Saved (${favoriteQuoteIds.length})` : `محفوظ (${favoriteQuoteIds.length})`}
            </button>
            <button
              type="button"
              onClick={() => setFilter('past')}
              className={`min-h-[38px] px-3.5 rounded-xl text-xs font-semibold whitespace-nowrap shrink-0 border ${
                filter === 'past'
                  ? 'humdam-accent-btn'
                  : 'bg-white/60 dark:bg-white/10 border-white/80 dark:border-white/20 text-slate-800 dark:text-slate-100'
              }`}
            >
              {language === 'en' ? `Past Read (${readQuoteIds.length})` : `پڑھے ہوئے (${readQuoteIds.length})`}
            </button>
            {QUOTE_CATEGORIES.filter((c) => c.id !== 'favorites').map((cat) => (
              <button
                key={cat.id}
                type="button"
                onClick={() => setFilter(cat.id as QuoteCategoryId | 'all')}
                className={`min-h-[38px] px-3.5 rounded-xl text-xs font-semibold whitespace-nowrap shrink-0 border ${
                  filter === cat.id
                    ? 'humdam-accent-btn'
                    : 'bg-white/60 dark:bg-white/10 border-white/80 dark:border-white/20 text-slate-800 dark:text-slate-100'
                }`}
              >
                {language === 'en' ? cat.titleEn : cat.titleUr}
              </button>
            ))}
          </div>

          <div className="overflow-y-auto space-y-3 pe-1 flex-1">
            {filteredQuotes.length === 0 ? (
              <div className="p-8 text-center text-sm text-slate-600 dark:text-slate-300">
                <BiText
                  language={language}
                  en="No quotes in this view yet. Tap the heart icon on any Daily Quote to save it here."
                  ur="اس فہرست میں ابھی کوئی قول موجود نہیں۔ ڈیلی کوٹ پر دل کے نشان کو دبا کر یہاں محفوظ کریں۔"
                />
              </div>
            ) : (
              filteredQuotes.map((q) => {
                const isFav = favoriteQuoteIds.includes(q.id);
                return (
                  <div
                    key={q.id}
                    className="p-4 rounded-2xl bg-white/65 dark:bg-white/8 border border-white/80 dark:border-white/15 space-y-2.5"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <span className="text-xs font-semibold humdam-accent-text">
                        {language === 'en' ? q.category_title_en : q.category_title_ur} · #{q.id}
                      </span>
                      <div className="flex items-center gap-1.5">
                        <button
                          type="button"
                          onClick={() =>
                            speakText(
                              language === 'en'
                                ? `${q.quote_en}. ${q.humdam_comment_en}`
                                : `${q.quote_ur}. ${q.humdam_comment_ur}`,
                              language !== 'en'
                            )
                          }
                          aria-label="Listen to quote"
                          className="min-h-[36px] min-w-[36px] rounded-xl bg-white/70 dark:bg-white/10 border border-white/80 dark:border-white/20 flex items-center justify-center humdam-accent-text"
                        >
                          <Volume2 className="h-4 w-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() => onToggleFavorite(q.id)}
                          aria-label="Save quote"
                          className={`min-h-[36px] min-w-[36px] rounded-xl border flex items-center justify-center ${
                            isFav
                              ? 'bg-rose-500/15 border-rose-500/40 text-rose-600 dark:text-rose-300'
                              : 'bg-white/70 dark:bg-white/10 border-white/80 dark:border-white/20 text-slate-600 dark:text-slate-300'
                          }`}
                        >
                          <Heart className={`h-4 w-4 ${isFav ? 'fill-current' : ''}`} />
                        </button>
                      </div>
                    </div>

                    <p className="text-sm sm:text-base font-semibold text-slate-900 dark:text-white leading-relaxed">
                      <BiText language={language} en={q.quote_en} ur={q.quote_ur} />
                    </p>
                    <p className="text-xs text-slate-600 dark:text-slate-300 pt-1 border-t border-slate-400/15 dark:border-white/10">
                      <BiText language={language} en={q.humdam_comment_en} ur={q.humdam_comment_ur} />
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
