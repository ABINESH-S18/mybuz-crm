import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Dashboard } from '../models/dashboard.model';

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const userId = localStorage.getItem('userId') || '';
    return new HttpHeaders().set('X-User-Id', userId);
  }

  getUserDashboards(userId: string): Observable<Dashboard[]> {
    return this.http.get<Dashboard[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.dashboards.user}/${userId}`,
      { headers: this.getHeaders() }
    );
  }

  getSharedDashboards(): Observable<Dashboard[]> {
    return this.http.get<Dashboard[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.dashboards.shared}`
    );
  }

  getDefaultDashboard(userId: string): Observable<Dashboard> {
    return this.http.get<Dashboard>(
      `${this.apiUrl}${API_CONFIG.endpoints.dashboards.default}/${userId}`,
      { headers: this.getHeaders() }
    );
  }

  getDashboardById(id: string): Observable<Dashboard> {
    return this.http.get<Dashboard>(
      `${this.apiUrl}${API_CONFIG.endpoints.dashboards.base}/${id}`,
      { headers: this.getHeaders() }
    );
  }

  createDashboard(dashboard: Dashboard): Observable<Dashboard> {
    return this.http.post<Dashboard>(
      `${this.apiUrl}${API_CONFIG.endpoints.dashboards.base}`,
      dashboard,
      { headers: this.getHeaders() }
    );
  }

  updateDashboard(id: string, dashboard: Partial<Dashboard>): Observable<Dashboard> {
    return this.http.put<Dashboard>(
      `${this.apiUrl}${API_CONFIG.endpoints.dashboards.base}/${id}`,
      dashboard,
      { headers: this.getHeaders() }
    );
  }

  deleteDashboard(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.dashboards.base}/${id}`,
      { headers: this.getHeaders() }
    );
  }

  refreshDashboard(id: string): Observable<Dashboard> {
    return this.http.post<Dashboard>(
      `${this.apiUrl}${API_CONFIG.endpoints.dashboards.base}/${id}/refresh`,
      {},
      { headers: this.getHeaders() }
    );
  }
}


