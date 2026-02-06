export interface AuditLog {
  id?: string;
  entityType: string;
  entityId: string;
  action: string;
  userId?: string;
  username?: string;
  ipAddress?: string;
  userAgent?: string;
  oldValues?: string;
  newValues?: string;
  changedFields?: string;
  description?: string;
  serviceName?: string;
  requestId?: string;
  status?: string;
  errorMessage?: string;
  durationMs?: number;
  createdAt?: string;
}

export interface AuditLogPage {
  content: AuditLog[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export const AUDIT_ACTIONS = [
  'CREATE',
  'UPDATE',
  'DELETE',
  'VIEW',
  'EXPORT',
  'IMPORT',
  'LOGIN',
  'LOGOUT',
  'DOWNLOAD',
  'UPLOAD',
  'APPROVE',
  'REJECT',
  'ASSIGN',
  'CONVERT'
];

export const AUDIT_STATUSES = [
  'SUCCESS',
  'FAILURE',
  'ERROR'
];


