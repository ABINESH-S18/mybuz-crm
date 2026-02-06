

type TagSeverity =
  | 'success'
  | 'info'
  | 'warn'
  | 'danger'
  | 'secondary'
  | 'contrast';

import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';

import { ActivityService } from '../../../core/services/activity.service';
import {
  Activity,
  ACTIVITY_STATUSES,
  ACTIVITY_PRIORITIES
} from '../../../core/models/activity.model';

import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { TabsModule } from 'primeng/tabs';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';

import { MessageService, ConfirmationService } from 'primeng/api';
import { ActivityFormComponent } from '../activity-form/activity-form.component';

@Component({
  selector: 'app-activity-list',
  standalone: true,
  templateUrl: './activity-list.component.html',
  styleUrls: ['./activity-list.component.scss'],
  providers: [MessageService, ConfirmationService, DatePipe],
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    TableModule,
    CardModule,
    ButtonModule,
    InputTextModule,
    SelectModule,
    TabsModule,
    ToastModule,
    DialogModule,
    ConfirmDialogModule,
    ActivityFormComponent,
    TagModule,
    TooltipModule
  ]
})
export class ActivityListComponent implements OnInit {
  allActivities: Activity[] = [];
  tasks: Activity[] = [];
  calls: Activity[] = [];
  meetings: Activity[] = [];

  loading = false;

  searchTerm = '';
  selectedStatus: string | null = null;
  selectedPriority: string | null = null;

  activeTabIndex = 0;
  showCreateDialog = false;
  selectedActivity: Activity | null = null;

  statusOptions = ACTIVITY_STATUSES.map(s => ({ label: s, value: s }));
  priorityOptions = ACTIVITY_PRIORITIES.map(p => ({ label: p, value: p }));

  constructor(
    private activityService: ActivityService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadActivities();
  }

  /* ===================== DATA LOAD ===================== */

  loadActivities(): void {
    this.loading = true;

    this.activityService.getAllActivities().subscribe({
      next: activities => {
        this.setActivityBuckets(activities);
        this.deferStopLoading();
      },
      error: () => {
        this.deferStopLoading();
        this.showError('Failed to load activities');
      }
    });
  }

  /* ===================== TAB CHANGE ===================== */

  onTabChange(event: string | number | undefined): void {
    const index = typeof event === 'number' ? event : 0;
    this.activeTabIndex = index;

    const typeMap: (Activity['activityType'] | undefined)[] = [
      undefined,
      'Task',
      'Call',
      'Meeting'
    ];

    this.loading = true;

    this.activityService.getAllActivities(typeMap[index]).subscribe({
      next: activities => {
        if (index === 0) {
          this.setActivityBuckets(activities);
        } else if (index === 1) {
          this.tasks = activities;
        } else if (index === 2) {
          this.calls = activities;
        } else {
          this.meetings = activities;
        }
        this.deferStopLoading();
      },
      error: () => this.deferStopLoading()
    });
  }

  /* ===================== FILTERS ===================== */

  onSearch(): void {
    if (this.searchTerm.length < 3 && this.searchTerm.length !== 0) return;
    this.fetchWithFilters();
  }

  onStatusFilter(): void {
    this.fetchWithFilters();
  }

  onPriorityFilter(): void {
    this.fetchWithFilters();
  }

  private fetchWithFilters(): void {
    this.loading = true;

    this.activityService
      .getAllActivities(
        undefined,
        this.searchTerm || undefined,
        this.selectedStatus || undefined,
        this.selectedPriority || undefined
      )
      .subscribe({
        next: activities => {
          this.setActivityBuckets(activities);
          this.deferStopLoading();
        },
        error: () => this.deferStopLoading()
      });
  }

  /* ===================== CRUD ===================== */

  editActivity(activity: Activity): void {
    this.selectedActivity = activity;
    this.showCreateDialog = true;
  }

  confirmDelete(activity: Activity): void {
    this.confirmationService.confirm({
      message: `Delete "${activity.subject}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => this.deleteActivity(activity)
    });
  }

  private deleteActivity(activity: Activity): void {
    if (!activity.id) return;

    this.activityService.deleteActivity(activity.id).subscribe({
      next: () => {
        this.showSuccess('Activity deleted');
        this.loadActivities();
      },
      error: () => this.showError('Failed to delete activity')
    });
  }

  onActivitySaved(): void {
    this.showCreateDialog = false;
    this.loadActivities();
  }

  resetForm(): void {
    this.selectedActivity = null;
  }

  /* ===================== HELPERS ===================== */

  private setActivityBuckets(activities: Activity[]): void {
    this.allActivities = activities || [];
    this.tasks = this.allActivities.filter(a => a.activityType?.toLowerCase() === 'task');
    this.calls = this.allActivities.filter(a => a.activityType?.toLowerCase() === 'call');
    this.meetings = this.allActivities.filter(a => a.activityType?.toLowerCase() === 'meeting');
  }

  private deferStopLoading(): void {
    Promise.resolve().then(() => {
      this.loading = false;
      this.cdr.markForCheck();
    });
  }

  private showError(detail: string): void {
    this.messageService.add({
      severity: 'error',
      summary: 'Error',
      detail
    });
  }

  private showSuccess(detail: string): void {
    this.messageService.add({
      severity: 'success',
      summary: 'Success',
      detail
    });
  }

  /* ===================== TAG SEVERITY ===================== */

  getTypeSeverity(type: string): TagSeverity {
    switch (type) {
      case 'Task': return 'info';
      case 'Call': return 'warn';
      case 'Meeting': return 'success';
      default: return 'secondary';
    }
  }

  getStatusSeverity(status?: string): TagSeverity {
    switch (status) {
      case 'Completed': return 'success';
      case 'In Progress': return 'info';
      case 'Deferred': return 'warn';
      default: return 'secondary';
    }
  }

  getPrioritySeverity(priority?: string): TagSeverity {
    switch (priority) {
      case 'High': return 'danger';
      case 'Medium': return 'warn';
      case 'Low': return 'info';
      default: return 'secondary';
    }
  }

  getRelatedInfo(activity: Activity): string {
    return activity.relatedModule && activity.relatedId
      ? `${activity.relatedModule} (${activity.relatedId.slice(0, 8)}...)`
      : '-';
  }
}
