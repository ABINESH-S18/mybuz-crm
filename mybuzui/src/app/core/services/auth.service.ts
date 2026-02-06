import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { LoginRequest, RegisterRequest, RegisterResponse } from '../models/user.model';
import { LoginResponse } from '../models/security.model';
import { StorageService } from './storage.service';
import { TwoFactorVerifyRequest } from '../models/security.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(
    private http: HttpClient,
    private storage: StorageService
  ) {}

 login(credentials: LoginRequest): Observable<LoginResponse> {
  return this.http.post<LoginResponse>(
    `${this.apiUrl}${API_CONFIG.endpoints.auth.login}`,
    credentials,
    { withCredentials: false }   
  ).pipe(
    tap(response => {
      if (response.token && !response.requiresTwoFactor) {
        this.storage.setToken(response.token);
        this.storage.setUser(response as any);
      }
    })
  );
}

hasPermission(permission: string): boolean {
  const user = this.getCurrentUser();
  return user?.permissions?.includes(permission) ?? false;
}



  verifyTwoFactor(userId: string, code: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(
      `${this.apiUrl}${API_CONFIG.endpoints.auth.verify2FA}?userId=${userId}`,
      { code }
    ).pipe(
      tap(response => {
        if (response.token) {
          this.storage.setToken(response.token);
          this.storage.setUser({ ...response, token: response.token || '' } as any);
        }
      })
    );
  }

  register(userData: RegisterRequest): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(`${this.apiUrl}${API_CONFIG.endpoints.auth.register}`, userData);
  }

  logout(): void {
    this.storage.clear();
  }

  isAuthenticated(): boolean {
    return !!this.storage.getToken();
  }

  getToken(): string | null {
    return this.storage.getToken();
  }

  getCurrentUser(): LoginResponse | null {
    return this.storage.getUser();
  }
}


