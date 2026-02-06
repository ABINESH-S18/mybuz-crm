import { Product } from '../models/product.model';
import { PriceBook } from '../models/pricebook.model';
import { Payment } from '../models/payment.model';

export const now = () => new Date().toISOString();
export const range = (count: number) => Array.from({ length: count }, (_, i) => i);

const productTemplates: Omit<Product, 'id' | 'name' | 'productCode'>[] = [
  {
    description: 'All-in-one CRM platform license',
    unitPrice: 1200,
    quantityInStock: 50,
    reorderLevel: 10,
    status: 'Active',
    type: 'Product',
    category: 'CRM',
    currencyId: 'USD'
  },
  {
    description: 'Implementation and onboarding package',
    unitPrice: 5000,
    quantityInStock: 5,
    reorderLevel: 2,
    status: 'Active',
    type: 'Service',
    category: 'Professional Services',
    currencyId: 'USD'
  },
  {
    description: '24/7 premium support add-on',
    unitPrice: 300,
    quantityInStock: 999,
    reorderLevel: 0,
    status: 'Inactive',
    type: 'Service',
    category: 'Support',
    currencyId: 'USD'
  }
];

export const mockProducts: Product[] = range(25).map((i) => {
  const base = productTemplates[i % productTemplates.length];
  return {
    ...base,
    id: `prod-${1001 + i}`,
    name: `${['MyBuz CRM Suite', 'Onboarding Services', 'Premium Support'][i % 3]} ${i + 1}`,
    productCode: `${['CRM-SUITE', 'SERV-ONB', 'SUP-PREM'][i % 3]}-${i + 1}`,
    quantityInStock: (base.quantityInStock ?? 0) + i * 2
  };
});

export const mockPriceBooks: PriceBook[] = range(25).map((i) => ({
  id: `pb-${i + 1}`,
  name: `Price Book ${i + 1}`,
  description: `Regional price book ${i + 1}`,
  status: i % 5 === 0 ? 'Inactive' : 'Active',
  currencyId: i % 3 === 0 ? 'USD' : i % 3 === 1 ? 'EUR' : 'GBP',
  isDefault: i === 0
}));

export const mockPayments: Payment[] = range(25).map((i) => ({
  id: `pay-${i + 1}`,
  invoiceId: `inv-${i + 1}`,
  accountId: `acc-${(i % 25) + 1}`,
  amount: 500 + i * 50,
  currencyId: 'USD',
  paymentDate: now(),
  paymentMethod: i % 2 === 0 ? 'Credit Card' : 'Bank Transfer',
  status: i % 4 === 0 ? 'Completed' : i % 4 === 1 ? 'Processing' : 'Pending',
  referenceNumber: `PAY-REF-${(i + 1).toString().padStart(3, '0')}`
}));

export const mockPriceBookEntries: any[] = range(25).map((i) => ({
  id: `pbe-${i + 1}`,
  priceBookId: `pb-${(i % 25) + 1}`,
  productId: mockProducts[i % mockProducts.length].id,
  listPrice: mockProducts[i % mockProducts.length].unitPrice,
  unitPrice: mockProducts[i % mockProducts.length].unitPrice,
  currencyId: 'USD'
}));
