import React from 'react';
import { AppLanguage } from '../data/translations';

interface ArchitectureOverviewProps {
  language: AppLanguage;
  onSelectLanguage: (lang: AppLanguage) => void;
}

export const ArchitectureOverview: React.FC<ArchitectureOverviewProps> = ({
  language,
  onSelectLanguage,
}) => {
  const layers = [
    {
      title: '01. Presentation & Navigation',
      summary:
        'Jetpack Compose Material 3 screens backed by ViewModel StateFlows, collectAsStateWithLifecycle, and Navigation Compose bottom bar routes.',
      items: 'Home · Calendar · Prayer Times · Qibla · Quran · Mafatih · Settings',
    },
    {
      title: '02. Design System & Trilingual Localization',
      summary:
        'Clean white canvas, dark slate prayer/date surfaces, emerald primary accent, and orange/gold highlights. Full English, Burmese Unicode, and Arabic RTL mirroring via AppCompatDelegate and LocalLayoutDirection.',
      items: 'values/strings.xml · values-my/strings.xml · values-ar/strings.xml',
    },
    {
      title: '03. Offline-First Storage (Room & DataStore)',
      summary:
        'Room Database entities and DAOs for bookmarks and reading progress paired with Preferences DataStore for theme, Arabic font size, language, Hijri offset, and notification preferences.',
      items: 'ShiaMyanmarDatabase · BookmarkDao · ReadingProgressDao · UserPreferencesRepository',
    },
  ];

  const verificationMatrix = [
    {
      script: 'English (LTR)',
      code: 'en',
      sample: 'SHIA MYANMAR — Islamic Digital Companion',
      notes: 'Default system locale, left-to-right layout direction',
    },
    {
      script: 'Burmese Unicode (LTR)',
      code: 'my',
      sample: 'အစ္စလာမ့် ဒစ်ဂျစ်တယ် အဖော်မွန်',
      notes: 'Strict Pyidaungsu / Noto Sans Myanmar Unicode rendering',
    },
    {
      script: 'Arabic (RTL)',
      code: 'ar',
      sample: 'شيعة ميانمار — الرفيق الرقمي الإسلامي',
      notes: 'Automatic RTL navigation mirroring and Amiri/Arabic script legibility',
    },
  ] as const;

  return (
    <div className="space-y-6">
      {/* Architecture Layers */}
      <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-6 space-y-5">
        <div>
          <h3 className="text-lg font-semibold text-slate-900 dark:text-slate-100">
            Phase 1 Android Architecture Foundation
          </h3>
          <p className="text-sm text-slate-600 dark:text-slate-400 mt-1 leading-relaxed">
            Modular MVVM architecture with clean separation between UI state, preferences, local persistence, and upcoming Phase 2 astronomical and religious engines.
          </p>
        </div>

        <div className="divide-y divide-slate-200 dark:divide-slate-800">
          {layers.map((layer) => (
            <div key={layer.title} className="py-4 first:pt-0 last:pb-0">
              <div className="text-sm font-semibold text-slate-900 dark:text-slate-100">
                {layer.title}
              </div>
              <p className="text-sm text-slate-600 dark:text-slate-400 mt-1 leading-relaxed">
                {layer.summary}
              </p>
              <div className="text-xs text-emerald-700 dark:text-emerald-400 font-mono-tabular mt-2">
                {layer.items}
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Interactive Localization Verification */}
      <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-6 space-y-4">
        <div>
          <h3 className="text-lg font-semibold text-slate-900 dark:text-slate-100">
            Trilingual &amp; RTL Script Verification
          </h3>
          <p className="text-sm text-slate-600 dark:text-slate-400 mt-1">
            Select any locale below to inspect live layout mirroring and script rendering in the companion preview.
          </p>
        </div>

        <div className="space-y-3">
          {verificationMatrix.map((row) => {
            const active = language === row.code;
            return (
              <button
                key={row.code}
                type="button"
                onClick={() => onSelectLanguage(row.code)}
                className={`w-full text-left rounded-xl border p-4 transition-colors ${
                  active
                    ? 'border-emerald-600 bg-emerald-50/50 dark:bg-emerald-950/30'
                    : 'border-slate-200 dark:border-slate-800 hover:border-slate-300 dark:hover:border-slate-700'
                }`}
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="text-sm font-semibold text-slate-900 dark:text-slate-100">
                    {row.script}
                  </span>
                  <span className="text-xs font-mono-tabular text-slate-500 dark:text-slate-400">
                    values{row.code === 'en' ? '' : `-${row.code}`}/strings.xml
                  </span>
                </div>
                <div
                  dir={row.code === 'ar' ? 'rtl' : 'ltr'}
                  className={`mt-2 text-base font-medium text-slate-800 dark:text-slate-200 ${
                    row.code === 'my' ? 'font-myanmar' : row.code === 'ar' ? 'font-arabic' : ''
                  }`}
                >
                  {row.sample}
                </div>
                <div className="text-xs text-slate-500 dark:text-slate-400 mt-1">{row.notes}</div>
              </button>
            );
          })}
        </div>
      </div>

      {/* Environment & Next Phase Notice */}
      <div className="rounded-2xl bg-slate-900 border border-slate-800 p-6 text-white space-y-3">
        <div className="text-sm font-semibold text-amber-400">
          Build Verification &amp; Phase 2 Roadmap
        </div>
        <p className="text-sm text-slate-300 leading-relaxed">
          All native Kotlin, Jetpack Compose, Room, DataStore, and Gradle files are generated under the{' '}
          <span className="font-mono-tabular text-amber-300">android/</span> directory. Because this web preview container does not include the Android SDK or emulator runtime, compilation of the Android APK should be run locally in Android Studio or via{' '}
          <span className="font-mono-tabular text-emerald-300">./gradlew assembleDebug</span>.
        </p>
        <p className="text-xs text-slate-400 leading-relaxed">
          Phase 2 will integrate authentic Jafari astronomical prayer calculation, magnetometer Qibla bearing, Umm al-Qura/Hijri tabular conversion with Shia commemorations, and verified offline Quran &amp; Mafatih al-Jinan Room datasets.
        </p>
      </div>
    </div>
  );
};
