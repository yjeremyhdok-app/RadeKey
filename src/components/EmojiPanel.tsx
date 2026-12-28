import React, { useMemo, useState } from 'react';
import { Delete, Search, ArrowLeft } from 'lucide-react';
import { KeyboardThemeTokens } from '../types/keyboard';

interface EmojiCategory {
  id: string;
  label: string;
  icon: string;
  items: string[];
}

const EMOJI_CATEGORIES: EmojiCategory[] = [
  {
    id: 'recent',
    label: 'Phổ biến',
    icon: '😀',
    items: [
      '😀', '😂', '🥹', '😊', '😍', '🥰', '😘', '😎', '🤔', '😅',
      '😭', '😴', '🥳', '🤗', '🙏', '👍', '❤️', '🔥', '✨', '🎉',
      '☕', '🍜', '🌸', '☀️', '🌙', '💯', '👌', '🤝', '💪', '🙌',
    ],
  },
  {
    id: 'faces',
    label: 'Cảm xúc',
    icon: '😊',
    items: [
      '😀', '😃', '😄', '😁', '😆', '😅', '🤣', '😂', '🙂', '🙃',
      '😉', '😊', '😇', '🥰', '😍', '🤩', '😘', '😗', '😚', '😋',
      '😛', '😜', '🤪', '😝', '🤑', '🤗', '🤭', '🤫', '🤔', '🤐',
      '😐', '😑', '😶', '😏', '😒', '🙄', '😬', '😮‍💨', '😌', '😔',
      '😪', '🤤', '😴', '😷', '🤒', '🤕', '🤢', '🥵', '🥶', '🥳',
    ],
  },
  {
    id: 'hands',
    label: 'Cử chỉ',
    icon: '👋',
    items: [
      '👋', '🤚', '🖐️', '✋', '👌', '🤌', '🤏', '✌️', '🤞', '🫰',
      '🤟', '🤘', '🤙', '👈', '👉', '👆', '👇', '👍', '👎', '✊',
      '👊', '🤛', '🤜', '👏', '🙌', '🫶', '👐', '🤲', '🤝', '🙏',
      '✍️', '💅', '💪', '🦾', '☝️', '🫵',
    ],
  },
  {
    id: 'hearts',
    label: 'Trái tim',
    icon: '❤️',
    items: [
      '❤️', '🧡', '💛', '💚', '💙', '💜', '🤎', '🖤', '🤍', '🩷',
      '🩵', '🩶', '💕', '💞', '💓', '💗', '💖', '💘', '💝', '💟',
      '❣️', '💔', '❤️‍🔥', '❤️‍🩹', '🫶', '💌', '💐', '🌹', '🌷', '🌸',
    ],
  },
  {
    id: 'life',
    label: 'Đời sống',
    icon: '☕',
    items: [
      '☕', '🍵', '🧋', '🥤', '🍺', '🍜', 'Pho', '🍚', '🥖', '🍰',
      '📱', '⌨️', '💻', '🎧', '📷', '🎮', '🎵', '🎸', '✈️', '🛵',
      '🏠', '🌳', '⛰️', '🌊', '🌧️', '🌈', '⭐', '🔥', '💡', '📌',
    ].filter((x) => x !== 'Pho'),
  },
  {
    id: 'kaomoji',
    label: 'Ký tự vui',
    icon: '^_^',
    items: [
      '^_^', '(^_^)', '(≧▽≦)', '(づ｡◕‿‿◕｡)づ', '¯\\_(ツ)_/¯',
      '(¬‿¬)', '(ಥ_ಥ)', '(•̀ᴗ•́)و', '♡(ŐωŐ人)', '( T_T)＼(^-^ )',
      '(*^▽^*)', '(o_o)', '(๑˃̵ᴗ˂̵)و', 'ʕ•ᴥ•ʔ', '(=^･ω･^=)',
      '(╯°□°）╯︵ ┻━┻', 'ヾ(＾-＾)ノ', '( ˘ ³˘)♥',
    ],
  },
];

interface EmojiPanelProps {
  theme: KeyboardThemeTokens;
  heightPx: number;
  onSelect: (emoji: string) => void;
  onBackspace: () => void;
  onBack: () => void;
}

