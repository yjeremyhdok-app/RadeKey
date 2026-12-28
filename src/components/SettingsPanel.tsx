import React from 'react';
import { Check, ChevronRight } from 'lucide-react';
import {
  AppLanguage,
  INPUT_MODE_META,
  InputMode,
  KEYBOARD_THEMES,
  KeyboardSettings,
  KeyboardThemeId,
  KeyVisualStyle,
} from '../types/keyboard';
import { OFFSET_POPPY } from '../theme/offsetPoppy';
import { getAppStrings } from '../i18n/appStrings';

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

const THEME_IDS: KeyboardThemeId[] = ['light', 'dark', 'ocean', 'forest', 'clay', 'amoled'];
const ALL_INPUT_MODES: InputMode[] = ['ede', 'vi-telex', 'vi-vni', 'en'];
const APP_LANGUAGES: AppLanguage[] = ['vi', 'ede'];

const { canvas, card, ink, secondary, tickOff, cyan, magenta, yellow } = OFFSET_POPPY.colors;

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
    className="w-full min-h-[54px] py-2.5 flex items-center justify-between gap-3 text-left"
  >
    <div className="flex items-center gap-3.5 min-w-0">
      <span
        aria-hidden="true"
        className="w-[22px] h-[22px] rounded-full shrink-0"
        style={{ backgroundColor: checked ? dotColor : canvas }}
      />
      <div className="min-w-0">
        <div className="text-[16px] font-medium leading-tight truncate">{label}</div>
        {description && (
          <div className="text-[12.5px] leading-snug mt-0.5 truncate" style={{ color: secondary }}>
            {description}
          </div>
        )}
      </div>
    </div>
    <span
      aria-hidden="true"
      className="relative w-11 h-6 rounded-full shrink-0 transition-colors"
      style={{ backgroundColor: checked ? ink : canvas }}
    >
      <span
        className={`absolute top-1 left-1 w-4 h-4 rounded-full transition-transform duration-150 ${
          checked ? 'translate-x-5 bg-white' : 'translate-x-0 bg-[#B4B8C4]'
        }`}
      />
    </span>
  </button>
);

const MiniKeyboardPreview: React.FC<{
  themeId: KeyboardThemeId;
  keyStyle: KeyVisualStyle;
  showBorders: boolean;
}> = ({ themeId, keyStyle, showBorders }) => {
  const t = KEYBOARD_THEMES[themeId];
  const radius = keyStyle === 'iphone' ? '4px' : keyStyle === 'gboard' ? '8px' : '6px';
  const border = showBorders || keyStyle === 'iphone' ? `1px solid ${t.keyBorder}` : 'none';
  const rows = [
    ['Q', 'W', 'E', 'R', 'T', 'Y', 'U', 'I', 'O', 'P'],
    ['A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L'],
    ['Z', 'X', 'C', 'V', 'B', 'N', 'M'],
  ];

  return (
    <div
      className="p-3 flex flex-col gap-1.5"
      style={{
        backgroundColor: t.boardBg,
        borderRadius: OFFSET_POPPY.radii.galleryImage,
      }}
    >
      {rows.map((row, rIdx) => (
        <div
          key={rIdx}
          className={`flex items-center justify-center gap-1 ${rIdx === 1 ? 'px-3' : rIdx === 2 ? 'px-7' : ''}`}
        >
          {row.map((ch) => (
            <span
              key={ch}
              className="flex-1 h-7 flex items-center justify-center text-[11px] font-medium"
              style={{
                backgroundColor: t.keyBg,
                color: t.keyText,
                borderRadius: radius,
                border,
              }}
            >
              {ch}
            </span>
          ))}
        </div>
      ))}
      <div className="flex items-center gap-1.5 pt-0.5">
        <span
          className="w-12 h-6 flex items-center justify-center text-[10px] font-medium rounded-full"
          style={{ backgroundColor: t.fnKeyBg, color: t.fnKeyText }}
        >
          ?123
        </span>
        <span
          className="flex-1 h-6 flex items-center justify-center text-[10px] rounded-full"
          style={{ backgroundColor: t.spaceBg, color: t.keyHintText, border }}
        >
          RadeKey · Êđê
        </span>
        <span
          className="w-12 h-6 flex items-center justify-center text-[10px] font-semibold rounded-full"
          style={{ backgroundColor: t.accentBg, color: t.accentText }}
        >
          Gửi
        </span>
      </div>
    </div>
  );
};

