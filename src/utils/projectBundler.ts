import JSZip from 'jszip';
import pkg from '../../package.json';
import buildApkYml from '../../.github/workflows/build-apk.yml?raw';
import readmeRaw from '../../README.md?raw';
import changelogRaw from '../../CHANGELOG.md?raw';
import releaseNotesRaw from '../../RELEASE_NOTES.md?raw';
import thirdPartyLicenseRaw from '../../THIRD_PARTY_FONT_LICENSE.txt?raw';
import gradlewRaw from '../../gradlew?raw';
import gradlewBatRaw from '../../gradlew.bat?raw';
import gradleWrapperPropsRaw from '../../gradle/wrapper/gradle-wrapper.properties?raw';
import gitignoreRaw from '../../.gitignore?raw';
import envExampleRaw from '../../.env.example?raw';
import quotes100Raw from '../data/motivational_quotes_100.json?raw';
import quotes365Raw from '../data/quotes_365.json?raw';
import exercisesRaw from '../data/exercises_by_disability.json?raw';

const rootGradleFiles = import.meta.glob(
  ['/build.gradle.kts', '/settings.gradle.kts', '/gradle.properties'],
  { query: '?raw', import: 'default' }
) as Record<string, () => Promise<string>>;

const rootWebConfigFiles = import.meta.glob(
  ['/index.html', '/package.json', '/tsconfig.json', '/vite.config.ts', '/metadata.json'],
  { query: '?raw', import: 'default' }
) as Record<string, () => Promise<string>>;

const webSourceFiles = import.meta.glob(
  ['/src/**/*.ts', '/src/**/*.tsx', '/src/**/*.css', '/src/**/*.json'],
  { query: '?raw', import: 'default' }
) as Record<string, () => Promise<string>>;

const appTextFiles = import.meta.glob(
  [
    '/app/**/*.kt',
    '/app/**/*.kts',
    '/app/**/*.xml',
    '/app/**/*.json',
    '/app/**/*.pro',
    '/app/**/*.txt',
  ],
  { query: '?raw', import: 'default' }
) as Record<string, () => Promise<string>>;

const appBinaryFiles = import.meta.glob(
  [
    '/app/**/*.png',
    '/app/**/*.jpg',
    '/app/**/*.jpeg',
    '/app/**/*.webp',
    '/app/**/*.ttf',
    '/app/**/*.otf',
  ],
  { query: '?url', import: 'default' }
) as Record<string, () => Promise<string>>;

const PUBLIC_ASSET_PATHS = [
  'assets/aistudio/1796146455564_23969d6d.jpg',
  'assets/aistudio/Humdum_logo_23969d6d.png',
  'assets/aistudio/humdam_emblem.png',
  'fonts/NotoNaskhArabic-Bold.ttf',
  'fonts/NotoNaskhArabic-Regular.ttf',
];

function triggerBlobDownload(blob: Blob, filename: string): void {
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = filename;
  document.body.appendChild(anchor);
  anchor.click();
  document.body.removeChild(anchor);
  URL.revokeObjectURL(url);
}

export async function downloadAndroidProjectZip(): Promise<number> {
  const zip = new JSZip();
  let count = 0;

  if (buildApkYml) {
    zip.file('.github/workflows/build-apk.yml', buildApkYml);
    count += 1;
  }

  if (readmeRaw) {
    zip.file('README.md', readmeRaw);
    count += 1;
  }

  if (changelogRaw) {
    zip.file('CHANGELOG.md', changelogRaw);
    count += 1;
  }

  if (releaseNotesRaw) {
    zip.file('RELEASE_NOTES.md', releaseNotesRaw);
    count += 1;
  }

  if (thirdPartyLicenseRaw) {
    zip.file('THIRD_PARTY_FONT_LICENSE.txt', thirdPartyLicenseRaw);
    count += 1;
  }

  if (gitignoreRaw) {
    zip.file('.gitignore', gitignoreRaw);
    count += 1;
  }

  if (envExampleRaw) {
    zip.file('.env.example', envExampleRaw);
    count += 1;
  }

  if (gradlewRaw) {
    zip.file('gradlew', gradlewRaw, { unixPermissions: '755' });
    count += 1;
  }

  if (gradlewBatRaw) {
    zip.file('gradlew.bat', gradlewBatRaw);
    count += 1;
  }

  if (gradleWrapperPropsRaw) {
    zip.file('gradle/wrapper/gradle-wrapper.properties', gradleWrapperPropsRaw);
    count += 1;
  }

  for (const [rawPath, loader] of Object.entries(rootGradleFiles)) {
    const cleanPath = rawPath.replace(/^\/+/, '');
    const content = await loader();
    zip.file(cleanPath, content);
    count += 1;
  }

  for (const [rawPath, loader] of Object.entries(rootWebConfigFiles)) {
    const cleanPath = rawPath.replace(/^\/+/, '');
    const content = await loader();
    zip.file(cleanPath, content);
    count += 1;
  }

  for (const [rawPath, loader] of Object.entries(webSourceFiles)) {
    const cleanPath = rawPath.replace(/^\/+/, '');
    const content = await loader();
    zip.file(cleanPath, content);
    count += 1;
  }

  for (const publicRel of PUBLIC_ASSET_PATHS) {
    const res = await fetch(`/${publicRel}`);
    if (res.ok) {
      const buffer = await res.arrayBuffer();
      zip.file(`public/${publicRel}`, buffer);
      count += 1;
    }
  }

  for (const [rawPath, loader] of Object.entries(appTextFiles)) {
    const cleanPath = rawPath.replace(/^\/+/, '');
    const content = await loader();
    zip.file(cleanPath, content);
    count += 1;
  }

  for (const [rawPath, loader] of Object.entries(appBinaryFiles)) {
    const cleanPath = rawPath.replace(/^\/+/, '');
    const assetUrl = await loader();
    const res = await fetch(assetUrl);
    if (res.ok) {
      const buffer = await res.arrayBuffer();
      zip.file(cleanPath, buffer);
      count += 1;
    }
  }

  const blob = await zip.generateAsync({ type: 'blob' });
  triggerBlobDownload(blob, 'Humdam_Complete_Project.zip');
  return count;
}

