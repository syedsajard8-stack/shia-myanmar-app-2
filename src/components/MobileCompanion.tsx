import React, { useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  BookOpen,
  Bookmark,
  Calendar,
  Clock,
  Compass,
  Home,
  Info,
  Library,
  MapPin,
  Moon,
  Search,
  Settings,
  ShieldCheck,
  Bell,
} from 'lucide-react';
import {
  AppLanguage,
  AppThemeMode,
  CompanionRoute,
  TRANSLATIONS,
} from '../data/translations';

interface MobileCompanionProps {
  language: AppLanguage;
  onChangeLanguage: (lang: AppLanguage) => void;
  themeMode: AppThemeMode;
  onChangeTheme: (mode: AppThemeMode) => void;
  arabicFontSize: number;
  onChangeArabicFontSize: (size: number) => void;
  activeRoute: CompanionRoute;
  onNavigate: (route: CompanionRoute) => void;
}

export const MobileCompanion: React.FC<MobileCompanionProps> = ({
  language,
  onChangeLanguage,
  themeMode,
  onChangeTheme,
  arabicFontSize,
  onChangeArabicFontSize,
  activeRoute,
  onNavigate,
}) => {
  const t = TRANSLATIONS[language];
  const isRtl = language === 'ar';
  const isDark = themeMode === 'dark';

  const [calendarMode, setCalendarMode] = useState<'hijri' | 'gregorian'>('hijri');
  const [hijriAdjust, setHijriAdjust] = useState<number>(0);
  const [notificationsEnabled, setNotificationsEnabled] = useState<boolean>(true);

  const BackIcon = isRtl ? ArrowRight : ArrowLeft;
  const textFontClass = language === 'my' ? 'font-myanmar' : language === 'ar' ? 'font-arabic' : '';

  const bottomNavItems: Array<{
    route: CompanionRoute;
    label: string;
    Icon: React.ComponentType<{ className?: string }>;
  }> = [
    { route: 'home', label: t.navHome, Icon: Home },
    { route: 'calendar', label: t.navCalendar, Icon: Calendar },
    { route: 'quran', label: t.navQuran, Icon: BookOpen },
    { route: 'mafatih', label: t.navMafatih, Icon: Library },
    { route: 'settings', label: t.navSettings, Icon: Settings },
  ];

  const prayerItems = [
    { id: 'fajr', label: t.prayerFajr, time: '--:--', next: false },
    { id: 'sunrise', label: t.prayerSunrise, time: '--:--', next: false },
    { id: 'dhuhr', label: t.prayerDhuhr, time: '--:--', next: false },
    { id: 'asr', label: t.prayerAsr, time: '--:--', next: false },
    { id: 'maghrib', label: t.prayerMaghrib, time: '--:--', next: true },
    { id: 'isha', label: t.prayerIsha, time: '--:--', next: false },
  ];

  const surfaceBg = isDark ? 'bg-slate-950 text-slate-100' : 'bg-white text-slate-900';
  const cardBg = isDark
    ? 'bg-slate-900 border-slate-800 text-slate-100'
    : 'bg-slate-50 border-slate-200 text-slate-900';
  const mutedText = isDark ? 'text-slate-400' : 'text-slate-600';

  const showTopBack = activeRoute !== 'home' && activeRoute !== 'settings';

  const getRouteTitle = (): string => {
    switch (activeRoute) {
      case 'calendar':
        return t.moduleCalendar;
      case 'prayer_times':
        return t.modulePrayer;
      case 'qibla':
        return t.moduleQibla;
      case 'quran':
        return t.moduleQuran;
      case 'mafatih':
        return t.moduleMafatih;
      case 'settings':
        return t.settingsTitle;
      default:
        return t.appName;
    }
  };

  return (
    <div
      dir={isRtl ? 'rtl' : 'ltr'}
      className={`w-full max-w-[410px] mx-auto rounded-[28px] border shadow-sm overflow-hidden flex flex-col ${
        isDark ? 'border-slate-800 bg-slate-950' : 'border-slate-200 bg-white'
      } ${textFontClass}`}
    >
      {/* Mobile Top Bar */}
      {activeRoute !== 'home' && (
        <div
          className={`h-14 px-3 flex items-center justify-between border-b shrink-0 ${
            isDark ? 'border-slate-800 bg-slate-950' : 'border-slate-200 bg-white'
          }`}
        >
          <div className="w-11 flex items-center justify-start">
            {showTopBack && (
              <button
                type="button"
                onClick={() => onNavigate('home')}
                aria-label={t.backAction}
                className={`min-h-[44px] min-w-[44px] flex items-center justify-center rounded-xl transition-colors ${
                  isDark ? 'hover:bg-slate-800 text-slate-200' : 'hover:bg-slate-100 text-slate-700'
                }`}
              >
                <BackIcon className="w-5 h-5" />
              </button>
            )}
          </div>
          <h2 className="text-base font-semibold truncate px-2">{getRouteTitle()}</h2>
          <div className="w-11" />
        </div>
      )}

      {/* Scrollable Screen Content */}
      <div className={`flex-1 min-h-[540px] max-h-[600px] overflow-y-auto p-4 space-y-4 ${surfaceBg}`}>
        {activeRoute === 'home' && (
          <>
            {/* Brand Header */}
            <div className="flex items-center gap-3">
              <div className="w-11 h-11 rounded-full bg-emerald-600 text-white flex items-center justify-center shrink-0">
                <Moon className="w-5 h-5" />
              </div>
              <div className="min-w-0">
                <div className="font-display font-bold text-lg tracking-tight leading-tight truncate">
                  {t.appName}
                </div>
                <div className={`text-xs truncate ${mutedText}`}>{t.appSubtitle}</div>
              </div>
            </div>

            {/* Foundation Notice */}
            <div className="rounded-2xl bg-amber-50 border border-amber-200/80 p-3.5 text-slate-900">
              <div className="flex items-start gap-2.5">
                <Info className="w-4 h-4 text-orange-600 shrink-0 mt-0.5" />
                <div>
                  <div className="text-xs font-semibold text-slate-900">{t.demoBannerTitle}</div>
                  <p className="text-xs text-slate-700 mt-0.5 leading-relaxed">{t.demoBannerBody}</p>
                </div>
              </div>
            </div>

            {/* Dark Slate Date & Prayer Panel */}
            <div className="rounded-[22px] bg-slate-900 border border-slate-800 p-4 text-white space-y-4">
              <div className="flex items-start justify-between gap-2">
                <div className="min-w-0">
                  <div className="text-sm font-semibold text-amber-400 leading-snug">
                    {t.sampleHijriDate}
                  </div>
                  <div className="text-xs text-slate-300 mt-1">{t.sampleGregorianDate}</div>
                </div>
                <div className="flex items-center gap-1 text-xs text-slate-300 shrink-0">
                  <MapPin className="w-3.5 h-3.5 text-emerald-400" />
                  <span className="truncate max-w-[130px]">{t.locationSample}</span>
                </div>
              </div>

              <div className="border-t border-slate-800 pt-3 flex items-center justify-between gap-2">
                <div>
                  <div className="text-[11px] text-slate-400">{t.nextPrayerLabel}</div>
                  <div className="text-xl font-bold text-white mt-0.5">{t.prayerMaghrib}</div>
                </div>
                <div className={isRtl ? 'text-left' : 'text-right'}>
                  <div className="text-lg font-bold text-orange-400 font-mono-tabular">--:--</div>
                  <div className="text-xs text-amber-400 font-mono-tabular">--:--:--</div>
                </div>
              </div>

              <div className="rounded-xl bg-slate-800/80 px-2.5 py-2.5 grid grid-cols-6 gap-1 text-center">
                {prayerItems.map((item) => (
                  <div key={item.id} className="min-w-0">
                    <div
                      className={`text-[10px] truncate ${
                        item.next ? 'text-amber-400 font-semibold' : 'text-slate-400'
                      }`}
                    >
                      {item.label}
                    </div>
                    <div
                      className={`text-[11px] font-mono-tabular mt-0.5 ${
                        item.next ? 'text-white font-semibold' : 'text-slate-200'
                      }`}
                    >
                      {item.time}
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* Quick Access Modules */}
            <div>
              <h3 className="text-sm font-semibold mb-2.5">{t.quickAccessTitle}</h3>
              <div className="grid grid-cols-3 gap-2.5">
                {[
                  { route: 'calendar' as CompanionRoute, label: t.moduleCalendar, Icon: Calendar },
                  { route: 'prayer_times' as CompanionRoute, label: t.modulePrayer, Icon: Clock },
                  { route: 'qibla' as CompanionRoute, label: t.moduleQibla, Icon: Compass },
                  { route: 'quran' as CompanionRoute, label: t.moduleQuran, Icon: BookOpen },
                  { route: 'mafatih' as CompanionRoute, label: t.moduleMafatih, Icon: Library },
                ].map(({ route, label, Icon }) => (
                  <button
                    key={route}
                    type="button"
                    onClick={() => onNavigate(route)}
                    className={`min-h-[96px] rounded-2xl border p-3 flex flex-col items-center justify-center gap-2 transition-colors ${cardBg} hover:border-emerald-500/60`}
                  >
                    <div className="w-10 h-10 rounded-full bg-emerald-50 text-emerald-700 flex items-center justify-center">
                      <Icon className="w-5 h-5" />
                    </div>
                    <span className="text-xs font-medium text-center leading-tight line-clamp-2">
                      {label}
                    </span>
                  </button>
                ))}
              </div>
            </div>
          </>
        )}

        {activeRoute === 'calendar' && (
          <>
            <div className="rounded-[20px] bg-slate-900 border border-slate-800 p-4 text-white">
              <div className="text-sm font-semibold text-amber-400">{t.moduleCalendar}</div>
              <p className="text-xs text-slate-300 mt-1.5 leading-relaxed">{t.calendarDesc}</p>
            </div>

            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={() => setCalendarMode('hijri')}
                className={`min-h-[44px] rounded-xl text-xs font-semibold transition-colors ${
                  calendarMode === 'hijri'
                    ? 'bg-emerald-600 text-white'
                    : isDark
                    ? 'bg-slate-900 border border-slate-800 text-slate-300'
                    : 'bg-slate-100 text-slate-700'
                }`}
              >
                {t.hijriView}
              </button>
              <button
                type="button"
                onClick={() => setCalendarMode('gregorian')}
                className={`min-h-[44px] rounded-xl text-xs font-semibold transition-colors ${
                  calendarMode === 'gregorian'
                    ? 'bg-emerald-600 text-white'
                    : isDark
                    ? 'bg-slate-900 border border-slate-800 text-slate-300'
                    : 'bg-slate-100 text-slate-700'
                }`}
              >
                {t.gregorianView}
              </button>
            </div>

            <div className={`rounded-2xl border p-4 space-y-2 ${cardBg}`}>
              <div className="text-sm font-semibold">
                {calendarMode === 'hijri' ? t.hijriView : t.gregorianView}
              </div>
              <p className={`text-xs leading-relaxed ${mutedText}`}>
                {t.settingsHijriAdjust}: <span className="font-mono-tabular">{hijriAdjust}d</span>
              </p>
              <div className="grid grid-cols-7 gap-1 pt-2 text-center text-[11px] font-mono-tabular">
                {['S', 'M', 'T', 'W', 'T', 'F', 'S'].map((d, idx) => (
                  <div key={idx} className={`py-1 font-semibold ${mutedText}`}>
                    {d}
                  </div>
                ))}
                {Array.from({ length: 28 }, (_, i) => i + 1).map((day) => (
                  <div
                    key={day}
                    className={`py-1.5 rounded-lg ${
                      day === 10
                        ? 'bg-emerald-600 text-white font-semibold'
                        : isDark
                        ? 'text-slate-300'
                        : 'text-slate-700'
                    }`}
                  >
                    {day}
                  </div>
                ))}
              </div>
            </div>

            <div className="rounded-2xl bg-amber-50 border border-amber-200/80 p-3.5 text-slate-900 text-xs leading-relaxed">
              {t.pendingPhase2Notice}
            </div>
          </>
        )}

        {activeRoute === 'prayer_times' && (
          <>
            <div className="rounded-[20px] bg-slate-900 border border-slate-800 p-4 text-white">
              <div className="text-sm font-semibold text-amber-400">{t.locationSample}</div>
              <div className="text-xs text-slate-300 mt-1">Jafari (Leva Institute, Qum)</div>
              <p className="text-xs text-slate-400 mt-1.5 leading-relaxed">{t.prayerDesc}</p>
            </div>

            <div className="space-y-2">
              {prayerItems.map((item) => (
                <div
                  key={item.id}
                  className={`rounded-2xl border px-4 py-3 flex items-center justify-between ${cardBg}`}
                >
                  <span className="text-sm font-medium">{item.label}</span>
                  <span className={`text-sm font-mono-tabular ${mutedText}`}>{item.time}</span>
                </div>
              ))}
            </div>

            <div className="rounded-2xl bg-amber-50 border border-amber-200/80 p-3.5 text-slate-900 text-xs leading-relaxed">
              {t.pendingPhase2Notice}
            </div>
          </>
        )}

        {activeRoute === 'qibla' && (
          <>
            <div className="rounded-[20px] bg-slate-900 border border-slate-800 p-5 text-white flex flex-col items-center text-center">
              <div className="w-36 h-36 rounded-full bg-slate-800/80 border-2 border-slate-700 flex items-center justify-center">
                <Compass className="w-14 h-14 text-emerald-400" />
              </div>
              <div className="text-2xl font-bold text-amber-400 font-mono-tabular mt-4">--°</div>
              <p className="text-xs text-slate-300 mt-2 leading-relaxed">{t.qiblaDesc}</p>
            </div>

            <div className="rounded-2xl bg-amber-50 border border-amber-200/80 p-3.5 text-slate-900 text-xs leading-relaxed">
              {t.pendingPhase2Notice}
            </div>
          </>
        )}

        {activeRoute === 'quran' && (
          <>
            <div className="rounded-[20px] bg-slate-900 border border-slate-800 p-4 text-white">
              <div className="text-sm font-semibold text-amber-400">{t.moduleQuran}</div>
              <p className="text-xs text-slate-300 mt-1.5 leading-relaxed">{t.quranDesc}</p>
            </div>

            <div className={`rounded-2xl border p-4 space-y-2 ${cardBg}`}>
              <div
                dir="rtl"
                style={{ fontSize: `${arabicFontSize}px`, lineHeight: 1.7 }}
                className="font-arabic text-right"
              >
                بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ
              </div>
              <div className={`text-xs ${mutedText}`}>
                {t.settingsArabicFont}: <span className="font-mono-tabular">{arabicFontSize}sp</span>
              </div>
            </div>

            <div className="space-y-2">
              <div className={`rounded-2xl border p-3.5 flex items-center gap-3 ${cardBg}`}>
                <BookOpen className="w-5 h-5 text-emerald-600 shrink-0" />
                <div>
                  <div className="text-sm font-medium">114 Surahs &amp; Ayah Index</div>
                  <div className={`text-xs ${mutedText}`}>Room Database offline index architecture</div>
                </div>
              </div>
              <div className={`rounded-2xl border p-3.5 flex items-center gap-3 ${cardBg}`}>
                <Search className="w-5 h-5 text-emerald-600 shrink-0" />
                <div>
                  <div className="text-sm font-medium">Search &amp; Reading Progress</div>
                  <div className={`text-xs ${mutedText}`}>Offline search and last-read state</div>
                </div>
              </div>
              <div className={`rounded-2xl border p-3.5 flex items-center gap-3 ${cardBg}`}>
                <Bookmark className="w-5 h-5 text-emerald-600 shrink-0" />
                <div>
                  <div className="text-sm font-medium">Bookmarks</div>
                  <div className={`text-xs ${mutedText}`}>Persisted locally via Room BookmarkDao</div>
                </div>
              </div>
            </div>

            <div className="rounded-2xl bg-amber-50 border border-amber-200/80 p-3.5 text-slate-900 text-xs leading-relaxed">
              {t.pendingPhase2Notice}
            </div>
          </>
        )}

        {activeRoute === 'mafatih' && (
          <>
            <div className="rounded-[20px] bg-slate-900 border border-slate-800 p-4 text-white">
              <div className="text-sm font-semibold text-amber-400">{t.moduleMafatih}</div>
              <p className="text-xs text-slate-300 mt-1.5 leading-relaxed">{t.mafatihDesc}</p>
            </div>

            <div className="space-y-2">
              {t.mafatihCategories.map((cat) => (
                <div key={cat.id} className={`rounded-2xl border p-3.5 flex items-start gap-3 ${cardBg}`}>
                  <Library className="w-5 h-5 text-emerald-600 shrink-0 mt-0.5" />
                  <div>
                    <div className="text-sm font-medium">{cat.title}</div>
                    <div className={`text-xs mt-0.5 ${mutedText}`}>{cat.subtitle}</div>
                  </div>
                </div>
              ))}
            </div>

            <div className="rounded-2xl bg-amber-50 border border-amber-200/80 p-3.5 text-slate-900 text-xs leading-relaxed">
              {t.pendingPhase2Notice}
            </div>
          </>
        )}

        {activeRoute === 'settings' && (
          <div className="space-y-4">
            {/* Interface Language */}
            <div>
              <div className="text-xs font-semibold mb-2">{t.settingsLanguage}</div>
              <div className={`rounded-2xl border divide-y ${cardBg} ${isDark ? 'divide-slate-800' : 'divide-slate-200'}`}>
                {(
                  [
                    { code: 'my' as AppLanguage, label: 'မြန်မာ (Burmese Unicode)' },
                    { code: 'en' as AppLanguage, label: 'English' },
                    { code: 'ar' as AppLanguage, label: 'العربية (Arabic RTL)' },
                  ] as const
                ).map((item) => (
                  <button
                    key={item.code}
                    type="button"
                    onClick={() => onChangeLanguage(item.code)}
                    className="w-full min-h-[44px] px-4 py-2.5 flex items-center justify-between text-sm text-start"
                  >
                    <span>{item.label}</span>
                    <span
                      className={`w-4 h-4 rounded-full border-2 flex items-center justify-center ${
                        language === item.code ? 'border-emerald-600' : 'border-slate-400'
                      }`}
                    >
                      {language === item.code && (
                        <span className="w-2 h-2 rounded-full bg-emerald-600" />
                      )}
                    </span>
                  </button>
                ))}
              </div>
            </div>

            {/* Theme Preference */}
            <div>
              <div className="text-xs font-semibold mb-2">{t.settingsTheme}</div>
              <div className="grid grid-cols-2 gap-2">
                {(
                  [
                    { mode: 'light' as AppThemeMode, label: t.themeLight },
                    { mode: 'dark' as AppThemeMode, label: t.themeDark },
                  ] as const
                ).map((opt) => (
                  <button
                    key={opt.mode}
                    type="button"
                    onClick={() => onChangeTheme(opt.mode)}
                    className={`min-h-[44px] rounded-xl text-xs font-semibold border transition-colors ${
                      themeMode === opt.mode
                        ? 'bg-emerald-600 border-emerald-600 text-white'
                        : cardBg
                    }`}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>

            {/* Arabic Font Size */}
            <div className={`rounded-2xl border p-4 space-y-2 ${cardBg}`}>
              <div className="flex items-center justify-between text-sm font-medium">
                <span>{t.settingsArabicFont}</span>
                <span className="font-mono-tabular text-xs">{arabicFontSize}sp</span>
              </div>
              <input
                type="range"
                min={18}
                max={36}
                step={1}
                value={arabicFontSize}
                onChange={(e) => onChangeArabicFontSize(Number(e.target.value))}
                className="w-full accent-emerald-600"
              />
            </div>

            {/* Hijri Adjustment */}
            <div className={`rounded-2xl border p-4 flex items-center justify-between ${cardBg}`}>
              <span className="text-sm font-medium">{t.settingsHijriAdjust}</span>
              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => setHijriAdjust((v) => Math.max(-2, v - 1))}
                  className="min-h-[36px] min-w-[36px] rounded-lg border border-slate-300 dark:border-slate-700 text-sm font-semibold"
                >
                  -
                </button>
                <span className="font-mono-tabular text-sm w-8 text-center">{hijriAdjust}d</span>
                <button
                  type="button"
                  onClick={() => setHijriAdjust((v) => Math.min(2, v + 1))}
                  className="min-h-[36px] min-w-[36px] rounded-lg border border-slate-300 dark:border-slate-700 text-sm font-semibold"
                >
                  +
                </button>
              </div>
            </div>

            {/* Notifications */}
            <div className={`rounded-2xl border p-4 flex items-center justify-between ${cardBg}`}>
              <div className="flex items-center gap-2.5">
                <Bell className="w-4 h-4 text-emerald-600" />
                <span className="text-sm font-medium">{t.settingsNotifications}</span>
              </div>
              <button
                type="button"
                role="switch"
                aria-checked={notificationsEnabled}
                onClick={() => setNotificationsEnabled((v) => !v)}
                className={`w-11 h-6 rounded-full transition-colors p-0.5 ${
                  notificationsEnabled ? 'bg-emerald-600' : 'bg-slate-400'
                }`}
              >
                <span
                  className={`block w-5 h-5 rounded-full bg-white transition-transform ${
                    notificationsEnabled
                      ? isRtl
                        ? '-translate-x-5'
                        : 'translate-x-5'
                      : 'translate-x-0'
                  }`}
                />
              </button>
            </div>

            {/* Location, Prayer Calc, About, Privacy */}
            <div className="space-y-2">
              <div className={`rounded-2xl border p-3.5 flex items-center gap-3 ${cardBg}`}>
                <MapPin className="w-4 h-4 text-emerald-600 shrink-0" />
                <div>
                  <div className="text-sm font-medium">{t.settingsLocation}</div>
                  <div className={`text-xs ${mutedText}`}>{t.locationSample}</div>
                </div>
              </div>
              <div className={`rounded-2xl border p-3.5 flex items-center gap-3 ${cardBg}`}>
                <Clock className="w-4 h-4 text-emerald-600 shrink-0" />
                <div>
                  <div className="text-sm font-medium">{t.settingsPrayerCalc}</div>
                  <div className={`text-xs ${mutedText}`}>Leva Institute, Qum · Phase 2</div>
                </div>
              </div>
              <div className={`rounded-2xl border p-3.5 flex items-center gap-3 ${cardBg}`}>
                <Info className="w-4 h-4 text-emerald-600 shrink-0" />
                <div>
                  <div className="text-sm font-medium">{t.settingsAbout}</div>
                  <div className={`text-xs ${mutedText}`}>{t.versionLabel}</div>
                </div>
              </div>
              <div className={`rounded-2xl border p-3.5 flex items-center gap-3 ${cardBg}`}>
                <ShieldCheck className="w-4 h-4 text-emerald-600 shrink-0" />
                <div>
                  <div className="text-sm font-medium">{t.settingsPrivacy}</div>
                  <div className={`text-xs ${mutedText}`}>Offline-first · No tracking or analytics</div>
                </div>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Bottom Navigation Bar */}
      <nav
        aria-label="Mobile companion bottom navigation"
        className={`grid grid-cols-5 border-t shrink-0 ${
          isDark ? 'border-slate-800 bg-slate-900' : 'border-slate-200 bg-white'
        }`}
      >
        {bottomNavItems.map(({ route, label, Icon }) => {
          const active = activeRoute === route;
          return (
            <button
              key={route}
              type="button"
              onClick={() => onNavigate(route)}
              className={`min-h-[56px] py-1.5 px-1 flex flex-col items-center justify-center gap-1 transition-colors ${
                active
                  ? 'text-emerald-600 font-semibold'
                  : isDark
                  ? 'text-slate-400 hover:text-slate-200'
                  : 'text-slate-500 hover:text-slate-900'
              }`}
            >
              <Icon className="w-5 h-5" />
              <span className="text-[10px] leading-none truncate max-w-full">{label}</span>
            </button>
          );
        })}
      </nav>
    </div>
  );
};
