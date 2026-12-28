import React from 'react';
import { OFFSET_POPPY } from '../theme/offsetPoppy';

interface RadeKeyLogoProps {
  size?: number;
  className?: string;
}

export const RadeKeyLogo: React.FC<RadeKeyLogoProps> = ({ size = 76, className = '' }) => {
  const { ink, card, cyan, magenta, yellow } = OFFSET_POPPY.colors;

  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 96 96"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      aria-label="Biểu tượng ứng dụng RadeKey"
      className={className}
    >
      {/* Solid near-black ink squircle */}
      <rect x="4" y="4" width="88" height="88" rx="24" fill={ink} />

      {/* Crisp white proof keycap */}
      <rect x="16" y="16" width="64" height="64" rx="16" fill={card} />

      {/* Three tiny CMY process ink registration marks blended with multiply */}
      <g style={{ mixBlendMode: 'multiply' }}>
        <circle cx="38" cy="30" r="5" fill={cyan} />
        <circle cx="48" cy="30" r="5" fill={magenta} />
        <circle cx="58" cy="30" r="5" fill={yellow} />
      </g>

      {/* Bold near-black Êđê Ƀ glyph */}
      <text
        x="48"
        y="65"
        textAnchor="middle"
        fill={ink}
        fontFamily="'Archivo', 'Be Vietnam Pro', system-ui, sans-serif"
        fontSize="34"
        fontWeight="700"
      >
        Ƀ
      </text>
    </svg>
  );
};
