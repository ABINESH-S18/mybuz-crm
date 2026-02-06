import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, BehaviorSubject, of } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { API_CONFIG } from '../config/api.config';
import { Notification, NotificationCreateRequest } from '../models/notification.model';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  private readonly apiUrl = API_CONFIG.baseUrl;

  // ✅ Single source of truth
  private unreadCountSubject = new BehaviorSubject<number>(0);
  unreadCount$ = this.unreadCountSubject.asObservable();

  constructor(private http: HttpClient) {}

  // -----------------------------
  // Notifications list (MANUAL)
  // -----------------------------
  getNotificationsByUser(
    userId: string,
    type?: string,
    channel?: string,
    unreadOnly?: boolean,
    search?: string
  ): Observable<Notification[]> {

    if (!userId) return of([]);

    let params = new HttpParams();
    if (type) params = params.set('type', type);
    if (channel) params = params.set('channel', channel);
    if (unreadOnly) params = params.set('unreadOnly', 'true');
    if (search) params = params.set('search', search);

    return this.http.get<Notification[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.notifications.list}/${userId}`,
      { params }
    ).pipe(
      catchError(() => of([]))
    );
  }

  // -----------------------------
  // Unread count API
  // -----------------------------
  getUnreadCount(userId: string): Observable<number> {
    if (!userId) return of(0);

    return this.http.get<number>(
      `${this.apiUrl}${API_CONFIG.endpoints.notifications.unreadCount}/${userId}/unread/count`
    ).pipe(
      catchError(() => of(0))
    );
  }

  // -----------------------------
  // Update unread count (MANUAL)
  // -----------------------------
  updateUnreadCount(userId: string): void {
    if (!userId) {
      this.unreadCountSubject.next(0);
      return;
    }

    this.getUnreadCount(userId)
      .pipe(tap(count => this.unreadCountSubject.next(count)))
      .subscribe();
  }

  // -----------------------------
  // Actions
  // -----------------------------
  markAsRead(id: string): Observable<void> {
    if (!id) return of();

    return this.http.put<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.notifications.markRead}/${id}/read`,
      {}
    ).pipe(catchError(() => of()));
  }

  markAllAsRead(userId: string): Observable<void> {
    if (!userId) return of();

    return this.http.put<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.notifications.markAllRead}/${userId}/read-all`,
      {}
    ).pipe(catchError(() => of()));
  }

  deleteNotification(id: string): Observable<void> {
    if (!id) return of();

    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.notifications.delete}/${id}`
    ).pipe(catchError(() => of()));
  }
}
