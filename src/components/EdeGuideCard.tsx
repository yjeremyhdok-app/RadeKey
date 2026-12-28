import React from 'react';
import { EDE_RULES_LIST } from '../data/rustSource';
import { OFFSET_POPPY } from '../theme/offsetPoppy';

/**
 * Offset Poppy reference card displaying the 12 exact Êđê typing rules.
 */
export const EdeGuideCard: React.FC = () => {
  const { canvas, card, ink, secondary, cyan, magenta, yellow } = OFFSET_POPPY.colors;

  return (
    <div
      className="p-[18px] flex flex-col gap-3.5"
      style={{ backgroundColor: card, borderRadius: OFFSET_POPPY.radii.card }}
    >
      <div className="flex items-baseline justify-between gap-2">
        <h3 className="text-[17px] font-semibold" style={{ color: ink }}>
          Hướng dẫn gõ tiếng Êđê
        </h3>
        <span className="text-[12px] tabular-nums" style={{ color: secondary }}>
          12 quy tắc
        </span>
      </div>

      <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
        {EDE_RULES_LIST.map((rule, idx) => {
          const dot = idx % 3 === 0 ? cyan : idx % 3 === 1 ? magenta : yellow;
          return (
            <div
              key={rule.rawInput}
              className="flex items-center justify-between gap-2 px-3 py-2.5 rounded-[16px]"
              style={{ backgroundColor: canvas }}
            >
              <div className="flex items-center gap-2 min-w-0">
                <span
                  aria-hidden="true"
                  className="w-2 h-2 rounded-full shrink-0"
                  style={{ backgroundColor: dot }}
                />
                <span
                  className="font-mono text-[12px] font-semibold truncate"
                  style={{ color: ink }}
                >
                  {rule.combo}
                </span>
              </div>
              <span className="text-[15px] font-semibold shrink-0" style={{ color: ink }}>
                {rule.lower}/{rule.upper}
              </span>
            </div>
          );
        })}
      </div>

      <p className="text-[12px] leading-relaxed" style={{ color: secondary }}>
        Bấm đúp hoặc thêm X/W ngay sau chữ cái để ghép dấu. Bấm lặp lại lần nữa để hoàn tác về ký tự gốc.
      </p>
    </div>
  );
};
