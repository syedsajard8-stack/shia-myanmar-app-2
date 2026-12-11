export type AppLanguage = 'en' | 'my' | 'ar';
export type AppThemeMode = 'light' | 'dark';
export type CompanionRoute =
  | 'home'
  | 'calendar'
  | 'prayer_times'
  | 'qibla'
  | 'quran'
  | 'mafatih'
  | 'settings';

export interface LocalizedStrings {
  appName: string;
  appSubtitle: string;
  versionLabel: string;
  navHome: string;
  navCalendar: string;
  navQuran: string;
  navMafatih: string;
  navSettings: string;
  moduleCalendar: string;
  modulePrayer: string;
  moduleQibla: string;
  moduleQuran: string;
  moduleMafatih: string;
  demoBannerTitle: string;
  demoBannerBody: string;
  quickAccessTitle: string;
  nextPrayerLabel: string;
  locationSample: string;
  sampleGregorianDate: string;
  sampleHijriDate: string;
  prayerFajr: string;
  prayerSunrise: string;
  prayerDhuhr: string;
  prayerAsr: string;
  prayerMaghrib: string;
  prayerIsha: string;
  calendarDesc: string;
  prayerDesc: string;
  qiblaDesc: string;
  quranDesc: string;
  mafatihDesc: string;
  pendingPhase2Notice: string;
  settingsTitle: string;
  settingsLanguage: string;
  settingsLocation: string;
  settingsPrayerCalc: string;
  settingsHijriAdjust: string;
  settingsNotifications: string;
  settingsArabicFont: string;
  settingsTheme: string;
  settingsAbout: string;
  settingsPrivacy: string;
  themeLight: string;
  themeDark: string;
  backAction: string;
  hijriView: string;
  gregorianView: string;
  mafatihCategories: Array<{ id: string; title: string; subtitle: string }>;
}

