import { SoundPreset } from '../types/keyboard';

let audioCtx: AudioContext | null = null;

function getAudioContext(): AudioContext | null {
  if (typeof window === 'undefined') return null;
  if (!audioCtx) {
    const Ctx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
    if (!Ctx) return null;
    audioCtx = new Ctx();
  }
  if (audioCtx.state === 'suspended') {
    audioCtx.resume().catch(() => {});
  }
  return audioCtx;
}

export function playKeyFeedback(
  kind: 'char' | 'space' | 'backspace' | 'enter' | 'fn',
  preset: SoundPreset,
  vibrate: boolean
): void {
  if (vibrate && typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function') {
    try {
      navigator.vibrate(kind === 'backspace' ? 14 : kind === 'enter' ? 18 : 10);
    } catch {
      // Ignore vibration blocks
    }
  }

  if (preset === 'off') return;
  const ctx = getAudioContext();
  if (!ctx) return;

  const now = ctx.currentTime;

  if (preset === 'soft') {
    // Gboard-inspired clean, soft tactile pop
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = 'sine';

    const startFreq =
      kind === 'space' ? 240 : kind === 'backspace' ? 200 : kind === 'enter' ? 290 : kind === 'fn' ? 260 : 320;
    const endFreq = kind === 'space' ? 120 : 140;

    osc.frequency.setValueAtTime(startFreq, now);
    osc.frequency.exponentialRampToValueAtTime(endFreq, now + 0.032);

    gain.gain.setValueAtTime(0.065, now);
    gain.gain.exponentialRampToValueAtTime(0.001, now + 0.038);

    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start(now);
    osc.stop(now + 0.04);
    return;
  }

  // Mechanical tactile thock
  const bufferSize = Math.floor(ctx.sampleRate * 0.028);
  const buffer = ctx.createBuffer(1, bufferSize, ctx.sampleRate);
  const data = buffer.getChannelData(0);
  for (let i = 0; i < bufferSize; i++) {
    const decay = Math.exp(-i / (bufferSize * 0.22));
    data[i] = (Math.random() * 2 - 1) * decay;
  }

  const noise = ctx.createBufferSource();
  noise.buffer = buffer;

  const filter = ctx.createBiquadFilter();
  filter.type = 'bandpass';
  filter.frequency.setValueAtTime(
    kind === 'space' ? 900 : kind === 'backspace' ? 1100 : kind === 'enter' ? 1300 : 1850,
    now
  );
  filter.Q.setValueAtTime(1.6, now);

  const gain = ctx.createGain();
  gain.gain.setValueAtTime(kind === 'space' ? 0.14 : 0.11, now);
  gain.gain.exponentialRampToValueAtTime(0.001, now + 0.028);

  noise.connect(filter);
  filter.connect(gain);
  gain.connect(ctx.destination);
  noise.start(now);

  const thump = ctx.createOscillator();
  const thumpGain = ctx.createGain();
  thump.type = 'triangle';
  thump.frequency.setValueAtTime(kind === 'space' ? 145 : 195, now);
  thump.frequency.exponentialRampToValueAtTime(65, now + 0.035);
  thumpGain.gain.setValueAtTime(0.08, now);
  thumpGain.gain.exponentialRampToValueAtTime(0.001, now + 0.04);
  thump.connect(thumpGain);
  thumpGain.connect(ctx.destination);
  thump.start(now);
  thump.stop(now + 0.042);
}
