import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Layout, Widget, ViewType, WidgetType } from '../models/studio.model';

@Injectable({
  providedIn: 'root'
})
export class StudioService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  // Layouts
  getLayoutsByEntityAndView(entityType: string, viewType: ViewType, userId?: string): Observable<Layout[]> {
    let params = new HttpParams();
    if (userId) {
      params = params.set('userId', userId);
    }
    return this.http.get<Layout[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.studio.layouts}/entity/${entityType}/view/${viewType}`,
      { params }
    );
  }

  getDefaultLayout(entityType: string, viewType: ViewType, userId?: string): Observable<Layout> {
    let params = new HttpParams();
    if (userId) {
      params = params.set('userId', userId);
    }
    return this.http.get<Layout>(
      `${this.apiUrl}${API_CONFIG.endpoints.studio.layouts}/entity/${entityType}/view/${viewType}/default`,
      { params }
    );
  }

  createLayout(layout: Layout): Observable<Layout> {
    return this.http.post<Layout>(
      `${this.apiUrl}${API_CONFIG.endpoints.studio.layouts}`,
      layout
    );
  }

  updateLayout(id: string, layout: Partial<Layout>): Observable<Layout> {
    return this.http.put<Layout>(
      `${this.apiUrl}${API_CONFIG.endpoints.studio.layouts}/${id}`,
      layout
    );
  }

  deleteLayout(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.studio.layouts}/${id}`
    );
  }

  // Widgets
  getAllWidgets(): Observable<Widget[]> {
    return this.http.get<Widget[]>(`${this.apiUrl}${API_CONFIG.endpoints.studio.widgets}`);
  }

  getActiveWidgets(): Observable<Widget[]> {
    return this.http.get<Widget[]>(`${this.apiUrl}${API_CONFIG.endpoints.studio.widgets}/active`);
  }

  getWidgetsByType(widgetType: WidgetType): Observable<Widget[]> {
    return this.http.get<Widget[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.studio.widgets}/type/${widgetType}`
    );
  }

  getWidgetById(id: string): Observable<Widget> {
    return this.http.get<Widget>(
      `${this.apiUrl}${API_CONFIG.endpoints.studio.widgets}/${id}`
    );
  }

  createWidget(widget: Widget): Observable<Widget> {
    return this.http.post<Widget>(
      `${this.apiUrl}${API_CONFIG.endpoints.studio.widgets}`,
      widget
    );
  }

  updateWidget(id: string, widget: Partial<Widget>): Observable<Widget> {
    return this.http.put<Widget>(
      `${this.apiUrl}${API_CONFIG.endpoints.studio.widgets}/${id}`,
      widget
    );
  }

  deleteWidget(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.studio.widgets}/${id}`
    );
  }
}


