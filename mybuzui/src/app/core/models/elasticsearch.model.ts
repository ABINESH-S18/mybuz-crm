export interface SearchRequest {
  query?: string;
  entityTypes?: string[];
  fields?: string[];
  filters?: { [key: string]: any };
  sortBy?: string;
  sortOrder?: 'asc' | 'desc';
  page?: number;
  size?: number;
  highlight?: boolean;
  facets?: string[];
}

export interface SearchResult {
  documents: SearchDocument[];
  totalHits: number;
  page: number;
  size: number;
  totalPages: number;
  facets?: { [key: string]: any };
  executionTimeMs?: number;
}

export interface SearchDocument {
  id: string;
  entityType: string;
  entityId: string;
  title: string;
  content?: string;
  ownerId?: string;
  ownerName?: string;
  teamId?: string;
  status?: string;
  createdAt?: string;
  updatedAt?: string;
  metadata?: { [key: string]: any };
  customFields?: { [key: string]: any };
  highlights?: { [key: string]: string[] };
}


