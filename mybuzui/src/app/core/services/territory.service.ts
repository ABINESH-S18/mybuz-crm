import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Territory, TerritoryAssignment } from '../models/territory.model';

@Injectable({
  providedIn: 'root'
})
export class TerritoryService {
  private apiUrl = `${API_CONFIG.baseUrl}/territories`;

  constructor(private http: HttpClient) {}

  getAllTerritories(
    type?: string,
    region?: string,
    country?: string,
    state?: string,
    city?: string,
    industry?: string
  ): Observable<Territory[]> {
    let params = new HttpParams();
    if (type) params = params.set('type', type);
    if (region) params = params.set('region', region);
    if (country) params = params.set('country', country);
    if (state) params = params.set('state', state);
    if (city) params = params.set('city', city);
    if (industry) params = params.set('industry', industry);

    return this.http.get<Territory[]>(this.apiUrl, { params });
  }

  getTerritoryById(id: string): Observable<Territory> {
    return this.http.get<Territory>(`${this.apiUrl}/${id}`);
  }

  getChildTerritories(id: string): Observable<Territory[]> {
    return this.http.get<Territory[]>(`${this.apiUrl}/${id}/children`);
  }

  createTerritory(territory: Territory): Observable<Territory> {
    return this.http.post<Territory>(this.apiUrl, territory);
  }

  updateTerritory(id: string, territory: Partial<Territory>): Observable<Territory> {
    return this.http.put<Territory>(`${this.apiUrl}/${id}`, territory);
  }

  deleteTerritory(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getTerritoryAssignments(territoryId: string): Observable<TerritoryAssignment[]> {
    return this.http.get<TerritoryAssignment[]>(`${this.apiUrl}/${territoryId}/assignments`);
  }

  assignUser(territoryId: string, assignment: TerritoryAssignment): Observable<TerritoryAssignment> {
    return this.http.post<TerritoryAssignment>(`${this.apiUrl}/${territoryId}/assignments`, assignment);
  }

  getUserAssignments(userId: string): Observable<TerritoryAssignment[]> {
    return this.http.get<TerritoryAssignment[]>(`${this.apiUrl}/users/${userId}/assignments`);
  }
}


