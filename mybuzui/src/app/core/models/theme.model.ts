export interface Theme {
  id?: string;
  name: string;
  description?: string;
  isSystem?: boolean;
  isActive?: boolean;
  primaryColor?: string;
  secondaryColor?: string;
  accentColor?: string;
  backgroundColor?: string;
  textColor?: string;
  borderColor?: string;
  fontFamily?: string;
  fontSize?: string;
  borderRadius?: string;
  spacingUnit?: string;
  logoUrl?: string;
  faviconUrl?: string;
  customCss?: string;
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface UserTheme {
  id?: string;
  userId: string;
  themeId: string;
  customOverrides?: { [key: string]: any };
  createdAt?: string;
  updatedAt?: string;
  theme?: Theme;
}


