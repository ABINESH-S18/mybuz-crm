import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Quote, QuoteCreateRequest } from '../models/quote.model';

@Injectable({
  providedIn: 'root'
})
export class QuoteService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllQuotes(search?: string, status?: string): Observable<Quote[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<Quote[]>(`${this.apiUrl}${API_CONFIG.endpoints.quotes.list}`, { params });
  }

  getQuoteById(id: string): Observable<Quote> {
    return this.http.get<Quote>(`${this.apiUrl}${API_CONFIG.endpoints.quotes.get}/${id}`);
  }

  getQuoteByNumber(quoteNumber: string): Observable<Quote> {
    return this.http.get<Quote>(`${this.apiUrl}${API_CONFIG.endpoints.quotes.byNumber}/${quoteNumber}`);
  }

  getQuotesByAccount(accountId: string): Observable<Quote[]> {
    return this.http.get<Quote[]>(`${this.apiUrl}${API_CONFIG.endpoints.quotes.byAccount}/${accountId}`);
  }

  getQuotesByContact(contactId: string): Observable<Quote[]> {
    return this.http.get<Quote[]>(`${this.apiUrl}${API_CONFIG.endpoints.quotes.byContact}/${contactId}`);
  }

  getQuotesByOpportunity(opportunityId: string): Observable<Quote[]> {
    return this.http.get<Quote[]>(`${this.apiUrl}${API_CONFIG.endpoints.quotes.byOpportunity}/${opportunityId}`);
  }

  createQuote(quote: QuoteCreateRequest): Observable<Quote> {
    return this.http.post<Quote>(`${this.apiUrl}${API_CONFIG.endpoints.quotes.create}`, quote);
  }

  updateQuote(id: string, quote: Partial<Quote>): Observable<Quote> {
    return this.http.put<Quote>(`${this.apiUrl}${API_CONFIG.endpoints.quotes.update}/${id}`, quote);
  }

  deleteQuote(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.quotes.delete}/${id}`);
  }
}


