export interface TaskType {
  id: string;
  code: string;
  name: string;
  description?: string;
  active: boolean;
  defaultPriority?: string;
  defaultSlaHours?: number;
  defaultReminderMinutes?: number;
  requiredSkill?: string;
  defaultActivityType?: 'Task' | 'Call' | 'Meeting';
  createdAt?: string;
  updatedAt?: string;
}
