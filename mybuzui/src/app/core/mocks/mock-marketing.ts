import { now, range, mockProducts } from './mock-base';

// Campaigns (25)
export const mockCampaigns: any[] = range(25).map((i) => {
  const product = mockProducts[i % mockProducts.length];
  return {
    id: `camp-${i + 1}`,
    name: `Campaign ${i + 1}`,
    status: ['Planning', 'Active', 'Complete'][i % 3],
    campaignType: ['Email', 'Webinar', 'Social Media', 'Direct Mail'][i % 4],
    budgetedCost: 5000 + i * 500,
    actualCost: 3000 + i * 400,
    startDate: now(),
    endDate: now(),
    expectedRevenue: 20000 + i * 1500,
    targetProductId: product.id,
    targetProductName: product.name
  };
});
