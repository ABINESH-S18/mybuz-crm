import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import {
  BulkOperation,
  BulkOperationRequest,
  BulkOperationPreview
} from '../models/bulk-operation.model';

@Injectable({
  providedIn: 'root'
})
export class BulkOperationService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllOperations(moduleName?: string, status?: string): Observable<BulkOperation[]> {
    let params = new HttpParams();
    if (moduleName) {
      params = params.set('moduleName', moduleName);
    }
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<BulkOperation[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.bulkOperations.list}`,
      { params }
    );
  }

  getOperationById(id: string): Observable<BulkOperation> {
    return this.http.get<BulkOperation>(
      `${this.apiUrl}${API_CONFIG.endpoints.bulkOperations.list}/${id}`
    );
  }

  previewOperation(request: BulkOperationRequest): Observable<BulkOperationPreview> {
    return this.http.post<BulkOperationPreview>(
      `${this.apiUrl}${API_CONFIG.endpoints.bulkOperations.preview}`,
      request
    );
  }

  executeOperation(request: BulkOperationRequest): Observable<BulkOperation> {
    return this.http.post<BulkOperation>(
      `${this.apiUrl}${API_CONFIG.endpoints.bulkOperations.execute}`,
      request
    );
  }

  cancelOperation(id: string): Observable<void> {
    return this.http.put<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.bulkOperations.list}/${id}/cancel`,
      {}
    );
  }
}


