export interface OrderLineItem {
  id?: string;
  productId?: string;
  productName?: string;
  quantity: number;
  unitPrice: number;
  discount?: number;
  lineTotal?: number;
}

export interface Order {
  id?: string;
  orderNumber?: string;
  status?: string;
  totalAmount?: number;
  subtotal?: number;
  taxAmount?: number;
  shippingAmount?: number;
  discountAmount?: number;
  accountId?: string;
  accountName?: string;
  contactId?: string;
  contactName?: string;
  quoteId?: string;
  quoteNumber?: string;
  invoiceId?: string;
  invoiceNumber?: string;
  shippingAddress?: string;
  billingAddress?: string;
  paymentStatus?: string;
  trackingNumber?: string;
  orderDate?: string;
  shippingDate?: string;
  deliveryDate?: string;
  notes?: string;
  assignedUserId?: string;
  assignedUserName?: string;
  lineItems?: OrderLineItem[];
  createdAt?: string;
  updatedAt?: string;
}

export interface OrderCreateRequest {
  accountId?: string;
  contactId?: string;
  quoteId?: string;
  shippingAddress?: string;
  billingAddress?: string;
  notes?: string;
  assignedUserId?: string;
  lineItems: OrderLineItemCreateRequest[];
}

export interface OrderLineItemCreateRequest {
  productId: string;
  quantity: number;
  unitPrice: number;
  discount?: number;
}

export const ORDER_STATUSES = [
  'Draft',
  'Pending',
  'Processing',
  'Shipped',
  'Delivered',
  'Cancelled',
  'Completed'
];

export const PAYMENT_STATUSES = [
  'Pending',
  'Partial',
  'Paid',
  'Overdue',
  'Cancelled'
];


