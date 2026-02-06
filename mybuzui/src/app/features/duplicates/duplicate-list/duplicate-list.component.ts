import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { DuplicateService } from '../../../core/services/duplicate.service';
import { DuplicateRecord, DUPLICATE_STATUSES } from '../../../core/models/duplicate.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { SelectModule } from 'primeng/select';
import { TagModule } from 'primeng/tag';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-duplicate-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    TableModule,
    CardModule,
    ButtonModule,
    SelectModule,
    TagModule,
    ToastModule,
    DialogModule,
    ConfirmDialogModule
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './duplicate-list.component.html',
  styleUrls: ['./duplicate-list.component.scss']
})
export class DuplicateListComponent implements OnInit {
  duplicates: DuplicateRecord[] = [];
  loading = false;
  selectedModule: string | null = null;
  selectedStatus: string | null = null;

  moduleOptions = [
    { label: 'Account', value: 'Account' },
    { label: 'Contact', value: 'Contact' },
    { label: 'Lead', value: 'Lead' },
    { label: 'Opportunity', value: 'Opportunity' }
  ];

  statusOptions = DUPLICATE_STATUSES.map(status => ({
    label: status,
    value: status
  }));

  constructor(
    private duplicateService: DuplicateService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadDuplicates();
  }

  loadDuplicates(): void {
    this.loading = true;
    this.duplicateService.getAllDuplicateRecords(
      this.selectedModule || undefined,
      this.selectedStatus || undefined
    ).subscribe({
      next: (duplicates) => {
        this.duplicates = duplicates;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load duplicates'
        });
      }
    });
  }

  updateStatus(duplicate: DuplicateRecord, status: string): void {
    if (!duplicate.id) return;

    this.confirmationService.confirm({
      message: `Are you sure you want to mark this as ${status}?`,
      header: 'Confirm Action',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.duplicateService.updateDuplicateRecordStatus(duplicate.id!, status).subscribe({
          next: () => {
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Status updated successfully'
            });
            this.loadDuplicates();
          },
          error: () => {
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update status'
            });
          }
        });
      }
    });
  }

  getRecordName(record: any): string {
    if (!record) return 'Unknown';
    if (record.name) return record.name;
    if (record.firstName && record.lastName) {
      return `${record.firstName} ${record.lastName}`;
    }
    if (record.firstName) return record.firstName;
    if (record.email1) return record.email1;
    return 'Unknown';
  }

  getRecordLink(moduleName: string, recordId: string): string {
    const module = moduleName.toLowerCase();
    return `/${module}s/${recordId}`;
  }

  getStatusSeverity(status?: string): TagSeverity {
    switch (status) {
      case 'Pending':
        return 'warn';
      case 'Merged':
        return 'success';
      case 'Ignored':
        return 'secondary';
      case 'NotDuplicate':
        return 'info';
      default:
        return 'warn';
    }
  }
}
