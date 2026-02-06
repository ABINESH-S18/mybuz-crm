export interface Contract {
  id?: string;
  contractNumber: string;
  name: string;
  description?: string;
  contractType?: string;
  accountId: string;
  contactId?: string;
  opportunityId?: string;
  quoteId?: string;
  startDate: string;
  endDate: string;
  renewalDate?: string;
  autoRenew?: boolean;
  renewalPeriodMonths?: number;
  status?: 'Draft' | 'Active' | 'Expired' | 'Cancelled' | 'Renewed';
  totalContractValue?: number;
  currency?: string;
  paymentTerms?: string;
  billingFrequency?: string;
  termsAndConditions?: string;
  templateId?: string;
  version?: number;
  parentContractId?: string;
  assignedTo?: string;
  signedBy?: string;
  signedDate?: string;
  expirationAlertSent?: boolean;
  renewalAlertSent?: boolean;
  daysUntilExpiration?: number;
  createdBy?: string;
  updatedBy?: string;
  createdAt?: string;
  updatedAt?: string;
  accountName?: string;
  contactName?: string;
}

export interface ContractRenewalRequest {
  newStartDate: string;
  newEndDate: string;
  renewalPeriodMonths?: number;
  autoRenew?: boolean;
  notes?: string;
}

export const CONTRACT_STATUSES = [
  'Draft',
  'Active',
  'Expired',
  'Cancelled',
  'Renewed'
];

export const CONTRACT_TYPES = [
  'Service',
  'Support',
  'License',
  'Maintenance',
  'Consulting',
  'Other'
];

export const BILLING_FREQUENCIES = [
  'Monthly',
  'Quarterly',
  'Annually',
  'One-time'
];


