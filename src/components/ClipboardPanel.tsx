import React from 'react';
import { ArrowLeft, Pin, PinOff, Trash2, Plus } from 'lucide-react';
import { ClipboardItem, KeyboardThemeTokens } from '../types/keyboard';

interface ClipboardPanelProps {
  theme: KeyboardThemeTokens;
  heightPx: number;
  items: ClipboardItem[];
  currentText: string;
  onPaste: (text: string) => void;
  onTogglePin: (id: string) => void;
  onDelete: (id: string) => void;
  onSaveCurrent: () => void;
  onBack: () => void;
}

export const ClipboardPanel: React.FC<ClipboardPanelProps> = ({
  theme,
  heightPx,
  items,
  currentText,
  onPaste,
  onTogglePin,
  onDelete,
  onSaveCurrent,
  onBack,
}) => {
  const sorted = [...items].sort((a, b) => {
    if (a.pinned !== b.pinned) return a.pinned ? -1 : 1;
    return b.createdAt - a.createdAt;
  });

  return (
    <div
      className="flex flex-col select-none"
      style={{ height: heightPx, backgroundColor: theme.boardBg, color: theme.keyText }}
    >
      <div
        className="flex items-center justify-between gap-2 px-2.5 py-2 border-b"
        style={{ borderColor: theme.divider, backgroundColor: theme.toolbarBg }}
      >
        <div className="flex items-center gap-2 min-w-0">
          <button
            type="button"
            onClick={onBack}
            aria-label="Quay lại bàn phím"
            className="h-9 px-2.5 rounded-lg flex items-center justify-center shrink-0 transition-transform active:scale-95"
            style={{ backgroundColor: theme.fnKeyBg, color: theme.fnKeyText }}
          >
            <ArrowLeft className="w-4 h-4" />
          </button>
          <span className="text-sm font-semibold truncate">Bảng nhớ tạm</span>
        </div>

        <button
          type="button"
          onClick={onSaveCurrent}
          disabled={!currentText.trim()}
          className="h-8 px-3 rounded-lg flex items-center gap-1.5 text-xs font-medium shrink-0 whitespace-nowrap disabled:opacity-40 transition-transform active:scale-95"
          style={{ backgroundColor: theme.accentBg, color: theme.accentText }}
        >
          <Plus className="w-3.5 h-3.5" />
          Lưu đoạn đang gõ
        </button>
      </div>

      <div className="flex-1 overflow-y-auto kb-scrollbar p-2.5">
        {sorted.length === 0 ? (
          <div className="h-full flex flex-col items-center justify-center text-center px-4">
            <p className="text-sm font-medium opacity-80">Bảng nhớ tạm đang trống</p>
            <p className="text-xs mt-1 opacity-55">
              Lưu câu thường dùng để chèn nhanh chỉ với một lần chạm.
            </p>
          </div>
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
            {sorted.map((item) => (
              <div
                key={item.id}
                className="rounded-xl p-2.5 flex flex-col gap-2"
                style={{
                  backgroundColor: theme.keyBg,
                  border: `1px solid ${theme.keyBorder}`,
                }}
              >
                <button
                  type="button"
                  onClick={() => onPaste(item.text)}
                  className="text-left text-xs leading-relaxed line-clamp-2 min-h-[2.25rem] hover:opacity-80 transition-opacity"
                  style={{ color: theme.keyText }}
                >
                  {item.text}
                </button>
                <div
                  className="flex items-center justify-between pt-1.5 border-t"
                  style={{ borderColor: theme.divider }}
                >
                  <span className="text-[11px]" style={{ color: theme.keyHintText }}>
                    {item.pinned ? 'Đã ghim' : 'Gần đây'}
                  </span>
                  <div className="flex items-center gap-1">
                    <button
                      type="button"
                      onClick={() => onTogglePin(item.id)}
                      aria-label={item.pinned ? 'Bỏ ghim' : 'Ghim mục này'}
                      className="h-7 w-7 rounded-md flex items-center justify-center hover:opacity-80"
                      style={{ color: item.pinned ? theme.accentBg : theme.keyHintText }}
                    >
                      {item.pinned ? (
                        <PinOff className="w-3.5 h-3.5" />
                      ) : (
                        <Pin className="w-3.5 h-3.5" />
                      )}
                    </button>
                    <button
                      type="button"
                      onClick={() => onDelete(item.id)}
                      aria-label="Xóa mục này"
                      className="h-7 w-7 rounded-md flex items-center justify-center hover:opacity-80"
                      style={{ color: theme.keyHintText }}
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
