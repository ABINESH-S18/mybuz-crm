import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { ImportJob, ExportJob, ImportExportPage, ImportPreview, FieldMapping, ExportConfig } from '../models/import-export.model';

@Injectable({
  providedIn: 'root'
})
export class ImportExportService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  // Import methods
  createImportJob(entityType: string, file: File, mappingConfig?: string, validationRules?: string): Observable<ImportJob> {
    const formData = new FormData();
    formData.append('entityType', entityType);
    formData.append('file', file);
    if (mappingConfig) formData.append('mappingConfig', mappingConfig);
    if (validationRules) formData.append('validationRules', validationRules);
    
    return this.http.post<ImportJob>(`${this.apiUrl}${API_CONFIG.endpoints.import.create}`, formData);
  }

  getAllImportJobs(page: number = 0, size: number = 20, entityType?: string): Observable<ImportExportPage<ImportJob>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    if (entityType) {
      params = params.set('entityType', entityType);
    }
    return this.http.get<ImportExportPage<ImportJob>>(`${this.apiUrl}${API_CONFIG.endpoints.import.list}`, { params });
  }

  getImportJobById(id: string): Observable<ImportJob> {
    return this.http.get<ImportJob>(`${this.apiUrl}${API_CONFIG.endpoints.import.get}/${id}`);
  }

  cancelImportJob(id: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}${API_CONFIG.endpoints.import.cancel}/${id}/cancel`, {});
  }

  downloadErrorFile(id: string): Observable<Blob> {
    return this.http.get(`${this.apiUrl}${API_CONFIG.endpoints.import.errorFile}/${id}/error-file`, {
      responseType: 'blob'
    });
  }

  // Export methods
  createExportJob(entityType: string, fileType: string = 'CSV', filterCriteria?: string, fieldSelection?: string): Observable<ExportJob> {
    const formData = new FormData();
    formData.append('entityType', entityType);
    formData.append('fileType', fileType);
    if (filterCriteria) formData.append('filterCriteria', filterCriteria);
    if (fieldSelection) formData.append('fieldSelection', fieldSelection);
    
    return this.http.post<ExportJob>(`${this.apiUrl}${API_CONFIG.endpoints.export.create}`, formData);
  }

  getAllExportJobs(page: number = 0, size: number = 20, entityType?: string): Observable<ImportExportPage<ExportJob>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    if (entityType) {
      params = params.set('entityType', entityType);
    }
    return this.http.get<ImportExportPage<ExportJob>>(`${this.apiUrl}${API_CONFIG.endpoints.export.list}`, { params });
  }

  getExportJobById(id: string): Observable<ExportJob> {
    return this.http.get<ExportJob>(`${this.apiUrl}${API_CONFIG.endpoints.export.get}/${id}`);
  }

  cancelExportJob(id: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}${API_CONFIG.endpoints.export.cancel}/${id}/cancel`, {});
  }

  downloadExportFile(id: string): Observable<Blob> {
    return this.http.get(`${this.apiUrl}${API_CONFIG.endpoints.export.download}/${id}/download`, {
      responseType: 'blob'
    });
  }

  previewImportFile(file: File, entityType: string): Observable<ImportPreview> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('entityType', entityType);
    
    return this.http.post<ImportPreview>(`${this.apiUrl}${API_CONFIG.endpoints.import.preview}`, formData);
  }

  createImportJobWithMapping(entityType: string, file: File, mapping: FieldMapping): Observable<ImportJob> {
    const formData = new FormData();
    formData.append('entityType', entityType);
    formData.append('file', file);
    formData.append('mappingConfig', JSON.stringify(mapping));
    
    return this.http.post<ImportJob>(`${this.apiUrl}${API_CONFIG.endpoints.import.create}`, formData);
  }

  createExportJobWithConfig(config: ExportConfig): Observable<ExportJob> {
    const formData = new FormData();
    formData.append('entityType', config.entityType);
    formData.append('fileType', config.fileType);
    if (config.filterCriteria) formData.append('filterCriteria', config.filterCriteria);
    if (config.fieldNames) formData.append('fieldSelection', JSON.stringify(config.fieldNames));
    
    return this.http.post<ExportJob>(`${this.apiUrl}${API_CONFIG.endpoints.export.create}`, formData);
  }
}


