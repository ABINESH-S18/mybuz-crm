import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { PriceBook, PriceBookEntry, ProductPriceRequest, ProductPriceResponse } from '../models/pricebook.model';

@Injectable({
  providedIn: 'root'
})
export class PriceBookService {
  private apiUrl = `${API_CONFIG.baseUrl}/price-books`;

  constructor(private http: HttpClient) {}

  getAllPriceBooks(accountId?: string, territoryId?: string): Observable<PriceBook[]> {
    let params = new HttpParams();
    if (accountId) params = params.set('accountId', accountId);
    if (territoryId) params = params.set('territoryId', territoryId);

    return this.http.get<PriceBook[]>(this.apiUrl, { params });
  }

  getDefaultPriceBook(): Observable<PriceBook> {
    return this.http.get<PriceBook>(`${this.apiUrl}/default`);
  }

  getPriceBookById(id: string): Observable<PriceBook> {
    return this.http.get<PriceBook>(`${this.apiUrl}/${id}`);
  }

  createPriceBook(priceBook: PriceBook): Observable<PriceBook> {
    return this.http.post<PriceBook>(this.apiUrl, priceBook);
  }

  updatePriceBook(id: string, priceBook: Partial<PriceBook>): Observable<PriceBook> {
    return this.http.put<PriceBook>(`${this.apiUrl}/${id}`, priceBook);
  }

  deletePriceBook(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getPriceBookEntries(priceBookId: string): Observable<PriceBookEntry[]> {
    return this.http.get<PriceBookEntry[]>(`${this.apiUrl}/${priceBookId}/entries`);
  }

  addPriceBookEntry(priceBookId: string, entry: PriceBookEntry): Observable<PriceBookEntry> {
    return this.http.post<PriceBookEntry>(`${this.apiUrl}/${priceBookId}/entries`, entry);
  }

  updatePriceBookEntry(priceBookId: string, entryId: string, entry: Partial<PriceBookEntry>): Observable<PriceBookEntry> {
    return this.http.put<PriceBookEntry>(`${this.apiUrl}/${priceBookId}/entries/${entryId}`, entry);
  }

  deletePriceBookEntry(priceBookId: string, entryId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${priceBookId}/entries/${entryId}`);
  }

  getProductPrice(request: ProductPriceRequest): Observable<ProductPriceResponse> {
    return this.http.post<ProductPriceResponse>(`${this.apiUrl}/product-price`, request);
  }
}


