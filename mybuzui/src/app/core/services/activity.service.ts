import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Activity, ActivityCreateRequest } from '../models/activity.model';

@Injectable({
  providedIn: 'root'
})
export class ActivityService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllActivities(type?: string, search?: string, status?: string, priority?: string): Observable<Activity[]> {
    let params = new HttpParams();
    if (type) {
      params = params.set('type', type);
    }
    if (search) {
      params = params.set('search', search);
    }
    if (status) {
      params = params.set('status', status);
    }
    if (priority) {
      params = params.set('priority', priority);
    }
    return this.http.get<Activity[]>(`${this.apiUrl}${API_CONFIG.endpoints.activities.list}`, { params });
  }

  getActivityById(id: string): Observable<Activity> {
    return this.http.get<Activity>(`${this.apiUrl}${API_CONFIG.endpoints.activities.get}/${id}`);
  }

  getActivitiesByRelated(module: string, relatedId: string): Observable<Activity[]> {
    return this.http.get<Activity[]>(`${this.apiUrl}${API_CONFIG.endpoints.activities.byRelated}/${module}/${relatedId}`);
  }

  getActivitiesByAssigned(userId: string): Observable<Activity[]> {
    return this.http.get<Activity[]>(`${this.apiUrl}${API_CONFIG.endpoints.activities.byAssigned}/${userId}`);
  }

  createActivity(activity: ActivityCreateRequest): Observable<Activity> {
    return this.http.post<Activity>(`${this.apiUrl}${API_CONFIG.endpoints.activities.create}`, activity);
  }

  updateActivity(id: string, activity: Partial<Activity>): Observable<Activity> {
    return this.http.put<Activity>(`${this.apiUrl}${API_CONFIG.endpoints.activities.update}/${id}`, activity);
  }

  deleteActivity(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.activities.delete}/${id}`);
  }
}


