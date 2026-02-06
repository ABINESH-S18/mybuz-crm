import { Component, Input, Output, EventEmitter, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Event, EventCreateRequest, EVENT_TYPES, EVENT_STATUSES, RECURRENCE_PATTERNS } from '../../../core/models/event.model';
import { EventService } from '../../../core/services/event.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { CheckboxModule } from 'primeng/checkbox';
import { InputNumberModule } from 'primeng/inputnumber';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-event-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    DatePickerModule,
    CheckboxModule,
    InputNumberModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './event-form.component.html',
  styleUrls: ['./event-form.component.scss']
})
export class EventFormComponent implements OnInit, OnChanges {
  @Input() event: Event | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  eventForm: FormGroup;
  loading = false;

  eventTypeOptions = EVENT_TYPES.map(type => ({ label: type, value: type }));
  statusOptions = EVENT_STATUSES.map(status => ({ label: status, value: status }));
  recurrencePatternOptions = RECURRENCE_PATTERNS.map(pattern => ({ label: pattern, value: pattern }));

  constructor(
    private fb: FormBuilder,
    private eventService: EventService,
    private messageService: MessageService
  ) {
    this.eventForm = this.fb.group({
      title: ['', [Validators.required]],
      description: [''],
      startDate: [null, [Validators.required]],
      endDate: [null, [Validators.required]],
      allDay: [false],
      location: [''],
      eventType: [''],
      status: ['Scheduled'],
      reminderMinutes: [null],
      recurring: [false],
      recurrencePattern: [''],
      recurrenceEndDate: [null]
    });
  }

  ngOnInit(): void {
    if (this.event) {
      const eventData = { ...this.event };
      if (eventData.startDate) eventData.startDate = new Date(eventData.startDate as any) as any;
      if (eventData.endDate) eventData.endDate = new Date(eventData.endDate as any) as any;
      if (eventData.recurrenceEndDate) eventData.recurrenceEndDate = new Date(eventData.recurrenceEndDate as any) as any;
      this.eventForm.patchValue(eventData);
    }
  }

  onRecurringChange(): void {
    // handle recurring toggles if needed
  }

  onSubmit(): void {
    if (this.eventForm.valid) {
      this.loading = true;
      const eventData: EventCreateRequest = { ...this.eventForm.value };

      if (eventData.startDate) {
        const parsedStart = new Date(eventData.startDate as any);
        if (!isNaN(parsedStart.getTime())) eventData.startDate = parsedStart.toISOString();
      }
      if (eventData.endDate) {
        const parsedEnd = new Date(eventData.endDate as any);
        if (!isNaN(parsedEnd.getTime())) eventData.endDate = parsedEnd.toISOString();
      }
      if (eventData.recurrenceEndDate) {
        const parsedRecurrence = new Date(eventData.recurrenceEndDate as any);
        if (!isNaN(parsedRecurrence.getTime())) eventData.recurrenceEndDate = parsedRecurrence.toISOString();
      }

      Object.keys(eventData).forEach(key => {
        if ((eventData as any)[key] === '' || (eventData as any)[key] === null) {
          delete (eventData as any)[key];
        }
      });

      if (this.event?.id) {
        this.eventService.updateEvent(this.event.id, eventData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Event updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update event'
            });
          }
        });
      } else {
        this.eventService.createEvent(eventData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Event created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create event'
            });
          }
        });
      }
    }
  }

  onCancel(): void {
    this.cancelled.emit();
  }
  ngOnChanges(changes: SimpleChanges): void {
  if (changes['event']) {
    if (this.event) {
      const formValue = {
        ...this.event,
        startDate: this.event.startDate ? new Date(this.event.startDate) : null,
        endDate: this.event.endDate ? new Date(this.event.endDate) : null,
        recurrenceEndDate: this.event.recurrenceEndDate
          ? new Date(this.event.recurrenceEndDate)
          : null
      };

      this.eventForm.reset();
      this.eventForm.patchValue(formValue);
    } else {
      this.eventForm.reset({
        title: '',
        description: '',
        startDate: null,
        endDate: null,
        allDay: false,
        location: '',
        eventType: '',
        status: 'Scheduled',
        reminderMinutes: null,
        recurring: false,
        recurrencePattern: '',
        recurrenceEndDate: null
      });
    }
  }
}


}
