import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Favorite } from '../models/favorite.model';

@Injectable({
  providedIn: 'root'
})
export class FavoriteService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getUserFavorites(userId: string): Observable<Favorite[]> {
    return this.http.get<Favorite[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.favorites.user}/${userId}`
    );
  }

  getUserFavoritesByEntityType(userId: string, entityType: string): Observable<Favorite[]> {
    return this.http.get<Favorite[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.favorites.user}/${userId}/entity/${entityType}`
    );
  }

  getFavorite(userId: string, entityType: string, entityId: string): Observable<Favorite> {
    return this.http.get<Favorite>(
      `${this.apiUrl}${API_CONFIG.endpoints.favorites.user}/${userId}/entity/${entityType}/${entityId}`
    );
  }

  isFavorite(userId: string, entityType: string, entityId: string): Observable<boolean> {
    return this.http.get<boolean>(
      `${this.apiUrl}${API_CONFIG.endpoints.favorites.check}/${userId}/entity/${entityType}/${entityId}/check`
    );
  }

  addFavorite(favorite: Favorite): Observable<Favorite> {
    return this.http.post<Favorite>(
      `${this.apiUrl}${API_CONFIG.endpoints.favorites.base}`,
      favorite
    );
  }

  updateFavorite(id: string, favorite: Partial<Favorite>): Observable<Favorite> {
    return this.http.put<Favorite>(
      `${this.apiUrl}${API_CONFIG.endpoints.favorites.base}/${id}`,
      favorite
    );
  }

  removeFavorite(userId: string, entityType: string, entityId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.favorites.user}/${userId}/entity/${entityType}/${entityId}`
    );
  }

  removeFavoriteById(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.favorites.base}/${id}`
    );
  }

  getFavoriteCount(userId: string): Observable<number> {
    return this.http.get<number>(
      `${this.apiUrl}${API_CONFIG.endpoints.favorites.count}/${userId}/count`
    );
  }

  getFavoriteCountByEntityType(userId: string, entityType: string): Observable<number> {
    return this.http.get<number>(
      `${this.apiUrl}${API_CONFIG.endpoints.favorites.count}/${userId}/entity/${entityType}/count`
    );
  }
}


