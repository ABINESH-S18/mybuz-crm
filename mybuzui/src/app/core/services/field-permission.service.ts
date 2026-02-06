import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { FieldPermission, PermissionMatrix, BulkPermissionRequest, PermissionType } from '../models/field-permission.model';

@Injectable({
  providedIn: 'root'
})
export class FieldPermissionService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getPermissionsByEntityType(entityType: string): Observable<FieldPermission[]> {
    return this.http.get<FieldPermission[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.entity}/${entityType}`
    );
  }

  getPermissionsByRole(entityType: string, roleId: string): Observable<FieldPermission[]> {
    return this.http.get<FieldPermission[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.entity}/${entityType}/role/${roleId}`
    );
  }

  getFieldPermissionsForRole(entityType: string, roleId: string): Observable<{ [key: string]: PermissionType }> {
    return this.http.get<{ [key: string]: PermissionType }>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.entity}/${entityType}/role/${roleId}/map`
    );
  }

  getFieldPermissionsForRoles(entityType: string, roleIds: string[]): Observable<{ [key: string]: PermissionType }> {
    return this.http.post<{ [key: string]: PermissionType }>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.entity}/${entityType}/roles`,
      roleIds
    );
  }

  getPermissionMatrix(entityType: string, roleIds: string[], fieldNames: string[]): Observable<PermissionMatrix> {
    return this.http.post<PermissionMatrix>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.matrix}`,
      { entityType, roleIds, fieldNames }
    );
  }

  createPermission(permission: FieldPermission): Observable<FieldPermission> {
    return this.http.post<FieldPermission>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.base}`,
      permission
    );
  }

  updatePermission(id: string, permission: Partial<FieldPermission>): Observable<FieldPermission> {
    return this.http.put<FieldPermission>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.base}/${id}`,
      permission
    );
  }

  bulkUpdatePermissions(request: BulkPermissionRequest): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.bulk}`,
      request
    );
  }

  deletePermission(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.base}/${id}`
    );
  }

  deletePermissionsByRole(entityType: string, roleId: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.entity}/${entityType}/role/${roleId}`
    );
  }

  canRead(entityType: string, fieldName: string, roleIds: string[]): Observable<boolean> {
    return this.http.post<boolean>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.check}/read`,
      { entityType, fieldName, roleIds }
    );
  }

  canWrite(entityType: string, fieldName: string, roleIds: string[]): Observable<boolean> {
    return this.http.post<boolean>(
      `${this.apiUrl}${API_CONFIG.endpoints.fieldPermissions.check}/write`,
      { entityType, fieldName, roleIds }
    );
  }
}


