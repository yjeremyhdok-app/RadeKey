import React, { useState } from 'react';
import { ArrowLeft, ArrowLeftRight, CornerDownLeft, Loader2 } from 'lucide-react';
import { KeyboardThemeTokens } from '../types/keyboard';

type LangCode = 'vi' | 'ede' | 'en';

const LANG_OPTIONS: { id: LangCode; label: string }[] = [
  { id: 'vi', label: 'Tiếng Việt' },
  { id: 'ede', label: 'Tiếng Êđê' },
  { id: 'en', label: 'English' },
];

interface TranslatePanelProps {
  theme: KeyboardThemeTokens;
  heightPx: number;
  initialText: string;
  onInsert: (translated: string) => void;
  onBack: () => void;
}

export const TranslatePanel: React.FC<TranslatePanelProps> = ({
  theme,
  heightPx,
  initialText,
  onInsert,
  onBack,
}) => {
  const [fromLang, setFromLang] = useState<LangCode>('vi');
  const [toLang, setToLang] = useState<LangCode>('ede');
  const [source, setSource] = useState<string>(initialText);
  const [result, setResult] = useState<string>('');
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  const handleSwap = () => {
    setFromLang(toLang);
    setToLang(fromLang);
    if (result) {
      setSource(result);
      setResult('');
    }
    setError(null);
  };

  const handleTranslate = async () => {
    const trimmed = source.trim();
    if (!trimmed) {
      setError('Hãy nhập câu cần dịch trước.');
      return;
    }
    setLoading(true);
    setError(null);
    try {
      const res = await fetch('/api/translate', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ text: trimmed, from: fromLang, to: toLang }),
      });
      const data = (await res.json()) as { translated?: string; error?: string };
      if (!res.ok || !data.translated) {
        setError(data.error || 'Không thể dịch lúc này.');
        return;
      }
      setResult(data.translated);
    } catch {
      setError('Không thể kết nối máy chủ dịch.');
    } finally {
      setLoading(false);
    }
  };

  const selectStyle: React.CSSProperties = {
    backgroundColor: theme.keyBg,
    color: theme.keyText,
    border: `1px solid ${theme.keyBorder}`,
  };

  return (
    <div
      className="flex flex-col select-none"
      style={{ height: heightPx, backgroundColor: theme.boardBg, color: theme.keyText }}
    >
      {/* Top toolbar */}
      <div
        className="flex items-center justify-between gap-2 px-2.5 py-1.5 border-b"
        style={{ borderColor: theme.divider, backgroundColor: theme.toolbarBg }}
      >
        <button
          type="button"
          onClick={onBack}
          aria-label="Quay lại bàn phím"
          className="h-8 px-2 rounded-lg flex items-center justify-center shrink-0 transition-transform active:scale-95"
          style={{ backgroundColor: theme.fnKeyBg, color: theme.fnKeyText }}
        >
          <ArrowLeft className="w-4 h-4" />
        </button>

        <div className="flex items-center gap-1.5 flex-1 min-w-0 justify-center">
          <select
            value={fromLang}
            onChange={(e) => setFromLang(e.target.value as LangCode)}
            aria-label="Ngôn ngữ nguồn"
            className="h-8 px-2 rounded-lg text-xs font-medium outline-none min-w-0"
            style={selectStyle}
          >
            {LANG_OPTIONS.map((opt) => (
              <option key={opt.id} value={opt.id}>
                {opt.label}
              </option>
            ))}
          </select>

          <button
            type="button"
            onClick={handleSwap}
            aria-label="Đổi chiều dịch"
            className="h-8 w-8 rounded-full flex items-center justify-center shrink-0 hover:opacity-80"
            style={{ color: theme.keyText }}
          >
            <ArrowLeftRight className="w-3.5 h-3.5" />
          </button>

          <select
            value={toLang}
            onChange={(e) => setToLang(e.target.value as LangCode)}
            aria-label="Ngôn ngữ đích"
            className="h-8 px-2 rounded-lg text-xs font-medium outline-none min-w-0"
            style={selectStyle}
          >
            {LANG_OPTIONS.map((opt) => (
              <option key={opt.id} value={opt.id}>
                {opt.label}
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* Body */}
      <div className="flex-1 flex flex-col gap-2 p-2.5 overflow-y-auto kb-scrollbar">
        <div
          className="rounded-xl p-2 flex flex-col gap-1.5"
          style={{ backgroundColor: theme.keyBg, border: `1px solid ${theme.keyBorder}` }}
        >
          <textarea
            value={source}
            onChange={(e) => setSource(e.target.value)}
            placeholder="Nhập câu cần dịch..."
            rows={2}
            className="w-full resize-none bg-transparent text-xs leading-relaxed outline-none placeholder:opacity-50"
            style={{ color: theme.keyText }}
          />
          <div className="flex items-center justify-end gap-2">
            <button
              type="button"
              onClick={handleTranslate}
              disabled={loading || !source.trim()}
              className="h-7 px-3 rounded-lg text-xs font-semibold flex items-center gap-1.5 disabled:opacity-45 transition-transform active:scale-95"
              style={{ backgroundColor: theme.accentBg, color: theme.accentText }}
            >
              {loading && <Loader2 className="w-3.5 h-3.5 animate-spin" />}
              {loading ? 'Đang dịch...' : 'Dịch ngay'}
            </button>
          </div>
        </div>

        {error && (
          <p className="text-xs px-2 text-rose-600 dark:text-rose-400 leading-snug">
            {error}
          </p>
        )}

        {result && (
          <div
            className="rounded-xl p-2.5 flex items-center justify-between gap-2"
            style={{
              backgroundColor: theme.suggestionActiveBg,
              border: `1px solid ${theme.keyBorder}`,
            }}
          >
            <p className="text-xs leading-relaxed flex-1 min-w-0 break-words">{result}</p>
            <button
              type="button"
              onClick={() => onInsert(result)}
              className="h-8 px-2.5 rounded-lg text-xs font-semibold flex items-center gap-1 shrink-0 transition-transform active:scale-95"
              style={{ backgroundColor: theme.accentBg, color: theme.accentText }}
            >
              <CornerDownLeft className="w-3.5 h-3.5" />
              Chèn
            </button>
          </div>
        )}
      </div>
    </div>
  );
};
