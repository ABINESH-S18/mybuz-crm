import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { SalesForecast, ForecastSummary } from '../models/sales-forecast.model';

@Injectable({
  providedIn: 'root'
})
export class SalesForecastService {
  private apiUrl = `${API_CONFIG.baseUrl}/sales-forecasts`;

  constructor(private http: HttpClient) {}

  getAllForecasts(
    forecastType?: string,
    status?: string,
    territoryId?: string,
    userId?: string,
    startDate?: string,
    endDate?: string
  ): Observable<SalesForecast[]> {
    let params = new HttpParams();
    if (forecastType) params = params.set('forecastType', forecastType);
    if (status) params = params.set('status', status);
    if (territoryId) params = params.set('territoryId', territoryId);
    if (userId) params = params.set('userId', userId);
    if (startDate) params = params.set('startDate', startDate);
    if (endDate) params = params.set('endDate', endDate);

    return this.http.get<SalesForecast[]>(this.apiUrl, { params });
  }

  getForecastById(id: string): Observable<SalesForecast> {
    return this.http.get<SalesForecast>(`${this.apiUrl}/${id}`);
  }

  createForecast(forecast: SalesForecast): Observable<SalesForecast> {
    return this.http.post<SalesForecast>(this.apiUrl, forecast);
  }

  updateForecast(id: string, forecast: Partial<SalesForecast>): Observable<SalesForecast> {
    return this.http.put<SalesForecast>(`${this.apiUrl}/${id}`, forecast);
  }

  deleteForecast(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getForecastSummary(id: string): Observable<ForecastSummary> {
    return this.http.get<ForecastSummary>(`${this.apiUrl}/${id}/summary`);
  }

  calculateForecast(forecastId: string): Observable<SalesForecast> {
    return this.http.post<SalesForecast>(`${this.apiUrl}/${forecastId}/calculate`, {});
  }
}


