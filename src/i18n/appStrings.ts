import { AppLanguage } from '../types/keyboard';

export interface AppStrings {
  splashSubtitle: string;
  welcomeTitle: string;
  welcomeSubtitle: string;
  startSetup: string;
  step1Title: string;
  step1Header: string;
  step1Subtitle: string;
  step1Enabled: string;
  step1Disabled: string;
  step1Cta: string;
  step1Continue: string;
  step1Skip: string;
  step2Title: string;
  step2Header: string;
  step2Subtitle: string;
  step2NotDefault: string;
  step2Cta: string;
  step2Skip: string;
  back: string;

  tabTest: string;
  tabSettings: string;
  tabThemes: string;
  tabShortcuts: string;

  setupSystemTitle: string;
  setupSystemOn: string;
  setupSystemOff: string;
  setupBaseTitle: string;
  setupBaseOn: string;
  setupBaseReady: string;
  setupBaseNeedFirst: string;

  displayLangTitle: string;
  displayLangVi: string;
  displayLangEde: string;
  displayLangUsing: string;
  displayLangPick: string;

  chooseKeyboardTitle: string;
  modeDefaultLocked: string;
  modeEnabledDesc: string;
  modeDisabledDesc: string;

  settingNumberRow: string;
  settingNumberRowDesc: string;
  settingEdeBar: string;
  settingEdeBarDesc: string;
  settingKeyBorders: string;
  settingKeyBordersDesc: string;
  settingKeyPopup: string;
  settingKeyPopupDesc: string;
  settingGlide: string;
  settingGlideDesc: string;
  settingSuggestions: string;
  settingSuggestionsDesc: string;
  settingVibrate: string;
  settingVibrateDesc: string;
  settingDoubleSpace: string;
  settingDoubleSpaceDesc: string;

  versionLabel: string;
  developerLabel: string;

  themePreviewTitle: string;
  themeColorTitle: string;
  keyStyleTitle: string;
  keyStyleHybrid: string;
  keyStyleHybridDesc: string;
  keyStyleGboard: string;
  keyStyleGboardDesc: string;
  keyStyleIphone: string;
  keyStyleIphoneDesc: string;
  applyAndTest: string;

  shortcutsTitle: string;
  shortcutTriggerPh: string;
  shortcutExpansionPh: string;
  shortcutAdd: string;
  shortcutErrEmpty: string;
  shortcutErrExists: (trigger: string) => string;

  quickInsert: string;
  sampleVi: string;
  sampleEde: string;
  openKeyboard: string;
  placeholderEde: string;
  placeholderVni: string;
  placeholderEn: string;
  placeholderTelex: string;

  emojiSearchPh: string;
  emojiRecent: string;
  emojiNoResults: string;

  toastSetupSuccess: string;
  toastReady: string;
  toastSwitchedMode: (label: string) => string;
  toastSavedClip: string;
  toastCopiedClip: string;
  toastAddedShortcut: (trigger: string) => string;
  toastResetDone: string;
}

