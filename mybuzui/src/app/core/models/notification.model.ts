export interface Notification {
  id?: string;
  title: string;
  message: string;
  type?: string;
  channel?: string;
  priority?: string;
  isRead?: boolean;
  readAt?: string;
  userId: string;
  relatedType?: string;
  relatedId?: string;
  actionUrl?: string;
  icon?: string;
  expiresAt?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface NotificationCreateRequest {
  title: string;
  message: string;
  type?: string;
  channel?: string;
  priority?: string;
  userId: string;
  relatedType?: string;
  relatedId?: string;
  actionUrl?: string;
  icon?: string;
  expiresAt?: string;
}

export const NOTIFICATION_TYPES = [
  'Info',
  'Success',
  'Warning',
  'Error',
  'Reminder',
  'Assignment',
  'Update',
  'Alert'
];

export const NOTIFICATION_CHANNELS = [
  'InApp',
  'Email',
  'SMS',
  'Push'
];

export const NOTIFICATION_PRIORITIES = [
  'Low',
  'Medium',
  'High',
  'Urgent'
];


