import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { ChartModule } from 'primeng/chart';
import { ActivatedRoute, Router } from '@angular/router';
import { DashboardService } from '../../../core/services/dashboard.service';
import { Dashboard, Widget, WidgetType } from '../../../core/models/dashboard.model';
import { MessageService } from 'primeng/api';
import { interval, Subscription } from 'rxjs';

@Component({
  selector: 'app-dashboard-viewer',
  standalone: true,
  imports: [CommonModule, ButtonModule, TableModule, ChartModule],
  templateUrl: './dashboard-viewer.component.html',
  styleUrls: ['./dashboard-viewer.component.scss']
})
export class DashboardViewerComponent implements OnInit {
  dashboard?: Dashboard;
  loading = false;
  editMode = false;
  refreshSubscription?: Subscription;
  userId: string = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private dashboardService: DashboardService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    const id = this.route.snapshot.params['id'];
    const mode = this.route.snapshot.queryParams['mode'];
    this.editMode = mode === 'edit';
    
    if (id) {
      this.loadDashboard(id);
    }
  }

  ngOnDestroy(): void {
    if (this.refreshSubscription) {
      this.refreshSubscription.unsubscribe();
    }
  }

  loadDashboard(id: string): void {
    this.loading = true;
    this.dashboardService.getDashboardById(id).subscribe({
      next: (dashboard) => {
        this.dashboard = dashboard;
        this.loading = false;
        this.setupAutoRefresh();
        this.loadWidgetData();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load dashboard'
        });
        this.loading = false;
      }
    });
  }

  loadWidgetData(): void {
    if (!this.dashboard?.id || !this.dashboard.widgets) return;
    
    // Refresh dashboard to get latest widget data
    this.dashboardService.refreshDashboard(this.dashboard.id).subscribe({
      next: (dashboard) => {
        this.dashboard = dashboard;
      },
      error: (err) => {
        console.error('Failed to refresh widget data', err);
      }
    });
  }

  setupAutoRefresh(): void {
    if (this.refreshSubscription) {
      this.refreshSubscription.unsubscribe();
    }
    
    if (this.dashboard?.refreshInterval && this.dashboard.refreshInterval > 0) {
      this.refreshSubscription = interval(this.dashboard.refreshInterval * 1000)
        .subscribe(() => {
          this.loadWidgetData();
        });
    }
  }

  toggleEditMode(): void {
    this.editMode = !this.editMode;
    if (this.editMode && this.dashboard?.id) {
      this.router.navigate(['/dashboards', this.dashboard.id], {
        queryParams: { mode: 'edit' }
      });
    } else {
      this.router.navigate(['/dashboards', this.dashboard?.id]);
    }
  }

  saveLayout(): void {
    if (!this.dashboard?.id) return;
    
    this.dashboardService.updateDashboard(this.dashboard.id, {
      layoutConfig: this.dashboard.layoutConfig,
      widgetConfigs: JSON.stringify(this.dashboard.widgets || [])
    }).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Dashboard layout saved'
        });
        this.editMode = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to save dashboard layout'
        });
      }
    });
  }

  refreshDashboard(): void {
    if (this.dashboard?.id) {
      this.loadWidgetData();
    }
  }

  getWidgetTypeLabel(type: WidgetType): string {
    return type.replace(/_/g, ' ').toLowerCase()
      .replace(/\b\w/g, l => l.toUpperCase());
  }

  removeWidget(widget: Widget): void {
    if (!this.dashboard?.widgets) return;
    this.dashboard.widgets = this.dashboard.widgets.filter(w => w.id !== widget.id);
  }

  showAddWidgetDialog = false;
  chartOptions = {
    responsive: true,
    maintainAspectRatio: false
  };
}


