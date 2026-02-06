import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Opportunity, OpportunityCreateRequest, KanbanBoard, UpdateStageRequest } from '../models/opportunity.model';
import { OpportunityProduct } from '../models/opportunity-product.model';

@Injectable({
  providedIn: 'root'
})
export class OpportunityService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllOpportunities(search?: string, salesStage?: string): Observable<Opportunity[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (salesStage) {
      params = params.set('salesStage', salesStage);
    }
    return this.http.get<Opportunity[]>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.list}`, { params });
  }

  getPipeline(): Observable<Opportunity[]> {
    return this.http.get<Opportunity[]>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.pipeline}`);
  }

  getOpportunityById(id: string): Observable<Opportunity> {
    return this.http.get<Opportunity>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.get}/${id}`);
  }

  getOpportunitiesByAccount(accountId: string): Observable<Opportunity[]> {
    return this.http.get<Opportunity[]>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.byAccount}/${accountId}`);
  }

  getOpportunitiesByContact(contactId: string): Observable<Opportunity[]> {
    return this.http.get<Opportunity[]>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.byContact}/${contactId}`);
  }

  createOpportunity(opportunity: OpportunityCreateRequest): Observable<Opportunity> {
    return this.http.post<Opportunity>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.create}`, opportunity);
  }

  updateOpportunity(id: string, opportunity: Partial<Opportunity>): Observable<Opportunity> {
    return this.http.put<Opportunity>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.update}/${id}`, opportunity);
  }

  deleteOpportunity(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.delete}/${id}`);
  }

  getKanbanBoard(): Observable<KanbanBoard> {
    return this.http.get<KanbanBoard>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.list}/kanban`);
  }

  updateStage(id: string, updateStage: UpdateStageRequest): Observable<Opportunity> {
    return this.http.patch<Opportunity>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.update}/${id}/stage`, updateStage);
  }

  // Product Management
  getOpportunityProducts(opportunityId: string): Observable<OpportunityProduct[]> {
    return this.http.get<OpportunityProduct[]>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.update}/${opportunityId}/products`);
  }

  addProductToOpportunity(opportunityId: string, product: OpportunityProduct): Observable<OpportunityProduct> {
    return this.http.post<OpportunityProduct>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.update}/${opportunityId}/products`, product);
  }

  updateOpportunityProduct(opportunityId: string, productId: string, product: Partial<OpportunityProduct>): Observable<OpportunityProduct> {
    return this.http.put<OpportunityProduct>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.update}/${opportunityId}/products/${productId}`, product);
  }

  deleteOpportunityProduct(opportunityId: string, productId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.opportunities.update}/${opportunityId}/products/${productId}`);
  }
}


