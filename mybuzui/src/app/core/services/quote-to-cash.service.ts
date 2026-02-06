import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { ConvertQuoteToOrderRequest, ConvertOrderToInvoiceRequest, ConversionResponse } from '../models/quote-to-cash.model';

@Injectable({
  providedIn: 'root'
})
export class QuoteToCashService {
  private apiUrl = `${API_CONFIG.baseUrl}/quote-to-cash`;

  constructor(private http: HttpClient) {}

  convertQuoteToOrder(request: ConvertQuoteToOrderRequest): Observable<ConversionResponse> {
    return this.http.post<ConversionResponse>(`${this.apiUrl}/quote-to-order`, request);
  }

  convertOrderToInvoice(request: ConvertOrderToInvoiceRequest): Observable<ConversionResponse> {
    return this.http.post<ConversionResponse>(`${this.apiUrl}/order-to-invoice`, request);
  }

  convertQuoteToInvoice(quoteId: string, request?: ConvertOrderToInvoiceRequest): Observable<ConversionResponse> {
    const body = request || {};
    return this.http.post<ConversionResponse>(`${this.apiUrl}/quote-to-invoice/${quoteId}`, body);
  }
}


