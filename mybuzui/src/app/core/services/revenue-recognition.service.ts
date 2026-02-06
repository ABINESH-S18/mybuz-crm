import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { RevenueRecognitionRule, RevenueRecognitionSchedule, RevenueSummary } from '../models/revenue-recognition.model';

@Injectable({
  providedIn: 'root'
})
export class RevenueRecognitionService {
  private apiUrl = `${API_CONFIG.baseUrl}/revenue-recognition`;

  constructor(private http: HttpClient) {}

  // Rules
  getAllRules(): Observable<RevenueRecognitionRule[]> {
    return this.http.get<RevenueRecognitionRule[]>(`${this.apiUrl}/rules`);
  }

  getRuleById(id: string): Observable<RevenueRecognitionRule> {
    return this.http.get<RevenueRecognitionRule>(`${this.apiUrl}/rules/${id}`);
  }

  createRule(rule: RevenueRecognitionRule): Observable<RevenueRecognitionRule> {
    return this.http.post<RevenueRecognitionRule>(`${this.apiUrl}/rules`, rule);
  }

  updateRule(id: string, rule: Partial<RevenueRecognitionRule>): Observable<RevenueRecognitionRule> {
    return this.http.put<RevenueRecognitionRule>(`${this.apiUrl}/rules/${id}`, rule);
  }

  // Schedules
  createSchedule(
    entityId: string,
    entityType: string,
    totalAmount: number,
    productCategory?: string
  ): Observable<RevenueRecognitionSchedule[]> {
    let params = new HttpParams()
      .set('entityId', entityId)
      .set('entityType', entityType)
      .set('totalAmount', totalAmount.toString());
    if (productCategory) params = params.set('productCategory', productCategory);

    return this.http.post<RevenueRecognitionSchedule[]>(`${this.apiUrl}/schedules/create`, null, { params });
  }

  getSchedulesForEntity(entityId: string, entityType: string): Observable<RevenueRecognitionSchedule[]> {
    const params = new HttpParams().set('entityType', entityType);
    return this.http.get<RevenueRecognitionSchedule[]>(`${this.apiUrl}/schedules/entity/${entityId}`, { params });
  }

  recognizeRevenue(scheduleId: string): Observable<RevenueRecognitionSchedule> {
    return this.http.post<RevenueRecognitionSchedule>(`${this.apiUrl}/schedules/${scheduleId}/recognize`, {});
  }

  // Summary
  getRevenueSummary(startDate: string, endDate: string, accountId?: string): Observable<RevenueSummary> {
    let params = new HttpParams()
      .set('startDate', startDate)
      .set('endDate', endDate);
    if (accountId) params = params.set('accountId', accountId);

    return this.http.get<RevenueSummary>(`${this.apiUrl}/summary`, { params });
  }

  getTotalRecognizedRevenue(accountId: string): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/account/${accountId}/recognized`);
  }

  getTotalDeferredRevenue(accountId: string): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/account/${accountId}/deferred`);
  }
}


