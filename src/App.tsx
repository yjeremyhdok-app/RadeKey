import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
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
  getPhraseDeleteStart,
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
import { ShortcutsCard } from './components/ShortcutsCard';
import { getAppStrings } from './i18n/appStrings';
import { SplashScreen } from './components/SplashScreen';
import { AtmosphericBackdrop } from './components/AtmosphericBackdrop';
import { QuartzRail } from './components/QuartzRail';

type AppTab = 'settings' | 'themes' | 'shortcuts' | 'test';

const SETTINGS_STORAGE_KEY = 'radekey_android_settings_v1';
const CLIPBOARD_STORAGE_KEY = 'radekey_android_clipboard_v1';
const SETUP_STORAGE_KEY = 'radekey_android_setup_v1';
const SHORTCUTS_STORAGE_KEY = 'radekey_android_shortcuts_v1';
const MIGRATION_V2_KEY = 'radekey_migration_v2_done';
const MIGRATION_V3_KEY = 'radekey_migration_v3_done';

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
  enabledInputModes: ['ede', 'vi-telex'],
  theme: 'light',
  keyStyle: 'hybrid',
  accentColorId: 'auto',
  cornerRadiusPreset: 'rounded',
  keyFontScale: 'normal',
  keyGapPreset: 'normal',
  showKeyHints: true,
  keyElevation: true,
  showSpaceLabel: true,
  showNumberRow: false,
  showEdeQuickBar: false,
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

const DEFAULT_CLIPBOARD: ClipboardItem[] = [];
const DEFAULT_SHORTCUTS: TextShortcut[] = [];

const LEGACY_CLIPBOARD_IDS = new Set([
  'c1::Xin chào! Đây là bàn phím RadeKey hỗ trợ gõ tiếng Êđê và tiếng Việt Telex.',
  'c2::Klei mơak kơ ih — Chúc bạn một ngày thật vui vẻ.',
]);

const LEGACY_SHORTCUT_IDS = new Set([
  's1::rk::RadeKey',
  's2::bmt::Buôn Ma Thuột',
  's3::kmk::Klei mơak kơ ih',
  's4::xc::Xin chào bạn',
]);

function runLegacyMigrationOnce() {
  try {
    if (localStorage.getItem(MIGRATION_V2_KEY)) return;

    const rawSettings = localStorage.getItem(SETTINGS_STORAGE_KEY);
    if (rawSettings) {
      const parsed = JSON.parse(rawSettings);
      if (parsed && typeof parsed === 'object') {
        parsed.showEdeQuickBar = false;
        localStorage.setItem(SETTINGS_STORAGE_KEY, JSON.stringify(parsed));
      }
    }

    const rawClip = localStorage.getItem(CLIPBOARD_STORAGE_KEY);
    if (rawClip) {
      const parsed = JSON.parse(rawClip);
      if (Array.isArray(parsed)) {
        const filtered = parsed.filter(
          (item) => !LEGACY_CLIPBOARD_IDS.has(`${item?.id}::${item?.text}`)
        );
        localStorage.setItem(CLIPBOARD_STORAGE_KEY, JSON.stringify(filtered));
      }
    }

    const rawShortcuts = localStorage.getItem(SHORTCUTS_STORAGE_KEY);
    if (rawShortcuts) {
      const parsed = JSON.parse(rawShortcuts);
      if (Array.isArray(parsed)) {
        const filtered = parsed.filter(
          (item) => !LEGACY_SHORTCUT_IDS.has(`${item?.id}::${item?.trigger}::${item?.expansion}`)
        );
        localStorage.setItem(SHORTCUTS_STORAGE_KEY, JSON.stringify(filtered));
      }
    }

    localStorage.setItem(MIGRATION_V2_KEY, '1');
  } catch {
    // Ignore storage errors
  }
}

