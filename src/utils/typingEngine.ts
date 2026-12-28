import { InputMode } from '../types/keyboard';

type Tone = 0 | 1 | 2 | 3 | 4 | 5; // 0: none, 1: sắc, 2: huyền, 3: hỏi, 4: ngã, 5: nặng

const VOWEL_TABLE: Record<string, string[]> = {
  a: ['a', 'á', 'à', 'ả', 'ã', 'ạ'],
  ă: ['ă', 'ắ', 'ằ', 'ẳ', 'ẵ', 'ặ'],
  â: ['â', 'ấ', 'ầ', 'ẩ', 'ẫ', 'ậ'],
  e: ['e', 'é', 'è', 'ẻ', 'ẽ', 'ẹ'],
  ê: ['ê', 'ế', 'ề', 'ể', 'ễ', 'ệ'],
  i: ['i', 'í', 'ì', 'ỉ', 'ĩ', 'ị'],
  o: ['o', 'ó', 'ò', 'ỏ', 'õ', 'ọ'],
  ô: ['ô', 'ố', 'ồ', 'ổ', 'ỗ', 'ộ'],
  ơ: ['ơ', 'ớ', 'ờ', 'ở', 'ỡ', 'ợ'],
  u: ['u', 'ú', 'ù', 'ủ', 'ũ', 'ụ'],
  ư: ['ư', 'ứ', 'ừ', 'ử', 'ữ', 'ự'],
  y: ['y', 'ý', 'ỳ', 'ỷ', 'ỹ', 'ỵ'],
};

const CHAR_TO_BASE_TONE = new Map<string, { base: string; tone: Tone; upper: boolean }>();

for (const [base, forms] of Object.entries(VOWEL_TABLE)) {
  forms.forEach((ch, idx) => {
    CHAR_TO_BASE_TONE.set(ch, { base, tone: idx as Tone, upper: false });
    CHAR_TO_BASE_TONE.set(ch.toUpperCase(), { base, tone: idx as Tone, upper: true });
  });
}

const TELEX_TONES: Record<string, Tone> = {
  s: 1,
  f: 2,
  r: 3,
  x: 4,
  j: 5,
  z: 0,
};

const VNI_TONES: Record<string, Tone> = {
  '1': 1,
  '2': 2,
  '3': 3,
  '4': 4,
  '5': 5,
  '0': 0,
};

function isVowelChar(ch: string): boolean {
  return CHAR_TO_BASE_TONE.has(ch);
}

function withTone(base: string, tone: Tone, upper: boolean): string {
  const forms = VOWEL_TABLE[base];
  if (!forms) return upper ? base.toUpperCase() : base;
  const out = forms[tone] ?? forms[0];
  return upper ? out.toUpperCase() : out;
}

function matchCase(target: string, sample: string): string {
  const isUpper = sample === sample.toUpperCase() && sample !== sample.toLowerCase();
  return isUpper ? target.toUpperCase() : target;
}

function extractCurrentWord(textBefore: string): { prefix: string; word: string } {
  const match = textBefore.match(/([\p{L}\u0300-\u036f]+)$/u);
  if (!match) {
    return { prefix: textBefore, word: '' };
  }
  const word = match[1];
  return {
    prefix: textBefore.slice(0, textBefore.length - word.length),
    word,
  };
}

function findVowelCluster(word: string): { start: number; end: number; vowels: string[] } | null {
  let start = -1;
  let end = -1;
  for (let i = 0; i < word.length; i++) {
    if (isVowelChar(word[i])) {
      // Skip 'u' in 'qu' and 'i' in 'gi' when followed by another vowel
      const lower = word[i].toLowerCase();
      const prev = i > 0 ? word[i - 1].toLowerCase() : '';
      const next = i + 1 < word.length ? word[i + 1].toLowerCase() : '';
      if (lower === 'u' && prev === 'q' && next && isVowelChar(word[i + 1])) {
        continue;
      }
      if (lower === 'i' && prev === 'g' && next && isVowelChar(word[i + 1])) {
        continue;
      }
      if (start === -1) start = i;
      end = i;
    } else if (start !== -1) {
      break;
    }
  }
  if (start === -1) return null;
  const vowels: string[] = [];
  for (let i = start; i <= end; i++) {
    vowels.push(word[i]);
  }
  return { start, end, vowels };
}

