import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Integration, IntegrationLog, IntegrationCreateRequest } from '../models/integration.model';

@Injectable({
  providedIn: 'root'
})
export class IntegrationService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllIntegrations(search?: string, type?: string, provider?: string, activeOnly?: boolean): Observable<Integration[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (type) {
      params = params.set('type', type);
    }
    if (provider) {
      params = params.set('provider', provider);
    }
    if (activeOnly) {
      params = params.set('activeOnly', 'true');
    }
    return this.http.get<Integration[]>(`${this.apiUrl}${API_CONFIG.endpoints.integrations.list}`, { params });
  }

  getIntegrationById(id: string): Observable<Integration> {
    return this.http.get<Integration>(`${this.apiUrl}${API_CONFIG.endpoints.integrations.get}/${id}`);
  }

  getIntegrationLogs(id: string): Observable<IntegrationLog[]> {
    return this.http.get<IntegrationLog[]>(`${this.apiUrl}${API_CONFIG.endpoints.integrations.logs}/${id}/logs`);
  }

  createIntegration(integration: IntegrationCreateRequest): Observable<Integration> {
    return this.http.post<Integration>(`${this.apiUrl}${API_CONFIG.endpoints.integrations.create}`, integration);
  }

  updateIntegration(id: string, integration: Partial<Integration>): Observable<Integration> {
    return this.http.put<Integration>(`${this.apiUrl}${API_CONFIG.endpoints.integrations.update}/${id}`, integration);
  }

  deleteIntegration(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.integrations.delete}/${id}`);
  }

  testConnection(id: string): Observable<Integration> {
    return this.http.post<Integration>(`${this.apiUrl}${API_CONFIG.endpoints.integrations.test}/${id}/test`, {});
  }
}


