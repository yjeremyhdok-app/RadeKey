import React from 'react';
import { Keyboard } from 'lucide-react';
import { AppLanguage, InputMode } from '../types/keyboard';
import { OFFSET_POPPY } from '../theme/offsetPoppy';
import { getAppStrings } from '../i18n/appStrings';

interface PreviewStageProps {
  inputMode: InputMode;
  appLanguage?: AppLanguage;
  text: string;
  keyboardOpen: boolean;
  textareaRef: React.RefObject<HTMLTextAreaElement | null>;
  onTextChange: (nextText: string, nextCaret: number) => void;
  onSelectionChange: (start: number, end: number) => void;
  onPhysicalKeyDown: (e: React.KeyboardEvent<HTMLTextAreaElement>) => void;
  onOpenKeyboard: () => void;
  onLoadSample: (kind: 'vi' | 'ede') => void;
}

export const PreviewStage: React.FC<PreviewStageProps> = ({
  inputMode,
  appLanguage = 'vi',
  text,
  keyboardOpen,
  textareaRef,
  onTextChange,
  onSelectionChange,
  onPhysicalKeyDown,
  onOpenKeyboard,
  onLoadSample,
}) => {
  const s = getAppStrings(appLanguage);
  const { card, ink, secondary } = OFFSET_POPPY.colors;

  const placeholder =
    inputMode === 'ede'
      ? s.placeholderEde
      : inputMode === 'vi-vni'
        ? s.placeholderVni
        : inputMode === 'en'
          ? s.placeholderEn
          : s.placeholderTelex;

  return (
    <div
      className="flex flex-col flex-1 min-h-0"
      style={{ backgroundColor: card, color: ink }}
    >
      <div className="flex-1 min-h-0 overflow-y-auto kb-scrollbar px-5 py-4 flex flex-col">
        <div className="flex flex-col flex-1 min-h-0">
          <textarea
            ref={textareaRef}
            value={text}
            readOnly
            inputMode="none"
            onChange={(e) => {
              const start = e.target.selectionStart ?? e.target.value.length;
              onTextChange(e.target.value, start);
            }}
            onSelect={(e) => {
              const el = e.target as HTMLTextAreaElement;
              onSelectionChange(el.selectionStart ?? 0, el.selectionEnd ?? 0);
            }}
            onClick={onOpenKeyboard}
            onKeyDown={onPhysicalKeyDown}
            placeholder={placeholder}
            className="w-full flex-1 min-h-[120px] resize-none bg-transparent text-[16px] leading-relaxed outline-none placeholder:text-[#636572]/65"
            style={{ color: ink }}
          />
          <div className="flex items-center justify-between gap-2 pt-2">
            {!text ? (
              <div className="flex items-center gap-3 text-[12px]" style={{ color: secondary }}>
                <span>{s.quickInsert}</span>
                <button
                  type="button"
                  onClick={() => onLoadSample('vi')}
                  className="font-semibold hover:opacity-70 transition-opacity"
                  style={{ color: ink }}
                >
                  {s.sampleVi}
                </button>
                <span aria-hidden="true">·</span>
                <button
                  type="button"
                  onClick={() => onLoadSample('ede')}
                  className="font-semibold hover:opacity-70 transition-opacity"
                  style={{ color: ink }}
                >
                  {s.sampleEde}
                </button>
              </div>
            ) : (
              <div />
            )}

            {!keyboardOpen && (
              <button
                type="button"
                onClick={onOpenKeyboard}
                className="h-9 px-3.5 rounded-full flex items-center gap-1.5 text-[12px] font-semibold whitespace-nowrap transition-transform active:scale-95"
                style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
              >
                <Keyboard className="w-3.5 h-3.5" />
                {s.openKeyboard}
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