function pickToneIndex(word: string, cluster: { start: number; end: number; vowels: string[] }): number {
  const bases = cluster.vowels.map((ch) => CHAR_TO_BASE_TONE.get(ch)!.base);
  const hasTrailingConsonant = cluster.end < word.length - 1;

  if (bases.length === 1) return cluster.start;

  // Priority for accented vowels with circumflex/horn/breve
  for (let i = 0; i < bases.length; i++) {
    if (['ê', 'ô', 'ơ', 'â', 'ă', 'ư'].includes(bases[i])) {
      // For 'ươ' place on 'ơ'
      if (bases[i] === 'ư' && i + 1 < bases.length && bases[i + 1] === 'ơ') {
        return cluster.start + i + 1;
      }
      return cluster.start + i;
    }
  }

  if (bases.length === 2) {
    const pair = bases.join('');
    if (['oa', 'oe', 'uy'].includes(pair)) {
      return cluster.start + 1;
    }
    return hasTrailingConsonant ? cluster.start + 1 : cluster.start;
  }

  // 3+ vowels: place on the second vowel
  return cluster.start + 1;
}

function getCurrentTone(word: string): Tone {
  for (const ch of word) {
    const info = CHAR_TO_BASE_TONE.get(ch);
    if (info && info.tone !== 0) return info.tone;
  }
  return 0;
}

function applyTone(word: string, tone: Tone): string {
  const cluster = findVowelCluster(word);
  if (!cluster) return word;
  const chars = Array.from(word);
  // Clear all existing tones inside the cluster
  for (let i = cluster.start; i <= cluster.end; i++) {
    const info = CHAR_TO_BASE_TONE.get(chars[i]);
    if (info) {
      chars[i] = withTone(info.base, 0, info.upper);
    }
  }
  if (tone !== 0) {
    const targetIdx = pickToneIndex(word, cluster);
    const info = CHAR_TO_BASE_TONE.get(chars[targetIdx]);
    if (info) {
      chars[targetIdx] = withTone(info.base, tone, info.upper);
    }
  }
  return chars.join('');
}

function transformLastMatchingVowel(
  word: string,
  matchBases: string[],
  replacer: (base: string) => string,
  preserveUndo?: { fromBase: string; restoreKey: string }
): { changed: boolean; result: string; undone?: boolean } {
  const chars = Array.from(word);
  for (let i = chars.length - 1; i >= 0; i--) {
    const info = CHAR_TO_BASE_TONE.get(chars[i]);
    if (!info) continue;
    if (matchBases.includes(info.base)) {
      const nextBase = replacer(info.base);
      chars[i] = withTone(nextBase, info.tone, info.upper);
      const result = chars.join('');
      const currentTone = getCurrentTone(result);
      return {
        changed: true,
        result: currentTone !== 0 ? applyTone(result, currentTone) : result,
      };
    }
    if (preserveUndo && info.base === preserveUndo.fromBase) {
      chars[i] = withTone(
        preserveUndo.fromBase === 'â'
          ? 'a'
          : preserveUndo.fromBase === 'ă'
            ? 'a'
            : preserveUndo.fromBase === 'ê'
              ? 'e'
              : preserveUndo.fromBase === 'ô'
                ? 'o'
                : preserveUndo.fromBase === 'ơ'
                  ? 'o'
                  : 'u',
        info.tone,
        info.upper
      );
      return {
        changed: true,
        result: chars.join('') + preserveUndo.restoreKey,
        undone: true,
      };
    }
  }
  return { changed: false, result: word };
}

function tryApplyUoHorn(word: string): string | null {
  const chars = Array.from(word);
  for (let i = chars.length - 2; i >= 0; i--) {
    const c1 = CHAR_TO_BASE_TONE.get(chars[i]);
    const c2 = CHAR_TO_BASE_TONE.get(chars[i + 1]);
    if (c1 && c2 && c1.base === 'u' && c2.base === 'o') {
      chars[i] = withTone('ư', c1.tone, c1.upper);
      chars[i + 1] = withTone('ơ', c2.tone, c2.upper);
      const joined = chars.join('');
      const tone = getCurrentTone(joined);
      return tone !== 0 ? applyTone(joined, tone) : joined;
    }
  }
  return null;
}

