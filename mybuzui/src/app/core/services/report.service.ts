import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Report, ReportData, ReportExecutionRequest } from '../models/report.model';

@Injectable({
  providedIn: 'root'
})
export class ReportService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getReportsByEntityType(entityType: string): Observable<Report[]> {
    return this.http.get<Report[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.reports.entity}/${entityType}`
    );
  }

  getReportsByCategory(category: string): Observable<Report[]> {
    return this.http.get<Report[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.reports.category}/${category}`
    );
  }

  getSharedReports(): Observable<Report[]> {
    return this.http.get<Report[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.reports.shared}`
    );
  }

  getReportById(id: string): Observable<Report> {
    return this.http.get<Report>(
      `${this.apiUrl}${API_CONFIG.endpoints.reports.base}/${id}`
    );
  }

  createReport(report: Report): Observable<Report> {
    return this.http.post<Report>(
      `${this.apiUrl}${API_CONFIG.endpoints.reports.base}`,
      report
    );
  }

  updateReport(id: string, report: Partial<Report>): Observable<Report> {
    return this.http.put<Report>(
      `${this.apiUrl}${API_CONFIG.endpoints.reports.base}/${id}`,
      report
    );
  }

  deleteReport(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.reports.base}/${id}`
    );
  }

  executeReport(id: string, request: ReportExecutionRequest): Observable<ReportData> {
    return this.http.post<ReportData>(
      `${this.apiUrl}${API_CONFIG.endpoints.reports.base}/${id}/execute`,
      request
    );
  }

  getReportExecutions(id: string): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.reports.base}/${id}/executions`
    );
  }
}

