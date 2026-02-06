import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Email, EmailCreateRequest, EmailTemplate, EmailTemplateCreateRequest, TemplatePreview } from '../models/email.model';

@Injectable({
  providedIn: 'root'
})
export class EmailService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllEmails(search?: string, status?: string, emailType?: string): Observable<Email[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (status) {
      params = params.set('status', status);
    }
    if (emailType) {
      params = params.set('emailType', emailType);
    }
    return this.http.get<Email[]>(`${this.apiUrl}${API_CONFIG.endpoints.emails.list}`, { params });
  }

  getUnreadEmails(): Observable<Email[]> {
    return this.http.get<Email[]>(`${this.apiUrl}${API_CONFIG.endpoints.emails.unread}`);
  }

  getStarredEmails(): Observable<Email[]> {
    return this.http.get<Email[]>(`${this.apiUrl}${API_CONFIG.endpoints.emails.starred}`);
  }

  getImportantEmails(): Observable<Email[]> {
    return this.http.get<Email[]>(`${this.apiUrl}${API_CONFIG.endpoints.emails.important}`);
  }

  getEmailById(id: string): Observable<Email> {
    return this.http.get<Email>(`${this.apiUrl}${API_CONFIG.endpoints.emails.get}/${id}`);
  }

  getEmailsByRelated(module: string, relatedId: string): Observable<Email[]> {
    return this.http.get<Email[]>(`${this.apiUrl}${API_CONFIG.endpoints.emails.byRelated}/${module}/${relatedId}`);
  }

  createEmail(email: EmailCreateRequest): Observable<Email> {
    return this.http.post<Email>(`${this.apiUrl}${API_CONFIG.endpoints.emails.create}`, email);
  }

  sendEmail(email: EmailCreateRequest): Observable<Email> {
    return this.http.post<Email>(`${this.apiUrl}${API_CONFIG.endpoints.emails.send}`, email);
  }

  updateEmail(id: string, email: Partial<Email>): Observable<Email> {
    return this.http.put<Email>(`${this.apiUrl}${API_CONFIG.endpoints.emails.update}/${id}`, email);
  }

  deleteEmail(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.emails.delete}/${id}`);
  }

  markAsRead(id: string): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}${API_CONFIG.endpoints.emails.markRead}/${id}/read`, {});
  }

  toggleStar(id: string): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}${API_CONFIG.endpoints.emails.toggleStar}/${id}/star`, {});
  }

  // Email Template Methods
  getAllTemplates(search?: string, category?: string, relatedModule?: string): Observable<EmailTemplate[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (category) {
      params = params.set('category', category);
    }
    if (relatedModule) {
      params = params.set('relatedModule', relatedModule);
    }
    return this.http.get<EmailTemplate[]>(`${this.apiUrl}${API_CONFIG.endpoints.emails.list}/templates`, { params });
  }

  getActiveTemplates(): Observable<EmailTemplate[]> {
    return this.http.get<EmailTemplate[]>(`${this.apiUrl}${API_CONFIG.endpoints.emails.list}/templates/active`);
  }

  getTemplateById(id: string): Observable<EmailTemplate> {
    return this.http.get<EmailTemplate>(`${this.apiUrl}${API_CONFIG.endpoints.emails.list}/templates/${id}`);
  }

  createTemplate(template: EmailTemplateCreateRequest): Observable<EmailTemplate> {
    return this.http.post<EmailTemplate>(`${this.apiUrl}${API_CONFIG.endpoints.emails.list}/templates`, template);
  }

  updateTemplate(id: string, template: Partial<EmailTemplate>): Observable<EmailTemplate> {
    return this.http.put<EmailTemplate>(`${this.apiUrl}${API_CONFIG.endpoints.emails.list}/templates/${id}`, template);
  }

  deleteTemplate(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.emails.list}/templates/${id}`);
  }

  previewTemplate(id: string, variableValues: Record<string, string>): Observable<TemplatePreview> {
    return this.http.post<TemplatePreview>(`${this.apiUrl}${API_CONFIG.endpoints.emails.list}/templates/${id}/preview`, variableValues);
  }

  applyTemplate(id: string, variableValues: Record<string, string>): Observable<{ subject: string; body: string }> {
    return this.http.post<{ subject: string; body: string }>(`${this.apiUrl}${API_CONFIG.endpoints.emails.list}/templates/${id}/apply`, variableValues);
  }
}