function applyTelex(word: string, key: string): string {
  const lower = key.toLowerCase();

  if (word.length === 0) {
    if (lower === 'w') return key === 'W' ? 'Ư' : 'ư';
    return key;
  }

  // d -> đ, đ -> dd
  if (lower === 'd') {
    const last = word[word.length - 1];
    if (last === 'd' || last === 'D') {
      return word.slice(0, -1) + matchCase('đ', last);
    }
    if (last === 'đ' || last === 'Đ') {
      return word.slice(0, -1) + matchCase('d', last) + key;
    }
    return word + key;
  }

  // Circumflex: a, e, o
  if (lower === 'a') {
    const res = transformLastMatchingVowel(word, ['a'], () => 'â', {
      fromBase: 'â',
      restoreKey: key,
    });
    return res.changed ? res.result : word + key;
  }
  if (lower === 'e') {
    const res = transformLastMatchingVowel(word, ['e'], () => 'ê', {
      fromBase: 'ê',
      restoreKey: key,
    });
    return res.changed ? res.result : word + key;
  }
  if (lower === 'o') {
    const res = transformLastMatchingVowel(word, ['o'], () => 'ô', {
      fromBase: 'ô',
      restoreKey: key,
    });
    return res.changed ? res.result : word + key;
  }

  // Horn / Breve: w
  if (lower === 'w') {
    const uo = tryApplyUoHorn(word);
    if (uo) return uo;

    const chars = Array.from(word);
    for (let i = chars.length - 1; i >= 0; i--) {
      const info = CHAR_TO_BASE_TONE.get(chars[i]);
      if (!info) continue;
      if (info.base === 'u') {
        chars[i] = withTone('ư', info.tone, info.upper);
        return chars.join('');
      }
      if (info.base === 'o') {
        chars[i] = withTone('ơ', info.tone, info.upper);
        return chars.join('');
      }
      if (info.base === 'a') {
        chars[i] = withTone('ă', info.tone, info.upper);
        return chars.join('');
      }
      if (info.base === 'ư') {
        chars[i] = withTone('u', info.tone, info.upper);
        return chars.join('') + key;
      }
      if (info.base === 'ơ') {
        chars[i] = withTone('o', info.tone, info.upper);
        return chars.join('') + key;
      }
      if (info.base === 'ă') {
        chars[i] = withTone('a', info.tone, info.upper);
        return chars.join('') + key;
      }
    }
    return word + (key === 'W' ? 'Ư' : 'ư');
  }

  // Tones: s, f, r, x, j, z
  if (lower in TELEX_TONES) {
    const nextTone = TELEX_TONES[lower];
    const cluster = findVowelCluster(word);
    if (!cluster) return word + key;

    const currentTone = getCurrentTone(word);
    if (nextTone === 0) {
      if (currentTone !== 0) return applyTone(word, 0);
      return word + key;
    }
    if (currentTone === nextTone) {
      return applyTone(word, 0) + key;
    }
    return applyTone(word, nextTone);
  }

  // If user types another vowel/consonant after tone already applied, keep tone repositioned
  const combined = word + key;
  const currentTone = getCurrentTone(combined);
  if (currentTone !== 0 && isVowelChar(key)) {
    return applyTone(combined, currentTone);
  }
  return combined;
}

