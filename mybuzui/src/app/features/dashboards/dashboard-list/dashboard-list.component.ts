import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { DashboardService } from '../../../core/services/dashboard.service';
import { Dashboard } from '../../../core/models/dashboard.model';
import { MessageService } from 'primeng/api';
import { CardModule } from 'primeng/card';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { InputNumberModule } from 'primeng/inputnumber';
import { CheckboxModule } from 'primeng/checkbox';
import { TooltipModule } from 'primeng/tooltip';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-dashboard-list',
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
    InputNumberModule,
    CheckboxModule,
    TooltipModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './dashboard-list.component.html',
  styleUrls: ['./dashboard-list.component.scss']
})
export class DashboardListComponent implements OnInit {
  dashboards: Dashboard[] = [];
  loading = false;
  displayDialog = false;
  selectedDashboard?: Dashboard;
  userId: string = '';

  constructor(
    private dashboardService: DashboardService,
    private messageService: MessageService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    this.loadDashboards();
  }

  loadDashboards(): void {
    this.loading = true;
    this.dashboardService.getUserDashboards(this.userId).subscribe({
      next: (dashboards) => {
        // Defer mutation to next macrotask to avoid ExpressionChanged errors with mock responses
        setTimeout(() => {
          this.dashboards = dashboards;
          this.loading = false;
        });
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load dashboards'
        });
        setTimeout(() => {
          this.loading = false;
        });
      }
    });
  }

  createDashboard(): void {
    this.selectedDashboard = {
      dashboardName: '',
      layoutConfig: JSON.stringify({ columns: 12, rowHeight: 50, margin: [10, 10] }),
      widgetConfigs: JSON.stringify([]),
      isDefault: false,
      isShared: false,
      isActive: true,
      userId: this.userId
    };
    this.displayDialog = true;
  }

  editDashboard(dashboard: Dashboard): void {
    this.selectedDashboard = { ...dashboard };
    this.displayDialog = true;
  }

  deleteDashboard(dashboard: Dashboard): void {
    if (!dashboard.id) return;
    
    if (confirm(`Are you sure you want to delete the dashboard "${dashboard.dashboardName}"?`)) {
      this.dashboardService.deleteDashboard(dashboard.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Dashboard deleted successfully'
          });
          this.loadDashboards();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete dashboard'
          });
        }
      });
    }
  }

  viewDashboard(dashboard: Dashboard): void {
    if (dashboard.id) {
      this.router.navigate(['/dashboards', dashboard.id]);
    }
  }

  setDefault(dashboard: Dashboard): void {
    if (!dashboard.id) return;
    
    const updated = { ...dashboard, isDefault: true };
    this.dashboardService.updateDashboard(dashboard.id, updated).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Default dashboard updated'
        });
        this.loadDashboards();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to set default dashboard'
        });
      }
    });
  }

  saveDashboard(): void {
    if (!this.selectedDashboard) return;

    const dashboard = { ...this.selectedDashboard };
    
    if (dashboard.id) {
      this.dashboardService.updateDashboard(dashboard.id, dashboard).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Dashboard updated successfully'
          });
          this.displayDialog = false;
          this.loadDashboards();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to update dashboard'
          });
        }
      });
    } else {
      this.dashboardService.createDashboard(dashboard).subscribe({
        next: (created) => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Dashboard created successfully'
          });
          this.displayDialog = false;
          this.router.navigate(['/dashboards', created.id, 'edit']);
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to create dashboard'
          });
        }
      });
    }
  }
}


