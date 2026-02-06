import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import {
  UserSecurity,
  PasswordPolicy,
  TwoFactorSetup,
  TwoFactorVerifyRequest,
  PasswordChangeRequest
} from '../models/security.model';

@Injectable({
  providedIn: 'root'
})
export class SecurityService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  // 2FA Methods
  setupTwoFactor(userId: string): Observable<TwoFactorSetup> {
    return this.http.post<TwoFactorSetup>(
      `${this.apiUrl}${API_CONFIG.endpoints.security.twoFactorSetup}/${userId}`,
      {}
    );
  }

  enableTwoFactor(userId: string, code: string): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.security.twoFactorEnable}/${userId}`,
      { code }
    );
  }

  disableTwoFactor(userId: string, code: string): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.security.twoFactorDisable}/${userId}`,
      { code }
    );
  }

  getTwoFactorStatus(userId: string): Observable<{ enabled: boolean; method?: string }> {
    return this.http.get<{ enabled: boolean; method?: string }>(
      `${this.apiUrl}${API_CONFIG.endpoints.security.twoFactorStatus}/${userId}`
    );
  }

  // Password Policy Methods
  getAllPasswordPolicies(): Observable<PasswordPolicy[]> {
    return this.http.get<PasswordPolicy[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.security.passwordPolicies}`
    );
  }

  getDefaultPasswordPolicy(): Observable<PasswordPolicy> {
    return this.http.get<PasswordPolicy>(
      `${this.apiUrl}${API_CONFIG.endpoints.security.passwordPolicies}/default`
    );
  }

  createPasswordPolicy(policy: PasswordPolicy): Observable<PasswordPolicy> {
    return this.http.post<PasswordPolicy>(
      `${this.apiUrl}${API_CONFIG.endpoints.security.passwordPolicies}`,
      policy
    );
  }

  updatePasswordPolicy(id: string, policy: Partial<PasswordPolicy>): Observable<PasswordPolicy> {
    return this.http.put<PasswordPolicy>(
      `${this.apiUrl}${API_CONFIG.endpoints.security.passwordPolicies}/${id}`,
      policy
    );
  }

  // User Security Methods
  getUserSecurity(userId: string): Observable<UserSecurity> {
    return this.http.get<UserSecurity>(
      `${this.apiUrl}${API_CONFIG.endpoints.security.userSecurity}/${userId}`
    );
  }

  // Password Change
  changePassword(userId: string, request: PasswordChangeRequest): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.auth.changePassword}/${userId}`,
      request
    );
  }
}


