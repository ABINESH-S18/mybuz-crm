import { now, range, mockProducts } from './mock-base';

// Users (25)
export const mockUsers: any[] = range(25).map((i) => ({
  id: `user-${i + 1}`,
  username: `user${i + 1}`,
  email: `user${i + 1}@example.com`,
  firstName: `User${i + 1}`,
  lastName: 'Demo',
  roles: ['ADMIN'],
  status: 'Active'
}));

// Accounts (25)
export const mockAccounts: any[] = range(25).map((i) => ({
  id: `acc-${i + 1}`,
  name: `Account ${i + 1}`,
  industry: ['Technology', 'Manufacturing', 'Retail', 'Healthcare'][i % 4],
  rating: ['Hot', 'Warm', 'Cold'][i % 3],
  type: ['Customer', 'Prospect'][i % 2],
  phone: `555-${1000 + i}`,
  website: `https://account${i + 1}.example`,
  billingCity: ['San Francisco', 'Austin', 'New York', 'Berlin'][i % 4],
  billingCountry: ['USA', 'Germany', 'UK'][i % 3],
  ownerName: ['Alex Johnson', 'Jamie Lee', 'Priya Singh'][i % 3],
  status: i % 6 === 0 ? 'Inactive' : 'Active',
  createdDate: now()
}));

// Contacts (25)
export const mockContacts: any[] = range(25).map((i) => ({
  id: `con-${i + 1}`,
  firstName: `Contact${i + 1}`,
  lastName: `Lastname${i + 1}`,
  email: `contact${i + 1}@example.com`,
  phone: `555-${3000 + i}`,
  accountId: `acc-${(i % 25) + 1}`,
  title: ['VP Sales', 'IT Manager', 'CFO'][i % 3],
  status: 'Active'
}));

// Leads (25) with product link
export const mockLeads: any[] = range(25).map((i) => {
  const product = mockProducts[i % mockProducts.length];
  return {
    id: `lead-${i + 1}`,
    firstName: `Lead${i + 1}`,
    lastName: `Prospect${i + 1}`,
    company: `Prospect Co ${i + 1}`,
    email: `lead${i + 1}@example.com`,
    phone: `555-${4000 + i}`,
    status: ['New', 'Contacted', 'Qualified', 'Nurturing'][i % 4],
    leadSource: ['Web', 'Event', 'Email', 'Partner'][i % 4],
    rating: ['Hot', 'Warm', 'Cold'][i % 3],
    ownerName: ['Alex Johnson', 'Jamie Lee', 'Priya Singh'][i % 3],
    productId: product.id,
    productName: product.name
  };
});

// Opportunities (25)
export const mockOpportunities: any[] = range(25).map((i) => ({
  id: `opp-${i + 1}`,
  name: `Opportunity ${i + 1}`,
  accountName: `Account ${((i + 1) % 25) + 1}`,
  amount: 5000 + i * 1000,
  currency: 'USD',
  probability: 20 + (i % 5) * 15,
  salesStage: ['Qualification', 'Proposal', 'Negotiation', 'Closed Won', 'Closed Lost'][i % 5],
  closeDate: now(),
  ownerName: ['Alex Johnson', 'Jamie Lee', 'Priya Singh'][i % 3],
  type: ['New Business', 'Upsell'][i % 2]
}));

// Activities (25)
export const mockActivities: any[] = range(25).map((i) => ({
  id: `act-${i + 1}`,
  subject: ['Call', 'Meeting', 'Email'][i % 3] + ` ${i + 1}`,
  activityType: ['Call', 'Meeting', 'Task'][i % 3],
  status: ['Completed', 'In Progress', 'Open'][i % 3],
  priority: ['High', 'Medium', 'Low'][i % 3],
  dueDate: now(),
  relatedModule: ['Account', 'Opportunity', 'Lead'][i % 3],
  relatedId: `${['acc', 'opp', 'lead'][i % 3]}-${(i % 25) + 1}`,
  ownerName: ['Alex Johnson', 'Jamie Lee', 'Priya Singh'][i % 3]
}));

// Cases (25)
export const mockCases: any[] = range(25).map((i) => ({
  id: `case-${i + 1}`,
  caseNumber: `C-${1000 + i}`,
  subject: ['Login issue', 'Billing', 'Access Request', 'Bug'][i % 4] + ` ${i + 1}`,
  status: ['New', 'In Progress', 'Escalated', 'Closed'][i % 4],
  priority: ['P1', 'P2', 'P3'][i % 3],
  accountName: `Account ${((i + 1) % 25) + 1}`,
  contactName: `Contact${((i + 1) % 25) + 1}`,
  createdDate: now(),
  ownerName: 'Support Team'
}));

// Documents (25)
export const mockDocuments: any[] = range(25).map((i) => ({
  id: `doc-${i + 1}`,
  name: `Document-${i + 1}.pdf`,
  size: 100000 + i * 1000,
  type: 'PDF',
  uploadedBy: ['Alex Johnson', 'Jamie Lee'][i % 2],
  createdDate: now(),
  relatedModule: ['Account', 'Opportunity', 'Lead'][i % 3],
  relatedId: `${['acc', 'opp', 'lead'][i % 3]}-${(i % 25) + 1}`
}));
