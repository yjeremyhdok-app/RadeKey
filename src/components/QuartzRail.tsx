import React from 'react';
import { Keyboard, Palette, Settings, Zap } from 'lucide-react';

export type QuartzRailTabId = 'settings' | 'themes' | 'shortcuts' | 'test';

export interface QuartzRailTab {
  id: QuartzRailTabId;
  label: string;
}

interface QuartzRailProps {
  activeTab: QuartzRailTabId;
  onSelectTab: (tab: QuartzRailTabId) => void;
  sticky?: boolean;
  labels: {
    test: string;
    settings: string;
    themes: string;
    shortcuts: string;
  };
}

function renderTabIcon(id: QuartzRailTabId) {
  switch (id) {
    case 'test':
      return <Keyboard className="w-[17px] h-[17px] sm:w-[18px] sm:h-[18px] shrink-0" strokeWidth={2.1} />;
    case 'settings':
      return <Settings className="w-[17px] h-[17px] sm:w-[18px] sm:h-[18px] shrink-0" strokeWidth={2.1} />;
    case 'themes':
      return <Palette className="w-[17px] h-[17px] sm:w-[18px] sm:h-[18px] shrink-0" strokeWidth={2.1} />;
    case 'shortcuts':
      return <Zap className="w-[17px] h-[17px] sm:w-[18px] sm:h-[18px] shrink-0" strokeWidth={2.1} />;
  }
}

/**
 * Horizontal top Quartz Rail frosted-glass tab bar.
 * Centered and width-capped (max-w-[440px]) so tabs stay crisp and never stretch on tablets/desktops,
 * while fitting comfortably down to 320px narrow phones without wrapping or overflowing.
 */
export const QuartzRail: React.FC<QuartzRailProps> = ({
  activeTab,
  onSelectTab,
  sticky = true,
  labels,
}) => {
  const items: QuartzRailTab[] = [
    { id: 'test', label: labels.test },
    { id: 'settings', label: labels.settings },
    { id: 'themes', label: labels.themes },
    { id: 'shortcuts', label: labels.shortcuts },
  ];

  return (
    <div
      className={`${
        sticky ? 'sticky top-0 z-40' : 'relative z-20'
      } w-full px-3 pt-2.5 pb-2 pointer-events-none flex justify-center`}
    >
      <nav
        aria-label="Điều hướng chính"
        className="quartz-rail pointer-events-auto w-full max-w-[440px] rounded-[24px] p-[4px] grid grid-cols-4 gap-[3px]"
      >
        {items.map((item) => {
          const active = activeTab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => onSelectTab(item.id)}
              aria-pressed={active}
              aria-label={item.label}
              className={`quartz-rail-btn h-[48px] sm:h-[44px] w-full min-w-0 rounded-[20px] flex flex-col sm:flex-row items-center justify-center gap-[3px] sm:gap-1.5 px-1 sm:px-2.5 ${
                active
                  ? 'quartz-rail-active'
                  : 'text-[#14141A]/80 hover:bg-white/48 hover:text-[#14141A]'
              }`}
            >
              {renderTabIcon(item.id)}
              <span className="text-[10.5px] sm:text-[12.5px] font-semibold leading-none whitespace-nowrap truncate max-w-full">
                {item.label}
              </span>
            </button>
          );
        })}
      </nav>
    </div>
  );
};
