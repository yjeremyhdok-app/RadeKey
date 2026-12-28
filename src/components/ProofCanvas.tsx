import React, { useEffect, useRef, useState } from 'react';
import { OFFSET_POPPY } from '../theme/offsetPoppy';

interface OffsetPoint {
  x: number;
  y: number;
}

interface ProofCanvasProps {
  glyph?: string;
  height?: number;
  interactive?: boolean;
  labelLeft?: string;
  labelRight?: string;
}

/**
 * Genuine pixel-level Offset Poppy proof sheet artwork:
 * renders the RadeKey glyph on an offscreen canvas with CMY halftone dot screen
 * and live misregistration offsets controlled by the 116px registration pad.
 */
export const ProofCanvas: React.FC<ProofCanvasProps> = ({
  glyph = 'Ƀ',
  height = 240,
  interactive = true,
  labelLeft = 'Chữ cái Êđê',
  labelRight = 'Kéo 3 chấm mực',
}) => {
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const containerRef = useRef<HTMLDivElement>(null);

  const [cyan, setCyan] = useState<OffsetPoint>({ x: -12, y: -4 });
  const [magenta, setMagenta] = useState<OffsetPoint>({ x: 10, y: 6 });
  const [yellow, setYellow] = useState<OffsetPoint>({ x: -2, y: 12 });
  const [dragging, setDragging] = useState<'c' | 'm' | 'y' | null>(null);
  const dragStartRef = useRef<{ px: number; py: number; origin: OffsetPoint } | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    const container = containerRef.current;
    if (!canvas || !container) return;

    const width = Math.max(260, container.clientWidth);
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    canvas.width = Math.round(width * dpr);
    canvas.height = Math.round(height * dpr);
    canvas.style.width = `${width}px`;
    canvas.style.height = `${height}px`;

    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    ctx.scale(dpr, dpr);

    // Proof paper white fill
    ctx.fillStyle = OFFSET_POPPY.colors.card;
    ctx.fillRect(0, 0, width, height);

    // Subtle halftone background dot screen in very light tick-off
    ctx.fillStyle = 'rgba(180, 184, 196, 0.25)';
    const step = 12;
    for (let y = 6; y < height; y += step) {
      for (let x = 6; x < width; x += step) {
        const dist = Math.hypot(x - width * 0.42, y - height * 0.5);
        const radius = Math.max(0.4, 2.2 - dist / (width * 0.45));
        ctx.beginPath();
        ctx.arc(x, y, radius, 0, Math.PI * 2);
        ctx.fill();
      }
    }

    // Subtle horizontal scanline bands evoking misprint proof sheets
    const cx = interactive ? width * 0.36 : width * 0.5;
    const cy = height * 0.56;
    const fontSize = Math.min(width * 0.42, height * 0.68);

    const drawChannel = (color: string, ox: number, oy: number, angleOffset: number) => {
      ctx.save();
      ctx.globalCompositeOperation = 'multiply';
      ctx.fillStyle = color;
      ctx.font = `700 ${fontSize}px "Archivo", "Be Vietnam Pro", system-ui, sans-serif`;
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.translate(cx + ox, cy + oy);
      ctx.rotate(angleOffset);
      ctx.fillText(glyph, 0, 0);
      ctx.restore();
    };

    // Draw Cyan, Magenta, Yellow channels with multiply blending
    drawChannel(OFFSET_POPPY.colors.screenCyan, cyan.x * 0.9, cyan.y * 0.9, -0.02);
    drawChannel(OFFSET_POPPY.colors.screenMagenta, magenta.x * 0.9, magenta.y * 0.9, 0.015);
    drawChannel(OFFSET_POPPY.colors.screenYellow, yellow.x * 0.9, yellow.y * 0.9, -0.01);

    // Registration crop marks in corners (pure print-shop craft)
    ctx.strokeStyle = OFFSET_POPPY.colors.hairline;
    ctx.lineWidth = 1;
    const m = 14;
    const len = 8;
    const corners: [number, number, number, number][] = [
      [m, m, 1, 1],
      [width - m, m, -1, 1],
      [m, height - m, 1, -1],
      [width - m, height - m, -1, -1],
    ];
    for (const [x, y, sx, sy] of corners) {
      ctx.beginPath();
      ctx.moveTo(x, y + sy * len);
      ctx.lineTo(x, y);
      ctx.lineTo(x + sx * len, y);
      ctx.stroke();
    }

    // Crisp metadata captions inside corners
    ctx.fillStyle = OFFSET_POPPY.colors.secondary;
    ctx.font = '500 11px "JetBrains Mono", monospace';
    ctx.textAlign = 'left';
    ctx.textBaseline = 'top';
    ctx.fillText(`C ${Math.round(cyan.x)},${Math.round(cyan.y)}`, 18, 16);
    ctx.fillText(`M ${Math.round(magenta.x)},${Math.round(magenta.y)}`, 18, 30);
    ctx.fillText(`Y ${Math.round(yellow.x)},${Math.round(yellow.y)}`, 18, 44);
  }, [cyan, glyph, height, interactive, magenta, yellow]);

  const handlePadDown = (
    e: React.PointerEvent<HTMLButtonElement>,
    channel: 'c' | 'm' | 'y'
  ) => {
    e.preventDefault();
    e.stopPropagation();
    e.currentTarget.setPointerCapture?.(e.pointerId);
    const origin = channel === 'c' ? cyan : channel === 'm' ? magenta : yellow;
    dragStartRef.current = { px: e.clientX, py: e.clientY, origin };
    setDragging(channel);
  };

  const handlePadMove = (e: React.PointerEvent<HTMLButtonElement>) => {
    if (!dragging || !dragStartRef.current) return;
    const { px, py, origin } = dragStartRef.current;
    const limit = 32;
    const nx = Math.max(-limit, Math.min(limit, origin.x + (e.clientX - px)));
    const ny = Math.max(-limit, Math.min(limit, origin.y + (e.clientY - py)));
    if (dragging === 'c') setCyan({ x: nx, y: ny });
    if (dragging === 'm') setMagenta({ x: nx, y: ny });
    if (dragging === 'y') setYellow({ x: nx, y: ny });
  };

  const handlePadUp = (e: React.PointerEvent<HTMLButtonElement>) => {
    if (e.currentTarget.hasPointerCapture?.(e.pointerId)) {
      e.currentTarget.releasePointerCapture(e.pointerId);
    }
    setDragging(null);
    dragStartRef.current = null;
  };

  const resetOffsets = () => {
    setCyan({ x: -12, y: -4 });
    setMagenta({ x: 10, y: 6 });
    setYellow({ x: -2, y: 12 });
  };

  return (
    <div className="flex flex-col gap-2">
      <div
        ref={containerRef}
        className="relative w-full overflow-hidden"
        style={{
          height,
          borderRadius: OFFSET_POPPY.radii.heroImage,
          backgroundColor: OFFSET_POPPY.colors.card,
        }}
      >
        <canvas ref={canvasRef} className="block w-full h-full" />

        {/* Signature 116px Registration Pad */}
        {interactive && (
          <div
            className="op-pad absolute bottom-3.5 right-3.5 rounded-full flex items-center justify-center touch-none select-none"
            style={{
              width: OFFSET_POPPY.spacing.registerPad,
              height: OFFSET_POPPY.spacing.registerPad,
            }}
            onDoubleClick={resetOffsets}
            title="Kéo 3 chấm mực C/M/Y để căn chỉnh bản in · Nhấn đúp để đặt lại"
          >
            {/* 1px hairline crosshair */}
            <span
              aria-hidden="true"
              className="absolute inset-x-3 h-[1px]"
              style={{ backgroundColor: OFFSET_POPPY.colors.hairline }}
            />
            <span
              aria-hidden="true"
              className="absolute inset-y-3 w-[1px]"
              style={{ backgroundColor: OFFSET_POPPY.colors.hairline }}
            />

            {/* Three 40px process ink discs blended with multiply */}
            {(
              [
                { id: 'c' as const, pt: cyan, color: OFFSET_POPPY.colors.cyan, label: 'Cyan' },
                { id: 'm' as const, pt: magenta, color: OFFSET_POPPY.colors.magenta, label: 'Magenta' },
                { id: 'y' as const, pt: yellow, color: OFFSET_POPPY.colors.yellow, label: 'Yellow' },
              ]
            ).map((disc) => (
              <button
                key={disc.id}
                type="button"
                aria-label={`Kéo kênh mực ${disc.label}`}
                onPointerDown={(e) => handlePadDown(e, disc.id)}
                onPointerMove={handlePadMove}
                onPointerUp={handlePadUp}
                onPointerCancel={handlePadUp}
                className="absolute rounded-full cursor-grab active:cursor-grabbing focus-visible:outline-2 focus-visible:outline-[#14141A]"
                style={{
                  width: OFFSET_POPPY.spacing.inkDisc,
                  height: OFFSET_POPPY.spacing.inkDisc,
                  backgroundColor: disc.color,
                  mixBlendMode: 'multiply',
                  transform: `translate(${disc.pt.x}px, ${disc.pt.y}px)`,
                }}
              />
            ))}
          </div>
        )}
      </div>

      {/* Unboxed quiet caption row */}
      <div className="flex items-center justify-between px-1.5 text-[12px] text-[#636572]">
        <span className="font-medium">{labelLeft}</span>
        {interactive ? (
          <button
            type="button"
            onClick={resetOffsets}
            className="hover:text-[#14141A] transition-colors"
          >
            {labelRight} · Đặt lại
          </button>
        ) : (
          <span>{labelRight}</span>
        )}
      </div>
    </div>
  );
};