export const TRANSLATIONS: Record<AppLanguage, LocalizedStrings> = {
  en: {
    appName: 'SHIA MYANMAR',
    appSubtitle: 'Islamic Digital Companion',
    versionLabel: 'Version 1.0 · Foundation',
    navHome: 'Home',
    navCalendar: 'Calendar',
    navQuran: 'Quran',
    navMafatih: 'Mafatih',
    navSettings: 'Settings',
    moduleCalendar: 'Islamic Calendar',
    modulePrayer: 'Prayer Times',
    moduleQibla: 'Qibla Compass',
    moduleQuran: 'Holy Quran',
    moduleMafatih: 'Mafatih al-Jinan',
    demoBannerTitle: 'Foundation Preview',
    demoBannerBody:
      'Sample layout only. Live Jafari calculations, compass sensors, and verified religious datasets are scheduled for Phase 2.',
    quickAccessTitle: 'Core Modules',
    nextPrayerLabel: 'Next Prayer (Sample)',
    locationSample: 'Yangon, Myanmar (Sample)',
    sampleGregorianDate: 'Sample Gregorian Date',
    sampleHijriDate: 'Sample Hijri Date (Pending Engine)',
    prayerFajr: 'Fajr',
    prayerSunrise: 'Sunrise',
    prayerDhuhr: 'Dhuhr',
    prayerAsr: 'Asr',
    prayerMaghrib: 'Maghrib',
    prayerIsha: 'Isha',
    calendarDesc:
      'Dual Gregorian and Hijri month view with Shia religious commemorations and Hijri date adjustment.',
    prayerDesc:
      'Jafari Shia prayer times with GPS and manual city fallback, local timezone handling, and Azan notifications.',
    qiblaDesc:
      'Device magnetometer compass with Kaaba bearing, calibration guide, and location permission checks.',
    quranDesc:
      '114 Surahs with verified Uthmani Arabic text, Burmese and English translations, search, and offline audio architecture.',
    mafatihDesc:
      "Structured Daily Duas, Ziyarat, Monthly A'mal, and special occasions from Mafatih al-Jinan.",
    pendingPhase2Notice:
      'Module foundation ready. Authentic calculation engines and verified datasets will be integrated in Phase 2.',
    settingsTitle: 'Settings',
    settingsLanguage: 'Interface Language',
    settingsLocation: 'Location Preferences',
    settingsPrayerCalc: 'Prayer Calculation (Jafari)',
    settingsHijriAdjust: 'Hijri Date Adjustment',
    settingsNotifications: 'Prayer Notifications',
    settingsArabicFont: 'Arabic Font Size',
    settingsTheme: 'Theme Preference',
    settingsAbout: 'About Application',
    settingsPrivacy: 'Privacy Information',
    themeLight: 'Light',
    themeDark: 'Dark',
    backAction: 'Back',
    hijriView: 'Hijri View',
    gregorianView: 'Gregorian View',
    mafatihCategories: [
      { id: 'daily', title: 'Daily Duas', subtitle: 'Supplications for each day of the week and after prayers' },
      { id: 'ziyarat', title: 'Ziyarat', subtitle: 'Authenticated salutations to the Prophet and Ahl al-Bayt' },
      { id: 'monthly', title: "Monthly A'mal", subtitle: 'Recommended devotions by Hijri lunar month' },
      { id: 'occasions', title: 'Special Islamic Occasions', subtitle: 'Laylat al-Qadr, Ashura, Eid al-Ghadir, and Shaban' },
      { id: 'recommended', title: 'Recommended Supplications', subtitle: 'Dua Kumayl, Dua Tawassul, Ziyarat Ashura, Dua al-Ahd' },
    ],
  },
  my: {
    appName: 'SHIA MYANMAR',
    appSubtitle: 'အစ္စလာမ့် ဒစ်ဂျစ်တယ် အဖော်မွန်',
    versionLabel: 'ဗားရှင်း ၁.၀ · အခြေခံတည်ဆောက်မှု',
    navHome: 'ပင်မ',
    navCalendar: 'ပြက္ခဒိန်',
    navQuran: 'ကုရ်အာန်',
    navMafatih: 'မဖာတီဟ်',
    navSettings: 'ဆက်တင်',
    moduleCalendar: 'အစ္စလာမ့် ပြက္ခဒိန်',
    modulePrayer: 'ဝတ်ပြုချိန်များ',
    moduleQibla: 'ကိဗ်လာ အိမ်မြှောင်',
    moduleQuran: 'မြတ်ကုရ်အာန်',
    moduleMafatih: 'မဖာတီဟ် အလ်-ဂျီနာန်',
    demoBannerTitle: 'အခြေခံ မြင်ကွင်း (နမူနာ)',
    demoBannerBody:
      'ဤသည်မှာ စမ်းသပ်ပြသထားသော အချက်အလက်များသာ ဖြစ်ပါသည်။ အစစ်အမှန် ဂျအ်ဖရီ တွက်ချက်မှုနှင့် အာရုံခံစနစ်များကို ဒုတိယအဆင့်တွင် ထည့်သွင်းပါမည်။',
    quickAccessTitle: 'အဓိက ကဏ္ဍများ',
    nextPrayerLabel: 'နောက်လာမည့် ဝတ်ပြုချိန် (နမူနာ)',
    locationSample: 'ရန်ကုန်၊ မြန်မာ (နမူနာ)',
    sampleGregorianDate: 'နမူနာ ဂရီဂိုရီယန် ရက်စွဲ',
    sampleHijriDate: 'နမူနာ ဟီဂျရီ ရက်စွဲ (တွက်ချက်မှု မစတင်သေးပါ)',
    prayerFajr: 'ဖဂျရ်',
    prayerSunrise: 'နေထွက်',
    prayerDhuhr: 'ဇိုဟိုရ်',
    prayerAsr: 'အဆွရ်',
    prayerMaghrib: 'မဂ်ရိဗ်',
    prayerIsha: 'အိရှာ',
    calendarDesc:
      'ဂရီဂိုရီယန်နှင့် ဟီဂျရီ ပြက္ခဒိန် နှစ်မျိုးလုံး၊ အစ္စလာမ့် နေ့ထူးနေ့မြတ်များနှင့် ဟီဂျရီ ရက်ညှိနှိုင်းမှု။',
    prayerDesc:
      'GPS နှင့် မြို့ရွေးချယ်မှုပါဝင်သော ဂျအ်ဖရီ ရှီအာ ဝတ်ပြုချိန် တွက်ချက်မှုနှင့် အဇာန် အသိပေးချက်။',
    qiblaDesc:
      'စက်ပစ္စည်း အာရုံခံ ကိဗ်လာ အိမ်မြှောင်၊ ကအ်ဗာ ဦးတည်ချက်နှင့် ချိန်ညှိမှု လမ်းညွှန်။',
    quranDesc:
      'စူရာဟ် ၁၁၄ ပုဒ်လုံး၊ အာရဗီ မူရင်းကျမ်းစာ၊ မြန်မာနှင့် အင်္ဂလိပ် ဘာသာပြန်များနှင့် အော့ဖ်လိုင်း ဖတ်ရှုမှု။',
    mafatihDesc:
      'မဖာတီဟ် အလ်-ဂျီနာန် မှ နေ့စဉ် ဒိုအာများ၊ ဇီယာရသ်နှင့် လစဉ် အအ်မာလ်များ။',
    pendingPhase2Notice:
      'ဤကဏ္ဍ၏ အခြေခံတည်ဆောက်မှု ပြီးစီးပါပြီ။ အစစ်အမှန် တွက်ချက်မှုစနစ်နှင့် စိစစ်ပြီး ကျမ်းစာအချက်အလက်များကို နောက်အဆင့်တွင် ထည့်သွင်းပါမည်။',
    settingsTitle: 'ဆက်တင်များ',
    settingsLanguage: 'အသုံးပြုမည့် ဘာသာစကား',
    settingsLocation: 'တည်နေရာ ရွေးချယ်မှု',
    settingsPrayerCalc: 'ဝတ်ပြုချိန် တွက်ချက်နည်း (ဂျအ်ဖရီ)',
    settingsHijriAdjust: 'ဟီဂျရီ ရက်စွဲ ချိန်ညှိမှု',
    settingsNotifications: 'ဝတ်ပြုချိန် အသိပေးချက်များ',
    settingsArabicFont: 'အာရဗီ စာလုံးအရွယ်အစား',
    settingsTheme: 'အရောင်အသွေး ပုံစံ',
    settingsAbout: 'အက်ပ်အကြောင်း',
    settingsPrivacy: 'ကိုယ်ရေးအချက်အလက် မူဝါဒ',
    themeLight: 'အလင်း',
    themeDark: 'အမှောင်',
    backAction: 'နောက်သို့',
    hijriView: 'ဟီဂျရီ ပြက္ခဒိန်',
    gregorianView: 'ဂရီဂိုရီယန် ပြက္ခဒိန်',
    mafatihCategories: [
      { id: 'daily', title: 'နေ့စဉ် ဒိုအာများ', subtitle: 'ရက်သတ္တပတ်နေ့ရက်အလိုက်နှင့် ဝတ်ပြုအပြီး ဒိုအာများ' },
      { id: 'ziyarat', title: 'ဇီယာရသ်များ', subtitle: 'တမန်တော်မြတ်နှင့် အဟ်လေဘိုက်သ် များထံ နှုတ်ခွန်းဆက်သခြင်း' },
      { id: 'monthly', title: 'လစဉ် အအ်မာလ်များ', subtitle: 'ဟီဂျရီ လအလိုက် ကျင့်ကြံအားထုတ်ဖွယ်ရာများ' },
      { id: 'occasions', title: 'အထူးနေ့မြတ်များ', subtitle: 'လိုင်လာသွလ်ကဒ်ရ်၊ အာရှူရာ၊ အီဒ် အလ်-ဂဒီးရ်' },
      { id: 'recommended', title: 'အကြံပြု ဒိုအာများ', subtitle: 'ဒိုအာ ကုမိုင်းလ်၊ ဒိုအာ သဝတ်စုလ်၊ ဇီယာရသ် အာရှူရာ' },
    ],
  },
  ar: {
    appName: 'شيعة ميانمار',
    appSubtitle: 'الرفيق الرقمي الإسلامي',
    versionLabel: 'الإصدار ١.٠ · البنية الأساسية',
    navHome: 'الرئيسية',
    navCalendar: 'التقويم',
    navQuran: 'القرآن',
    navMafatih: 'المفاتيح',
    navSettings: 'الإعدادات',
    moduleCalendar: 'التقويم الإسلامي',
    modulePrayer: 'أوقات الصلاة',
    moduleQibla: 'بوصلة القبلة',
    moduleQuran: 'القرآن الكريم',
    moduleMafatih: 'مفاتيح الجنان',
    demoBannerTitle: 'معاينة البنية الأساسية',
    demoBannerBody:
      'بيانات تجريبية توضيحية فقط. سيتم دمج الحسابات الفلكية الجعفرية الحقيقية والمستشعرات والنصوص الموثقة في المرحلة الثانية.',
    quickAccessTitle: 'الأقسام الرئيسية',
    nextPrayerLabel: 'الصلاة القادمة (نموذج)',
    locationSample: 'يانغون، ميانمار (نموذج)',
    sampleGregorianDate: 'التاريخ الميلادي (نموذج)',
    sampleHijriDate: 'التاريخ الهجري (بانتظار المحرك)',
    prayerFajr: 'الفجر',
    prayerSunrise: 'الشروق',
    prayerDhuhr: 'الظهر',
    prayerAsr: 'العصر',
    prayerMaghrib: 'المغرب',
    prayerIsha: 'العشاء',
    calendarDesc:
      'عرض التقويمين الميلادي والهجري مع المناسبات الإسلامية وإمكانية تعديل التاريخ الهجري.',
    prayerDesc:
      'حساب أوقات الصلاة على المذهب الجعفري مع تحديد الموقع وتنبيهات الأذان.',
    qiblaDesc:
      'بوصلة القبلة عبر مستشعرات الجهاز مع اتجاه الكعبة وإرشادات المعايرة.',
    quranDesc:
      '١١٤ سورة بالنص القرآني العثماني والترجمة البورمية والإنجليزية والقراءة دون اتصال.',
    mafatihDesc:
      'الأدعية اليومية والزيارات وأعمال الشهور والمناسبات من مفاتيح الجنان.',
    pendingPhase2Notice:
      'تم إعداد واجهة القسم الأساسية. سيتم ربط محرك الحسابات الموثق وقواعد البيانات المعتمدة في المرحلة القادمة.',
    settingsTitle: 'الإعدادات',
    settingsLanguage: 'لغة الواجهة',
    settingsLocation: 'تفضيلات الموقع',
    settingsPrayerCalc: 'حساب أوقات الصلاة (جعفري)',
    settingsHijriAdjust: 'تعديل التاريخ الهجري',
    settingsNotifications: 'تنبيهات الصلاة',
    settingsArabicFont: 'حجم الخط العربي',
    settingsTheme: 'مظهر التطبيق',
    settingsAbout: 'حول التطبيق',
    settingsPrivacy: 'معلومات الخصوصية',
    themeLight: 'فاتح',
    themeDark: 'داكن',
    backAction: 'رجوع',
    hijriView: 'التقويم الهجري',
    gregorianView: 'التقويم الميلادي',
    mafatihCategories: [
      { id: 'daily', title: 'الأدعية اليومية', subtitle: 'أدعية أيام الأسبوع وتعقيبات الصلوات' },
      { id: 'ziyarat', title: 'الزيارات', subtitle: 'زيارات النبي وأهل البيت عليهم السلام' },
      { id: 'monthly', title: 'أعمال الشهور', subtitle: 'الأعمال المستحبة حسب الشهور الهجرية' },
      { id: 'occasions', title: 'المناسبات الإسلامية', subtitle: 'ليالي القدر وعاشوراء وعيد الغدير وشعبان' },
      { id: 'recommended', title: 'الأدعية المأثورة', subtitle: 'دعاء كميل ودعاء التوسل وزيارة عاشوراء' },
    ],
  },
};
