import { InputMode } from '../types/keyboard';

const VI_WORDS = [
  'xin', 'chào', 'bạn', 'cảm', 'ơn', 'rất', 'nhiều', 'nhé', 'nha', 'vâng', 'được', 'không',
  'có', 'mình', 'tôi', 'anh', 'chị', 'em', 'hôm', 'nay', 'ngày', 'mai', 'qua', 'đang',
  'làm', 'gì', 'thế', 'nào', 'vậy', 'đây', 'đó', 'kia', 'ở', 'đâu', 'về', 'đi', 'lại',
  'rồi', 'chưa', 'vừa', 'mới', 'cũng', 'rất', 'lắm', 'quá', 'thật', 'tuyệt', 'vời', 'tốt',
  'đẹp', 'hay', 'vui', 'buồn', 'khỏe', 'bình', 'an', 'hạnh', 'phúc', 'yêu', 'thương',
  'bàn', 'phím', 'android', 'điện', 'thoại', 'màn', 'hình', 'ứng', 'dụng', 'nhắn', 'tin',
  'ghi', 'chú', 'tìm', 'kiếm', 'cài', 'đặt', 'giao', 'diện', 'chế', 'độ', 'một', 'tay',
  'tiếng', 'việt', 'êđê', 'tây', 'nguyên', 'buôn', 'ma', 'thuột', 'cà', 'phê', 'sáng',
  'trưa', 'chiều', 'tối', 'đêm', 'ăn', 'cơm', 'uống', 'nước', 'ngủ', 'ngon', 'chúc',
  'công', 'việc', 'học', 'tập', 'gia', 'đình', 'bạn', 'bè', 'thời', 'gian', 'nhanh',
  'chậm', 'nhỏ', 'lớn', 'mở', 'đóng', 'gửi', 'nhận', 'xem', 'nghe', 'nói', 'viết', 'gõ',
  'chữ', 'dấu', 'vuốt', 'chạm', 'rung', 'âm', 'thanh', 'màu', 'sắc', 'bộ', 'nhớ', 'tạm',
  'sao', 'chép', 'dán', 'xóa', 'thêm', 'lưu', 'xong', 'tiếp', 'theo', 'trước', 'sau',
  'hẹn', 'gặp', 'cần', 'muốn', 'thích', 'biết', 'hiểu', 'nhớ', 'quên', 'đúng', 'sai',
];

const VI_NEXT_MAP: Record<string, string[]> = {
  xin: ['chào', 'lỗi', 'phép'],
  chào: ['bạn', 'buổi', 'mọi'],
  cảm: ['ơn', 'thấy', 'giác'],
  ơn: ['bạn', 'rất', 'nhiều'],
  rất: ['nhiều', 'vui', 'tốt'],
  hôm: ['nay', 'qua', 'kia'],
  bàn: ['phím', 'làm', 'ghế'],
  phím: ['android', 'gõ', 'số'],
  tiếng: ['việt', 'êđê', 'anh'],
  buôn: ['ma', 'làng', 'bán'],
  ma: ['thuột', 'mới'],
  cà: ['phê', 'chua', 'rốt'],
  chúc: ['bạn', 'mừng', 'ngủ'],
  ngủ: ['ngon', 'sớm', 'chưa'],
  tìm: ['kiếm', 'hiểu', 'thấy'],
  cài: ['đặt', 'lại', 'mới'],
  giao: ['diện', 'hàng', 'lưu'],
  ghi: ['chú', 'nhớ', 'lại'],
};

const EDE_WORDS = [
  'hě', 'mơak', 'klei', 'êđê', 'aê', 'adêh', 'amĭ', 'ama', 'anăn', 'anei', 'bĭ', 'ƀăng',
  'ƀu', 'čơh', 'čĭ', 'čŭ', 'đưm', 'đăm', 'găp', 'hơĭ', 'kăp', 'kâo', 'kơ', 'kăn', 'mơng',
  'mơ̆', 'mñĭ', 'nŭ', 'ñu', 'pô', 'srăng', 'tĭ', 'tŭ', 'wal', 'yơh', 'dĭ', 'đơ̆ng',
  'rơ̆ng', 'krĭng', 'buôn', 'prông', 'jăk', 'kơjăp', 'sĭt', 'čơ̆', 'gĭt', 'mơ̆ng',
];

const EDE_NEXT_MAP: Record<string, string[]> = {
  klei: ['êđê', 'mơak', 'hơĭ'],
  kâo: ['mơak', 'sĭt', 'srăng'],
  hě: ['aê', 'amĭ', 'ñu'],
  jăk: ['mơak', 'kơjăp', 'yơh'],
};

