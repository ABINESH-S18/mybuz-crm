export enum AccessLevel {
  NONE = 'NONE',
  READ = 'READ',
  WRITE = 'WRITE',
  DELETE = 'DELETE',
  ALL = 'ALL'
}

export interface SecurityGroup {
  id?: string;
  groupName: string;
  description?: string;
  isActive?: boolean;
  isSystem?: boolean;
  createdAt?: string;
  updatedAt?: string;
  aclRules?: ACLRule[];
  userCount?: number;
}

export interface ACLRule {
  id?: string;
  securityGroupId: string;
  entityType: string;
  entityId?: string;
  resourceType: string;
  resourceId?: string;
  accessLevel: AccessLevel;
  fieldAccess?: string; // JSON
  conditions?: string; // JSON
  priority?: number;
  isActive?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface PermissionCheck {
  userId: string;
  entityType: string;
  entityId?: string;
  resourceType: string;
  resourceId?: string;
  requestedAccess: AccessLevel;
  hasPermission?: boolean;
  reason?: string;
  appliedRule?: ACLRule;
}


