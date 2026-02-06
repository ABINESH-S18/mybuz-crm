import { Dashboard, WidgetType } from '../models/dashboard.model';
import { now, range } from './mock-base';

// Dashboards (25 lightweight dashboards reusing a common widget set)
const baseWidgets = [
  {
    id: 'w-metric',
    widgetType: WidgetType.METRIC,
    widgetTitle: 'ARR',
    positionX: 0,
    positionY: 0,
    width: 3,
    height: 1,
    data: { value: '$1.24M', label: 'Annual Recurring Revenue', change: 8.4 }
  }
];

export const mockDashboards: Dashboard[] = range(25).map((i) => ({
  id: `dash-${i + 1}`,
  dashboardName: `Dashboard ${i + 1}`,
  description: 'Auto-generated dashboard mock',
  layoutConfig: JSON.stringify({ columns: 12, rowHeight: 120, margin: [10, 10] }),
  widgetConfigs: '[]',
  isDefault: i === 0,
  widgets: baseWidgets.map((w) => ({ ...w, id: `${w.id}-${i + 1}`, widgetTitle: `${w.widgetTitle} ${i + 1}` }))
}));

// Territories (25)
export const mockTerritories: any[] = range(25).map((i) => ({
  id: `ter-${i + 1}`,
  name: `Territory ${i + 1}`,
  code: `T${i + 1}`,
  parentId: i >= 5 ? `ter-${Math.floor(i / 5)}` : null,
  managerName: ['Alex Johnson', 'Jamie Lee', 'Priya Singh'][i % 3],
  status: i % 7 === 0 ? 'Inactive' : 'Active'
}));

// Sales forecasts (25)
export const mockForecasts: any[] = range(25).map((i) => ({
  id: `fc-${i + 1}`,
  name: `Forecast ${i + 1}`,
  forecastType: ['Quarterly', 'Monthly'][i % 2],
  status: ['Draft', 'Approved'][i % 2],
  totalAmount: 80000 + i * 2500,
  probability: 40 + (i % 5) * 10,
  period: `Q${(i % 4) + 1} 2025`,
  ownerName: ['Alex Johnson', 'Jamie Lee', 'Priya Singh'][i % 3]
}));

// Workflows (25)
export const mockWorkflows: any[] = range(25).map((i) => ({
  id: `wf-${i + 1}`,
  name: `Workflow ${i + 1}`,
  status: i % 6 === 0 ? 'Inactive' : 'Active',
  version: 1 + (i % 4),
  updatedAt: now()
}));

// Validation rules (25)
export const mockValidationRules: any[] = range(25).map((i) => ({
  id: `vr-${i + 1}`,
  name: `Validation Rule ${i + 1}`,
  module: ['Lead', 'Opportunity', 'Account'][i % 3],
  severity: ['Low', 'Medium', 'High'][i % 3],
  active: i % 5 !== 0
}));

// Reports (25)
export const mockReports: any[] = range(25).map((i) => ({
  id: `rep-${i + 1}`,
  name: `Report ${i + 1}`,
  category: ['Sales', 'Service', 'Marketing'][i % 3],
  owner: ['Alex Johnson', 'Jamie Lee'][i % 2],
  updatedAt: now()
}));

// Audit logs (25)
export const mockAuditLogs: any[] = range(25).map((i) => ({
  id: `audit-${i + 1}`,
  action: ['CREATE', 'UPDATE', 'DELETE'][i % 3],
  status: ['SUCCESS', 'ERROR'][i % 2],
  entity: ['Account', 'Contact', 'Lead', 'Opportunity'][i % 4],
  entityId: `${['acc', 'con', 'lead', 'opp'][i % 4]}-${(i % 25) + 1}`,
  user: ['Alex Johnson', 'Jamie Lee', 'Priya Singh'][i % 3],
  timestamp: now()
}));

// Notifications (25)
export const mockNotifications: any[] = range(25).map((i) => ({
  id: `not-${i + 1}`,
  title: `Notification ${i + 1}`,
  type: ['Success', 'Warning', 'Info'][i % 3],
  createdAt: now(),
  read: i % 4 === 0
}));

// Emails (25)
export const mockEmails: any[] = range(25).map((i) => ({
  id: `email-${i + 1}`,
  subject: `Email Subject ${i + 1}`,
  from: `sender${i + 1}@example.com`,
  to: [`recipient${i + 1}@example.com`],
  status: ['Sent', 'Draft'][i % 2],
  sentAt: i % 2 === 0 ? now() : null
}));

// Scheduled reports (25)
export const mockScheduledReports: any[] = range(25).map((i) => ({
  id: `sr-${i + 1}`,
  name: `Scheduled Report ${i + 1}`,
  schedule: '0 8 * * MON',
  status: i % 6 === 0 ? 'Paused' : 'Active',
  lastRun: now()
}));
