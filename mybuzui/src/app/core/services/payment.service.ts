import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Payment, PaymentCreateRequest, PaymentSummary } from '../models/payment.model';

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  private apiUrl = `${API_CONFIG.baseUrl}/payments`;

  constructor(private http: HttpClient) {}

  getAllPayments(
    invoiceId?: string,
    orderId?: string,
    accountId?: string,
    status?: string,
    startDate?: string,
    endDate?: string
  ): Observable<Payment[]> {
    let params = new HttpParams();
    if (invoiceId) params = params.set('invoiceId', invoiceId);
    if (orderId) params = params.set('orderId', orderId);
    if (accountId) params = params.set('accountId', accountId);
    if (status) params = params.set('status', status);
    if (startDate) params = params.set('startDate', startDate);
    if (endDate) params = params.set('endDate', endDate);

    return this.http.get<Payment[]>(this.apiUrl, { params });
  }

  getPaymentById(id: string): Observable<Payment> {
    return this.http.get<Payment>(`${this.apiUrl}/${id}`);
  }

  createPayment(payment: PaymentCreateRequest): Observable<Payment> {
    return this.http.post<Payment>(this.apiUrl, payment);
  }

  updatePayment(id: string, payment: Partial<Payment>): Observable<Payment> {
    return this.http.put<Payment>(`${this.apiUrl}/${id}`, payment);
  }

  updatePaymentStatus(id: string, status: string): Observable<Payment> {
    return this.http.patch<Payment>(`${this.apiUrl}/${id}/status`, null, {
      params: new HttpParams().set('status', status)
    });
  }

  deletePayment(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getPaymentSummary(startDate: string, endDate: string, accountId?: string): Observable<PaymentSummary> {
    let params = new HttpParams()
      .set('startDate', startDate)
      .set('endDate', endDate);
    if (accountId) params = params.set('accountId', accountId);

    return this.http.get<PaymentSummary>(`${this.apiUrl}/summary`, { params });
  }

  getTotalPaidForInvoice(invoiceId: string): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/invoice/${invoiceId}/total`);
  }

  getTotalPaidForAccount(accountId: string): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/account/${accountId}/total`);
  }
}


