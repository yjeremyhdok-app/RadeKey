import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowBigUp,
  ArrowBigUpDash,
  ChevronDown,
  ChevronLeft,
  ChevronRight,
  Clipboard,
  CornerDownLeft,
  Delete,
  Globe,
  Languages,
  Maximize2,
  Mic,
  Search,
  Send,
  Settings,
  Smile,
  Smartphone,
  TextCursorInput,
} from 'lucide-react';
import {
  ClipboardItem,
  INPUT_MODE_META,
  KEYBOARD_THEMES,
  KeyboardHeightPreset,
  KeyboardLayer,
  KeyboardPanel,
  KeyboardSettings,
  PreviewAppMode,
  ShiftState,
} from '../types/keyboard';
import { EDE_QUICK_CHARS, LONG_PRESS_MAP } from '../utils/typingEngine';
import { matchGlideWord } from '../utils/suggestions';
import { EmojiPanel } from './EmojiPanel';
import { ClipboardPanel } from './ClipboardPanel';
import { TextEditPanel } from './TextEditPanel';
import { TranslatePanel } from './TranslatePanel';

const ROW_1 = ['q', 'w', 'e', 'r', 't', 'y', 'u', 'i', 'o', 'p'];
const ROW_2 = ['a', 's', 'd', 'f', 'g', 'h', 'j', 'k', 'l'];
const ROW_3 = ['z', 'x', 'c', 'v', 'b', 'n', 'm'];

const NUM_ROW = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '0'];

const SYM1_ROW_1 = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '0'];
const SYM1_ROW_2 = ['@', '#', '₫', '_', '&', '-', '+', '(', ')', '/'];
const SYM1_ROW_3 = ['*', '"', "'", ':', ';', '!', '?'];

const SYM2_ROW_1 = ['~', '`', '|', '•', '√', 'π', '÷', '×', '¶', 'Δ'];
const SYM2_ROW_2 = ['£', '€', '$', '¢', '^', '°', '=', '{', '}', '\\'];
const SYM2_ROW_3 = ['%', '©', '®', '™', '✓', '[', ']'];

const HEIGHT_MULTIPLIER: Record<KeyboardHeightPreset, number> = {
  compact: 40,
  normal: 46,
  tall: 52,
  extra: 58,
};

const ROW_HINTS: Record<string, string> = {
  q: '1',
  w: '2',
  e: '3',
  r: '4',
  t: '5',
  y: '6',
  u: '7',
  i: '8',
  o: '9',
  p: '0',
};

interface TrailPoint {
  x: number;
  y: number;
}

interface ActiveKeyPopup {
  key: string;
  label: string;
  rect: { left: number; top: number; width: number };
}

interface LongPressState {
  baseKey: string;
  options: string[];
  selectedIndex: number;
  anchorX: number;
  anchorTop: number;
}

interface AndroidKeyboardProps {
  settings: KeyboardSettings;
  previewMode: PreviewAppMode;
  suggestions: string[];
  currentText: string;
  clipboardItems: ClipboardItem[];
  shiftState: ShiftState;
  onShiftChange: (next: ShiftState) => void;
  onKeyChar: (ch: string) => void;
  onBackspace: () => void;
  onDeleteWord: () => void;
  onSpace: () => void;
  onEnter: () => void;
  onMoveCaret: (delta: number, extend?: boolean) => void;
  onMoveLine: (dir: 'up' | 'down') => void;
  onMoveEdge: (edge: 'start' | 'end') => void;
  onSelectAll: () => void;
  onCopyText: () => void;
  onCutText: () => void;
  onPasteSystem: () => void;
  hasSelection: boolean;
  onSuggestionPick: (word: string) => void;
  onGlideWord: (word: string) => void;
  onCycleInputMode: () => void;
  onToggleOneHanded: (side?: 'left' | 'right' | 'off') => void;
  onOpenSettings: () => void;
  onVoiceSimulate: () => void;
  onPasteClipboard: (text: string) => void;
  onTogglePinClipboard: (id: string) => void;
  onDeleteClipboard: (id: string) => void;
  onSaveCurrentToClipboard: () => void;
  onCollapse: () => void;
}

