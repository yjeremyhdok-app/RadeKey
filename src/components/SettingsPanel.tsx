import React, { useMemo, useState } from 'react';
import {
  Check,
  ChevronRight,
  RotateCcw,
  Sparkles,
  Volume2,
  VolumeX,
} from 'lucide-react';
import {
  ACCENT_PRESETS,
  AppLanguage,
  CORNER_RADIUS_PX,
  CornerRadiusPreset,
  INPUT_MODE_META,
  InputMode,
  KEYBOARD_THEMES,
  KEY_FONT_SCALE_MULT,
  KEY_GAP_PX,
  KeyFontScale,
  KeyGapPreset,
  KeyVisualStyle,
  KeyboardAccentId,
  KeyboardHeightPreset,
  KeyboardSettings,
  KeyboardThemeId,
  SoundPreset,
  resolveEffectiveAccent,
} from '../types/keyboard';
import { OFFSET_POPPY } from '../theme/offsetPoppy';
import { getAppStrings } from '../i18n/appStrings';
import { playKeyFeedback } from '../utils/soundEffects';

interface SettingsPanelProps {
  settings: KeyboardSettings;
  onChange: (patch: Partial<KeyboardSettings>) => void;
  onReset: () => void;
  section?: 'all' | 'settings' | 'themes';
  systemEnabled?: boolean;
  isDefaultKeyboard?: boolean;
  onReplayOnboarding?: () => void;
  onEnableSystemSettings?: () => void;
  onSetDefaultKeyboard?: () => void;
  onGoToTest?: () => void;
}

const THEME_IDS: KeyboardThemeId[] = [
  'light',
  'ocean',
  'forest',
  'clay',
  'sakura',
  'lavender',
  'sunset',
  'dark',
  'cyber',
  'amoled',
];

const ALL_INPUT_MODES: InputMode[] = ['ede', 'vi-telex', 'vi-vni', 'en'];
const APP_LANGUAGES: AppLanguage[] = ['vi', 'ede'];

type ThemeFilter = 'all' | 'light' | 'dark';

const { canvas, ink, secondary, tickOff, cyan, magenta, yellow } = OFFSET_POPPY.colors;

const SectionEyebrow: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <div
    className="text-[11px] font-semibold uppercase tracking-[0.11em] px-1"
    style={{ color: secondary }}
  >
    {children}
  </div>
);

interface SettingRowProps {
  dotColor: string;
  label: string;
  description?: string;
  checked: boolean;
  onToggle: () => void;
}

const SettingRow: React.FC<SettingRowProps> = ({
  dotColor,
  label,
  description,
  checked,
  onToggle,
}) => (
  <button
    type="button"
    onClick={onToggle}
    className="w-full min-h-[56px] py-2.5 flex items-center justify-between gap-3 text-left transition-transform active:scale-[0.99]"
  >
    <div className="flex items-center gap-3.5 min-w-0">
      <span
        aria-hidden="true"
        className="w-[22px] h-[22px] rounded-full shrink-0 transition-colors duration-200"
        style={{
          backgroundColor: checked ? dotColor : canvas,
          boxShadow: checked
            ? `0 2px 8px -2px ${dotColor}99, inset 0 1px 1px rgba(255,255,255,0.45)`
            : 'inset 0 1px 2px rgba(20,20,26,0.08)',
        }}
      />
      <div className="min-w-0">
        <div className="text-[15.5px] font-semibold leading-tight truncate">{label}</div>
        {description && (
          <div className="text-[12px] leading-snug mt-0.5 truncate" style={{ color: secondary }}>
            {description}
          </div>
        )}
      </div>
    </div>
    <span
      aria-hidden="true"
      className="relative w-12 h-[26px] rounded-full shrink-0 transition-colors duration-200"
      style={{
        backgroundColor: checked ? ink : 'rgba(20, 20, 26, 0.1)',
        boxShadow: checked ? 'inset 0 1px 2px rgba(0,0,0,0.35)' : 'inset 0 1px 2px rgba(20,20,26,0.1)',
      }}
    >
      <span
        className={`op-switch-knob absolute top-[3px] left-[3px] w-5 h-5 rounded-full transition-transform duration-200 ${
          checked ? 'translate-x-[22px] bg-white' : 'translate-x-0 bg-white'
        }`}
      />
    </span>
  </button>
);

interface SegmentedOption<T extends string> {
  id: T;
  label: string;
}

function SegmentedControl<T extends string>({
  options,
  value,
  onChange,
}: {
  options: SegmentedOption<T>[];
  value: T;
  onChange: (next: T) => void;
}) {
  return (
    <div className="op-seg-track w-full p-1 rounded-[15px] flex items-center gap-1">
      {options.map((opt) => {
        const active = opt.id === value;
        return (
          <button
            key={opt.id}
            type="button"
            onClick={() => onChange(opt.id)}
            className={`flex-1 min-w-0 h-[34px] px-2 rounded-[11px] text-[12.5px] truncate transition-all duration-150 active:scale-[0.96] ${
              active ? 'op-seg-active font-bold' : 'font-medium hover:opacity-80'
            }`}
            style={{ color: active ? ink : secondary }}
          >
            {opt.label}
          </button>
        );
      })}
    </div>
  );
}

