export interface QuoteLineItem {
  id?: string;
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
}

export interface Quote {
  id?: string;
  quoteNumber?: string;
  subject?: string;
  description?: string;
  status?: string;
  validUntil?: string;
  quoteDate: string;
  expirationDate?: string;
  subtotal?: number;
  taxAmount?: number;
  discountAmount?: number;
  discountPercent?: number;
  totalAmount: number;
  currencyId?: string;
  terms?: string;
  billingAddress?: string;
  shippingAddress?: string;
  accountId?: string;
  contactId?: string;
  opportunityId?: string;
  assignedUserId?: string;
  lineItems?: QuoteLineItem[];
  createdAt?: string;
  updatedAt?: string;
}

export interface QuoteCreateRequest {
  subject?: string;
  description?: string;
  status?: string;
  validUntil?: string;
  quoteDate: string;
  expirationDate?: string;
  discountPercent?: number;
  currencyId?: string;
  terms?: string;
  billingAddress?: string;
  shippingAddress?: string;
  accountId?: string;
  contactId?: string;
  opportunityId?: string;
  assignedUserId?: string;
  lineItems?: QuoteLineItem[];
}

export const QUOTE_STATUSES = [
  'Draft',
  'Sent',
  'Approved',
  'Rejected',
  'Accepted',
  'Expired'
];


