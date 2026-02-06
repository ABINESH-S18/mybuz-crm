export enum RuleType {
  REQUIRED = 'REQUIRED',
  UNIQUE = 'UNIQUE',
  MIN_LENGTH = 'MIN_LENGTH',
  MAX_LENGTH = 'MAX_LENGTH',
  MIN_VALUE = 'MIN_VALUE',
  MAX_VALUE = 'MAX_VALUE',
  PATTERN = 'PATTERN',
  CUSTOM_EXPRESSION = 'CUSTOM_EXPRESSION',
  CROSS_FIELD = 'CROSS_FIELD',
  DEPENDENCY = 'DEPENDENCY'
}

export enum ValidationTrigger {
  ON_CREATE = 'ON_CREATE',
  ON_UPDATE = 'ON_UPDATE',
  ON_SAVE = 'ON_SAVE',
  ON_DELETE = 'ON_DELETE',
  ON_FIELD_CHANGE = 'ON_FIELD_CHANGE'
}

export interface ValidationRule {
  id?: string;
  ruleName: string;
  entityType: string;
  fieldName?: string;
  ruleType: RuleType;
  ruleExpression: string;
  errorMessage?: string;
  validationTrigger?: ValidationTrigger;
  priority?: number;
  isActive?: boolean;
  isBlocking?: boolean;
  description?: string;
  relatedFields?: string; // JSON array
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface ValidationRequest {
  entityType: string;
  entityId: string;
  fieldValues: { [key: string]: any };
  operation?: string; // CREATE, UPDATE, DELETE
}

export interface ValidationError {
  field: string;
  message: string;
}

export interface ValidationWarning {
  field: string;
  message: string;
}

export interface ValidationResult {
  valid: boolean;
  errors: ValidationError[];
  warnings: ValidationWarning[];
}


