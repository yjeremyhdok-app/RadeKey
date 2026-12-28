import React from 'react';
import radeKeyLogoUrl from '../assets/images/radekey_logo_hyper_final_1798455406714.jpg';

interface RadeKeyLogoProps {
  size?: number;
  className?: string;
}

export const RadeKeyLogo: React.FC<RadeKeyLogoProps> = ({ size = 76, className = '' }) => {
  return (
    <img
      src={radeKeyLogoUrl}
      alt="Biểu tượng ứng dụng RadeKey"
      width={size}
      height={size}
      referrerPolicy="no-referrer"
      className={`object-cover rounded-[24%] select-none shrink-0 ${className}`}
      style={{ width: size, height: size }}
    />
  );
};
