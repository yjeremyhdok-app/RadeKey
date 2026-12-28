/**
 * Centralized Design Tokens — Offset Poppy
 * Source: /DESIGN.md (https://stringers.io/styles/cards/offset-poppy.md)
 *
 * Light mode is the only look for the application chrome:
 * cool proof-sheet paper (#EDEFF3), borderless white cards (#FFFFFF),
 * near-black ink (#14141A), and three process inks (cyan, magenta, yellow)
 * used strictly as small, exact marks blended with multiply where they overlap.
 */

export const OFFSET_POPPY = {
  colors: {
    primary: '#14141A',
    accent: '#FF2D8A',
    canvas: '#EDEFF3',
    card: '#FFFFFF',
    ink: '#14141A',
    secondary: '#636572',
    hairline: '#D5D8E0',
    tickOff: '#B4B8C4',
    onInk: '#FFFFFF',
    // Process inks — never use for text or primary buttons
    cyan: '#00B4EA',
    magenta: '#FF2D8A',
    yellow: '#FFD60A',
    // Screen / canvas proof inks
    screenCyan: '#00B2EA',
    screenMagenta: '#FF2684',
    screenYellow: '#FFDE14',
    ditherDark: '#261CBE',
    ditherLight: '#FFD6E2',
    // Interactive pad & shadows
    pad: 'rgba(255, 255, 255, 0.92)',
    padShadow: '0 5px 12px rgba(0, 0, 0, 0.18)',
    handleShadow: '0 3px 8px rgba(0, 0, 0, 0.20)',
    glassBg: 'rgba(255, 255, 255, 0.78)',
    glassBorder: 'rgba(255, 255, 255, 0.65)',
  },
  fonts: {
    display: '"Archivo", "Plus Jakarta Sans", "Be Vietnam Pro", system-ui, sans-serif',
    body: '"Be Vietnam Pro", system-ui, -apple-system, sans-serif',
    mono: '"JetBrains Mono", ui-monospace, SFMono-Regular, monospace',
  },
  radii: {
    thumb: 14,
    thumbRing: 17,
    galleryImage: 22,
    summaryImage: 24,
    card: 28,
    heroImage: 30,
    pill: 9999,
  },
  spacing: {
    screenMargin: 16,
    detailMargin: 20,
    controlMargin: 24,
    galleryGap: 14,
    cardPadding: 18,
    thumbGap: 9,
    roundButton: 44,
    registerPad: 116,
    inkDisc: 40,
    rulerHeight: 30,
    settingRow: 54,
    ctaHeight: 56,
    tabItemWidth: 92,
    tabItemHeight: 52,
  },
} as const;

export type OffsetPoppyTokens = typeof OFFSET_POPPY;
