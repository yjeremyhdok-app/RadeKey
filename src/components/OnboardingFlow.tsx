import React, { useEffect, useState } from 'react';
import { ArrowRight, Check, ChevronLeft, ChevronRight } from 'lucide-react';
import { RadeKeyLogo } from './RadeKeyLogo';
import { OFFSET_POPPY } from '../theme/offsetPoppy';
import { AppLanguage } from '../types/keyboard';
import { getAppStrings } from '../i18n/appStrings';
import { SplashScreen } from './SplashScreen';

export type OnboardingStep = 'splash' | 'welcome' | 'enable-system' | 'set-default';

interface OnboardingFlowProps {
  initialStep?: OnboardingStep;
  appLanguage?: AppLanguage;
  systemEnabled: boolean;
  isDefaultKeyboard: boolean;
  onEnableSystem: (enabled: boolean) => void;
  onSetDefault: (isDefault: boolean) => void;
  onComplete: () => void;
}

export const OnboardingFlow: React.FC<OnboardingFlowProps> = ({
  initialStep = 'splash',
  appLanguage = 'vi',
  systemEnabled,
  isDefaultKeyboard,
  onEnableSystem,
  onSetDefault,
  onComplete,
}) => {
  const s = getAppStrings(appLanguage);
  const [step, setStep] = useState<OnboardingStep>(initialStep);

  useEffect(() => {
    setStep(initialStep);
  }, [initialStep]);

  useEffect(() => {
    if (step !== 'splash') return;
    const timer = window.setTimeout(() => {
      setStep('welcome');
    }, 1350);
    return () => window.clearTimeout(timer);
  }, [step]);

  const handleSetupStep1 = () => {
    onEnableSystem(true);
    window.setTimeout(() => {
      setStep('set-default');
    }, 250);
  };

  const handleSetupStep2 = () => {
    if (!systemEnabled) {
      onEnableSystem(true);
      window.setTimeout(() => {
        onSetDefault(true);
        onComplete();
      }, 220);
      return;
    }
    onSetDefault(true);
    onComplete();
  };

  const { canvas, card, ink, secondary, cyan, magenta, yellow } = OFFSET_POPPY.colors;

  if (step === 'splash') {
    return (
      <SplashScreen
        subtitle={s.splashSubtitle}
        onDismiss={() => setStep('welcome')}
      />
    );
  }

  if (step === 'welcome') {
    return (
      <div
        className="min-h-dvh w-full relative flex flex-col items-center justify-between overflow-y-auto overflow-x-hidden px-5 pt-10 pb-9 select-none"
        style={{
          background: 'linear-gradient(180deg, #F6F7FA 0%, #ECEFF4 54%, #E6E9F0 100%)',
          color: ink,
        }}
      >
        {/* Subtle precision dot-matrix texture radiating from center */}
        <div aria-hidden="true" className="splash-dot-grid pointer-events-none absolute inset-0" />

        {/* Diffused CMY ambient light blooms */}
        <div
          aria-hidden="true"
          className="pointer-events-none absolute w-[340px] h-[340px] rounded-full blur-[82px] opacity-[0.22]"
          style={{ backgroundColor: cyan, top: '8%', left: 'calc(50% - 220px)' }}
        />
        <div
          aria-hidden="true"
          className="pointer-events-none absolute w-[310px] h-[310px] rounded-full blur-[84px] opacity-[0.17]"
          style={{ backgroundColor: magenta, bottom: '16%', right: 'calc(50% - 215px)' }}
        />
        <div
          aria-hidden="true"
          className="pointer-events-none absolute w-[230px] h-[230px] rounded-full blur-[74px] opacity-[0.20]"
          style={{ backgroundColor: yellow, top: '22%', right: 'calc(50% - 175px)' }}
        />

        {/* Upper optical spacer */}
        <div className="h-4 shrink-0" aria-hidden="true" />

        {/* Centered architectural hero lockup */}
        <div className="relative z-10 flex flex-col items-center w-full max-w-[400px] my-auto">
          {/* Emblem stage: concentric hairline ring, floating registration micro-dots, tilted CMY plates, elevated squircle logo pedestal */}
          <div
            className="relative flex items-center justify-center w-[236px] h-[236px]"
            style={{ animation: 'splashRise 520ms cubic-bezier(0.16, 1, 0.3, 1) both' }}
          >
            {/* Outer hairline ring */}
            <div
              aria-hidden="true"
              className="absolute inset-0 rounded-full"
              style={{
                border: '1px solid rgba(20, 20, 26, 0.08)',
                background:
                  'radial-gradient(circle, rgba(255,255,255,0.68) 0%, rgba(255,255,255,0.14) 64%, transparent 100%)',
              }}
            />

            {/* Tiny CMY registration micro-dots on the ring perimeter */}
            <span
              aria-hidden="true"
              className="absolute top-[18px] left-[42px] w-[7px] h-[7px] rounded-full opacity-80"
              style={{ backgroundColor: cyan }}
            />
            <span
              aria-hidden="true"
              className="absolute top-[36px] right-[26px] w-[6px] h-[6px] rounded-full opacity-75"
              style={{ backgroundColor: yellow }}
            />
            <span
              aria-hidden="true"
              className="absolute bottom-[22px] right-[46px] w-[7px] h-[7px] rounded-full opacity-70"
              style={{ backgroundColor: magenta }}
            />

            {/* Offset Cyan registration plate */}
            <div
              aria-hidden="true"
              className="absolute w-[142px] h-[142px] rounded-[38px]"
              style={{
                backgroundColor: 'rgba(0, 180, 234, 0.21)',
                border: '1px solid rgba(0, 180, 234, 0.28)',
                animation: 'splashPlateLeft 680ms cubic-bezier(0.16, 1, 0.3, 1) 80ms both',
              }}
            />

            {/* Offset Magenta registration plate */}
            <div
              aria-hidden="true"
              className="absolute w-[142px] h-[142px] rounded-[38px]"
              style={{
                backgroundColor: 'rgba(255, 45, 138, 0.16)',
                border: '1px solid rgba(255, 45, 138, 0.22)',
                animation: 'splashPlateRight 680ms cubic-bezier(0.16, 1, 0.3, 1) 120ms both',
              }}
            />

            {/* Elevated white ceramic pedestal for the hyper-shadow Ƀ Č Ê logo */}
            <div
              className="relative p-2.5 rounded-[40px]"
              style={{
                backgroundColor: card,
                border: '1px solid rgba(255, 255, 255, 0.94)',
                boxShadow:
                  '0 30px 64px -22px rgba(20, 20, 26, 0.28), 0 10px 24px -8px rgba(20, 20, 26, 0.10), inset 0 1px 0 rgba(255, 255, 255, 1)',
              }}
            >
              <RadeKeyLogo size={126} className="rounded-[30px]" />
            </div>
          </div>

          {/* Minimalist welcome copy — zero extra labels or bullet rows */}
          <div
            className="mt-7 flex flex-col items-center text-center px-2"
            style={{ animation: 'splashRise 560ms cubic-bezier(0.16, 1, 0.3, 1) 110ms both' }}
          >
            <h1
              className="op-display text-[34px] leading-[1.12] tracking-[-0.035em]"
              style={{ color: ink, textWrap: 'balance' }}
            >
              {s.welcomeTitle}
            </h1>

            {/* Precision CMY hairline registration rule */}
            <div
              aria-hidden="true"
              className="mt-4 mb-3.5 h-[3px] w-11 rounded-full overflow-hidden flex"
              style={{ backgroundColor: 'rgba(20, 20, 26, 0.08)' }}
            >
              <span className="flex-1" style={{ backgroundColor: cyan }} />
              <span className="flex-1" style={{ backgroundColor: magenta }} />
              <span className="flex-1" style={{ backgroundColor: yellow }} />
            </div>

            <p
              className="text-[16px] leading-[1.55] font-medium max-w-[300px]"
              style={{ color: secondary, textWrap: 'balance' }}
            >
              {s.welcomeSubtitle}
            </p>
          </div>
        </div>

        {/* Grounded bottom thumb-zone capsule CTA */}
        <div
          className="relative z-10 w-full max-w-[400px] pt-6"
          style={{ animation: 'splashRise 580ms cubic-bezier(0.16, 1, 0.3, 1) 170ms both' }}
        >
          <button
            type="button"
            onClick={() => setStep(systemEnabled ? 'set-default' : 'enable-system')}
            className="w-full h-[58px] rounded-full text-[17px] font-semibold tracking-[-0.01em] flex items-center justify-center gap-2.5 transition-transform active:scale-[0.985]"
            style={{
              backgroundColor: ink,
              color: OFFSET_POPPY.colors.onInk,
              boxShadow: '0 18px 36px -14px rgba(20, 20, 26, 0.42), 0 4px 12px -4px rgba(20, 20, 26, 0.14)',
            }}
          >
            {s.startSetup}
            <ArrowRight className="w-[18px] h-[18px]" strokeWidth={2.4} />
          </button>
        </div>
      </div>
    );
  }

  const elevatedCardStyle: React.CSSProperties = {
    backgroundColor: card,
    borderRadius: OFFSET_POPPY.radii.card,
    border: '1px solid rgba(255, 255, 255, 0.94)',
    boxShadow:
      '0 22px 46px -22px rgba(20, 20, 26, 0.22), 0 8px 20px -8px rgba(20, 20, 26, 0.08), inset 0 1px 0 rgba(255, 255, 255, 1)',
  };

  const elevatedCtaStyle: React.CSSProperties = {
    backgroundColor: ink,
    color: OFFSET_POPPY.colors.onInk,
    boxShadow:
      '0 18px 36px -14px rgba(20, 20, 26, 0.42), 0 4px 12px -4px rgba(20, 20, 26, 0.14)',
  };

  const cmyRule = (
    <div
      aria-hidden="true"
      className="mt-3 mb-2.5 h-[3px] w-10 rounded-full overflow-hidden flex"
      style={{ backgroundColor: 'rgba(20, 20, 26, 0.08)' }}
    >
      <span className="flex-1" style={{ backgroundColor: cyan }} />
      <span className="flex-1" style={{ backgroundColor: magenta }} />
      <span className="flex-1" style={{ backgroundColor: yellow }} />
    </div>
  );

  return (
    <div
      className="min-h-dvh w-full relative flex flex-col items-center justify-start overflow-y-auto overflow-x-hidden px-4 pt-6 pb-8 select-none"
      style={{
        background: 'linear-gradient(180deg, #F6F7FA 0%, #ECEFF4 54%, #E6E9F0 100%)',
        color: ink,
      }}
    >
      {/* Subtle precision dot-matrix texture matching Welcome screen */}
      <div aria-hidden="true" className="splash-dot-grid pointer-events-none absolute inset-0" />

      {/* Diffused CMY ambient light blooms matching Welcome screen */}
      <div
        aria-hidden="true"
        className="pointer-events-none absolute w-[340px] h-[340px] rounded-full blur-[82px] opacity-[0.21]"
        style={{ backgroundColor: cyan, top: '4%', left: 'calc(50% - 220px)' }}
      />
      <div
        aria-hidden="true"
        className="pointer-events-none absolute w-[310px] h-[310px] rounded-full blur-[84px] opacity-[0.16]"
        style={{ backgroundColor: magenta, bottom: '12%', right: 'calc(50% - 215px)' }}
      />
      <div
        aria-hidden="true"
        className="pointer-events-none absolute w-[230px] h-[230px] rounded-full blur-[74px] opacity-[0.19]"
        style={{ backgroundColor: yellow, top: '18%', right: 'calc(50% - 175px)' }}
      />

      <div
        key={step}
        className="relative z-10 w-full max-w-[420px] flex flex-col gap-5"
        style={{ animation: 'splashRise 460ms cubic-bezier(0.16, 1, 0.3, 1) both' }}
      >
        {/* Step 1: Enable RadeKey as base app */}
        {step === 'enable-system' && (
          <>
            <div className="flex items-center justify-between px-0.5">
              <button
                type="button"
                onClick={() => setStep('welcome')}
                aria-label={s.back}
                className="w-[44px] h-[44px] rounded-full flex items-center justify-center transition-transform active:scale-95"
                style={{
                  backgroundColor: 'rgba(255, 255, 255, 0.82)',
                  border: '1px solid rgba(255, 255, 255, 0.96)',
                  boxShadow: '0 8px 20px -10px rgba(20, 20, 26, 0.22)',
                  backdropFilter: 'blur(12px)',
                }}
              >
                <ChevronLeft className="w-5 h-5" />
              </button>
              <span className="op-display text-[19px] tracking-[-0.02em]">{s.step1Title}</span>
              <span className="text-[13px] font-semibold tabular-nums" style={{ color: secondary }}>
                1 / 2
              </span>
            </div>

            <div className="px-1 pt-2">
              <h2
                className="op-display text-[28px] leading-[1.16] tracking-[-0.03em]"
                style={{ textWrap: 'balance' }}
              >
                {s.step1Header}
              </h2>
              {cmyRule}
              <p className="text-[15.5px] leading-[1.55] font-medium" style={{ color: secondary }}>
                {s.step1Subtitle}
              </p>
            </div>

            <button
              type="button"
              onClick={handleSetupStep1}
              className="w-full flex items-center justify-between gap-3.5 p-[20px] text-left transition-transform active:scale-[0.985]"
              style={elevatedCardStyle}
            >
              <div className="flex items-center gap-3.5 min-w-0">
                <div className="relative flex items-center justify-center w-[42px] h-[42px] shrink-0">
                  <span
                    aria-hidden="true"
                    className="absolute inset-0 rounded-[14px]"
                    style={{
                      backgroundColor: systemEnabled ? 'rgba(0, 180, 234, 0.16)' : canvas,
                      border: `1px solid ${systemEnabled ? 'rgba(0, 180, 234, 0.30)' : 'rgba(20, 20, 26, 0.06)'}`,
                    }}
                  />
                  <span
                    className="relative w-[14px] h-[14px] rounded-full transition-colors"
                    style={{ backgroundColor: systemEnabled ? cyan : OFFSET_POPPY.colors.hairline }}
                  />
                </div>
                <div className="min-w-0">
                  <div className="text-[16.5px] font-bold tracking-[-0.015em] truncate">RadeKey</div>
                  <div className="text-[13px] truncate" style={{ color: secondary }}>
                    {systemEnabled ? s.step1Enabled : s.step1Disabled}
                  </div>
                </div>
              </div>
              {systemEnabled ? (
                <Check className="w-5 h-5 shrink-0" style={{ color: ink }} />
              ) : (
                <ChevronRight className="w-5 h-5 shrink-0" style={{ color: secondary }} />
              )}
            </button>

            <button
              type="button"
              onClick={() => (systemEnabled ? setStep('set-default') : handleSetupStep1())}
              className="w-full h-[58px] rounded-full text-[17px] font-semibold tracking-[-0.01em] flex items-center justify-center gap-2.5 transition-transform active:scale-[0.985]"
              style={elevatedCtaStyle}
            >
              {systemEnabled ? s.step1Continue : s.step1Cta}
              <ArrowRight className="w-[18px] h-[18px]" strokeWidth={2.4} />
            </button>

            <button
              type="button"
              onClick={onComplete}
              className="h-9 text-[13.5px] font-medium hover:opacity-75 transition-opacity"
              style={{ color: secondary }}
            >
              {s.step1Skip}
            </button>
          </>
        )}

        {/* Step 2: Set RadeKey as system keyboard (no separate success screen — enters app directly) */}
        {step === 'set-default' && (
          <>
            <div className="flex items-center justify-between px-0.5">
              <button
                type="button"
                onClick={() => setStep('enable-system')}
                aria-label={s.back}
                className="w-[44px] h-[44px] rounded-full flex items-center justify-center transition-transform active:scale-95"
                style={{
                  backgroundColor: 'rgba(255, 255, 255, 0.82)',
                  border: '1px solid rgba(255, 255, 255, 0.96)',
                  boxShadow: '0 8px 20px -10px rgba(20, 20, 26, 0.22)',
                  backdropFilter: 'blur(12px)',
                }}
              >
                <ChevronLeft className="w-5 h-5" />
              </button>
              <span className="op-display text-[19px] tracking-[-0.02em]">{s.step2Title}</span>
              <span className="text-[13px] font-semibold tabular-nums" style={{ color: secondary }}>
                2 / 2
              </span>
            </div>

            <div className="px-1 pt-2">
              <h2
                className="op-display text-[28px] leading-[1.16] tracking-[-0.03em]"
                style={{ textWrap: 'balance' }}
              >
                {s.step2Header}
              </h2>
              {cmyRule}
              <p className="text-[15.5px] leading-[1.55] font-medium" style={{ color: secondary }}>
                {s.step2Subtitle}
              </p>
            </div>

            <div
              className="w-full flex items-center gap-3.5 p-[20px]"
              style={elevatedCardStyle}
            >
              <div
                className="p-1 rounded-[14px] shrink-0"
                style={{
                  backgroundColor: card,
                  border: '1px solid rgba(20, 20, 26, 0.06)',
                  boxShadow: '0 8px 18px -10px rgba(20, 20, 26, 0.24)',
                }}
              >
                <RadeKeyLogo size={38} className="rounded-[10px]" />
              </div>
              <div className="min-w-0">
                <div className="text-[16.5px] font-bold tracking-[-0.015em] truncate">RadeKey</div>
                <div className="text-[13px] leading-snug" style={{ color: secondary }}>
                  {isDefaultKeyboard ? s.setupBaseOn : s.step2NotDefault}
                </div>
              </div>
            </div>

            <button
              type="button"
              onClick={handleSetupStep2}
              className="w-full h-[58px] rounded-full text-[17px] font-semibold tracking-[-0.01em] flex items-center justify-center gap-2.5 transition-transform active:scale-[0.985]"
              style={elevatedCtaStyle}
            >
              {s.step2Cta}
              <ArrowRight className="w-[18px] h-[18px]" strokeWidth={2.4} />
            </button>

            <button
              type="button"
              onClick={onComplete}
              className="h-9 text-[13.5px] font-medium hover:opacity-75 transition-opacity"
              style={{ color: secondary }}
            >
              {s.step2Skip}
            </button>
          </>
        )}
      </div>
    </div>
  );
};