const MiniKeyboardPreview: React.FC<{ settings: KeyboardSettings }> = ({ settings }) => {
  const t = KEYBOARD_THEMES[settings.theme] ?? KEYBOARD_THEMES.light;
  const accent = resolveEffectiveAccent(t, settings.accentColorId ?? 'auto');
  const baseRadius = CORNER_RADIUS_PX[settings.cornerRadiusPreset ?? 'rounded'] ?? 9;
  const radius =
    settings.keyStyle === 'iphone' && (settings.cornerRadiusPreset ?? 'rounded') === 'rounded'
      ? 5
      : Math.max(4, Math.round(baseRadius * 0.8));
  const showBorders = settings.showKeyBorders || settings.keyStyle === 'iphone';
  const border = showBorders ? `1px solid ${t.keyBorder}` : '1px solid transparent';
  const gapPx = Math.max(3, (KEY_GAP_PX[settings.keyGapPreset ?? 'normal'] ?? 6) - 1);
  const fontScale = KEY_FONT_SCALE_MULT[settings.keyFontScale ?? 'normal'] ?? 1;
  const keyHeight =
    settings.heightPreset === 'compact'
      ? 24
      : settings.heightPreset === 'tall'
        ? 30
        : settings.heightPreset === 'extra'
          ? 33
          : 27;
  const hasElevation = settings.keyElevation ?? true;
  const shadow = !hasElevation
    ? 'none'
    : t.isDark
      ? '0 1.5px 2px rgba(0, 0, 0, 0.48), inset 0 1px 0 rgba(255,255,255,0.06)'
      : '0 1.5px 2px rgba(15, 23, 42, 0.14), inset 0 1px 0 rgba(255,255,255,0.85)';

  const rows = [
    ['Q', 'W', 'E', 'R', 'T', 'Y', 'U', 'I', 'O', 'P'],
    ['A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L'],
    ['Z', 'X', 'C', 'V', 'B', 'N', 'M'],
  ];

  const hintFor = (ch: string) => {
    if (!(settings.showKeyHints ?? true)) return null;
    if (ch === 'Q') return '1';
    if (ch === 'W') return '2';
    if (ch === 'E') return '3';
    if (ch === 'B' && settings.inputMode === 'ede') return 'ƀ';
    if (ch === 'C' && settings.inputMode === 'ede') return 'č';
    return null;
  };

  return (
    <div
      className="overflow-hidden"
      style={{
        backgroundColor: t.boardBg,
        borderRadius: 22,
        boxShadow: 'inset 0 0 0 1px rgba(20, 20, 26, 0.06), 0 12px 26px -14px rgba(20, 20, 26, 0.25)',
      }}
    >
      {/* Mini suggestion strip */}
      <div
        className="h-7 px-3 flex items-center justify-around border-b text-[10.5px]"
        style={{ backgroundColor: t.toolbarBg, borderColor: t.divider, color: t.suggestionText }}
      >
        <span className="opacity-70">Klei</span>
        <span className="font-semibold">RadeKey</span>
        <span className="opacity-70">Êđê</span>
      </div>

      {/* Mini key rows */}
      <div className="p-2.5 flex flex-col" style={{ gap: gapPx + 1 }}>
        {rows.map((row, rIdx) => (
          <div
            key={rIdx}
            className={`flex items-center justify-center ${
              rIdx === 1 ? 'px-3' : rIdx === 2 ? 'px-6' : ''
            }`}
            style={{ gap: gapPx }}
          >
            {row.map((ch) => {
              const hint = hintFor(ch);
              return (
                <span
                  key={ch}
                  className="relative flex-1 flex items-center justify-center font-medium transition-all duration-150"
                  style={{
                    height: keyHeight,
                    fontSize: `${(11 * fontScale).toFixed(1)}px`,
                    backgroundColor: t.keyBg,
                    color: t.keyText,
                    borderRadius: radius,
                    border,
                    boxShadow: shadow,
                  }}
                >
                  {hint && (
                    <span
                      className="absolute top-[1.5px] right-[3px] text-[7.5px] leading-none opacity-65"
                      style={{ color: t.keyHintText }}
                    >
                      {hint}
                    </span>
                  )}
                  {ch}
                </span>
              );
            })}
          </div>
        ))}
        <div className="flex items-center pt-0.5" style={{ gap: gapPx }}>
          <span
            className="w-11 h-6 flex items-center justify-center text-[9.5px] font-semibold"
            style={{
              backgroundColor: t.fnKeyBg,
              color: t.fnKeyText,
              borderRadius: radius,
              border,
              boxShadow: shadow,
            }}
          >
            ?123
          </span>
          <span
            className="flex-1 h-6 flex items-center justify-center gap-1.5 text-[9.5px] font-medium"
            style={{
              backgroundColor: t.spaceBg,
              color: t.keyHintText,
              borderRadius: radius,
              border,
              boxShadow: shadow,
            }}
          >
            {(settings.showSpaceLabel ?? true) ? (
              <>
                <span
                  className="w-[5px] h-[5px] rounded-full"
                  style={{ backgroundColor: cyan }}
                />
                <span>{INPUT_MODE_META[settings.inputMode].spaceLabel}</span>
              </>
            ) : (
              <span
                className="w-7 h-[2.5px] rounded-full opacity-35"
                style={{ backgroundColor: t.keyHintText }}
              />
            )}
          </span>
          <span
            className="w-12 h-6 flex items-center justify-center text-[9.5px] font-semibold"
            style={{
              backgroundColor: accent.bg,
              color: accent.text,
              borderRadius: radius,
              boxShadow: hasElevation
                ? '0 2px 6px rgba(20,20,26,0.18), inset 0 1px 0 rgba(255,255,255,0.2)'
                : 'none',
            }}
          >
            Gửi
          </span>
        </div>
      </div>
    </div>
  );
};

