import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { SearchRequest, SearchResult, SearchDocument } from '../models/elasticsearch.model';

@Injectable({
  providedIn: 'root'
})
export class ElasticsearchService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  indexDocument(document: SearchDocument): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.elasticsearch.index}`,
      document
    );
  }

  indexDocuments(documents: SearchDocument[]): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.elasticsearch.bulk}`,
      documents
    );
  }

  deleteDocument(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.elasticsearch.index}/${id}`
    );
  }

  deleteDocumentsByEntity(entityType: string, entityId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.elasticsearch.entity}/${entityType}/${entityId}`
    );
  }

  search(request: SearchRequest): Observable<SearchResult> {
    return this.http.post<SearchResult>(
      `${this.apiUrl}${API_CONFIG.endpoints.elasticsearch.search}`,
      request
    );
  }

  getSuggestions(query: string, entityType?: string, limit: number = 10): Observable<string[]> {
    let params = new HttpParams()
      .set('query', query)
      .set('limit', limit.toString());
    if (entityType) {
      params = params.set('entityType', entityType);
    }
    
    return this.http.get<string[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.elasticsearch.suggestions}`,
      { params }
    );
  }
}


