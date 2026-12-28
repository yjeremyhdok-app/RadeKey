import React, { useEffect, useState } from 'react';
import { ArrowRight, Check, ChevronLeft, ChevronRight } from 'lucide-react';
import { RadeKeyLogo } from './RadeKeyLogo';
import { ProofCanvas } from './ProofCanvas';
import { OFFSET_POPPY } from '../theme/offsetPoppy';

export type OnboardingStep = 'splash' | 'welcome' | 'enable-system' | 'set-default';

interface OnboardingFlowProps {
  initialStep?: OnboardingStep;
  systemEnabled: boolean;
  isDefaultKeyboard: boolean;
  onEnableSystem: (enabled: boolean) => void;
  onSetDefault: (isDefault: boolean) => void;
  onComplete: () => void;
}

export const OnboardingFlow: React.FC<OnboardingFlowProps> = ({
  initialStep = 'splash',
  systemEnabled,
  isDefaultKeyboard,
  onEnableSystem,
  onSetDefault,
  onComplete,
}) => {
  const [step, setStep] = useState<OnboardingStep>(initialStep);
  const [showSuccess, setShowSuccess] = useState(false);

  useEffect(() => {
    setStep(initialStep);
    setShowSuccess(false);
  }, [initialStep]);

  useEffect(() => {
    if (step !== 'splash') return;
    const timer = window.setTimeout(() => {
      setStep('welcome');
    }, 1250);
    return () => window.clearTimeout(timer);
  }, [step]);

  useEffect(() => {
    if (!showSuccess) return;
    const timer = window.setTimeout(() => {
      onComplete();
    }, 900);
    return () => window.clearTimeout(timer);
  }, [showSuccess, onComplete]);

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
        setShowSuccess(true);
      }, 250);
      return;
    }
    onSetDefault(true);
    setShowSuccess(true);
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
        className="min-h-screen w-full flex flex-col items-center justify-center select-none cursor-pointer px-6"
        style={{ backgroundColor: canvas, color: ink }}
      >
        <div className="flex flex-col items-center gap-5 animate-[fadeIn_300ms_ease-out]">
          <RadeKeyLogo size={96} />
          <div className="text-center">
            <h1 className="op-display text-[30px] leading-[1.15]">RadeKey</h1>
            <p className="text-[13px] mt-1.5" style={{ color: secondary }}>
              Bàn phím tiếng Êđê & tiếng Việt Telex
            </p>
          </div>
          {/* Small CMY proof ink marks */}
          <div className="flex items-center -space-x-1.5 pt-1" style={{ mixBlendMode: 'multiply' }}>
            <span className="w-3.5 h-3.5 rounded-full" style={{ backgroundColor: cyan }} />
            <span className="w-3.5 h-3.5 rounded-full" style={{ backgroundColor: magenta }} />
            <span className="w-3.5 h-3.5 rounded-full" style={{ backgroundColor: yellow }} />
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
            <ProofCanvas
              glyph="Ƀ"
              height={220}
              interactive={false}
              labelLeft="RadeKey"
              labelRight="Êđê · Telex · EN"
            />

            <div
              className="p-[22px] flex flex-col gap-5"
              style={{
                backgroundColor: card,
                borderRadius: OFFSET_POPPY.radii.card,
              }}
            >
              <div className="space-y-1.5">
                <h1 className="op-display text-[30px] leading-[1.15]" style={{ textWrap: 'balance' }}>
                  Xin chào bạn
                </h1>
                <p className="text-[15px] leading-relaxed" style={{ color: secondary }}>
                  Bàn phím Android gõ tiếng Êđê và tiếng Việt Telex, gọn nhẹ và dễ dùng.
                </p>
              </div>

              <div className="flex flex-col divide-y" style={{ borderColor: canvas }}>
                {[
                  { color: cyan, text: 'Đặt RadeKey làm ứng dụng cơ sở' },
                  { color: magenta, text: 'Đặt RadeKey làm bàn phím hệ thống' },
                  { color: yellow, text: 'Tùy chỉnh giao diện và gõ thử' },
                ].map((item, idx) => (
                  <div
                    key={idx}
                    className="flex items-center gap-3.5 py-3"
                    style={{ borderColor: canvas }}
                  >
                    <span
                      aria-hidden="true"
                      className="w-[22px] h-[22px] rounded-full shrink-0"
                      style={{ backgroundColor: item.color }}
                    />
                    <span className="text-[14.5px] font-medium leading-snug">{item.text}</span>
                  </div>
                ))}
              </div>
            </div>

            <button
              type="button"
              onClick={() => setStep(systemEnabled ? 'set-default' : 'enable-system')}
              className="w-full h-[56px] rounded-full text-[17px] font-semibold flex items-center justify-center gap-2 transition-transform active:scale-[0.985]"
              style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
            >
              Bắt đầu thiết lập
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
                aria-label="Quay lại"
                className="op-glass w-[44px] h-[44px] rounded-full flex items-center justify-center transition-transform active:scale-95"
              >
                <ChevronLeft className="w-5 h-5" />
              </button>
              <span className="op-display text-[19px]">Bước 1</span>
              <span className="text-[13px] font-medium tabular-nums" style={{ color: secondary }}>
                1 / 2
              </span>
            </div>

            <div className="px-1 pt-1">
              <h2 className="op-display text-[26px] leading-[1.2]" style={{ textWrap: 'balance' }}>
                Đặt RadeKey làm ứng dụng cơ sở
              </h2>
              <p className="text-[15px] mt-1.5 leading-relaxed" style={{ color: secondary }}>
                Bấm Thiết lập để mở Cài đặt Android và gạt bật RadeKey. Sau khi bật, ứng dụng sẽ tự chuyển sang Bước 2.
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
                    {systemEnabled ? 'Đã bật trong cài đặt Android' : 'Chưa bật trong cài đặt Android'}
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
              {systemEnabled ? 'Tiếp tục Bước 2' : 'Thiết lập'}
              <ArrowRight className="w-4 h-4" strokeWidth={2.4} />
            </button>

            <button
              type="button"
              onClick={onComplete}
              className="h-9 text-[13px] font-medium hover:opacity-75 transition-opacity"
              style={{ color: secondary }}
            >
              Bỏ qua và vào thẳng ứng dụng
            </button>
          </>
        )}

        {/* Step 2: Set RadeKey as system keyboard */}
        {step === 'set-default' && (
          <>
            <div className="flex items-center justify-between px-1">
              <button
                type="button"
                onClick={() => setStep('enable-system')}
                aria-label="Quay lại"
                className="op-glass w-[44px] h-[44px] rounded-full flex items-center justify-center transition-transform active:scale-95"
              >
                <ChevronLeft className="w-5 h-5" />
              </button>
              <span className="op-display text-[19px]">Bước 2</span>
              <span className="text-[13px] font-medium tabular-nums" style={{ color: secondary }}>
                2 / 2
              </span>
            </div>

            <div className="px-1 pt-1">
              <h2 className="op-display text-[26px] leading-[1.2]" style={{ textWrap: 'balance' }}>
                Đặt RadeKey làm bàn phím hệ thống
              </h2>
              <p className="text-[15px] mt-1.5 leading-relaxed" style={{ color: secondary }}>
                {showSuccess
                  ? 'Đã kích hoạt bàn phím hệ thống. Đang chuyển vào ứng dụng...'
                  : 'Bấm Thiết lập để mở cài đặt bàn phím hệ thống Android và chọn RadeKey.'}
              </p>
            </div>

            {showSuccess || isDefaultKeyboard ? (
              <div
                className="w-full flex items-center gap-3 p-[18px]"
                style={{
                  backgroundColor: card,
                  borderRadius: OFFSET_POPPY.radii.card,
                }}
              >
                <span
                  className="w-9 h-9 rounded-full flex items-center justify-center shrink-0"
                  style={{ backgroundColor: cyan, color: ink }}
                >
                  <Check className="w-5 h-5" strokeWidth={2.6} />
                </span>
                <div className="min-w-0">
                  <div className="text-[16px] font-bold truncate">Thiết lập thành công!</div>
                  <div className="text-[12.5px] truncate" style={{ color: secondary }}>
                    RadeKey đã là bàn phím hệ thống của bạn
                  </div>
                </div>
              </div>
            ) : (
              <button
                type="button"
                onClick={handleSetupStep2}
                className="w-full flex items-center justify-between gap-3 p-[18px] text-left transition-transform active:scale-[0.99]"
                style={{
                  backgroundColor: card,
                  borderRadius: OFFSET_POPPY.radii.card,
                }}
              >
                <div className="flex items-center gap-3 min-w-0">
                  <RadeKeyLogo size={32} className="shrink-0" />
                  <div className="min-w-0">
                    <div className="text-[16px] font-semibold truncate">RadeKey</div>
                    <div className="text-[12.5px] truncate" style={{ color: secondary }}>
                      {systemEnabled
                        ? 'Chạm để chọn bàn phím hệ thống'
                        : 'Cần bật RadeKey ở Bước 1 trước'}
                    </div>
                  </div>
                </div>
                <ChevronRight className="w-5 h-5 shrink-0" style={{ color: secondary }} />
              </button>
            )}

            <button
              type="button"
              onClick={isDefaultKeyboard ? onComplete : handleSetupStep2}
              className="w-full h-[56px] rounded-full text-[17px] font-semibold flex items-center justify-center gap-2 transition-transform active:scale-[0.985]"
              style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
            >
              {isDefaultKeyboard ? 'Vào ứng dụng RadeKey' : 'Thiết lập'}
              <ArrowRight className="w-4 h-4" strokeWidth={2.4} />
            </button>

            {!showSuccess && (
              <button
                type="button"
                onClick={onComplete}
                className="h-9 text-[13px] font-medium hover:opacity-75 transition-opacity"
                style={{ color: secondary }}
              >
                Để sau, vào app ngay
              </button>
            )}
          </>
        )}
      </div>
    </div>
  );
};
