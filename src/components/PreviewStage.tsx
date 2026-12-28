import React from 'react';
import { Keyboard } from 'lucide-react';
import { InputMode } from '../types/keyboard';
import { OFFSET_POPPY } from '../theme/offsetPoppy';

interface PreviewStageProps {
  inputMode: InputMode;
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
  text,
  keyboardOpen,
  textareaRef,
  onTextChange,
  onSelectionChange,
  onPhysicalKeyDown,
  onOpenKeyboard,
  onLoadSample,
}) => {
  const { card, ink, secondary } = OFFSET_POPPY.colors;

  const placeholder =
    inputMode === 'ede'
      ? 'Thử gõ Êđê: bb→ƀ, cc→č, dd→đ, oo→ô, ee→ê, ii→ĭ, ox→ŏ, ôx→ô̆, âx→â̆, uu→ŭ, aa→â, ow→ơ...'
      : inputMode === 'vi-vni'
        ? 'Thử gõ VNI (vd: Tie6ng1 Vie6t5 tre6n Android)...'
        : inputMode === 'en'
          ? 'Start typing or swipe across RadeKey...'
          : 'Thử gõ Telex (vd: Xin chao, ddaay laf banf phims RadeKey)...';

  return (
    <div
      className="flex flex-col flex-1 min-h-0"
      style={{ backgroundColor: card, color: ink }}
    >
      <div className="flex-1 min-h-[165px] max-h-[260px] overflow-y-auto kb-scrollbar px-5 py-4 flex flex-col">
        <div className="flex flex-col flex-1 min-h-[140px]">
          <textarea
            ref={textareaRef}
            value={text}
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
            inputMode="none"
            className="w-full flex-1 min-h-[115px] resize-none bg-transparent text-[15.5px] leading-relaxed outline-none placeholder:text-[#636572]/65"
            style={{ color: ink }}
          />
          <div className="flex items-center justify-between gap-2 pt-2">
            {!text ? (
              <div className="flex items-center gap-3 text-[12px]" style={{ color: secondary }}>
                <span>Chèn nhanh:</span>
                <button
                  type="button"
                  onClick={() => onLoadSample('vi')}
                  className="font-semibold hover:opacity-70 transition-opacity"
                  style={{ color: ink }}
                >
                  Mẫu tiếng Việt
                </button>
                <span aria-hidden="true">·</span>
                <button
                  type="button"
                  onClick={() => onLoadSample('ede')}
                  className="font-semibold hover:opacity-70 transition-opacity"
                  style={{ color: ink }}
                >
                  Mẫu tiếng Êđê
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
                Mở phím
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
