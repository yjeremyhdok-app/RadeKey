import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { Keyboard, Palette, Settings, Zap } from 'lucide-react';
import {
  ClipboardItem,
  INPUT_MODE_META,
  InputMode,
  KeyboardSettings,
  ShiftState,
  TextShortcut,
} from './types/keyboard';
import {
  getActiveWord,
  insertWithInputMode,
  replaceActiveWord,
  splitGraphemes,
} from './utils/typingEngine';
import { getSuggestions } from './utils/suggestions';
import { playKeyFeedback } from './utils/soundEffects';
import { OFFSET_POPPY } from './theme/offsetPoppy';
import { PreviewStage } from './components/PreviewStage';
import { AndroidKeyboard } from './components/AndroidKeyboard';
import { SettingsPanel } from './components/SettingsPanel';
import { OnboardingFlow, OnboardingStep } from './components/OnboardingFlow';
import { RadeKeyLogo } from './components/RadeKeyLogo';
import { ShortcutsCard } from './components/ShortcutsCard';
import { getAppStrings } from './i18n/appStrings';

type AppTab = 'settings' | 'themes' | 'shortcuts' | 'test';

const SETTINGS_STORAGE_KEY = 'radekey_android_settings_v1';
const CLIPBOARD_STORAGE_KEY = 'radekey_android_clipboard_v1';
const SETUP_STORAGE_KEY = 'radekey_android_setup_v1';
const SHORTCUTS_STORAGE_KEY = 'radekey_android_shortcuts_v1';

interface SetupState {
  completed: boolean;
  systemEnabled: boolean;
  isDefaultKeyboard: boolean;
}

const DEFAULT_SETUP: SetupState = {
  completed: false,
  systemEnabled: false,
  isDefaultKeyboard: false,
};

const DEFAULT_SETTINGS: KeyboardSettings = {
  appLanguage: 'vi',
  inputMode: 'ede',
  enabledInputModes: ['ede', 'vi-telex', 'vi-vni', 'en'],
  theme: 'light',
  keyStyle: 'hybrid',
  showNumberRow: false,
  showEdeQuickBar: true,
  showKeyBorders: true,
  showKeyPopup: true,
  soundPreset: 'soft',
  vibrate: true,
  glideTyping: true,
  showSuggestions: true,
  oneHanded: 'off',
  heightPreset: 'normal',
  autoCapitalize: true,
  doubleSpacePeriod: true,
};

const DEFAULT_CLIPBOARD: ClipboardItem[] = [
  {
    id: 'c1',
    text: 'Xin chào! Đây là bàn phím RadeKey hỗ trợ gõ tiếng Êđê và tiếng Việt Telex.',
    pinned: true,
    createdAt: Date.now() - 100000,
  },
  {
    id: 'c2',
    text: 'Klei mơak kơ ih — Chúc bạn một ngày thật vui vẻ.',
    pinned: false,
    createdAt: Date.now() - 60000,
  },
];

const DEFAULT_SHORTCUTS: TextShortcut[] = [
  { id: 's1', trigger: 'rk', expansion: 'RadeKey', enabled: true },
  { id: 's2', trigger: 'bmt', expansion: 'Buôn Ma Thuột', enabled: true },
  { id: 's3', trigger: 'kmk', expansion: 'Klei mơak kơ ih', enabled: true },
  { id: 's4', trigger: 'xc', expansion: 'Xin chào bạn', enabled: true },
];

const ALL_INPUT_MODES: InputMode[] = ['ede', 'vi-telex', 'vi-vni', 'en'];

