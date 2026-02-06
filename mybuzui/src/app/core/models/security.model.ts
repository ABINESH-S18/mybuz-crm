export interface UserSecurity {
  id?: string;
  userId: string;
  twoFactorEnabled?: boolean;
  twoFactorSecret?: string;
  twoFactorMethod?: 'TOTP' | 'SMS';
  backupCodes?: string[];
  oauth2Provider?: string;
  oauth2ProviderId?: string;
  passwordChangedAt?: string;
  passwordExpiresAt?: string;
  passwordHistory?: string[];
  failedLoginAttempts?: number;
  accountLockedUntil?: string;
  lastLoginAt?: string;
  lastLoginIp?: string;
  samlProvider?: string;
  samlNameId?: string;
  ldapDn?: string;
  ldapSynced?: boolean;
}

export interface PasswordPolicy {
  id?: string;
  policyName: string;
  minLength: number;
  requireUppercase: boolean;
  requireLowercase: boolean;
  requireNumbers: boolean;
  requireSpecialChars: boolean;
  passwordExpiryDays?: number;
  passwordHistoryCount: number;
  maxLoginAttempts: number;
  lockoutDurationMinutes: number;
  isActive: boolean;
  isDefault: boolean;
}

export interface TwoFactorSetup {
  secret: string;
  qrCodeUrl: string;
  manualEntryKey: string;
  backupCodes: string[];
}

export interface TwoFactorVerifyRequest {
  code: string;
}

export interface PasswordChangeRequest {
  currentPassword: string;
  newPassword: string;
}

export interface LoginResponse {
  token?: string;
  tokenType?: string;
  userId: string;
  username: string;
  email: string;
  firstName?: string;
  lastName?: string;
  requiresTwoFactor?: boolean;
  permissions: string[]; 
}


