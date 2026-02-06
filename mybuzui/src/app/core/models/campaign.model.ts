export interface CampaignMember {
  id?: string;
  campaignId?: string;
  relatedType: string;
  relatedId: string;
  status?: string;
  respondedDate?: string;
  createdAt?: string;
}

export interface Campaign {
  id?: string;
  name: string;
  campaignType?: string;
  status?: string;
  targetProductId?: string;
  targetProductName?: string;
  startDate?: string;
  endDate?: string;
  expectedRevenue?: number;
  budgetedCost?: number;
  actualCost?: number;
  expectedResponse?: number;
  numSent?: number;
  numResponded?: number;
  numWon?: number;
  numLost?: number;
  description?: string;
  objective?: string;
  content?: string;
  currencyId?: string;
  assignedUserId?: string;
  members?: CampaignMember[];
  responseRate?: number;
  winRate?: number;
  roi?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface CampaignCreateRequest {
  name: string;
  campaignType?: string;
  status?: string;
  targetProductId?: string;
  startDate?: string;
  endDate?: string;
  expectedRevenue?: number;
  budgetedCost?: number;
  actualCost?: number;
  expectedResponse?: number;
  description?: string;
  objective?: string;
  content?: string;
  currencyId?: string;
  assignedUserId?: string;
}

export const CAMPAIGN_TYPES = [
  'Email',
  'Webinar',
  'Trade Show',
  'Print',
  'Social Media',
  'Telemarketing',
  'Direct Mail',
  'Online',
  'Other'
];

export const CAMPAIGN_STATUSES = [
  'Planning',
  'Active',
  'Inactive',
  'Complete',
  'Cancelled'
];

export const CAMPAIGN_MEMBER_STATUSES = [
  'Sent',
  'Responded',
  'Opted Out',
  'Bounced'
];


