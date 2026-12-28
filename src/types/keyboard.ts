export type InputMode = 'vi-telex' | 'vi-vni' | 'ede' | 'en';

export type KeyboardThemeId =
  | 'light'
  | 'dark'
  | 'ocean'
  | 'forest'
  | 'clay'
  | 'amoled'
  | 'sakura'
  | 'lavender'
  | 'sunset'
  | 'cyber';

export type KeyboardAccentId =
  | 'auto'
  | 'cyan'
  | 'magenta'
  | 'yellow'
  | 'ink'
  | 'emerald'
  | 'indigo'
  | 'coral';

export type CornerRadiusPreset = 'sharp' | 'rounded' | 'pill';

export type KeyFontScale = 'small' | 'normal' | 'large';

export type KeyGapPreset = 'tight' | 'normal' | 'airy';

export type SoundPreset = 'soft' | 'mechanical' | 'off';

export type OneHandedMode = 'off' | 'left' | 'right';

export type KeyboardHeightPreset = 'compact' | 'normal' | 'tall' | 'extra';

export type PreviewAppMode = 'notes' | 'messages' | 'search' | 'practice';

export interface TextShortcut {
  id: string;
  trigger: string;
  expansion: string;
  enabled: boolean;
}

export interface KeystrokeSample {
  t: number;
  intervalMs: number;
  isTransform: boolean;
}

export type KeyboardLayer = 'alpha' | 'symbols1' | 'symbols2';

export type ShiftState = 'off' | 'once' | 'caps';

export type KeyboardPanel = 'keys' | 'emoji' | 'clipboard' | 'edit';

export type KeyVisualStyle = 'hybrid' | 'gboard' | 'iphone';

export type AppLanguage = 'vi' | 'ede';

export interface KeyboardSettings {
  appLanguage: AppLanguage;
  inputMode: InputMode;
  enabledInputModes: InputMode[];
  theme: KeyboardThemeId;
  keyStyle: KeyVisualStyle;
  accentColorId: KeyboardAccentId;
  cornerRadiusPreset: CornerRadiusPreset;
  keyFontScale: KeyFontScale;
  keyGapPreset: KeyGapPreset;
  showKeyHints: boolean;
  keyElevation: boolean;
  showSpaceLabel: boolean;
  showNumberRow: boolean;
  showEdeQuickBar: boolean;
  showKeyBorders: boolean;
  showKeyPopup: boolean;
  soundPreset: SoundPreset;
  vibrate: boolean;
  glideTyping: boolean;
  showSuggestions: boolean;
  oneHanded: OneHandedMode;
  heightPreset: KeyboardHeightPreset;
  autoCapitalize: boolean;
  doubleSpacePeriod: boolean;
}

export interface AccentPresetTokens {
  id: KeyboardAccentId;
  label: string;
  swatch: string;
  bg: string;
  activeBg: string;
  text: string;
  trail: string;
}

export const ACCENT_PRESETS: AccentPresetTokens[] = [
  { id: 'auto', label: 'Mặc định', swatch: 'linear-gradient(135deg, #00B4EA 0%, #FF2D8A 55%, #FFD60A 100%)', bg: '', activeBg: '', text: '', trail: '' },
  { id: 'cyan', label: 'Cyan', swatch: '#0098C7', bg: '#0098C7', activeBg: '#007DA5', text: '#FFFFFF', trail: '#00B4EA' },
  { id: 'magenta', label: 'Hồng', swatch: '#E6227A', bg: '#E6227A', activeBg: '#C41864', text: '#FFFFFF', trail: '#FF2D8A' },
  { id: 'yellow', label: 'Vàng', swatch: '#F5C400', bg: '#F5C400', activeBg: '#D9AD00', text: '#14141A', trail: '#FFD60A' },
  { id: 'ink', label: 'Mực', swatch: '#14141A', bg: '#14141A', activeBg: '#2A2A35', text: '#FFFFFF', trail: '#14141A' },
  { id: 'emerald', label: 'Ngọc', swatch: '#10996B', bg: '#10996B', activeBg: '#0B7A54', text: '#FFFFFF', trail: '#10B981' },
  { id: 'indigo', label: 'Chàm', swatch: '#5B4FE9', bg: '#5B4FE9', activeBg: '#473AC8', text: '#FFFFFF', trail: '#7C72FF' },
  { id: 'coral', label: 'Cam', swatch: '#EA580C', bg: '#EA580C', activeBg: '#C2410C', text: '#FFFFFF', trail: '#FB923C' },
];

export const CORNER_RADIUS_PX: Record<CornerRadiusPreset, number> = {
  sharp: 5,
  rounded: 9,
  pill: 14,
};

