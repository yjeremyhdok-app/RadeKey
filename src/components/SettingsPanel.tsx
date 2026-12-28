import React from 'react';
import { ChevronRight, RotateCcw } from 'lucide-react';
import {
  INPUT_MODE_META,
  InputMode,
  KEYBOARD_THEMES,
  KeyboardSettings,
  KeyboardThemeId,
  KeyVisualStyle,
} from '../types/keyboard';
import { OFFSET_POPPY } from '../theme/offsetPoppy';
import { ProofCanvas } from './ProofCanvas';

interface SettingsPanelProps {
  settings: KeyboardSettings;
  onChange: (patch: Partial<KeyboardSettings>) => void;
  onReset: () => void;
  section?: 'all' | 'settings' | 'themes';
  systemEnabled?: boolean;
  isDefaultKeyboard?: boolean;
  onReplayOnboarding?: () => void;
  onGoToTest?: () => void;
}

const INPUT_MODES: { id: InputMode; inkColor: string; label: string }[] = [
  { id: 'ede', inkColor: OFFSET_POPPY.colors.cyan, label: 'Êđê' },
  { id: 'vi-telex', inkColor: OFFSET_POPPY.colors.magenta, label: 'Telex' },
  { id: 'vi-vni', inkColor: OFFSET_POPPY.colors.magenta, label: 'VNI' },
  { id: 'en', inkColor: OFFSET_POPPY.colors.yellow, label: 'EN' },
];

const THEME_IDS: KeyboardThemeId[] = ['light', 'dark', 'ocean', 'forest', 'clay', 'amoled'];

