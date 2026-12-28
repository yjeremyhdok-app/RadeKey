import React, { useMemo, useRef, useState } from 'react';
import { ArrowLeft, Delete, Search, X } from 'lucide-react';
import { KeyboardThemeTokens } from '../types/keyboard';
import { insertWithInputMode } from '../utils/typingEngine';

interface EmojiEntry {
  emoji: string;
  keywords: string;
}

interface EmojiSection {
  id: string;
  title: string;
  items: EmojiEntry[];
}

const EMOJI_SECTIONS: EmojiSection[] = [
  {
    id: 'faces',
    title: 'Cảm xúc',
    items: [
      { emoji: '😀', keywords: 'cuoi vui happy smile grin' },
      { emoji: '😃', keywords: 'cuoi vui tuoi happy big smile' },
      { emoji: '😄', keywords: 'cuoi hihi vui joy laugh' },
      { emoji: '😁', keywords: 'cuoi nhe rang grin beam' },
      { emoji: '😆', keywords: 'cuoi lon haha laugh' },
      { emoji: '😅', keywords: 'cuoi guong ngai sweat smile' },
      { emoji: '🤣', keywords: 'cuoi lan lon rofl haha' },
      { emoji: '😂', keywords: 'cuoi ra nuoc mat lol haha' },
      { emoji: '🙂', keywords: 'nhe nhang mim cuoi slightly smile' },
      { emoji: '🙃', keywords: 'nguoc doi vui upside down' },
      { emoji: '😉', keywords: 'nhay mat wink flirt' },
      { emoji: '😊', keywords: 'hanh phuc ngai blush happy' },
      { emoji: '😇', keywords: 'thien than angel innocent' },
      { emoji: '🥰', keywords: 'yeu thuong tim love hearts' },
      { emoji: '😍', keywords: 'me yeu thich heart eyes love' },
      { emoji: '🤩', keywords: 'nguong mo tuyet voi star eyes wow' },
      { emoji: '😘', keywords: 'hon kiss love' },
      { emoji: '😗', keywords: 'hon kiss' },
      { emoji: '😚', keywords: 'hon ma kiss blush' },
      { emoji: '😋', keywords: 'ngon them yum delicious food' },
      { emoji: '😛', keywords: 'le luoi dua tongue playful' },
      { emoji: '😜', keywords: 'nhay mat le luoi crazy wink' },
      { emoji: '🤪', keywords: 'hai huoc dien goofy crazy' },
      { emoji: '😝', keywords: 'le luoi haha playful' },
      { emoji: '🤑', keywords: 'tien giau money rich' },
      { emoji: '🤗', keywords: 'om hug warm' },
      { emoji: '🤭', keywords: 'che mieng cuoi giggle oops' },
      { emoji: '🤫', keywords: 'suyt im lang quiet shh' },
      { emoji: '🤔', keywords: 'suy nghi hoi think hmm' },
      { emoji: '🤐', keywords: 'im lang khoa mieng secret zipper' },
      { emoji: '😐', keywords: 'binh thuong mat do neutral' },
      { emoji: '😑', keywords: 'chan vo cam expressionless' },
      { emoji: '😶', keywords: 'im lang khong noi silent' },
      { emoji: '😏', keywords: 'cuoi de tu tin smirk' },
      { emoji: '😒', keywords: 'chan khong vui unamused' },
      { emoji: '🙄', keywords: 'dao mat ngao ngan eye roll' },
      { emoji: '😬', keywords: 'nhe rang boi roi grimace awkward' },
      { emoji: '😮‍💨', keywords: 'tho phao met sigh relief' },
      { emoji: '😌', keywords: 'yen binh nhe nhom relieved calm' },
      { emoji: '😔', keywords: 'buon tram tu sad pensive' },
      { emoji: '😪', keywords: 'buon ngu met sleepy' },
      { emoji: '🤤', keywords: 'them ngon drool yummy' },
      { emoji: '😴', keywords: 'ngu ngon sleep zzz night' },
      { emoji: '🥹', keywords: 'xuc dong rung rung teary touched' },
      { emoji: '😭', keywords: 'khoc lon buon cry sob' },
      { emoji: '😢', keywords: 'khoc buon nuoc mat sad tear' },
      { emoji: '😤', keywords: 'tuc gian hang huc angry puff' },
      { emoji: '😠', keywords: 'gian tuc angry mad' },
      { emoji: '😡', keywords: 'noi nong rat gian rage furious' },
      { emoji: '😱', keywords: 'so hai bat ngo scream shock' },
      { emoji: '🤯', keywords: 'soc no nao mind blown' },
      { emoji: '🥵', keywords: 'nong hot sweat' },
      { emoji: '🥶', keywords: 'lanh dong bang cold freeze' },
      { emoji: '😷', keywords: 'khau trang benh om mask sick' },
      { emoji: '🤒', keywords: 'sot om benh fever sick' },
      { emoji: '😎', keywords: 'ngau kinh mat cool sunglasses' },
      { emoji: '🤓', keywords: 'thong minh kinh can nerd smart' },
      { emoji: '🥳', keywords: 'tiec chuc mung sinh nhat party celebrate' },
    ],
  },
  {
    id: 'hands',
    title: 'Cử chỉ',
    items: [
      { emoji: '👋', keywords: 'chao tam biet vay tay wave hello bye' },
      { emoji: '🤚', keywords: 'gio tay stop hand' },
      { emoji: '🖐️', keywords: 'ban tay high five hand' },
      { emoji: '✋', keywords: 'dung stop palm' },
      { emoji: '👌', keywords: 'ok duoc tuyet okay' },
      { emoji: '🤏', keywords: 'chut xiu it pinch tiny' },
      { emoji: '✌️', keywords: 'chao chien thang hai peace victory' },
      { emoji: '🤞', keywords: 'chuc may man hy vong crossed fingers luck' },
      { emoji: '🫰', keywords: 'tha tim tay yeu finger heart love' },
      { emoji: '🤟', keywords: 'yeu ban love you rock' },
      { emoji: '🤘', keywords: 'rock ngau cool' },
      { emoji: '🤙', keywords: 'goi nha aloha call shaka' },
      { emoji: '👈', keywords: 'chi trai left point' },
      { emoji: '👉', keywords: 'chi phai right point' },
      { emoji: '👆', keywords: 'chi len up point' },
      { emoji: '👇', keywords: 'chi xuong down point' },
      { emoji: '👍', keywords: 'thich tot dong y like thumbs up good' },
      { emoji: '👎', keywords: 'khong thich te dislike thumbs down bad' },
      { emoji: '✊', keywords: 'nam dam co len fist power' },
      { emoji: '👊', keywords: 'dam cuong punch bump' },
      { emoji: '👏', keywords: 'vo tay chuc mung clap bravo' },
      { emoji: '🙌', keywords: 'hoan ho tuyet voi hooray hands' },
      { emoji: '🫶', keywords: 'trai tim tay yeu heart hands love' },
      { emoji: '👐', keywords: 'mo tay open hands' },
      { emoji: '🤲', keywords: 'cau nguyen xin palms up' },
      { emoji: '🤝', keywords: 'bat tay hop tac handshake agree' },
      { emoji: '🙏', keywords: 'cam on xin loi cau nguyen pray thanks please' },
      { emoji: '✍️', keywords: 'viet ghi chep write pen' },
      { emoji: '💪', keywords: 'manh me co bap co len strong muscle' },
      { emoji: '☝️', keywords: 'mot luu y one up' },
      { emoji: '🫵', keywords: 'chi ban point you' },
    ],
  },
  {
    id: 'hearts',
    title: 'Trái tim & Hoa',
    items: [
      { emoji: '❤️', keywords: 'tim do yeu thuong red heart love' },
      { emoji: '🧡', keywords: 'tim cam orange heart' },
      { emoji: '💛', keywords: 'tim vang yellow heart' },
      { emoji: '💚', keywords: 'tim xanh la green heart' },
      { emoji: '💙', keywords: 'tim xanh duong blue heart' },
      { emoji: '💜', keywords: 'tim tim purple heart' },
      { emoji: '🤎', keywords: 'tim nau brown heart' },
      { emoji: '🖤', keywords: 'tim den black heart' },
      { emoji: '🤍', keywords: 'tim trang white heart' },
      { emoji: '🩷', keywords: 'tim hong pink heart' },
      { emoji: '🩵', keywords: 'tim xanh nhat light blue heart' },
      { emoji: '💕', keywords: 'hai trai tim yeu two hearts love' },
      { emoji: '💞', keywords: 'tim xoay yeu revolving hearts' },
      { emoji: '💓', keywords: 'tim dap beating heart' },
      { emoji: '💗', keywords: 'tim lon growing heart' },
      { emoji: '💖', keywords: 'tim lap lanh sparkling heart' },
      { emoji: '💘', keywords: 'mui ten tim cupid love' },
      { emoji: '💝', keywords: 'qua tang tim gift heart' },
      { emoji: '❣️', keywords: 'tim cham than love' },
      { emoji: '💔', keywords: 'tim vo buon broken heart sad' },
      { emoji: '❤️‍🔥', keywords: 'tim chay dam me heart on fire' },
      { emoji: '❤️‍🩹', keywords: 'chua lanh tim mending heart' },
      { emoji: '💌', keywords: 'thu tinh love letter' },
      { emoji: '💐', keywords: 'bo hoa chuc mung bouquet flowers' },
      { emoji: '🌹', keywords: 'hoa hong rose flower' },
      { emoji: '🌷', keywords: 'hoa tulip flower' },
      { emoji: '🌸', keywords: 'hoa anh dao sakura flower' },
      { emoji: '🌻', keywords: 'hoa huong duong sunflower' },
      { emoji: '🌺', keywords: 'hoa dam but hibiscus' },
      { emoji: '🍀', keywords: 'co bon la may man clover luck' },
    ],
  },
  {
    id: 'life',
    title: 'Đời sống & Thiên nhiên',
    items: [
      { emoji: '☕', keywords: 'ca phe coffee sang morning' },
      { emoji: '🍵', keywords: 'tra tea nong' },
      { emoji: '🧋', keywords: 'tra sua boba bubble tea' },
      { emoji: '🥤', keywords: 'nuoc ngot cup drink' },
      { emoji: '🍺', keywords: 'bia chuc mung beer cheers' },
      { emoji: '🍜', keywords: 'pho bun mi ramen noodles food' },
      { emoji: '🍚', keywords: 'com an rice meal food' },
      { emoji: '🥖', keywords: 'banh mi bread food' },
      { emoji: '🍰', keywords: 'banh kem sinh nhat cake dessert' },
      { emoji: '🍉', keywords: 'dua hau trai cay watermelon fruit' },
      { emoji: '🥭', keywords: 'xoai trai cay mango fruit' },
      { emoji: '🔥', keywords: 'lua chay hot fire lit' },
      { emoji: '✨', keywords: 'lap lanh dep sparkles magic' },
      { emoji: '🎉', keywords: 'chuc mung phao giay party celebrate' },
      { emoji: '💯', keywords: 'tram diem tuyet doi 100 perfect' },
      { emoji: '⭐', keywords: 'ngoi sao star' },
      { emoji: '☀️', keywords: 'nang mat troi sang sun morning' },
      { emoji: '🌙', keywords: 'trang dem ngu ngon moon night' },
      { emoji: '🌧️', keywords: 'mua troi mua rain cloud' },
      { emoji: '🌈', keywords: 'cau vong rainbow' },
      { emoji: '⛰️', keywords: 'nui tay nguyen mountain hill' },
      { emoji: '🌳', keywords: 'cay rung thien nhien tree forest' },
      { emoji: '🌊', keywords: 'bien song ocean wave' },
      { emoji: '🏠', keywords: 'nha dai home house' },
      { emoji: '🛵', keywords: 'xe may scooter motorbike' },
      { emoji: '✈️', keywords: 'may bay du lich airplane travel' },
      { emoji: '🎵', keywords: 'am nhac bai hat music song' },
      { emoji: '🎸', keywords: 'dan guitar nhac' },
      { emoji: '📷', keywords: 'may anh chup hinh camera photo' },
      { emoji: '📱', keywords: 'dien thoai phone mobile' },
      { emoji: '💻', keywords: 'may tinh laptop computer' },
      { emoji: '🎮', keywords: 'choi game controller' },
      { emoji: '💡', keywords: 'y tuong den idea light' },
      { emoji: '📌', keywords: 'ghim quan trong pin note' },
    ],
  },
];

