import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import {
  PdfTemplate,
  PdfGenerationRequest
} from '../models/pdf-template.model';

@Injectable({
  providedIn: 'root'
})
export class PdfTemplateService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllTemplates(moduleName?: string): Observable<PdfTemplate[]> {
    let params = new HttpParams();
    if (moduleName) {
      params = params.set('moduleName', moduleName);
    }
    return this.http.get<PdfTemplate[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.pdfTemplates.list}`,
      { params }
    );
  }

  getTemplateById(id: string): Observable<PdfTemplate> {
    return this.http.get<PdfTemplate>(
      `${this.apiUrl}${API_CONFIG.endpoints.pdfTemplates.list}/${id}`
    );
  }

  getDefaultTemplate(moduleName: string): Observable<PdfTemplate> {
    return this.http.get<PdfTemplate>(
      `${this.apiUrl}${API_CONFIG.endpoints.pdfTemplates.list}/module/${moduleName}/default`
    );
  }

  createTemplate(template: PdfTemplate): Observable<PdfTemplate> {
    return this.http.post<PdfTemplate>(
      `${this.apiUrl}${API_CONFIG.endpoints.pdfTemplates.list}`,
      template
    );
  }

  updateTemplate(id: string, template: Partial<PdfTemplate>): Observable<PdfTemplate> {
    return this.http.put<PdfTemplate>(
      `${this.apiUrl}${API_CONFIG.endpoints.pdfTemplates.list}/${id}`,
      template
    );
  }

  deleteTemplate(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.pdfTemplates.list}/${id}`
    );
  }

  generatePdf(request: PdfGenerationRequest): Observable<Blob> {
    return this.http.post(
      `${this.apiUrl}${API_CONFIG.endpoints.pdfTemplates.generate}`,
      request,
      { responseType: 'blob' }
    );
  }
}


