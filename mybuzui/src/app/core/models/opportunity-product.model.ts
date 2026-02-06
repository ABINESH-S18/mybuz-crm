export interface OpportunityProduct {
  id?: string;
  opportunityId?: string;
  productId?: string;
  productName?: string;
  productCode?: string;
  description?: string;
  quantity: number;
  unitPrice: number;
  discountPercent?: number;
  discountAmount?: number;
  taxRate?: number;
  taxAmount?: number;
  lineTotal: number;
  sortOrder?: number;
  createdAt?: string;
  updatedAt?: string;
}


