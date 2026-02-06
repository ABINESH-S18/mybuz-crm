export interface DuplicateRule {
  id?: string;
  moduleName: string;
  ruleName: string;
  description?: string;
  matchFields?: string;
  matchType?: 'Exact' | 'Fuzzy' | 'Similarity';
  similarityThreshold?: number;
  isActive?: boolean;
  isSystem?: boolean;
  createdBy?: string;
  updatedBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface DuplicateRecord {
  id?: string;
  moduleName: string;
  primaryRecordId: string;
  duplicateRecordId: string;
  ruleId?: string;
  similarityScore?: number;
  matchFields?: string;
  status?: 'Pending' | 'Merged' | 'Ignored' | 'NotDuplicate';
  mergedInto?: string;
  detectedBy?: string;
  resolvedBy?: string;
  detectedAt?: string;
  resolvedAt?: string;
  createdAt?: string;
  updatedAt?: string;
  primaryRecord?: any;
  duplicateRecord?: any;
}

export interface DuplicateCheckRequest {
  moduleName: string;
  recordId?: string;
  recordData: Record<string, any>;
}

export interface DuplicateSuggestion {
  recordId: string;
  record: any;
  similarityScore: number;
  matchedFields: string[];
  ruleId?: string;
  ruleName?: string;
}

export interface DuplicateCheckResponse {
  hasDuplicates: boolean;
  suggestions: DuplicateSuggestion[];
  totalMatches: number;
}

export const DUPLICATE_STATUSES = [
  'Pending',
  'Merged',
  'Ignored',
  'NotDuplicate'
];

export const MATCH_TYPES = [
  'Exact',
  'Fuzzy',
  'Similarity'
];


