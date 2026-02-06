export interface RevenueRecognitionRule {
  id?: string;
  name: string;
  description?: string;
  recognitionType: string; // Immediate, Time-Based, Milestone-Based, Percentage-Based
  entityType: string; // Order, Invoice, Contract
  productCategory?: string;
  recognitionPeriodMonths?: number;
  recognitionPercentage?: number;
  milestoneCount?: number;
  isActive?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface RevenueRecognitionSchedule {
  id?: string;
  recognitionRuleId?: string;
  entityId: string;
  entityType: string;
  totalAmount: number;
  recognizedAmount?: number;
  deferredAmount?: number;
  recognitionDate?: string;
  scheduledDate: string;
  periodNumber?: number;
  status?: string; // Scheduled, Recognized, Cancelled
  recognizedDate?: string;
  accountId?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface RevenueSummary {
  totalRevenue: number;
  recognizedRevenue: number;
  deferredRevenue: number;
  recognitionRate: number;
  byPeriod?: { [key: string]: number };
  byAccount?: { [key: string]: number };
  byProductCategory?: { [key: string]: number };
}

export const RECOGNITION_TYPES = [
  'Immediate',
  'Time-Based',
  'Milestone-Based',
  'Percentage-Based'
];

export const ENTITY_TYPES_REVENUE = [
  'Order',
  'Invoice',
  'Contract'
];

export const SCHEDULE_STATUSES = [
  'Scheduled',
  'Recognized',
  'Cancelled'
];


