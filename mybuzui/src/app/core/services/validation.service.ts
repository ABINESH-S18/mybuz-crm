import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { ValidationRule, ValidationRequest, ValidationResult } from '../models/validation.model';

@Injectable({
  providedIn: 'root'
})
export class ValidationService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getRulesByEntityType(entityType: string): Observable<ValidationRule[]> {
    return this.http.get<ValidationRule[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.validationRules.entity}/${entityType}`
    );
  }

  getRuleById(id: string): Observable<ValidationRule> {
    return this.http.get<ValidationRule>(
      `${this.apiUrl}${API_CONFIG.endpoints.validationRules.base}/${id}`
    );
  }

  createRule(rule: ValidationRule): Observable<ValidationRule> {
    return this.http.post<ValidationRule>(
      `${this.apiUrl}${API_CONFIG.endpoints.validationRules.base}`,
      rule
    );
  }

  updateRule(id: string, rule: Partial<ValidationRule>): Observable<ValidationRule> {
    return this.http.put<ValidationRule>(
      `${this.apiUrl}${API_CONFIG.endpoints.validationRules.base}/${id}`,
      rule
    );
  }

  deleteRule(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.validationRules.base}/${id}`
    );
  }

  validate(request: ValidationRequest): Observable<ValidationResult> {
    return this.http.post<ValidationResult>(
      `${this.apiUrl}${API_CONFIG.endpoints.validationRules.validate}`,
      request
    );
  }
}


