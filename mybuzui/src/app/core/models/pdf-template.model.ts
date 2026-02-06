export interface PdfTemplate {
  id?: string;
  name: string;
  description?: string;
  moduleName: string;
  category?: string;
  headerTemplate?: string;
  bodyTemplate: string;
  footerTemplate?: string;
  cssStyles?: string;
  pageSize?: 'A4' | 'Letter' | 'Legal' | 'A3' | 'A5';
  orientation?: 'Portrait' | 'Landscape';
  margins?: string;
  variables?: string;
  isActive?: boolean;
  isSystem?: boolean;
  isDefault?: boolean;
  createdBy?: string;
  updatedBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface PdfGenerationRequest {
  templateId?: string;
  moduleName?: string;
  recordId?: string;
  data?: Record<string, any>;
  options?: Record<string, any>;
}

export const PDF_PAGE_SIZES = [
  'A4',
  'Letter',
  'Legal',
  'A3',
  'A5'
];

export const PDF_ORIENTATIONS = [
  'Portrait',
  'Landscape'
];

export const PDF_MODULES = [
  'Quote',
  'Invoice',
  'Contract',
  'Report'
];


