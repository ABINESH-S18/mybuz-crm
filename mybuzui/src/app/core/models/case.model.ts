export interface Case {
  id?: string;
  caseNumber?: string;
  subject: string;
  description?: string;
  status?: string;
  priority?: string;
  type?: string;
  accountId?: string;
  contactId?: string;
  assignedUserId?: string;
  resolution?: string;
  workLog?: string;
  firstResponseDate?: string;
  resolvedDate?: string;
  closedDate?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface CaseCreateRequest {
  subject: string;
  description?: string;
  status?: string;
  priority?: string;
  type?: string;
  accountId?: string;
  contactId?: string;
  assignedUserId?: string;
  resolution?: string;
  workLog?: string;
}

export const CASE_STATUSES = [
  'New',
  'Assigned',
  'In Progress',
  'Pending Input',
  'Resolved',
  'Closed',
  'Rejected'
];

export const CASE_PRIORITIES = [
  'P1', // Critical
  'P2', // High
  'P3', // Medium
  'P4'  // Low
];

export const CASE_TYPES = [
  'Problem',
  'Feature Request',
  'Question',
  'Other'
];


