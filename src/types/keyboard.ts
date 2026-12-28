export type InputMode = 'vi-telex' | 'vi-vni' | 'ede' | 'en';

export type KeyboardThemeId =
  | 'light'
  | 'dark'
  | 'ocean'
  | 'forest'
  | 'clay'
  | 'amoled';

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
