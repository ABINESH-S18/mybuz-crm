export interface PriceBookEntry {
  id?: string;
  priceBookId?: string;
  productId: string;
  productName?: string;
  listPrice?: number;
  unitPrice: number;
  discountPercent?: number;
  minQuantity?: number;
  maxQuantity?: number;
  validFrom?: string;
  validTo?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface PriceBook {
  id?: string;
  name: string;
  description?: string;
  status?: string;
  isDefault?: boolean;
  validFrom?: string;
  validTo?: string;
  currencyId?: string;
  accountId?: string;
  accountName?: string;
  territoryId?: string;
  territoryName?: string;
  entries?: PriceBookEntry[];
  createdAt?: string;
  updatedAt?: string;
}

export interface ProductPriceRequest {
  productId: string;
  quantity: number;
  accountId?: string;
  territoryId?: string;
  currencyId?: string;
}

export interface ProductPriceResponse {
  productId: string;
  productName?: string;
  priceBookId?: string;
  priceBookName?: string;
  unitPrice: number;
  listPrice?: number;
  discountPercent?: number;
  finalPrice: number;
  currencyId?: string;
}

export const PRICE_BOOK_STATUSES = [
  'Active',
  'Inactive',
  'Expired'
];


