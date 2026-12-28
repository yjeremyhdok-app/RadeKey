import React from 'react';
import {
  ArrowDown,
  ArrowLeft,
  ArrowRight,
  ArrowUp,
  ClipboardPaste,
  Copy,
  Delete,
  Scissors,
  TextSelect,
} from 'lucide-react';
import { KeyboardThemeTokens } from '../types/keyboard';

interface TextEditPanelProps {
  theme: KeyboardThemeTokens;
  heightPx: number;
  hasSelection: boolean;
  onMoveCaret: (delta: number, extend?: boolean) => void;
  onMoveLine: (dir: 'up' | 'down') => void;
  onMoveEdge: (edge: 'start' | 'end') => void;
  onSelectAll: () => void;
  onCopy: () => void;
  onCut: () => void;
  onPaste: () => void;
  onBackspace: () => void;
  onBack: () => void;
}

export const TextEditPanel: React.FC<TextEditPanelProps> = ({
  theme,
  heightPx,
  hasSelection,
  onMoveCaret,
  onMoveLine,
  onMoveEdge,
  onSelectAll,
  onCopy,
  onCut,
  onPaste,
  onBackspace,
  onBack,
}) => {
  const [selecting, setSelecting] = React.useState(false);

  const btnStyle: React.CSSProperties = {
    backgroundColor: theme.keyBg,
    color: theme.keyText,
    border: `1px solid ${theme.keyBorder}`,
  };

  const fnStyle: React.CSSProperties = {
    backgroundColor: theme.fnKeyBg,
    color: theme.fnKeyText,
    border: `1px solid ${theme.keyBorder}`,
  };

  return (
    <div
      className="flex flex-col select-none"
      style={{ height: heightPx, backgroundColor: theme.boardBg, color: theme.keyText }}
    >
      {/* Header */}
      <div
        className="flex items-center justify-between gap-2 px-2.5 py-2 border-b"
        style={{ borderColor: theme.divider, backgroundColor: theme.toolbarBg }}
      >
        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={onBack}
            aria-label="Quay lại bàn phím"
            className="h-9 px-2.5 rounded-lg flex items-center justify-center transition-transform active:scale-95"
            style={{ backgroundColor: theme.fnKeyBg, color: theme.fnKeyText }}
          >
            <ArrowLeft className="w-4 h-4" />
          </button>
          <span className="text-sm font-semibold">Điều khiển con trỏ</span>
        </div>

        <button
          type="button"
          onClick={onSelectAll}
          className="h-8 px-3 rounded-lg flex items-center gap-1.5 text-xs font-medium transition-transform active:scale-95"
          style={btnStyle}
        >
          <TextSelect className="w-3.5 h-3.5" />
          Chọn hết
        </button>
      </div>

      {/* Main D-pad & quick actions */}
      <div className="flex-1 grid grid-cols-[1fr_1.4fr_1fr] gap-2 p-2.5">
        {/* Left column: edge + select toggle */}
        <div className="flex flex-col gap-2">
          <button
            type="button"
            onClick={() => onMoveEdge('start')}
            className="flex-1 rounded-xl text-xs font-medium flex items-center justify-center transition-transform active:scale-95"
            style={fnStyle}
          >
            Đầu văn bản
          </button>
          <button
            type="button"
            onClick={() => setSelecting((v) => !v)}
            className="flex-1 rounded-xl text-xs font-semibold flex items-center justify-center transition-colors"
            style={{
              backgroundColor: selecting ? theme.accentBg : theme.fnKeyBg,
              color: selecting ? theme.accentText : theme.fnKeyText,
              border: `1px solid ${theme.keyBorder}`,
            }}
          >
            {selecting ? 'Đang chọn' : 'Chọn chữ'}
          </button>
          <button
            type="button"
            onClick={() => onMoveEdge('end')}
            className="flex-1 rounded-xl text-xs font-medium flex items-center justify-center transition-transform active:scale-95"
            style={fnStyle}
          >
            Cuối văn bản
          </button>
        </div>

        {/* Center directional pad */}
        <div className="grid grid-cols-3 grid-rows-3 gap-1.5">
          <div />
          <button
            type="button"
            onClick={() => onMoveLine('up')}
            aria-label="Lên một dòng"
            className="rounded-xl flex items-center justify-center transition-transform active:scale-95"
            style={btnStyle}
          >
            <ArrowUp className="w-5 h-5" />
          </button>
          <div />

          <button
            type="button"
            onClick={() => onMoveCaret(-1, selecting)}
            aria-label="Sang trái"
            className="rounded-xl flex items-center justify-center transition-transform active:scale-95"
            style={btnStyle}
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <button
            type="button"
            onClick={onBackspace}
            aria-label="Xóa"
            className="rounded-xl flex items-center justify-center transition-transform active:scale-95"
            style={fnStyle}
          >
            <Delete className="w-4 h-4" />
          </button>
          <button
            type="button"
            onClick={() => onMoveCaret(1, selecting)}
            aria-label="Sang phải"
            className="rounded-xl flex items-center justify-center transition-transform active:scale-95"
            style={btnStyle}
          >
            <ArrowRight className="w-5 h-5" />
          </button>

          <div />
          <button
            type="button"
            onClick={() => onMoveLine('down')}
            aria-label="Xuống một dòng"
            className="rounded-xl flex items-center justify-center transition-transform active:scale-95"
            style={btnStyle}
          >
            <ArrowDown className="w-5 h-5" />
          </button>
          <div />
        </div>

        {/* Right column: Copy / Cut / Paste */}
        <div className="flex flex-col gap-2">
          <button
            type="button"
            onClick={onCopy}
            className="flex-1 rounded-xl text-xs font-medium flex items-center justify-center gap-1.5 transition-transform active:scale-95"
            style={btnStyle}
          >
            <Copy className="w-3.5 h-3.5" />
            Sao chép
          </button>
          <button
            type="button"
            onClick={onCut}
            disabled={!hasSelection}
            className="flex-1 rounded-xl text-xs font-medium flex items-center justify-center gap-1.5 disabled:opacity-40 transition-transform active:scale-95"
            style={btnStyle}
          >
            <Scissors className="w-3.5 h-3.5" />
            Cắt
          </button>
          <button
            type="button"
            onClick={onPaste}
            className="flex-1 rounded-xl text-xs font-medium flex items-center justify-center gap-1.5 transition-transform active:scale-95"
            style={{
              backgroundColor: theme.accentBg,
              color: theme.accentText,
            }}
          >
            <ClipboardPaste className="w-3.5 h-3.5" />
            Dán
          </button>
        </div>
      </div>
    </div>
  );
};
