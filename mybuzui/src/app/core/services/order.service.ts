import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Order, OrderCreateRequest } from '../models/order.model';

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private apiUrl = `${API_CONFIG.baseUrl}/orders`;

  constructor(private http: HttpClient) {}

  getAllOrders(search?: string, status?: string, accountId?: string): Observable<Order[]> {
    let params = new HttpParams();
    if (search) params = params.set('search', search);
    if (status) params = params.set('status', status);
    if (accountId) params = params.set('accountId', accountId);

    return this.http.get<Order[]>(this.apiUrl, { params });
  }

  getOrderById(id: string): Observable<Order> {
    return this.http.get<Order>(`${this.apiUrl}/${id}`);
  }

  createOrder(order: OrderCreateRequest): Observable<Order> {
    return this.http.post<Order>(this.apiUrl, order);
  }

  updateOrder(id: string, order: Partial<Order>): Observable<Order> {
    return this.http.put<Order>(`${this.apiUrl}/${id}`, order);
  }

  updateOrderStatus(id: string, status: string): Observable<Order> {
    return this.http.patch<Order>(`${this.apiUrl}/${id}/status`, null, {
      params: new HttpParams().set('status', status)
    });
  }

  updatePaymentStatus(id: string, paymentStatus: string): Observable<Order> {
    return this.http.patch<Order>(`${this.apiUrl}/${id}/payment-status`, null, {
      params: new HttpParams().set('paymentStatus', paymentStatus)
    });
  }

  updateTrackingNumber(id: string, trackingNumber: string): Observable<Order> {
    return this.http.patch<Order>(`${this.apiUrl}/${id}/tracking`, null, {
      params: new HttpParams().set('trackingNumber', trackingNumber)
    });
  }

  deleteOrder(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getOrdersByAccount(accountId: string): Observable<Order[]> {
    return this.http.get<Order[]>(this.apiUrl, {
      params: new HttpParams().set('accountId', accountId)
    });
  }

  getOrdersByQuote(quoteId: string): Observable<Order[]> {
    return this.http.get<Order[]>(this.apiUrl, {
      params: new HttpParams().set('quoteId', quoteId)
    });
  }
}