export async function downloadOfflineAssetsZip(): Promise<void> {
  const zip = new JSZip();
  zip.file('motivational_quotes_100.json', quotes100Raw);
  zip.file('quotes_365.json', quotes365Raw);
  zip.file('exercises_by_disability.json', exercisesRaw);
  const blob = await zip.generateAsync({ type: 'blob' });
  triggerBlobDownload(blob, `Humdam_v${pkg.version}_Offline_Assets.zip`);
}

export function downloadSingleJsonAsset(
  type: 'quotes100' | 'quotes365' | 'exercises'
): void {
  if (type === 'quotes100') {
    triggerBlobDownload(
      new Blob([quotes100Raw], { type: 'application/json' }),
      'motivational_quotes_100.json'
    );
  } else if (type === 'quotes365') {
    triggerBlobDownload(
      new Blob([quotes365Raw], { type: 'application/json' }),
      'quotes_365.json'
    );
  } else {
    triggerBlobDownload(
      new Blob([exercisesRaw], { type: 'application/json' }),
      'exercises_by_disability.json'
    );
  }
}

export function downloadPortableOfflineHtml(): void {
  const html = `<!doctype html>
<html lang="en" dir="ltr">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>Humdam — ہمدم v${pkg.version} (Portable Offline Edition)</title>
<style>
  body { margin: 0; font-family: system-ui, -apple-system, sans-serif; background: linear-gradient(145deg, #F7F4F8, #EFEBF3, #EEF5F1); color: #302538; padding: 20px; }
  .wrap { max-width: 900px; margin: 0 auto; }
  .card { background: rgba(255,255,255,0.88); border: 1.25px solid rgba(73,48,82,0.14); border-radius: 24px; padding: 20px; margin-bottom: 16px; box-shadow: 0 12px 32px -12px rgba(48,37,56,0.14); }
  .tabs { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 16px; }
  button { border: 1px solid rgba(73,48,82,0.22); background: #fff; color: #302538; padding: 10px 14px; border-radius: 14px; cursor: pointer; font-weight: 600; }
  button.active { background: #493052; color: #fff; border-color: #493052; }
  .meta { font-size: 12px; color: #493052; font-weight: 700; margin-bottom: 6px; }
  .note { margin-top: 10px; padding-top: 10px; border-top: 1px solid rgba(73,48,82,0.12); font-size: 14px; color: #5C4F66; }
</style>
</head>
<body>
<div class="wrap">
  <div class="card">
    <h1 style="margin:0 0 6px 0;">Humdam — ہمدم v${pkg.version} (100% Offline Portable)</h1>
    <p style="margin:0;color:#5C4F66;font-size:14px;">Created by Muhammad Aliyaan Umar</p>
  </div>
  <div class="tabs">
    <button class="active" onclick="showTab('quotes', this)">100 Daily Quotes · پیغامات</button>
    <button onclick="showTab('exercises', this)">Adaptive Exercises · مشقیں</button>
  </div>
  <div id="content"></div>
</div>
<script>
const QUOTES = ${quotes100Raw};
const EXERCISES = ${exercisesRaw};
function showTab(mode, btn) {
  document.querySelectorAll('.tabs button').forEach(b => b.classList.remove('active'));
  if (btn) btn.classList.add('active');
  const root = document.getElementById('content');
  if (mode === 'quotes') {
    root.innerHTML = QUOTES.map(q =>
      '<div class="card">' +
      '<div class="meta">' + q.category_title_en + ' · ' + q.category_title_ur + ' · #' + q.id + '</div>' +
      '<div style="font-size:15px;font-weight:600;color:#302538;">' + q.quote_en + '</div>' +
      '<div dir="rtl" style="font-size:17px;font-weight:600;line-height:2;margin-top:8px;">' + q.quote_ur + '</div>' +
      '<div class="note"><strong>Humdam:</strong> ' + q.humdam_comment_en + '</div>' +
      '</div>'
    ).join('');
  } else {
    root.innerHTML = EXERCISES.map(ex =>
      '<div class="card">' +
      '<div class="meta">' + ex.disability_type + ' · ' + ex.time_of_day + ' · ' + ex.duration_seconds + 's</div>' +
      '<div style="font-size:17px;font-weight:700;">' + ex.title_en + ' · ' + ex.title_ur + '</div>' +
      '<ol style="line-height:1.8;">' + ex.steps_en.map(s => '<li>' + s + '</li>').join('') + '</ol>' +
      '<div class="note" dir="rtl">' + ex.safety_note_ur + '</div>' +
      '</div>'
    ).join('');
  }
}
showTab('quotes', document.querySelector('.tabs button'));
</script>
</body>
</html>`;
  triggerBlobDownload(
    new Blob([html], { type: 'text/html;charset=utf-8' }),
    `Humdam_v${pkg.version}_Portable_Offline.html`
  );
}
