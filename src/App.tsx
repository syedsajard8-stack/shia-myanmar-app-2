import { useEffect, useState } from 'react';
import { ArchitectureOverview } from './components/ArchitectureOverview';
import { AndroidSourceExplorer } from './components/AndroidSourceExplorer';
import { MobileCompanion } from './components/MobileCompanion';
import { AppLanguage, AppThemeMode, CompanionRoute } from './data/translations';

type WorkspaceTab = 'source' | 'architecture';

export default function App() {
  const [language, setLanguage] = useState<AppLanguage>(() => {
    const saved = localStorage.getItem('shia_myanmar_lang');
    return saved === 'my' || saved === 'ar' ? saved : 'en';
  });

  const [themeMode, setThemeMode] = useState<AppThemeMode>(() => {
    const saved = localStorage.getItem('shia_myanmar_theme');
    return saved === 'dark' ? 'dark' : 'light';
  });

  const [arabicFontSize, setArabicFontSize] = useState<number>(() => {
    const saved = Number(localStorage.getItem('shia_myanmar_arabic_sp'));
    return Number.isFinite(saved) && saved >= 18 && saved <= 36 ? saved : 24;
  });

  const [activeRoute, setActiveRoute] = useState<CompanionRoute>('home');
  const [workspaceTab, setWorkspaceTab] = useState<WorkspaceTab>('source');

  useEffect(() => {
    localStorage.setItem('shia_myanmar_lang', language);
  }, [language]);

  useEffect(() => {
    localStorage.setItem('shia_myanmar_theme', themeMode);
    if (themeMode === 'dark') {
      document.documentElement.classList.add('dark');
    } else {
      document.documentElement.classList.remove('dark');
    }
  }, [themeMode]);

  useEffect(() => {
    localStorage.setItem('shia_myanmar_arabic_sp', String(arabicFontSize));
  }, [arabicFontSize]);

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-950 text-slate-900 dark:text-slate-100 transition-colors">
      {/* Three-Zone Top Navigation Contract */}
      <header className="sticky top-0 z-30 bg-white/90 dark:bg-slate-950/90 backdrop-blur-md border-b border-slate-200 dark:border-slate-800">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between gap-8">
          <a
            href="#companion"
            className="font-display text-lg font-bold tracking-tight text-slate-900 dark:text-white whitespace-nowrap shrink-0"
          >
            SHIA MYANMAR
          </a>

          <nav className="hidden md:flex items-center gap-6 text-sm font-medium text-slate-600 dark:text-slate-300">
            <button
              type="button"
              onClick={() => setActiveRoute('home')}
              className="hover:text-emerald-600 dark:hover:text-emerald-400 transition-colors whitespace-nowrap shrink-0"
            >
              Home Dashboard
            </button>
            <button
              type="button"
              onClick={() => setActiveRoute('quran')}
              className="hover:text-emerald-600 dark:hover:text-emerald-400 transition-colors whitespace-nowrap shrink-0"
            >
              Holy Quran
            </button>
            <button
              type="button"
              onClick={() => setWorkspaceTab('source')}
              className={`hover:text-emerald-600 dark:hover:text-emerald-400 transition-colors whitespace-nowrap shrink-0 ${
                workspaceTab === 'source' ? 'text-emerald-600 dark:text-emerald-400 font-semibold' : ''
              }`}
            >
              Android Source
            </button>
            <button
              type="button"
              onClick={() => setWorkspaceTab('architecture')}
              className={`hover:text-emerald-600 dark:hover:text-emerald-400 transition-colors whitespace-nowrap shrink-0 ${
                workspaceTab === 'architecture' ? 'text-emerald-600 dark:text-emerald-400 font-semibold' : ''
              }`}
            >
              Architecture
            </button>
          </nav>

          <div className="shrink-0">
            <button
              type="button"
              onClick={() => setActiveRoute('settings')}
              className="min-h-[40px] px-4 py-2 text-xs font-semibold text-white bg-emerald-600 hover:bg-emerald-700 rounded-xl transition-colors whitespace-nowrap shrink-0"
            >
              App Settings
            </button>
          </div>
        </div>
      </header>

      {/* Main Responsive Workspace */}
      <main id="companion" className="max-w-7xl mx-auto px-4 sm:px-6 py-8">
        <div className="mb-8 flex flex-col lg:flex-row lg:items-end justify-between gap-4">
          <div className="max-w-2xl">
            <div className="text-xs font-medium text-slate-500 dark:text-slate-400">
              Native Android Foundation · Kotlin &amp; Jetpack Compose · Version 1.0
            </div>
            <h1 className="font-display text-2xl sm:text-3xl font-bold tracking-tight text-slate-900 dark:text-white mt-1.5 text-balance">
              Islamic Digital Companion for Shia Muslims in Myanmar
            </h1>
          </div>

          {/* Interactive Language & Screen Controls */}
          <div className="flex flex-wrap items-center gap-2">
            <div className="inline-flex items-center p-1 rounded-xl bg-slate-200/70 dark:bg-slate-900 border border-slate-200 dark:border-slate-800">
              {(
                [
                  { code: 'en' as AppLanguage, label: 'English' },
                  { code: 'my' as AppLanguage, label: 'မြန်မာ' },
                  { code: 'ar' as AppLanguage, label: 'العربية RTL' },
                ] as const
              ).map((lang) => (
                <button
                  key={lang.code}
                  type="button"
                  onClick={() => setLanguage(lang.code)}
                  className={`min-h-[36px] px-3 py-1.5 text-xs font-medium rounded-lg transition-colors whitespace-nowrap shrink-0 ${
                    language === lang.code
                      ? 'bg-white dark:bg-slate-800 text-slate-900 dark:text-white shadow-sm'
                      : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white'
                  }`}
                >
                  {lang.label}
                </button>
              ))}
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
          {/* Interactive Android Compose UI Preview */}
          <section aria-label="Interactive Android Companion Preview" className="lg:col-span-5">
            <MobileCompanion
              language={language}
              onChangeLanguage={setLanguage}
              themeMode={themeMode}
              onChangeTheme={setThemeMode}
              arabicFontSize={arabicFontSize}
              onChangeArabicFontSize={setArabicFontSize}
              activeRoute={activeRoute}
              onNavigate={setActiveRoute}
            />
          </section>

          {/* Android Source & Architecture Workspace */}
          <section aria-label="Android Project Explorer" className="lg:col-span-7 space-y-4">
            <div className="inline-flex items-center p-1 rounded-xl bg-slate-200/70 dark:bg-slate-900 border border-slate-200 dark:border-slate-800">
              <button
                type="button"
                onClick={() => setWorkspaceTab('source')}
                className={`min-h-[40px] px-4 py-1.5 text-xs font-semibold rounded-lg transition-colors whitespace-nowrap shrink-0 ${
                  workspaceTab === 'source'
                    ? 'bg-white dark:bg-slate-800 text-slate-900 dark:text-white shadow-sm'
                    : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white'
                }`}
              >
                Android Kotlin Files
              </button>
              <button
                type="button"
                onClick={() => setWorkspaceTab('architecture')}
                className={`min-h-[40px] px-4 py-1.5 text-xs font-semibold rounded-lg transition-colors whitespace-nowrap shrink-0 ${
                  workspaceTab === 'architecture'
                    ? 'bg-white dark:bg-slate-800 text-slate-900 dark:text-white shadow-sm'
                    : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white'
                }`}
              >
                Architecture &amp; Localization
              </button>
            </div>

            {workspaceTab === 'source' ? (
              <AndroidSourceExplorer />
            ) : (
              <ArchitectureOverview language={language} onSelectLanguage={setLanguage} />
            )}
          </section>
        </div>
      </main>
    </div>
  );
}
