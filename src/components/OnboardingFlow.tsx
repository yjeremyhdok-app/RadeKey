import React, { useEffect, useState } from 'react';
import { ArrowRight, Check, ChevronLeft, Keyboard, ShieldCheck } from 'lucide-react';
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

const SYSTEM_KEYBOARDS = [
  { id: 'gboard', name: 'Gboard', subtitle: 'Bàn phím Google' },
  { id: 'samsung', name: 'Bàn phím Samsung', subtitle: 'Bàn phím hệ thống' },
  { id: 'radekey', name: 'RadeKey', subtitle: 'Tiếng Êđê & Tiếng Việt Telex' },
];

export const OnboardingFlow: React.FC<OnboardingFlowProps> = ({
  initialStep = 'splash',
  systemEnabled,
  isDefaultKeyboard,
  onEnableSystem,
  onSetDefault,
  onComplete,
}) => {
  const [step, setStep] = useState<OnboardingStep>(initialStep);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [selectedIme, setSelectedIme] = useState<string>(isDefaultKeyboard ? 'radekey' : 'gboard');

  useEffect(() => {
    if (step !== 'splash') return;
    const timer = window.setTimeout(() => {
      setStep('welcome');
    }, 1250);
    return () => window.clearTimeout(timer);
  }, [step]);

  const handleSystemToggle = () => {
    if (systemEnabled) {
      onEnableSystem(false);
      onSetDefault(false);
      setSelectedIme('gboard');
      return;
    }
    setConfirmOpen(true);
  };

  const confirmEnableRadeKey = () => {
    setConfirmOpen(false);
    onEnableSystem(true);
  };

  const handlePickIme = (id: string) => {
    setSelectedIme(id);
    onSetDefault(id === 'radekey');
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
      className="min-h-screen w-full flex flex-col items-center justify-center px-4 py-6"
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
                  Bàn phím Android gõ tiếng Êđê và tiếng Việt Telex, đầy đủ dấu, trình bày gọn như tờ in thử.
                </p>
              </div>

              <div className="flex flex-col divide-y" style={{ borderColor: canvas }}>
                {[
                  { color: cyan, text: 'Thiết đặt RadeKey làm bàn phím hệ thống' },
                  { color: magenta, text: 'Chọn RadeKey làm bàn phím cơ sở (mặc định)' },
                  { color: yellow, text: 'Tùy chỉnh giao diện và gõ thử văn bản' },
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
              onClick={() => setStep('enable-system')}
              className="w-full h-[56px] rounded-full text-[17px] font-semibold flex items-center justify-center gap-2 transition-transform active:scale-[0.985]"
              style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
            >
              Bắt đầu thiết lập
              <ArrowRight className="w-4 h-4" strokeWidth={2.4} />
            </button>
          </>
        )}

        {/* Step 1: Enable as System Keyboard */}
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
              <h2 className="op-display text-[26px] leading-[1.18]" style={{ textWrap: 'balance' }}>
                Thiết đặt hệ thống
              </h2>
              <p className="text-[15px] mt-1.5 leading-relaxed" style={{ color: secondary }}>
                Gạt công tắc bên dưới để kích hoạt RadeKey trong danh sách bàn phím Android.
              </p>
            </div>

            {/* Borderless white card */}
            <div
              className="px-[18px] py-2 divide-y"
              style={{
                backgroundColor: card,
                borderRadius: OFFSET_POPPY.radii.card,
              }}
            >
              <div
                className="flex items-center justify-between gap-3 py-3.5 opacity-55"
                style={{ borderColor: canvas }}
              >
                <div className="flex items-center gap-3 min-w-0">
                  <span
                    className="w-[22px] h-[22px] rounded-full shrink-0"
                    style={{ backgroundColor: OFFSET_POPPY.colors.tickOff }}
                  />
                  <div className="min-w-0">
                    <div className="text-[16px] font-medium truncate">Gboard</div>
                    <div className="text-[12.5px]" style={{ color: secondary }}>
                      Bàn phím Google
                    </div>
                  </div>
                </div>
                <span
                  className="w-11 h-6 rounded-full relative shrink-0"
                  style={{ backgroundColor: OFFSET_POPPY.colors.tickOff }}
                >
                  <span className="absolute top-1 right-1 w-4 h-4 rounded-full bg-white" />
                </span>
              </div>

              <button
                type="button"
                onClick={handleSystemToggle}
                className="w-full flex items-center justify-between gap-3 py-3.5 text-left"
                style={{ borderColor: canvas }}
              >
                <div className="flex items-center gap-3 min-w-0">
                  <span
                    className="w-[22px] h-[22px] rounded-full shrink-0"
                    style={{ backgroundColor: systemEnabled ? cyan : OFFSET_POPPY.colors.hairline }}
                  />
                  <div className="min-w-0">
                    <div className="text-[16px] font-semibold truncate">RadeKey</div>
                    <div className="text-[12.5px] truncate" style={{ color: secondary }}>
                      {systemEnabled ? 'Đã kích hoạt hệ thống' : 'Chạm để kích hoạt'}
                    </div>
                  </div>
                </div>
                <span
                  aria-hidden="true"
                  className="w-11 h-6 rounded-full relative shrink-0 transition-colors"
                  style={{
                    backgroundColor: systemEnabled ? ink : OFFSET_POPPY.colors.tickOff,
                  }}
                >
                  <span
                    className={`absolute top-1 left-1 w-4 h-4 rounded-full bg-white transition-transform duration-150 ${
                      systemEnabled ? 'translate-x-5' : 'translate-x-0'
                    }`}
                  />
                </span>
              </button>
            </div>

            <button
              type="button"
              onClick={() => setStep('set-default')}
              disabled={!systemEnabled}
              className="w-full h-[56px] rounded-full text-[17px] font-semibold flex items-center justify-center gap-2 transition-opacity disabled:opacity-35 active:scale-[0.985]"
              style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
            >
              Chọn bàn phím cơ sở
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

        {/* Step 2: Set as Default (Base) Keyboard */}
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
              <h2 className="op-display text-[26px] leading-[1.18]" style={{ textWrap: 'balance' }}>
                Bàn phím cơ sở
              </h2>
              <p className="text-[15px] mt-1.5 leading-relaxed" style={{ color: secondary }}>
                Chọn RadeKey làm phương thức nhập mặc định khi mở ô văn bản trên Android.
              </p>
            </div>

            <div
              className="px-[18px] py-2 divide-y"
              style={{
                backgroundColor: card,
                borderRadius: OFFSET_POPPY.radii.card,
              }}
            >
              {SYSTEM_KEYBOARDS.map((kb) => {
                const active = selectedIme === kb.id;
                const isRade = kb.id === 'radekey';
                return (
                  <button
                    key={kb.id}
                    type="button"
                    onClick={() => handlePickIme(kb.id)}
                    className="w-full flex items-center justify-between gap-3 py-3.5 text-left"
                    style={{ borderColor: canvas }}
                  >
                    <div className="flex items-center gap-3 min-w-0">
                      {isRade ? (
                        <RadeKeyLogo size={32} className="shrink-0" />
                      ) : (
                        <div
                          className="w-8 h-8 rounded-full flex items-center justify-center shrink-0"
                          style={{ backgroundColor: canvas }}
                        >
                          <Keyboard className="w-4 h-4" style={{ color: secondary }} />
                        </div>
                      )}
                      <div className="min-w-0">
                        <div className="text-[16px] font-semibold truncate">{kb.name}</div>
                        <div className="text-[12.5px] truncate" style={{ color: secondary }}>
                          {kb.subtitle}
                        </div>
                      </div>
                    </div>

                    <span
                      aria-hidden="true"
                      className="w-6 h-6 rounded-full flex items-center justify-center shrink-0 transition-colors"
                      style={{
                        backgroundColor: active ? ink : 'transparent',
                        border: active ? `2px solid ${ink}` : `2px solid ${OFFSET_POPPY.colors.tickOff}`,
                        color: OFFSET_POPPY.colors.onInk,
                      }}
                    >
                      {active && <Check className="w-3.5 h-3.5" strokeWidth={3} />}
                    </span>
                  </button>
                );
              })}
            </div>

            <button
              type="button"
              onClick={onComplete}
              disabled={selectedIme !== 'radekey'}
              className="w-full h-[56px] rounded-full text-[17px] font-semibold flex items-center justify-center gap-2 transition-opacity disabled:opacity-35 active:scale-[0.985]"
              style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
            >
              Vào ứng dụng RadeKey
              <ArrowRight className="w-4 h-4" strokeWidth={2.4} />
            </button>

            <button
              type="button"
              onClick={onComplete}
              className="h-9 text-[13px] font-medium hover:opacity-75 transition-opacity"
              style={{ color: secondary }}
            >
              Để sau, vào app ngay
            </button>
          </>
        )}
      </div>

      {/* Simulated Android system permission dialog in Offset Poppy style */}
      {confirmOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40 backdrop-blur-[4px]">
          <div
            className="w-full max-w-[340px] p-6"
            style={{
              backgroundColor: card,
              borderRadius: OFFSET_POPPY.radii.card,
            }}
          >
            <div className="flex items-center gap-2.5 mb-2.5">
              <ShieldCheck className="w-5 h-5 shrink-0" style={{ color: ink }} />
              <h3 className="text-[17px] font-semibold">Bật RadeKey?</h3>
            </div>
            <p className="text-[14px] leading-relaxed mb-6" style={{ color: secondary }}>
              Mô phỏng hộp thoại hệ thống Android: cho phép RadeKey hoạt động làm bàn phím trên màn hình. Mọi dữ liệu gõ đều lưu cục bộ trên máy.
            </p>
            <div className="flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => setConfirmOpen(false)}
                className="h-11 px-5 rounded-full text-[15px] font-semibold"
                style={{ backgroundColor: canvas, color: ink }}
              >
                Hủy
              </button>
              <button
                type="button"
                onClick={confirmEnableRadeKey}
                className="h-11 px-5 rounded-full text-[15px] font-semibold"
                style={{ backgroundColor: ink, color: OFFSET_POPPY.colors.onInk }}
              >
                Kích hoạt
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
