import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Setting, SettingCreateRequest } from '../models/setting.model';

@Injectable({
  providedIn: 'root'
})
export class SettingService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllSettings(search?: string, category?: string, group?: string): Observable<Setting[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (category) {
      params = params.set('category', category);
    }
    if (group) {
      params = params.set('group', group);
    }
    return this.http.get<Setting[]>(`${this.apiUrl}${API_CONFIG.endpoints.settings.list}`, { params });
  }

  getPublicSettings(): Observable<Setting[]> {
    return this.http.get<Setting[]>(`${this.apiUrl}${API_CONFIG.endpoints.settings.public}`);
  }

  getCategories(): Observable<string[]> {
    return this.http.get<string[]>(`${this.apiUrl}${API_CONFIG.endpoints.settings.categories}`);
  }

  getSettingById(id: string): Observable<Setting> {
    return this.http.get<Setting>(`${this.apiUrl}${API_CONFIG.endpoints.settings.get}/${id}`);
  }

  getSettingByCategoryAndKey(category: string, key: string): Observable<Setting> {
    return this.http.get<Setting>(`${this.apiUrl}${API_CONFIG.endpoints.settings.byCategoryAndKey}/${category}/${key}`);
  }

  getSettingsMapByCategory(category: string): Observable<Record<string, string>> {
    return this.http.get<Record<string, string>>(`${this.apiUrl}${API_CONFIG.endpoints.settings.map}/${category}/map`);
  }

  createSetting(setting: SettingCreateRequest): Observable<Setting> {
    return this.http.post<Setting>(`${this.apiUrl}${API_CONFIG.endpoints.settings.create}`, setting);
  }

  updateSetting(id: string, setting: Partial<Setting>): Observable<Setting> {
    return this.http.put<Setting>(`${this.apiUrl}${API_CONFIG.endpoints.settings.update}/${id}`, setting);
  }

  updateSettingByCategoryAndKey(category: string, key: string, value: string): Observable<Setting> {
    return this.http.put<Setting>(`${this.apiUrl}${API_CONFIG.endpoints.settings.byCategoryAndKey}/${category}/${key}`, { value });
  }

  bulkUpdate(settingsByCategory: Record<string, Record<string, string>>): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}${API_CONFIG.endpoints.settings.bulk}`, settingsByCategory);
  }

  deleteSetting(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.settings.delete}/${id}`);
  }
}


