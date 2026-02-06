export interface InvoiceLineItem {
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

export interface Payment {
  id?: string;
  invoiceId?: string;
  paymentNumber?: string;
  amount: number;
  paymentDate: string;
  paymentMethod?: string;
  referenceNumber?: string;
  notes?: string;
  createdAt?: string;
}

export interface Invoice {
  id?: string;
  invoiceNumber?: string;
  subject?: string;
  description?: string;
  status?: string;
  invoiceDate: string;
  dueDate?: string;
  subtotal?: number;
  taxAmount?: number;
  discountAmount?: number;
  discountPercent?: number;
  totalAmount: number;
  paidAmount?: number;
  balanceDue?: number;
  currencyId?: string;
  terms?: string;
  billingAddress?: string;
  shippingAddress?: string;
  accountId?: string;
  contactId?: string;
  opportunityId?: string;
  quoteId?: string;
  assignedUserId?: string;
  lineItems?: InvoiceLineItem[];
  payments?: Payment[];
  createdAt?: string;
  updatedAt?: string;
}

export interface InvoiceCreateRequest {
  subject?: string;
  description?: string;
  status?: string;
  invoiceDate: string;
  dueDate?: string;
  discountPercent?: number;
  currencyId?: string;
  terms?: string;
  billingAddress?: string;
  shippingAddress?: string;
  accountId?: string;
  contactId?: string;
  opportunityId?: string;
  quoteId?: string;
  assignedUserId?: string;
  lineItems?: InvoiceLineItem[];
}

export const INVOICE_STATUSES = [
  'Draft',
  'Sent',
  'Paid',
  'Partially Paid',
  'Overdue',
  'Cancelled'
];

export const PAYMENT_METHODS = [
  'Cash',
  'Check',
  'Credit Card',
  'Bank Transfer',
  'PayPal',
  'Other'
];


