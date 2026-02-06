export interface Setting {
  id?: string;
  category: string;
  key: string;
  value?: string;
  description?: string;
  dataType?: string;
  isEncrypted?: boolean;
  isPublic?: boolean;
  isReadonly?: boolean;
  validationRule?: string;
  defaultValue?: string;
  groupName?: string;
  sortOrder?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface SettingCreateRequest {
  category: string;
  key: string;
  value?: string;
  description?: string;
  dataType?: string;
  isEncrypted?: boolean;
  isPublic?: boolean;
  isReadonly?: boolean;
  validationRule?: string;
  defaultValue?: string;
  groupName?: string;
  sortOrder?: number;
}

export const SETTING_CATEGORIES = [
  'System',
  'Email',
  'Integration',
  'UI',
  'Security',
  'Notification',
  'Workflow',
  'Report',
  'Custom'
];

export const DATA_TYPES = [
  'String',
  'Number',
  'Boolean',
  'JSON',
  'Date',
  'Time',
  'DateTime',
  'URL',
  'Email'
];