export const KEY_FONT_SCALE_MULT: Record<KeyFontScale, number> = {
  small: 0.9,
  normal: 1,
  large: 1.12,
};

export const KEY_GAP_PX: Record<KeyGapPreset, number> = {
  tight: 4,
  normal: 6,
  airy: 8,
};

export function resolveEffectiveAccent(
  theme: KeyboardThemeTokens,
  accentColorId: KeyboardAccentId
): { bg: string; activeBg: string; text: string; trail: string } {
  if (accentColorId === 'auto') {
    return {
      bg: theme.accentBg,
      activeBg: theme.accentActiveBg,
      text: theme.accentText,
      trail: theme.trailColor,
    };
  }
  const preset = ACCENT_PRESETS.find((p) => p.id === accentColorId);
  if (!preset || !preset.bg) {
    return {
      bg: theme.accentBg,
      activeBg: theme.accentActiveBg,
      text: theme.accentText,
      trail: theme.trailColor,
    };
  }
  if (theme.isDark && preset.id === 'ink') {
    return { bg: '#E2E8F0', activeBg: '#CBD5E1', text: '#0F172A', trail: '#E2E8F0' };
  }
  return {
    bg: preset.bg,
    activeBg: preset.activeBg,
    text: preset.text,
    trail: preset.trail,
  };
}

export interface ClipboardItem {
  id: string;
  text: string;
  pinned: boolean;
  createdAt: number;
}

export interface ChatMessage {
  id: string;
  sender: 'me' | 'them';
  text: string;
  time: string;
}

export interface KeyboardThemeTokens {
  id: KeyboardThemeId;
  name: string;
  isDark: boolean;
  swatch: string;
  boardBg: string;
  toolbarBg: string;
  keyBg: string;
  keyActiveBg: string;
  keyText: string;
  keyHintText: string;
  keyBorder: string;
  keyShadow: string;
  fnKeyBg: string;
  fnKeyActiveBg: string;
  fnKeyText: string;
  accentBg: string;
  accentActiveBg: string;
  accentText: string;
  spaceBg: string;
  popupBg: string;
  popupText: string;
  suggestionActiveBg: string;
  suggestionText: string;
  divider: string;
  trailColor: string;
}

