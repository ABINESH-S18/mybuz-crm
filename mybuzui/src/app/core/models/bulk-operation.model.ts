export interface BulkOperation {
  id?: string;
  moduleName: string;
  operationType: 'Update' | 'Delete' | 'Assign' | 'StatusChange' | 'Tag';
  operationName?: string;
  description?: string;
  criteria?: Record<string, any>;
  selectedIds: string[];
  updateData?: Record<string, any>;
  status?: 'Pending' | 'Processing' | 'Completed' | 'Failed' | 'Cancelled';
  totalRecords?: number;
  processedRecords?: number;
  successfulRecords?: number;
  failedRecords?: number;
  errorMessage?: string;
  errorDetails?: Array<Record<string, any>>;
  initiatedBy?: string;
  startedAt?: string;
  completedAt?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface BulkOperationRequest {
  moduleName: string;
  operationType: 'Update' | 'Delete' | 'Assign' | 'StatusChange' | 'Tag';
  operationName?: string;
  description?: string;
  criteria?: Record<string, any>;
  selectedIds: string[];
  updateData?: Record<string, any>;
}

export interface BulkOperationPreview {
  totalRecords: number;
  sampleRecords: Array<Record<string, any>>;
  previewChanges?: Record<string, any>;
  warnings?: string[];
}

export const BULK_OPERATION_TYPES = [
  'Update',
  'Delete',
  'Assign',
  'StatusChange',
  'Tag'
];

export const BULK_OPERATION_STATUSES = [
  'Pending',
  'Processing',
  'Completed',
  'Failed',
  'Cancelled'
];


