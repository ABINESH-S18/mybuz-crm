export interface ConvertQuoteToOrderRequest {
  quoteId: string;
  shippingMethod?: string;
  paymentMethod?: string;
  customFields?: { [key: string]: any };
}

export interface ConvertOrderToInvoiceRequest {
  orderId: string;
  paymentTerms?: string;
  customFields?: { [key: string]: any };
}

export interface ConversionResponse {
  success: boolean;
  message: string;
  orderId?: string;
  invoiceId?: string;
}

export interface QuoteToCashWorkflow {
  id?: string;
  quoteId: string;
  quoteNumber?: string;
  orderId?: string;
  orderNumber?: string;
  invoiceId?: string;
  invoiceNumber?: string;
  status: string; // Quote, Order, Invoice
  conversionDate?: string;
  convertedBy?: string;
  notes?: string;
  createdAt?: string;
  updatedAt?: string;
}


