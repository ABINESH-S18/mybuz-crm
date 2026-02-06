import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { ACLRule, PermissionCheck } from '../models/security-group.model';

@Injectable({
  providedIn: 'root'
})
export class ACLService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getACLRulesBySecurityGroup(groupId: string): Observable<ACLRule[]> {
    return this.http.get<ACLRule[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.acl.group}/${groupId}/rules`
    );
  }

  getACLRuleById(id: string): Observable<ACLRule> {
    return this.http.get<ACLRule>(
      `${this.apiUrl}${API_CONFIG.endpoints.acl.base}/${id}`
    );
  }

  createACLRule(rule: ACLRule): Observable<ACLRule> {
    return this.http.post<ACLRule>(
      `${this.apiUrl}${API_CONFIG.endpoints.acl.base}`,
      rule
    );
  }

  updateACLRule(id: string, rule: Partial<ACLRule>): Observable<ACLRule> {
    return this.http.put<ACLRule>(
      `${this.apiUrl}${API_CONFIG.endpoints.acl.base}/${id}`,
      rule
    );
  }

  deleteACLRule(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.acl.base}/${id}`
    );
  }

  checkPermission(check: PermissionCheck): Observable<PermissionCheck> {
    return this.http.post<PermissionCheck>(
      `${this.apiUrl}${API_CONFIG.endpoints.acl.check}`,
      check
    );
  }
}


