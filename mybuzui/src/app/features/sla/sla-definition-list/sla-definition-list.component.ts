import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { SlaService } from '../../../core/services/sla.service';
import { SlaDefinition } from '../../../core/models/sla.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { SlaDefinitionFormComponent } from '../sla-definition-form/sla-definition-form.component';

@Component({
  selector: 'app-sla-definition-list',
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
    TagModule,
    TooltipModule,
    SlaDefinitionFormComponent
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './sla-definition-list.component.html',
  styleUrls: ['./sla-definition-list.component.scss']
})
export class SlaDefinitionListComponent implements OnInit {
  definitions: SlaDefinition[] = [];
  loading = false;
  searchTerm = '';
  selectedEntityType: string | null = null;
  showCreateDialog = false;
  selectedDefinition: SlaDefinition | null = null;

  entityTypeOptions = [
    { label: 'Case', value: 'Case' },
    { label: 'Task', value: 'Task' },
    { label: 'Opportunity', value: 'Opportunity' }
  ];

  constructor(
    private slaService: SlaService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadDefinitions();
  }

  loadDefinitions(): void {
    this.loading = true;
    this.slaService.getAllSlaDefinitions().subscribe({
      next: (definitions) => {
        this.definitions = definitions;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load SLA definitions'
        });
      }
    });
  }

  onSearch(): void {
    // Client-side filtering for now
  }

  onEntityTypeFilter(): void {
    // Client-side filtering for now
  }

  editDefinition(definition: SlaDefinition): void {
    this.selectedDefinition = definition;
    this.showCreateDialog = true;
  }

  resetForm(): void {
    this.selectedDefinition = null;
  }

  onDefinitionSaved(): void {
    this.showCreateDialog = false;
    this.loadDefinitions();
  }

  getEntityTypeSeverity(type?: string): 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast' | null | undefined {
    if (type === 'Case') return 'danger';
    if (type === 'Task') return 'warn';
    if (type === 'Opportunity') return 'success';
    return 'secondary';
  }
}


