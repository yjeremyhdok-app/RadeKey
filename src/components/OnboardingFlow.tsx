import React, { useEffect, useState } from 'react';
import { ArrowRight, Check, ChevronLeft, ChevronRight } from 'lucide-react';
import { RadeKeyLogo } from './RadeKeyLogo';
import { OFFSET_POPPY } from '../theme/offsetPoppy';
import { AppLanguage } from '../types/keyboard';
import { getAppStrings } from '../i18n/appStrings';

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
      <div
        onClick={() => setStep('welcome')}
        role="button"
        tabIndex={0}
        onKeyDown={(e) => {
          if (e.key === 'Enter' || e.key === ' ') setStep('welcome');
        }}
        className="min-h-screen w-full flex flex-col items-center justify-center select-none cursor-pointer px-6 relative overflow-hidden"
        style={{ backgroundColor: canvas, color: ink }}
      >
        {/* Subtle radial surface vignette for premium minimalist depth (zero extra text) */}
        <div
          aria-hidden="true"
          className="pointer-events-none absolute inset-0"
          style={{
            background:
              'radial-gradient(circle at 50% 44%, rgba(255,255,255,0.72) 0%, rgba(237,239,243,0) 62%)',
          }}
        />
        <div className="relative flex flex-col items-center gap-6 animate-[fadeIn_380ms_ease-out]">
          <div
            className="p-2.5 rounded-[34px]"
            style={{
              backgroundColor: card,
              boxShadow: '0 22px 48px -18px rgba(20, 20, 26, 0.22), 0 4px 14px -4px rgba(20, 20, 26, 0.08)',
            }}
          >
            <RadeKeyLogo size={108} className="rounded-[26px]" />
          </div>

          <div className="text-center space-y-1.5">
            <h1 className="op-display text-[34px] leading-none tracking-[-0.03em]">RadeKey</h1>
            <p className="text-[14px] font-medium tracking-[0.01em]" style={{ color: secondary }}>
              {s.splashSubtitle}
            </p>
          </div>

          <div className="flex items-center -space-x-1.5 pt-1" style={{ mixBlendMode: 'multiply' }}>
            <span className="w-2.5 h-2.5 rounded-full animate-pulse" style={{ backgroundColor: cyan }} />
            <span
              className="w-2.5 h-2.5 rounded-full animate-pulse"
              style={{ backgroundColor: magenta, animationDelay: '180ms' }}
            />
            <span
              className="w-2.5 h-2.5 rounded-full animate-pulse"
              style={{ backgroundColor: yellow, animationDelay: '360ms' }}
            />
          </div>
        </div>
      </div>
    );
  }

  return (
    <div
      className="min-h-screen w-full flex flex-col items-center justify-start px-4 pt-6 pb-8"
      style={{ backgroundColor: canvas, color: ink }}
    >
      <div className="w-full max-w-[420px] flex flex-col gap-4">
        {/* Welcome Step */}
        {step === 'welcome' && (
          <>
            <div
              className="w-full p-7 flex flex-col items-center text-center gap-5"
              style={{
                backgroundColor: card,
                borderRadius: OFFSET_POPPY.radii.card,
              }}
            >
              <div
                className="p-2 rounded-[30px]"
                style={{
                  backgroundColor: canvas,
                }}
              >
                <RadeKeyLogo size={104} className="rounded-[24px]" />
              </div>

              <div className="space-y-2">
                <h1 className="op-display text-[30px] leading-[1.15]" style={{ textWrap: 'balance' }}>
                  {s.welcomeTitle}
                </h1>
                <p className="text-[15.5px] leading-relaxed" style={{ color: secondary }}>
                  {s.welcomeSubtitle}
                </p>
              </div>
            </div>

            <button
              type="button"
              onClick={() => setStep(systemEnabled ? 'set-default' : 'enable-system')}
              className="w-full h-[56px] rounded-full text-[17px] font-semibold flex items-center justify-center gap-2 transition-transform active:scale-[0.985]"
              style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
            >
              {s.startSetup}
              <ArrowRight className="w-4 h-4" strokeWidth={2.4} />
            </button>
          </>
        )}

        {/* Step 1: Enable RadeKey as base app */}
        {step === 'enable-system' && (
          <>
            <div className="flex items-center justify-between px-1">
              <button
                type="button"
                onClick={() => setStep('welcome')}
                aria-label={s.back}
                className="op-glass w-[44px] h-[44px] rounded-full flex items-center justify-center transition-transform active:scale-95"
              >
                <ChevronLeft className="w-5 h-5" />
              </button>
              <span className="op-display text-[19px]">{s.step1Title}</span>
              <span className="text-[13px] font-medium tabular-nums" style={{ color: secondary }}>
                1 / 2
              </span>
            </div>

            <div className="px-1 pt-1">
              <h2 className="op-display text-[26px] leading-[1.2]" style={{ textWrap: 'balance' }}>
                {s.step1Header}
              </h2>
              <p className="text-[15px] mt-1.5 leading-relaxed" style={{ color: secondary }}>
                {s.step1Subtitle}
              </p>
            </div>

            <button
              type="button"
              onClick={handleSetupStep1}
              className="w-full flex items-center justify-between gap-3 p-[18px] text-left transition-transform active:scale-[0.99]"
              style={{
                backgroundColor: card,
                borderRadius: OFFSET_POPPY.radii.card,
              }}
            >
              <div className="flex items-center gap-3 min-w-0">
                <span
                  className="w-[22px] h-[22px] rounded-full shrink-0"
                  style={{ backgroundColor: systemEnabled ? cyan : OFFSET_POPPY.colors.hairline }}
                />
                <div className="min-w-0">
                  <div className="text-[16px] font-semibold truncate">RadeKey</div>
                  <div className="text-[12.5px] truncate" style={{ color: secondary }}>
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
              className="w-full h-[56px] rounded-full text-[17px] font-semibold flex items-center justify-center gap-2 transition-transform active:scale-[0.985]"
              style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
            >
              {systemEnabled ? s.step1Continue : s.step1Cta}
              <ArrowRight className="w-4 h-4" strokeWidth={2.4} />
            </button>

            <button
              type="button"
              onClick={onComplete}
              className="h-9 text-[13px] font-medium hover:opacity-75 transition-opacity"
              style={{ color: secondary }}
            >
              {s.step1Skip}
            </button>
          </>
        )}

        {/* Step 2: Set RadeKey as system keyboard (no separate success screen — enters app directly) */}
        {step === 'set-default' && (
          <>
            <div className="flex items-center justify-between px-1">
              <button
                type="button"
                onClick={() => setStep('enable-system')}
                aria-label={s.back}
                className="op-glass w-[44px] h-[44px] rounded-full flex items-center justify-center transition-transform active:scale-95"
              >
                <ChevronLeft className="w-5 h-5" />
              </button>
              <span className="op-display text-[19px]">{s.step2Title}</span>
              <span className="text-[13px] font-medium tabular-nums" style={{ color: secondary }}>
                2 / 2
              </span>
            </div>

            <div className="px-1 pt-1">
              <h2 className="op-display text-[26px] leading-[1.2]" style={{ textWrap: 'balance' }}>
                {s.step2Header}
              </h2>
              <p className="text-[15px] mt-1.5 leading-relaxed" style={{ color: secondary }}>
                {s.step2Subtitle}
              </p>
            </div>

            <div
              className="w-full flex items-center gap-3 p-[18px]"
              style={{
                backgroundColor: card,
                borderRadius: OFFSET_POPPY.radii.card,
              }}
            >
              <RadeKeyLogo size={36} className="shrink-0" />
              <div className="min-w-0">
                <div className="text-[16px] font-semibold truncate">RadeKey</div>
                <div className="text-[12.5px] leading-snug" style={{ color: secondary }}>
                  {isDefaultKeyboard ? s.setupBaseOn : s.step2NotDefault}
                </div>
              </div>
            </div>

            <button
              type="button"
              onClick={handleSetupStep2}
              className="w-full h-[56px] rounded-full text-[17px] font-semibold flex items-center justify-center gap-2 transition-transform active:scale-[0.985]"
              style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
            >
              {s.step2Cta}
              <ArrowRight className="w-4 h-4" strokeWidth={2.4} />
            </button>

            <button
              type="button"
              onClick={onComplete}
              className="h-9 text-[13px] font-medium hover:opacity-75 transition-opacity"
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
