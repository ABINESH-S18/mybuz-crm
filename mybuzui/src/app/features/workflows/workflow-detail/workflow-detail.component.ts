import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { WorkflowService } from '../../../core/services/workflow.service';
import { Workflow } from '../../../core/models/workflow.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { TableModule } from 'primeng/table';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-workflow-detail',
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
  templateUrl: './workflow-detail.component.html',
  styleUrls: ['./workflow-detail.component.scss']
})
export class WorkflowDetailComponent implements OnInit {
  workflow: Workflow | null = null;
  loading = false;

  constructor(
    private route: ActivatedRoute,
    private workflowService: WorkflowService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadWorkflow(id);
    }
  }

  loadWorkflow(id: string): void {
    this.loading = true;
    this.workflowService.getWorkflowById(id).subscribe({
      next: (workflow) => {
        this.workflow = workflow;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load workflow'
        });
      }
    });
  }

  editWorkflow(): void {
    // TODO: Navigate to edit or open edit dialog
    console.log('Edit workflow:', this.workflow);
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Active') return 'success';
    if (status === 'Inactive') return 'warn';
    return 'secondary';
  }
}
