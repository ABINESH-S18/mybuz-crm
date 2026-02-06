export interface WorkflowRule {
  id?: string;
  actionType: string;
  actionConfig?: string;
  conditionField?: string;
  conditionOperator?: string;
  conditionValue?: string;
  sortOrder?: number;
  isActive?: boolean;
}

export interface Workflow {
  id?: string;
  name: string;
  description?: string;
  entityType: string;
  triggerType: string;
  triggerField?: string;
  triggerValue?: string;
  status?: string;
  isActive?: boolean;
  executionCount?: number;
  lastExecutedAt?: string;
  rules?: WorkflowRule[];
  createdAt?: string;
  updatedAt?: string;
}

export interface WorkflowCreateRequest {
  name: string;
  description?: string;
  entityType: string;
  triggerType: string;
  triggerField?: string;
  triggerValue?: string;
  status?: string;
  isActive?: boolean;
  rules?: WorkflowRule[];
}

export const ENTITY_TYPES = [
  'Account',
  'Contact',
  'Lead',
  'Opportunity',
  'Case',
  'Quote',
  'Invoice',
  'Campaign',
  'Activity',
  'Document'
];

export const TRIGGER_TYPES = [
  'Create',
  'Update',
  'Delete',
  'StatusChange',
  'FieldChange',
  'Scheduled',
  'BeforeSave',
  'AfterSave'
];

export const WORKFLOW_STATUSES = [
  'Draft',
  'Active',
  'Inactive'
];

export const ACTION_TYPES = [
  'UpdateField',
  'SendEmail',
  'CreateTask',
  'CreateNotification',
  'AssignUser',
  'ChangeStatus',
  'CreateRecord',
  'UpdateRecord',
  'DeleteRecord',
  'Webhook'
];

export const CONDITION_OPERATORS = [
  { label: 'Equals', value: 'equals' },
  { label: 'Not Equals', value: 'notEquals' },
  { label: 'Contains', value: 'contains' },
  { label: 'Not Contains', value: 'notContains' },
  { label: 'Greater Than', value: 'greaterThan' },
  { label: 'Less Than', value: 'lessThan' },
  { label: 'Greater Than or Equal', value: 'greaterThanOrEqual' },
  { label: 'Less Than or Equal', value: 'lessThanOrEqual' },
  { label: 'Is Empty', value: 'isEmpty' },
  { label: 'Is Not Empty', value: 'isNotEmpty' }
];