function applyVni(word: string, key: string): string {
  if (word.length === 0) return key;

  if (key === '9') {
    const chars = Array.from(word);
    for (let i = chars.length - 1; i >= 0; i--) {
      if (chars[i] === 'd' || chars[i] === 'D') {
        chars[i] = matchCase('đ', chars[i]);
        return chars.join('');
      }
      if (chars[i] === 'đ' || chars[i] === 'Đ') {
        chars[i] = matchCase('d', chars[i]);
        return chars.join('') + '9';
      }
    }
    return word + key;
  }

  if (key === '6') {
    const chars = Array.from(word);
    for (let i = chars.length - 1; i >= 0; i--) {
      const info = CHAR_TO_BASE_TONE.get(chars[i]);
      if (!info) continue;
      if (info.base === 'a') {
        chars[i] = withTone('â', info.tone, info.upper);
        return applyTone(chars.join(''), getCurrentTone(chars.join('')));
      }
      if (info.base === 'e') {
        chars[i] = withTone('ê', info.tone, info.upper);
        return applyTone(chars.join(''), getCurrentTone(chars.join('')));
      }
      if (info.base === 'o') {
        chars[i] = withTone('ô', info.tone, info.upper);
        return applyTone(chars.join(''), getCurrentTone(chars.join('')));
      }
      if (info.base === 'â' || info.base === 'ê' || info.base === 'ô') {
        const plain = info.base === 'â' ? 'a' : info.base === 'ê' ? 'e' : 'o';
        chars[i] = withTone(plain, info.tone, info.upper);
        return chars.join('') + '6';
      }
    }
    return word + key;
  }

  if (key === '7') {
    const uo = tryApplyUoHorn(word);
    if (uo) return uo;
    const chars = Array.from(word);
    for (let i = chars.length - 1; i >= 0; i--) {
      const info = CHAR_TO_BASE_TONE.get(chars[i]);
      if (!info) continue;
      if (info.base === 'u') {
        chars[i] = withTone('ư', info.tone, info.upper);
        return chars.join('');
      }
      if (info.base === 'o') {
        chars[i] = withTone('ơ', info.tone, info.upper);
        return chars.join('');
      }
      if (info.base === 'ư') {
        chars[i] = withTone('u', info.tone, info.upper);
        return chars.join('') + '7';
      }
      if (info.base === 'ơ') {
        chars[i] = withTone('o', info.tone, info.upper);
        return chars.join('') + '7';
      }
    }
    return word + key;
  }

  if (key === '8') {
    const res = transformLastMatchingVowel(word, ['a'], () => 'ă', {
      fromBase: 'ă',
      restoreKey: '8',
    });
    return res.changed ? res.result : word + key;
  }

  if (key in VNI_TONES) {
    const nextTone = VNI_TONES[key];
    const cluster = findVowelCluster(word);
    if (!cluster) return word + key;
    const currentTone = getCurrentTone(word);
    if (nextTone === 0) {
      return currentTone !== 0 ? applyTone(word, 0) : word + key;
    }
    if (currentTone === nextTone) {
      return applyTone(word, 0) + key;
    }
    return applyTone(word, nextTone);
  }

  return word + key;
}

export function splitGraphemes(input: string): string[] {
  if (typeof Intl !== 'undefined' && typeof Intl.Segmenter === 'function') {
    const seg = new Intl.Segmenter('vi', { granularity: 'grapheme' });
    return Array.from(seg.segment(input), (s) => s.segment);
  }
  return input.match(/\P{M}\p{M}*|\p{M}/gu) ?? Array.from(input);
}

function isCharUpper(ch: string): boolean {
  const base = ch.normalize('NFD')[0] ?? ch;
  return base === base.toUpperCase() && base !== base.toLowerCase();
}

