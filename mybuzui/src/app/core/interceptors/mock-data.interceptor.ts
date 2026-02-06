import { HttpInterceptorFn, HttpResponse } from '@angular/common/http';
import { of } from 'rxjs';
import { delay } from 'rxjs/operators';
import { API_CONFIG } from '../config/api.config';
import {
  mockAccounts,
  mockActivities,
  mockCampaigns,
  mockCases,
  mockContacts,
  mockDocuments,
  mockInvoices,
  mockLeads,
  mockOpportunities,
  mockOrders,
  mockPayments,
  mockPriceBooks,
  mockPriceBookEntries,
  mockProducts,
  mockQuotes,
  mockUsers,
  mockTerritories,
  mockForecasts,
  mockWorkflows,
  mockValidationRules,
  mockReports,
  mockAuditLogs,
  mockNotifications,
  mockEmails,
  mockScheduledReports,
  mockDashboards
} from '../mocks/mock-data';

const delayMs = 20;

const ok = <T>(body: T) => new HttpResponse({ status: 200, body });
const productNameById = (id?: string) => mockProducts.find(p => p.id === id)?.name;
const leadProductInterests: any[] = [];
const asArray = <T>(items: T[] | undefined | null) => Array.isArray(items) ? items : [];
const paginate = <T>(items: T[], pageParam: string | null, sizeParam: string | null) => {
  if (pageParam !== null && sizeParam !== null) {
    const page = Number(pageParam) || 0;
    const size = Number(sizeParam) || items.length;
    const start = page * size;
    return items.slice(start, start + size);
  }
  return items;
};

