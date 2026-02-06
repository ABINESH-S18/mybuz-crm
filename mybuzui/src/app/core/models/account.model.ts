export interface Account {
  id?: string;
  name: string;
  accountType?: string;
  parentId?: string;
  billingAddressStreet?: string;
  billingAddressCity?: string;
  billingAddressState?: string;
  billingAddressPostalcode?: string;
  billingAddressCountry?: string;
  shippingAddressStreet?: string;
  shippingAddressCity?: string;
  shippingAddressState?: string;
  shippingAddressPostalcode?: string;
  shippingAddressCountry?: string;
  phoneOffice?: string;
  phoneAlternate?: string;
  website?: string;
  email1?: string;
  email2?: string;
  description?: string;
  industry?: string;
  annualRevenue?: number;
  employees?: number;
  sicCode?: string;
  tickerSymbol?: string;
  ownership?: string;
  rating?: string;
  assignedUserId?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface AccountCreateRequest {
  name: string;
  accountType?: string;
  parentId?: string;
  billingAddressStreet?: string;
  billingAddressCity?: string;
  billingAddressState?: string;
  billingAddressPostalcode?: string;
  billingAddressCountry?: string;
  shippingAddressStreet?: string;
  shippingAddressCity?: string;
  shippingAddressState?: string;
  shippingAddressPostalcode?: string;
  shippingAddressCountry?: string;
  phoneOffice?: string;
  phoneAlternate?: string;
  website?: string;
  email1?: string;
  email2?: string;
  description?: string;
  industry?: string;
  annualRevenue?: number;
  employees?: number;
  sicCode?: string;
  tickerSymbol?: string;
  ownership?: string;
  rating?: string;
  assignedUserId?: string;
}


