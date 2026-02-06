export interface CommissionTier {
  id?: string;
  commissionPlanId?: string;
  tierNumber: number;
  minAmount?: number;
  maxAmount?: number;
  commissionRate: number;
  fixedCommission?: number;
}

export interface CommissionPlan {
  id?: string;
  name: string;
  description?: string;
  planType: string; // Fixed, Percentage, Tiered, Quota-Based
  baseCommissionRate?: number;
  fixedAmount?: number;
  quotaAmount?: number;
  quotaPeriod?: string; // Monthly, Quarterly, Yearly
  isActive?: boolean;
  validFrom?: string;
  validTo?: string;
  tiers?: CommissionTier[];
  createdAt?: string;
  updatedAt?: string;
}

export interface Commission {
  id?: string;
  userId?: string;
  userName?: string;
  commissionPlanId?: string;
  commissionPlanName?: string;
  entityType: string; // Invoice, Order, Opportunity
  entityId: string;
  entityNumber?: string;
  baseAmount: number;
  commissionRate: number;
  commissionAmount: number;
  tierNumber?: number;
  commissionDate: string;
  period?: string; // Monthly, Quarterly, Yearly
  periodStartDate?: string;
  periodEndDate?: string;
  status: string; // Pending, Approved, Paid, Cancelled
  paymentDate?: string;
  paymentReference?: string;
  accountId?: string;
  accountName?: string;
  opportunityId?: string;
  opportunityName?: string;
  notes?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface CommissionSummary {
  startDate: string;
  endDate: string;
  totalCommission: number;
  totalPending: number;
  totalApproved: number;
  totalPaid: number;
  commissionCount: number;
  commissionByStatus?: { [key: string]: number };
  commissionByPeriod?: { [key: string]: number };
}

export const COMMISSION_PLAN_TYPES = [
  'Fixed',
  'Percentage',
  'Tiered',
  'Quota-Based'
];

export const QUOTA_PERIODS = [
  'Monthly',
  'Quarterly',
  'Yearly'
];

export const COMMISSION_STATUSES = [
  'Pending',
  'Approved',
  'Paid',
  'Cancelled'
];


