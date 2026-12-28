import React from 'react';
import { OFFSET_POPPY } from '../theme/offsetPoppy';

/**
 * Shared Offset Poppy atmospheric backdrop matching the Splash & Onboarding screens:
 * soft light gradient, radial dot-matrix texture, and diffused CMY ambient light blooms.
 */
export const AtmosphericBackdrop: React.FC<{ fixed?: boolean }> = ({ fixed = false }) => {
  const { cyan, magenta, yellow } = OFFSET_POPPY.colors;

  return (
    <div
      aria-hidden="true"
      className={`pointer-events-none inset-0 overflow-hidden z-0 ${fixed ? 'fixed' : 'absolute'}`}
      style={{
        background: 'linear-gradient(180deg, #F6F7FA 0%, #ECEFF4 54%, #E6E9F0 100%)',
      }}
    >
      {/* Subtle precision dot-matrix texture */}
      <div className="splash-dot-grid absolute inset-0" />

      {/* Diffused CMY ambient light blooms */}
      <div
        className="absolute w-[340px] h-[340px] rounded-full blur-[82px] opacity-[0.21]"
        style={{ backgroundColor: cyan, top: '4%', left: 'calc(50% - 220px)' }}
      />
      <div
        className="absolute w-[310px] h-[310px] rounded-full blur-[84px] opacity-[0.16]"
        style={{ backgroundColor: magenta, bottom: '12%', right: 'calc(50% - 215px)' }}
      />
      <div
        className="absolute w-[230px] h-[230px] rounded-full blur-[74px] opacity-[0.19]"
        style={{ backgroundColor: yellow, top: '18%', right: 'calc(50% - 175px)' }}
      />
    </div>
  );
};
