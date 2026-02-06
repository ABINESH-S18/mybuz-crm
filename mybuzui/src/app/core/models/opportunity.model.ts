export interface Opportunity {
  id?: string;
  name: string;
  accountId?: string;
  contactId?: string;
  amount: number;
  currencyId?: string;
  dateClosed?: string;
  salesStage: string;
  probability?: number;
  nextStep?: string;
  description?: string;
  leadSource?: string;
  campaignId?: string;
  type?: string;
  assignedUserId?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface OpportunityCreateRequest {
  name: string;
  accountId?: string;
  contactId?: string;
  amount: number;
  currencyId?: string;
  dateClosed?: string;
  salesStage?: string;
  probability?: number;
  nextStep?: string;
  description?: string;
  leadSource?: string;
  campaignId?: string;
  type?: string;
  assignedUserId?: string;
}

export const SALES_STAGES = [
  'Prospecting',
  'Qualification',
  'Needs Analysis',
  'Value Proposition',
  'Id. Decision Makers',
  'Perception Analysis',
  'Proposal/Price Quote',
  'Negotiation/Review',
  'Closed Won',
  'Closed Lost'
];

export interface KanbanColumn {
  stage: string;
  label: string;
  order: number;
  opportunities: Opportunity[];
  totalAmount?: number;
  count?: number;
}

export interface KanbanBoard {
  columns: KanbanColumn[];
  totalOpportunities?: number;
  totalAmount?: number;
}

export interface UpdateStageRequest {
  salesStage: string;
  probability?: number;
}


