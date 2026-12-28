---
version: alpha
name: Offset Poppy
description: "A light iOS style set like a printer's proof sheet: cool grey-white paper, near-black expanded SF Pro headlines and three process inks (cyan, magenta, yellow) used as small, exact marks. All the noise lives inside the pictures, which are genuinely processed pixel by pixel with misregistration, halftone, pixel sorting, melting, block displacement or two-ink dither. The chrome around them stays clean, rounded and still."
colors:
  primary: "#14141A"
  accent: "#FF2D8A"
  light:
    canvas: "#EDEFF3"
    card: "#FFFFFF"
    ink: "#14141A"
    secondary: "#636572"
    hairline: "#D5D8E0"
    tick-off: "#B4B8C4"
    on-ink: "#FFFFFF"
    cyan: "#00B4EA"
    magenta: "#FF2D8A"
    yellow: "#FFD60A"
    screen-cyan: "#00B2EA"
    screen-magenta: "#FF2684"
    screen-yellow: "#FFDE14"
    dither-dark: "#261CBE"
    dither-light: "#FFD6E2"
    pad: "#FFFFFFEB"
    pad-shadow: "#0000002E"
    handle-shadow: "#00000033"
typography:
  figure: { fontFamily: SF Pro Expanded, fontSize: 50px, fontWeight: 700, lineHeight: 1.0 }
  detail-title: { fontFamily: SF Pro Expanded, fontSize: 34px, fontWeight: 700, lineHeight: 1.2 }
  page-title: { fontFamily: SF Pro Expanded, fontSize: 30px, fontWeight: 700, lineHeight: 1.2 }
  value: { fontFamily: SF Pro Expanded, fontSize: 24px, fontWeight: 700, lineHeight: 1.0 }
  bar-title: { fontFamily: SF Pro Expanded, fontSize: 19px, fontWeight: 700, lineHeight: 1.2 }
  section: { fontFamily: SF Pro, fontSize: 17px, fontWeight: 600, lineHeight: 1.2 }
  button: { fontFamily: SF Pro, fontSize: 17px, fontWeight: 600, lineHeight: 1.0 }
  body: { fontFamily: SF Pro, fontSize: 16px, fontWeight: 400, lineHeight: 1.2 }
  row-label: { fontFamily: SF Pro, fontSize: 16px, fontWeight: 500, lineHeight: 1.2 }
  card-label: { fontFamily: SF Pro, fontSize: 15px, fontWeight: 600, lineHeight: 1.2 }
  meta: { fontFamily: SF Pro, fontSize: 13px, fontWeight: 400, lineHeight: 1.2 }
  thumb-label: { fontFamily: SF Pro, fontSize: 12px, fontWeight: 500, lineHeight: 1.2 }
  tab-label: { fontFamily: SF Pro, fontSize: 11px, fontWeight: 600, lineHeight: 1.0 }
rounded:
  thumb: 14px
  thumb-ring: 17px
  gallery-image: 22px
  summary-image: 24px
  card: 28px
  hero-image: 30px
  pill: 9999px
spacing:
  screen-margin: 16px
  detail-margin: 20px
  control-margin: 24px
  gallery-gap: 14px
  card-padding: 18px
  thumb-gap: 9px
  hero-height: 400px
  detail-image-height: 408px
  round-button: 44px
  register-pad: 116px
  ink-disc: 40px
  ruler-height: 30px
  setting-row: 54px
  cta-height: 56px
  tab-item-width: 92px
  tab-item-height: 52px
---

# Design System: Offset Poppy (iOS)

All dimensions are iOS points (front matter writes `px`; 1px = 1pt). Reference device: iPhone 17 Pro, 402pt wide. Light mode is the only look. `SF Pro Expanded` means the system font with `.width(.expanded)`. Translucent tokens are written as `#RRGGBBAA`. `lineHeight` values are approximate; the source sets no custom line spacing.

## 1. Visual Theme & Atmosphere

Offset Poppy is a glitch style without the usual neon-on-black. It comes from the print shop: a sheet of cool proof paper, black type, and the three process inks sitting slightly out of register. The page is bright, orderly and generously rounded; the damage is confined to the image area.

That contrast is the whole idea. **Pictures are loud, chrome is silent.** Images are saturated, simple subjects (one flower, one arch, one fruit) put through real pixel processes, so torn rows, dots and sorted columns follow the content underneath. Interface elements never glitch: no split-colour text, no scanlines, no jitter on buttons.

Cyan, magenta and yellow appear in the interface only as **ink samples**: draggable discs, setting dots, chart fills and a single magenta cursor. Where they overlap they multiply, as ink does, so red, green, blue and near-black appear without being added to the palette.

