import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Holiday } from '../models/business-hours.model';

@Injectable({
  providedIn: 'root'
})
export class HolidayService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getHolidaysByEntityType(entityType: string): Observable<Holiday[]> {
    return this.http.get<Holiday[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.holidays.entity}/${entityType}`
    );
  }

  getHolidaysBetweenDates(startDate: string, endDate: string): Observable<Holiday[]> {
    let params = new HttpParams()
      .set('startDate', startDate)
      .set('endDate', endDate);
    
    return this.http.get<Holiday[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.holidays.range}`,
      { params }
    );
  }

  getHolidayById(id: string): Observable<Holiday> {
    return this.http.get<Holiday>(
      `${this.apiUrl}${API_CONFIG.endpoints.holidays.base}/${id}`
    );
  }

  createHoliday(holiday: Holiday): Observable<Holiday> {
    return this.http.post<Holiday>(
      `${this.apiUrl}${API_CONFIG.endpoints.holidays.base}`,
      holiday
    );
  }

  updateHoliday(id: string, holiday: Partial<Holiday>): Observable<Holiday> {
    return this.http.put<Holiday>(
      `${this.apiUrl}${API_CONFIG.endpoints.holidays.base}/${id}`,
      holiday
    );
  }

  deleteHoliday(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.holidays.base}/${id}`
    );
  }
}


