import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { SlaDefinition, SlaTracking } from '../models/sla.model';

@Injectable({
  providedIn: 'root'
})
export class SlaService {
  private apiUrl = `${API_CONFIG.baseUrl}/sla`;

  constructor(private http: HttpClient) {}

  // SLA Definitions
  getAllSlaDefinitions(): Observable<SlaDefinition[]> {
    return this.http.get<SlaDefinition[]>(`${this.apiUrl}/definitions`);
  }

  getSlaDefinitionById(id: string): Observable<SlaDefinition> {
    return this.http.get<SlaDefinition>(`${this.apiUrl}/definitions/${id}`);
  }

  createSlaDefinition(definition: SlaDefinition): Observable<SlaDefinition> {
    return this.http.post<SlaDefinition>(`${this.apiUrl}/definitions`, definition);
  }

  updateSlaDefinition(id: string, definition: Partial<SlaDefinition>): Observable<SlaDefinition> {
    return this.http.put<SlaDefinition>(`${this.apiUrl}/definitions/${id}`, definition);
  }

  // SLA Tracking
  initializeTracking(
    entityId: string,
    entityType: string,
    priority?: string,
    caseType?: string
  ): Observable<SlaTracking> {
    let params = new HttpParams()
      .set('entityId', entityId)
      .set('entityType', entityType);
    if (priority) params = params.set('priority', priority);
    if (caseType) params = params.set('caseType', caseType);

    return this.http.post<SlaTracking>(`${this.apiUrl}/tracking/initialize`, null, { params });
  }

  getTracking(entityId: string, entityType: string): Observable<SlaTracking> {
    const params = new HttpParams().set('entityType', entityType);
    return this.http.get<SlaTracking>(`${this.apiUrl}/tracking/${entityId}`, { params });
  }

  updateFirstResponse(entityId: string, entityType: string, responseTime: string): Observable<void> {
    const params = new HttpParams()
      .set('entityType', entityType)
      .set('responseTime', responseTime);
    return this.http.post<void>(`${this.apiUrl}/tracking/${entityId}/first-response`, null, { params });
  }

  updateResolution(entityId: string, entityType: string, resolutionTime: string): Observable<void> {
    const params = new HttpParams()
      .set('entityType', entityType)
      .set('resolutionTime', resolutionTime);
    return this.http.post<void>(`${this.apiUrl}/tracking/${entityId}/resolution`, null, { params });
  }

  getBreachedSlas(entityType: string): Observable<SlaTracking[]> {
    const params = new HttpParams().set('entityType', entityType);
    return this.http.get<SlaTracking[]>(`${this.apiUrl}/tracking/breached`, { params });
  }

  getOverdueFirstResponse(entityType: string): Observable<SlaTracking[]> {
    const params = new HttpParams().set('entityType', entityType);
    return this.http.get<SlaTracking[]>(`${this.apiUrl}/tracking/overdue/first-response`, { params });
  }

  getOverdueResolution(entityType: string): Observable<SlaTracking[]> {
    const params = new HttpParams().set('entityType', entityType);
    return this.http.get<SlaTracking[]>(`${this.apiUrl}/tracking/overdue/resolution`, { params });
  }
}