export const mockDataInterceptor: HttpInterceptorFn = (req, next) => {
  const baseUrl = API_CONFIG.baseUrl;
  let path: string | null = null;
  if (req.url.startsWith(baseUrl)) {
    path = req.url.replace(baseUrl, '');
  } else if (req.url.startsWith('/')) {
    path = req.url;
  }
  if (!path) {
    return next(req);
  }
  const cleanPath = path.split('?')[0];
  path = cleanPath;

  // Auth login and validate
  if (req.method === 'POST' && path === API_CONFIG.endpoints.auth.login) {
    const user = mockUsers[0];
    const body = {
      token: 'mock-token',
      tokenType: 'Bearer',
      userId: user.id,
      username: user.username,
      email: user.email,
      firstName: user.firstName,
      lastName: user.lastName,
      requiresTwoFactor: false
    };
    return simulate(ok(body));
  }
  if (req.method === 'POST' && path === API_CONFIG.endpoints.auth.validate) {
    const user = mockUsers[0];
    return simulate(ok({ valid: true, userId: user.id }));
  }

  // Products
  if (req.method === 'GET' && path === API_CONFIG.endpoints.products.list) {
    const search = req.params.get('search')?.toLowerCase();
    const category = req.params.get('category');
    const type = req.params.get('type');
    const status = req.params.get('status');
    const activeOnly = req.params.get('activeOnly') === 'true';
    const filtered = mockProducts.filter((p) => {
      const matchesSearch = !search
        || p.name.toLowerCase().includes(search)
        || (p.productCode ?? '').toLowerCase().includes(search);
      const matchesCategory = !category || p.category === category;
      const matchesType = !type || p.type === type;
      const matchesStatus = !status || p.status === status;
      const matchesActive = !activeOnly || p.isActive !== false && p.status !== 'Inactive';
      return matchesSearch && matchesCategory && matchesType && matchesStatus && matchesActive;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && path.startsWith(`${API_CONFIG.endpoints.products.get}/`)) {
    const id = path.split('/').pop();
    const product = mockProducts.find(p => p.id === id);
    return simulate(ok(product ?? null));
  }
  if (req.method === 'POST' && path === API_CONFIG.endpoints.products.create) {
    const body = (req.body as any) ?? {};
    const newItem = { ...body, id: `prod-${Date.now()}` };
    mockProducts.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && path.startsWith(`${API_CONFIG.endpoints.products.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockProducts.findIndex(p => p.id === id);
    if (idx >= 0) {
      mockProducts[idx] = { ...mockProducts[idx], ...body };
      return simulate(ok(mockProducts[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && path.startsWith(`${API_CONFIG.endpoints.products.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockProducts.findIndex(p => p.id === id);
    if (idx >= 0) {
      mockProducts.splice(idx, 1);
    }
    return simulate(ok(null));
  }

  // Price books
  if (req.method === 'GET' && path === API_CONFIG.endpoints.priceBooks.list) {
    return simulate(ok(mockPriceBooks));
  }
  if (req.method === 'GET' && path === API_CONFIG.endpoints.priceBooks.entries) {
    return simulate(ok(mockPriceBookEntries));
  }

  // Accounts
  if (req.method === 'GET' && path === API_CONFIG.endpoints.accounts.list) {
    const search = req.params.get('search')?.toLowerCase();
    const type = req.params.get('type');
    const rating = req.params.get('rating');
    const status = req.params.get('status');
    const filtered = mockAccounts.filter((acc) => {
      const matchesSearch = !search
        || acc.name.toLowerCase().includes(search)
        || (acc.industry ?? '').toLowerCase().includes(search);
      const matchesType = !type || acc.type === type;
      const matchesRating = !rating || acc.rating === rating;
      const matchesStatus = !status || acc.status === status;
      return matchesSearch && matchesType && matchesRating && matchesStatus;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && path.startsWith(`${API_CONFIG.endpoints.accounts.get}/`)) {
    const id = path.split('/').pop();
    const item = mockAccounts.find(a => a.id === id);
    return simulate(ok(item ?? null));
  }
  if (req.method === 'POST' && path === API_CONFIG.endpoints.accounts.create) {
    const body = (req.body as any) ?? {};
    const newItem = { ...body, id: `acc-${Date.now()}` };
    mockAccounts.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && path.startsWith(`${API_CONFIG.endpoints.accounts.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockAccounts.findIndex(a => a.id === id);
    if (idx >= 0) {
      mockAccounts[idx] = { ...mockAccounts[idx], ...body };
      return simulate(ok(mockAccounts[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && path.startsWith(`${API_CONFIG.endpoints.accounts.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockAccounts.findIndex(a => a.id === id);
    if (idx >= 0) {
      mockAccounts.splice(idx, 1);
    }
    return simulate(ok(null));
  }

  // Contacts
  if (req.method === 'GET' && cleanPath === API_CONFIG.endpoints.contacts.list) {
    const search = req.params.get('search')?.toLowerCase();
    const status = req.params.get('status');
    const accountId = req.params.get('accountId');
    const filtered = mockContacts.filter((c) => {
      const matchesSearch = !search
        || `${c.firstName ?? ''} ${c.lastName ?? ''}`.toLowerCase().includes(search)
        || (c.email ?? '').toLowerCase().includes(search);
      const matchesStatus = !status || c.status === status;
      const matchesAccount = !accountId || c.accountId === accountId;
      return matchesSearch && matchesStatus && matchesAccount;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && cleanPath.startsWith(`${API_CONFIG.endpoints.contacts.get}/`)) {
    const id = path.split('/').pop();
    const item = mockContacts.find(c => c.id === id);
    return simulate(ok(item ?? null));
  }
  if (req.method === 'POST' && cleanPath === API_CONFIG.endpoints.contacts.create) {
    const body = (req.body as any) ?? {};
    const newItem = { ...body, id: `con-${Date.now()}` };
    mockContacts.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && cleanPath.startsWith(`${API_CONFIG.endpoints.contacts.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockContacts.findIndex(c => c.id === id);
    if (idx >= 0) {
      mockContacts[idx] = { ...mockContacts[idx], ...body };
      return simulate(ok(mockContacts[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && cleanPath.startsWith(`${API_CONFIG.endpoints.contacts.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockContacts.findIndex(c => c.id === id);
    if (idx >= 0) {
      mockContacts.splice(idx, 1);
    }
    return simulate(ok(null));
  }

  // Leads
  if (req.method === 'GET' && cleanPath === API_CONFIG.endpoints.leads.list) {
    const search = req.params.get('search')?.toLowerCase();
    const status = req.params.get('status');
    const productId = req.params.get('productId');
    const leadSource = req.params.get('leadSource');
    const converted = req.params.get('converted');
    const filtered = mockLeads.filter((lead) => {
      const matchesSearch = !search
        || `${lead.firstName ?? ''} ${lead.lastName ?? ''}`.toLowerCase().includes(search)
        || lead.email?.toLowerCase().includes(search);
      const matchesStatus = !status || lead.status === status;
      const matchesProduct = !productId || lead.productId === productId;
      const matchesSource = !leadSource || lead.leadSource === leadSource;
      const matchesConverted = converted === null || converted === undefined ? true : String(lead.converted ?? false) === converted;
      return matchesSearch && matchesStatus && matchesProduct && matchesSource && matchesConverted;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && cleanPath.startsWith(`${API_CONFIG.endpoints.leads.get}/`)) {
    const id = path.split('/').pop();
    const lead = mockLeads.find(l => l.id === id);
    return simulate(ok(lead ?? null));
  }
  if (req.method === 'GET' && cleanPath.includes('/product-interests') && cleanPath.startsWith(`${API_CONFIG.endpoints.leads.get}/`)) {
    const leadId = path.split('/').slice(-2, -1)[0];
    const interests = leadProductInterests.filter(i => i.leadId === leadId);
    return simulate(ok(interests));
  }
  if (req.method === 'POST' && cleanPath === API_CONFIG.endpoints.leads.create) {
    const body = (req.body as any) ?? {};
    const newLead = {
      ...body,
      id: `lead-${Date.now()}`,
      productName: body.productId ? productNameById(body.productId) : undefined
    };
    mockLeads.push(newLead);
    return simulate(ok(newLead));
  }
  if (req.method === 'POST' && cleanPath.includes('/product-interests') && cleanPath.startsWith(`${API_CONFIG.endpoints.leads.get}/`)) {
    const leadId = path.split('/').slice(-2, -1)[0];
    const body = (req.body as any) ?? {};
    const newItem = {
      ...body,
      id: `lpi-${Date.now()}`,
      leadId,
      productName: body.productId ? productNameById(body.productId) : body.productName
    };
    leadProductInterests.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && cleanPath.startsWith(`${API_CONFIG.endpoints.leads.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockLeads.findIndex(l => l.id === id);
    if (idx >= 0) {
      mockLeads[idx] = {
        ...mockLeads[idx],
        ...body,
        productName: body.productId ? productNameById(body.productId) : mockLeads[idx].productName
      };
      return simulate(ok(mockLeads[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'PUT' && cleanPath.includes('/product-interests') && cleanPath.startsWith(`${API_CONFIG.endpoints.leads.get}/`)) {
    const segments = path.split('/');
    const leadId = segments[segments.length - 3];
    const interestId = segments[segments.length - 1];
    const body = (req.body as any) ?? {};
    const idx = leadProductInterests.findIndex(i => i.id === interestId && i.leadId === leadId);
    if (idx >= 0) {
      leadProductInterests[idx] = {
        ...leadProductInterests[idx],
        ...body,
        productName: body.productId ? productNameById(body.productId) : leadProductInterests[idx].productName
      };
      return simulate(ok(leadProductInterests[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && cleanPath.startsWith(`${API_CONFIG.endpoints.leads.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockLeads.findIndex(l => l.id === id);
    if (idx >= 0) {
      mockLeads.splice(idx, 1);
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && cleanPath.includes('/product-interests') && cleanPath.startsWith(`${API_CONFIG.endpoints.leads.get}/`)) {
    const interestId = path.split('/').pop();
    const idx = leadProductInterests.findIndex(i => i.id === interestId);
    if (idx >= 0) {
      leadProductInterests.splice(idx, 1);
    }
    return simulate(ok(null));
  }
  if (req.method === 'POST' && path.endsWith('/convert')) {
    const id = path.split('/').slice(-2, -1)[0];
    const idx = mockLeads.findIndex(l => l.id === id);
    if (idx >= 0) {
      mockLeads[idx] = { ...mockLeads[idx], converted: true, status: 'Converted', convertedDate: new Date().toISOString() };
      return simulate(ok(mockLeads[idx]));
    }
    return simulate(ok(null));
  }

  // Opportunities
  if (req.method === 'GET' && cleanPath === API_CONFIG.endpoints.opportunities.list) {
    const search = req.params.get('search')?.toLowerCase();
    const salesStage = req.params.get('salesStage');
    const filtered = mockOpportunities.filter((opp) => {
      const matchesSearch = !search
        || opp.name.toLowerCase().includes(search)
        || (opp.accountName ?? '').toLowerCase().includes(search);
      const matchesStage = !salesStage || opp.salesStage === salesStage;
      return matchesSearch && matchesStage;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && path === API_CONFIG.endpoints.opportunities.pipeline) {
    return simulate(ok(mockOpportunities));
  }
  if (req.method === 'GET' && cleanPath.startsWith(`${API_CONFIG.endpoints.opportunities.get}/`)) {
    const id = path.split('/').pop();
    const opp = mockOpportunities.find(o => o.id === id);
    return simulate(ok(opp ?? null));
  }
  if (req.method === 'POST' && cleanPath === API_CONFIG.endpoints.opportunities.create) {
    const body = (req.body as any) ?? {};
    const newItem = { ...body, id: `opp-${Date.now()}` };
    mockOpportunities.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && cleanPath.startsWith(`${API_CONFIG.endpoints.opportunities.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockOpportunities.findIndex(o => o.id === id);
    if (idx >= 0) {
      mockOpportunities[idx] = { ...mockOpportunities[idx], ...body };
      return simulate(ok(mockOpportunities[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && cleanPath.startsWith(`${API_CONFIG.endpoints.opportunities.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockOpportunities.findIndex(o => o.id === id);
    if (idx >= 0) {
      mockOpportunities.splice(idx, 1);
    }
    return simulate(ok(null));
  }

  // Payments
  if (req.method === 'GET' && cleanPath === API_CONFIG.endpoints.payments.list) {
    const invoiceId = req.params.get('invoiceId');
    const orderId = req.params.get('orderId');
    const accountId = req.params.get('accountId');
    const status = req.params.get('status');
    const startDate = req.params.get('startDate');
    const endDate = req.params.get('endDate');
    const filtered = mockPayments.filter((p) => {
      const matchesInvoice = !invoiceId || p.invoiceId === invoiceId;
      const matchesOrder = !orderId || p.orderId === orderId;
      const matchesAccount = !accountId || p.accountId === accountId;
      const matchesStatus = !status || p.status === status;
      const matchesStart = !startDate || new Date(p.paymentDate) >= new Date(startDate);
      const matchesEnd = !endDate || new Date(p.paymentDate) <= new Date(endDate);
      return matchesInvoice && matchesOrder && matchesAccount && matchesStatus && matchesStart && matchesEnd;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && cleanPath.startsWith(`${API_CONFIG.endpoints.payments.get}/`)) {
    const id = path.split('/').pop();
    const payment = mockPayments.find(p => p.id === id);
    return simulate(ok(payment ?? null));
  }
  if (req.method === 'POST' && cleanPath === API_CONFIG.endpoints.payments.create) {
    const body = (req.body as any) ?? {};
    const newItem = { ...body, id: `pay-${Date.now()}`, paymentDate: body.paymentDate ?? new Date().toISOString() };
    mockPayments.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && cleanPath.startsWith(`${API_CONFIG.endpoints.payments.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockPayments.findIndex(p => p.id === id);
    if (idx >= 0) {
      mockPayments[idx] = { ...mockPayments[idx], ...body };
      return simulate(ok(mockPayments[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && cleanPath.startsWith(`${API_CONFIG.endpoints.payments.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockPayments.findIndex(p => p.id === id);
    if (idx >= 0) {
      mockPayments.splice(idx, 1);
    }
    return simulate(ok(null));
  }

  // Activities
  if (req.method === 'GET' && path === API_CONFIG.endpoints.activities.list) {
    const search = req.params.get('search')?.toLowerCase();
    const byType = req.params.get('activityType');
    const status = req.params.get('status');
    const relatedModule = req.params.get('relatedModule');
    const filtered = mockActivities.filter((a) => {
      const matchesSearch = !search
        || (a.subject ?? '').toLowerCase().includes(search)
        || (a.relatedModule ?? '').toLowerCase().includes(search);
      const matchesType = !byType || a.activityType === byType;
      const matchesStatus = !status || a.status === status;
      const matchesRelated = !relatedModule || a.relatedModule === relatedModule;
      return matchesSearch && matchesType && matchesStatus && matchesRelated;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && path.startsWith(`${API_CONFIG.endpoints.activities.get}/`)) {
    const id = path.split('/').pop();
    const item = mockActivities.find(a => a.id === id);
    return simulate(ok(item ?? null));
  }
  if (req.method === 'POST' && path === API_CONFIG.endpoints.activities.create) {
    const body = (req.body as any) ?? {};
    const newItem = { ...body, id: `act-${Date.now()}`, dueDate: body.dueDate ?? new Date().toISOString() };
    mockActivities.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && path.startsWith(`${API_CONFIG.endpoints.activities.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockActivities.findIndex(a => a.id === id);
    if (idx >= 0) {
      mockActivities[idx] = { ...mockActivities[idx], ...body };
      return simulate(ok(mockActivities[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && path.startsWith(`${API_CONFIG.endpoints.activities.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockActivities.findIndex(a => a.id === id);
    if (idx >= 0) {
      mockActivities.splice(idx, 1);
    }
    return simulate(ok(null));
  }

  // Cases
  if (req.method === 'GET' && path === API_CONFIG.endpoints.cases.list) {
    const search = req.params.get('search')?.toLowerCase();
    const status = req.params.get('status');
    const priority = req.params.get('priority');
    const filtered = mockCases.filter((c) => {
      const matchesSearch = !search
        || c.caseNumber?.toLowerCase().includes(search)
        || (c.subject ?? '').toLowerCase().includes(search)
        || (c.accountName ?? '').toLowerCase().includes(search);
      const matchesStatus = !status || c.status === status;
      const matchesPriority = !priority || c.priority === priority;
      return matchesSearch && matchesStatus && matchesPriority;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && path.startsWith(`${API_CONFIG.endpoints.cases.get}/`)) {
    const id = path.split('/').pop();
    const item = mockCases.find(c => c.id === id);
    return simulate(ok(item ?? null));
  }
  if (req.method === 'POST' && path === API_CONFIG.endpoints.cases.create) {
    const body = (req.body as any) ?? {};
    const newItem = { ...body, id: `case-${Date.now()}`, caseNumber: body.caseNumber ?? `C-${Date.now()}` };
    mockCases.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && path.startsWith(`${API_CONFIG.endpoints.cases.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockCases.findIndex(c => c.id === id);
    if (idx >= 0) {
      mockCases[idx] = { ...mockCases[idx], ...body };
      return simulate(ok(mockCases[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && path.startsWith(`${API_CONFIG.endpoints.cases.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockCases.findIndex(c => c.id === id);
    if (idx >= 0) {
      mockCases.splice(idx, 1);
    }
    return simulate(ok(null));
  }

  // Campaigns
  if (req.method === 'GET' && path === API_CONFIG.endpoints.campaigns.list) {
    const search = req.params.get('search')?.toLowerCase();
    const status = req.params.get('status');
    const type = req.params.get('type');
    const productId = req.params.get('productId');
    const filtered = mockCampaigns.filter((campaign) => {
      const matchesSearch = !search || campaign.name.toLowerCase().includes(search);
      const matchesStatus = !status || campaign.status === status;
      const matchesType = !type || campaign.campaignType === type;
      const matchesProduct = !productId || campaign.targetProductId === productId;
      return matchesSearch && matchesStatus && matchesType && matchesProduct;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && path.startsWith(`${API_CONFIG.endpoints.campaigns.get}/`)) {
    const id = path.split('/').pop();
    const campaign = mockCampaigns.find(c => c.id === id);
    return simulate(ok(campaign ?? null));
  }
  if (req.method === 'GET' && path.includes('/members') && path.startsWith(`${API_CONFIG.endpoints.campaigns.get}/`)) {
    const campaignId = path.split('/').slice(-2, -1)[0];
    return simulate(ok([]));
  }
  if (req.method === 'GET' && path.includes('/products') && path.startsWith(`${API_CONFIG.endpoints.campaigns.get}/`)) {
    const campaignId = path.split('/').slice(-2, -1)[0];
    const items = mockProducts.slice(0, 3).map(p => ({ ...p, campaignId }));
    return simulate(ok(items));
  }
  if (req.method === 'POST' && path === API_CONFIG.endpoints.campaigns.create) {
    const body = (req.body as any) ?? {};
    const newCampaign = {
      ...body,
      id: `camp-${Date.now()}`,
      campaignType: body.campaignType,
      targetProductName: body.targetProductId ? productNameById(body.targetProductId) : undefined
    };
    mockCampaigns.push(newCampaign);
    return simulate(ok(newCampaign));
  }
  if (req.method === 'POST' && path.includes('/members') && path.startsWith(`${API_CONFIG.endpoints.campaigns.get}/`)) {
    const body = (req.body as any) ?? {};
    return simulate(ok({ ...body, id: `cam-mem-${Date.now()}` }));
  }
  if (req.method === 'POST' && path.includes('/products') && path.startsWith(`${API_CONFIG.endpoints.campaigns.get}/`)) {
    const body = (req.body as any) ?? {};
    return simulate(ok({ ...body, id: `cam-prod-${Date.now()}`, productName: body.productId ? productNameById(body.productId) : body.productName }));
  }
  if (req.method === 'PUT' && path.startsWith(`${API_CONFIG.endpoints.campaigns.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockCampaigns.findIndex(c => c.id === id);
    if (idx >= 0) {
      mockCampaigns[idx] = {
        ...mockCampaigns[idx],
        ...body,
        targetProductName: body.targetProductId ? productNameById(body.targetProductId) : mockCampaigns[idx].targetProductName
      };
      return simulate(ok(mockCampaigns[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'PUT' && path.includes('/products') && path.startsWith(`${API_CONFIG.endpoints.campaigns.get}/`)) {
    const body = (req.body as any) ?? {};
    return simulate(ok({ ...body }));
  }
  if (req.method === 'DELETE' && path.startsWith(`${API_CONFIG.endpoints.campaigns.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockCampaigns.findIndex(c => c.id === id);
    if (idx >= 0) {
      mockCampaigns.splice(idx, 1);
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && (path.includes('/members') || path.includes('/products')) && path.startsWith(`${API_CONFIG.endpoints.campaigns.get}/`)) {
    return simulate(ok(null));
  }

  // Quotes
  if (req.method === 'GET' && cleanPath === API_CONFIG.endpoints.quotes.list) {
    const search = req.params.get('search')?.toLowerCase();
    const status = req.params.get('status');
    const filtered = mockQuotes.filter((q) => {
      const matchesSearch = !search
        || q.quoteNumber?.toLowerCase().includes(search)
        || (q.accountName ?? '').toLowerCase().includes(search);
      const matchesStatus = !status || q.status === status;
      return matchesSearch && matchesStatus;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && cleanPath.startsWith(`${API_CONFIG.endpoints.quotes.get}/`)) {
    const id = path.split('/').pop();
    const quote = mockQuotes.find(q => q.id === id);
    return simulate(ok(quote ?? null));
  }
  if (req.method === 'POST' && cleanPath === API_CONFIG.endpoints.quotes.create) {
    const body = (req.body as any) ?? {};
    const newItem = { ...body, id: `quote-${Date.now()}`, quoteNumber: body.quoteNumber ?? `Q-${Date.now()}` };
    mockQuotes.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && cleanPath.startsWith(`${API_CONFIG.endpoints.quotes.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockQuotes.findIndex(q => q.id === id);
    if (idx >= 0) {
      mockQuotes[idx] = { ...mockQuotes[idx], ...body };
      return simulate(ok(mockQuotes[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && cleanPath.startsWith(`${API_CONFIG.endpoints.quotes.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockQuotes.findIndex(q => q.id === id);
    if (idx >= 0) {
      mockQuotes.splice(idx, 1);
    }
    return simulate(ok(null));
  }

  // Invoices
  if (req.method === 'GET' && cleanPath === API_CONFIG.endpoints.invoices.list) {
    const search = req.params.get('search')?.toLowerCase();
    const status = req.params.get('status');
    const filtered = mockInvoices.filter((inv) => {
      const matchesSearch = !search
        || inv.invoiceNumber?.toLowerCase().includes(search)
        || (inv.accountName ?? '').toLowerCase().includes(search);
      const matchesStatus = !status || inv.status === status;
      return matchesSearch && matchesStatus;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && cleanPath.startsWith(`${API_CONFIG.endpoints.invoices.get}/`)) {
    const id = path.split('/').pop();
    const inv = mockInvoices.find(i => i.id === id);
    return simulate(ok(inv ?? null));
  }
  if (req.method === 'POST' && cleanPath === API_CONFIG.endpoints.invoices.create) {
    const body = (req.body as any) ?? {};
    const newItem = { ...body, id: `inv-${Date.now()}`, invoiceNumber: body.invoiceNumber ?? `INV-${Date.now()}` };
    mockInvoices.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && cleanPath.startsWith(`${API_CONFIG.endpoints.invoices.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockInvoices.findIndex(i => i.id === id);
    if (idx >= 0) {
      mockInvoices[idx] = { ...mockInvoices[idx], ...body };
      return simulate(ok(mockInvoices[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'POST' && cleanPath.includes('/payments') && cleanPath.startsWith(`${API_CONFIG.endpoints.invoices.get}/`)) {
    const invoiceId = path.split('/').slice(-2, -1)[0];
    const body = (req.body as any) ?? {};
    const newPayment = { ...body, id: `pay-${Date.now()}`, invoiceId, paymentDate: body.paymentDate ?? new Date().toISOString() };
    mockPayments.push(newPayment);
    return simulate(ok(newPayment));
  }
  if (req.method === 'DELETE' && cleanPath.startsWith(`${API_CONFIG.endpoints.invoices.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockInvoices.findIndex(i => i.id === id);
    if (idx >= 0) {
      mockInvoices.splice(idx, 1);
    }
    return simulate(ok(null));
  }

  // Orders
  if (req.method === 'GET' && cleanPath === API_CONFIG.endpoints.orders.list) {
    const search = req.params.get('search')?.toLowerCase();
    const status = req.params.get('status');
    const accountId = req.params.get('accountId');
    const quoteId = req.params.get('quoteId');
    const filtered = mockOrders.filter((ord) => {
      const matchesSearch = !search
        || ord.orderNumber?.toLowerCase().includes(search)
        || (ord.accountName ?? '').toLowerCase().includes(search);
      const matchesStatus = !status || ord.status === status;
      const matchesAccount = !accountId || ord.accountId === accountId;
      const matchesQuote = !quoteId || ord.quoteId === quoteId;
      return matchesSearch && matchesStatus && matchesAccount && matchesQuote;
    });
    return simulate(ok(paginate(asArray(filtered), req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && cleanPath.startsWith(`${API_CONFIG.endpoints.orders.get}/`)) {
    const id = path.split('/').pop();
    const ord = mockOrders.find(o => o.id === id);
    return simulate(ok(ord ?? null));
  }
  if (req.method === 'POST' && cleanPath === API_CONFIG.endpoints.orders.create) {
    const body = (req.body as any) ?? {};
    const newItem = { ...body, id: `ord-${Date.now()}`, orderNumber: body.orderNumber ?? `SO-${Date.now()}` };
    mockOrders.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && cleanPath.startsWith(`${API_CONFIG.endpoints.orders.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockOrders.findIndex(o => o.id === id);
    if (idx >= 0) {
      mockOrders[idx] = { ...mockOrders[idx], ...body };
      return simulate(ok(mockOrders[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'PATCH' && cleanPath.endsWith('/status') && cleanPath.startsWith(API_CONFIG.endpoints.orders.update)) {
    const segments = path.split('/');
    const id = segments[segments.length - 2];
    const status = req.params.get('status');
    const idx = mockOrders.findIndex(o => o.id === id);
    if (idx >= 0 && status) {
      mockOrders[idx] = { ...mockOrders[idx], status };
      return simulate(ok(mockOrders[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'PATCH' && cleanPath.endsWith('/payment-status') && cleanPath.startsWith(API_CONFIG.endpoints.orders.update)) {
    const segments = path.split('/');
    const id = segments[segments.length - 2];
    const paymentStatus = req.params.get('paymentStatus');
    const idx = mockOrders.findIndex(o => o.id === id);
    if (idx >= 0 && paymentStatus) {
      mockOrders[idx] = { ...mockOrders[idx], paymentStatus };
      return simulate(ok(mockOrders[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'PATCH' && cleanPath.endsWith('/tracking') && cleanPath.startsWith(API_CONFIG.endpoints.orders.update)) {
    const segments = path.split('/');
    const id = segments[segments.length - 2];
    const trackingNumber = req.params.get('trackingNumber');
    const idx = mockOrders.findIndex(o => o.id === id);
    if (idx >= 0) {
      mockOrders[idx] = { ...mockOrders[idx], trackingNumber };
      return simulate(ok(mockOrders[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && cleanPath.startsWith(`${API_CONFIG.endpoints.orders.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockOrders.findIndex(o => o.id === id);
    if (idx >= 0) {
      mockOrders.splice(idx, 1);
    }
    return simulate(ok(null));
  }

  // Documents
  if (req.method === 'GET' && path === API_CONFIG.endpoints.documents.list) {
    const search = req.params.get('search')?.toLowerCase();
    const relatedModule = req.params.get('relatedModule');
    const relatedId = req.params.get('relatedId');
    const type = req.params.get('type');
    const filtered = mockDocuments.filter((d) => {
      const matchesSearch = !search
        || (d.name ?? '').toLowerCase().includes(search)
        || (d.type ?? '').toLowerCase().includes(search);
      const matchesModule = !relatedModule || d.relatedModule === relatedModule;
      const matchesRelated = !relatedId || d.relatedId === relatedId;
      const matchesType = !type || d.type === type;
      return matchesSearch && matchesModule && matchesRelated && matchesType;
    });
    return simulate(ok(paginate(filtered, req.params.get('page'), req.params.get('size'))));
  }
  if (req.method === 'GET' && path.startsWith(`${API_CONFIG.endpoints.documents.get}/`)) {
    const id = path.split('/').pop();
    const item = mockDocuments.find(d => d.id === id);
    return simulate(ok(item ?? null));
  }
  if (req.method === 'POST' && path === API_CONFIG.endpoints.documents.upload) {
    const body = (req.body as any) ?? {};
    const newItem = { ...body, id: `doc-${Date.now()}`, createdDate: body.createdDate ?? new Date().toISOString() };
    mockDocuments.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && path.startsWith(`${API_CONFIG.endpoints.documents.update}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockDocuments.findIndex(d => d.id === id);
    if (idx >= 0) {
      mockDocuments[idx] = { ...mockDocuments[idx], ...body };
      return simulate(ok(mockDocuments[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && path.startsWith(`${API_CONFIG.endpoints.documents.delete}/`)) {
    const id = path.split('/').pop();
    const idx = mockDocuments.findIndex(d => d.id === id);
    if (idx >= 0) {
      mockDocuments.splice(idx, 1);
    }
    return simulate(ok(null));
  }

  // Territories
  if (req.method === 'GET' && path === API_CONFIG.endpoints.territories.list) {
    return simulate(ok(mockTerritories));
  }

  // Sales forecasts
  if (req.method === 'GET' && path === API_CONFIG.endpoints.salesForecasts.list) {
    return simulate(ok(mockForecasts));
  }

  // Workflows
  if (req.method === 'GET' && path === API_CONFIG.endpoints.workflows.list) {
    return simulate(ok(mockWorkflows));
  }

  // Validation rules
  if (req.method === 'GET' && path === API_CONFIG.endpoints.validationRules.base) {
    return simulate(ok(mockValidationRules));
  }

  // Reports
  if (req.method === 'GET' && path === API_CONFIG.endpoints.reports.entity) {
    return simulate(ok(mockReports));
  }

  // Audit logs
  if (req.method === 'GET' && path === API_CONFIG.endpoints.audit.list) {
    return simulate(ok(mockAuditLogs));
  }

  // Notifications
  if (req.method === 'GET' && path === API_CONFIG.endpoints.notifications.list) {
    return simulate(ok(mockNotifications));
  }

  // Emails
  if (req.method === 'GET' && path === API_CONFIG.endpoints.emails.list) {
    return simulate(ok(mockEmails));
  }

  // Scheduled reports
  if (req.method === 'GET' && path === API_CONFIG.endpoints.scheduledReports.base) {
    return simulate(ok(mockScheduledReports));
  }
  if (req.method === 'GET' && path.startsWith(`${API_CONFIG.endpoints.scheduledReports.base}/`)) {
    const id = path.split('/').pop();
    const item = mockScheduledReports.find(r => r.id === id);
    return simulate(ok(item ?? null));
  }
  if (req.method === 'GET' && path.startsWith(`${API_CONFIG.endpoints.scheduledReports.user}/`)) {
    const userId = path.split('/').pop();
    const filtered = mockScheduledReports.filter(r => r.userId === userId);
    return simulate(ok(filtered));
  }
  if (req.method === 'GET' && path.startsWith(`${API_CONFIG.endpoints.scheduledReports.report}/`)) {
    const reportId = path.split('/').pop();
    const filtered = mockScheduledReports.filter(r => r.reportId === reportId);
    return simulate(ok(filtered));
  }
  if (req.method === 'POST' && path === API_CONFIG.endpoints.scheduledReports.base) {
    const body = (req.body as any) ?? {};
    const newItem = {
      ...body,
      id: `sr-${Date.now()}`
    };
    mockScheduledReports.push(newItem);
    return simulate(ok(newItem));
  }
  if (req.method === 'PUT' && path.startsWith(`${API_CONFIG.endpoints.scheduledReports.base}/`)) {
    const id = path.split('/').pop();
    const body = (req.body as any) ?? {};
    const idx = mockScheduledReports.findIndex(r => r.id === id);
    if (idx >= 0) {
      mockScheduledReports[idx] = { ...mockScheduledReports[idx], ...body };
      return simulate(ok(mockScheduledReports[idx]));
    }
    return simulate(ok(null));
  }
  if (req.method === 'DELETE' && path.startsWith(`${API_CONFIG.endpoints.scheduledReports.base}/`)) {
    const id = path.split('/').pop();
    const idx = mockScheduledReports.findIndex(r => r.id === id);
    if (idx >= 0) {
      mockScheduledReports.splice(idx, 1);
    }
    return simulate(ok(null));
  }
  if (req.method === 'POST' && path.endsWith('/toggle') && path.startsWith(API_CONFIG.endpoints.scheduledReports.base)) {
    const id = path.split('/').slice(-2, -1)[0];
    const idx = mockScheduledReports.findIndex(r => r.id === id);
    if (idx >= 0) {
      mockScheduledReports[idx] = {
        ...mockScheduledReports[idx],
        isActive: !mockScheduledReports[idx].isActive
      };
    }
    return simulate(ok(mockScheduledReports[idx] ?? null));
  }

  // Dashboards (default, user, base)
  if (req.method === 'GET' && path.startsWith(API_CONFIG.endpoints.dashboards.default)) {
    return simulate(ok(mockDashboards[0]));
  }
  if (req.method === 'GET' && path.startsWith(API_CONFIG.endpoints.dashboards.user)) {
    return simulate(ok(mockDashboards));
  }
  if (req.method === 'GET' && path.startsWith(API_CONFIG.endpoints.dashboards.shared)) {
    return simulate(ok(mockDashboards));
  }
  if (req.method === 'GET' && path === API_CONFIG.endpoints.dashboards.base) {
    return simulate(ok(mockDashboards));
  }
  if (req.method === 'GET' && path.startsWith(`${API_CONFIG.endpoints.dashboards.base}/`)) {
    const id = path.split('/').pop();
    const dash = mockDashboards.find(d => d.id === id);
    return simulate(ok(dash ?? mockDashboards[0]));
  }

  // Default passthrough for anything not mocked.
  return next(req);
};

function simulate<T>(response: HttpResponse<T>) {
  return of(response).pipe(delay(delayMs));
}