export const SettingsPanel: React.FC<SettingsPanelProps> = ({
  settings,
  onChange,
  section = 'all',
  systemEnabled,
  isDefaultKeyboard,
  onReplayOnboarding,
  onEnableSystemSettings,
  onSetDefaultKeyboard,
  onGoToTest,
}) => {
  const s = getAppStrings(settings.appLanguage);
  const showSettings = section === 'all' || section === 'settings';
  const showThemes = section === 'all' || section === 'themes';

  const keyStyleOptions: { id: KeyVisualStyle; label: string; desc: string }[] = [
    { id: 'hybrid', label: s.keyStyleHybrid, desc: s.keyStyleHybridDesc },
    { id: 'gboard', label: s.keyStyleGboard, desc: s.keyStyleGboardDesc },
    { id: 'iphone', label: s.keyStyleIphone, desc: s.keyStyleIphoneDesc },
  ];

  return (
    <div className="flex flex-col gap-3.5">
      {/* System setup card */}
      {section === 'settings' && (onEnableSystemSettings || onSetDefaultKeyboard || onReplayOnboarding) && (
        <div
          className="px-[18px] py-2 divide-y"
          style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
        >
          <button
            type="button"
            onClick={onEnableSystemSettings ?? onReplayOnboarding}
            className="w-full min-h-[58px] py-2.5 flex items-center justify-between gap-3 text-left transition-opacity active:opacity-75"
          >
            <div className="flex items-center gap-3.5 min-w-0">
              <span
                aria-hidden="true"
                className="w-[22px] h-[22px] rounded-full shrink-0"
                style={{ backgroundColor: systemEnabled ? cyan : tickOff }}
              />
              <div className="min-w-0">
                <div className="text-[16px] font-medium leading-tight truncate">
                  {s.setupSystemTitle}
                </div>
                <div className="text-[12.5px] leading-snug mt-0.5 truncate" style={{ color: secondary }}>
                  {systemEnabled ? s.setupSystemOn : s.setupSystemOff}
                </div>
              </div>
            </div>
            <ChevronRight className="w-5 h-5 shrink-0" style={{ color: secondary }} />
          </button>

          <button
            type="button"
            onClick={onSetDefaultKeyboard ?? onReplayOnboarding}
            className="w-full min-h-[58px] py-2.5 flex items-center justify-between gap-3 text-left transition-opacity active:opacity-75"
          >
            <div className="flex items-center gap-3.5 min-w-0">
              <span
                aria-hidden="true"
                className="w-[22px] h-[22px] rounded-full shrink-0"
                style={{ backgroundColor: isDefaultKeyboard ? magenta : tickOff }}
              />
              <div className="min-w-0">
                <div className="text-[16px] font-medium leading-tight truncate">
                  {s.setupBaseTitle}
                </div>
                <div className="text-[12.5px] leading-snug mt-0.5 truncate" style={{ color: secondary }}>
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

      {/* Themes view */}
      {showThemes && (
        <>
          <div
            className="p-[18px] flex flex-col gap-3.5"
            style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
          >
            <div className="flex items-baseline justify-between">
              <h3 className="text-[17px] font-semibold">{s.themePreviewTitle}</h3>
              <span className="text-[12px] font-medium" style={{ color: secondary }}>
                {KEYBOARD_THEMES[settings.theme].name}
              </span>
            </div>
            <MiniKeyboardPreview
              themeId={settings.theme}
              keyStyle={settings.keyStyle}
              showBorders={settings.showKeyBorders}
            />
          </div>

          <div
            className="p-[18px] flex flex-col gap-3.5"
            style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
          >
            <h3 className="text-[17px] font-semibold">{s.themeColorTitle}</h3>
            <div className="grid grid-cols-3 sm:grid-cols-6 gap-[9px]">
              {THEME_IDS.map((id) => {
                const t = KEYBOARD_THEMES[id];
                const active = settings.theme === id;
                return (
                  <button
                    key={id}
                    type="button"
                    onClick={() => onChange({ theme: id })}
                    className="flex flex-col items-center gap-1.5 group"
                  >
                    <span
                      className="w-full h-[58px] p-[3px] flex items-center justify-center transition-all"
                      style={{
                        borderRadius: OFFSET_POPPY.radii.thumbRing,
                        border: active ? `2.5px solid ${ink}` : '2.5px solid transparent',
                      }}
                    >
                      <span
                        className="w-full h-full flex items-center justify-center"
                        style={{
                          borderRadius: OFFSET_POPPY.radii.thumb,
                          backgroundColor: t.boardBg,
                        }}
                      >
                        <span
                          className="w-6 h-4 rounded-[4px]"
                          style={{ backgroundColor: t.keyBg }}
                        />
                      </span>
                    </span>
                    <span
                      className="text-[12px] truncate max-w-full"
                      style={{
                        color: active ? ink : secondary,
                        fontWeight: active ? 700 : 500,
                      }}
                    >
                      {t.name.split(' ')[0]}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>

          <div
            className="p-[18px] flex flex-col gap-3"
            style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
          >
            <h3 className="text-[17px] font-semibold">{s.keyStyleTitle}</h3>
            <div className="flex flex-col divide-y" style={{ borderColor: canvas }}>
              {keyStyleOptions.map((opt, idx) => {
                const active = settings.keyStyle === opt.id;
                const dot = idx === 0 ? cyan : idx === 1 ? magenta : yellow;
                return (
                  <button
                    key={opt.id}
                    type="button"
                    onClick={() => onChange({ keyStyle: opt.id })}
                    className="w-full min-h-[54px] py-2.5 flex items-center justify-between gap-3 text-left"
                    style={{ borderColor: canvas }}
                  >
                    <div className="flex items-center gap-3.5 min-w-0">
                      <span
                        className="w-[22px] h-[22px] rounded-full shrink-0"
                        style={{ backgroundColor: active ? dot : canvas }}
                      />
                      <div className="min-w-0">
                        <div className="text-[16px] font-medium truncate">{opt.label}</div>
                        <div className="text-[12.5px] truncate" style={{ color: secondary }}>
                          {opt.desc}
                        </div>
                      </div>
                    </div>
                    <span
                      className="text-[13px] font-semibold shrink-0"
                      style={{ color: active ? ink : secondary }}
                    >
                      {active ? s.displayLangUsing : s.displayLangPick}
                    </span>
                  </button>
                );
              })}
            </div>
          </div>
          {onGoToTest && (
            <button
              type="button"
              onClick={onGoToTest}
              className="w-full h-[56px] rounded-full text-[16px] font-semibold transition-transform active:scale-[0.985]"
              style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
            >
              {s.applyAndTest}
            </button>
          )}
        </>
      )}

      {/* Full Settings cards */}
      {showSettings && (
        <>
          {/* Display language selector (Tiếng Việt / Klei Êđê) */}
          <div
            className="px-[18px] py-3 flex flex-col gap-1"
            style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
          >
            <h3 className="text-[17px] font-semibold pb-1">{s.displayLangTitle}</h3>
            <div className="flex flex-col divide-y" style={{ borderColor: canvas }}>
              {APP_LANGUAGES.map((lang) => {
                const active = settings.appLanguage === lang;
                const dotColor = lang === 'ede' ? cyan : magenta;
                return (
                  <button
                    key={lang}
                    type="button"
                    onClick={() => onChange({ appLanguage: lang })}
                    className="w-full min-h-[52px] py-2.5 flex items-center justify-between gap-3 text-left"
                    style={{ borderColor: canvas }}
                  >
                    <div className="flex items-center gap-3.5 min-w-0">
                      <span
                        aria-hidden="true"
                        className="w-[22px] h-[22px] rounded-full shrink-0"
                        style={{ backgroundColor: active ? dotColor : canvas }}
                      />
                      <span className="text-[16px] font-medium truncate">
                        {lang === 'ede' ? s.displayLangEde : s.displayLangVi}
                      </span>
                    </div>
                    <span
                      className="text-[13px] font-semibold shrink-0"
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
          <div
            className="px-[18px] py-3 flex flex-col gap-1"
            style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
          >
            <h3 className="text-[17px] font-semibold pb-1">{s.chooseKeyboardTitle}</h3>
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
                    className="w-full min-h-[54px] py-2.5 flex items-center justify-between gap-3 text-left disabled:cursor-default"
                    style={{ borderColor: canvas }}
                  >
                    <div className="flex items-center gap-3.5 min-w-0">
                      <span
                        aria-hidden="true"
                        className="w-[22px] h-[22px] rounded-full shrink-0"
                        style={{ backgroundColor: checked ? dotColor : canvas }}
                      />
                      <div className="min-w-0">
                        <div className="text-[16px] font-medium leading-tight truncate">
                          {INPUT_MODE_META[mode].label}
                        </div>
                        <div className="text-[12.5px] leading-snug mt-0.5 truncate" style={{ color: secondary }}>
                          {isDefaultMode
                            ? s.modeDefaultLocked
                            : checked
                              ? s.modeEnabledDesc
                              : s.modeDisabledDesc}
                        </div>
                      </div>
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
            className="px-[18px] py-2 divide-y"
            style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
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
            className="px-[18px] py-2 divide-y"
            style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
          >
            <div className="min-h-[52px] py-2.5 flex items-center justify-between gap-3">
              <span className="text-[15.5px] font-medium">{s.versionLabel}</span>
              <span className="text-[14.5px] font-medium tabular-nums" style={{ color: secondary }}>
                1.0.0
              </span>
            </div>
            <div className="min-h-[52px] py-2.5 flex items-center justify-between gap-3">
              <span className="text-[15.5px] font-medium shrink-0">{s.developerLabel}</span>
              <span className="text-[14.5px] font-medium text-right truncate" style={{ color: secondary }}>
                Jeremy S.M Hendrawan
              </span>
            </div>
          </div>
        </>
      )}
    </div>
  );
};
