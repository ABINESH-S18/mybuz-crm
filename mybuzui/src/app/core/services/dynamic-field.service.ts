import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { DynamicField } from '../models/dynamic-field.model';

@Injectable({
  providedIn: 'root'
})
export class DynamicFieldService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getFieldsByEntity(entityType: string): Observable<DynamicField[]> {
    return this.http.get<DynamicField[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.dynamicFields}/entity/${entityType}`
    );
  }

  getActiveFieldsByEntity(entityType: string): Observable<DynamicField[]> {
    return this.http.get<DynamicField[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.dynamicFields}/entity/${entityType}/active`
    );
  }

  getFieldById(id: string): Observable<DynamicField> {
    return this.http.get<DynamicField>(
      `${this.apiUrl}${API_CONFIG.endpoints.dynamicFields}/${id}`
    );
  }

  createField(field: DynamicField): Observable<DynamicField> {
    return this.http.post<DynamicField>(
      `${this.apiUrl}${API_CONFIG.endpoints.dynamicFields}`,
      field
    );
  }

  updateField(id: string, field: Partial<DynamicField>): Observable<DynamicField> {
    return this.http.put<DynamicField>(
      `${this.apiUrl}${API_CONFIG.endpoints.dynamicFields}/${id}`,
      field
    );
  }

  activateField(id: string): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.dynamicFields}/${id}/activate`,
      {}
    );
  }

  deactivateField(id: string): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.dynamicFields}/${id}/deactivate`,
      {}
    );
  }

  deleteField(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.dynamicFields}/${id}`
    );
  }
}


