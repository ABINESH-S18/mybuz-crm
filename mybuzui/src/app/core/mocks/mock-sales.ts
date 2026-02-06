import { now, range } from './mock-base';

// Quotes (25)
export const mockQuotes: any[] = range(25).map((i) => ({
  id: `quote-${i + 1}`,
  quoteNumber: `Q-${1000 + i}`,
  accountName: `Account ${((i + 1) % 25) + 1}`,
  status: ['Draft', 'Sent', 'Accepted'][i % 3],
  totalAmount: 5000 + i * 750,
  currency: 'USD',
  validUntil: now()
}));

// Invoices (25)
export const mockInvoices: any[] = range(25).map((i) => ({
  id: `inv-${i + 1}`,
  invoiceNumber: `INV-${1000 + i}`,
  accountName: `Account ${((i + 1) % 25) + 1}`,
  status: ['Draft', 'Sent', 'Paid'][i % 3],
  totalAmount: 4000 + i * 600,
  currency: 'USD',
  dueDate: now()
}));

// Orders (25)
export const mockOrders: any[] = range(25).map((i) => ({
  id: `ord-${i + 1}`,
  orderNumber: `SO-${1000 + i}`,
  accountName: `Account ${((i + 1) % 25) + 1}`,
  status: ['Pending', 'Processing', 'Shipped'][i % 3],
  paymentStatus: ['Pending', 'Partial', 'Paid'][i % 3],
  totalAmount: 3000 + i * 550,
  currency: 'USD',
  orderDate: now()
}));