function runModesMigrationV3Once() {
  try {
    if (localStorage.getItem(MIGRATION_V3_KEY)) return;
    const rawSettings = localStorage.getItem(SETTINGS_STORAGE_KEY);
    if (rawSettings) {
      const parsed = JSON.parse(rawSettings);
      if (parsed && typeof parsed === 'object') {
        const currentModes = Array.isArray(parsed.enabledInputModes)
          ? parsed.enabledInputModes.filter((m: unknown) => m === 'ede' || m === 'vi-telex')
          : ['ede', 'vi-telex'];
        const nextModes = Array.from(new Set(['ede', ...currentModes]));
        parsed.enabledInputModes = nextModes;
        if (!nextModes.includes(parsed.inputMode)) {
          parsed.inputMode = 'ede';
        }
        localStorage.setItem(SETTINGS_STORAGE_KEY, JSON.stringify(parsed));
      }
    }
    localStorage.setItem(MIGRATION_V3_KEY, '1');
  } catch {
    // Ignore storage errors
  }
}

runLegacyMigrationOnce();
runModesMigrationV3Once();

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

  const { canvas, ink } = OFFSET_POPPY.colors;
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

  const handleDeletePhrase = useCallback(() => {
    playKeyFeedback('backspace', settings.soundPreset, settings.vibrate);
    const start = Math.min(caret, selEnd);
    const end = Math.max(caret, selEnd);
    if (start !== end) {
      setText((prev) => prev.slice(0, start) + prev.slice(end));
      syncCaret(start);
      return;
    }
    if (start === 0) return;
    const before = text.slice(0, start);
    const after = text.slice(start);
    const cutStart = getPhraseDeleteStart(before);
    const nextBefore = before.slice(0, cutStart);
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
      <SplashScreen
        subtitle={s.splashSubtitle}
        onDismiss={() => {
          setReturningSplash(false);
          setOnboardingActive(false);
        }}
      />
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

  return (
    <div
      className={`relative ${
        activeTab === 'test' ? 'h-dvh overflow-hidden flex flex-col' : 'min-h-screen flex flex-col'
      }`}
      style={{ color: ink }}
    >
      <AtmosphericBackdrop fixed />

      {/* Horizontal Quartz Rail glass tab bar at top (scrolls away on themes tab so preview card floats) */}
      <QuartzRail
        activeTab={activeTab}
        onSelectTab={setActiveTab}
        sticky={activeTab !== 'themes'}
        labels={{
          test: s.tabTest,
          settings: s.tabSettings,
          themes: s.tabThemes,
          shortcuts: s.tabShortcuts,
        }}
      />

      {/* Main content */}
      <main
        className={`relative z-10 flex-1 w-full mx-auto ${
          activeTab === 'test'
            ? 'flex flex-col min-h-0 px-0 pt-0 pb-0'
            : 'max-w-[640px] px-4 pt-1 pb-12'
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
                setSettings((prev) => ({
                  ...prev,
                  theme: DEFAULT_SETTINGS.theme,
                  keyStyle: DEFAULT_SETTINGS.keyStyle,
                  accentColorId: DEFAULT_SETTINGS.accentColorId,
                  cornerRadiusPreset: DEFAULT_SETTINGS.cornerRadiusPreset,
                  keyFontScale: DEFAULT_SETTINGS.keyFontScale,
                  keyGapPreset: DEFAULT_SETTINGS.keyGapPreset,
                  showKeyHints: DEFAULT_SETTINGS.showKeyHints,
                  keyElevation: DEFAULT_SETTINGS.keyElevation,
                  showSpaceLabel: DEFAULT_SETTINGS.showSpaceLabel,
                  showKeyBorders: DEFAULT_SETTINGS.showKeyBorders,
                  showKeyPopup: DEFAULT_SETTINGS.showKeyPopup,
                  heightPreset: DEFAULT_SETTINGS.heightPreset,
                  soundPreset: DEFAULT_SETTINGS.soundPreset,
                }));
                showToast('Đã đặt lại giao diện mặc định');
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
          <div className="w-full flex-1 flex flex-col min-h-0">
            <div
              className="flex-1 flex flex-col min-h-0 justify-end overflow-hidden backdrop-blur-[2px]"
              style={{ backgroundColor: 'rgba(255, 255, 255, 0.54)' }}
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
                  onDeletePhrase={handleDeletePhrase}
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
                  onShowSystemPicker={() => showToast('Mở trình chọn bàn phím hệ thống Android')}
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

      {/* Subtle toast */}
      {toast && (
        <div
          className="pointer-events-none fixed bottom-6 left-1/2 -translate-x-1/2 z-50 px-4 py-2 rounded-full text-[12.5px] font-semibold whitespace-nowrap"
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