function applyEde(word: string, key: string): string {
  const lower = key.toLowerCase();
  if (word.length === 0) return key;

  const graphemes = splitGraphemes(word);
  const last = graphemes[graphemes.length - 1];
  const lastNorm = last.normalize('NFC');
  const lastLower = lastNorm.toLowerCase();
  const upper = isCharUpper(last);
  const prefix = graphemes.slice(0, -1).join('');

  const pick = (lo: string, hi: string) => (upper ? hi : lo);

  // Double-tap consonants: bb->ƀ/Ƀ, cc->č/Č, dd->đ/Đ, nn->ñ/Ñ
  if (lower === 'b') {
    if (lastLower === 'b') return prefix + pick('ƀ', 'Ƀ');
    if (lastLower === 'ƀ') return prefix + pick('b', 'B') + key;
  }
  if (lower === 'c') {
    if (lastLower === 'c') return prefix + pick('č', 'Č');
    if (lastLower === 'č') return prefix + pick('c', 'C') + key;
  }
  if (lower === 'd') {
    if (lastLower === 'd') return prefix + pick('đ', 'Đ');
    if (lastLower === 'đ') return prefix + pick('d', 'D') + key;
  }
  if (lower === 'n') {
    if (lastLower === 'n') return prefix + pick('ñ', 'Ñ');
    if (lastLower === 'ñ') return prefix + pick('n', 'N') + key;
  }

  // Double-tap vowels: aa->â/Â, ee->ê/Ê, oo->ô/Ô, uu->ŭ/Ŭ (NOTE: ii stays ii!)
  if (lower === 'a') {
    if (lastLower === 'a') return prefix + pick('â', 'Â');
    if (lastLower === 'â') return prefix + pick('a', 'A') + key;
  }
  if (lower === 'e') {
    if (lastLower === 'e') return prefix + pick('ê', 'Ê');
    if (lastLower === 'ê') return prefix + pick('e', 'E') + key;
  }
  if (lower === 'o') {
    if (lastLower === 'o') return prefix + pick('ô', 'Ô');
    if (lastLower === 'ô') return prefix + pick('o', 'O') + key;
  }
  if (lower === 'u') {
    if (lastLower === 'u') return prefix + pick('u\u0306', 'U\u0306');
    if (lastLower === 'u\u0306') return prefix + pick('u', 'U') + key;
  }

  // O + W -> Ơ/ơ (plus helpful ư/ă/ĕ)
  if (lower === 'w') {
    if (lastLower === 'o') return prefix + pick('ơ', 'Ơ');
    if (lastLower === 'ơ') return prefix + pick('o', 'O') + key;
    if (lastLower === 'a') return prefix + pick('ă', 'Ă');
    if (lastLower === 'e') return prefix + pick('e\u0306', 'E\u0306');
    if (lastLower === 'u') return prefix + pick('ư', 'Ư');
  }

  // + X breve combinations: ix->ĭ, ax->ă, ox->ŏ, ôx->ô̆, âx->â̆, ex->ĕ, êx->ê̆, ơx->ơ̆, ux->ŭ, ưx->ư̆, yx->y̆
  if (lower === 'x') {
    if (lastLower === 'i') return prefix + pick('i\u0306', 'I\u0306');
    if (lastLower === 'i\u0306') return prefix + pick('i', 'I') + key;
    if (lastLower === 'a') return prefix + pick('ă', 'Ă');
    if (lastLower === 'ă') return prefix + pick('a', 'A') + key;
    if (lastLower === 'o') return prefix + pick('o\u0306', 'O\u0306');
    if (lastLower === 'o\u0306') return prefix + pick('o', 'O') + key;
    if (lastLower === 'ô') return prefix + pick('ô\u0306', 'Ô\u0306');
    if (lastLower === 'ô\u0306') return prefix + pick('ô', 'Ô') + key;
    if (lastLower === 'â') return prefix + pick('â\u0306', 'Â\u0306');
    if (lastLower === 'â\u0306') return prefix + pick('â', 'Â') + key;
    if (lastLower === 'ê') return prefix + pick('ê\u0306', 'Ê\u0306');
    if (lastLower === 'ê\u0306') return prefix + pick('ê', 'Ê') + key;
    if (lastLower === 'ơ') return prefix + pick('ơ\u0306', 'Ơ\u0306');
    if (lastLower === 'ơ\u0306') return prefix + pick('ơ', 'Ơ') + key;
    if (lastLower === 'u') return prefix + pick('u\u0306', 'U\u0306');
    if (lastLower === 'u\u0306') return prefix + pick('u', 'U') + key;
    if (lastLower === 'ư') return prefix + pick('ư\u0306', 'Ư\u0306');
    if (lastLower === 'ư\u0306') return prefix + pick('ư', 'Ư') + key;
    if (lastLower === 'e') return prefix + pick('e\u0306', 'E\u0306');
    if (lastLower === 'e\u0306') return prefix + pick('e', 'E') + key;
    if (lastLower === 'y') return prefix + pick('y\u0306', 'Y\u0306');
    if (lastLower === 'y\u0306') return prefix + pick('y', 'Y') + key;
  }

  return word + key;
}

export function insertWithInputMode(
  text: string,
  caretStart: number,
  caretEnd: number,
  key: string,
  mode: InputMode
): { text: string; caret: number } {
  const before = text.slice(0, caretStart);
  const after = text.slice(caretEnd);

  // Only transform single letters or VNI digits inside an active word
  const isTransformable =
    (mode === 'vi-telex' && /^[a-zA-Z]$/.test(key)) ||
    (mode === 'vi-vni' && /^[a-zA-Z0-9]$/.test(key)) ||
    (mode === 'ede' && /^[a-zA-Z]$/.test(key));

  if (!isTransformable) {
    return { text: before + key + after, caret: before.length + key.length };
  }

  const { prefix, word } = extractCurrentWord(before);
  let nextWord = word + key;

  if (mode === 'vi-telex') {
    nextWord = applyTelex(word, key);
  } else if (mode === 'vi-vni') {
    nextWord = applyVni(word, key);
  } else if (mode === 'ede') {
    nextWord = applyEde(word, key);
  }

  const nextBefore = prefix + nextWord;
  return { text: nextBefore + after, caret: nextBefore.length };
}

