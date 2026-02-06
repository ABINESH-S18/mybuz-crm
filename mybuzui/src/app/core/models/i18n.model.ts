export interface Language {
  id?: string;
  code: string;
  name: string;
  nativeName?: string;
  flagIcon?: string;
  isActive?: boolean;
  isDefault?: boolean;
  isRtl?: boolean;
  dateFormat?: string;
  timeFormat?: string;
  currencyCode?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface Translation {
  id?: string;
  languageCode: string;
  translationKey: string;
  translationValue: string;
  module?: string;
  context?: string;
  isVerified?: boolean;
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface TranslationBundle {
  languageCode: string;
  translations: { [key: string]: string };
}