**Key Characteristics:**
- Cool paper canvas `#EDEFF3`, white cards, near-black `#14141A` type
- SF Pro Expanded Bold for titles and key numbers; ordinary SF Pro for everything else
- Three process inks in small exact doses, always blended with multiply where they meet
- Images processed for real: channel shift, dot screens, sorting, melting, block displacement, ordered dither
- Solid ink capsule for selected tab, export button and primary action
- Large continuous corners on images (22–30pt) and cards (28pt); no borders
- Controls that look like print-shop tools: a registration pad, a tick ruler, a proof slider

## 2. Color Palette & Roles

### Paper and type
- **Canvas** `#EDEFF3`: every screen, plus inset tracks and dividers on white cards.
- **Card** `#FFFFFF`: charts and setting lists.
- **Ink** `#14141A`: titles, values, icons, primary fills, selection ring, travelled ticks, slider fills.
- **Secondary** `#636572`: descriptions, counts, axis words, unselected thumbnail labels.
- **Hairline** `#D5D8E0`: crosshair on the registration pad. **Tick off** `#B4B8C4`: ruler ticks past the value, zero dots in a chart.

### Process inks
- **Cyan** `#00B4EA`: first channel, negative direction in charts.
- **Magenta** `#FF2D8A`: second channel, positive direction, ruler cursor, favourite heart.
- **Yellow** `#FFD60A`: third channel.
- Multiplied on white they give magenta + yellow `#FF2605`, cyan + yellow `#009709`, cyan + magenta `#00207F`. Produce these by blending, never as flat tokens.

### Inside pictures only
- Dot-screen inks `#00B2EA`, `#FF2684`, `#FFDE14` on white. Two-ink dither pair `#261CBE` and `#FFD6E2`.

Contrast: Ink is 15.9:1 on Canvas and 18.4:1 on Card (same for white on Ink). Secondary is 5.0:1 on Canvas and 5.8:1 on Card. On white, Magenta reaches 3.5:1, Cyan 2.4:1 and Yellow 1.4:1; on Canvas, 3.0:1, 2.1:1 and 1.2:1. The inks are therefore never text, and anything they encode is repeated by position, direction or a label.

## 3. Typography & Hierarchy

| Role | Font | Size | Weight | Tracking | Use |
|---|---|---|---|---|---|
| Figure | SF Pro Expanded | 50pt | 700 | 0 | The one measured number on the review screen; may shrink to 70% |
| Detail title | SF Pro Expanded | 34pt | 700 | 0 | Item name under its proof image |
| Page title | SF Pro Expanded | 30pt | 700 | 0 | Gallery and review titles |
| Value | SF Pro Expanded | 24pt | 700 | 0 | Live slider value |
| Bar title | SF Pro Expanded | 19pt | 700 | 0 | Centred document name between round buttons |
| Section | SF Pro | 17pt | 600 | 0 | Card headings, slider name |
| Button | SF Pro | 17pt | 600 | 0 | Primary capsule, white |
| Body | SF Pro | 16pt | 400 | 0 | Description, Secondary |
| Row label | SF Pro | 16pt | 500 | 0 | Setting name; its value at 15pt 600 |
| Card label | SF Pro | 15pt | 600 | 0 | Name under a gallery image |
| Meta | SF Pro | 13pt | 400 | 0 | Usage count, chart side note |
| Thumb / axis | SF Pro | 12pt | 500 | 0 | Filter names (700 when selected), axis words |
| Tab label | SF Pro | 11pt | 600 | 0 | Tab bar |

Principles: width, not weight or colour, is what makes a headline. Expanded is always Bold and always short: one or two words, or a number. Changing figures use monospaced digits. No uppercase, no tracking, no split-colour or distorted lettering.

## 4. Component & Surface Craft

