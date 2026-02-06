import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Account, AccountCreateRequest } from '../models/account.model';

@Injectable({
  providedIn: 'root'
})
export class AccountService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllAccounts(search?: string, accountType?: string): Observable<Account[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (accountType) {
      params = params.set('accountType', accountType);
    }
    return this.http.get<Account[]>(`${this.apiUrl}${API_CONFIG.endpoints.accounts.list}`, { params });
  }

  getAccountById(id: string): Observable<Account> {
    return this.http.get<Account>(`${this.apiUrl}${API_CONFIG.endpoints.accounts.get}/${id}`);
  }

  getAccountsByParent(parentId: string): Observable<Account[]> {
    return this.http.get<Account[]>(`${this.apiUrl}${API_CONFIG.endpoints.accounts.byParent}/${parentId}`);
  }

  createAccount(account: AccountCreateRequest): Observable<Account> {
    return this.http.post<Account>(`${this.apiUrl}${API_CONFIG.endpoints.accounts.create}`, account);
  }

  updateAccount(id: string, account: Partial<Account>): Observable<Account> {
    return this.http.put<Account>(`${this.apiUrl}${API_CONFIG.endpoints.accounts.update}/${id}`, account);
  }

  deleteAccount(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.accounts.delete}/${id}`);
  }
}