const RECENT_STORAGE_KEY = 'radekey_recent_emojis_v1';

function loadRecentEmojis(): string[] {
  try {
    const raw = localStorage.getItem(RECENT_STORAGE_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed.filter((x): x is string => typeof x === 'string') : [];
  } catch {
    return [];
  }
}

function normalizeQuery(str: string): string {
  return str
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/đ/g, 'd')
    .replace(/Đ/g, 'D')
    .toLowerCase()
    .trim();
}

interface EmojiPanelProps {
  theme: KeyboardThemeTokens;
  heightPx: number;
  recentEmojis?: string[];
  onSelect: (emoji: string) => void;
  onBackspace: () => void;
  onBack: () => void;
  labels?: {
    searchPlaceholder: string;
    recentTitle: string;
    noResults: string;
    backLabel: string;
    deleteLabel: string;
  };
}

export const EmojiPanel: React.FC<EmojiPanelProps> = ({
  theme,
  heightPx,
  recentEmojis: externalRecent,
  onSelect,
  onBackspace,
  onBack,
  labels,
}) => {
  const [query, setQuery] = useState('');
  const [useViTelex, setUseViTelex] = useState(true);
  const [localRecent, setLocalRecent] = useState<string[]>(() => externalRecent ?? loadRecentEmojis());
  const inputRef = useRef<HTMLInputElement>(null);
  const isComposingRef = useRef(false);

  const recentList = externalRecent ?? localRecent;

  const allEntries = useMemo(() => {
    const seen = new Set<string>();
    const list: EmojiEntry[] = [];
    for (const section of EMOJI_SECTIONS) {
      for (const item of section.items) {
        if (!seen.has(item.emoji)) {
          seen.add(item.emoji);
          list.push(item);
        }
      }
    }
    return list;
  }, []);

  const searchResults = useMemo(() => {
    const q = normalizeQuery(query);
    if (!q) return null;
    const tokens = q.split(/\s+/).filter(Boolean);
    return allEntries.filter((entry) => {
      const hay = normalizeQuery(`${entry.keywords} ${entry.emoji}`);
      return tokens.every((tok) => hay.includes(tok));
    });
  }, [allEntries, query]);

  const handlePick = (emoji: string) => {
    const next = [emoji, ...recentList.filter((x) => x !== emoji)].slice(0, 28);
    setLocalRecent(next);
    try {
      localStorage.setItem(RECENT_STORAGE_KEY, JSON.stringify(next));
    } catch {
      // Ignore storage quota issues
    }
    onSelect(emoji);
  };

  const searchPlaceholder = labels?.searchPlaceholder ?? 'Tìm emoji (vd: cười, tim, cà phê...)';
  const recentTitle = labels?.recentTitle ?? 'Gần đây';
  const noResults = labels?.noResults ?? 'Không tìm thấy emoji phù hợp';

  return (
    <div
      className="flex flex-col select-none"
      style={{ height: heightPx, backgroundColor: theme.boardBg, color: theme.keyText }}
    >
      {/* Top search row */}
      <div
        className="flex items-center gap-2 px-2.5 py-2 border-b shrink-0"
        style={{ borderColor: theme.divider, backgroundColor: theme.toolbarBg }}
      >
        <button
          type="button"
          onClick={onBack}
          aria-label={labels?.backLabel ?? 'Quay lại bàn phím'}
          className="h-9 px-2.5 rounded-lg flex items-center justify-center shrink-0 transition-transform active:scale-95"
          style={{ backgroundColor: theme.fnKeyBg, color: theme.fnKeyText }}
        >
          <ArrowLeft className="w-4 h-4" />
        </button>

        <div
          onClick={() => inputRef.current?.focus()}
          className="flex-1 flex items-center gap-1.5 h-9 px-3 rounded-lg cursor-text"
          style={{ backgroundColor: theme.keyBg, color: theme.keyText }}
        >
          <Search className="w-3.5 h-3.5 shrink-0 opacity-60" />
          <input
            ref={inputRef}
            type="text"
            inputMode="text"
            value={query}
            onCompositionStart={() => {
              isComposingRef.current = true;
            }}
            onCompositionEnd={() => {
              isComposingRef.current = false;
            }}
            onKeyDown={(e) => {
              if (!useViTelex || isComposingRef.current || e.ctrlKey || e.metaKey || e.altKey) return;
              if (e.key.length === 1 && /^[a-zA-Z]$/.test(e.key)) {
                e.preventDefault();
                const el = e.currentTarget;
                const start = el.selectionStart ?? query.length;
                const end = el.selectionEnd ?? query.length;
                const res = insertWithInputMode(query, start, end, e.key, 'vi-telex');
                setQuery(res.text);
                requestAnimationFrame(() => {
                  el.setSelectionRange(res.caret, res.caret);
                });
              }
            }}
            onChange={(e) => setQuery(e.target.value)}
            placeholder={searchPlaceholder}
            className="w-full min-w-0 bg-transparent text-xs outline-none placeholder:opacity-55 select-text"
          />
          <button
            type="button"
            onClick={(e) => {
              e.stopPropagation();
              setUseViTelex((v) => !v);
              inputRef.current?.focus();
            }}
            title={useViTelex ? 'Đang gõ tiếng Việt Telex (chạm để chuyển EN)' : 'Đang gõ EN (chạm để bật Telex)'}
            className="h-5 px-1.5 rounded text-[10px] font-bold shrink-0 transition-colors"
            style={{
              backgroundColor: useViTelex ? theme.accentBg : theme.fnKeyBg,
              color: useViTelex ? theme.accentText : theme.keyHintText,
            }}
          >
            {useViTelex ? 'VI' : 'EN'}
          </button>
          {query && (
            <button
              type="button"
              onClick={(e) => {
                e.stopPropagation();
                setQuery('');
                inputRef.current?.focus();
              }}
              aria-label="Xóa tìm kiếm"
              className="opacity-60 hover:opacity-100 shrink-0"
            >
              <X className="w-3.5 h-3.5" />
            </button>
          )}
        </div>

        <button
          type="button"
          onClick={onBackspace}
          aria-label={labels?.deleteLabel ?? 'Xóa'}
          className="h-9 w-10 rounded-lg flex items-center justify-center shrink-0 transition-transform active:scale-95"
          style={{ backgroundColor: theme.fnKeyBg, color: theme.fnKeyText }}
        >
          <Delete className="w-4 h-4" />
        </button>
      </div>

      {/* Vertically scrolling emoji body (no horizontal category chips) */}
      <div className="flex-1 overflow-y-auto kb-scrollbar px-2.5 py-2 space-y-3">
        {searchResults !== null ? (
          searchResults.length > 0 ? (
            <div className="grid grid-cols-7 sm:grid-cols-9 gap-1">
              {searchResults.map((entry) => (
                <button
                  key={entry.emoji}
                  type="button"
                  onClick={() => handlePick(entry.emoji)}
                  className="h-10 rounded-lg flex items-center justify-center text-2xl transition-transform active:scale-90"
                >
                  {entry.emoji}
                </button>
              ))}
            </div>
          ) : (
            <div
              className="h-full min-h-[120px] flex items-center justify-center text-xs"
              style={{ color: theme.keyHintText }}
            >
              {noResults}
            </div>
          )
        ) : (
          <>
            {recentList.length > 0 && (
              <section className="space-y-1.5">
                <h4
                  className="text-[11px] font-semibold uppercase tracking-wide px-1"
                  style={{ color: theme.keyHintText }}
                >
                  {recentTitle}
                </h4>
                <div className="grid grid-cols-7 sm:grid-cols-9 gap-1">
                  {recentList.map((emoji) => (
                    <button
                      key={`recent-${emoji}`}
                      type="button"
                      onClick={() => handlePick(emoji)}
                      className="h-10 rounded-lg flex items-center justify-center text-2xl transition-transform active:scale-90"
                    >
                      {emoji}
                    </button>
                  ))}
                </div>
              </section>
            )}

            {EMOJI_SECTIONS.map((section) => (
              <section key={section.id} className="space-y-1.5">
                <h4
                  className="text-[11px] font-semibold uppercase tracking-wide px-1"
                  style={{ color: theme.keyHintText }}
                >
                  {section.title}
                </h4>
                <div className="grid grid-cols-7 sm:grid-cols-9 gap-1">
                  {section.items.map((entry) => (
                    <button
                      key={`${section.id}-${entry.emoji}`}
                      type="button"
                      onClick={() => handlePick(entry.emoji)}
                      className="h-10 rounded-lg flex items-center justify-center text-2xl transition-transform active:scale-90"
                    >
                      {entry.emoji}
                    </button>
                  ))}
                </div>
              </section>
            ))}
          </>
        )}
      </div>
    </div>
  );
};
