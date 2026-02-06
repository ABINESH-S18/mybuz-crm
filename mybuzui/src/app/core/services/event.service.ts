import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Event, EventCreateRequest } from '../models/event.model';

@Injectable({
  providedIn: 'root'
})
export class EventService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllEvents(search?: string, status?: string, eventType?: string, start?: string, end?: string): Observable<Event[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (status) {
      params = params.set('status', status);
    }
    if (eventType) {
      params = params.set('eventType', eventType);
    }
    if (start) {
      params = params.set('start', start);
    }
    if (end) {
      params = params.set('end', end);
    }
    return this.http.get<Event[]>(`${this.apiUrl}${API_CONFIG.endpoints.events.list}`, { params });
  }

  getUpcomingEvents(days: number = 7): Observable<Event[]> {
    return this.http.get<Event[]>(`${this.apiUrl}${API_CONFIG.endpoints.events.upcoming}`, {
      params: { days: days.toString() }
    });
  }

  getEventById(id: string): Observable<Event> {
    return this.http.get<Event>(`${this.apiUrl}${API_CONFIG.endpoints.events.get}/${id}`);
  }

  getEventsByDateRange(start: string, end: string): Observable<Event[]> {
    return this.http.get<Event[]>(`${this.apiUrl}${API_CONFIG.endpoints.events.byDateRange}`, {
      params: { start, end }
    });
  }

  getEventsByOrganizer(organizerId: string): Observable<Event[]> {
    return this.http.get<Event[]>(`${this.apiUrl}${API_CONFIG.endpoints.events.byOrganizer}/${organizerId}`);
  }

  getEventsByRelated(module: string, relatedId: string): Observable<Event[]> {
    return this.http.get<Event[]>(`${this.apiUrl}${API_CONFIG.endpoints.events.byRelated}/${module}/${relatedId}`);
  }

  createEvent(event: EventCreateRequest): Observable<Event> {
    return this.http.post<Event>(`${this.apiUrl}${API_CONFIG.endpoints.events.create}`, event);
  }

  updateEvent(id: string, event: Partial<Event>): Observable<Event> {
    return this.http.put<Event>(`${this.apiUrl}${API_CONFIG.endpoints.events.update}/${id}`, event);
  }

  deleteEvent(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.events.delete}/${id}`);
  }
}


