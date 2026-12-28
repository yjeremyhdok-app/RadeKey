import React from 'react';
import { RadeKeyLogo } from './RadeKeyLogo';
import { OFFSET_POPPY } from '../theme/offsetPoppy';

interface SplashScreenProps {
  subtitle: string;
  onDismiss: () => void;
}

/**
 * Architectural Offset Poppy splash screen.
 * Intentionally displays ONLY "RadeKey" + subtitle (zero extra text).
 */
export const SplashScreen: React.FC<SplashScreenProps> = ({ subtitle, onDismiss }) => {
  const { ink, secondary, cyan, magenta, yellow, card } = OFFSET_POPPY.colors;

  return (
    <div
      onClick={onDismiss}
      role="button"
      tabIndex={0}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') onDismiss();
      }}
      className="min-h-screen w-full relative flex flex-col items-center justify-center select-none cursor-pointer overflow-hidden px-6"
      style={{
        background: 'linear-gradient(180deg, #F6F7FA 0%, #ECEFF4 52%, #E6E9F0 100%)',
        color: ink,
      }}
    >
      {/* Subtle precision dot-matrix texture radiating from center */}
      <div aria-hidden="true" className="splash-dot-grid pointer-events-none absolute inset-0" />

      {/* Diffused CMY ambient light blooms (printmaker registration aura) */}
      <div
        aria-hidden="true"
        className="pointer-events-none absolute w-[320px] h-[320px] rounded-full blur-[78px] opacity-[0.22]"
        style={{ backgroundColor: cyan, top: '14%', left: 'calc(50% - 210px)' }}
      />
      <div
        aria-hidden="true"
        className="pointer-events-none absolute w-[300px] h-[300px] rounded-full blur-[80px] opacity-[0.17]"
        style={{ backgroundColor: magenta, bottom: '18%', right: 'calc(50% - 210px)' }}
      />
      <div
        aria-hidden="true"
        className="pointer-events-none absolute w-[220px] h-[220px] rounded-full blur-[72px] opacity-[0.20]"
        style={{ backgroundColor: yellow, top: '26%', right: 'calc(50% - 170px)' }}
      />

      {/* Central focal lockup */}
      <div className="relative z-10 flex flex-col items-center">
        {/* Emblem pedestal with concentric hairline ring & offset CMY registration plates */}
        <div
          className="relative flex items-center justify-center w-[212px] h-[212px]"
          style={{ animation: 'splashRise 520ms cubic-bezier(0.16, 1, 0.3, 1) both' }}
        >
          {/* Outer hairline ring */}
          <div
            aria-hidden="true"
            className="absolute inset-0 rounded-full"
            style={{
              border: '1px solid rgba(20, 20, 26, 0.08)',
              background:
                'radial-gradient(circle, rgba(255,255,255,0.62) 0%, rgba(255,255,255,0.12) 64%, transparent 100%)',
            }}
          />

          {/* Offset Cyan back plate */}
          <div
            aria-hidden="true"
            className="absolute w-[132px] h-[132px] rounded-[36px]"
            style={{
              backgroundColor: 'rgba(0, 180, 234, 0.22)',
              border: '1px solid rgba(0, 180, 234, 0.28)',
              animation: 'splashPlateLeft 680ms cubic-bezier(0.16, 1, 0.3, 1) 80ms both',
            }}
          />

          {/* Offset Magenta back plate */}
          <div
            aria-hidden="true"
            className="absolute w-[132px] h-[132px] rounded-[36px]"
            style={{
              backgroundColor: 'rgba(255, 45, 138, 0.16)',
              border: '1px solid rgba(255, 45, 138, 0.22)',
              animation: 'splashPlateRight 680ms cubic-bezier(0.16, 1, 0.3, 1) 120ms both',
            }}
          />

          {/* Primary elevated squircle card */}
          <div
            className="relative p-2.5 rounded-[38px]"
            style={{
              backgroundColor: card,
              border: '1px solid rgba(255, 255, 255, 0.92)',
              boxShadow:
                '0 28px 60px -20px rgba(20, 20, 26, 0.26), 0 8px 22px -6px rgba(20, 20, 26, 0.09), inset 0 1px 0 rgba(255, 255, 255, 1)',
            }}
          >
            <RadeKeyLogo size={118} className="rounded-[28px]" />
          </div>
        </div>

        {/* Wordmark lockup (strictly ONLY RadeKey + subtitle) */}
        <div
          className="mt-5 flex flex-col items-center text-center"
          style={{ animation: 'splashRise 560ms cubic-bezier(0.16, 1, 0.3, 1) 110ms both' }}
        >
          <h1
            className="op-display text-[38px] leading-none tracking-[-0.04em]"
            style={{ color: ink }}
          >
            RadeKey
          </h1>

          {/* Precision CMY registration hairline rule */}
          <div
            aria-hidden="true"
            className="mt-3.5 mb-3 h-[3px] w-11 rounded-full overflow-hidden flex"
            style={{ backgroundColor: 'rgba(20, 20, 26, 0.08)' }}
          >
            <span className="flex-1" style={{ backgroundColor: cyan }} />
            <span className="flex-1" style={{ backgroundColor: magenta }} />
            <span className="flex-1" style={{ backgroundColor: yellow }} />
          </div>

          <p
            className="text-[14.5px] font-medium tracking-[0.025em]"
            style={{ color: secondary }}
          >
            {subtitle}
          </p>
        </div>
      </div>

      {/* Serene bottom gliding loader bar */}
      <div
        aria-hidden="true"
        className="absolute bottom-14 left-1/2 -translate-x-1/2 w-[92px] h-[3.5px] rounded-full overflow-hidden"
        style={{ backgroundColor: 'rgba(20, 20, 26, 0.09)' }}
      >
        <div
          className="h-full w-[46%] rounded-full"
          style={{
            background: `linear-gradient(90deg, ${ink} 0%, ${cyan} 48%, ${magenta} 100%)`,
            animation: 'splashSweep 1250ms cubic-bezier(0.45, 0, 0.55, 1) infinite',
          }}
        />
      </div>
    </div>
  );
};
