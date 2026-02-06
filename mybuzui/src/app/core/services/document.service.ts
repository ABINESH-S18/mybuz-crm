import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Document, DocumentUploadRequest } from '../models/document.model';

@Injectable({
  providedIn: 'root'
})
export class DocumentService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllDocuments(search?: string, category?: string, fileType?: string): Observable<Document[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (category) {
      params = params.set('category', category);
    }
    if (fileType) {
      params = params.set('fileType', fileType);
    }
    return this.http.get<Document[]>(`${this.apiUrl}${API_CONFIG.endpoints.documents.list}`, { params });
  }

  getDocumentById(id: string): Observable<Document> {
    return this.http.get<Document>(`${this.apiUrl}${API_CONFIG.endpoints.documents.get}/${id}`);
  }

  getDocumentsByRelated(module: string, relatedId: string): Observable<Document[]> {
    return this.http.get<Document[]>(`${this.apiUrl}${API_CONFIG.endpoints.documents.byRelated}/${module}/${relatedId}`);
  }

  getDocumentsByUploaded(userId: string): Observable<Document[]> {
    return this.http.get<Document[]>(`${this.apiUrl}${API_CONFIG.endpoints.documents.byUploaded}/${userId}`);
  }

  uploadDocument(file: File, documentData?: DocumentUploadRequest): Observable<Document> {
    const formData = new FormData();
    formData.append('file', file);
    
    if (documentData) {
      const documentBlob = new Blob([JSON.stringify(documentData)], { type: 'application/json' });
      formData.append('document', documentBlob);
    }
    
    return this.http.post<Document>(`${this.apiUrl}${API_CONFIG.endpoints.documents.upload}`, formData);
  }

  downloadDocument(id: string): Observable<Blob> {
    return this.http.get(`${this.apiUrl}${API_CONFIG.endpoints.documents.download}/${id}/download`, {
      responseType: 'blob'
    });
  }

  updateDocument(id: string, document: Partial<Document>): Observable<Document> {
    return this.http.put<Document>(`${this.apiUrl}${API_CONFIG.endpoints.documents.update}/${id}`, document);
  }

  deleteDocument(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.documents.delete}/${id}`);
  }
}


