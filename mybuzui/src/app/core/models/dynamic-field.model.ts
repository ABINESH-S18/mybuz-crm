export enum DynamicFieldType {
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

export interface DynamicField {
  id?: string;
  entityType: string;
  fieldName: string;
  fieldLabel: string;
  fieldType: DynamicFieldType;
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
  isActive?: boolean;
  columnAdded?: boolean;
  createdBy?: string;
}


