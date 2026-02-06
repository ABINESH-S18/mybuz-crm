export interface Permission {
  id?: string;
  resource: string;
  action: string;
  description?: string;
  isSystem?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface Role {
  id?: string;
  name: string;
  description?: string;
  isSystem?: boolean;
  isActive?: boolean;
  permissions?: Permission[];
  createdAt?: string;
  updatedAt?: string;
}

export interface UserRole {
  id?: string;
  userId: string;
  roleId: string;
  role?: Role;
  createdAt?: string;
}

export interface RoleCreateRequest {
  name: string;
  description?: string;
  isSystem?: boolean;
  isActive?: boolean;
  permissions?: Permission[];
}

export interface PermissionCreateRequest {
  resource: string;
  action: string;
  description?: string;
  isSystem?: boolean;
}

export const RESOURCES = [
  'Account',
  'Contact',
  'Lead',
  'Opportunity',
  'Case',
  'User',
  'Role',
  'Permission',
  'Setting',
  'Report',
  'Workflow',
  'Integration',
  'Activity',
  'Document',
  'Event',
  'Email',
  'Product',
  'Quote',
  'Campaign',
  'Invoice',
  'Notification'
];

export const ACTIONS = [
  'create',
  'read',
  'update',
  'delete',
  'list',
  'export',
  'import',
  'convert',
  'assign',
  'approve',
  'reject'
];


