export interface Event {
  id?: string;
  title: string;
  description?: string;
  startDate: string;
  endDate: string;
  allDay?: boolean;
  location?: string;
  eventType?: string;
  status?: string;
  reminderMinutes?: number;
  reminderSent?: boolean;
  recurring?: boolean;
  recurrencePattern?: string;
  recurrenceEndDate?: string;
  parentEventId?: string;
  organizerId?: string;
  relatedModule?: 'Account' | 'Contact' | 'Lead' | 'Opportunity' | 'Case' | 'Activity';
  relatedId?: string;
  attendees?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface EventCreateRequest {
  title: string;
  description?: string;
  startDate: string;
  endDate: string;
  allDay?: boolean;
  location?: string;
  eventType?: string;
  status?: string;
  reminderMinutes?: number;
  recurring?: boolean;
  recurrencePattern?: string;
  recurrenceEndDate?: string;
  organizerId?: string;
  relatedModule?: 'Account' | 'Contact' | 'Lead' | 'Opportunity' | 'Case' | 'Activity';
  relatedId?: string;
  attendees?: string;
}

export const EVENT_TYPES = [
  'Meeting',
  'Appointment',
  'Call',
  'Task',
  'Other'
];

export const EVENT_STATUSES = [
  'Scheduled',
  'Confirmed',
  'Cancelled',
  'Completed'
];

export const RECURRENCE_PATTERNS = [
  'Daily',
  'Weekly',
  'Monthly',
  'Yearly'
];