export const EmojiPanel: React.FC<EmojiPanelProps> = ({
  theme,
  heightPx,
  onSelect,
  onBackspace,
  onBack,
}) => {
  const [categoryId, setCategoryId] = useState<string>('recent');
  const [query, setQuery] = useState('');

  const activeCategory = useMemo(
    () => EMOJI_CATEGORIES.find((c) => c.id === categoryId) ?? EMOJI_CATEGORIES[0],
    [categoryId]
  );

  const visibleItems = useMemo(() => {
    if (!query.trim()) return activeCategory.items;
    const q = query.trim().toLowerCase();
    const matched = EMOJI_CATEGORIES.filter(
      (cat) => cat.label.toLowerCase().includes(q) || cat.id.includes(q)
    ).flatMap((cat) => cat.items);
    return matched.length > 0 ? Array.from(new Set(matched)) : activeCategory.items;
  }, [activeCategory, query]);

  return (
    <div
      className="flex flex-col select-none"
      style={{ height: heightPx, backgroundColor: theme.boardBg, color: theme.keyText }}
    >
      {/* Search bar row */}
      <div
        className="flex items-center gap-2 px-2.5 py-2 border-b"
        style={{ borderColor: theme.divider, backgroundColor: theme.toolbarBg }}
      >
        <button
          type="button"
          onClick={onBack}
          aria-label="Quay lại bàn phím"
          className="h-9 px-2.5 rounded-lg flex items-center justify-center shrink-0 transition-transform active:scale-95"
          style={{ backgroundColor: theme.fnKeyBg, color: theme.fnKeyText }}
        >
          <ArrowLeft className="w-4 h-4" />
        </button>

        <div
          className="flex-1 flex items-center gap-2 h-9 px-3 rounded-full"
          style={{ backgroundColor: theme.keyBg, color: theme.keyText }}
        >
          <Search className="w-3.5 h-3.5 shrink-0 opacity-60" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Lọc nhóm: cảm xúc, tim, đời sống..."
            className="w-full bg-transparent text-xs outline-none placeholder:opacity-55"
          />
        </div>

        <button
          type="button"
          onClick={onBackspace}
          aria-label="Xóa"
          className="h-9 w-10 rounded-lg flex items-center justify-center shrink-0 transition-transform active:scale-95"
          style={{ backgroundColor: theme.fnKeyBg, color: theme.fnKeyText }}
        >
          <Delete className="w-4 h-4" />
        </button>
      </div>

      {/* Category tabs */}
      <div
        className="flex items-center justify-between gap-1 px-2 py-1 border-b overflow-x-auto kb-scrollbar"
        style={{ borderColor: theme.divider }}
      >
        {EMOJI_CATEGORIES.map((cat) => {
          const active = cat.id === categoryId;
          return (
            <button
              key={cat.id}
              type="button"
              onClick={() => {
                setCategoryId(cat.id);
                setQuery('');
              }}
              className="px-2.5 py-1.5 rounded-md text-xs font-medium whitespace-nowrap shrink-0 transition-colors"
              style={{
                backgroundColor: active ? theme.suggestionActiveBg : 'transparent',
                color: active ? theme.keyText : theme.keyHintText,
              }}
            >
              {cat.label}
            </button>
          );
        })}
      </div>

      {/* Grid */}
      <div className="flex-1 overflow-y-auto kb-scrollbar p-2">
        <div
          className={
            activeCategory.id === 'kaomoji'
              ? 'grid grid-cols-2 sm:grid-cols-3 gap-1.5'
              : 'grid grid-cols-7 sm:grid-cols-9 gap-1'
          }
        >
          {visibleItems.map((item, idx) => (
            <button
              key={`${item}-${idx}`}
              type="button"
              onClick={() => onSelect(item)}
              className={`rounded-lg flex items-center justify-center transition-transform active:scale-90 hover:opacity-90 ${
                activeCategory.id === 'kaomoji'
                  ? 'h-10 px-2 text-xs font-medium truncate'
                  : 'h-10 text-xl'
              }`}
              style={{
                backgroundColor:
                  activeCategory.id === 'kaomoji' ? theme.keyBg : 'transparent',
                color: theme.keyText,
              }}
            >
              {item}
            </button>
          ))}
        </div>
      </div>
    </div>
  );
};
