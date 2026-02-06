type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CaseService } from '../../../core/services/case.service';
import { Case, CASE_STATUSES, CASE_PRIORITIES, CASE_TYPES } from '../../../core/models/case.model';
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
import { CaseFormComponent } from '../case-form/case-form.component';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';

@Component({
  selector: 'app-case-list',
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
    CaseFormComponent,
    TagModule,
    TooltipModule
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './case-list.component.html',
  styleUrls: ['./case-list.component.scss']
})
export class CaseListComponent implements OnInit {
  cases: Case[] = [];
  loading = false;
  searchTerm = '';
  selectedStatus: string | null = null;
  selectedPriority: string | null = null;
  selectedType: string | null = null;
  showCreateDialog = false;
  selectedCase: Case | null = null;

  statusOptions = CASE_STATUSES.map(status => ({ label: status, value: status }));
  priorityOptions = CASE_PRIORITIES.map(priority => ({ label: priority, value: priority }));
  typeOptions = CASE_TYPES.map(type => ({ label: type, value: type }));

  constructor(
    private caseService: CaseService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadCases();
  }

  loadCases(): void {
    this.loading = true;
    this.caseService.getAllCases().subscribe({
      next: (cases) => {
        this.cases = cases;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load cases'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.caseService.getAllCases(this.searchTerm).subscribe({
        next: (cases) => {
          this.cases = cases;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  onStatusFilter(): void {
    this.loading = true;
    this.caseService.getAllCases(undefined, this.selectedStatus || undefined).subscribe({
      next: (cases) => {
        this.cases = cases;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  onPriorityFilter(): void {
    this.loading = true;
    this.caseService.getAllCases(undefined, undefined, this.selectedPriority || undefined).subscribe({
      next: (cases) => {
        this.cases = cases;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  onTypeFilter(): void {
    this.loading = true;
    this.caseService.getAllCases(undefined, undefined, undefined, this.selectedType || undefined).subscribe({
      next: (cases) => {
        this.cases = cases;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  editCase(caseItem: Case): void {
    this.selectedCase = caseItem;
    this.showCreateDialog = true;
  }

  confirmDelete(caseItem: Case): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete case "${caseItem.caseNumber}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteCase(caseItem);
      }
    });
  }

  deleteCase(caseItem: Case): void {
    if (caseItem.id) {
      this.caseService.deleteCase(caseItem.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Case deleted successfully'
          });
          this.loadCases();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete case'
          });
        }
      });
    }
  }

  onCaseSaved(): void {
    this.showCreateDialog = false;
    this.loadCases();
  }

  resetForm(): void {
    this.selectedCase = null;
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Closed' || status === 'Resolved') return 'success';
    if (status === 'In Progress') return 'info';
    if (status === 'Pending Input') return 'warn';
    if (status === 'Rejected') return 'danger';
    return 'secondary';
  }

  getPrioritySeverity(priority?: string): TagSeverity {
    if (priority === 'P1') return 'danger';
    if (priority === 'P2') return 'warn';
    if (priority === 'P3') return 'info';
    if (priority === 'P4') return 'secondary';
    return 'secondary';
  }
}


