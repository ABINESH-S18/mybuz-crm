import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { SearchResponse } from '../models/search.model';

@Injectable({
  providedIn: 'root'
})
export class SearchService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  search(query: string, entityTypes?: string[], limit?: number): Observable<SearchResponse> {
    let params = new HttpParams().set('q', query);
    if (entityTypes && entityTypes.length > 0) {
      entityTypes.forEach(type => {
        params = params.append('entityType', type);
      });
    }
    if (limit) {
      params = params.set('limit', limit.toString());
    }
    return this.http.get<SearchResponse>(`${this.apiUrl}${API_CONFIG.endpoints.search.search}`, { params });
  }

  quickSearch(query: string, limit: number = 10): Observable<SearchResponse> {
    let params = new HttpParams()
      .set('q', query)
      .set('limit', limit.toString());
    return this.http.get<SearchResponse>(`${this.apiUrl}${API_CONFIG.endpoints.search.quick}`, { params });
  }
}


