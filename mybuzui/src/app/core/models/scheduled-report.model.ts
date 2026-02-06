export enum ScheduleFrequency {
  DAILY = 'DAILY',
  WEEKLY = 'WEEKLY',
  MONTHLY = 'MONTHLY',
  QUARTERLY = 'QUARTERLY',
  YEARLY = 'YEARLY',
  CUSTOM = 'CUSTOM'
}

export enum DeliveryFormat {
  PDF = 'PDF',
  EXCEL = 'EXCEL',
  CSV = 'CSV',
  JSON = 'JSON'
}

export interface ScheduledReport {
  id?: string;
  scheduleName: string;
  description?: string;
  reportId: string;
  userId: string;
  frequency: ScheduleFrequency;
  cronExpression?: string;
  scheduleTime?: string; // HH:mm format
  scheduleDay?: number; // Day of week (1-7) or day of month (1-31)
  deliveryFormat: DeliveryFormat;
  recipientEmails: string[];
  emailSubject?: string;
  emailBody?: string;
  reportParameters?: string; // JSON
  isActive?: boolean;
  lastExecutedAt?: string;
  nextExecutionAt?: string;
  executionCount?: number;
  failureCount?: number;
  lastError?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface ReportExecutionHistory {
  id?: string;
  scheduledReportId: string;
  status: 'SUCCESS' | 'FAILED' | 'IN_PROGRESS';
  executedAt: string;
  completedAt?: string;
  executionTimeMs?: number;
  outputFilePath?: string;
  recipientEmails?: string[];
  emailSent?: boolean;
  errorMessage?: string;
  recordCount?: number;
}


