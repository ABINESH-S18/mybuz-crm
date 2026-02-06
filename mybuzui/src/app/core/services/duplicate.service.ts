import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import {
  DuplicateRule,
  DuplicateRecord,
  DuplicateCheckRequest,
  DuplicateCheckResponse
} from '../models/duplicate.model';

@Injectable({
  providedIn: 'root'
})
export class DuplicateService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  // Duplicate Check
  checkDuplicates(request: DuplicateCheckRequest): Observable<DuplicateCheckResponse> {
    return this.http.post<DuplicateCheckResponse>(
      `${this.apiUrl}${API_CONFIG.endpoints.duplicates.check}`,
      request
    );
  }

  // Duplicate Rules
  getAllRules(moduleName?: string): Observable<DuplicateRule[]> {
    let params = new HttpParams();
    if (moduleName) {
      params = params.set('moduleName', moduleName);
    }
    return this.http.get<DuplicateRule[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.duplicates.rules}`,
      { params }
    );
  }

  getRuleById(id: string): Observable<DuplicateRule> {
    return this.http.get<DuplicateRule>(
      `${this.apiUrl}${API_CONFIG.endpoints.duplicates.rules}/${id}`
    );
  }

  createRule(rule: DuplicateRule): Observable<DuplicateRule> {
    return this.http.post<DuplicateRule>(
      `${this.apiUrl}${API_CONFIG.endpoints.duplicates.rules}`,
      rule
    );
  }

  updateRule(id: string, rule: Partial<DuplicateRule>): Observable<DuplicateRule> {
    return this.http.put<DuplicateRule>(
      `${this.apiUrl}${API_CONFIG.endpoints.duplicates.rules}/${id}`,
      rule
    );
  }

  deleteRule(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.duplicates.rules}/${id}`
    );
  }

  // Duplicate Records
  getAllDuplicateRecords(moduleName?: string, status?: string): Observable<DuplicateRecord[]> {
    let params = new HttpParams();
    if (moduleName) {
      params = params.set('moduleName', moduleName);
    }
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<DuplicateRecord[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.duplicates.records}`,
      { params }
    );
  }

  createDuplicateRecord(record: DuplicateRecord): Observable<DuplicateRecord> {
    return this.http.post<DuplicateRecord>(
      `${this.apiUrl}${API_CONFIG.endpoints.duplicates.records}`,
      record
    );
  }

  updateDuplicateRecordStatus(id: string, status: string, resolvedBy?: string): Observable<DuplicateRecord> {
    let params = new HttpParams().set('status', status);
    if (resolvedBy) {
      params = params.set('resolvedBy', resolvedBy);
    }
    return this.http.put<DuplicateRecord>(
      `${this.apiUrl}${API_CONFIG.endpoints.duplicates.records}/${id}/status`,
      {},
      { params }
    );
  }
}


