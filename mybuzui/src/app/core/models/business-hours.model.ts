export interface BusinessHours {
  id?: string;
  entityType?: string;
  entityId?: string;
  name: string;
  description?: string;
  timezone: string;
  mondayStart?: string; // HH:mm format
  mondayEnd?: string;
  tuesdayStart?: string;
  tuesdayEnd?: string;
  wednesdayStart?: string;
  wednesdayEnd?: string;
  thursdayStart?: string;
  thursdayEnd?: string;
  fridayStart?: string;
  fridayEnd?: string;
  saturdayStart?: string;
  saturdayEnd?: string;
  sundayStart?: string;
  sundayEnd?: string;
  isActive?: boolean;
  isDefault?: boolean;
}

export interface Holiday {
  id?: string;
  name: string;
  description?: string;
  holidayDate: string; // ISO date format
  isRecurring?: boolean;
  entityType?: string;
  entityId?: string;
  isActive?: boolean;
}

export interface BusinessHoursCheck {
  checkTime: string;
  entityType?: string;
  entityId?: string;
  isBusinessHours: boolean;
  nextBusinessHour?: string;
  reason?: string;
}


