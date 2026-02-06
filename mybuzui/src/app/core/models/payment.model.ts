export interface Payment {
  id?: string;
  paymentNumber?: string;
  invoiceId?: string;
  invoiceNumber?: string;
  orderId?: string;
  orderNumber?: string;
  accountId?: string;
  accountName?: string;
  contactId?: string;
  contactName?: string;
  amount: number;
  currencyId?: string;
  paymentDate: string;
  paymentMethod?: string;
  paymentType?: string;
  status?: string;
  referenceNumber?: string;
  bankName?: string;
  checkNumber?: string;
  creditCardLast4?: string;
  creditCardType?: string;
  transactionId?: string;
  notes?: string;
  assignedUserId?: string;
  assignedUserName?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface PaymentCreateRequest {
  invoiceId: string;
  orderId?: string;
  accountId?: string;
  contactId?: string;
  amount: number;
  currencyId?: string;
  paymentDate: string;
  paymentMethod: string;
  paymentType?: string;
  referenceNumber?: string;
  bankName?: string;
  checkNumber?: string;
  creditCardLast4?: string;
  creditCardType?: string;
  transactionId?: string;
  notes?: string;
  assignedUserId?: string;
}

export interface PaymentSummary {
  startDate: string;
  endDate: string;
  totalPayments: number;
  totalPending: number;
  totalCompleted: number;
  totalFailed: number;
  totalRefunded: number;
  paymentCount: number;
  paymentsByMethod?: { [key: string]: number };
  paymentsByStatus?: { [key: string]: number };
}

export const PAYMENT_METHODS = [
  'Cash',
  'Check',
  'Credit Card',
  'Bank Transfer',
  'PayPal',
  'Wire Transfer',
  'Other'
];

export const PAYMENT_TYPES = [
  'Full',
  'Partial',
  'Refund',
  'Deposit'
];

export const PAYMENT_STATUSES = [
  'Pending',
  'Processing',
  'Completed',
  'Failed',
  'Refunded',
  'Cancelled'
];


