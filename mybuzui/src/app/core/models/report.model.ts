export enum ReportType {
  TABLE = 'TABLE',
  CHART = 'CHART',
  SUMMARY = 'SUMMARY',
  DETAILED = 'DETAILED',
  COMPARISON = 'COMPARISON',
  TREND = 'TREND'
}

export enum ChartType {
  BAR = 'BAR',
  LINE = 'LINE',
  PIE = 'PIE',
  AREA = 'AREA',
  COLUMN = 'COLUMN',
  DONUT = 'DONUT',
  STACKED_BAR = 'STACKED_BAR',
  STACKED_COLUMN = 'STACKED_COLUMN'
}

export interface Report {
  id?: string;
  reportName: string;
  description?: string;
  entityType: string;
  reportType: ReportType;
  chartType?: ChartType;
  queryConfig: string; // JSON
  filterCriteria?: string; // JSON
  groupByFields?: string; // JSON array
  aggregationFields?: string; // JSON array
  sortConfig?: string; // JSON
  category?: string;
  isActive?: boolean;
  isShared?: boolean;
  isScheduled?: boolean;
  scheduleConfig?: string; // JSON
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface ReportData {
  reportId: string;
  reportName: string;
  columns: string[];
  data: { [key: string]: any }[];
  summary?: { [key: string]: any };
  totalRecords?: number;
  executionTimeMs?: number;
}

export interface ReportExecutionRequest {
  parameters?: { [key: string]: any };
  outputFormat?: 'JSON' | 'CSV' | 'PDF' | 'XLSX';
  filterCriteria?: string;
}

