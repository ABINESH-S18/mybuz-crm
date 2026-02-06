export interface LeadProductInterest {
  id?: string;
  leadId?: string;
  productId: string;
  interestLevel?: 'High' | 'Medium' | 'Low';
  budgetRange?: string;
  purchaseTimeline?: 'Immediate' | '1-3 months' | '3-6 months' | '6-12 months' | 'Future';
  notes?: string;
  createdAt?: string;
  updatedAt?: string;
}

export const INTEREST_LEVELS = ['High', 'Medium', 'Low'] as const;
export const PURCHASE_TIMELINES = ['Immediate', '1-3 months', '3-6 months', '6-12 months', 'Future'] as const;


