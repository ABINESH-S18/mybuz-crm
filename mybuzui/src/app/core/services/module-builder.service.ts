import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { CustomModule, CustomField } from '../models/module-builder.model';

@Injectable({
  providedIn: 'root'
})
export class ModuleBuilderService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  // Modules
  getAllModules(): Observable<CustomModule[]> {
    return this.http.get<CustomModule[]>(`${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}`);
  }

  getActiveModules(): Observable<CustomModule[]> {
    return this.http.get<CustomModule[]>(`${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}/active`);
  }

  getModuleById(id: string): Observable<CustomModule> {
    return this.http.get<CustomModule>(`${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}/${id}`);
  }

  createModule(module: CustomModule): Observable<CustomModule> {
    return this.http.post<CustomModule>(
      `${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}`,
      module
    );
  }

  updateModule(id: string, module: Partial<CustomModule>): Observable<CustomModule> {
    return this.http.put<CustomModule>(
      `${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}/${id}`,
      module
    );
  }

  activateModule(id: string): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}/${id}/activate`,
      {}
    );
  }

  deactivateModule(id: string): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}/${id}/deactivate`,
      {}
    );
  }

  deleteModule(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}/${id}`
    );
  }

  // Fields
  getFieldsByModule(moduleId: string): Observable<CustomField[]> {
    return this.http.get<CustomField[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}/${moduleId}/fields`
    );
  }

  createField(moduleId: string, field: CustomField): Observable<CustomField> {
    return this.http.post<CustomField>(
      `${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}/${moduleId}/fields`,
      field
    );
  }

  updateField(moduleId: string, id: string, field: Partial<CustomField>): Observable<CustomField> {
    return this.http.put<CustomField>(
      `${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}/${moduleId}/fields/${id}`,
      field
    );
  }

  deleteField(moduleId: string, id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.moduleBuilder.modules}/${moduleId}/fields/${id}`
    );
  }
}


