import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { SavedSearch, AdvancedSearchRequest } from '../models/advanced-search.model';

@Injectable({
  providedIn: 'root'
})
export class AdvancedSearchService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getSavedSearches(userId: string, entityType: string): Observable<SavedSearch[]> {
    return this.http.get<SavedSearch[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.advancedSearch.saved}/user/${userId}/entity/${entityType}`
    );
  }

  getSharedSearches(entityType: string): Observable<SavedSearch[]> {
    return this.http.get<SavedSearch[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.advancedSearch.saved}/shared/entity/${entityType}`
    );
  }

  getSavedSearchById(id: string): Observable<SavedSearch> {
    return this.http.get<SavedSearch>(
      `${this.apiUrl}${API_CONFIG.endpoints.advancedSearch.saved}/${id}`
    );
  }

  createSavedSearch(search: SavedSearch): Observable<SavedSearch> {
    return this.http.post<SavedSearch>(
      `${this.apiUrl}${API_CONFIG.endpoints.advancedSearch.saved}`,
      search
    );
  }

  updateSavedSearch(id: string, search: Partial<SavedSearch>): Observable<SavedSearch> {
    return this.http.put<SavedSearch>(
      `${this.apiUrl}${API_CONFIG.endpoints.advancedSearch.saved}/${id}`,
      search
    );
  }

  deleteSavedSearch(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.advancedSearch.saved}/${id}`
    );
  }

  validateSearchRequest(request: AdvancedSearchRequest): Observable<any> {
    return this.http.post(
      `${this.apiUrl}${API_CONFIG.endpoints.advancedSearch.validate}`,
      request
    );
  }
}


