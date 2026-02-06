export interface Integration {
  id?: string;
  name: string;
  description?: string;
  integrationType: string;
  provider?: string;
  baseUrl?: string;
  apiKey?: string;
  apiSecret?: string;
  accessToken?: string;
  refreshToken?: string;
  tokenExpiresAt?: string;
  authType?: string;
  webhookUrl?: string;
  webhookSecret?: string;
  config?: string;
  status?: string;
  isActive?: boolean;
  lastSyncAt?: string;
  syncFrequency?: string;
  errorMessage?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface IntegrationLog {
  id?: string;
  integrationId: string;
  logType: string;
  direction?: string;
  endpoint?: string;
  method?: string;
  statusCode?: number;
  requestBody?: string;
  responseBody?: string;
  errorMessage?: string;
  durationMs?: number;
  createdAt?: string;
}

export interface IntegrationCreateRequest {
  name: string;
  description?: string;
  integrationType: string;
  provider?: string;
  baseUrl?: string;
  apiKey?: string;
  apiSecret?: string;
  accessToken?: string;
  refreshToken?: string;
  tokenExpiresAt?: string;
  authType?: string;
  webhookUrl?: string;
  webhookSecret?: string;
  config?: string;
  status?: string;
  isActive?: boolean;
  syncFrequency?: string;
}

export const INTEGRATION_TYPES = [
  'API',
  'Webhook',
  'OAuth',
  'REST',
  'SOAP',
  'GraphQL',
  'FTP',
  'SFTP',
  'Database',
  'Custom'
];

export const PROVIDERS = [
  'Salesforce',
  'HubSpot',
  'Zapier',
  'Microsoft Dynamics',
  'Oracle CRM',
  'SAP',
  'Mailchimp',
  'Stripe',
  'PayPal',
  'QuickBooks',
  'Xero',
  'Shopify',
  'WooCommerce',
  'Custom'
];

export const AUTH_TYPES = [
  'APIKey',
  'OAuth',
  'OAuth2',
  'Basic',
  'Bearer',
  'Digest',
  'Custom'
];

export const INTEGRATION_STATUSES = [
  'Pending',
  'Active',
  'Inactive',
  'Error',
  'Testing'
];

export const SYNC_FREQUENCIES = [
  'RealTime',
  'Hourly',
  'Daily',
  'Weekly',
  'Monthly',
  'Manual'
];

export const LOG_TYPES = [
  'Request',
  'Response',
  'Error',
  'Sync',
  'Webhook',
  'Test'
];


