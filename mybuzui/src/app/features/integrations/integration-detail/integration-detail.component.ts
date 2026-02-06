import { Component, OnInit, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { IntegrationService } from '../../../core/services/integration.service';
import { Integration, IntegrationLog } from '../../../core/models/integration.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { TableModule } from 'primeng/table';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-integration-detail',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    CardModule,
    ButtonModule,
    TabsModule,
    TagModule,
    TableModule,
    ToastModule
  ],
  providers: [MessageService, DatePipe],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
  templateUrl: './integration-detail.component.html',
  styleUrls: ['./integration-detail.component.scss']
})
export class IntegrationDetailComponent implements OnInit {
  integration: Integration | null = null;
  logs: IntegrationLog[] = [];
  loading = false;
  logsLoading = false;
  testing = false;

  constructor(
    private route: ActivatedRoute,
    private integrationService: IntegrationService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadIntegration(id);
      this.loadLogs(id);
    }
  }

  loadIntegration(id: string): void {
    this.loading = true;
    this.integrationService.getIntegrationById(id).subscribe({
      next: (integration) => {
        this.integration = integration;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load integration'
        });
      }
    });
  }

  loadLogs(id: string): void {
    this.logsLoading = true;
    this.integrationService.getIntegrationLogs(id).subscribe({
      next: (logs) => {
        this.logs = logs;
        this.logsLoading = false;
      },
      error: () => {
        this.logsLoading = false;
      }
    });
  }

  testConnection(): void {
    if (!this.integration?.id) return;

    this.testing = true;
    this.integrationService.testConnection(this.integration.id).subscribe({
      next: (result) => {
        this.testing = false;
        this.integration = result;
        this.messageService.add({
          severity: result.status === 'Active' ? 'success' : 'warn',
          summary: result.status === 'Active' ? 'Success' : 'Warning',
          detail: result.status === 'Active' ? 'Connection test successful' : (result.errorMessage || 'Connection test failed')
        });
      },
      error: () => {
        this.testing = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to test connection'
        });
      }
    });
  }

  editIntegration(): void {
    // TODO: Navigate to edit or open edit dialog
    console.log('Edit integration:', this.integration);
  }

  viewLogDetails(log: IntegrationLog): void {
    // TODO: Show log details in a dialog
    console.log('Log details:', log);
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Active') return 'success';
    if (status === 'Error') return 'danger';
    if (status === 'Testing') return 'info';
    return 'secondary';
  }

  getLogTypeSeverity(logType: string): TagSeverity {
    if (logType === 'Error') return 'danger';
    if (logType === 'Response') return 'success';
    return 'info';
  }

  getStatusCodeSeverity(statusCode: number): TagSeverity {
    if (statusCode >= 200 && statusCode < 300) return 'success';
    if (statusCode >= 400 && statusCode < 500) return 'warn';
    if (statusCode >= 500) return 'danger';
    return 'info';
  }
}
