export interface SearchResult {
  id?: string;
  entityType: string;
  entityId: string;
  title: string;
  description?: string;
  subtitle?: string;
  icon?: string;
  url?: string;
  relevanceScore?: number;
  metadata?: Record<string, any>;
}

export interface SearchResponse {
  query: string;
  totalResults: number;
  results: SearchResult[];
  resultsByType?: Record<string, number>;
  searchTimeMs?: number;
}