- **Image frame**: scaled to fill, clipped to a continuous radius by size: 30pt hero, 24pt summary, 22pt gallery, 14pt thumbnail. No stroke, no shadow.
- **Round buttons**: 44pt. Liquid Glass (`.glassEffect(.regular)`) for close, search and back; solid Ink with a white bold arrow for export. Over an image they grow to 46pt glass, 14pt in from the frame.
- **Registration pad**: a 116pt white 92% disc set 14pt inside the hero's lower-right corner, with a 1pt hairline crosshair and three 40pt ink discs in multiply. Dragging a disc (limit ±34pt from centre) offsets that channel. Shadow black 18%, radius 12, y 5.
- **Tick ruler**: 51 ticks over the full width, 2pt round-capped, 18pt every fifth and 11pt between. Ticks up to the value are Ink, the rest Tick-off. The cursor is a 5 × 30pt magenta capsule. Name left and expanded value right, 8pt above.
- **Filter strip**: five equal thumbnails, 76pt high, 9pt apart, all made from the same source picture. Selected = 2.5pt Ink ring at 17pt radius, 3pt away from the image, plus a bold label.
- **Gallery card**: image, then name left and count right on one line 7pt below with 4pt side inset. No container.
- **White card**: 28pt radius, 18pt padding, no border or shadow.
- **Setting row**: 54pt high: 22pt ink dot, 104pt label column, 6pt capsule bar (Ink on Canvas), right-aligned 48pt value column. 1pt Canvas dividers inset 36pt.
- **Primary capsule**: Ink, 56pt high, full width, white label.
- **Tab bar**: a floating glass capsule with 5pt padding and three 92 × 52pt items, 4pt apart (19pt semibold glyph over label). Selected = solid Ink capsule with white content.

## 5. Layout, Spacing & Rhythm

- 16pt side margin; the ruler steps in to 24pt and detail text to 20pt.
- Editor: 44pt button row, 400pt image 10pt below, ruler block 16pt after it, filter strip 16pt after that, tab bar at the foot.
- Gallery: two staggered columns with 14pt gaps in both directions. Alternate tall (222–230pt) and short (138–152pt) images so no two rows line up.
- Review: 132 × 143pt processed thumbnail beside the 50pt figure and a sentence that completes it, then white cards 14pt apart.
- Detail: 408pt comparison image inside the margins, below the status bar and never under it, then title, one line of copy, setting card (20pt gap), primary capsule (18pt gap).
- The picture gets the largest block on every screen except review. Leave the paper empty at the bottom instead of filling it.

## 6. Data, Media & Interactive States

- **Source pictures**: one bold, centred subject with smooth gradients and a two- or three-stop background. Strong silhouettes and saturated colour survive processing best; busy scenes turn to mush.
- **Processes**, each computed from pixels (offsets are relative to image width):
  - *Misprint*: shift red by about −3%, green by +0.6%, blue by +3.5%, with small vertical offsets. Split the height into random bands of 1–9%; about four in ten jump sideways by up to 12%. Mirror at the edges.
  - *Overprint*: three dot screens at 15°, 75° and 0°, cell size about 2–5% of width; dot radius = cell × √(0.46 × ink density); multiply on white.
  - *Long Sort*: in each column, sort runs of mid-tone pixels (luminance 60–235 of 255) from dark to light; run limit varies between 35% and 100% of the height in groups of three columns.
  - *Melt*: below a smooth uneven line at 34–76% of the height, stretch the pixels downward nine times.
  - *Bitrot*: a grid of blocks 5–7% of the width, grouped 3 × 2; a little under half stay, about a third sample a displaced part, the rest sample a second picture.
  - *Two Ink*: 4 × 4 ordered dither in chunky cells, one dark and one light colour.
- **Proof slider**: clean picture left, processed picture right, divided by a 3pt white line with a 44pt white handle (shadow black 20%, radius 8, y 3). Starts at 36%, travels between 6% and 94%.
- **Ink histogram**: three filled, smoothed curves, 142pt tall, in cyan, magenta and yellow with multiply. No outlines or gridlines; three words name the axis.
- **Signed bar strip**: 86 marks, 2.6pt wide, along a 74pt-high centre line. Zero = small Tick-off dot, positive = magenta upward, negative = cyan downward.
- **Honest data**: charts and percentages are read from the processed image itself, so they always match the picture shown beside them.
- **Selection**: solid Ink capsule or an Ink ring. The magenta heart is the only coloured icon.
- **Reusing the idea with another subject**: keep the three inks as names for three real variables (channels, instruments, team members) and let overlap show the mix. Process the app's own covers or photos with one or two of the recipes, keep one untouched original in reach for comparison, and leave everything else plain.

## 7. Do's & Don'ts

**Do**
- Keep distortion strictly inside image frames.
- Compute effects from the actual picture; vary the seed and strength per image.
- Blend overlapping inks with multiply on white or near-white.
- Use Expanded Bold for a few short words and one key number per view.
- Pair each ink colour with a label, position or direction.

**Don't**
- Don't apply chromatic split, scanlines or jitter to text, icons or controls.
- Don't switch to a black, neon or cyberpunk background.
- Don't use cyan, magenta or yellow for text, large fills or primary buttons.
- Don't fake effects with a generic noise overlay or a stock glitch texture.
- Don't add borders to images or shadows to cards.
- Don't run a dark image under the status bar.
