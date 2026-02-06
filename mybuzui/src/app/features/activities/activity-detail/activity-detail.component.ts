import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { ActivityService } from '../../../core/services/activity.service';
import { Activity } from '../../../core/models/activity.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-activity-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    CardModule,
    ButtonModule,
    TabsModule,
    TagModule,
    ToastModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './activity-detail.component.html',
  styleUrls: ['./activity-detail.component.scss']
})
export class ActivityDetailComponent implements OnInit {
  activity: Activity | null = null;
  loading = false;

  constructor(
    private route: ActivatedRoute,
    private activityService: ActivityService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadActivity(id);
    }
  }

  loadActivity(id: string): void {
    this.loading = true;
    this.activityService.getActivityById(id).subscribe({
      next: (activity) => {
        this.activity = activity;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load activity'
        });
      }
    });
  }

  editActivity(): void {
    // TODO: Navigate to edit or open edit dialog
    console.log('Edit activity:', this.activity);
  }

  getTypeSeverity(type: string): TagSeverity {
    if (type === 'Task') return 'info';
    if (type === 'Call') return 'warn';
    if (type === 'Meeting') return 'success';
    return 'secondary';
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Completed') return 'success';
    if (status === 'In Progress') return 'info';
    if (status === 'Deferred') return 'warn';
    return 'secondary';
  }

  getPrioritySeverity(priority?: string): TagSeverity {
    if (priority === 'High') return 'danger';
    if (priority === 'Medium') return 'warn';
    if (priority === 'Low') return 'info';
    return 'secondary';
  }

  getRelatedInfo(): string {
    if (this.activity?.relatedModule && this.activity?.relatedId) {
      return `${this.activity.relatedModule} (${this.activity.relatedId.substring(0, 8)}...)`;
    }
    return '-';
  }

  formatDuration(seconds: number): string {
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    const secs = seconds % 60;

    if (hours > 0) {
      return `${hours}h ${minutes}m ${secs}s`;
    } else if (minutes > 0) {
      return `${minutes}m ${secs}s`;
    } else {
      return `${secs}s`;
    }
  }
}
