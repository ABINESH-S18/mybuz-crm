export enum FieldType {
  TEXT = 'TEXT',
  TEXTAREA = 'TEXTAREA',
  NUMBER = 'NUMBER',
  DECIMAL = 'DECIMAL',
  DATE = 'DATE',
  DATETIME = 'DATETIME',
  BOOLEAN = 'BOOLEAN',
  DROPDOWN = 'DROPDOWN',
  MULTISELECT = 'MULTISELECT',
  URL = 'URL',
  EMAIL = 'EMAIL',
  PHONE = 'PHONE',
  CURRENCY = 'CURRENCY',
  PERCENT = 'PERCENT',
  FILE = 'FILE',
  IMAGE = 'IMAGE'
}

export interface CustomField {
  id?: string;
  fieldName: string;
  fieldLabel: string;
  entityType: string;
  fieldType: FieldType;
  fieldHelpText?: string;
  isRequired?: boolean;
  isUnique?: boolean;
  defaultValue?: string;
  validationRule?: string;
  options?: string; // JSON array for dropdown/multiselect
  displayOrder?: number;
  isActive?: boolean;
  isSearchable?: boolean;
  isAuditable?: boolean;
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface CustomFieldValue {
  id?: string;
  customFieldId: string;
  customFieldName?: string;
  customFieldLabel?: string;
  entityType: string;
  entityId: string;
  value?: any;
}

export interface BulkFieldValueRequest {
  entityType: string;
  entityId: string;
  fieldValues: { [key: string]: any }; // Map of customFieldId -> value
}


