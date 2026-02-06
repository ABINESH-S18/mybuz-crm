export interface Email {
  id?: string;
  subject: string;
  body?: string;
  fromAddress: string;
  toAddresses?: string[];
  ccAddresses?: string[];
  bccAddresses?: string[];
  replyTo?: string;
  emailType?: 'Inbound' | 'Outbound';
  status?: string;
  priority?: string;
  isRead?: boolean;
  isStarred?: boolean;
  isImportant?: boolean;
  sentDate?: string;
  receivedDate?: string;
  relatedModule?: 'Account' | 'Contact' | 'Lead' | 'Opportunity' | 'Case' | 'Activity';
  relatedId?: string;
  threadId?: string;
  parentEmailId?: string;
  attachments?: string[];
  sentBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface EmailCreateRequest {
  subject: string;
  body?: string;
  fromAddress?: string;
  toAddresses: string[];
  ccAddresses?: string[];
  bccAddresses?: string[];
  replyTo?: string;
  priority?: string;
  relatedModule?: 'Account' | 'Contact' | 'Lead' | 'Opportunity' | 'Case' | 'Activity';
  relatedId?: string;
  parentEmailId?: string;
  attachments?: string[];
  sentBy?: string;
}

export const EMAIL_STATUSES = [
  'Draft',
  'Sent',
  'Received',
  'Failed',
  'Archived'
];

export const EMAIL_PRIORITIES = [
  'High',
  'Normal',
  'Low'
];

export interface EmailTemplate {
  id?: string;
  name: string;
  subject?: string;
  body?: string;
  category?: string;
  description?: string;
  isActive?: boolean;
  isSystem?: boolean;
  language?: string;
  variables?: string;
  relatedModule?: string;
  createdBy?: string;
  updatedBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface EmailTemplateCreateRequest {
  name: string;
  subject?: string;
  body?: string;
  category?: string;
  description?: string;
  isActive?: boolean;
  language?: string;
  variables?: string;
  relatedModule?: string;
}

export interface TemplatePreview {
  subject: string;
  body: string;
  variables?: Record<string, string>;
}

export const EMAIL_TEMPLATE_CATEGORIES = [
  'General',
  'Sales',
  'Support',
  'Marketing',
  'Follow-up',
  'Welcome',
  'Notification'
];


