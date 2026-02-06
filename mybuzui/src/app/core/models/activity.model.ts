export interface Activity {
  id?: string;
  activityType: 'Task' | 'Call' | 'Meeting';
  subject: string;
  description?: string;
  status?: string;
  priority?: string;
  assignedUserId?: string;
  relatedModule?: 'Account' | 'Contact' | 'Lead' | 'Opportunity';
  relatedId?: string;
  dueDate?: string;
  startDate?: string;
  createdAt?: string;
  updatedAt?: string;
  
  // Task specific
  taskType?: string;
  reminderTime?: number;
  reminderSent?: boolean;
  
  // Call specific
  callDirection?: 'Inbound' | 'Outbound';
  callDurationSeconds?: number;
  callResult?: string;
  phoneNumber?: string;
  
  // Meeting specific
  location?: string;
  meetingType?: string;
  durationSeconds?: number;
  attendees?: string;
  recurring?: boolean;
  recurrencePattern?: string;
}

export interface ActivityCreateRequest {
  activityType: 'Task' | 'Call' | 'Meeting';
  subject: string;
  description?: string;
  status?: string;
  priority?: string;
  assignedUserId?: string;
  relatedModule?: 'Account' | 'Contact' | 'Lead' | 'Opportunity';
  relatedId?: string;
  dueDate?: string;
  startDate?: string;
  
  // Task specific
  taskType?: string;
  reminderTime?: number;
  reminderSent?: boolean;
  
  // Call specific
  callDirection?: 'Inbound' | 'Outbound';
  callDurationSeconds?: number;
  callResult?: string;
  phoneNumber?: string;
  
  // Meeting specific
  location?: string;
  meetingType?: string;
  durationSeconds?: number;
  attendees?: string;
  recurring?: boolean;
  recurrencePattern?: string;
}

export const ACTIVITY_STATUSES = [
  'Not Started',
  'In Progress',
  'Completed',
  'Deferred',
  'Waiting on someone else'
];

export const ACTIVITY_PRIORITIES = [
  'High',
  'Medium',
  'Low'
];

export const TASK_TYPES = [
  'Call',
  'Email',
  'Meeting',
  'Other'
];

export const CALL_DIRECTIONS = [
  'Inbound',
  'Outbound'
];

export const CALL_RESULTS = [
  'Held',
  'No Answer',
  'Busy',
  'Failed',
  'Left Message',
  'Other'
];

export const MEETING_TYPES = [
  'In Person',
  'Phone',
  'Video Conference',
  'Other'
];

export const RECURRENCE_PATTERNS = [
  'Daily',
  'Weekly',
  'Monthly',
  'Yearly'
];