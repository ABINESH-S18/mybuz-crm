import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { SecurityGroup, ACLRule, PermissionCheck } from '../models/security-group.model';

@Injectable({
  providedIn: 'root'
})
export class SecurityGroupService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllSecurityGroups(): Observable<SecurityGroup[]> {
    return this.http.get<SecurityGroup[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.securityGroups.base}`
    );
  }

  getSecurityGroupById(id: string): Observable<SecurityGroup> {
    return this.http.get<SecurityGroup>(
      `${this.apiUrl}${API_CONFIG.endpoints.securityGroups.base}/${id}`
    );
  }

  createSecurityGroup(group: SecurityGroup): Observable<SecurityGroup> {
    return this.http.post<SecurityGroup>(
      `${this.apiUrl}${API_CONFIG.endpoints.securityGroups.base}`,
      group
    );
  }

  updateSecurityGroup(id: string, group: Partial<SecurityGroup>): Observable<SecurityGroup> {
    return this.http.put<SecurityGroup>(
      `${this.apiUrl}${API_CONFIG.endpoints.securityGroups.base}/${id}`,
      group
    );
  }

  deleteSecurityGroup(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.securityGroups.base}/${id}`
    );
  }

  addUserToGroup(groupId: string, userId: string, isPrimary: boolean = false): Observable<void> {
    let params = new HttpParams().set('isPrimary', isPrimary.toString());
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.securityGroups.base}/${groupId}/users/${userId}`,
      {},
      { params }
    );
  }

  removeUserFromGroup(groupId: string, userId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.securityGroups.base}/${groupId}/users/${userId}`
    );
  }

  getUserSecurityGroups(userId: string): Observable<string[]> {
    return this.http.get<string[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.securityGroups.user}/${userId}`
    );
  }
}


