import React, { useState } from 'react';
import {
  CheckCircle2,
  Download,
  FileArchive,
  FileCode2,
  Globe,
  Smartphone,
} from 'lucide-react';
import pkg from '../../package.json';
import type { LanguageMode } from '../types/humdam';
import {
  downloadAndroidProjectZip,
  downloadOfflineAssetsZip,
  downloadPortableOfflineHtml,
  downloadSingleJsonAsset,
} from '../utils/projectBundler';
import { BiText, LiquidGlassCard } from './LiquidGlass';

interface VersionDownloadCenterProps {
  language: LanguageMode;
  onExportPersonalBackup?: () => void;
}

export const VersionDownloadCenter: React.FC<VersionDownloadCenterProps> = ({
  language,
  onExportPersonalBackup,
}) => {
  const [downloadingAndroid, setDownloadingAndroid] = useState(false);
  const [downloadingAssets, setDownloadingAssets] = useState(false);
  const [downloadNotice, setDownloadNotice] = useState('');

  const handleDownloadAndroid = async () => {
    setDownloadingAndroid(true);
    setDownloadNotice('');
    try {
      const fileCount = await downloadAndroidProjectZip();
      setDownloadNotice(
        language === 'en'
          ? `Downloaded Humdam_Complete_Project.zip (${fileCount} files packaged).`
          : `فائل Humdam_Complete_Project.zip ڈاؤن لوڈ ہو گئی (${fileCount} فائلیں شامل ہیں)۔`
      );
    } finally {
      setDownloadingAndroid(false);
    }
  };

  const handleDownloadAssets = async () => {
    setDownloadingAssets(true);
    setDownloadNotice('');
    try {
      await downloadOfflineAssetsZip();
      setDownloadNotice(
        language === 'en'
          ? `Downloaded Humdam_v${pkg.version}_Offline_Assets.zip.`
          : `فائل Humdam_v${pkg.version}_Offline_Assets.zip ڈاؤن لوڈ ہو گئی۔`
      );
    } finally {
      setDownloadingAssets(false);
    }
  };

  const handleDownloadPortableHtml = () => {
    downloadPortableOfflineHtml();
    setDownloadNotice(
      language === 'en'
        ? `Downloaded Humdam_v${pkg.version}_Portable_Offline.html.`
        : `فائل Humdam_v${pkg.version}_Portable_Offline.html ڈاؤن لوڈ ہو گئی۔`
    );
  };

  return (
    <LiquidGlassCard as="section" className="p-5 sm:p-6 space-y-5">
      <div className="space-y-1">
        <div className="flex items-center gap-2 humdam-accent-text text-xs font-semibold">
          <Download className="h-4 w-4" strokeWidth={1.75} />
          <span>
            {language === 'en'
              ? `Humdam v${pkg.version} Releases`
              : `ہمدم v${pkg.version} — ورژن ڈاؤن لوڈ`}
          </span>
        </div>
        <h2 className="text-lg sm:text-xl font-bold text-slate-900 dark:text-slate-50">
          <BiText
            language={language}
            ur="پریویو سے براہِ راست ایپ ورژن ڈاؤن لوڈ کریں"
            en="Download App Versions Directly from Preview"
          />
        </h2>
        <p className="text-xs sm:text-sm text-slate-500 dark:text-slate-400">
          <BiText
            language={language}
            ur="اینڈرائیڈ APK-ریڈی پروجیکٹ، آف لائن پورٹیبل ویب ورژن یا مکمل JSON ڈیٹا فائلز ایک کلک میں حاصل کریں۔"
            en="Download the complete Android APK-ready Gradle project, a portable offline HTML app, or raw JSON asset bundles."
          />
        </p>
      </div>

      {downloadNotice && (
        <div className="px-4 py-3 rounded-lg bg-emerald-50 dark:bg-emerald-950/35 border border-emerald-200 dark:border-emerald-800/60 text-xs sm:text-sm font-medium text-emerald-800 dark:text-emerald-200 flex items-center gap-2">
          <CheckCircle2 className="h-4 w-4 shrink-0" strokeWidth={1.75} />
          <span>{downloadNotice}</span>
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="p-4 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] flex flex-col justify-between gap-4">
          <div className="space-y-2">
            <div className="flex items-center gap-2 humdam-accent-text font-bold text-sm">
              <Smartphone className="h-4 w-4 shrink-0" strokeWidth={1.75} />
              <span>
                {language === 'en' ? 'Complete Source Project' : 'مکمل سورس کوڈ پروجیکٹ'}
              </span>
            </div>
            <p className="text-xs text-slate-600 dark:text-slate-300 leading-relaxed">
              <BiText
                language={language}
                ur="مکمل Kotlin Jetpack Compose + Room DB + GitHub Actions APK بلڈ + ویب پریویو سورس کوڈ ایک ہی زپ فائل (.zip) میں۔"
                en="Full Android Kotlin Compose, Room DB, Gradle, GitHub Actions APK workflow & Web preview source in one (.zip)."
              />
            </p>
          </div>

          <button
            type="button"
            disabled={downloadingAndroid}
            onClick={handleDownloadAndroid}
            className="min-h-[44px] w-full px-4 rounded-lg humdam-accent-btn text-xs font-semibold flex items-center justify-center gap-2 disabled:opacity-60"
          >
            <FileArchive className="h-4 w-4 shrink-0" strokeWidth={1.75} />
            <span>
              {downloadingAndroid
                ? language === 'en'
                  ? 'Packaging...'
                  : 'تیار ہو رہا ہے...'
                : language === 'en'
                ? 'Download Complete (.zip)'
                : 'مکمل سورس کوڈ (.zip)'}
            </span>
          </button>
        </div>

        <div className="p-4 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] flex flex-col justify-between gap-4">
          <div className="space-y-2">
            <div className="flex items-center gap-2 humdam-accent-text font-bold text-sm">
              <Globe className="h-4 w-4 shrink-0" strokeWidth={1.75} />
              <span>
                {language === 'en' ? 'Offline Web Version' : 'آف لائن ویب ورژن'}
              </span>
            </div>
            <p className="text-xs text-slate-600 dark:text-slate-300 leading-relaxed">
              <BiText
                language={language}
                ur="ایک فائل پر مشتمل آف لائن HTML ایپ—کسی بھی موبائل یا کمپیوٹر براؤزر میں انٹرنیٹ کے بغیر کھولیں۔"
                en="Single-file standalone HTML reader with all 100 quotes & 16 adaptive exercises offline."
              />
            </p>
          </div>

          <button
            type="button"
            onClick={handleDownloadPortableHtml}
            className="min-h-[44px] w-full px-4 rounded-lg humdam-accent-btn text-xs font-semibold flex items-center justify-center gap-2"
          >
            <Download className="h-4 w-4 shrink-0" strokeWidth={1.75} />
            <span>
              {language === 'en' ? 'Download Offline (.html)' : 'آف لائن ویب (.html)'}
            </span>
          </button>
        </div>

        <div className="p-4 rounded-lg bg-[#F8FAFC] dark:bg-[#21252F] flex flex-col justify-between gap-4">
          <div className="space-y-2">
            <div className="flex items-center gap-2 humdam-accent-text font-bold text-sm">
              <FileCode2 className="h-4 w-4 shrink-0" strokeWidth={1.75} />
              <span>
                {language === 'en' ? 'Offline JSON Bundle' : 'آف لائن ڈیٹا بنڈل'}
              </span>
            </div>
            <p className="text-xs text-slate-600 dark:text-slate-300 leading-relaxed">
              <BiText
                language={language}
                ur="100 پیغامات، 365 دن کی فہرست اور معذوری کی مشقوں کی تمام JSON فائلیں (.zip)۔"
                en="Bundled quotes_100, quotes_365 & exercises_by_disability JSON assets (.zip)."
              />
            </p>
          </div>

          <button
            type="button"
            disabled={downloadingAssets}
            onClick={handleDownloadAssets}
            className="min-h-[44px] w-full px-4 rounded-lg bg-white dark:bg-[#181B22] border border-[#E5E7EB] dark:border-[#262A34] text-slate-800 dark:text-slate-200 text-xs font-semibold flex items-center justify-center gap-2 hover:bg-slate-50 dark:hover:bg-[#262A34] transition-colors duration-150 ease-out"
          >
            <Download className="h-4 w-4 shrink-0" strokeWidth={1.75} />
            <span>
              {downloadingAssets
                ? language === 'en'
                  ? 'Packaging...'
                  : 'تیار ہو رہا ہے...'
                : language === 'en'
                ? 'Download Assets (.zip)'
                : 'ڈیٹا بنڈل (.zip)'}
            </span>
          </button>
        </div>
      </div>

      <div className="pt-3 border-t border-[#E5E7EB] dark:border-[#262A34] flex flex-wrap items-center justify-between gap-2 text-xs">
        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={() => downloadSingleJsonAsset('quotes100')}
            className="min-h-[36px] px-3 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
          >
            motivational_quotes_100.json
          </button>
          <button
            type="button"
            onClick={() => downloadSingleJsonAsset('quotes365')}
            className="min-h-[36px] px-3 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
          >
            quotes_365.json
          </button>
          <button
            type="button"
            onClick={() => downloadSingleJsonAsset('exercises')}
            className="min-h-[36px] px-3 rounded-lg bg-[#F1F5F9] dark:bg-[#21252F] text-slate-800 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors duration-150 ease-out"
          >
            exercises_by_disability.json
          </button>
        </div>

        {onExportPersonalBackup && (
          <button
            type="button"
            onClick={onExportPersonalBackup}
            className="min-h-[36px] px-3.5 rounded-lg humdam-accent-btn font-semibold"
          >
            {language === 'en' ? 'Export Personal Data' : 'ذاتی ڈیٹا بیک اپ'}
          </button>
        )}
      </div>
    </LiquidGlassCard>
  );
};
