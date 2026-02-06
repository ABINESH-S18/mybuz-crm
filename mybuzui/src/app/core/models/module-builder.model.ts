export enum FieldType {
  TEXT = 'TEXT',
  TEXTAREA = 'TEXTAREA',
  NUMBER = 'NUMBER',
  DECIMAL = 'DECIMAL',
  DATE = 'DATE',
  DATETIME = 'DATETIME',
  BOOLEAN = 'BOOLEAN',
  PICKLIST = 'PICKLIST',
  MULTISELECT = 'MULTISELECT',
  URL = 'URL',
  EMAIL = 'EMAIL',
  PHONE = 'PHONE',
  CURRENCY = 'CURRENCY',
  PERCENT = 'PERCENT'
}

export interface CustomModule {
  id?: string;
  moduleName: string;
  displayName: string;
  description?: string;
  tableName?: string;
  isActive?: boolean;
  icon?: string;
  menuLabel?: string;
  menuOrder?: number;
  hasActivities?: boolean;
  hasNotes?: boolean;
  hasAttachments?: boolean;
  hasAudit?: boolean;
  moduleConfig?: any;
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
  fields?: CustomField[];
  recordCount?: number;
}

export interface CustomField {
  id?: string;
  moduleId: string;
  fieldName: string;
  fieldLabel: string;
  fieldType: FieldType;
  isRequired?: boolean;
  isUnique?: boolean;
  defaultValue?: string;
  displayOrder?: number;
  helpText?: string;
  validationRules?: any;
  options?: string[];
  isSearchable?: boolean;
  isListView?: boolean;
  isDetailView?: boolean;
}


