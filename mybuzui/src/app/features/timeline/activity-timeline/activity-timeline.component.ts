import { Component, Input, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule, DatePipe, KeyValuePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TimelineService } from '../../../core/services/timeline.service';
import { ActivityTimeline, ActivityType, TimelineFilter } from '../../../core/models/timeline.model';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { MultiSelectModule } from 'primeng/multiselect';
import { CheckboxModule } from 'primeng/checkbox';
import { InputTextModule } from 'primeng/inputtext';
import { PaginatorModule } from 'primeng/paginator';
import { Page } from '../../../core/models/common.model';

@Component({
  selector: 'app-activity-timeline',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    KeyValuePipe,
    DatePipe,
    ToastModule,
    MultiSelectModule,
    CheckboxModule,
    InputTextModule,
    PaginatorModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './activity-timeline.component.html',
  styleUrls: ['./activity-timeline.component.scss']
})
export class ActivityTimelineComponent implements OnInit, OnChanges {
  @Input() entityType: string = '';
  @Input() entityId: string = '';
  @Input() showFilters: boolean = true;
  @Input() showStats: boolean = true;

  activities: ActivityTimeline[] = [];
  loading = false;
  page: number = 0;
  size: number = 50;
  totalElements: number = 0;
  
  // Filters
  filter: TimelineFilter = {
    page: 0,
    size: 50
  };
  selectedActivityTypes: ActivityType[] = [];
  activityTypes = Object.values(ActivityType);
  searchTerm: string = '';
  showImportantOnly: boolean = false;
  showPrivate: boolean = false;
  
  // Stats
  activityCount: number = 0;
  activityStats: { [key: string]: number } = {};

  constructor(
    private timelineService: TimelineService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    if (this.entityType && this.entityId) {
      this.loadTimeline();
      if (this.showStats) {
        this.loadStats();
      }
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if ((changes['entityType'] || changes['entityId']) && this.entityType && this.entityId) {
      this.loadTimeline();
      if (this.showStats) {
        this.loadStats();
      }
    }
  }

  loadTimeline(): void {
    if (!this.entityType || !this.entityId) return;
    
    this.loading = true;
    this.filter.entityType = this.entityType;
    this.filter.entityId = this.entityId;
    this.filter.activityTypes = this.selectedActivityTypes.length > 0 ? this.selectedActivityTypes : undefined;
    this.filter.searchTerm = this.searchTerm || undefined;
    this.filter.isImportant = this.showImportantOnly || undefined;
    this.filter.isPrivate = this.showPrivate || undefined;
    
    this.timelineService.getFilteredTimeline(this.filter).subscribe({
      next: (page: Page<ActivityTimeline>) => {
        this.activities = page.content;
        this.totalElements = page.totalElements;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load timeline'
        });
        this.loading = false;
      }
    });
  }

  loadStats(): void {
    if (!this.entityType || !this.entityId) return;
    
    this.timelineService.getActivityCount(this.entityType, this.entityId).subscribe({
      next: (count) => {
        this.activityCount = count;
      }
    });
    
    this.timelineService.getActivityStats(this.entityType, this.entityId).subscribe({
      next: (stats) => {
        this.activityStats = stats;
      }
    });
  }

  onFilterChange(): void {
    this.filter.page = 0;
    this.loadTimeline();
  }

  onPageChange(event: any): void {
    this.filter.page = event.page;
    this.filter.size = event.rows;
    this.loadTimeline();
  }

  getActivityIcon(type: ActivityType): string {
    const icons: { [key: string]: string } = {
      'CALL': 'pi-phone',
      'EMAIL': 'pi-envelope',
      'MEETING': 'pi-calendar',
      'TASK': 'pi-check-square',
      'NOTE': 'pi-file-edit',
      'FILE_UPLOAD': 'pi-upload',
      'FILE_DOWNLOAD': 'pi-download',
      'STATUS_CHANGE': 'pi-sync',
      'FIELD_UPDATE': 'pi-pencil',
      'CREATED': 'pi-plus-circle',
      'UPDATED': 'pi-refresh',
      'DELETED': 'pi-trash',
      'ASSIGNED': 'pi-user-plus',
      'UNASSIGNED': 'pi-user-minus',
      'TAG_ADDED': 'pi-tag',
      'TAG_REMOVED': 'pi-times',
      'CATEGORY_CHANGED': 'pi-folder',
      'CUSTOM': 'pi-circle'
    };
    return icons[type] || 'pi-circle';
  }

  getActivityColor(type: ActivityType): string {
    const colors: { [key: string]: string } = {
      'CALL': '#3498db',
      'EMAIL': '#e74c3c',
      'MEETING': '#9b59b6',
      'TASK': '#f39c12',
      'NOTE': '#95a5a6',
      'FILE_UPLOAD': '#27ae60',
      'FILE_DOWNLOAD': '#16a085',
      'STATUS_CHANGE': '#34495e',
      'FIELD_UPDATE': '#1abc9c',
      'CREATED': '#2ecc71',
      'UPDATED': '#3498db',
      'DELETED': '#e74c3c',
      'ASSIGNED': '#9b59b6',
      'UNASSIGNED': '#95a5a6',
      'TAG_ADDED': '#f39c12',
      'TAG_REMOVED': '#e67e22',
      'CATEGORY_CHANGED': '#16a085',
      'CUSTOM': '#7f8c8d'
    };
    return colors[type] || '#7f8c8d';
  }

  formatActivityType(type: ActivityType | string): string {
    const normalized = (type || '').toString();
    return normalized.replace(/_/g, ' ').toLowerCase()
      .replace(/\b\w/g, l => l.toUpperCase());
  }
}


