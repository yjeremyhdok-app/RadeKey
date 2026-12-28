import React, { useState } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import { TextShortcut } from '../types/keyboard';
import { OFFSET_POPPY } from '../theme/offsetPoppy';

interface ShortcutsCardProps {
  shortcuts: TextShortcut[];
  onAdd: (trigger: string, expansion: string) => void;
  onToggle: (id: string) => void;
  onDelete: (id: string) => void;
}

export const ShortcutsCard: React.FC<ShortcutsCardProps> = ({
  shortcuts,
  onAdd,
  onToggle,
  onDelete,
}) => {
  const [trigger, setTrigger] = useState('');
  const [expansion, setExpansion] = useState('');
  const [error, setError] = useState<string | null>(null);

  const { canvas, card, ink, secondary, cyan, magenta, yellow } = OFFSET_POPPY.colors;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const cleanTrigger = trigger.trim().toLowerCase().replace(/\s+/g, '');
    const cleanExpansion = expansion.trim();
    if (!cleanTrigger || !cleanExpansion) {
      setError('Nhập cả phím tắt lẫn nội dung mở rộng.');
      return;
    }
    if (shortcuts.some((s) => s.trigger.toLowerCase() === cleanTrigger)) {
      setError(`Phím tắt "${cleanTrigger}" đã tồn tại.`);
      return;
    }
    setError(null);
    onAdd(cleanTrigger, cleanExpansion);
    setTrigger('');
    setExpansion('');
  };

  return (
    <div
      className="p-[18px] flex flex-col gap-3.5"
      style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
    >
      <div className="flex items-baseline justify-between gap-2">
        <h3 className="text-[17px] font-semibold">Từ điển gõ tắt</h3>
        <span className="text-[12px] tabular-nums" style={{ color: secondary }}>
          {shortcuts.filter((s) => s.enabled).length} / {shortcuts.length} đang bật
        </span>
      </div>

      <p className="text-[12.5px] leading-snug -mt-1.5" style={{ color: secondary }}>
        Gõ từ viết tắt rồi bấm phím Cách hoặc Enter để tự động mở rộng câu đầy đủ.
      </p>

      <form onSubmit={handleSubmit} className="flex flex-col sm:flex-row gap-2">
        <input
          type="text"
          value={trigger}
          onChange={(e) => setTrigger(e.target.value)}
          placeholder="Viết tắt (vd: bmt)"
          className="h-11 px-4 rounded-full text-[13.5px] font-mono outline-none sm:w-[140px] shrink-0"
          style={{ backgroundColor: canvas, color: ink }}
        />
        <input
          type="text"
          value={expansion}
          onChange={(e) => setExpansion(e.target.value)}
          placeholder="Nội dung (vd: Buôn Ma Thuột)"
          className="h-11 px-4 rounded-full text-[13.5px] outline-none flex-1 min-w-0"
          style={{ backgroundColor: canvas, color: ink }}
        />
        <button
          type="submit"
          className="h-11 px-4 rounded-full text-[13.5px] font-semibold flex items-center justify-center gap-1.5 shrink-0 transition-transform active:scale-95"
          style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
        >
          <Plus className="w-4 h-4" strokeWidth={2.5} />
          Thêm
        </button>
      </form>

      {error && (
        <p className="text-[12px] font-medium px-2" style={{ color: '#C2185B' }}>
          {error}
        </p>
      )}

      {shortcuts.length > 0 && (
        <div className="flex flex-col divide-y" style={{ borderColor: canvas }}>
          {shortcuts.map((item, idx) => {
            const dot = idx % 3 === 0 ? cyan : idx % 3 === 1 ? magenta : yellow;
            return (
              <div
                key={item.id}
                className="min-h-[54px] py-2 flex items-center justify-between gap-3"
                style={{ borderColor: canvas }}
              >
                <div className="flex items-center gap-3 min-w-0 flex-1">
                  <button
                    type="button"
                    onClick={() => onToggle(item.id)}
                    aria-label={item.enabled ? 'Tắt phím tắt' : 'Bật phím tắt'}
                    className="w-[22px] h-[22px] rounded-full shrink-0 transition-colors"
                    style={{ backgroundColor: item.enabled ? dot : canvas }}
                  />
                  <div className="min-w-0 flex-1">
                    <div className="flex items-baseline gap-2 min-w-0">
                      <span
                        className={`font-mono text-[13px] font-semibold shrink-0 ${
                          item.enabled ? '' : 'opacity-45 line-through'
                        }`}
                      >
                        {item.trigger}
                      </span>
                      <span aria-hidden="true" style={{ color: secondary }}>→</span>
                      <span
                        className={`text-[14px] truncate ${
                          item.enabled ? '' : 'opacity-45'
                        }`}
                        style={{ color: secondary }}
                      >
                        {item.expansion}
                      </span>
                    </div>
                  </div>
                </div>

                <button
                  type="button"
                  onClick={() => onDelete(item.id)}
                  aria-label={`Xóa phím tắt ${item.trigger}`}
                  className="w-9 h-9 rounded-full flex items-center justify-center shrink-0 hover:opacity-70 transition-opacity"
                  style={{ color: secondary }}
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};