export const KEYBOARD_THEMES: Record<KeyboardThemeId, KeyboardThemeTokens> = {
  light: {
    id: 'light',
    name: 'Giấy Offset',
    isDark: false,
    swatch: '#EDEFF3',
    boardBg: '#EDEFF3',
    toolbarBg: '#E4E7EE',
    keyBg: '#FFFFFF',
    keyActiveBg: '#DCE0E8',
    keyText: '#14141A',
    keyHintText: '#636572',
    keyBorder: '#D5D8E0',
    keyShadow: '0 1px 0 rgba(20, 20, 26, 0.14)',
    fnKeyBg: '#DCDFE7',
    fnKeyActiveBg: '#CDD1DC',
    fnKeyText: '#14141A',
    accentBg: '#14141A',
    accentActiveBg: '#2A2A35',
    accentText: '#FFFFFF',
    spaceBg: '#FFFFFF',
    popupBg: '#FFFFFF',
    popupText: '#14141A',
    suggestionActiveBg: '#DCE0E8',
    suggestionText: '#14141A',
    divider: '#D5D8E0',
    trailColor: '#FF2D8A',
  },
  dark: {
    id: 'dark',
    name: 'Tối chuẩn',
    isDark: true,
    swatch: '#272c35',
    boardBg: '#1c1f24',
    toolbarBg: '#16191e',
    keyBg: '#2b3038',
    keyActiveBg: '#3c434e',
    keyText: '#f1f5f9',
    keyHintText: '#9aa4b2',
    keyBorder: 'rgba(255, 255, 255, 0.07)',
    keyShadow: '0 1px 0 rgba(0, 0, 0, 0.5)',
    fnKeyBg: '#23272e',
    fnKeyActiveBg: '#343a44',
    fnKeyText: '#d6dde6',
    accentBg: '#8ab4f8',
    accentActiveBg: '#669df6',
    accentText: '#0f172a',
    spaceBg: '#323842',
    popupBg: '#39404b',
    popupText: '#f8fafc',
    suggestionActiveBg: '#2e3848',
    suggestionText: '#e6edf3',
    divider: 'rgba(255, 255, 255, 0.08)',
    trailColor: '#8ab4f8',
  },
  ocean: {
    id: 'ocean',
    name: 'Xanh dương',
    isDark: false,
    swatch: '#c8e0f8',
    boardBg: '#dfeafa',
    toolbarBg: '#d1e2f6',
    keyBg: '#f6faff',
    keyActiveBg: '#c9dcf5',
    keyText: '#0d2642',
    keyHintText: '#49688c',
    keyBorder: 'rgba(13, 38, 66, 0.1)',
    keyShadow: '0 1px 0 rgba(13, 38, 66, 0.14)',
    fnKeyBg: '#bfd6f2',
    fnKeyActiveBg: '#a8c6eb',
    fnKeyText: '#113358',
    accentBg: '#0b57d0',
    accentActiveBg: '#0842a0',
    accentText: '#ffffff',
    spaceBg: '#f6faff',
    popupBg: '#ffffff',
    popupText: '#0d2642',
    suggestionActiveBg: '#c4dbf7',
    suggestionText: '#0d2642',
    divider: 'rgba(13, 38, 66, 0.09)',
    trailColor: '#0b57d0',
  },
  forest: {
    id: 'forest',
    name: 'Xanh rừng',
    isDark: false,
    swatch: '#cde3d5',
    boardBg: '#e1ede5',
    toolbarBg: '#d3e4d9',
    keyBg: '#f7fbf8',
    keyActiveBg: '#c8dfd0',
    keyText: '#132a1d',
    keyHintText: '#466955',
    keyBorder: 'rgba(19, 42, 29, 0.1)',
    keyShadow: '0 1px 0 rgba(19, 42, 29, 0.14)',
    fnKeyBg: '#c1d8c9',
    fnKeyActiveBg: '#abc8b5',
    fnKeyText: '#183726',
    accentBg: '#1b6f47',
    accentActiveBg: '#145536',
    accentText: '#ffffff',
    spaceBg: '#f7fbf8',
    popupBg: '#ffffff',
    popupText: '#132a1d',
    suggestionActiveBg: '#c3dccb',
    suggestionText: '#132a1d',
    divider: 'rgba(19, 42, 29, 0.09)',
    trailColor: '#1b6f47',
  },
  clay: {
    id: 'clay',
    name: 'Đất nung',
    isDark: false,
    swatch: '#ead6cc',
    boardBg: '#f1e5de',
    toolbarBg: '#e7d7ce',
    keyBg: '#fcf9f7',
    keyActiveBg: '#e2ccc0',
    keyText: '#331e16',
    keyHintText: '#755346',
    keyBorder: 'rgba(51, 30, 22, 0.1)',
    keyShadow: '0 1px 0 rgba(51, 30, 22, 0.14)',
    fnKeyBg: '#dec8bc',
    fnKeyActiveBg: '#cfb4a5',
    fnKeyText: '#45281e',
    accentBg: '#9a4326',
    accentActiveBg: '#7a331c',
    accentText: '#ffffff',
    spaceBg: '#fcf9f7',
    popupBg: '#ffffff',
    popupText: '#331e16',
    suggestionActiveBg: '#e3cdc1',
    suggestionText: '#331e16',
    divider: 'rgba(51, 30, 22, 0.09)',
    trailColor: '#9a4326',
  },
  sakura: {
    id: 'sakura',
    name: 'Hồng phấn',
    isDark: false,
    swatch: '#f6d8e3',
    boardBg: '#faf0f3',
    toolbarBg: '#f3e3e9',
    keyBg: '#ffffff',
    keyActiveBg: '#f0d4de',
    keyText: '#3b1a26',
    keyHintText: '#8c5a6c',
    keyBorder: 'rgba(59, 26, 38, 0.09)',
    keyShadow: '0 1px 0 rgba(59, 26, 38, 0.12)',
    fnKeyBg: '#edd3dc',
    fnKeyActiveBg: '#e3c1cd',
    fnKeyText: '#4c2231',
    accentBg: '#d6336c',
    accentActiveBg: '#b82558',
    accentText: '#ffffff',
    spaceBg: '#ffffff',
    popupBg: '#ffffff',
    popupText: '#3b1a26',
    suggestionActiveBg: '#eed4de',
    suggestionText: '#3b1a26',
    divider: 'rgba(59, 26, 38, 0.08)',
    trailColor: '#d6336c',
  },
  lavender: {
    id: 'lavender',
    name: 'Oải hương',
    isDark: false,
    swatch: '#ded6f7',
    boardBg: '#f1eefa',
    toolbarBg: '#e6e1f6',
    keyBg: '#ffffff',
    keyActiveBg: '#dcd4f5',
    keyText: '#241b3e',
    keyHintText: '#6d5e94',
    keyBorder: 'rgba(36, 27, 62, 0.09)',
    keyShadow: '0 1px 0 rgba(36, 27, 62, 0.13)',
    fnKeyBg: '#dfd8f2',
    fnKeyActiveBg: '#cec3ec',
    fnKeyText: '#312554',
    accentBg: '#6d4aff',
    accentActiveBg: '#5535e0',
    accentText: '#ffffff',
    spaceBg: '#ffffff',
    popupBg: '#ffffff',
    popupText: '#241b3e',
    suggestionActiveBg: '#dfd6f6',
    suggestionText: '#241b3e',
    divider: 'rgba(36, 27, 62, 0.08)',
    trailColor: '#6d4aff',
  },
  sunset: {
    id: 'sunset',
    name: 'Hoàng hôn',
    isDark: false,
    swatch: '#f6d8bf',
    boardBg: '#faf0e6',
    toolbarBg: '#f3e3d4',
    keyBg: '#fffdfa',
    keyActiveBg: '#f2d9c2',
    keyText: '#3b2314',
    keyHintText: '#876045',
    keyBorder: 'rgba(59, 35, 20, 0.1)',
    keyShadow: '0 1px 0 rgba(59, 35, 20, 0.13)',
    fnKeyBg: '#edd8c5',
    fnKeyActiveBg: '#e2c5ab',
    fnKeyText: '#4c2d19',
    accentBg: '#e8590c',
    accentActiveBg: '#c94a06',
    accentText: '#ffffff',
    spaceBg: '#fffdfa',
    popupBg: '#ffffff',
    popupText: '#3b2314',
    suggestionActiveBg: '#f1d8c2',
    suggestionText: '#3b2314',
    divider: 'rgba(59, 35, 20, 0.08)',
    trailColor: '#e8590c',
  },
  cyber: {
    id: 'cyber',
    name: 'Midnight',
    isDark: true,
    swatch: '#162440',
    boardBg: '#0f172a',
    toolbarBg: '#0b1120',
    keyBg: '#1e293b',
    keyActiveBg: '#334155',
    keyText: '#f1f5f9',
    keyHintText: '#94a3b8',
    keyBorder: 'rgba(148, 163, 184, 0.16)',
    keyShadow: '0 1px 0 rgba(0, 0, 0, 0.55)',
    fnKeyBg: '#162033',
    fnKeyActiveBg: '#27354d',
    fnKeyText: '#cbd5e1',
    accentBg: '#22d3ee',
    accentActiveBg: '#06b6d4',
    accentText: '#082f49',
    spaceBg: '#1e293b',
    popupBg: '#27354d',
    popupText: '#f8fafc',
    suggestionActiveBg: '#1e3a5f',
    suggestionText: '#e2e8f0',
    divider: 'rgba(148, 163, 184, 0.12)',
    trailColor: '#22d3ee',
  },
  amoled: {
    id: 'amoled',
    name: 'AMOLED',
    isDark: true,
    swatch: '#000000',
    boardBg: '#000000',
    toolbarBg: '#08080a',
    keyBg: '#17171b',
    keyActiveBg: '#27272d',
    keyText: '#f4f4f5',
    keyHintText: '#8c8c96',
    keyBorder: 'rgba(255, 255, 255, 0.1)',
    keyShadow: 'none',
    fnKeyBg: '#0f0f12',
    fnKeyActiveBg: '#222227',
    fnKeyText: '#d4d4d8',
    accentBg: '#60a5fa',
    accentActiveBg: '#3b82f6',
    accentText: '#09090b',
    spaceBg: '#1c1c21',
    popupBg: '#27272e',
    popupText: '#ffffff',
    suggestionActiveBg: '#1e293b',
    suggestionText: '#f4f4f5',
    divider: 'rgba(255, 255, 255, 0.08)',
    trailColor: '#60a5fa',
  },
};

export const INPUT_MODE_META: Record<
  InputMode,
  { shortLabel: string; label: string; spaceLabel: string }
> = {
  'vi-telex': {
    shortLabel: 'Telex',
    label: 'Tiếng Việt · Telex',
    spaceLabel: 'Tiếng Việt (Telex)',
  },
  'vi-vni': {
    shortLabel: 'VNI',
    label: 'Tiếng Việt · VNI',
    spaceLabel: 'Tiếng Việt (VNI)',
  },
  ede: {
    shortLabel: 'Êđê',
    label: 'Tiếng Êđê (Rade)',
    spaceLabel: 'Klei Êđê',
  },
  en: {
    shortLabel: 'EN',
    label: 'English (US)',
    spaceLabel: 'English',
  },
};
