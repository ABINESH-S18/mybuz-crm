import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Activity, ActivityCreateRequest, ACTIVITY_STATUSES, ACTIVITY_PRIORITIES, TASK_TYPES, CALL_DIRECTIONS, CALL_RESULTS, MEETING_TYPES, RECURRENCE_PATTERNS } from '../../../core/models/activity.model';
import { ActivityService } from '../../../core/services/activity.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { InputNumberModule } from 'primeng/inputnumber';
import { CheckboxModule } from 'primeng/checkbox';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-activity-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    DatePickerModule,
    InputNumberModule,
    CheckboxModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './activity-form.component.html',
  styleUrls: ['./activity-form.component.scss']
})
export class ActivityFormComponent implements OnInit {
  @Input() activity: Activity | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  activityForm: FormGroup;
  loading = false;

  activityTypeOptions = [
    { label: 'Task', value: 'Task' },
    { label: 'Call', value: 'Call' },
    { label: 'Meeting', value: 'Meeting' }
  ];

  statusOptions = ACTIVITY_STATUSES.map(status => ({ label: status, value: status }));
  priorityOptions = ACTIVITY_PRIORITIES.map(priority => ({ label: priority, value: priority }));
  taskTypeOptions = TASK_TYPES.map(type => ({ label: type, value: type }));
  callDirectionOptions = CALL_DIRECTIONS.map(dir => ({ label: dir, value: dir }));
  callResultOptions = CALL_RESULTS.map(result => ({ label: result, value: result }));
  meetingTypeOptions = MEETING_TYPES.map(type => ({ label: type, value: type }));
  recurrencePatternOptions = RECURRENCE_PATTERNS.map(pattern => ({ label: pattern, value: pattern }));

  relatedModuleOptions = [
    { label: 'Account', value: 'Account' },
    { label: 'Contact', value: 'Contact' },
    { label: 'Lead', value: 'Lead' },
    { label: 'Opportunity', value: 'Opportunity' }
  ];

  constructor(
    private fb: FormBuilder,
    private activityService: ActivityService,
    private messageService: MessageService
  ) {
    this.activityForm = this.fb.group({
      activityType: ['Task', [Validators.required]],
      subject: ['', [Validators.required]],
      description: [''],
      status: ['Not Started'],
      priority: ['Medium'],
      relatedModule: [''],
      relatedId: [''],
      startDate: [null],
      dueDate: [null],
      // Task fields
      taskType: [''],
      reminderTime: [null],
      reminderSent: [false],
      // Call fields
      callDirection: [''],
      phoneNumber: [''],
      callResult: [''],
      callDurationSeconds: [null],
      // Meeting fields
      location: [''],
      meetingType: [''],
      durationSeconds: [null],
      attendees: [''],
      recurring: [false],
      recurrencePattern: ['']
    });
  }

  ngOnInit(): void {
    if (this.activity) {
      const activityData = { ...this.activity };
      if (activityData.startDate) {
        activityData.startDate = new Date(activityData.startDate as any) as any;
      }
      if (activityData.dueDate) {
        activityData.dueDate = new Date(activityData.dueDate as any) as any;
      }
      this.activityForm.patchValue(activityData);
    }
  }

  onActivityTypeChange(): void {
    const type = this.activityForm.get('activityType')?.value;
    if (type !== 'Task') {
      this.activityForm.patchValue({ taskType: '', reminderTime: null });
    }
    if (type !== 'Call') {
      this.activityForm.patchValue({ callDirection: '', phoneNumber: '', callResult: '', callDurationSeconds: null });
    }
    if (type !== 'Meeting') {
      this.activityForm.patchValue({ location: '', meetingType: '', durationSeconds: null, attendees: '', recurring: false, recurrencePattern: '' });
    }
  }

  onSubmit(): void {
    if (this.activityForm.valid) {
      this.loading = true;
      const activityData: ActivityCreateRequest = { ...this.activityForm.value };

      if (activityData.startDate) {
        const parsedStart = new Date(activityData.startDate as any);
        if (!isNaN(parsedStart.getTime())) {
          activityData.startDate = parsedStart.toISOString();
        }
      }
      if (activityData.dueDate) {
        const parsedDue = new Date(activityData.dueDate as any);
        if (!isNaN(parsedDue.getTime())) {
          activityData.dueDate = parsedDue.toISOString();
        }
      }

      Object.keys(activityData).forEach(key => {
        if (activityData[key as keyof ActivityCreateRequest] === '' || activityData[key as keyof ActivityCreateRequest] === null) {
          delete activityData[key as keyof ActivityCreateRequest];
        }
      });

      if (this.activity?.id) {
        this.activityService.updateActivity(this.activity.id, activityData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Activity updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update activity'
            });
          }
        });
      } else {
        this.activityService.createActivity(activityData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Activity created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create activity'
            });
          }
        });
      } 
    }
  }
  
  onCancel(): void {
    this.cancelled.emit();
  }
}