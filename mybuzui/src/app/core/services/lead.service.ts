import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Lead, LeadCreateRequest, LeadConversionRequest } from '../models/lead.model';
import { LeadProductInterest } from '../models/lead-product-interest.model';

@Injectable({
  providedIn: 'root'
})
export class LeadService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllLeads(
    search?: string,
    status?: string,
    leadSource?: string,
    converted?: boolean,
    productId?: string
  ): Observable<Lead[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (status) {
      params = params.set('status', status);
    }
    if (leadSource) {
      params = params.set('leadSource', leadSource);
    }
    if (converted !== undefined) {
      params = params.set('converted', converted.toString());
    }
    if (productId) {
      params = params.set('productId', productId);
    }
    return this.http.get<Lead[]>(`${this.apiUrl}${API_CONFIG.endpoints.leads.list}`, { params });
  }

  getLeadById(id: string): Observable<Lead> {
    return this.http.get<Lead>(`${this.apiUrl}${API_CONFIG.endpoints.leads.get}/${id}`);
  }

  createLead(lead: LeadCreateRequest): Observable<Lead> {
    return this.http.post<Lead>(`${this.apiUrl}${API_CONFIG.endpoints.leads.create}`, lead);
  }

  updateLead(id: string, lead: Partial<Lead>): Observable<Lead> {
    return this.http.put<Lead>(`${this.apiUrl}${API_CONFIG.endpoints.leads.update}/${id}`, lead);
  }

  deleteLead(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.leads.delete}/${id}`);
  }

  convertLead(id: string, conversionRequest: LeadConversionRequest): Observable<Lead> {
    return this.http.post<Lead>(`${this.apiUrl}${API_CONFIG.endpoints.leads.convert}/${id}/convert`, conversionRequest);
  }

  // Product Interest Management
  getLeadProductInterests(leadId: string): Observable<LeadProductInterest[]> {
    return this.http.get<LeadProductInterest[]>(`${this.apiUrl}${API_CONFIG.endpoints.leads.get}/${leadId}/product-interests`);
  }

  addProductInterestToLead(leadId: string, interest: LeadProductInterest): Observable<LeadProductInterest> {
    return this.http.post<LeadProductInterest>(`${this.apiUrl}${API_CONFIG.endpoints.leads.get}/${leadId}/product-interests`, interest);
  }

  updateLeadProductInterest(leadId: string, interestId: string, interest: Partial<LeadProductInterest>): Observable<LeadProductInterest> {
    return this.http.put<LeadProductInterest>(`${this.apiUrl}${API_CONFIG.endpoints.leads.get}/${leadId}/product-interests/${interestId}`, interest);
  }

  deleteLeadProductInterest(leadId: string, interestId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.leads.get}/${leadId}/product-interests/${interestId}`);
  }
}