const VI_STRINGS: AppStrings = {
  splashSubtitle: 'Bộ gõ tiếng Êđê',
  welcomeTitle: 'Xin chào bạn',
  welcomeSubtitle: 'RadeKey là bàn phím gõ tiếng Êđê.',
  startSetup: 'Bắt đầu thiết lập',
  step1Title: 'Bước 1',
  step1Header: 'Đặt RadeKey thành Bàn phím cơ sở',
  step1Subtitle: 'Bấm Thiết lập để mở Cài đặt bàn phím Android, bạn hãy bật RadeKey lên rồi hãy quay lại ứng dụng.',
  step1Enabled: 'Đã bật trong cài đặt Android',
  step1Disabled: 'Chưa bật trong cài đặt Android',
  step1Cta: 'Thiết lập',
  step1Continue: 'Tiếp tục Bước 2',
  step1Skip: 'Bỏ qua thiết lập này.',
  step2Title: 'Bước 2',
  step2Header: 'Đặt RadeKey làm bàn phím hệ thống',
  step2Subtitle: 'Hãy bấm Chọn bàn phím và chọn RadeKey.',
  step2NotDefault: 'RadeKey chưa được đặt làm bàn phím hệ thống.',
  step2Cta: 'Chọn bàn phím',
  step2Skip: 'Để sau, vào app ngay',
  back: 'Quay lại',

  tabTest: 'Test',
  tabSettings: 'Cài đặt',
  tabThemes: 'Giao diện',
  tabShortcuts: 'Gõ tắt',

  setupSystemTitle: 'Đặt thành bàn phím hệ thống',
  setupSystemOn: 'Đã kích hoạt trong hệ thống',
  setupSystemOff: 'Chưa kích hoạt',
  setupBaseTitle: 'Đặt thành bàn phím cơ sở',
  setupBaseOn: 'Đang dùng làm bàn phím mặc định',
  setupBaseReady: 'Chạm để chọn làm mặc định',
  setupBaseNeedFirst: 'Cần bật bàn phím hệ thống trước',

  displayLangTitle: 'Ngôn ngữ hiển thị',
  displayLangVi: 'Tiếng Việt',
  displayLangEde: 'Klei Êđê',
  displayLangUsing: 'Đang dùng',
  displayLangPick: 'Chọn',

  chooseKeyboardTitle: 'Chọn bàn phím',
  modeDefaultLocked: 'Mặc định (luôn bật)',
  modeEnabledDesc: 'Đang bật khi chuyển bàn phím',
  modeDisabledDesc: 'Đã tắt',

  settingNumberRow: 'Hàng phím số',
  settingNumberRowDesc: 'Luôn hiển thị hàng 1–0 phía trên Q–P',
  settingEdeBar: 'Thanh ký tự Êđê',
  settingEdeBarDesc: 'Hiện hàng phím ƀ, č, đ, ñ, ă... phía trên',
  settingKeyBorders: 'Viền phím',
  settingKeyBordersDesc: 'Phân tách rõ ranh giới từng phím',
  settingKeyPopup: 'Phóng to khi chạm',
  settingKeyPopupDesc: 'Hiện bóng ký tự nổi phía trên phím',
  settingGlide: 'Vuốt để gõ',
  settingGlideDesc: 'Lướt qua các chữ cái để điền từ',
  settingSuggestions: 'Thanh gợi ý từ',
  settingSuggestionsDesc: 'Dự đoán từ ngay phía trên bàn phím',
  settingVibrate: 'Rung phản hồi',
  settingVibrateDesc: 'Rung nhẹ khi chạm phím trên Android',
  settingDoubleSpace: 'Hai dấu cách thành dấu chấm',
  settingDoubleSpaceDesc: 'Chạm đúp phím cách để kết thúc câu',

  versionLabel: 'Phiên bản',
  developerLabel: 'Người phát triển',

  themePreviewTitle: 'Xem trước bàn phím',
  themeColorTitle: 'Màu bàn phím',
  keyStyleTitle: 'Kiểu dáng phím',
  keyStyleHybrid: 'Lai iPhone & Google',
  keyStyleHybridDesc: 'Bo nhẹ, bóng mềm, thanh công cụ gọn',
  keyStyleGboard: 'Google',
  keyStyleGboardDesc: 'Phẳng, bo tròn kiểu Material You',
  keyStyleIphone: 'iPhone',
  keyStyleIphoneDesc: 'Nổi khối cổ điển, viền mảnh rõ',
  applyAndTest: 'Áp dụng & gõ thử',

  shortcutsTitle: 'Từ điển gõ tắt',
  shortcutTriggerPh: 'Viết tắt (vd: bmt)',
  shortcutExpansionPh: 'Nội dung (vd: Buôn Ma Thuột)',
  shortcutAdd: 'Thêm',
  shortcutErrEmpty: 'Nhập cả phím tắt lẫn nội dung mở rộng.',
  shortcutErrExists: (t) => `Phím tắt "${t}" đã tồn tại.`,

  quickInsert: 'Chèn nhanh:',
  sampleVi: 'Mẫu tiếng Việt',
  sampleEde: 'Mẫu tiếng Êđê',
  openKeyboard: 'Mở phím',
  placeholderEde: 'Thử gõ Êđê: bb→ƀ, cc→č, dd→đ, nn→ñ, oo→ô, ee→ê, ax→ă, ix→ĭ, ox→ŏ, ôx→ô̆, âx→â̆, uu→ŭ, aa→â, ow→ơ...',
  placeholderVni: 'Thử gõ VNI (vd: Tie6ng1 Vie6t5 tre6n Android)...',
  placeholderEn: 'Start typing or swipe across RadeKey...',
  placeholderTelex: 'Thử gõ Telex (vd: Xin chao, ddaay laf banf phims RadeKey)...',

  emojiSearchPh: 'Tìm emoji (vd: cười, tim, cà phê...)',
  emojiRecent: 'Gần đây',
  emojiNoResults: 'Không tìm thấy emoji phù hợp',

  toastSetupSuccess: 'Thiết lập thành công!',
  toastReady: 'Đã sẵn sàng dùng RadeKey',
  toastSwitchedMode: (l) => `Đã chuyển sang ${l}`,
  toastSavedClip: 'Đã lưu vào bộ nhớ tạm',
  toastCopiedClip: 'Đã sao chép & lưu nhớ tạm',
  toastAddedShortcut: (t) => `Đã thêm phím tắt "${t}"`,
  toastResetDone: 'Đã khôi phục mặc định',
};

