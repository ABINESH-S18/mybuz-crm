import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BusinessHoursService } from '../../../core/services/business-hours.service';
import { HolidayService } from '../../../core/services/holiday.service';
import { BusinessHours, Holiday } from '../../../core/models/business-hours.model';
import { MessageService } from 'primeng/api';
import { CardModule } from 'primeng/card';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { CheckboxModule } from 'primeng/checkbox';
import { DatePickerModule } from 'primeng/datepicker';
import { InputNumberModule } from 'primeng/inputnumber';
import { ToastModule } from 'primeng/toast';
import { TabsModule } from 'primeng/tabs';

@Component({
  selector: 'app-business-hours-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CardModule,
    TableModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    CheckboxModule,
    DatePickerModule,
    InputNumberModule,
    ToastModule,
    TabsModule
  ],
  providers: [MessageService],
  templateUrl: './business-hours-list.component.html',
  styleUrls: ['./business-hours-list.component.scss']
})
export class BusinessHoursListComponent implements OnInit {
  businessHoursList: BusinessHours[] = [];
  holidays: Holiday[] = [];
  loading = false;
  displayBusinessHoursDialog = false;
  displayHolidayDialog = false;
  selectedBusinessHours?: BusinessHours;
  selectedHoliday?: Holiday;
  entityType: string = 'GLOBAL';
  entityTypes: string[] = ['GLOBAL', 'TEAM', 'USER'];
  
  timezones: string[] = [
    'UTC', 'America/New_York', 'America/Chicago', 'America/Denver', 
    'America/Los_Angeles', 'Europe/London', 'Europe/Paris', 'Asia/Tokyo',
    'Asia/Shanghai', 'Australia/Sydney'
  ];
  
  daysOfWeek = [
    { label: 'Monday', key: 'monday' },
    { label: 'Tuesday', key: 'tuesday' },
    { label: 'Wednesday', key: 'wednesday' },
    { label: 'Thursday', key: 'thursday' },
    { label: 'Friday', key: 'friday' },
    { label: 'Saturday', key: 'saturday' },
    { label: 'Sunday', key: 'sunday' }
  ];

  constructor(
    private businessHoursService: BusinessHoursService,
    private holidayService: HolidayService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadBusinessHours();
    this.loadHolidays();
  }

  loadBusinessHours(): void {
    this.loading = true;
    this.businessHoursService.getBusinessHoursByEntityType(this.entityType).subscribe({
      next: (list) => {
        this.businessHoursList = list;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load business hours'
        });
        this.loading = false;
      }
    });
  }

  loadHolidays(): void {
    this.holidayService.getHolidaysByEntityType(this.entityType).subscribe({
      next: (holidays) => {
        this.holidays = holidays;
      },
      error: (err) => {
        console.error('Failed to load holidays', err);
      }
    });
  }

  onEntityTypeChange(): void {
    this.loadBusinessHours();
    this.loadHolidays();
  }

  createBusinessHours(): void {
    this.selectedBusinessHours = {
      name: '',
      timezone: 'UTC',
      entityType: this.entityType,
      isActive: true,
      isDefault: false
    };
    this.displayBusinessHoursDialog = true;
  }

  editBusinessHours(businessHours: BusinessHours): void {
    this.selectedBusinessHours = { ...businessHours };
    this.displayBusinessHoursDialog = true;
  }

  deleteBusinessHours(businessHours: BusinessHours): void {
    if (!businessHours.id) return;
    
    if (confirm(`Are you sure you want to delete "${businessHours.name}"?`)) {
      this.businessHoursService.deleteBusinessHours(businessHours.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Business hours deleted successfully'
          });
          this.loadBusinessHours();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete business hours'
          });
        }
      });
    }
  }

  saveBusinessHours(): void {
    if (!this.selectedBusinessHours) return;

    const businessHours = { ...this.selectedBusinessHours };
    
    if (businessHours.id) {
      this.businessHoursService.updateBusinessHours(businessHours.id, businessHours).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Business hours updated successfully'
          });
          this.displayBusinessHoursDialog = false;
          this.loadBusinessHours();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to update business hours'
          });
        }
      });
    } else {
      this.businessHoursService.createBusinessHours(businessHours).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Business hours created successfully'
          });
          this.displayBusinessHoursDialog = false;
          this.loadBusinessHours();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to create business hours'
          });
        }
      });
    }
  }

  createHoliday(): void {
    this.selectedHoliday = {
      name: '',
      holidayDate: new Date().toISOString().split('T')[0],
      entityType: this.entityType,
      isRecurring: false,
      isActive: true
    };
    this.displayHolidayDialog = true;
  }

  editHoliday(holiday: Holiday): void {
    this.selectedHoliday = { ...holiday };
    this.displayHolidayDialog = true;
  }

  deleteHoliday(holiday: Holiday): void {
    if (!holiday.id) return;
    
    if (confirm(`Are you sure you want to delete "${holiday.name}"?`)) {
      this.holidayService.deleteHoliday(holiday.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Holiday deleted successfully'
          });
          this.loadHolidays();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete holiday'
          });
        }
      });
    }
  }

  saveHoliday(): void {
    if (!this.selectedHoliday) return;

    const holiday = { ...this.selectedHoliday };
    
    if (holiday.id) {
      this.holidayService.updateHoliday(holiday.id, holiday).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Holiday updated successfully'
          });
          this.displayHolidayDialog = false;
          this.loadHolidays();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to update holiday'
          });
        }
      });
    } else {
      this.holidayService.createHoliday(holiday).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Holiday created successfully'
          });
          this.displayHolidayDialog = false;
          this.loadHolidays();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to create holiday'
          });
        }
      });
    }
  }

  getDayStart(day: string): string {
    if (!this.selectedBusinessHours) return '';
    const key = (day.toLowerCase() + 'Start') as keyof BusinessHours;
    return (this.selectedBusinessHours[key] as string) || '';
  }

  setDayStart(day: string, value: string): void {
    if (!this.selectedBusinessHours) return;
    const key = (day.toLowerCase() + 'Start') as keyof BusinessHours;
    (this.selectedBusinessHours as any)[key] = value;
  }

  getDayEnd(day: string): string {
    if (!this.selectedBusinessHours) return '';
    const key = (day.toLowerCase() + 'End') as keyof BusinessHours;
    return (this.selectedBusinessHours[key] as string) || '';
  }

  setDayEnd(day: string, value: string): void {
    if (!this.selectedBusinessHours) return;
    const key = (day.toLowerCase() + 'End') as keyof BusinessHours;
    (this.selectedBusinessHours as any)[key] = value;
  }
}


