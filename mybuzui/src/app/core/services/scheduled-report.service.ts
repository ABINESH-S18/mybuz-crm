import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { ScheduledReport } from '../models/scheduled-report.model';

@Injectable({
  providedIn: 'root'
})
export class ScheduledReportService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const userId = localStorage.getItem('userId') || '';
    return new HttpHeaders().set('X-User-Id', userId);
  }

  getUserScheduledReports(userId: string): Observable<ScheduledReport[]> {
    return this.http.get<ScheduledReport[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.scheduledReports.user}/${userId}`,
      { headers: this.getHeaders() }
    );
  }

  getScheduledReportsByReportId(reportId: string): Observable<ScheduledReport[]> {
    return this.http.get<ScheduledReport[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.scheduledReports.report}/${reportId}`
    );
  }

  getScheduledReportById(id: string): Observable<ScheduledReport> {
    return this.http.get<ScheduledReport>(
      `${this.apiUrl}${API_CONFIG.endpoints.scheduledReports.base}/${id}`
    );
  }

  createScheduledReport(report: ScheduledReport): Observable<ScheduledReport> {
    return this.http.post<ScheduledReport>(
      `${this.apiUrl}${API_CONFIG.endpoints.scheduledReports.base}`,
      report,
      { headers: this.getHeaders() }
    );
  }

  updateScheduledReport(id: string, report: Partial<ScheduledReport>): Observable<ScheduledReport> {
    return this.http.put<ScheduledReport>(
      `${this.apiUrl}${API_CONFIG.endpoints.scheduledReports.base}/${id}`,
      report,
      { headers: this.getHeaders() }
    );
  }

  deleteScheduledReport(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.scheduledReports.base}/${id}`,
      { headers: this.getHeaders() }
    );
  }

  toggleActive(id: string): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.scheduledReports.base}/${id}/toggle`,
      {},
      { headers: this.getHeaders() }
    );
  }
}


