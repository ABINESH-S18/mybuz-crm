import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Commission, CommissionPlan, CommissionSummary } from '../models/commission.model';

@Injectable({
  providedIn: 'root'
})
export class CommissionService {
  private apiUrl = `${API_CONFIG.baseUrl}/commissions`;

  constructor(private http: HttpClient) {}

  // Commission Plans
  getAllPlans(): Observable<CommissionPlan[]> {
    return this.http.get<CommissionPlan[]>(`${this.apiUrl}/plans`);
  }

  getPlanById(id: string): Observable<CommissionPlan> {
    return this.http.get<CommissionPlan>(`${this.apiUrl}/plans/${id}`);
  }

  createPlan(plan: CommissionPlan): Observable<CommissionPlan> {
    return this.http.post<CommissionPlan>(`${this.apiUrl}/plans`, plan);
  }

  updatePlan(id: string, plan: Partial<CommissionPlan>): Observable<CommissionPlan> {
    return this.http.put<CommissionPlan>(`${this.apiUrl}/plans/${id}`, plan);
  }

  // Commission Calculation
  calculateCommission(
    userId: string,
    entityId: string,
    entityType: string,
    baseAmount: number,
    entityNumber?: string,
    accountId?: string,
    opportunityId?: string
  ): Observable<Commission> {
    let params = new HttpParams()
      .set('userId', userId)
      .set('entityId', entityId)
      .set('entityType', entityType)
      .set('baseAmount', baseAmount.toString());
    if (entityNumber) params = params.set('entityNumber', entityNumber);
    if (accountId) params = params.set('accountId', accountId);
    if (opportunityId) params = params.set('opportunityId', opportunityId);

    return this.http.post<Commission>(`${this.apiUrl}/calculate`, null, { params });
  }

  // Commission Management
  getAllCommissions(
    userId?: string,
    entityId?: string,
    entityType?: string,
    status?: string,
    startDate?: string,
    endDate?: string
  ): Observable<Commission[]> {
    let params = new HttpParams();
    if (userId) params = params.set('userId', userId);
    if (entityId) params = params.set('entityId', entityId);
    if (entityType) params = params.set('entityType', entityType);
    if (status) params = params.set('status', status);
    if (startDate) params = params.set('startDate', startDate);
    if (endDate) params = params.set('endDate', endDate);

    return this.http.get<Commission[]>(this.apiUrl, { params });
  }

  getCommissionById(id: string): Observable<Commission> {
    return this.http.get<Commission>(`${this.apiUrl}/${id}`);
  }

  updateCommissionStatus(id: string, status: string): Observable<Commission> {
    return this.http.patch<Commission>(`${this.apiUrl}/${id}/status`, null, {
      params: new HttpParams().set('status', status)
    });
  }

  updateCommissionPayment(
    id: string,
    paymentDate: string,
    paymentReference?: string
  ): Observable<Commission> {
    let params = new HttpParams().set('paymentDate', paymentDate);
    if (paymentReference) params = params.set('paymentReference', paymentReference);

    return this.http.patch<Commission>(`${this.apiUrl}/${id}/payment`, null, { params });
  }

  getCommissionSummary(startDate: string, endDate: string, userId?: string): Observable<CommissionSummary> {
    let params = new HttpParams()
      .set('startDate', startDate)
      .set('endDate', endDate);
    if (userId) params = params.set('userId', userId);

    return this.http.get<CommissionSummary>(`${this.apiUrl}/summary`, { params });
  }

  getTotalCommissionByUser(userId: string, status?: string): Observable<number> {
    let params = new HttpParams();
    if (status) params = params.set('status', status);

    return this.http.get<number>(`${this.apiUrl}/users/${userId}/total`, { params });
  }
}


