export enum PermissionType {
  READ_ONLY = 'READ_ONLY',
  READ_WRITE = 'READ_WRITE',
  HIDDEN = 'HIDDEN',
  REQUIRED = 'REQUIRED'
}

export interface FieldPermission {
  id?: string;
  entityType: string;
  fieldName: string;
  roleId: string;
  permissionType: PermissionType;
  isActive?: boolean;
  createdBy?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface PermissionMatrix {
  entityType: string;
  matrix: { [fieldName: string]: { [roleId: string]: PermissionType } };
}

export interface BulkPermissionRequest {
  entityType: string;
  roleId: string;
  permissions: { [fieldName: string]: PermissionType };
}


