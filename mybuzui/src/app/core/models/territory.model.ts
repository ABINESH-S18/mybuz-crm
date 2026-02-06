export interface TerritoryAssignment {
  id?: string;
  territoryId?: string;
  userId: string;
  userName?: string;
  role?: string;
  assignmentType: string; // Primary, Secondary, Shared
  validFrom?: string;
  validTo?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface Territory {
  id?: string;
  name: string;
  description?: string;
  status?: string;
  type: string; // Geographic, Account-Based, Industry-Based, Custom
  parentId?: string;
  parentName?: string;
  region?: string;
  country?: string;
  state?: string;
  city?: string;
  postalCode?: string;
  industry?: string;
  salesQuota?: number;
  assignedUserId?: string;
  assignedUserName?: string;
  assignments?: TerritoryAssignment[];
  createdAt?: string;
  updatedAt?: string;
}

export const TERRITORY_TYPES = [
  'Geographic',
  'Account-Based',
  'Industry-Based',
  'Custom'
];

export const TERRITORY_STATUSES = [
  'Active',
  'Inactive',
  'Archived'
];

export const ASSIGNMENT_TYPES = [
  'Primary',
  'Secondary',
  'Shared'
];


