import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { IntegrationService } from '../../../core/services/integration.service';
import { Integration, INTEGRATION_TYPES, PROVIDERS } from '../../../core/models/integration.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { IntegrationFormComponent } from '../integration-form/integration-form.component';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-integration-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    TableModule,
    CardModule,
    ButtonModule,
    InputTextModule,
    SelectModule,
    ToastModule,
    DialogModule,
    ConfirmDialogModule,
    IntegrationFormComponent,
    TagModule,
    TooltipModule
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './integration-list.component.html',
  styleUrls: ['./integration-list.component.scss']
})
export class IntegrationListComponent implements OnInit {
  integrations: Integration[] = [];
  loading = false;
  searchTerm = '';
  selectedType: string | null = null;
  selectedProvider: string | null = null;
  activeOnly = false;
  showCreateDialog = false;
  selectedIntegration: Integration | null = null;
  testingIds = new Set<string>();

  typeOptions = INTEGRATION_TYPES.map(type => ({ label: type, value: type }));
  providerOptions = PROVIDERS.map(provider => ({ label: provider, value: provider }));

  constructor(
    private integrationService: IntegrationService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadIntegrations();
  }

  loadIntegrations(): void {
    this.loading = true;
    this.integrationService.getAllIntegrations().subscribe({
      next: (integrations) => {
        this.integrations = integrations;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load integrations'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.integrationService.getAllIntegrations(this.searchTerm).subscribe({
        next: (integrations) => {
          this.integrations = integrations;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  onTypeFilter(): void {
    this.loading = true;
    this.integrationService.getAllIntegrations(undefined, this.selectedType || undefined).subscribe({
      next: (integrations) => {
        this.integrations = integrations;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  onProviderFilter(): void {
    this.loading = true;
    this.integrationService.getAllIntegrations(undefined, undefined, this.selectedProvider || undefined).subscribe({
      next: (integrations) => {
        this.integrations = integrations;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  toggleActiveOnly(): void {
    this.activeOnly = !this.activeOnly;
    this.loading = true;
    this.integrationService.getAllIntegrations(undefined, undefined, undefined, this.activeOnly).subscribe({
      next: (integrations) => {
        this.integrations = integrations;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  editIntegration(integration: Integration): void {
    this.selectedIntegration = integration;
    this.showCreateDialog = true;
  }

  testConnection(integration: Integration): void {
    if (!integration.id) return;

    this.testingIds.add(integration.id);
    this.integrationService.testConnection(integration.id).subscribe({
      next: (result) => {
        this.testingIds.delete(integration.id!);
        this.messageService.add({
          severity: result.status === 'Active' ? 'success' : 'warn',
          summary: result.status === 'Active' ? 'Success' : 'Warning',
          detail: result.status === 'Active' ? 'Connection test successful' : (result.errorMessage || 'Connection test failed')
        });
        this.loadIntegrations();
      },
      error: () => {
        this.testingIds.delete(integration.id!);
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to test connection'
        });
      }
    });
  }

  confirmDelete(integration: Integration): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${integration.name}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteIntegration(integration);
      }
    });
  }

  deleteIntegration(integration: Integration): void {
    if (integration.id) {
      this.integrationService.deleteIntegration(integration.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Integration deleted successfully'
          });
          this.loadIntegrations();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete integration'
          });
        }
      });
    }
  }

  onIntegrationSaved(): void {
    this.showCreateDialog = false;
    this.loadIntegrations();
  }

  resetForm(): void {
    this.selectedIntegration = null;
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Active') return 'success';
    if (status === 'Error') return 'danger';
    if (status === 'Testing') return 'info';
    return 'secondary';
  }
}
