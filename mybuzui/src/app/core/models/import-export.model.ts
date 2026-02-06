export interface ImportJob {
  id?: string;
  entityType: string;
  fileName?: string;
  filePath?: string;
  fileSize?: number;
  fileType?: string;
  status?: string;
  totalRecords?: number;
  processedRecords?: number;
  successfulRecords?: number;
  failedRecords?: number;
  errorFilePath?: string;
  mappingConfig?: string;
  validationRules?: string;
  errorMessage?: string;
  startedAt?: string;
  completedAt?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface ExportJob {
  id?: string;
  entityType: string;
  fileName?: string;
  filePath?: string;
  fileSize?: number;
  fileType?: string;
  status?: string;
  totalRecords?: number;
  exportedRecords?: number;
  filterCriteria?: string;
  fieldSelection?: string;
  errorMessage?: string;
  startedAt?: string;
  completedAt?: string;
  expiresAt?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface FieldMapping {
  entityType: string;
  mappings: { [csvColumn: string]: string }; // CSV column -> Entity field
  defaultValues?: { [field: string]: string };
  skipHeaderRow?: boolean;
  updateExisting?: boolean;
  matchField?: string;
}

export interface ImportPreview {
  headers: string[];
  sampleRows: { [key: string]: any }[];
  totalRows: number;
  suggestedMappings?: { [csvColumn: string]: string };
  validationErrors?: string[];
}

export interface ExportConfig {
  entityType: string;
  fileType: 'CSV' | 'XLSX' | 'PDF';
  fieldNames: string[];
  filterCriteria?: string;
  includeHeaders?: boolean;
  dateFormat?: string;
  numberFormat?: string;
  includeCustomFields?: boolean;
  templateId?: string;
}

export interface ImportExportPage<T> {
  content: T[];
  totalElements: number;
}

