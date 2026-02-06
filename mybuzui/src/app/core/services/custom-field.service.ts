import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { CustomField, CustomFieldValue, BulkFieldValueRequest } from '../models/custom-field.model';

@Injectable({
  providedIn: 'root'
})
export class CustomFieldService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getFieldsByEntityType(entityType: string): Observable<CustomField[]> {
    return this.http.get<CustomField[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.customFields.entity}/${entityType}`
    );
  }

  getFieldById(id: string): Observable<CustomField> {
    return this.http.get<CustomField>(
      `${this.apiUrl}${API_CONFIG.endpoints.customFields.base}/${id}`
    );
  }

  createField(field: CustomField): Observable<CustomField> {
    return this.http.post<CustomField>(
      `${this.apiUrl}${API_CONFIG.endpoints.customFields.base}`,
      field
    );
  }

  updateField(id: string, field: Partial<CustomField>): Observable<CustomField> {
    return this.http.put<CustomField>(
      `${this.apiUrl}${API_CONFIG.endpoints.customFields.base}/${id}`,
      field
    );
  }

  deleteField(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.customFields.base}/${id}`
    );
  }

  getFieldValues(entityType: string, entityId: string): Observable<{ [key: string]: any }> {
    return this.http.get<{ [key: string]: any }>(
      `${this.apiUrl}${API_CONFIG.endpoints.customFields.values}/${entityType}/${entityId}`
    );
  }

  saveFieldValues(request: BulkFieldValueRequest): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.customFields.values}`,
      request
    );
  }

  deleteFieldValues(entityType: string, entityId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.customFields.values}/${entityType}/${entityId}`
    );
  }
}