const EN_WORDS = [
  'hello', 'thanks', 'thank', 'good', 'great', 'nice', 'morning', 'night', 'today',
  'tomorrow', 'android', 'keyboard', 'typing', 'message', 'notes', 'search', 'theme',
  'dark', 'light', 'sound', 'haptic', 'swipe', 'glide', 'language', 'vietnamese',
  'rade', 'coffee', 'please', 'sorry', 'yes', 'sure', 'awesome', 'ready', 'quick',
  'brown', 'fox', 'jumps', 'over', 'lazy', 'dog', 'hello', 'world', 'send', 'copy',
  'paste', 'clear', 'settings', 'height', 'border', 'popup', 'emoji', 'clipboard',
];

const EN_NEXT_MAP: Record<string, string[]> = {
  thank: ['you', 'so', 'god'],
  good: ['morning', 'night', 'idea'],
  android: ['keyboard', 'theme', 'phone'],
  hello: ['world', 'there', 'friend'],
};

function stripDiacritics(input: string): string {
  return input
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/đ/g, 'd')
    .replace(/ƀ/g, 'b')
    .replace(/č/g, 'c')
    .replace(/ñ/g, 'n');
}

export function getSuggestions(
  activeWord: string,
  prevWord: string,
  mode: InputMode
): string[] {
  const dict = mode === 'ede' ? EDE_WORDS : mode === 'en' ? EN_WORDS : VI_WORDS;
  const nextMap = mode === 'ede' ? EDE_NEXT_MAP : mode === 'en' ? EN_NEXT_MAP : VI_NEXT_MAP;

  if (!activeWord) {
    const prevKey = prevWord.toLowerCase();
    if (prevKey && nextMap[prevKey]) {
      return nextMap[prevKey].slice(0, 3);
    }
    if (mode === 'ede') return ['Klei', 'Mơak', 'Jăk'];
    if (mode === 'en') return ['Hello', 'Thanks', 'Android'];
    return ['Xin chào', 'Cảm ơn', 'Rất vui'];
  }

  const normalized = stripDiacritics(activeWord);
  const exact: string[] = [];
  const prefix: string[] = [];

  for (const word of dict) {
    const normWord = stripDiacritics(word);
    if (normWord === normalized && word.toLowerCase() !== activeWord.toLowerCase()) {
      exact.push(word);
    } else if (normWord.startsWith(normalized) && normWord !== normalized) {
      prefix.push(word);
    }
  }

  const isCap =
    activeWord[0] === activeWord[0].toUpperCase() &&
    activeWord[0] !== activeWord[0].toLowerCase();

  const applyCase = (w: string) =>
    isCap ? w.charAt(0).toUpperCase() + w.slice(1) : w;

  const combined = Array.from(new Set([...exact, ...prefix])).slice(0, 3);
  if (combined.length > 0) return combined.map(applyCase);
  return [activeWord];
}

export function matchGlideWord(keySequence: string[], mode: InputMode): string | null {
  if (keySequence.length < 2) return null;
  const seq = keySequence.join('').toLowerCase();
  const first = seq[0];
  const last = seq[seq.length - 1];
  const seqSet = new Set(seq.split(''));

  const dict = mode === 'ede' ? EDE_WORDS : mode === 'en' ? EN_WORDS : VI_WORDS;

  let bestWord: string | null = null;
  let bestScore = -Infinity;

  for (const word of dict) {
    const plain = stripDiacritics(word);
    if (plain.length < 2) continue;
    if (plain[0] !== first) continue;

    let score = 0;
    if (plain[plain.length - 1] === last) score += 4;
    else if (seq.slice(-2).includes(plain[plain.length - 1])) score += 2;

    // Order subsequence match
    let idx = 0;
    let matched = 0;
    for (let i = 0; i < plain.length; i++) {
      const ch = plain[i];
      const found = seq.indexOf(ch, idx);
      if (found !== -1) {
        matched++;
        idx = found + 1;
      } else if (seqSet.has(ch)) {
        matched += 0.4;
      }
    }

    const coverage = matched / plain.length;
    if (coverage < 0.65) continue;

    score += coverage * 8 - Math.abs(plain.length - Math.min(seq.length, plain.length + 2)) * 0.4;

    if (score > bestScore) {
      bestScore = score;
      bestWord = word;
    }
  }

  return bestWord;
}