export function getActiveWord(textBefore: string): { prefix: string; word: string } {
  return extractCurrentWord(textBefore);
}

export function replaceActiveWord(
  text: string,
  caretStart: number,
  caretEnd: number,
  replacement: string,
  appendSpace = true
): { text: string; caret: number } {
  const before = text.slice(0, caretStart);
  const after = text.slice(caretEnd);
  const { prefix } = extractCurrentWord(before);
  const needsSpace = appendSpace && (after.length === 0 || !/^\s/.test(after));
  const inserted = needsSpace ? replacement + ' ' : replacement;
  const nextBefore = prefix + inserted;
  return { text: nextBefore + after, caret: nextBefore.length };
}

export const SYMBOL_POPUP_MAP: Record<string, string[]> = {
  // Digits & fractions/superscripts
  '1': ['¹', '½', '⅓', '¼', '⅛'],
  '2': ['²', '⅔', '⅖'],
  '3': ['³', '¾', '⅗', '⅜'],
  '4': ['⁴', '⅘'],
  '5': ['⁵', '⅝'],
  '6': ['⁶'],
  '7': ['⁷', '⅞'],
  '8': ['⁸', '∞'],
  '9': ['⁹'],
  '0': ['⁰', '°', 'ø', '∅'],
  // Core punctuation
  '.': [',', '!', '?', '…', ':', ';', '—', '–', '·', '•', '¿', '¡'],
  ',': ['.', '?', '!', ';', ':', '…', '‚', '„', '·'],
  '?': ['¿', '؟', '‽', '!', '…'],
  '!': ['¡', '‼', '⁉', '?', '…'],
  ':': [';', '…', '—', '·', '∶'],
  ';': [':', ',', '…', '—'],
  // Quotes & apostrophes
  '"': ['“', '”', '„', '«', '»', '‟', '′', '″'],
  "'": ['‘', '’', '‚', '‹', '›', '′', '`'],
  '`': ['´', '‘', '’', "'", '^', '~'],
  // Dashes, slashes & bars
  '-': ['–', '—', '_', '·', '•', '±', '~'],
  '_': ['-', '–', '—', '‾'],
  '/': ['\\', '|', '¦', '÷', '⁄'],
  '\\': ['/', '|', '¦'],
  '|': ['¦', '‖', '/', '\\'],
  // Brackets & arrows
  '(': ['[', '{', '<', '⟨', '«'],
  ')': [']', '}', '>', '⟩', '»'],
  '[': ['(', '{', '⟨', '「', '『'],
  ']': [')', '}', '⟩', '」', '』'],
  '{': ['(', '[', '⟨', '〈'],
  '}': [')', ']', '⟩', '〉'],
  '<': ['≤', '«', '‹', '⟨', '←', '⇐'],
  '>': ['≥', '»', '›', '⟩', '→', '⇒'],
  // Math, currency & special symbols
  '+': ['±', '∓', '×', '÷', '∑', '√'],
  '=': ['≠', '≈', '≡', '≤', '≥', '±', '∞'],
  '*': ['×', '·', '•', '†', '‡', '★', '☆'],
  '%': ['‰', '‱', '°', '℃', '℉'],
  '&': ['§', '¶', '†', '‡'],
  '#': ['№', '§', '¶', '♪', '♫'],
  '@': ['©', '®', '™', '℠'],
  '₫': ['$', '€', '£', '¥', '¢', '₹', '₩', '₿'],
  '$': ['₫', '€', '£', '¥', '¢', '₹', '₩', '₿'],
  '€': ['₫', '$', '£', '¥', '¢'],
  '£': ['₫', '$', '€', '¥', '¢'],
  '¢': ['₫', '$', '€', '£', '¥'],
  '~': ['≈', '≃', '∼', '±', '-'],
  '^': ['↑', '↓', '←', '→', '↕', '↔', '°'],
  '•': ['·', '◦', '▪', '▫', '●', '○', '★', '♦'],
  '°': ['℃', '℉', '′', '″', '‰'],
  '÷': ['/', '∶', '±', '×'],
  '×': ['*', '·', '±', '÷'],
  '√': ['∛', '∜', '∑', 'π', 'Δ'],
  'π': ['Ω', 'μ', 'α', 'β', 'θ', 'Δ', '∑'],
  'Δ': ['π', 'Ω', 'λ', 'σ', 'α', 'β'],
  '¶': ['§', '†', '‡', '©', '®'],
  '©': ['®', '™', '℠', '§'],
  '®': ['©', '™', '℠'],
  '™': ['©', '®', '℠'],
  '✓': ['✔', '✕', '✖', '✗', '✘', '☑', '☒'],
};

