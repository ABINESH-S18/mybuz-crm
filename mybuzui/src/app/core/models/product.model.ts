export interface Product {
  id?: string;
  name: string;
  productCode?: string;
  description?: string;
  category?: string;
  type?: string;
  unitPrice: number;
  costPrice?: number;
  currencyId?: string;
  quantityInStock?: number;
  reorderLevel?: number;
  taxable?: boolean;
  taxRate?: number;
  weight?: number;
  weightUnit?: string;
  manufacturer?: string;
  vendor?: string;
  status?: string;
  isActive?: boolean;
  imageUrl?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface ProductCreateRequest {
  name: string;
  productCode?: string;
  description?: string;
  category?: string;
  type?: string;
  unitPrice: number;
  costPrice?: number;
  currencyId?: string;
  quantityInStock?: number;
  reorderLevel?: number;
  taxable?: boolean;
  taxRate?: number;
  weight?: number;
  weightUnit?: string;
  manufacturer?: string;
  vendor?: string;
  status?: string;
  isActive?: boolean;
  imageUrl?: string;
}

export const PRODUCT_TYPES = [
  'Product',
  'Service',
  'Bundle'
];

export const PRODUCT_STATUSES = [
  'Active',
  'Inactive',
  'Discontinued'
];