const KEY_STYLE_OPTIONS: { id: KeyVisualStyle; label: string; desc: string }[] = [
  { id: 'hybrid', label: 'Lai iPhone & Google', desc: 'Bo nhẹ, bóng mềm, thanh công cụ gọn' },
  { id: 'gboard', label: 'Google', desc: 'Phẳng, bo tròn kiểu Material You' },
  { id: 'iphone', label: 'iPhone', desc: 'Nổi khối cổ điển, viền mảnh rõ' },
];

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
  onReset,
  section = 'all',
  systemEnabled,
  isDefaultKeyboard,
  onReplayOnboarding,
  onGoToTest,
}) => {
  const showSettings = section === 'all' || section === 'settings';
  const showThemes = section === 'all' || section === 'themes';

  return (
    <div className="flex flex-col gap-3.5">
      {/* System setup card */}
      {section === 'settings' && onReplayOnboarding && (
        <button
          type="button"
          onClick={onReplayOnboarding}
          className="w-full p-[18px] flex items-center justify-between gap-4 text-left transition-transform active:scale-[0.99]"
          style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
        >
          <div className="flex items-center gap-3.5 min-w-0">
            <span
              aria-hidden="true"
              className="w-[22px] h-[22px] rounded-full shrink-0"
              style={{ backgroundColor: systemEnabled && isDefaultKeyboard ? cyan : tickOff }}
            />
            <div className="min-w-0">
              <div className="text-[16px] font-semibold">Bàn phím hệ thống</div>
              <div className="text-[13px] mt-0.5 truncate" style={{ color: secondary }}>
                <span>{systemEnabled ? 'Đã kích hoạt' : 'Chưa kích hoạt'}</span>
                <span aria-hidden="true"> · </span>
                <span>{isDefaultKeyboard ? 'Bàn phím cơ sở' : 'Chưa mặc định'}</span>
              </div>
            </div>
          </div>
          <ChevronRight className="w-5 h-5 shrink-0" style={{ color: secondary }} />
        </button>
      )}

      {/* Themes view */}
      {showThemes && (
        <>
          <ProofCanvas
            glyph="Ƀ"
            height={230}
            interactive
            labelLeft="Bản in thử CMY"
            labelRight="Kéo chấm mực"
          />

          <div
            className="p-[18px] flex flex-col gap-3.5"
            style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
          >
            <div className="flex items-baseline justify-between">
              <h3 className="text-[17px] font-semibold">Xem trước bàn phím</h3>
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
            <h3 className="text-[17px] font-semibold">Màu bàn phím</h3>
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
            <h3 className="text-[17px] font-semibold">Kiểu dáng phím</h3>
            <div className="flex flex-col divide-y" style={{ borderColor: canvas }}>
              {KEY_STYLE_OPTIONS.map((opt, idx) => {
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
                      {active ? 'Đang dùng' : 'Chọn'}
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
              Áp dụng & gõ thử
            </button>
          )}
        </>
      )}

      {/* Full Settings cards */}
      {showSettings && (
        <>
          {/* Language & Input Mode */}
          <div
            className="p-[18px] flex flex-col gap-3.5"
            style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
          >
            <div className="flex items-center justify-between gap-2">
              <h3 className="text-[17px] font-semibold">Ngôn ngữ & kiểu gõ</h3>
              <button
                type="button"
                onClick={onReset}
                className="flex items-center gap-1 text-[12px] font-medium hover:opacity-70 transition-opacity"
                style={{ color: secondary }}
              >
                <RotateCcw className="w-3.5 h-3.5" />
                Mặc định
              </button>
            </div>

            <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
              {INPUT_MODES.map((m) => {
                const active = settings.inputMode === m.id;
                return (
                  <button
                    key={m.id}
                    type="button"
                    onClick={() => onChange({ inputMode: m.id })}
                    className="h-11 px-3 rounded-full text-[14px] font-semibold flex items-center justify-center gap-2 transition-colors whitespace-nowrap"
                    style={{
                      backgroundColor: active ? ink : canvas,
                      color: active ? OFFSET_POPPY.colors.onInk : ink,
                    }}
                  >
                    <span
                      className="w-2.5 h-2.5 rounded-full shrink-0"
                      style={{ backgroundColor: m.inkColor }}
                    />
                    <span>{m.label}</span>
                  </button>
                );
              })}
            </div>

            <p className="text-[12px] leading-relaxed" style={{ color: secondary }}>
              <span>{INPUT_MODE_META[settings.inputMode].label}</span>
              {settings.inputMode === 'ede' && (
                <span className="font-mono">
                  {' · '}bb→ƀ/Ƀ · cc→č/Č · dd→đ/Đ · ee→ê/Ê · oo→ô/Ô · aa→â/Â · ii→ĭ/Ĭ · uu→ŭ/Ŭ · ox→ŏ/Ŏ · ôx→ô̆/Ô̆ · âx→â̆/Â̆ · ow→ơ/Ơ
                </span>
              )}
            </p>
          </div>

          {/* Toggle list with 22px process-ink dots */}
          <div
            className="px-[18px] py-2 divide-y"
            style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
          >
            <SettingRow
              dotColor={cyan}
              label="Hàng phím số"
              description="Luôn hiển thị hàng 1–0 phía trên Q–P"
              checked={settings.showNumberRow}
              onToggle={() => onChange({ showNumberRow: !settings.showNumberRow })}
            />
            <SettingRow
              dotColor={magenta}
              label="Viền phím"
              description="Phân tách rõ ranh giới từng phím"
              checked={settings.showKeyBorders}
              onToggle={() => onChange({ showKeyBorders: !settings.showKeyBorders })}
            />
            <SettingRow
              dotColor={yellow}
              label="Phóng to khi chạm"
              description="Hiện bóng ký tự nổi phía trên phím"
              checked={settings.showKeyPopup}
              onToggle={() => onChange({ showKeyPopup: !settings.showKeyPopup })}
            />
            <SettingRow
              dotColor={magenta}
              label="Vuốt để gõ"
              description="Lướt qua các chữ cái để điền từ"
              checked={settings.glideTyping}
              onToggle={() => onChange({ glideTyping: !settings.glideTyping })}
            />
            <SettingRow
              dotColor={cyan}
              label="Thanh gợi ý từ"
              description="Dự đoán từ ngay phía trên bàn phím"
              checked={settings.showSuggestions}
              onToggle={() => onChange({ showSuggestions: !settings.showSuggestions })}
            />
            <SettingRow
              dotColor={ink}
              label="Rung phản hồi"
              description="Rung nhẹ khi chạm phím trên Android"
              checked={settings.vibrate}
              onToggle={() => onChange({ vibrate: !settings.vibrate })}
            />
            <SettingRow
              dotColor={yellow}
              label="Hai dấu cách thành dấu chấm"
              description="Chạm đúp phím cách để kết thúc câu"
              checked={settings.doubleSpacePeriod}
              onToggle={() => onChange({ doubleSpacePeriod: !settings.doubleSpacePeriod })}
            />
          </div>
        </>
      )}
    </div>
  );
};
