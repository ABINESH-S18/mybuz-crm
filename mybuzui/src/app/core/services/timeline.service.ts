import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { ActivityTimeline, TimelineFilter } from '../models/timeline.model';
import { Page } from '../models/common.model';

@Injectable({
  providedIn: 'root'
})
export class TimelineService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  createActivity(activity: ActivityTimeline): Observable<ActivityTimeline> {
    return this.http.post<ActivityTimeline>(
      `${this.apiUrl}${API_CONFIG.endpoints.timeline.base}`,
      activity
    );
  }

  getTimelineForEntity(entityType: string, entityId: string, page: number = 0, size: number = 50): Observable<Page<ActivityTimeline>> {
    return this.http.get<Page<ActivityTimeline>>(
      `${this.apiUrl}${API_CONFIG.endpoints.timeline.entity}/${entityType}/${entityId}`,
      { params: { page: page.toString(), size: size.toString() } }
    );
  }

  getAllTimelineForEntity(entityType: string, entityId: string): Observable<ActivityTimeline[]> {
    return this.http.get<ActivityTimeline[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.timeline.entity}/${entityType}/${entityId}/all`
    );
  }

  getFilteredTimeline(filter: TimelineFilter): Observable<Page<ActivityTimeline>> {
    return this.http.post<Page<ActivityTimeline>>(
      `${this.apiUrl}${API_CONFIG.endpoints.timeline.filter}`,
      filter
    );
  }

  getActivityCount(entityType: string, entityId: string): Observable<number> {
    return this.http.get<number>(
      `${this.apiUrl}${API_CONFIG.endpoints.timeline.entity}/${entityType}/${entityId}/count`
    );
  }

  getActivityStats(entityType: string, entityId: string): Observable<{ [key: string]: number }> {
    return this.http.get<{ [key: string]: number }>(
      `${this.apiUrl}${API_CONFIG.endpoints.timeline.entity}/${entityType}/${entityId}/stats`
    );
  }

  deleteActivity(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.timeline.base}/${id}`
    );
  }

  deleteActivitiesForEntity(entityType: string, entityId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.timeline.entity}/${entityType}/${entityId}`
    );
  }
}


