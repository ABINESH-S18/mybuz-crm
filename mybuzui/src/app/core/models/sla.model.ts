export interface SlaEscalationRule {
  id?: string;
  escalationLevel: number;
  triggerTimeMinutes: number;
  escalationType: string; // User, Role, Notification, Email, SMS
  escalateToUserId?: string;
  escalateToRole?: string;
  notificationTemplate?: string;
  isActive?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface SlaDefinition {
  id?: string;
  name: string;
  description?: string;
  entityType: string; // Case, Task, etc.
  priority?: string; // High, Medium, Low
  caseType?: string;
  firstResponseTimeMinutes: number;
  resolutionTimeMinutes: number;
  businessHoursOnly?: boolean;
  timezone?: string;
  isActive?: boolean;
  escalationRules?: SlaEscalationRule[];
  createdAt?: string;
  updatedAt?: string;
}

export interface SlaTracking {
  id?: string;
  entityId: string;
  entityType: string;
  slaDefinitionId?: string;
  firstResponseDeadline?: string;
  firstResponseActual?: string;
  firstResponseStatus?: string; // Pending, Met, Breached
  firstResponseBreachMinutes?: number;
  resolutionDeadline?: string;
  resolutionActual?: string;
  resolutionStatus?: string; // Pending, Met, Breached
  resolutionBreachMinutes?: number;
  currentEscalationLevel?: number;
  lastEscalationTime?: string;
  isBreached?: boolean;
  breachTime?: string;
  createdAt?: string;
  updatedAt?: string;
}

export const ENTITY_TYPES = [
  'Case',
  'Task',
  'Opportunity'
];

export const PRIORITIES = [
  'High',
  'Medium',
  'Low'
];

export const ESCALATION_TYPES = [
  'User',
  'Role',
  'Notification',
  'Email',
  'SMS'
];

export const RESPONSE_STATUSES = [
  'Pending',
  'Met',
  'Breached'
];


