export enum ActivityType {
  CALL = 'CALL',
  EMAIL = 'EMAIL',
  MEETING = 'MEETING',
  TASK = 'TASK',
  NOTE = 'NOTE',
  FILE_UPLOAD = 'FILE_UPLOAD',
  FILE_DOWNLOAD = 'FILE_DOWNLOAD',
  STATUS_CHANGE = 'STATUS_CHANGE',
  FIELD_UPDATE = 'FIELD_UPDATE',
  CREATED = 'CREATED',
  UPDATED = 'UPDATED',
  DELETED = 'DELETED',
  ASSIGNED = 'ASSIGNED',
  UNASSIGNED = 'UNASSIGNED',
  TAG_ADDED = 'TAG_ADDED',
  TAG_REMOVED = 'TAG_REMOVED',
  CATEGORY_CHANGED = 'CATEGORY_CHANGED',
  CUSTOM = 'CUSTOM'
}

export interface ActivityTimeline {
  id?: string;
  entityType: string;
  entityId: string;
  activityType: ActivityType;
  title: string;
  description?: string;
  activityDate: string;
  createdBy?: string;
  createdByName?: string;
  relatedEntityType?: string;
  relatedEntityId?: string;
  metadata?: string;
  isImportant?: boolean;
  isPrivate?: boolean;
  createdAt?: string;
}

export interface TimelineFilter {
  entityType?: string;
  entityId?: string;
  activityTypes?: ActivityType[];
  startDate?: string;
  endDate?: string;
  createdBy?: string;
  isImportant?: boolean;
  isPrivate?: boolean;
  searchTerm?: string;
  page?: number;
  size?: number;
}


