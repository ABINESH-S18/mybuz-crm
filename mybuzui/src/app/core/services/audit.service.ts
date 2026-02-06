import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { AuditLog, AuditLogPage } from '../models/audit-log.model';

@Injectable({
  providedIn: 'root'
})
export class AuditService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllAuditLogs(
    page: number = 0,
    size: number = 20,
    sortBy: string = 'createdAt',
    sortDir: string = 'DESC',
    filters?: {
      entityType?: string;
      entityId?: string;
      userId?: string;
      action?: string;
      status?: string;
      startDate?: string;
      endDate?: string;
    }
  ): Observable<AuditLogPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sortBy', sortBy)
      .set('sortDir', sortDir);
    
    if (filters) {
      if (filters.entityType) params = params.set('entityType', filters.entityType);
      if (filters.entityId) params = params.set('entityId', filters.entityId);
      if (filters.userId) params = params.set('userId', filters.userId);
      if (filters.action) params = params.set('action', filters.action);
      if (filters.status) params = params.set('status', filters.status);
      if (filters.startDate) params = params.set('startDate', filters.startDate);
      if (filters.endDate) params = params.set('endDate', filters.endDate);
    }
    
    return this.http.get<AuditLogPage>(`${this.apiUrl}${API_CONFIG.endpoints.audit.list}`, { params });
  }

  getAuditLogsByEntity(entityType: string, entityId: string, page: number = 0, size: number = 20): Observable<AuditLogPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.http.get<AuditLogPage>(`${this.apiUrl}${API_CONFIG.endpoints.audit.entity}/${entityType}/${entityId}`, { params });
  }

  getAuditLogsByUser(userId: string, page: number = 0, size: number = 20): Observable<AuditLogPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.http.get<AuditLogPage>(`${this.apiUrl}${API_CONFIG.endpoints.audit.user}/${userId}`, { params });
  }

  getAuditLogsByAction(action: string, page: number = 0, size: number = 20): Observable<AuditLogPage> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.http.get<AuditLogPage>(`${this.apiUrl}${API_CONFIG.endpoints.audit.action}/${action}`, { params });
  }

  getEntityTypes(): Observable<string[]> {
    return this.http.get<string[]>(`${this.apiUrl}${API_CONFIG.endpoints.audit.entityTypes}`);
  }

  getActions(): Observable<string[]> {
    return this.http.get<string[]>(`${this.apiUrl}${API_CONFIG.endpoints.audit.actions}`);
  }

  getEntityAuditCount(entityType: string, entityId: string): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}${API_CONFIG.endpoints.audit.count}/${entityType}/${entityId}/count`);
  }

  createAuditLog(auditLog: AuditLog): Observable<AuditLog> {
    return this.http.post<AuditLog>(`${this.apiUrl}${API_CONFIG.endpoints.audit.create}`, auditLog);
  }
}


