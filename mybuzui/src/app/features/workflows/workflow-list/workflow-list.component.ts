import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { WorkflowService } from '../../../core/services/workflow.service';
import { Workflow, ENTITY_TYPES, TRIGGER_TYPES } from '../../../core/models/workflow.model';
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
import { WorkflowFormComponent } from '../workflow-form/workflow-form.component';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-workflow-list',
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
    WorkflowFormComponent,
    TagModule,
    TooltipModule
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './workflow-list.component.html',
  styleUrls: ['./workflow-list.component.scss']
})
export class WorkflowListComponent implements OnInit {
  workflows: Workflow[] = [];
  loading = false;
  searchTerm = '';
  selectedEntityType: string | null = null;
  selectedTriggerType: string | null = null;
  activeOnly = false;
  showCreateDialog = false;
  selectedWorkflow: Workflow | null = null;

  entityTypeOptions = ENTITY_TYPES.map(type => ({ label: type, value: type }));
  triggerTypeOptions = TRIGGER_TYPES.map(type => ({ label: type, value: type }));

  constructor(
    private workflowService: WorkflowService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadWorkflows();
  }

  loadWorkflows(): void {
    this.loading = true;
    this.workflowService.getAllWorkflows().subscribe({
      next: (workflows) => {
        this.workflows = workflows;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load workflows'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.workflowService.getAllWorkflows(this.searchTerm).subscribe({
        next: (workflows) => {
          this.workflows = workflows;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  onEntityTypeFilter(): void {
    this.loading = true;
    this.workflowService.getAllWorkflows(undefined, this.selectedEntityType || undefined).subscribe({
      next: (workflows) => {
        this.workflows = workflows;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  onTriggerTypeFilter(): void {
    this.loading = true;
    this.workflowService.getAllWorkflows(undefined, undefined, this.selectedTriggerType || undefined).subscribe({
      next: (workflows) => {
        this.workflows = workflows;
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
    this.workflowService.getAllWorkflows(undefined, undefined, undefined, this.activeOnly).subscribe({
      next: (workflows) => {
        this.workflows = workflows;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  editWorkflow(workflow: Workflow): void {
    this.selectedWorkflow = workflow;
    this.showCreateDialog = true;
  }

  confirmDelete(workflow: Workflow): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${workflow.name}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteWorkflow(workflow);
      }
    });
  }

  deleteWorkflow(workflow: Workflow): void {
    if (workflow.id) {
      this.workflowService.deleteWorkflow(workflow.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Workflow deleted successfully'
          });
          this.loadWorkflows();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete workflow'
          });
        }
      });
    }
  }

  onWorkflowSaved(): void {
    this.showCreateDialog = false;
    this.loadWorkflows();
  }

  resetForm(): void {
    this.selectedWorkflow = null;
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Active') return 'success';
    if (status === 'Inactive') return 'warn';
    return 'secondary';
  }
}