// User-reviewed Êđê (Rade) UI translations
const EDE_STRINGS: AppStrings = {
  splashSubtitle: 'Kpan gư̆ klei êđê',
  welcomeTitle: 'Alŭm kkuh kơ ih',
  welcomeSubtitle: 'RadeKey jing kpan gư̆ klei Êđê',
  startSetup: 'Kčưm dăp dưm',
  step1Title: 'Kñhuang 1',
  step1Header: 'Mtur RadeKey jing kpan gư̆ êsar',
  step1Subtitle: 'Gư̆ Dăp Dưm čiăng kơ Mdrăp kpan gư̆ Android, pŏk wĕ RadeKey leh lŏ wĭt kơ app.',
  step1Enabled: 'Leh pŏk hlăm Mdrăp kpan gư̆ Android',
  step1Disabled: 'Ka pŏk hlăm Mdrăp kpan gư̆ Android',
  step1Cta: 'Dăp dưm',
  step1Continue: 'Mơlŏ kơ Kñhuang 2',
  step1Skip: 'Phŭi klei dăp dưm anei.',
  step2Title: 'Kñhuang 2',
  step2Header: 'Mtur RadeKey jing kpan gư̆ kwêng',
  step2Subtitle: 'Gư̆ wĕ anôk Ruah kpan gư̆ leh ruah RadeKey.',
  step2NotDefault: 'RadeKey tuôm mtur jing kpan gư̆ kwêng.',
  step2Cta: 'Ruah bàn phím',
  step2Skip: 'Phŭi êdei, mŭt app anei hĭn',
  back: 'Lŏ wĭt',

  tabTest: 'Test',
  tabSettings: 'Mdrăp',
  tabThemes: 'Adruôm',
  tabShortcuts: 'Čih klah čŭn',

  setupSystemTitle: 'Mtur jing kpan gư̆ kwêng',
  setupSystemOn: 'Leh pŏk hlăm hệ thống',
  setupSystemOff: 'Ka pŏk',
  setupBaseTitle: 'Mtur jing kpan gư̆ êsar',
  setupBaseOn: 'Dôk yua jing kpan gư̆ mphŭn-tlăp',
  setupBaseReady: 'Gư̆ kơ ruah jing mphŭn-tlăp',
  setupBaseNeedFirst: 'Pŏk kpan gư̆ kwêng êlâo',

  displayLangTitle: 'Klei blŭ mdah',
  displayLangVi: 'Tiếng Việt',
  displayLangEde: 'Klei Êđê',
  displayLangUsing: 'Dôk yua',
  displayLangPick: 'Ruah',

  chooseKeyboardTitle: 'Ruah kpan gư̆',
  modeDefaultLocked: 'Mphŭn-tlăp (pŏk djăp hruê)',
  modeEnabledDesc: 'Dôk pŏk kơ wih kpan gư̆',
  modeDisabledDesc: 'Leh prăp tŭk',

  settingNumberRow: 'Pruê̆ kbol mrô',
  settingNumberRowDesc: 'Biă 1–0 kơ dlông Q–P',
  settingEdeBar: 'Pruê̆ krak-tơr klei Êđê',
  settingEdeBarDesc: 'Biă ƀ, č, đ, ñ, ă... kơ dlông',
  settingKeyBorders: 'Mnuôr kbol',
  settingKeyBordersDesc: 'Klă mnuôr grăp kbol',
  settingKeyPopup: 'Bi mprŏng kơ bă',
  settingKeyPopupDesc: 'Biă čữ prŏng kơ dlông kbol',
  settingGlide: 'Treh kơ gư̆',
  settingGlideDesc: 'Treh hlăm čữ kơ biă klei',
  settingSuggestions: 'Agơ̆ng bi srañ boh hră',
  settingSuggestionsDesc: 'Đăm klei kơ dlông kpan gư̆',
  settingVibrate: 'Mgei tơ gư̆ kbol',
  settingVibrateDesc: 'Mgei đăk kơ gư̆ hlăm Android',
  settingDoubleSpace: 'Dua knăl jing knăl kčŏ',
  settingDoubleSpaceDesc: 'Gư̆ dua mbĭt kbol knăl kơ djăp câu',

  versionLabel: 'Liah',
  developerLabel: 'Pô dơng mkra',

  themePreviewTitle: 'Dlăng êlâo kpan gư̆',
  themeColorTitle: 'Êa war kpan gư̆',
  keyStyleTitle: 'Khia kpan gư̆',
  keyStyleHybrid: 'Lai iPhone & Google',
  keyStyleHybridDesc: 'Hđing biă, gơ̆ng gọn',
  keyStyleGboard: 'Google',
  keyStyleGboardDesc: 'Hơră, kơ tròn kiểu Material You',
  keyStyleIphone: 'iPhone',
  keyStyleIphoneDesc: 'Klă mnuôr kiểu iPhone',
  applyAndTest: 'Drap & lông čih',

  shortcutsTitle: 'Hdrang čih klah čŭn',
  shortcutTriggerPh: 'Čih klah čŭn (vd: bmt)',
  shortcutExpansionPh: 'Klei prŏng (vd: Buôn Ma Thuột)',
  shortcutAdd: 'Thiăm',
  shortcutErrEmpty: 'Čih dua klei čih klah čŭn leh klei prŏng.',
  shortcutErrExists: (t) => `Čih klah čŭn "${t}" leh mâo.`,

  quickInsert: 'Ktiư̆ hmăr:',
  sampleVi: 'Mẫu tiếng Việt',
  sampleEde: 'Mẫu klei Êđê',
  openKeyboard: 'Pŏk kbol',
  placeholderEde: 'Lông čih Êđê: bb→ƀ, cc→č, dd→đ, nn→ñ, oo→ô, ee→ê, ax→ă, ix→ĭ, ox→ŏ, ôx→ô̆, âx→â̆, uu→ŭ, aa→â, ow→ơ...',
  placeholderVni: 'Lông čih VNI (vd: Tie6ng1 Vie6t5 tre6n Android)...',
  placeholderEn: 'Start typing or swipe across RadeKey...',
  placeholderTelex: 'Lông čih Telex (vd: Xin chao, ddaay laf banf phims RadeKey)...',

  emojiSearchPh: 'Hduah emoji (vd: cuoi, tim, ca phe...)',
  emojiRecent: 'Mrâo yua',
  emojiNoResults: 'Amâo mâo emoji čhok',

  toastSetupSuccess: 'Dăp dưm leh leh!',
  toastReady: 'Săn yua RadeKey',
  toastSwitchedMode: (l) => `Leh wih kơ ${l}`,
  toastSavedClip: 'Leh mpioh hlăm boh mpioh êjai',
  toastCopiedClip: 'Leh sao chép & mpioh hlăm boh mpioh êjai',
  toastAddedShortcut: (t) => `Leh thiăm čih klah čŭn "${t}"`,
  toastResetDone: 'Leh bi êrâo kơ mphŭn-tlăp',
};

export function getAppStrings(lang: AppLanguage): AppStrings {
  return lang === 'ede' ? EDE_STRINGS : VI_STRINGS;
}
