export interface ProductVariant {
  id?: string;
  productId?: string;
  variantCode?: string;
  variantName?: string;
  attributeValues?: string; // JSON string
  unitPrice?: number;
  costPrice?: number;
  quantityInStock?: number;
  reorderLevel?: number;
  weight?: number;
  imageUrl?: string;
  isDefault?: boolean;
  isActive?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface ProductBundle {
  id?: string;
  bundleProductId?: string;
  bundleProductName?: string;
  componentProductId: string;
  componentProductName?: string;
  componentVariantId?: string;
  quantity: number;
  unitPrice?: number;
  discountPercent?: number;
  isRequired?: boolean;
  sortOrder?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface InventoryMovement {
  id?: string;
  productId?: string;
  productName?: string;
  variantId?: string;
  variantName?: string;
  movementType: string; // In, Out, Adjustment, Transfer, Return
  quantity: number;
  quantityBefore?: number;
  quantityAfter?: number;
  referenceType?: string; // Order, Invoice, Purchase, Adjustment, Transfer
  referenceId?: string;
  referenceNumber?: string;
  warehouseId?: string;
  location?: string;
  notes?: string;
  createdAt?: string;
}

export interface ProductAttribute {
  id?: string;
  attributeName: string;
  attributeType: string; // Text, Number, Boolean, Date, Select, MultiSelect
  attributeValues?: string; // JSON array for Select/MultiSelect
  isRequired?: boolean;
  isVariantAttribute?: boolean;
  sortOrder?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface ProductRelationship {
  id?: string;
  productId?: string;
  productName?: string;
  relatedProductId: string;
  relatedProductName?: string;
  relationshipType: string; // Related, UpSell, CrossSell, Alternative, Accessory, Replacement
  sortOrder?: number;
  isActive?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export const MOVEMENT_TYPES = [
  'In',
  'Out',
  'Adjustment',
  'Transfer',
  'Return'
];

export const REFERENCE_TYPES = [
  'Order',
  'Invoice',
  'Purchase',
  'Adjustment',
  'Transfer'
];

export const ATTRIBUTE_TYPES = [
  'Text',
  'Number',
  'Boolean',
  'Date',
  'Select',
  'MultiSelect'
];

export const RELATIONSHIP_TYPES = [
  'Related',
  'UpSell',
  'CrossSell',
  'Alternative',
  'Accessory',
  'Replacement'
];


