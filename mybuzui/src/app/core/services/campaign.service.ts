import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Campaign, CampaignCreateRequest, CampaignMember } from '../models/campaign.model';
import { CampaignProduct } from '../models/campaign-product.model';

@Injectable({
  providedIn: 'root'
})
export class CampaignService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllCampaigns(search?: string, status?: string, type?: string, productId?: string): Observable<Campaign[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (status) {
      params = params.set('status', status);
    }
    if (type) {
      params = params.set('type', type);
    }
    if (productId) {
      params = params.set('productId', productId);
    }
    return this.http.get<Campaign[]>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.list}`, { params });
  }

  getCampaignById(id: string): Observable<Campaign> {
    return this.http.get<Campaign>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.get}/${id}`);
  }

  getCampaignsByUser(userId: string): Observable<Campaign[]> {
    return this.http.get<Campaign[]>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.byUser}/${userId}`);
  }

  getCampaignMembers(campaignId: string): Observable<CampaignMember[]> {
    return this.http.get<CampaignMember[]>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.get}/${campaignId}/members`);
  }

  createCampaign(campaign: CampaignCreateRequest): Observable<Campaign> {
    return this.http.post<Campaign>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.create}`, campaign);
  }

  updateCampaign(id: string, campaign: Partial<Campaign>): Observable<Campaign> {
    return this.http.put<Campaign>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.update}/${id}`, campaign);
  }

  deleteCampaign(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.delete}/${id}`);
  }

  addCampaignMember(campaignId: string, member: CampaignMember): Observable<CampaignMember> {
    return this.http.post<CampaignMember>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.get}/${campaignId}/members`, member);
  }

  removeCampaignMember(campaignId: string, memberId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.get}/${campaignId}/members/${memberId}`);
  }

  // Product Management
  getCampaignProducts(campaignId: string): Observable<CampaignProduct[]> {
    return this.http.get<CampaignProduct[]>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.get}/${campaignId}/products`);
  }

  addProductToCampaign(campaignId: string, product: CampaignProduct): Observable<CampaignProduct> {
    return this.http.post<CampaignProduct>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.get}/${campaignId}/products`, product);
  }

  updateCampaignProduct(campaignId: string, productId: string, product: Partial<CampaignProduct>): Observable<CampaignProduct> {
    return this.http.put<CampaignProduct>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.get}/${campaignId}/products/${productId}`, product);
  }

  deleteCampaignProduct(campaignId: string, productId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.campaigns.get}/${campaignId}/products/${productId}`);
  }
}


