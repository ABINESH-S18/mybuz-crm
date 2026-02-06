import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Case, CaseCreateRequest } from '../models/case.model';

@Injectable({
  providedIn: 'root'
})
export class CaseService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllCases(search?: string, status?: string, priority?: string, type?: string): Observable<Case[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (status) {
      params = params.set('status', status);
    }
    if (priority) {
      params = params.set('priority', priority);
    }
    if (type) {
      params = params.set('type', type);
    }
    return this.http.get<Case[]>(`${this.apiUrl}${API_CONFIG.endpoints.cases.list}`, { params });
  }

  getCaseById(id: string): Observable<Case> {
    return this.http.get<Case>(`${this.apiUrl}${API_CONFIG.endpoints.cases.get}/${id}`);
  }

  getCaseByNumber(caseNumber: string): Observable<Case> {
    return this.http.get<Case>(`${this.apiUrl}${API_CONFIG.endpoints.cases.byNumber}/${caseNumber}`);
  }

  getCasesByAccount(accountId: string): Observable<Case[]> {
    return this.http.get<Case[]>(`${this.apiUrl}${API_CONFIG.endpoints.cases.byAccount}/${accountId}`);
  }

  getCasesByContact(contactId: string): Observable<Case[]> {
    return this.http.get<Case[]>(`${this.apiUrl}${API_CONFIG.endpoints.cases.byContact}/${contactId}`);
  }

  getCasesByAssigned(userId: string): Observable<Case[]> {
    return this.http.get<Case[]>(`${this.apiUrl}${API_CONFIG.endpoints.cases.byAssigned}/${userId}`);
  }

  createCase(caseData: CaseCreateRequest): Observable<Case> {
    return this.http.post<Case>(`${this.apiUrl}${API_CONFIG.endpoints.cases.create}`, caseData);
  }

  updateCase(id: string, caseData: Partial<Case>): Observable<Case> {
    return this.http.put<Case>(`${this.apiUrl}${API_CONFIG.endpoints.cases.update}/${id}`, caseData);
  }

  deleteCase(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.cases.delete}/${id}`);
  }
}


