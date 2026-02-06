export interface Document {
  id?: string;
  fileName?: string;
  originalFileName?: string;
  fileType?: string;
  fileSize?: number;
  filePath?: string;
  title?: string;
  description?: string;
  category?: string;
  relatedModule?: 'Account' | 'Contact' | 'Lead' | 'Opportunity' | 'Case' | 'Activity';
  relatedId?: string;
  version?: number;
  isLatestVersion?: boolean;
  parentDocumentId?: string;
  uploadedBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface DocumentUploadRequest {
  title?: string;
  description?: string;
  category?: string;
  relatedModule?: 'Account' | 'Contact' | 'Lead' | 'Opportunity' | 'Case' | 'Activity';
  relatedId?: string;
  uploadedBy?: string;
}

export const DOCUMENT_CATEGORIES = [
  'Contract',
  'Invoice',
  'Proposal',
  'Report',
  'Presentation',
  'Other'
];

export const DOCUMENT_RELATED_MODULES = [
  'Account',
  'Contact',
  'Lead',
  'Opportunity',
  'Case',
  'Activity'
];

export function formatFileSize(bytes?: number): string {
  if (!bytes) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
}