function loadSettings(): KeyboardSettings {
  try {
    const raw = localStorage.getItem(SETTINGS_STORAGE_KEY);
    if (!raw) return DEFAULT_SETTINGS;
    const merged: KeyboardSettings = { ...DEFAULT_SETTINGS, ...JSON.parse(raw) };
    const rawModes = Array.isArray(merged.enabledInputModes)
      ? merged.enabledInputModes.filter((m): m is InputMode => ALL_INPUT_MODES.includes(m))
      : DEFAULT_SETTINGS.enabledInputModes;
    const safeModes: InputMode[] = Array.from(new Set<InputMode>(['ede', ...rawModes]));
    return {
      ...merged,
      appLanguage: merged.appLanguage === 'ede' ? 'ede' : 'vi',
      enabledInputModes: safeModes,
      inputMode: safeModes.includes(merged.inputMode) ? merged.inputMode : 'ede',
    };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

function loadClipboard(): ClipboardItem[] {
  try {
    const raw = localStorage.getItem(CLIPBOARD_STORAGE_KEY);
    if (!raw) return DEFAULT_CLIPBOARD;
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : DEFAULT_CLIPBOARD;
  } catch {
    return DEFAULT_CLIPBOARD;
  }
}

function loadSetup(): SetupState {
  try {
    const raw = localStorage.getItem(SETUP_STORAGE_KEY);
    if (!raw) return DEFAULT_SETUP;
    return { ...DEFAULT_SETUP, ...JSON.parse(raw) };
  } catch {
    return DEFAULT_SETUP;
  }
}

function loadShortcuts(): TextShortcut[] {
  try {
    const raw = localStorage.getItem(SHORTCUTS_STORAGE_KEY);
    if (!raw) return DEFAULT_SHORTCUTS;
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : DEFAULT_SHORTCUTS;
  } catch {
    return DEFAULT_SHORTCUTS;
  }
}

export default function App() {
  const [setup, setSetup] = useState<SetupState>(loadSetup);
  const [onboardingActive, setOnboardingActive] = useState<boolean>(true);
  const [onboardingStartStep, setOnboardingStartStep] = useState<OnboardingStep>('splash');
  const [returningSplash, setReturningSplash] = useState<boolean>(() => loadSetup().completed);

  const [activeTab, setActiveTab] = useState<AppTab>('test');
  const [settings, setSettings] = useState<KeyboardSettings>(loadSettings);
  const [text, setText] = useState<string>('');
  const [caret, setCaret] = useState<number>(0);
  const [selEnd, setSelEnd] = useState<number>(0);
  const [shiftState, setShiftState] = useState<ShiftState>('once');
  const [keyboardOpen, setKeyboardOpen] = useState<boolean>(true);
  const [clipboardItems, setClipboardItems] = useState<ClipboardItem[]>(loadClipboard);
  const [shortcuts, setShortcuts] = useState<TextShortcut[]>(loadShortcuts);
  const [toast, setToast] = useState<string | null>(null);

  const textareaRef = useRef<HTMLTextAreaElement>(null);
  const lastSpaceRef = useRef<number>(0);
  const toastTimerRef = useRef<number | null>(null);

  const { canvas, card, ink, secondary, cyan, magenta, yellow } = OFFSET_POPPY.colors;
  const s = getAppStrings(settings.appLanguage);

  useEffect(() => {
    localStorage.setItem(SETTINGS_STORAGE_KEY, JSON.stringify(settings));
  }, [settings]);

  useEffect(() => {
    localStorage.setItem(CLIPBOARD_STORAGE_KEY, JSON.stringify(clipboardItems));
  }, [clipboardItems]);

  useEffect(() => {
    localStorage.setItem(SETUP_STORAGE_KEY, JSON.stringify(setup));
  }, [setup]);

  useEffect(() => {
    localStorage.setItem(SHORTCUTS_STORAGE_KEY, JSON.stringify(shortcuts));
  }, [shortcuts]);

  // Immediately save text copied via Ctrl+C / browser Copy action into clipboard history
  useEffect(() => {
    const handleGlobalCopy = () => {
      const selected = window.getSelection()?.toString().trim() ?? '';
      if (!selected) return;
      setClipboardItems((prev) =>
        [
          { id: `c-${Date.now()}`, text: selected, pinned: false, createdAt: Date.now() },
          ...prev.filter((item) => item.text !== selected),
        ].slice(0, 40)
      );
    };
    window.addEventListener('copy', handleGlobalCopy);
    return () => window.removeEventListener('copy', handleGlobalCopy);
  }, []);

  useEffect(() => {
    if (!returningSplash) return;
    const t = window.setTimeout(() => {
      setReturningSplash(false);
      setOnboardingActive(false);
    }, 1000);
    return () => window.clearTimeout(t);
  }, [returningSplash]);

  const showToast = useCallback((msg: string) => {
    setToast(msg);
    if (toastTimerRef.current !== null) window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => setToast(null), 1900);
  }, []);

  const syncSelection = useCallback((start: number, end = start) => {
    setCaret(start);
    setSelEnd(end);
    requestAnimationFrame(() => {
      const el = textareaRef.current;
      if (el) {
        el.focus({ preventScroll: true });
        el.setSelectionRange(Math.min(start, end), Math.max(start, end));
      }
    });
  }, []);

  const syncCaret = useCallback(
    (nextCaret: number) => {
      syncSelection(nextCaret, nextCaret);
    },
    [syncSelection]
  );

  const updateSettings = useCallback((patch: Partial<KeyboardSettings>) => {
    setSettings((prev) => ({ ...prev, ...patch }));
  }, []);

  const findShortcutExpansion = useCallback(
    (rawText: string, pos: number): { prefix: string; expansion: string } | null => {
      const { prefix, word } = getActiveWord(rawText.slice(0, pos));
      if (!word) return null;
      const lower = word.toLowerCase();
      const match = shortcuts.find((s) => s.enabled && s.trigger.toLowerCase() === lower);
      if (!match) return null;
      return { prefix, expansion: match.expansion };
    },
    [shortcuts]
  );

  const applyChar = useCallback(
    (ch: string) => {
      playKeyFeedback('char', settings.soundPreset, settings.vibrate);
      const res = insertWithInputMode(text, caret, selEnd, ch, settings.inputMode);
      setText(res.text);
      syncCaret(res.caret);
      if (shiftState === 'once') setShiftState('off');
    },
    [caret, selEnd, settings.inputMode, settings.soundPreset, settings.vibrate, shiftState, syncCaret, text]
  );

  const handleBackspace = useCallback(() => {
    playKeyFeedback('backspace', settings.soundPreset, settings.vibrate);
    const start = Math.min(caret, selEnd);
    const end = Math.max(caret, selEnd);
    if (start !== end) {
      setText((prev) => prev.slice(0, start) + prev.slice(end));
      syncCaret(start);
      return;
    }
    if (start === 0) return;
    const nextBefore = splitGraphemes(text.slice(0, start)).slice(0, -1).join('');
    const after = text.slice(start);
    setText(nextBefore + after);
    syncCaret(nextBefore.length);
    if (nextBefore.length === 0 && settings.autoCapitalize) setShiftState('once');
  }, [caret, selEnd, settings.autoCapitalize, settings.soundPreset, settings.vibrate, syncCaret, text]);

  const handleDeleteWord = useCallback(() => {
    playKeyFeedback('backspace', settings.soundPreset, settings.vibrate);
    const pos = Math.min(caret, selEnd);
    if (pos === 0 && caret === selEnd) return;
    const before = text.slice(0, pos);
    const after = text.slice(Math.max(caret, selEnd));
    const trimmed = before.replace(/\s+$/, '');
    const nextBefore = trimmed.replace(/[^\s]+$/, '');
    setText(nextBefore + after);
    syncCaret(nextBefore.length);
    if (nextBefore.length === 0 && settings.autoCapitalize) setShiftState('once');
  }, [caret, selEnd, settings.autoCapitalize, settings.soundPreset, settings.vibrate, syncCaret, text]);

  const handleMoveCaret = useCallback(
    (delta: number, extend = false) => {
      if (extend) {
        const nextEnd = Math.max(0, Math.min(text.length, selEnd + delta));
        syncSelection(caret, nextEnd);
      } else {
        const base = delta < 0 ? Math.min(caret, selEnd) : Math.max(caret, selEnd);
        const nextPos = Math.max(0, Math.min(text.length, base + delta));
        syncCaret(nextPos);
      }
    },
    [caret, selEnd, syncCaret, syncSelection, text.length]
  );

  const handleMoveLine = useCallback(
    (dir: 'up' | 'down') => {
      const pos = Math.max(caret, selEnd);
      const lines = text.split('\n');
      let acc = 0;
      let lineIdx = 0;
      let col = 0;
      for (let i = 0; i < lines.length; i++) {
        const len = lines[i].length;
        if (pos <= acc + len) {
          lineIdx = i;
          col = pos - acc;
          break;
        }
        acc += len + 1;
      }
      const targetIdx =
        dir === 'up' ? Math.max(0, lineIdx - 1) : Math.min(lines.length - 1, lineIdx + 1);
      if (targetIdx === lineIdx) {
        syncCaret(dir === 'up' ? 0 : text.length);
        return;
      }
      let targetPos = 0;
      for (let i = 0; i < targetIdx; i++) targetPos += lines[i].length + 1;
      targetPos += Math.min(col, lines[targetIdx].length);
      syncCaret(targetPos);
    },
    [caret, selEnd, syncCaret, text]
  );

  const handleMoveEdge = useCallback(
    (edge: 'start' | 'end') => {
      syncCaret(edge === 'start' ? 0 : text.length);
    },
    [syncCaret, text.length]
  );

  const handleSelectAll = useCallback(() => {
    syncSelection(0, text.length);
  }, [syncSelection, text.length]);

  const handlePasteClipboard = useCallback(
    (snippet: string) => {
      playKeyFeedback('fn', settings.soundPreset, settings.vibrate);
      const before = text.slice(0, caret);
      const after = text.slice(selEnd);
      const sep = before.length > 0 && !/[\s\n]$/.test(before) ? ' ' : '';
      const nextBefore = before + sep + snippet;
      setText(nextBefore + after);
      syncCaret(nextBefore.length);
      if (shiftState === 'once') setShiftState('off');
    },
    [caret, selEnd, settings.soundPreset, settings.vibrate, shiftState, syncCaret, text]
  );

  const handleCopyText = useCallback(async () => {
    const start = Math.min(caret, selEnd);
    const end = Math.max(caret, selEnd);
    const target = (start !== end ? text.slice(start, end) : text).trim();
    if (!target) return;
    setClipboardItems((prev) =>
      [
        { id: `c-${Date.now()}`, text: target, pinned: false, createdAt: Date.now() },
        ...prev.filter((item) => item.text !== target),
      ].slice(0, 40)
    );
    try {
      await navigator.clipboard.writeText(target);
      showToast(s.toastCopiedClip);
    } catch {
      showToast(s.toastSavedClip);
    }
  }, [caret, s.toastCopiedClip, s.toastSavedClip, selEnd, showToast, text]);

  const handleCutText = useCallback(async () => {
    const start = Math.min(caret, selEnd);
    const end = Math.max(caret, selEnd);
    if (start === end) return;
    const snippet = text.slice(start, end);
    try {
      await navigator.clipboard.writeText(snippet);
    } catch {
      // Fallback to internal clipboard
    }
    setClipboardItems((prev) => [
      { id: `c-${Date.now()}`, text: snippet, pinned: false, createdAt: Date.now() },
      ...prev.filter((i) => i.text !== snippet),
    ]);
    setText((prev) => prev.slice(0, start) + prev.slice(end));
    syncCaret(start);
    showToast('Đã cắt vùng chọn');
  }, [caret, selEnd, showToast, syncCaret, text]);

  const handlePasteSystem = useCallback(async () => {
    try {
      const clip = await navigator.clipboard.readText();
      if (clip) {
        const start = Math.min(caret, selEnd);
        const end = Math.max(caret, selEnd);
        const nextBefore = text.slice(0, start) + clip;
        setText(nextBefore + text.slice(end));
        syncCaret(nextBefore.length);
        showToast('Đã dán văn bản');
        return;
      }
    } catch {
      // Fallback to latest saved snippet
    }
    if (clipboardItems[0]) {
      handlePasteClipboard(clipboardItems[0].text);
      showToast('Đã dán mục gần nhất');
    }
  }, [caret, clipboardItems, handlePasteClipboard, selEnd, showToast, syncCaret, text]);

  const handleSpace = useCallback(() => {
    playKeyFeedback('space', settings.soundPreset, settings.vibrate);

    const shortcutHit = findShortcutExpansion(text, caret);
    if (shortcutHit) {
      const nextBefore = shortcutHit.prefix + shortcutHit.expansion + ' ';
      setText(nextBefore + text.slice(caret));
      syncCaret(nextBefore.length);
      lastSpaceRef.current = Date.now();
      return;
    }

    const now = Date.now();
    if (
      settings.doubleSpacePeriod &&
      now - lastSpaceRef.current < 320 &&
      caret >= 1 &&
      text[caret - 1] === ' ' &&
      caret >= 2 &&
      !/[\s.!?]/.test(text[caret - 2])
    ) {
      const nextBefore = text.slice(0, caret - 1) + '. ';
      setText(nextBefore + text.slice(caret));
      syncCaret(nextBefore.length);
      if (settings.autoCapitalize) setShiftState('once');
      lastSpaceRef.current = 0;
      return;
    }

    lastSpaceRef.current = now;
    const before = text.slice(0, caret);
    const after = text.slice(caret);
    const nextBefore = before + ' ';
    setText(nextBefore + after);
    syncCaret(nextBefore.length);
  }, [caret, findShortcutExpansion, settings.autoCapitalize, settings.doubleSpacePeriod, settings.soundPreset, settings.vibrate, syncCaret, text]);

  const handleEnter = useCallback(() => {
    playKeyFeedback('enter', settings.soundPreset, settings.vibrate);

    const shortcutHit = findShortcutExpansion(text, caret);
    const workingText = shortcutHit
      ? shortcutHit.prefix + shortcutHit.expansion + text.slice(caret)
      : text;
    const workingCaret = shortcutHit
      ? (shortcutHit.prefix + shortcutHit.expansion).length
      : caret;

    const before = workingText.slice(0, workingCaret);
    const after = workingText.slice(workingCaret);
    const nextBefore = before + '\n';
    setText(nextBefore + after);
    syncCaret(nextBefore.length);
    if (settings.autoCapitalize) setShiftState('once');
  }, [caret, findShortcutExpansion, settings.autoCapitalize, settings.soundPreset, settings.vibrate, syncCaret, text]);

  const handleSuggestionPick = useCallback(
    (word: string) => {
      playKeyFeedback('fn', settings.soundPreset, settings.vibrate);
      const res = replaceActiveWord(text, caret, caret, word, true);
      setText(res.text);
      syncCaret(res.caret);
      if (shiftState === 'once') setShiftState('off');
    },
    [caret, settings.soundPreset, settings.vibrate, shiftState, syncCaret, text]
  );

  const handleGlideWord = useCallback(
    (word: string) => {
      playKeyFeedback('fn', settings.soundPreset, settings.vibrate);
      const before = text.slice(0, caret);
      const after = text.slice(caret);
      const needsLeadingSpace = before.length > 0 && !/[\s\n]$/.test(before);
      const inserted = (needsLeadingSpace ? ' ' : '') + word + ' ';
      const nextBefore = before + inserted;
      setText(nextBefore + after);
      syncCaret(nextBefore.length);
      if (shiftState === 'once') setShiftState('off');
    },
    [caret, settings.soundPreset, settings.vibrate, shiftState, syncCaret, text]
  );

  const handleCycleInputMode = useCallback(() => {
    playKeyFeedback('fn', settings.soundPreset, settings.vibrate);
    const safeModes: InputMode[] = Array.from(
      new Set<InputMode>(['ede', ...settings.enabledInputModes])
    );
    const idx = Math.max(0, safeModes.indexOf(settings.inputMode));
    const next = safeModes[(idx + 1) % safeModes.length];
    updateSettings({ inputMode: next });
    showToast(s.toastSwitchedMode(INPUT_MODE_META[next].label));
  }, [s, settings.enabledInputModes, settings.inputMode, settings.soundPreset, settings.vibrate, showToast, updateSettings]);

  const handleSaveCurrentToClipboard = () => {
    const trimmed = text.trim();
    if (!trimmed) return;
    setClipboardItems((prev) =>
      [
        { id: `c-${Date.now()}`, text: trimmed, pinned: false, createdAt: Date.now() },
        ...prev.filter((item) => item.text !== trimmed),
      ].slice(0, 40)
    );
    showToast(s.toastSavedClip);
  };

  const handlePhysicalKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.metaKey || e.ctrlKey || e.altKey) return;
    if (e.key === ' ') {
      const target = e.currentTarget;
      const pos = target.selectionStart ?? caret;
      const hit = findShortcutExpansion(text, pos);
      if (hit) {
        e.preventDefault();
        const nextBefore = hit.prefix + hit.expansion + ' ';
        setText(nextBefore + text.slice(pos));
        syncCaret(nextBefore.length);
      }
      return;
    }
    if (e.key.length === 1 && settings.inputMode !== 'en') {
      const target = e.currentTarget;
      const start = target.selectionStart ?? caret;
      const end = target.selectionEnd ?? caret;
      const isTransformable =
        (settings.inputMode === 'vi-telex' && /^[a-zA-Z]$/.test(e.key)) ||
        (settings.inputMode === 'vi-vni' && /^[a-zA-Z0-9]$/.test(e.key)) ||
        (settings.inputMode === 'ede' && /^[a-zA-Z]$/.test(e.key));
      if (isTransformable) {
        e.preventDefault();
        const res = insertWithInputMode(text, start, end, e.key, settings.inputMode);
        setText(res.text);
        syncCaret(res.caret);
      }
    }
  };

  const suggestions = useMemo(() => {
    const before = text.slice(0, caret);
    const { prefix, word } = getActiveWord(before);
    const prevWords = prefix.trim().split(/\s+/);
    const prevWord = prevWords[prevWords.length - 1] ?? '';
    return getSuggestions(word, prevWord, settings.inputMode);
  }, [caret, settings.inputMode, text]);

  // Returning user splash screen (matches OnboardingFlow premium minimalist splash)
  if (returningSplash) {
    return (
      <div
        onClick={() => {
          setReturningSplash(false);
          setOnboardingActive(false);
        }}
        role="button"
        tabIndex={0}
        onKeyDown={(e) => {
          if (e.key === 'Enter' || e.key === ' ') {
            setReturningSplash(false);
            setOnboardingActive(false);
          }
        }}
        className="min-h-screen w-full flex flex-col items-center justify-center select-none cursor-pointer px-6 relative overflow-hidden"
        style={{ backgroundColor: canvas, color: ink }}
      >
        <div
          aria-hidden="true"
          className="pointer-events-none absolute inset-0"
          style={{
            background:
              'radial-gradient(circle at 50% 44%, rgba(255,255,255,0.72) 0%, rgba(237,239,243,0) 62%)',
          }}
        />
        <div className="relative flex flex-col items-center gap-6 animate-[fadeIn_380ms_ease-out]">
          <div
            className="p-2.5 rounded-[34px]"
            style={{
              backgroundColor: card,
              boxShadow: '0 22px 48px -18px rgba(20, 20, 26, 0.22), 0 4px 14px -4px rgba(20, 20, 26, 0.08)',
            }}
          >
            <RadeKeyLogo size={108} className="rounded-[26px]" />
          </div>

          <div className="text-center space-y-1.5">
            <h1 className="op-display text-[34px] leading-none tracking-[-0.03em]">RadeKey</h1>
            <p className="text-[14px] font-medium tracking-[0.01em]" style={{ color: secondary }}>
              {s.splashSubtitle}
            </p>
          </div>

          <div className="flex items-center -space-x-1.5 pt-1" style={{ mixBlendMode: 'multiply' }}>
            <span className="w-2.5 h-2.5 rounded-full animate-pulse" style={{ backgroundColor: cyan }} />
            <span
              className="w-2.5 h-2.5 rounded-full animate-pulse"
              style={{ backgroundColor: magenta, animationDelay: '180ms' }}
            />
            <span
              className="w-2.5 h-2.5 rounded-full animate-pulse"
              style={{ backgroundColor: yellow, animationDelay: '360ms' }}
            />
          </div>
        </div>
      </div>
    );
  }

  // First-run onboarding: App Icon -> Xin chào bạn -> Enable System -> Default Keyboard
  if (onboardingActive && (!setup.completed || onboardingStartStep !== 'splash')) {
    return (
      <OnboardingFlow
        initialStep={onboardingStartStep}
        appLanguage={settings.appLanguage}
        systemEnabled={setup.systemEnabled}
        isDefaultKeyboard={setup.isDefaultKeyboard}
        onEnableSystem={(enabled) => setSetup((prev) => ({ ...prev, systemEnabled: enabled }))}
        onSetDefault={(isDefault) => setSetup((prev) => ({ ...prev, isDefaultKeyboard: isDefault }))}
        onComplete={() => {
          setSetup((prev) => ({ ...prev, completed: true }));
          setOnboardingActive(false);
          setOnboardingStartStep('splash');
          setActiveTab('test');
          showToast(setup.isDefaultKeyboard ? s.toastSetupSuccess : s.toastReady);
        }}
      />
    );
  }

  const tabs: { id: AppTab; label: string; icon: React.ReactNode }[] = [
    { id: 'test', label: s.tabTest, icon: <Keyboard className="w-[19px] h-[19px]" strokeWidth={2.1} /> },
    { id: 'settings', label: s.tabSettings, icon: <Settings className="w-[19px] h-[19px]" strokeWidth={2.1} /> },
    { id: 'themes', label: s.tabThemes, icon: <Palette className="w-[19px] h-[19px]" strokeWidth={2.1} /> },
    { id: 'shortcuts', label: s.tabShortcuts, icon: <Zap className="w-[19px] h-[19px]" strokeWidth={2.1} /> },
  ];

  const pageTitle =
    activeTab === 'settings'
      ? s.tabSettings
      : activeTab === 'themes'
        ? s.tabThemes
        : s.tabShortcuts;

  return (
    <div
      className={activeTab === 'test' ? 'h-dvh overflow-hidden flex flex-col' : 'min-h-screen flex flex-col'}
      style={{ backgroundColor: canvas, color: ink }}
    >
      {/* Top bar hidden on Test tab; title-only on Giao diện tab */}
      {activeTab !== 'test' && (
        <header className="sticky top-0 z-30 pt-3 pb-2 px-4 sm:px-6" style={{ backgroundColor: canvas }}>
          {activeTab === 'themes' ? (
            <div className="max-w-[920px] mx-auto flex items-center justify-center min-h-[44px]">
              <h1 className="op-display text-[19px] leading-none truncate">
                {pageTitle}
              </h1>
            </div>
          ) : (
            <div className="max-w-[920px] mx-auto flex items-center justify-between gap-4">
              <button
                type="button"
                onClick={() => {
                  setOnboardingStartStep('welcome');
                  setOnboardingActive(true);
                }}
                aria-label="Mở lại hướng dẫn thiết lập"
                title="Thiết lập lại"
                className="op-glass w-[44px] h-[44px] rounded-full flex items-center justify-center shrink-0 transition-transform active:scale-95"
              >
                <RadeKeyLogo size={26} />
              </button>

              <h1 className="op-display text-[19px] leading-none truncate">
                {pageTitle}
              </h1>

              <button
                type="button"
                onClick={() => setActiveTab('test')}
                aria-label="Mở Test văn bản"
                title="Gõ thử"
                className="w-[44px] h-[44px] rounded-full flex items-center justify-center shrink-0 transition-transform active:scale-95"
                style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
              >
                <Keyboard className="w-[18px] h-[18px]" strokeWidth={2.3} />
              </button>
            </div>
          )}
        </header>
      )}

      {/* Main content */}
      <main
        className={`flex-1 w-full max-w-[920px] mx-auto ${
          activeTab === 'test'
            ? 'flex flex-col min-h-0 px-0 sm:px-4 pt-0 sm:pt-4 pb-[84px] sm:pb-24'
            : 'px-4 pt-2 pb-28'
        }`}
      >
        {activeTab === 'settings' && (
          <div className="flex flex-col gap-3.5 max-w-[760px] mx-auto">
            <SettingsPanel
              settings={settings}
              section="settings"
              systemEnabled={setup.systemEnabled}
              isDefaultKeyboard={setup.isDefaultKeyboard}
              onReplayOnboarding={() => {
                setOnboardingStartStep('welcome');
                setOnboardingActive(true);
              }}
              onEnableSystemSettings={() => {
                setOnboardingStartStep('enable-system');
                setOnboardingActive(true);
              }}
              onSetDefaultKeyboard={() => {
                setOnboardingStartStep(setup.systemEnabled ? 'set-default' : 'enable-system');
                setOnboardingActive(true);
              }}
              onChange={updateSettings}
              onReset={() => {
                setSettings(DEFAULT_SETTINGS);
                showToast(s.toastResetDone);
              }}
            />
          </div>
        )}

        {activeTab === 'themes' && (
          <div className="flex flex-col gap-3.5 max-w-[760px] mx-auto">
            <SettingsPanel
              settings={settings}
              section="themes"
              onChange={updateSettings}
              onReset={() => {
                setSettings(DEFAULT_SETTINGS);
                showToast(s.toastResetDone);
              }}
              onGoToTest={() => {
                setActiveTab('test');
                setKeyboardOpen(true);
              }}
            />
          </div>
        )}

        {activeTab === 'shortcuts' && (
          <div className="flex flex-col gap-3.5 max-w-[760px] mx-auto">
            <ShortcutsCard
              shortcuts={shortcuts}
              appLanguage={settings.appLanguage}
              onAdd={(trigger, expansion) => {
                setShortcuts((prev) => [
                  { id: `s-${Date.now()}`, trigger, expansion, enabled: true },
                  ...prev,
                ]);
                showToast(s.toastAddedShortcut(trigger));
              }}
              onToggle={(id) =>
                setShortcuts((prev) =>
                  prev.map((item) => (item.id === id ? { ...item, enabled: !item.enabled } : item))
                )
              }
              onDelete={(id) =>
                setShortcuts((prev) => prev.filter((item) => item.id !== id))
              }
            />
          </div>
        )}

        {activeTab === 'test' && (
          <div className="w-full max-w-[760px] mx-auto flex-1 flex flex-col min-h-0">
            <div
              className="flex-1 flex flex-col min-h-0 justify-end overflow-hidden sm:rounded-[28px]"
              style={{ backgroundColor: OFFSET_POPPY.colors.card }}
            >
              <PreviewStage
                inputMode={settings.inputMode}
                appLanguage={settings.appLanguage}
                text={text}
                keyboardOpen={keyboardOpen}
                textareaRef={textareaRef}
                onTextChange={(nextText, nextCaret) => {
                  setText(nextText);
                  setCaret(nextCaret);
                  setSelEnd(nextCaret);
                }}
                onSelectionChange={(start, end) => {
                  setCaret(start);
                  setSelEnd(end);
                }}
                onPhysicalKeyDown={handlePhysicalKeyDown}
                onOpenKeyboard={() => setKeyboardOpen(true)}
                onLoadSample={(kind) => {
                  const sample =
                    kind === 'ede'
                      ? 'Klei mơak kơ aê, amĭ ama. Bĭ ƀăng čơh đưm.'
                      : 'Xin chào! Đây là bàn phím RadeKey hỗ trợ gõ tiếng Việt Telex và tiếng Êđê.';
                  updateSettings({ inputMode: kind === 'ede' ? 'ede' : 'vi-telex' });
                  setText(sample);
                  syncCaret(sample.length);
                  setKeyboardOpen(true);
                }}
              />

              {keyboardOpen && (
                <AndroidKeyboard
                  settings={settings}
                  previewMode="notes"
                  suggestions={suggestions}
                  currentText={text}
                  clipboardItems={clipboardItems}
                  shiftState={shiftState}
                  onShiftChange={setShiftState}
                  onKeyChar={applyChar}
                  onBackspace={handleBackspace}
                  onDeleteWord={handleDeleteWord}
                  onSpace={handleSpace}
                  onEnter={handleEnter}
                  onMoveCaret={handleMoveCaret}
                  onMoveLine={handleMoveLine}
                  onMoveEdge={handleMoveEdge}
                  onSelectAll={handleSelectAll}
                  onCopyText={handleCopyText}
                  onCutText={handleCutText}
                  onPasteSystem={handlePasteSystem}
                  hasSelection={caret !== selEnd}
                  onSuggestionPick={handleSuggestionPick}
                  onGlideWord={handleGlideWord}
                  onCycleInputMode={handleCycleInputMode}
                  onToggleOneHanded={(side) =>
                    updateSettings({
                      oneHanded: side ?? (settings.oneHanded === 'off' ? 'right' : 'off'),
                    })
                  }
                  onOpenSettings={() => setActiveTab('settings')}
                  onPasteClipboard={handlePasteClipboard}
                  onTogglePinClipboard={(id) =>
                    setClipboardItems((prev) =>
                      prev.map((it) => (it.id === id ? { ...it, pinned: !it.pinned } : it))
                    )
                  }
                  onDeleteClipboard={(id) =>
                    setClipboardItems((prev) => prev.filter((it) => it.id !== id))
                  }
                  onSaveCurrentToClipboard={handleSaveCurrentToClipboard}
                />
              )}
            </div>
          </div>
        )}
      </main>

      {/* Offset Poppy floating glass capsule tab bar (4 tabs) */}
      <div className="fixed bottom-3 left-0 right-0 z-40 flex justify-center px-3 pb-safe pointer-events-none">
        <nav
          aria-label="Điều hướng chính"
          className="op-glass pointer-events-auto p-[5px] rounded-full flex items-center gap-[4px]"
          style={{ boxShadow: '0 6px 20px rgba(20, 20, 26, 0.08)' }}
        >
          {tabs.map((tab) => {
            const active = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => setActiveTab(tab.id)}
                className="w-[78px] sm:w-[92px] h-[52px] rounded-full flex flex-col items-center justify-center gap-0.5 transition-colors"
                style={{
                  backgroundColor: active ? ink : 'transparent',
                  color: active ? OFFSET_POPPY.colors.onInk : ink,
                }}
              >
                {tab.icon}
                <span className="text-[11px] font-semibold leading-none whitespace-nowrap">
                  {tab.label}
                </span>
              </button>
            );
          })}
        </nav>
      </div>

      {/* Subtle toast */}
      {toast && (
        <div
          className="pointer-events-none fixed bottom-24 left-1/2 -translate-x-1/2 z-50 px-4 py-2 rounded-full text-[12.5px] font-semibold whitespace-nowrap"
          style={{
            backgroundColor: ink,
            color: OFFSET_POPPY.colors.onInk,
            boxShadow: '0 6px 18px rgba(0, 0, 0, 0.16)',
          }}
        >
          {toast}
        </div>
      )}
    </div>
  );
}
