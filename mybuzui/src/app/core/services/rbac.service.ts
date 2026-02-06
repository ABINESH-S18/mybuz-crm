import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Role, Permission, UserRole, RoleCreateRequest, PermissionCreateRequest } from '../models/rbac.model';

@Injectable({
  providedIn: 'root'
})
export class RbacService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  // Role methods
  getAllRoles(search?: string, activeOnly?: boolean): Observable<Role[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (activeOnly) {
      params = params.set('activeOnly', 'true');
    }
    return this.http.get<Role[]>(`${this.apiUrl}${API_CONFIG.endpoints.roles.list}`, { params });
  }

  getRoleById(id: string): Observable<Role> {
    return this.http.get<Role>(`${this.apiUrl}${API_CONFIG.endpoints.roles.get}/${id}`);
  }

  createRole(role: RoleCreateRequest): Observable<Role> {
    return this.http.post<Role>(`${this.apiUrl}${API_CONFIG.endpoints.roles.create}`, role);
  }

  updateRole(id: string, role: Partial<Role>): Observable<Role> {
    return this.http.put<Role>(`${this.apiUrl}${API_CONFIG.endpoints.roles.update}/${id}`, role);
  }

  deleteRole(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.roles.delete}/${id}`);
  }

  // Permission methods
  getAllPermissions(search?: string, resource?: string): Observable<Permission[]> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    if (resource) {
      params = params.set('resource', resource);
    }
    return this.http.get<Permission[]>(`${this.apiUrl}${API_CONFIG.endpoints.permissions.list}`, { params });
  }

  getResources(): Observable<string[]> {
    return this.http.get<string[]>(`${this.apiUrl}${API_CONFIG.endpoints.permissions.resources}`);
  }

  getPermissionById(id: string): Observable<Permission> {
    return this.http.get<Permission>(`${this.apiUrl}${API_CONFIG.endpoints.permissions.get}/${id}`);
  }

  createPermission(permission: PermissionCreateRequest): Observable<Permission> {
    return this.http.post<Permission>(`${this.apiUrl}${API_CONFIG.endpoints.permissions.create}`, permission);
  }

  updatePermission(id: string, permission: Partial<Permission>): Observable<Permission> {
    return this.http.put<Permission>(`${this.apiUrl}${API_CONFIG.endpoints.permissions.update}/${id}`, permission);
  }

  deletePermission(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.permissions.delete}/${id}`);
  }

  // User Role methods
  getUserRoles(userId: string): Observable<UserRole[]> {
    return this.http.get<UserRole[]>(`${this.apiUrl}${API_CONFIG.endpoints.userRoles.list}/user/${userId}`);
  }

  assignRoleToUser(userId: string, roleId: string): Observable<UserRole> {
    return this.http.post<UserRole>(`${this.apiUrl}${API_CONFIG.endpoints.userRoles.assign}/user/${userId}/role/${roleId}`, {});
  }

  removeRoleFromUser(userId: string, roleId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.userRoles.remove}/user/${userId}/role/${roleId}`);
  }

  removeAllRolesFromUser(userId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${API_CONFIG.endpoints.userRoles.remove}/user/${userId}`);
  }

  getUserPermissions(userId: string): Observable<Set<string>> {
    return this.http.get<Set<string>>(`${this.apiUrl}${API_CONFIG.endpoints.userRoles.permissions}/user/${userId}/permissions`);
  }

  checkPermission(userId: string, resource: string, action: string): Observable<boolean> {
    let params = new HttpParams()
      .set('resource', resource)
      .set('action', action);
    return this.http.get<boolean>(`${this.apiUrl}${API_CONFIG.endpoints.userRoles.check}/user/${userId}/check`, { params });
  }
}


