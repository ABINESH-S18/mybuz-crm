import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { EventService } from '../../../core/services/event.service';
import { Event } from '../../../core/models/event.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { DialogModule } from 'primeng/dialog';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { EventFormComponent } from '../event-form/event-form.component';
import { TagModule } from 'primeng/tag';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-calendar-view',
  standalone: true,
  imports: [
    CommonModule,
    CardModule,
    ButtonModule,
    DatePickerModule,
    DialogModule,
    ToastModule,
    EventFormComponent,
    TagModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './calendar-view.component.html',
  styleUrls: ['./calendar-view.component.scss']
})
export class CalendarViewComponent implements OnInit {
  events: Event[] = [];
  loading = false;
  currentDate = new Date();
  view: 'month' | 'week' | 'day' | 'list' = 'month';
  showCreateDialog = false;
  showViewDialog = false;
  selectedEvent: Event | null = null;
  viewingEvent: Event | null = null;

  weekDays = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
  hours = Array.from({ length: 24 }, (_, i) => `${i.toString().padStart(2, '0')}:00`);
  calendarWeeks: any[] = [];

  constructor(
    private eventService: EventService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadEvents();
    this.generateCalendar();
  }

  loadEvents(): void {
    this.loading = true;
    const start = new Date(this.currentDate.getFullYear(), this.currentDate.getMonth(), 1);
    const end = new Date(this.currentDate.getFullYear(), this.currentDate.getMonth() + 1, 0);

    this.eventService.getEventsByDateRange(
      start.toISOString(),
      end.toISOString()
    ).subscribe({
      next: (events) => {
        this.events = events;
        this.loading = false;
        this.generateCalendar();
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load events'
        });
      }
    });
  }

  generateCalendar(): void {
    const year = this.currentDate.getFullYear();
    const month = this.currentDate.getMonth();
    const firstDay = new Date(year, month, 1);
    const lastDay = new Date(year, month + 1, 0);
    const startDate = new Date(firstDay);
    startDate.setDate(startDate.getDate() - startDate.getDay());

    this.calendarWeeks = [];
    let currentDate = new Date(startDate);
    let weekNumber = 0;

    while (currentDate <= lastDay || currentDate.getMonth() === month) {
      const week: any = { weekNumber, days: [] };
      for (let i = 0; i < 7; i++) {
        const dayDate = new Date(currentDate);
        week.days.push({
          date: dayDate,
          dayNumber: dayDate.getDate(),
          isCurrentMonth: dayDate.getMonth() === month
        });
        currentDate.setDate(currentDate.getDate() + 1);
      }
      this.calendarWeeks.push(week);
      weekNumber++;
      if (currentDate > lastDay && currentDate.getDay() === 0) break;
    }
  }

  setView(view: 'month' | 'week' | 'day' | 'list'): void {
    this.view = view;
    this.loadEvents();
  }

  goToToday(): void {
    this.currentDate = new Date();
    this.loadEvents();
  }
  openNewEvent(): void {
  this.selectedEvent = null;   
  this.showCreateDialog = true;
}


  previousPeriod(): void {
    if (this.view === 'month') {
      this.currentDate = new Date(this.currentDate.getFullYear(), this.currentDate.getMonth() - 1, 1);
    } else if (this.view === 'week') {
      this.currentDate = new Date(this.currentDate.getTime() - 7 * 24 * 60 * 60 * 1000);
    } else {
      this.currentDate = new Date(this.currentDate.getTime() - 24 * 60 * 60 * 1000);
    }
    this.loadEvents();
  }

  nextPeriod(): void {
    if (this.view === 'month') {
      this.currentDate = new Date(this.currentDate.getFullYear(), this.currentDate.getMonth() + 1, 1);
    } else if (this.view === 'week') {
      this.currentDate = new Date(this.currentDate.getTime() + 7 * 24 * 60 * 60 * 1000);
    } else {
      this.currentDate = new Date(this.currentDate.getTime() + 24 * 60 * 60 * 1000);
    }
    this.loadEvents();
  }

  getPeriodLabel(): string {
    if (this.view === 'month') {
      return this.currentDate.toLocaleDateString('en-US', { month: 'long', year: 'numeric' });
    } else if (this.view === 'week') {
      return 'Week View';
    } else if (this.view === 'day') {
      return this.currentDate.toLocaleDateString('en-US', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' });
    }
    return 'Event List';
  }

  getWeekDayDate(_day: string): string {
    // Simplified - would need proper date calculation
    return '';
  }

  isToday(date: Date): boolean {
    const today = new Date();
    return date.toDateString() === today.toDateString();
  }

  getEventsForDay(date: Date): Event[] {
    return this.events.filter(event => {
      const eventDate = new Date(event.startDate);
      return eventDate.toDateString() === date.toDateString();
    });
  }

  getEventsForHour(_day: string, hour: string): Event[] {
    // Simplified - would need proper hour matching
    return this.events.filter(event => {
      const eventDate = new Date(event.startDate);
      const eventHour = eventDate.getHours();
      const hourNum = parseInt(hour.split(':')[0]);
      return eventHour === hourNum;
    });
  }

  viewEvent(event: Event): void {
    this.viewingEvent = event;
    this.showViewDialog = true;
  }

  editEvent(event: Event): void {
    this.selectedEvent = event;
    this.showViewDialog = false;
    this.showCreateDialog = true;
  }

  onEventSaved(): void {
    this.showCreateDialog = false;
    this.loadEvents();
  }

  resetForm(): void {
    this.selectedEvent = null;
  }

  getEventSeverity(event: Event): TagSeverity {
    if (event.status === 'Completed') return 'success';
    if (event.status === 'Cancelled') return 'danger';
    if (event.status === 'Confirmed') return 'info';
    return 'secondary';
  }
}
