import React, { useEffect, useRef, useState } from 'react';
import { Plus, Trash2, X } from 'lucide-react';
import { AppLanguage, TextShortcut } from '../types/keyboard';
import { OFFSET_POPPY } from '../theme/offsetPoppy';
import { getAppStrings } from '../i18n/appStrings';

interface ShortcutsCardProps {
  shortcuts: TextShortcut[];
  appLanguage?: AppLanguage;
  onAdd: (trigger: string, expansion: string) => void;
  onToggle: (id: string) => void;
  onDelete: (id: string) => void;
}

export const ShortcutsCard: React.FC<ShortcutsCardProps> = ({
  shortcuts,
  appLanguage = 'vi',
  onAdd,
  onToggle,
  onDelete,
}) => {
  const s = getAppStrings(appLanguage);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [trigger, setTrigger] = useState('');
  const [expansion, setExpansion] = useState('');
  const [error, setError] = useState<string | null>(null);
  const triggerInputRef = useRef<HTMLInputElement>(null);

  const { canvas, card, ink, onInk, secondary, cyan, magenta, yellow } = OFFSET_POPPY.colors;

  useEffect(() => {
    if (!dialogOpen) return;
    const t = window.setTimeout(() => triggerInputRef.current?.focus(), 60);
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        setDialogOpen(false);
        setError(null);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => {
      window.clearTimeout(t);
      window.removeEventListener('keydown', onKeyDown);
    };
  }, [dialogOpen]);

  const openDialog = () => {
    setTrigger('');
    setExpansion('');
    setError(null);
    setDialogOpen(true);
  };

  const closeDialog = () => {
    setDialogOpen(false);
    setError(null);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const cleanTrigger = trigger.trim().toLowerCase().replace(/\s+/g, '');
    const cleanExpansion = expansion.trim();
    if (!cleanTrigger || !cleanExpansion) {
      setError(s.shortcutErrEmpty);
      return;
    }
    if (shortcuts.some((item) => item.trigger.toLowerCase() === cleanTrigger)) {
      setError(s.shortcutErrExists(cleanTrigger));
      return;
    }
    setError(null);
    onAdd(cleanTrigger, cleanExpansion);
    setTrigger('');
    setExpansion('');
    setDialogOpen(false);
  };

  return (
    <>
      <div className="op-card-premium p-[18px] flex flex-col gap-3 rounded-[28px]">
        <div className="flex items-center justify-between gap-3">
          <h3 className="text-[16.5px] font-bold leading-none">{s.shortcutsTitle}</h3>
          <button
            type="button"
            onClick={openDialog}
            aria-label={s.shortcutAdd}
            title={s.shortcutAdd}
            className="w-10 h-10 rounded-full flex items-center justify-center shrink-0 transition-transform active:scale-[0.93]"
            style={{ backgroundColor: ink, color: onInk }}
          >
            <Plus className="w-[19px] h-[19px]" strokeWidth={2.5} />
          </button>
        </div>

        {shortcuts.length === 0 ? (
          <div className="py-8 text-center text-[13.5px]" style={{ color: secondary }}>
            {appLanguage === 'ede' ? 'Ka hiu klei čih klah čŭn' : 'Chưa có từ gõ tắt'}
          </div>
        ) : (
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
                        <span aria-hidden="true" style={{ color: secondary }}>
                          →
                        </span>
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

      {/* Add-shortcut dialog */}
      {dialogOpen && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center px-4 backdrop-blur-[4px]"
          style={{ backgroundColor: 'rgba(20, 20, 26, 0.34)' }}
          onClick={closeDialog}
        >
          <div
            role="dialog"
            aria-modal="true"
            aria-labelledby="add-shortcut-title"
            className="w-full max-w-[400px] p-5 flex flex-col gap-3.5"
            style={{
              backgroundColor: card,
              borderRadius: OFFSET_POPPY.radii.card,
              boxShadow: '0 24px 60px rgba(20, 20, 26, 0.24)',
              animation: 'fadeIn 150ms cubic-bezier(0.16, 1, 0.3, 1)',
            }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between gap-2">
              <h4 id="add-shortcut-title" className="text-[17px] font-semibold">
                {appLanguage === 'ede' ? 'Mtŭk klei čih klah čŭn' : 'Thêm từ gõ tắt'}
              </h4>
              <button
                type="button"
                onClick={closeDialog}
                aria-label="Đóng hộp thoại"
                className="w-8 h-8 rounded-full flex items-center justify-center transition-colors hover:opacity-75"
                style={{ backgroundColor: canvas, color: ink }}
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <form onSubmit={handleSubmit} className="flex flex-col gap-2.5">
              <input
                ref={triggerInputRef}
                type="text"
                value={trigger}
                onChange={(e) => setTrigger(e.target.value)}
                placeholder={s.shortcutTriggerPh}
                className="h-11 px-4 rounded-full text-[13.5px] font-mono outline-none w-full"
                style={{ backgroundColor: canvas, color: ink }}
              />
              <input
                type="text"
                value={expansion}
                onChange={(e) => setExpansion(e.target.value)}
                placeholder={s.shortcutExpansionPh}
                className="h-11 px-4 rounded-full text-[13.5px] outline-none w-full"
                style={{ backgroundColor: canvas, color: ink }}
              />

              {error && (
                <p className="text-[12px] font-medium px-2" style={{ color: '#C2185B' }}>
                  {error}
                </p>
              )}

              <div className="flex items-center justify-end gap-2 pt-1">
                <button
                  type="button"
                  onClick={closeDialog}
                  className="h-11 px-5 rounded-full text-[13.5px] font-semibold transition-transform active:scale-[0.96]"
                  style={{ backgroundColor: canvas, color: ink }}
                >
                  {appLanguage === 'ede' ? 'Phŭi' : 'Hủy'}
                </button>
                <button
                  type="submit"
                  className="h-11 px-5 rounded-full text-[13.5px] font-semibold flex items-center justify-center gap-1.5 transition-transform active:scale-[0.96]"
                  style={{ backgroundColor: ink, color: onInk }}
                >
                  <Plus className="w-4 h-4" strokeWidth={2.5} />
                  {s.shortcutAdd}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </>
  );
};