export const LONG_PRESS_MAP_EDE: Record<string, string[]> = {
  ...SYMBOL_POPUP_MAP,
  a: ['ă', 'â', 'â\u0306', 'ǎ', 'â\u030c', 'ā', 'ä'],
  e: ['e\u0306', 'ê', 'ê\u0306', 'ě', 'ê\u030c', 'ē', 'ë'],
  i: ['i\u0306', 'î', 'î\u0306', 'ǐ', 'ī', 'ï'],
  o: ['o\u0306', 'ô', 'ô\u0306', 'ơ', 'ơ\u0306', 'ǒ', 'ô\u030c', 'ō'],
  u: ['u\u0306', 'ư', 'ư\u0306', 'û', 'û\u0306', 'ǔ', 'ư\u030c', 'ū'],
  y: ['y\u0306', 'ŷ', 'ŷ\u0306', 'ȳ', 'ÿ'],
  b: ['ƀ'],
  c: ['č'],
  d: ['đ'],
  n: ['ñ'],
  q: ['1'],
  w: ['2'],
  r: ['4'],
  t: ['5'],
  p: ['0'],
};

export const LONG_PRESS_MAP: Record<string, string[]> = {
  ...SYMBOL_POPUP_MAP,
  a: ['â', 'â\u0306', 'ă', 'á', 'à', 'ả', 'ã', 'ạ'],
  e: ['ê', 'ê\u0306', 'e\u0306', 'é', 'è', 'ẻ', 'ẽ', 'ẹ'],
  i: ['i\u0306', 'í', 'ì', 'ỉ', 'ĩ', 'ị'],
  o: ['ô', 'ô\u0306', 'o\u0306', 'ơ', 'ơ\u0306', 'ó', 'ò', 'ỏ', 'õ', 'ọ'],
  u: ['u\u0306', 'ư', 'ư\u0306', 'ú', 'ù', 'ủ', 'ũ', 'ụ'],
  y: ['y\u0306', 'ý', 'ỳ', 'ỷ', 'ỹ', 'ỵ'],
  b: ['ƀ'],
  c: ['č'],
  d: ['đ'],
  n: ['ñ'],
  q: ['1'],
  w: ['2'],
  r: ['4'],
  t: ['5'],
  p: ['0'],
};

export function getPhraseDeleteStart(beforeCaret: string): number {
  if (!beforeCaret) return 0;
  let end = beforeCaret.length;
  // Trim trailing spaces/tabs first
  while (end > 0 && (beforeCaret[end - 1] === ' ' || beforeCaret[end - 1] === '\t')) {
    end -= 1;
  }
  if (end === 0) return 0;
  const delimRe = /[.,;:!?\n—–]/;
  // If right on a delimiter, delete the delimiter cluster + preceding spaces
  if (delimRe.test(beforeCaret[end - 1])) {
    while (end > 0 && (delimRe.test(beforeCaret[end - 1]) || beforeCaret[end - 1] === ' ')) {
      end -= 1;
    }
    return end;
  }
  // Scan backwards for nearest clause boundary OR up to 3 words back
  let words = 0;
  let inWord = false;
  for (let i = end - 1; i >= 0; i -= 1) {
    const ch = beforeCaret[i];
    if (delimRe.test(ch)) {
      return i + 1;
    }
    const isSpace = ch === ' ' || ch === '\t';
    if (!isSpace) {
      inWord = true;
    } else if (inWord) {
      words += 1;
      inWord = false;
      if (words >= 3) {
        return i + 1;
      }
    }
  }
  return 0;
}

export const EDE_QUICK_CHARS = [
  'ƀ',
  'č',
  'đ',
  'ñ',
  'ă',
  'â',
  'â\u0306',
  'ê',
  'e\u0306',
  'ê\u0306',
  'i\u0306',
  'ô',
  'o\u0306',
  'ô\u0306',
  'ơ',
  'ơ\u0306',
  'ư',
  'u\u0306',
  'ư\u0306',
  'y\u0306',
];
