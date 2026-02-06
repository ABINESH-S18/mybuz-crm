import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Invoice, InvoiceCreateRequest, Payment } from '../models/invoice.model';

@Injectable({
  providedIn: 'root'
})
export class InvoiceService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllInvoices(search?: string, status?: string): Observable<Invoice[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<Invoice[]>(`${this.apiUrl}${API_CONFIG.endpoints.invoices.list}`, { params });
  }

  getInvoiceById(id: string): Observable<Invoice> {
    return this.http.get<Invoice>(`${this.apiUrl}${API_CONFIG.endpoints.invoices.get}/${id}`);
  }

  getInvoiceByNumber(invoiceNumber: string): Observable<Invoice> {
    return this.http.get<Invoice>(`${this.apiUrl}${API_CONFIG.endpoints.invoices.byNumber}/${invoiceNumber}`);
  }

  getInvoicesByAccount(accountId: string): Observable<Invoice[]> {
    return this.http.get<Invoice[]>(`${this.apiUrl}${API_CONFIG.endpoints.invoices.byAccount}/${accountId}`);
  }

  getInvoicesByContact(contactId: string): Observable<Invoice[]> {
    return this.http.get<Invoice[]>(`${this.apiUrl}${API_CONFIG.endpoints.invoices.byContact}/${contactId}`);
  }

  getInvoicesByQuote(quoteId: string): Observable<Invoice[]> {
    return this.http.get<Invoice[]>(`${this.apiUrl}${API_CONFIG.endpoints.invoices.byQuote}/${quoteId}`);
  }

  getOverdueInvoices(): Observable<Invoice[]> {
    return this.http.get<Invoice[]>(`${this.apiUrl}${API_CONFIG.endpoints.invoices.overdue}`);
  }

  createInvoice(invoice: InvoiceCreateRequest): Observable<Invoice> {
    return this.http.post<Invoice>(`${this.apiUrl}${API_CONFIG.endpoints.invoices.create}`, invoice);
  }

  updateInvoice(id: string, invoice: Partial<Invoice>): Observable<Invoice> {
    return this.http.put<Invoice>(`${this.apiUrl}${API_CONFIG.endpoints.invoices.update}/${id}`, invoice);
  }

  deleteInvoice(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.invoices.delete}/${id}`);
  }

  addPayment(invoiceId: string, payment: Payment): Observable<Payment> {
    return this.http.post<Payment>(`${this.apiUrl}${API_CONFIG.endpoints.invoices.get}/${invoiceId}/payments`, payment);
  }
}