export const AndroidKeyboard: React.FC<AndroidKeyboardProps> = ({
  settings,
  previewMode,
  suggestions,
  currentText,
  clipboardItems,
  shiftState,
  onShiftChange,
  onKeyChar,
  onBackspace,
  onDeleteWord,
  onSpace,
  onEnter,
  onMoveCaret,
  onMoveLine,
  onMoveEdge,
  onSelectAll,
  onCopyText,
  onCutText,
  onPasteSystem,
  hasSelection,
  onSuggestionPick,
  onGlideWord,
  onCycleInputMode,
  onToggleOneHanded,
  onOpenSettings,
  onVoiceSimulate,
  onPasteClipboard,
  onTogglePinClipboard,
  onDeleteClipboard,
  onSaveCurrentToClipboard,
  onCollapse,
}) => {
  const theme = KEYBOARD_THEMES[settings.theme];
  const [layer, setLayer] = useState<KeyboardLayer>('alpha');
  const [panel, setPanel] = useState<KeyboardPanel>('keys');
  const [showToolsStrip, setShowToolsStrip] = useState<boolean>(false);
  const [activeKey, setActiveKey] = useState<string | null>(null);
  const [popup, setPopup] = useState<ActiveKeyPopup | null>(null);
  const [longPress, setLongPress] = useState<LongPressState | null>(null);
  const [trail, setTrail] = useState<TrailPoint[]>([]);

  const surfaceRef = useRef<HTMLDivElement>(null);
  const longPressTimerRef = useRef<number | null>(null);
  const deleteTimerRef = useRef<number | null>(null);
  const deleteIntervalRef = useRef<number | null>(null);
  const lastShiftTapRef = useRef<number>(0);

  const glideActiveRef = useRef<boolean>(false);
  const glideSequenceRef = useRef<string[]>([]);
  const pointerDownKeyRef = useRef<string | null>(null);
  const pointerStartRef = useRef<{ x: number; y: number } | null>(null);
  const longPressActiveRef = useRef<boolean>(false);

  const spaceDragRef = useRef<{ active: boolean; lastX: number; moved: boolean } | null>(null);
  const [spaceSliding, setSpaceSliding] = useState(false);

  const backspaceSwipeRef = useRef<{ startX: number; deletedWord: boolean } | null>(null);

  const keyHeight = HEIGHT_MULTIPLIER[settings.heightPreset];

  const isUpper = shiftState !== 'off';

  const displayChar = useCallback(
    (ch: string) => {
      if (layer === 'alpha' && isUpper && /^[a-z]$/.test(ch)) {
        return ch.toUpperCase();
      }
      return ch;
    },
    [layer, isUpper]
  );

  const clearLongPressTimer = () => {
    if (longPressTimerRef.current !== null) {
      window.clearTimeout(longPressTimerRef.current);
      longPressTimerRef.current = null;
    }
  };

  const stopBackspaceRepeat = () => {
    if (deleteTimerRef.current !== null) {
      window.clearTimeout(deleteTimerRef.current);
      deleteTimerRef.current = null;
    }
    if (deleteIntervalRef.current !== null) {
      window.clearInterval(deleteIntervalRef.current);
      deleteIntervalRef.current = null;
    }
  };

  useEffect(() => {
    return () => {
      clearLongPressTimer();
      stopBackspaceRepeat();
    };
  }, []);

  const getRelativePopupRect = (el: HTMLElement) => {
    const surface = surfaceRef.current;
    if (!surface) return null;
    const sRect = surface.getBoundingClientRect();
    const kRect = el.getBoundingClientRect();
    return {
      left: kRect.left - sRect.left + kRect.width / 2,
      top: kRect.top - sRect.top,
      width: kRect.width,
    };
  };

  const getAlternates = (baseKey: string): string[] => {
    const lower = baseKey.toLowerCase();
    const raw = LONG_PRESS_MAP[lower];
    if (!raw) return [];
    const list =
      layer === 'alpha' && isUpper
        ? raw.map((ch) => (/[a-zà-ỹăâđêôơưƀčñ]/i.test(ch) ? ch.toUpperCase() : ch))
        : raw;
    return list;
  };

  const findKeyAtPoint = (clientX: number, clientY: number): string | null => {
    const el = document.elementFromPoint(clientX, clientY) as HTMLElement | null;
    const keyBtn = el?.closest('[data-kb-key]') as HTMLElement | null;
    return keyBtn?.dataset.kbKey ?? null;
  };

  const handleKeyPointerDown = (
    e: React.PointerEvent<HTMLButtonElement>,
    keyVal: string
  ) => {
    e.preventDefault();
    if (e.currentTarget.hasPointerCapture?.(e.pointerId)) {
      e.currentTarget.releasePointerCapture(e.pointerId);
    }

    const shown = displayChar(keyVal);
    setActiveKey(keyVal);
    pointerDownKeyRef.current = keyVal;
    pointerStartRef.current = { x: e.clientX, y: e.clientY };
    glideActiveRef.current = false;
    glideSequenceRef.current = /^[a-z]$/i.test(keyVal) ? [keyVal.toLowerCase()] : [];
    longPressActiveRef.current = false;

    const rect = getRelativePopupRect(e.currentTarget);
    if (rect && settings.showKeyPopup) {
      setPopup({ key: keyVal, label: shown, rect });
    }

    const alternates = getAlternates(keyVal);
    if (alternates.length > 0 && rect) {
      clearLongPressTimer();
      longPressTimerRef.current = window.setTimeout(() => {
        longPressActiveRef.current = true;
        setPopup(null);
        setLongPress({
          baseKey: keyVal,
          options: alternates,
          selectedIndex: 0,
          anchorX: rect.left,
          anchorTop: rect.top,
        });
      }, 310);
    }
  };

  const handleSurfacePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    if (!pointerDownKeyRef.current) return;

    const surface = surfaceRef.current;
    if (!surface) return;

    if (longPressActiveRef.current && longPress) {
      const sRect = surface.getBoundingClientRect();
      const relX = e.clientX - sRect.left;
      const itemWidth = 34;
      const totalWidth = longPress.options.length * itemWidth;
      const startX = Math.max(
        6,
        Math.min(sRect.width - totalWidth - 6, longPress.anchorX - totalWidth / 2)
      );
      const idx = Math.floor((relX - startX) / itemWidth);
      const clamped = Math.max(0, Math.min(longPress.options.length - 1, idx));
      if (clamped !== longPress.selectedIndex) {
        setLongPress((prev) => (prev ? { ...prev, selectedIndex: clamped } : null));
      }
      return;
    }

    const start = pointerStartRef.current;
    if (start) {
      const dist = Math.hypot(e.clientX - start.x, e.clientY - start.y);
      if (dist > 14) {
        clearLongPressTimer();
      }
      if (
        settings.glideTyping &&
        layer === 'alpha' &&
        dist > 26 &&
        /^[a-z]$/i.test(pointerDownKeyRef.current)
      ) {
        glideActiveRef.current = true;
        setPopup(null);
        const sRect = surface.getBoundingClientRect();
        setTrail((prev) => [
          ...prev.slice(-28),
          { x: e.clientX - sRect.left, y: e.clientY - sRect.top },
        ]);
        const under = findKeyAtPoint(e.clientX, e.clientY);
        if (under && /^[a-z]$/i.test(under)) {
          const seq = glideSequenceRef.current;
          if (seq[seq.length - 1] !== under.toLowerCase()) {
            seq.push(under.toLowerCase());
            setActiveKey(under);
          }
        }
      }
    }
  };

  const handleSurfacePointerUp = () => {
    clearLongPressTimer();

    if (longPressActiveRef.current && longPress) {
      const chosen = longPress.options[longPress.selectedIndex];
      if (chosen) onKeyChar(chosen);
      setLongPress(null);
      longPressActiveRef.current = false;
      setActiveKey(null);
      setPopup(null);
      pointerDownKeyRef.current = null;
      return;
    }

    if (glideActiveRef.current && glideSequenceRef.current.length >= 2) {
      const matched = matchGlideWord(glideSequenceRef.current, settings.inputMode);
      if (matched) {
        onGlideWord(isUpper ? matched.charAt(0).toUpperCase() + matched.slice(1) : matched);
      } else if (pointerDownKeyRef.current) {
        onKeyChar(displayChar(pointerDownKeyRef.current));
      }
      glideActiveRef.current = false;
      glideSequenceRef.current = [];
      setTrail([]);
      setActiveKey(null);
      setPopup(null);
      pointerDownKeyRef.current = null;
      return;
    }

    if (pointerDownKeyRef.current) {
      onKeyChar(displayChar(pointerDownKeyRef.current));
    }
    setTrail([]);
    setActiveKey(null);
    setPopup(null);
    pointerDownKeyRef.current = null;
  };

  const handleShiftTap = () => {
    const now = Date.now();
    if (now - lastShiftTapRef.current < 280) {
      onShiftChange(shiftState === 'caps' ? 'off' : 'caps');
    } else {
      onShiftChange(shiftState === 'off' ? 'once' : 'off');
    }
    lastShiftTapRef.current = now;
  };

  const handleBackspaceDown = (e: React.PointerEvent<HTMLButtonElement>) => {
    e.preventDefault();
    backspaceSwipeRef.current = { startX: e.clientX, deletedWord: false };
    e.currentTarget.setPointerCapture?.(e.pointerId);
    stopBackspaceRepeat();
    deleteTimerRef.current = window.setTimeout(() => {
      if (backspaceSwipeRef.current?.deletedWord) return;
      onBackspace();
      deleteIntervalRef.current = window.setInterval(() => {
        onBackspace();
      }, 65);
    }, 340);
  };

  const handleBackspaceMove = (e: React.PointerEvent<HTMLButtonElement>) => {
    const state = backspaceSwipeRef.current;
    if (!state || state.deletedWord) return;
    if (state.startX - e.clientX > 28) {
      stopBackspaceRepeat();
      state.deletedWord = true;
      onDeleteWord();
    }
  };

  const handleBackspaceUp = (e: React.PointerEvent<HTMLButtonElement>) => {
    stopBackspaceRepeat();
    const state = backspaceSwipeRef.current;
    backspaceSwipeRef.current = null;
    if (e.currentTarget.hasPointerCapture?.(e.pointerId)) {
      e.currentTarget.releasePointerCapture(e.pointerId);
    }
    if (state && !state.deletedWord) {
      onBackspace();
    }
  };

  const handleSpaceDown = (e: React.PointerEvent<HTMLButtonElement>) => {
    e.preventDefault();
    e.currentTarget.setPointerCapture?.(e.pointerId);
    spaceDragRef.current = { active: true, lastX: e.clientX, moved: false };
  };

  const handleSpaceMove = (e: React.PointerEvent<HTMLButtonElement>) => {
    const drag = spaceDragRef.current;
    if (!drag || !drag.active) return;
    const dx = e.clientX - drag.lastX;
    const step = 11;
    if (Math.abs(dx) >= step) {
      const steps = Math.trunc(dx / step);
      drag.lastX += steps * step;
      if (!drag.moved) {
        drag.moved = true;
        setSpaceSliding(true);
      }
      onMoveCaret(steps, false);
    }
  };

  const handleSpaceUp = (e: React.PointerEvent<HTMLButtonElement>) => {
    const drag = spaceDragRef.current;
    spaceDragRef.current = null;
    setSpaceSliding(false);
    if (e.currentTarget.hasPointerCapture?.(e.pointerId)) {
      e.currentTarget.releasePointerCapture(e.pointerId);
    }
    if (drag && !drag.moved) {
      onSpace();
    }
  };

  const enterIcon = useMemo(() => {
    if (previewMode === 'messages') return <Send className="w-[18px] h-[18px]" />;
    if (previewMode === 'search') return <Search className="w-[18px] h-[18px]" />;
    return <CornerDownLeft className="w-[19px] h-[19px]" />;
  }, [previewMode]);

  const enterLabel = useMemo(() => {
    if (previewMode === 'messages') return 'Gửi tin nhắn';
    if (previewMode === 'search') return 'Tìm kiếm';
    return 'Xuống dòng';
  }, [previewMode]);

  const panelHeight = useMemo(() => {
    const rows = settings.showNumberRow ? 5 : 4;
    const edeBonus = settings.inputMode === 'ede' ? 38 : 0;
    return rows * (keyHeight + 7) + edeBonus + 52;
  }, [keyHeight, settings.inputMode, settings.showNumberRow]);

  const keyRadius =
    settings.keyStyle === 'iphone'
      ? '6px'
      : settings.keyStyle === 'gboard'
        ? '10px'
        : '8px';

  const keyStyle = (active: boolean, isFn = false): React.CSSProperties => {
    const showBorder = settings.showKeyBorders || settings.keyStyle === 'iphone';
    const shadow =
      settings.keyStyle === 'iphone'
        ? '0 1px 0 rgba(15, 23, 42, 0.28)'
        : settings.keyStyle === 'hybrid'
          ? '0 1px 1px rgba(15, 23, 42, 0.14)'
          : theme.keyShadow;
    return {
      backgroundColor: isFn
        ? active
          ? theme.fnKeyActiveBg
          : theme.fnKeyBg
        : active
          ? theme.keyActiveBg
          : theme.keyBg,
      color: isFn ? theme.fnKeyText : theme.keyText,
      border: showBorder ? `1px solid ${theme.keyBorder}` : '1px solid transparent',
      boxShadow: showBorder ? shadow : 'none',
      borderRadius: keyRadius,
      height: keyHeight,
    };
  };

  const renderCharKey = (keyVal: string, showHint = false) => {
    const shown = displayChar(keyVal);
    const active = activeKey === keyVal;
    const hint = showHint ? ROW_HINTS[keyVal] : undefined;
    const hasEdeAlt = settings.inputMode === 'ede' && ['b', 'c', 'd', 'n'].includes(keyVal);

    return (
      <button
        key={keyVal}
        type="button"
        data-kb-key={keyVal}
        onPointerDown={(e) => handleKeyPointerDown(e, keyVal)}
        className="relative flex-1 min-w-0 rounded-[8px] flex items-center justify-center font-normal transition-[transform,background-color] duration-75 active:scale-[0.96]"
        style={{
          ...keyStyle(active),
          fontSize: layer === 'alpha' ? '1.22rem' : '1.1rem',
        }}
      >
        {hint && !settings.showNumberRow && (
          <span
            className="absolute top-[2px] right-[4px] text-[10px] leading-none font-medium tabular-nums"
            style={{ color: theme.keyHintText }}
          >
            {hint}
          </span>
        )}
        {hasEdeAlt && (
          <span
            className="absolute top-[2px] right-[4px] text-[9px] leading-none"
            style={{ color: theme.keyHintText }}
          >
            {keyVal === 'b' ? 'ƀ' : keyVal === 'c' ? 'č' : keyVal === 'd' ? 'đ' : 'ñ'}
          </span>
        )}
        <span className="leading-none">{shown}</span>
      </button>
    );
  };

  const renderTrailSvg = () => {
    if (trail.length < 2) return null;
    const d = trail
      .map((pt, idx) => `${idx === 0 ? 'M' : 'L'} ${pt.x.toFixed(1)} ${pt.y.toFixed(1)}`)
      .join(' ');
    return (
      <svg className="pointer-events-none absolute inset-0 w-full h-full z-20">
        <path
          d={d}
          fill="none"
          stroke={theme.trailColor}
          strokeWidth={7}
          strokeLinecap="round"
          strokeLinejoin="round"
          strokeOpacity={0.7}
        />
        <path
          d={d}
          fill="none"
          stroke="#ffffff"
          strokeWidth={2}
          strokeLinecap="round"
          strokeLinejoin="round"
          strokeOpacity={0.55}
        />
      </svg>
    );
  };

  const toolbarContent = (
    <div
      className="flex items-center gap-1 px-2 h-11 border-b"
      style={{ backgroundColor: theme.toolbarBg, borderColor: theme.divider }}
    >
      {/* Left Gboard-style grid toggle */}
      <button
        type="button"
        onClick={() => setShowToolsStrip((v) => !v)}
        aria-label={showToolsStrip ? 'Hiện gợi ý từ' : 'Mở thanh công cụ'}
        className="w-8 h-8 rounded-full flex items-center justify-center shrink-0 transition-colors"
        style={{
          backgroundColor: showToolsStrip ? theme.suggestionActiveBg : 'transparent',
          color: theme.keyText,
        }}
      >
        {showToolsStrip ? (
          <ChevronLeft className="w-4 h-4" />
        ) : (
          <div className="grid grid-cols-2 gap-[3px]">
            <span className="w-[5px] h-[5px] rounded-[1px]" style={{ backgroundColor: theme.keyHintText }} />
            <span className="w-[5px] h-[5px] rounded-[1px]" style={{ backgroundColor: theme.keyHintText }} />
            <span className="w-[5px] h-[5px] rounded-[1px]" style={{ backgroundColor: theme.keyHintText }} />
            <span className="w-[5px] h-[5px] rounded-[1px]" style={{ backgroundColor: theme.keyHintText }} />
          </div>
        )}
      </button>

      {/* Quick 1-tap Translate trigger even while suggestions are visible */}
      {!showToolsStrip && settings.showSuggestions && (
        <button
          type="button"
          onClick={() => setPanel(panel === 'translate' ? 'keys' : 'translate')}
          aria-label="Dịch văn bản"
          title="Dịch văn bản"
          className="w-8 h-8 rounded-full flex items-center justify-center shrink-0 transition-colors hover:opacity-80"
          style={{
            backgroundColor: panel === 'translate' ? theme.suggestionActiveBg : 'transparent',
            color: theme.keyText,
          }}
        >
          <Languages className="w-4 h-4" />
        </button>
      )}

      {showToolsStrip || !settings.showSuggestions ? (
        <div className="flex-1 flex items-center justify-around gap-1 overflow-x-auto kb-scrollbar">
          <button
            type="button"
            onClick={() => setPanel(panel === 'translate' ? 'keys' : 'translate')}
            title="Dịch văn bản"
            className="h-8 px-2.5 rounded-full flex items-center gap-1.5 text-xs font-medium shrink-0 transition-colors"
            style={{
              backgroundColor:
                panel === 'translate' ? theme.suggestionActiveBg : 'transparent',
              color: theme.keyText,
            }}
          >
            <Languages className="w-4 h-4" />
            <span className="hidden sm:inline">Dịch</span>
          </button>

          <button
            type="button"
            onClick={() => setPanel(panel === 'emoji' ? 'keys' : 'emoji')}
            title="Emoji"
            className="h-8 px-2.5 rounded-full flex items-center gap-1.5 text-xs font-medium shrink-0 transition-colors"
            style={{
              backgroundColor: panel === 'emoji' ? theme.suggestionActiveBg : 'transparent',
              color: theme.keyText,
            }}
          >
            <Smile className="w-4 h-4" />
            <span className="hidden sm:inline">Emoji</span>
          </button>

          <button
            type="button"
            onClick={() => setPanel(panel === 'clipboard' ? 'keys' : 'clipboard')}
            title="Bảng nhớ tạm"
            className="h-8 px-2.5 rounded-full flex items-center gap-1.5 text-xs font-medium shrink-0 transition-colors"
            style={{
              backgroundColor: panel === 'clipboard' ? theme.suggestionActiveBg : 'transparent',
              color: theme.keyText,
            }}
          >
            <Clipboard className="w-4 h-4" />
            <span className="hidden sm:inline">Nhớ tạm</span>
          </button>

          <button
            type="button"
            onClick={() => setPanel(panel === 'edit' ? 'keys' : 'edit')}
            title="Điều khiển con trỏ"
            className="h-8 px-2.5 rounded-full flex items-center gap-1.5 text-xs font-medium shrink-0 transition-colors"
            style={{
              backgroundColor: panel === 'edit' ? theme.suggestionActiveBg : 'transparent',
              color: theme.keyText,
            }}
          >
            <TextCursorInput className="w-4 h-4" />
            <span className="hidden sm:inline">Con trỏ</span>
          </button>

          <button
            type="button"
            onClick={() =>
              onToggleOneHanded(settings.oneHanded === 'off' ? 'right' : 'off')
            }
            title="Chế độ một tay"
            className="h-8 px-2.5 rounded-full flex items-center gap-1.5 text-xs font-medium shrink-0 transition-colors"
            style={{
              backgroundColor:
                settings.oneHanded !== 'off' ? theme.suggestionActiveBg : 'transparent',
              color: theme.keyText,
            }}
          >
            <Smartphone className="w-4 h-4" />
            <span className="hidden sm:inline">Một tay</span>
          </button>

          <button
            type="button"
            onClick={onOpenSettings}
            title="Cài đặt bàn phím"
            className="h-8 px-2.5 rounded-full flex items-center gap-1.5 text-xs font-medium shrink-0 transition-colors"
            style={{ color: theme.keyText }}
          >
            <Settings className="w-4 h-4" />
            <span className="hidden sm:inline">Tùy chỉnh</span>
          </button>
        </div>
      ) : (
        <div className="flex-1 grid grid-cols-3 items-center divide-x h-7" style={{ borderColor: theme.divider }}>
          {suggestions.slice(0, 3).map((word, idx) => (
            <button
              key={`${word}-${idx}`}
              type="button"
              onClick={() => onSuggestionPick(word)}
              className="h-8 px-1.5 flex items-center justify-center text-[13px] truncate rounded-md transition-colors hover:opacity-80"
              style={{
                color: theme.suggestionText,
                fontWeight: idx === 1 ? 600 : 400,
                borderColor: theme.divider,
              }}
            >
              {word}
            </button>
          ))}
        </div>
      )}

      {/* Right mic / clipboard shortcut */}
      <button
        type="button"
        onClick={onVoiceSimulate}
        aria-label="Chèn câu mẫu bằng giọng nói"
        title="Nhập giọng nói mô phỏng"
        className="w-8 h-8 rounded-full flex items-center justify-center shrink-0 transition-colors hover:opacity-80"
        style={{ color: theme.keyText }}
      >
        <Mic className="w-4 h-4" />
      </button>
    </div>
  );

  const keyboardBody = (
    <div
      ref={surfaceRef}
      onPointerMove={handleSurfacePointerMove}
      onPointerUp={handleSurfacePointerUp}
      onPointerCancel={handleSurfacePointerUp}
      onPointerLeave={handleSurfacePointerUp}
      className="relative flex flex-col gap-[7px] px-[5px] pt-2 pb-1.5 kb-surface"
      style={{ backgroundColor: theme.boardBg }}
    >
      {renderTrailSvg()}

      {/* Long-press alternate popover */}
      {longPress && (
        <div
          className="absolute z-30 flex items-center rounded-xl p-1 shadow-xl"
          style={{
            backgroundColor: theme.popupBg,
            color: theme.popupText,
            border: `1px solid ${theme.keyBorder}`,
            top: Math.max(2, longPress.anchorTop - 52),
            left: Math.max(
              6,
              Math.min(
                (surfaceRef.current?.clientWidth ?? 360) - longPress.options.length * 34 - 14,
                longPress.anchorX - (longPress.options.length * 34) / 2
              )
            ),
          }}
        >
          {longPress.options.map((opt, idx) => (
            <div
              key={opt}
              className="w-[34px] h-[38px] rounded-lg flex items-center justify-center text-base font-medium"
              style={{
                backgroundColor:
                  idx === longPress.selectedIndex ? theme.accentBg : 'transparent',
                color: idx === longPress.selectedIndex ? theme.accentText : theme.popupText,
              }}
            >
              {opt}
            </div>
          ))}
        </div>
      )}

      {/* Single-key tap preview popup */}
      {popup && !longPress && (
        <div
          className="pointer-events-none absolute z-30 min-w-[44px] h-[50px] px-2 rounded-xl flex items-center justify-center text-2xl font-medium shadow-lg animate-kb-pop"
          style={{
            backgroundColor: theme.popupBg,
            color: theme.popupText,
            border: `1px solid ${theme.keyBorder}`,
            left: popup.rect.left,
            top: Math.max(-36, popup.rect.top - 56),
          }}
        >
          {popup.label}
        </div>
      )}

      {/* Êđê quick special char strip */}
      {layer === 'alpha' && settings.inputMode === 'ede' && (
        <div className="flex items-center gap-1 overflow-x-auto kb-scrollbar pb-0.5">
          {EDE_QUICK_CHARS.map((ch) => (
            <button
              key={ch}
              type="button"
              onClick={() => onKeyChar(isUpper ? ch.toUpperCase() : ch)}
              className="h-8 min-w-[30px] px-1.5 rounded-[7px] text-sm font-medium shrink-0 flex items-center justify-center transition-transform active:scale-95"
              style={{
                backgroundColor: theme.keyBg,
                color: theme.keyText,
                border: `1px solid ${theme.keyBorder}`,
              }}
            >
              {isUpper ? ch.toUpperCase() : ch}
            </button>
          ))}
        </div>
      )}

      {/* Optional dedicated number row */}
      {layer === 'alpha' && settings.showNumberRow && (
        <div className="flex items-center gap-[5px]">
          {NUM_ROW.map((num) => (
            <button
              key={num}
              type="button"
              data-kb-key={num}
              onPointerDown={(e) => handleKeyPointerDown(e, num)}
              className="flex-1 min-w-0 rounded-[8px] flex items-center justify-center text-[15px] font-medium tabular-nums transition-transform active:scale-95"
              style={{
                ...keyStyle(activeKey === num),
                height: Math.max(32, keyHeight - 10),
              }}
            >
              {num}
            </button>
          ))}
        </div>
      )}

      {/* Row 1 */}
      <div className="flex items-center gap-[5px]">
        {(layer === 'alpha' ? ROW_1 : layer === 'symbols1' ? SYM1_ROW_1 : SYM2_ROW_1).map(
          (k) => renderCharKey(k, layer === 'alpha')
        )}
      </div>

      {/* Row 2 */}
      <div
        className={`flex items-center gap-[5px] ${
          layer === 'alpha' ? 'px-[4.5%]' : ''
        }`}
      >
        {(layer === 'alpha' ? ROW_2 : layer === 'symbols1' ? SYM1_ROW_2 : SYM2_ROW_2).map(
          (k) => renderCharKey(k)
        )}
      </div>

      {/* Row 3 */}
      <div className="flex items-center gap-[5px]">
        {layer === 'alpha' ? (
          <button
            type="button"
            onClick={handleShiftTap}
            aria-label="Phím hoa / Caps Lock"
            className="w-[13.5%] min-w-[42px] rounded-[8px] flex items-center justify-center transition-[transform,background-color] duration-75 active:scale-[0.95]"
            style={{
              ...keyStyle(shiftState !== 'off', shiftState === 'off'),
              backgroundColor:
                shiftState === 'caps'
                  ? theme.accentBg
                  : shiftState === 'once'
                    ? theme.suggestionActiveBg
                    : theme.fnKeyBg,
              color: shiftState === 'caps' ? theme.accentText : theme.fnKeyText,
            }}
          >
            {shiftState === 'caps' ? (
              <ArrowBigUpDash className="w-[21px] h-[21px]" strokeWidth={2.2} />
            ) : (
              <ArrowBigUp
                className="w-[21px] h-[21px]"
                strokeWidth={2}
                fill={shiftState === 'once' ? 'currentColor' : 'none'}
              />
            )}
          </button>
        ) : (
          <button
            type="button"
            onClick={() => setLayer(layer === 'symbols1' ? 'symbols2' : 'symbols1')}
            className="w-[13.5%] min-w-[44px] rounded-[8px] flex items-center justify-center text-xs font-semibold transition-transform active:scale-95"
            style={keyStyle(false, true)}
          >
            {layer === 'symbols1' ? '=\\<' : '?123'}
          </button>
        )}

        {(layer === 'alpha' ? ROW_3 : layer === 'symbols1' ? SYM1_ROW_3 : SYM2_ROW_3).map(
          (k) => renderCharKey(k)
        )}

        <button
          type="button"
          onPointerDown={handleBackspaceDown}
          onPointerMove={handleBackspaceMove}
          onPointerUp={handleBackspaceUp}
          onPointerCancel={handleBackspaceUp}
          aria-label="Xóa ký tự (vuốt trái để xóa từ)"
          title="Chạm để xóa ký tự, vuốt trái để xóa cả từ"
          className="w-[13.5%] min-w-[42px] rounded-[8px] flex items-center justify-center transition-transform active:scale-95"
          style={keyStyle(false, true)}
        >
          <Delete className="w-[19px] h-[19px]" />
        </button>
      </div>

      {/* Row 4 (Android bottom row) */}
      <div className="flex items-center gap-[5px]">
        <button
          type="button"
          onClick={() => setLayer(layer === 'alpha' ? 'symbols1' : 'alpha')}
          className="w-[13.5%] min-w-[46px] rounded-full flex items-center justify-center text-[13px] font-semibold transition-transform active:scale-95"
          style={keyStyle(false, true)}
        >
          {layer === 'alpha' ? '?123' : 'ABC'}
        </button>

        <button
          type="button"
          onClick={() => onKeyChar(layer === 'alpha' ? ',' : '<')}
          className="w-[9.5%] min-w-[34px] rounded-[8px] flex items-center justify-center text-lg font-medium transition-transform active:scale-95"
          style={keyStyle(false, true)}
        >
          {layer === 'alpha' ? ',' : '<'}
        </button>

        <button
          type="button"
          onClick={onCycleInputMode}
          aria-label="Chuyển ngôn ngữ bàn phím"
          title={`Đang dùng: ${INPUT_MODE_META[settings.inputMode].label} (bấm để đổi)`}
          className="w-[9.5%] min-w-[34px] rounded-[8px] flex items-center justify-center transition-transform active:scale-95"
          style={keyStyle(false, true)}
        >
          <Globe className="w-[18px] h-[18px]" />
        </button>

        <button
          type="button"
          onPointerDown={handleSpaceDown}
          onPointerMove={handleSpaceMove}
          onPointerUp={handleSpaceUp}
          onPointerCancel={handleSpaceUp}
          aria-label="Dấu cách (vuốt ngang để di chuyển con trỏ)"
          title="Chạm để cách, vuốt trái/phải để trượt con trỏ"
          className="flex-1 min-w-0 rounded-full flex items-center justify-center text-xs font-medium transition-[transform,background-color] active:scale-[0.985]"
          style={{
            ...keyStyle(spaceSliding),
            backgroundColor: spaceSliding ? theme.suggestionActiveBg : theme.spaceBg,
            color: spaceSliding ? theme.keyText : theme.keyHintText,
          }}
        >
          <span className="flex items-center justify-center gap-1.5 truncate px-2">
            {!spaceSliding && (
              <span
                aria-hidden="true"
                className="w-[7px] h-[7px] rounded-full shrink-0"
                style={{
                  backgroundColor:
                    settings.inputMode === 'ede'
                      ? '#00B4EA'
                      : settings.inputMode === 'en'
                        ? '#FFD60A'
                        : '#FF2D8A',
                }}
              />
            )}
            <span className="truncate">
              {spaceSliding
                ? '◀ Di chuyển con trỏ ▶'
                : INPUT_MODE_META[settings.inputMode].spaceLabel}
            </span>
          </span>
        </button>

        <button
          type="button"
          data-kb-key="."
          onPointerDown={(e) => handleKeyPointerDown(e, '.')}
          className="w-[9.5%] min-w-[34px] rounded-[8px] flex items-center justify-center text-lg font-medium transition-transform active:scale-95"
          style={keyStyle(activeKey === '.', true)}
        >
          .
        </button>

        <button
          type="button"
          onClick={onEnter}
          aria-label={enterLabel}
          className="w-[15%] min-w-[50px] rounded-full flex items-center justify-center transition-transform active:scale-95"
          style={{
            backgroundColor: theme.accentBg,
            color: theme.accentText,
            height: keyHeight,
          }}
        >
          {enterIcon}
        </button>
      </div>
    </div>
  );

  const sideRail = (side: 'left' | 'right') => (
    <div
      className="w-[16%] max-w-[66px] shrink-0 flex flex-col items-center justify-center gap-3 py-3"
      style={{ backgroundColor: theme.toolbarBg, color: theme.keyHintText }}
    >
      <button
        type="button"
        onClick={() => onToggleOneHanded('off')}
        aria-label="Mở rộng đầy đủ"
        title="Mở rộng"
        className="w-10 h-10 rounded-full flex items-center justify-center transition-colors hover:opacity-80"
        style={{ backgroundColor: theme.keyBg, color: theme.keyText }}
      >
        <Maximize2 className="w-4 h-4" />
      </button>
      <button
        type="button"
        onClick={() => onToggleOneHanded(side === 'left' ? 'right' : 'left')}
        aria-label="Đổi bên một tay"
        title="Đổi bên"
        className="w-10 h-10 rounded-full flex items-center justify-center transition-colors hover:opacity-80"
        style={{ backgroundColor: theme.keyBg, color: theme.keyText }}
      >
        {side === 'left' ? (
          <ChevronLeft className="w-5 h-5" />
        ) : (
          <ChevronRight className="w-5 h-5" />
        )}
      </button>
    </div>
  );

  return (
    <div
      className="w-full overflow-hidden rounded-b-[20px] select-none transition-colors duration-150"
      style={{ backgroundColor: theme.boardBg }}
    >
      {panel === 'keys' && toolbarContent}

      {panel === 'emoji' ? (
        <EmojiPanel
          theme={theme}
          heightPx={panelHeight}
          onSelect={(emoji) => onKeyChar(emoji)}
          onBackspace={onBackspace}
          onBack={() => setPanel('keys')}
        />
      ) : panel === 'clipboard' ? (
        <ClipboardPanel
          theme={theme}
          heightPx={panelHeight}
          items={clipboardItems}
          currentText={currentText}
          onPaste={(txt) => {
            onPasteClipboard(txt);
            setPanel('keys');
          }}
          onTogglePin={onTogglePinClipboard}
          onDelete={onDeleteClipboard}
          onSaveCurrent={onSaveCurrentToClipboard}
          onBack={() => setPanel('keys')}
        />
      ) : panel === 'translate' ? (
        <TranslatePanel
          theme={theme}
          heightPx={panelHeight}
          initialText={currentText}
          onInsert={(txt) => {
            onPasteClipboard(txt);
            setPanel('keys');
          }}
          onBack={() => setPanel('keys')}
        />
      ) : panel === 'edit' ? (
        <TextEditPanel
          theme={theme}
          heightPx={panelHeight}
          hasSelection={hasSelection}
          onMoveCaret={onMoveCaret}
          onMoveLine={onMoveLine}
          onMoveEdge={onMoveEdge}
          onSelectAll={onSelectAll}
          onCopy={onCopyText}
          onCut={onCutText}
          onPaste={onPasteSystem}
          onBackspace={onBackspace}
          onBack={() => setPanel('keys')}
        />
      ) : settings.oneHanded === 'off' ? (
        keyboardBody
      ) : (
        <div className="flex items-stretch">
          {settings.oneHanded === 'right' && sideRail('right')}
          <div className="flex-1 min-w-0">{keyboardBody}</div>
          {settings.oneHanded === 'left' && sideRail('left')}
        </div>
      )}

      {/* Authentic Android bottom gesture navigation strip */}
      <div
        className="flex items-center justify-between px-4 h-8 pb-safe"
        style={{ backgroundColor: theme.boardBg, color: theme.keyHintText }}
      >
        <button
          type="button"
          onClick={onCollapse}
          aria-label="Thu gọn bàn phím"
          title="Thu gọn bàn phím"
          className="w-9 h-7 flex items-center justify-center rounded-md hover:opacity-80"
        >
          <ChevronDown className="w-4 h-4" />
        </button>

        <div
          className="w-28 h-[4px] rounded-full opacity-45"
          style={{ backgroundColor: theme.keyText }}
        />

        <button
          type="button"
          onClick={onCycleInputMode}
          aria-label="Chuyển kiểu gõ"
          className="h-7 px-1.5 flex items-center justify-center text-[11px] font-medium whitespace-nowrap hover:opacity-80"
        >
          {INPUT_MODE_META[settings.inputMode].shortLabel}
        </button>
      </div>
    </div>
  );
};
