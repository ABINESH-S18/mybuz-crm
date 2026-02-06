import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { BusinessHours, Holiday, BusinessHoursCheck } from '../models/business-hours.model';

@Injectable({
  providedIn: 'root'
})
export class BusinessHoursService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getBusinessHoursByEntityType(entityType: string): Observable<BusinessHours[]> {
    return this.http.get<BusinessHours[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.businessHours.entity}/${entityType}`
    );
  }

  getBusinessHoursByEntity(entityType: string, entityId: string): Observable<BusinessHours> {
    return this.http.get<BusinessHours>(
      `${this.apiUrl}${API_CONFIG.endpoints.businessHours.entity}/${entityType}/${entityId}`
    );
  }

  getDefaultBusinessHours(): Observable<BusinessHours> {
    return this.http.get<BusinessHours>(
      `${this.apiUrl}${API_CONFIG.endpoints.businessHours.default}`
    );
  }

  getBusinessHoursById(id: string): Observable<BusinessHours> {
    return this.http.get<BusinessHours>(
      `${this.apiUrl}${API_CONFIG.endpoints.businessHours.base}/${id}`
    );
  }

  createBusinessHours(businessHours: BusinessHours): Observable<BusinessHours> {
    return this.http.post<BusinessHours>(
      `${this.apiUrl}${API_CONFIG.endpoints.businessHours.base}`,
      businessHours
    );
  }

  updateBusinessHours(id: string, businessHours: Partial<BusinessHours>): Observable<BusinessHours> {
    return this.http.put<BusinessHours>(
      `${this.apiUrl}${API_CONFIG.endpoints.businessHours.base}/${id}`,
      businessHours
    );
  }

  deleteBusinessHours(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.businessHours.base}/${id}`
    );
  }

  checkBusinessHours(entityType?: string, entityId?: string, checkTime?: Date): Observable<BusinessHoursCheck> {
    let params = new HttpParams();
    if (entityType) params = params.set('entityType', entityType);
    if (entityId) params = params.set('entityId', entityId);
    if (checkTime) params = params.set('checkTime', checkTime.toISOString());
    
    return this.http.get<BusinessHoursCheck>(
      `${this.apiUrl}${API_CONFIG.endpoints.businessHours.check}`,
      { params }
    );
  }
}


