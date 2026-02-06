import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ScheduledReportService } from '../../../core/services/scheduled-report.service';
import { ReportService } from '../../../core/services/report.service';
import { ScheduledReport, ScheduleFrequency, DeliveryFormat } from '../../../core/models/scheduled-report.model';
import { Report } from '../../../core/models/report.model';
import { MessageService } from 'primeng/api';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { CheckboxModule } from 'primeng/checkbox';
import { DatePickerModule } from 'primeng/datepicker';
import { ToastModule } from 'primeng/toast';
import { TooltipModule } from 'primeng/tooltip';

@Component({
  selector: 'app-scheduled-report-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    CheckboxModule,
    DatePickerModule,
    ToastModule,
    TooltipModule
  ],
  templateUrl: './scheduled-report-list.component.html',
  styleUrls: ['./scheduled-report-list.component.scss'],
  providers: [MessageService, DatePipe]
})
export class ScheduledReportListComponent implements OnInit {
  scheduledReports: ScheduledReport[] = [];
  reports: Report[] = [];
  loading = false;
  displayDialog = false;
  selectedSchedule?: ScheduledReport;
  userId: string = '';
  
  frequencies = Object.values(ScheduleFrequency);
  deliveryFormats = Object.values(DeliveryFormat);
  frequencyOptions = this.frequencies.map(value => ({ label: value, value }));
  deliveryFormatOptions = this.deliveryFormats.map(value => ({ label: value, value }));
  daysOfWeek = [
    { label: 'Monday', value: 1 },
    { label: 'Tuesday', value: 2 },
    { label: 'Wednesday', value: 3 },
    { label: 'Thursday', value: 4 },
    { label: 'Friday', value: 5 },
    { label: 'Saturday', value: 6 },
    { label: 'Sunday', value: 7 }
  ];
  daysOfMonth = Array.from({ length: 31 }, (_, i) => ({ label: String(i + 1), value: i + 1 }));

  constructor(
    private scheduledReportService: ScheduledReportService,
    private reportService: ReportService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    this.loadScheduledReports();
    this.loadReports();
  }

  loadScheduledReports(): void {
    this.loading = true;
    this.scheduledReportService.getUserScheduledReports(this.userId).subscribe({
      next: (reports) => {
        this.scheduledReports = reports;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load scheduled reports'
        });
        this.loading = false;
      }
    });
  }

  loadReports(): void {
    this.reportService.getSharedReports().subscribe({
      next: (reports) => {
        this.reports = reports;
      },
      error: (err) => {
        console.error('Failed to load reports', err);
      }
    });
  }

  createSchedule(): void {
    this.selectedSchedule = {
      scheduleName: '',
      reportId: '',
      userId: this.userId,
      frequency: ScheduleFrequency.DAILY,
      deliveryFormat: DeliveryFormat.PDF,
      recipientEmails: [],
      isActive: true
    };
    this.displayDialog = true;
  }

  editSchedule(schedule: ScheduledReport): void {
    this.selectedSchedule = { ...schedule, recipientEmails: schedule.recipientEmails || [] };
    this.displayDialog = true;
  }

  deleteSchedule(schedule: ScheduledReport): void {
    if (!schedule.id) return;
    
    if (confirm(`Are you sure you want to delete the schedule "${schedule.scheduleName}"?`)) {
      this.scheduledReportService.deleteScheduledReport(schedule.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Schedule deleted successfully'
          });
          this.loadScheduledReports();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete schedule'
          });
        }
      });
    }
  }

  toggleActive(schedule: ScheduledReport): void {
    if (!schedule.id) return;
    
    this.scheduledReportService.toggleActive(schedule.id).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Schedule status updated'
        });
        this.loadScheduledReports();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to update schedule status'
        });
      }
    });
  }

  saveSchedule(): void {
    if (!this.selectedSchedule) return;

    const schedule = { ...this.selectedSchedule };
    
    if (schedule.id) {
      this.scheduledReportService.updateScheduledReport(schedule.id, schedule).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Schedule updated successfully'
          });
          this.displayDialog = false;
          this.loadScheduledReports();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to update schedule'
          });
        }
      });
    } else {
      this.scheduledReportService.createScheduledReport(schedule).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Schedule created successfully'
          });
          this.displayDialog = false;
          this.loadScheduledReports();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to create schedule'
          });
        }
      });
    }
  }

  addRecipientEmail(): void {
    if (!this.selectedSchedule) return;
    this.selectedSchedule.recipientEmails = this.selectedSchedule.recipientEmails || [];
    this.selectedSchedule.recipientEmails.push('');
  }

  removeRecipientEmail(index: number): void {
    if (!this.selectedSchedule) return;
    this.selectedSchedule.recipientEmails.splice(index, 1);
  }

  getFrequencyLabel(frequency: ScheduleFrequency): string {
    return frequency.replace(/_/g, ' ').toLowerCase()
      .replace(/\b\w/g, l => l.toUpperCase());
  }
}