export const SettingsPanel: React.FC<SettingsPanelProps> = ({
  settings,
  onChange,
  onReset,
  section = 'all',
  systemEnabled,
  isDefaultKeyboard,
  onReplayOnboarding,
  onEnableSystemSettings,
  onSetDefaultKeyboard,
}) => {
  const s = getAppStrings(settings.appLanguage);
  const showSettings = section === 'all' || section === 'settings';
  const showThemes = section === 'all' || section === 'themes';
  const [themeFilter, setThemeFilter] = useState<ThemeFilter>('all');

  const isEde = settings.appLanguage === 'ede';

  const filteredThemeIds = useMemo(() => {
    if (themeFilter === 'all') return THEME_IDS;
    return THEME_IDS.filter((id) =>
      themeFilter === 'dark' ? KEYBOARD_THEMES[id].isDark : !KEYBOARD_THEMES[id].isDark
    );
  }, [themeFilter]);

  const keyStyleOptions: { id: KeyVisualStyle; label: string; desc: string; r: number }[] = [
    { id: 'hybrid', label: s.keyStyleHybrid, desc: s.keyStyleHybridDesc, r: 8 },
    { id: 'gboard', label: s.keyStyleGboard, desc: s.keyStyleGboardDesc, r: 10 },
    { id: 'iphone', label: s.keyStyleIphone, desc: s.keyStyleIphoneDesc, r: 4 },
  ];

  const heightOptions: SegmentedOption<KeyboardHeightPreset>[] = [
    { id: 'compact', label: isEde ? 'Điêt' : 'Gọn' },
    { id: 'normal', label: isEde ? 'Sơ' : 'Chuẩn' },
    { id: 'tall', label: isEde ? 'Dlông' : 'Cao' },
    { id: 'extra', label: isEde ? 'Dlông đei' : 'Rất cao' },
  ];

  const radiusOptions: SegmentedOption<CornerRadiusPreset>[] = [
    { id: 'sharp', label: isEde ? 'Kŭt' : 'Gọn vuông' },
    { id: 'rounded', label: isEde ? 'Klơ̆' : 'Bo vừa' },
    { id: 'pill', label: isEde ? 'Wlŏ' : 'Bo tròn' },
  ];

  const gapOptions: SegmentedOption<KeyGapPreset>[] = [
    { id: 'tight', label: isEde ? 'Kơp' : 'Sát' },
    { id: 'normal', label: isEde ? 'Sơ' : 'Chuẩn' },
    { id: 'airy', label: isEde ? 'Čơh' : 'Thoáng' },
  ];

  const fontScaleOptions: SegmentedOption<KeyFontScale>[] = [
    { id: 'small', label: isEde ? 'Điêt' : 'Nhỏ' },
    { id: 'normal', label: isEde ? 'Sơ' : 'Vừa' },
    { id: 'large', label: isEde ? 'Prŏng' : 'Lớn' },
  ];

  const soundOptions: SegmentedOption<SoundPreset>[] = [
    { id: 'soft', label: isEde ? 'Mơêm' : 'Êm ái' },
    { id: 'mechanical', label: isEde ? 'Cơ học' : 'Cơ học' },
    { id: 'off', label: isEde ? 'Phŭi' : 'Tắt' },
  ];

  const activeTheme = KEYBOARD_THEMES[settings.theme] ?? KEYBOARD_THEMES.light;

  return (
    <div className="flex flex-col gap-3.5">
      {/* System setup card */}
      {section === 'settings' &&
        (onEnableSystemSettings || onSetDefaultKeyboard || onReplayOnboarding) && (
          <div className="op-card-premium px-[18px] py-2 divide-y rounded-[28px]" style={{ borderColor: canvas }}>
            <button
              type="button"
              onClick={onEnableSystemSettings ?? onReplayOnboarding}
              className="w-full min-h-[60px] py-2.5 flex items-center justify-between gap-3 text-left transition-transform active:scale-[0.99]"
            >
              <div className="flex items-center gap-3.5 min-w-0">
                <span
                  aria-hidden="true"
                  className="w-[22px] h-[22px] rounded-full shrink-0"
                  style={{
                    backgroundColor: systemEnabled ? cyan : tickOff,
                    boxShadow: systemEnabled
                      ? `0 2px 8px -2px ${cyan}99, inset 0 1px 1px rgba(255,255,255,0.5)`
                      : 'none',
                  }}
                />
                <div className="min-w-0">
                  <div className="text-[15.5px] font-semibold leading-tight truncate">
                    {s.setupSystemTitle}
                  </div>
                  <div
                    className="text-[12.5px] leading-snug mt-0.5 truncate"
                    style={{ color: secondary }}
                  >
                    {systemEnabled ? s.setupSystemOn : s.setupSystemOff}
                  </div>
                </div>
              </div>
              <ChevronRight className="w-5 h-5 shrink-0" style={{ color: secondary }} />
            </button>

            <button
              type="button"
              onClick={onSetDefaultKeyboard ?? onReplayOnboarding}
              className="w-full min-h-[60px] py-2.5 flex items-center justify-between gap-3 text-left transition-transform active:scale-[0.99]"
              style={{ borderColor: canvas }}
            >
              <div className="flex items-center gap-3.5 min-w-0">
                <span
                  aria-hidden="true"
                  className="w-[22px] h-[22px] rounded-full shrink-0"
                  style={{
                    backgroundColor: isDefaultKeyboard ? magenta : tickOff,
                    boxShadow: isDefaultKeyboard
                      ? `0 2px 8px -2px ${magenta}99, inset 0 1px 1px rgba(255,255,255,0.5)`
                      : 'none',
                  }}
                />
                <div className="min-w-0">
                  <div className="text-[15.5px] font-semibold leading-tight truncate">
                    {s.setupBaseTitle}
                  </div>
                  <div
                    className="text-[12.5px] leading-snug mt-0.5 truncate"
                    style={{ color: secondary }}
                  >
                    {isDefaultKeyboard
                      ? s.setupBaseOn
                      : systemEnabled
                        ? s.setupBaseReady
                        : s.setupBaseNeedFirst}
                  </div>
                </div>
              </div>
              <ChevronRight className="w-5 h-5 shrink-0" style={{ color: secondary }} />
            </button>
          </div>
        )}

      {/* Themes & Visual Studio view */}
      {showThemes && (
        <>
          {/* Live Preview Studio Card (floats/pins at top while scrolling) */}
          <div className="sticky top-2.5 z-30">
            <div
              className="op-card-premium p-[18px] flex flex-col gap-3.5 rounded-[28px]"
              style={{
                background: 'rgba(255, 255, 255, 0.96)',
                boxShadow:
                  'inset 0 1px 0 rgba(255, 255, 255, 1), 0 0 0 1px rgba(20, 20, 26, 0.055), 0 22px 46px -18px rgba(20, 20, 26, 0.24), 0 6px 16px -6px rgba(20, 20, 26, 0.09)',
              }}
            >
              <div className="flex items-center justify-between gap-2">
                <div className="flex items-center gap-2 min-w-0">
                  <Sparkles className="w-4 h-4 shrink-0" style={{ color: ink }} />
                  <h3 className="text-[16.5px] font-bold truncate">{s.themePreviewTitle}</h3>
                </div>
                <span
                  className="px-2.5 py-1 rounded-full text-[11px] font-semibold shrink-0"
                  style={{
                    backgroundColor: 'rgba(20, 20, 26, 0.06)',
                    color: ink,
                  }}
                >
                  {activeTheme.name}
                </span>
              </div>
              <MiniKeyboardPreview settings={settings} />
            </div>
          </div>

          {/* Theme Gallery Card with Filter */}
          <div className="op-card-premium p-[18px] flex flex-col gap-3.5 rounded-[28px]">
            <div className="flex items-center justify-between gap-3">
              <h3 className="text-[16.5px] font-bold">{s.themeColorTitle}</h3>
              <span className="text-[11.5px] font-semibold tabular-nums" style={{ color: secondary }}>
                {filteredThemeIds.length} / {THEME_IDS.length}
              </span>
            </div>

            <SegmentedControl<ThemeFilter>
              value={themeFilter}
              onChange={setThemeFilter}
              options={[
                { id: 'all', label: isEde ? 'Abih' : 'Tất cả' },
                { id: 'light', label: isEde ? 'Hri' : 'Sáng' },
                { id: 'dark', label: isEde ? 'Mlam' : 'Tối' },
              ]}
            />

            <div className="grid grid-cols-2 sm:grid-cols-5 gap-2.5">
              {filteredThemeIds.map((id) => {
                const t = KEYBOARD_THEMES[id];
                const active = settings.theme === id;
                return (
                  <button
                    key={id}
                    type="button"
                    onClick={() => onChange({ theme: id })}
                    className="flex flex-col items-center gap-1.5 group transition-transform active:scale-[0.96]"
                  >
                    <span
                      className="w-full p-[3px] rounded-[18px] transition-all duration-150"
                      style={{
                        border: active ? `2px solid ${ink}` : '2px solid rgba(20,20,26,0.06)',
                        boxShadow: active
                          ? '0 8px 18px -8px rgba(20, 20, 26, 0.28)'
                          : 'none',
                      }}
                    >
                      <span
                        className="relative w-full h-[64px] rounded-[13px] p-2 flex flex-col justify-between overflow-hidden"
                        style={{ backgroundColor: t.boardBg }}
                      >
                        {/* Mini keycap rows */}
                        <span className="flex gap-1 w-full">
                          <span className="flex-1 h-3 rounded-[3px]" style={{ backgroundColor: t.keyBg }} />
                          <span className="flex-1 h-3 rounded-[3px]" style={{ backgroundColor: t.keyBg }} />
                          <span className="flex-1 h-3 rounded-[3px]" style={{ backgroundColor: t.keyBg }} />
                        </span>
                        <span className="flex items-center gap-1 w-full">
                          <span
                            className="flex-1 h-3 rounded-[3px]"
                            style={{ backgroundColor: t.spaceBg }}
                          />
                          <span
                            className="w-5 h-3 rounded-[3px]"
                            style={{ backgroundColor: t.accentBg }}
                          />
                        </span>
                        {active && (
                          <span
                            className="absolute top-1.5 right-1.5 w-4 h-4 rounded-full flex items-center justify-center shadow-sm"
                            style={{
                              backgroundColor: t.isDark ? '#FFFFFF' : ink,
                              color: t.isDark ? ink : '#FFFFFF',
                            }}
                          >
                            <Check className="w-2.5 h-2.5" strokeWidth={3.5} />
                          </span>
                        )}
                      </span>
                    </span>
                    <span
                      className="text-[12px] truncate max-w-full"
                      style={{
                        color: active ? ink : secondary,
                        fontWeight: active ? 700 : 500,
                      }}
                    >
                      {t.name}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Accent Color Discs */}
          <div className="op-card-premium p-[18px] flex flex-col gap-3 rounded-[28px]">
            <div className="flex items-center justify-between gap-2">
              <h3 className="text-[16.5px] font-bold">
                {isEde ? 'Màu nhấn' : 'Màu nhấn phím'}
              </h3>
              <span className="text-[12px] font-medium" style={{ color: secondary }}>
                {ACCENT_PRESETS.find((p) => p.id === (settings.accentColorId ?? 'auto'))?.label}
              </span>
            </div>
            <div className="grid grid-cols-4 sm:grid-cols-8 gap-2.5 pt-0.5">
              {ACCENT_PRESETS.map((preset) => {
                const active = (settings.accentColorId ?? 'auto') === preset.id;
                return (
                  <button
                    key={preset.id}
                    type="button"
                    onClick={() => onChange({ accentColorId: preset.id as KeyboardAccentId })}
                    className="flex flex-col items-center gap-1.5 transition-transform active:scale-[0.92]"
                    title={preset.label}
                  >
                    <span
                      className="w-10 h-10 rounded-full p-[3px] flex items-center justify-center transition-all"
                      style={{
                        border: active ? `2px solid ${ink}` : '2px solid transparent',
                      }}
                    >
                      <span
                        className="w-full h-full rounded-full flex items-center justify-center"
                        style={{
                          background: preset.swatch,
                          boxShadow:
                            'inset 0 1.5px 2px rgba(255,255,255,0.45), 0 3px 8px -2px rgba(20,20,26,0.22)',
                        }}
                      >
                        {active && (
                          <Check
                            className="w-3.5 h-3.5"
                            strokeWidth={3.2}
                            style={{
                              color: preset.id === 'yellow' ? ink : '#FFFFFF',
                            }}
                          />
                        )}
                      </span>
                    </span>
                    <span
                      className="text-[10.5px] truncate max-w-full"
                      style={{
                        color: active ? ink : secondary,
                        fontWeight: active ? 700 : 500,
                      }}
                    >
                      {preset.label}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Key Style Visual Cards */}
          <div className="op-card-premium p-[18px] flex flex-col gap-3 rounded-[28px]">
            <h3 className="text-[16.5px] font-bold">{s.keyStyleTitle}</h3>
            <div className="grid grid-cols-3 gap-2">
              {keyStyleOptions.map((opt) => {
                const active = settings.keyStyle === opt.id;
                return (
                  <button
                    key={opt.id}
                    type="button"
                    onClick={() => onChange({ keyStyle: opt.id })}
                    className="p-2.5 rounded-[18px] flex flex-col items-center gap-2 text-center transition-all active:scale-[0.96]"
                    style={{
                      backgroundColor: active ? ink : 'rgba(20, 20, 26, 0.04)',
                      color: active ? '#FFFFFF' : ink,
                      boxShadow: active
                        ? '0 10px 22px -10px rgba(20, 20, 26, 0.45)'
                        : 'inset 0 0 0 1px rgba(20,20,26,0.04)',
                    }}
                  >
                    <span className="flex items-center justify-center gap-1 pt-1">
                      {['A', 'B'].map((ch) => (
                        <span
                          key={ch}
                          className="w-6 h-7 flex items-center justify-center text-[11px] font-semibold"
                          style={{
                            borderRadius: opt.r,
                            backgroundColor: active ? 'rgba(255,255,255,0.16)' : '#FFFFFF',
                            color: active ? '#FFFFFF' : ink,
                            border:
                              opt.id === 'iphone'
                                ? active
                                  ? '1px solid rgba(255,255,255,0.35)'
                                  : '1px solid rgba(20,20,26,0.16)'
                                : '1px solid rgba(20,20,26,0.06)',
                            boxShadow:
                              opt.id === 'gboard'
                                ? 'none'
                                : '0 1.5px 0 rgba(20,20,26,0.2)',
                          }}
                        >
                          {ch}
                        </span>
                      ))}
                    </span>
                    <span className="text-[12px] font-bold leading-tight truncate max-w-full">
                      {opt.label.replace(/^Style\s+/i, '')}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Proportions, Shape & Sound Studio Card */}
          <div className="op-card-premium p-[18px] flex flex-col gap-4 rounded-[28px]">
            <h3 className="text-[16.5px] font-bold">
              {isEde ? 'Kích thước & Âm thanh' : 'Hình dáng & Tỷ lệ phím'}
            </h3>

            <div className="flex flex-col gap-2">
              <SectionEyebrow>{isEde ? 'Dlông bàn phím' : 'Chiều cao bàn phím'}</SectionEyebrow>
              <SegmentedControl
                options={heightOptions}
                value={settings.heightPreset}
                onChange={(heightPreset) => onChange({ heightPreset })}
              />
            </div>

            <div className="flex flex-col gap-2">
              <SectionEyebrow>{isEde ? 'Bo góc phím' : 'Độ bo góc phím'}</SectionEyebrow>
              <SegmentedControl
                options={radiusOptions}
                value={settings.cornerRadiusPreset ?? 'rounded'}
                onChange={(cornerRadiusPreset) => onChange({ cornerRadiusPreset })}
              />
            </div>

            <div className="flex flex-col gap-2">
              <SectionEyebrow>{isEde ? 'Khoảng cách' : 'Khoảng cách giữa phím'}</SectionEyebrow>
              <SegmentedControl
                options={gapOptions}
                value={settings.keyGapPreset ?? 'normal'}
                onChange={(keyGapPreset) => onChange({ keyGapPreset })}
              />
            </div>

            <div className="flex flex-col gap-2">
              <SectionEyebrow>{isEde ? 'Prŏng chữ' : 'Cỡ chữ trên phím'}</SectionEyebrow>
              <SegmentedControl
                options={fontScaleOptions}
                value={settings.keyFontScale ?? 'normal'}
                onChange={(keyFontScale) => onChange({ keyFontScale })}
              />
            </div>

            <div className="flex flex-col gap-2">
              <div className="flex items-center justify-between px-1">
                <SectionEyebrow>{isEde ? 'Âm thanh phím' : 'Âm thanh gõ phím'}</SectionEyebrow>
                {settings.soundPreset === 'off' ? (
                  <VolumeX className="w-3.5 h-3.5" style={{ color: secondary }} />
                ) : (
                  <Volume2 className="w-3.5 h-3.5" style={{ color: ink }} />
                )}
              </div>
              <SegmentedControl
                options={soundOptions}
                value={settings.soundPreset}
                onChange={(soundPreset) => {
                  onChange({ soundPreset });
                  if (soundPreset !== 'off') {
                    playKeyFeedback('char', soundPreset, false);
                  }
                }}
              />
            </div>
          </div>

          {/* Visual Details & Effects Card */}
          <div
            className="op-card-premium px-[18px] py-2 divide-y rounded-[28px]"
            style={{ borderColor: canvas }}
          >
            <SettingRow
              dotColor={cyan}
              label={isEde ? 'Hiện ký tự phụ' : 'Gợi ý phụ trên phím'}
              description={isEde ? 'Số & ký tự Êđê ở góc phím' : 'Số & ký tự Êđê nhỏ ở góc trên phím'}
              checked={settings.showKeyHints ?? true}
              onToggle={() => onChange({ showKeyHints: !(settings.showKeyHints ?? true) })}
            />
            <SettingRow
              dotColor={magenta}
              label={isEde ? 'Độ nổi 3D' : 'Bóng đổ & độ nổi 3D'}
              description={isEde ? 'Tạo cảm giác phím nổi' : 'Hiệu ứng chiều sâu tinh tế cho từng phím'}
              checked={settings.keyElevation ?? true}
              onToggle={() => onChange({ keyElevation: !(settings.keyElevation ?? true) })}
            />
            <SettingRow
              dotColor={yellow}
              label={s.settingKeyBorders}
              description={s.settingKeyBordersDesc}
              checked={settings.showKeyBorders}
              onToggle={() => onChange({ showKeyBorders: !settings.showKeyBorders })}
            />
            <SettingRow
              dotColor={ink}
              label={isEde ? 'Nhãn dấu cách' : 'Tên ngôn ngữ trên dấu cách'}
              description={isEde ? 'Ẩn để tối giản hơn' : 'Tắt để dùng thanh gạch tối giản'}
              checked={settings.showSpaceLabel ?? true}
              onToggle={() => onChange({ showSpaceLabel: !(settings.showSpaceLabel ?? true) })}
            />
            <SettingRow
              dotColor={cyan}
              label={s.settingKeyPopup}
              description={s.settingKeyPopupDesc}
              checked={settings.showKeyPopup}
              onToggle={() => onChange({ showKeyPopup: !settings.showKeyPopup })}
            />
          </div>

          {/* Reset appearance button */}
          <button
            type="button"
            onClick={onReset}
            className="op-card-premium h-12 px-5 rounded-full flex items-center justify-center gap-2 text-[13.5px] font-semibold transition-transform active:scale-[0.97]"
            style={{ color: ink }}
          >
            <RotateCcw className="w-4 h-4" />
            <span>{isEde ? 'Đặt lại giao diện' : 'Đặt lại giao diện mặc định'}</span>
          </button>
        </>
      )}

      {/* Full Settings cards */}
      {showSettings && (
        <>
          {/* Display language selector (Tiếng Việt / Klei Êđê) */}
          <div className="op-card-premium px-[18px] py-3.5 flex flex-col gap-1 rounded-[28px]">
            <h3 className="text-[16.5px] font-bold pb-1">{s.displayLangTitle}</h3>
            <div className="flex flex-col divide-y" style={{ borderColor: canvas }}>
              {APP_LANGUAGES.map((lang) => {
                const active = settings.appLanguage === lang;
                const dotColor = lang === 'ede' ? cyan : magenta;
                return (
                  <button
                    key={lang}
                    type="button"
                    onClick={() => onChange({ appLanguage: lang })}
                    className="w-full min-h-[52px] py-2.5 flex items-center justify-between gap-3 text-left transition-transform active:scale-[0.99]"
                    style={{ borderColor: canvas }}
                  >
                    <div className="flex items-center gap-3.5 min-w-0">
                      <span
                        aria-hidden="true"
                        className="w-[22px] h-[22px] rounded-full shrink-0"
                        style={{
                          backgroundColor: active ? dotColor : canvas,
                          boxShadow: active
                            ? `0 2px 8px -2px ${dotColor}99, inset 0 1px 1px rgba(255,255,255,0.45)`
                            : 'inset 0 1px 2px rgba(20,20,26,0.08)',
                        }}
                      />
                      <span className="text-[15.5px] font-semibold truncate">
                        {lang === 'ede' ? s.displayLangEde : s.displayLangVi}
                      </span>
                    </div>
                    <span
                      className="text-[12.5px] font-semibold shrink-0"
                      style={{ color: active ? ink : secondary }}
                    >
                      {active ? s.displayLangUsing : s.displayLangPick}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Keyboard / Input mode picker with Êđê locked as default */}
          <div className="op-card-premium px-[18px] py-3.5 flex flex-col gap-1 rounded-[28px]">
            <h3 className="text-[16.5px] font-bold pb-1">{s.chooseKeyboardTitle}</h3>
            <div className="flex flex-col divide-y" style={{ borderColor: canvas }}>
              {ALL_INPUT_MODES.map((mode) => {
                const isDefaultMode = mode === 'ede';
                const checked = isDefaultMode || settings.enabledInputModes.includes(mode);
                const dotColor = mode === 'ede' ? cyan : mode === 'en' ? yellow : magenta;
                const toggleMode = () => {
                  if (isDefaultMode) return;
                  const nextModes = checked
                    ? settings.enabledInputModes.filter((m) => m !== mode)
                    : Array.from(new Set<InputMode>(['ede', ...settings.enabledInputModes, mode]));
                  const safeModes: InputMode[] = ['ede', ...nextModes.filter((m) => m !== 'ede')];
                  const nextActive = safeModes.includes(settings.inputMode)
                    ? settings.inputMode
                    : 'ede';
                  onChange({ enabledInputModes: safeModes, inputMode: nextActive });
                };
                return (
                  <button
                    key={mode}
                    type="button"
                    onClick={toggleMode}
                    disabled={isDefaultMode}
                    className="w-full min-h-[54px] py-2.5 flex items-center justify-between gap-3 text-left disabled:cursor-default transition-transform active:scale-[0.99]"
                    style={{ borderColor: canvas }}
                  >
                    <div className="flex items-center gap-3.5 min-w-0">
                      <span
                        aria-hidden="true"
                        className="w-[22px] h-[22px] rounded-full shrink-0"
                        style={{
                          backgroundColor: checked ? dotColor : canvas,
                          boxShadow: checked
                            ? `0 2px 8px -2px ${dotColor}99, inset 0 1px 1px rgba(255,255,255,0.45)`
                            : 'inset 0 1px 2px rgba(20,20,26,0.08)',
                        }}
                      />
                      <span className="text-[15.5px] font-semibold leading-tight truncate">
                        {INPUT_MODE_META[mode].label}
                      </span>
                    </div>
                    <span
                      aria-hidden="true"
                      className="w-6 h-6 rounded-full flex items-center justify-center shrink-0 transition-colors"
                      style={{
                        backgroundColor: checked ? ink : 'transparent',
                        border: checked ? `2px solid ${ink}` : `2px solid ${tickOff}`,
                        color: OFFSET_POPPY.colors.onInk,
                        opacity: isDefaultMode ? 0.72 : 1,
                      }}
                    >
                      {checked && <Check className="w-3.5 h-3.5" strokeWidth={3} />}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Toggle list with 22px process-ink dots */}
          <div
            className="op-card-premium px-[18px] py-2 divide-y rounded-[28px]"
            style={{ borderColor: canvas }}
          >
            <SettingRow
              dotColor={cyan}
              label={s.settingNumberRow}
              description={s.settingNumberRowDesc}
              checked={settings.showNumberRow}
              onToggle={() => onChange({ showNumberRow: !settings.showNumberRow })}
            />
            <SettingRow
              dotColor={yellow}
              label={s.settingEdeBar}
              description={s.settingEdeBarDesc}
              checked={settings.showEdeQuickBar}
              onToggle={() => onChange({ showEdeQuickBar: !settings.showEdeQuickBar })}
            />
            <SettingRow
              dotColor={magenta}
              label={s.settingKeyBorders}
              description={s.settingKeyBordersDesc}
              checked={settings.showKeyBorders}
              onToggle={() => onChange({ showKeyBorders: !settings.showKeyBorders })}
            />
            <SettingRow
              dotColor={yellow}
              label={s.settingKeyPopup}
              description={s.settingKeyPopupDesc}
              checked={settings.showKeyPopup}
              onToggle={() => onChange({ showKeyPopup: !settings.showKeyPopup })}
            />
            <SettingRow
              dotColor={magenta}
              label={s.settingGlide}
              description={s.settingGlideDesc}
              checked={settings.glideTyping}
              onToggle={() => onChange({ glideTyping: !settings.glideTyping })}
            />
            <SettingRow
              dotColor={cyan}
              label={s.settingSuggestions}
              description={s.settingSuggestionsDesc}
              checked={settings.showSuggestions}
              onToggle={() => onChange({ showSuggestions: !settings.showSuggestions })}
            />
            <SettingRow
              dotColor={ink}
              label={s.settingVibrate}
              description={s.settingVibrateDesc}
              checked={settings.vibrate}
              onToggle={() => onChange({ vibrate: !settings.vibrate })}
            />
            <SettingRow
              dotColor={yellow}
              label={s.settingDoubleSpace}
              description={s.settingDoubleSpaceDesc}
              checked={settings.doubleSpacePeriod}
              onToggle={() => onChange({ doubleSpacePeriod: !settings.doubleSpacePeriod })}
            />
          </div>

          <div
            className="op-card-premium px-[18px] py-2 divide-y rounded-[28px]"
            style={{ borderColor: canvas }}
          >
            <div className="min-h-[52px] py-2.5 flex items-center justify-between gap-3">
              <span className="text-[15.5px] font-semibold">{s.versionLabel}</span>
              <span className="text-[14px] font-medium tabular-nums" style={{ color: secondary }}>
                1.0.0
              </span>
            </div>
            <div className="min-h-[52px] py-2.5 flex items-center justify-between gap-3">
              <span className="text-[15.5px] font-semibold shrink-0">{s.developerLabel}</span>
              <span
                className="text-[14px] font-medium text-right truncate"
                style={{ color: secondary }}
              >
                Jeremy S.M Hendrawan
              </span>
            </div>
          </div>
        </>
      )}
    </div>
  );
};
