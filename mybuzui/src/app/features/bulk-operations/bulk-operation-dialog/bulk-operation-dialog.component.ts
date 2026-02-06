import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BulkOperationService } from '../../../core/services/bulk-operation.service';
import {
  BulkOperationRequest,
  BulkOperationPreview,
  BULK_OPERATION_TYPES
} from '../../../core/models/bulk-operation.model';
import { DialogModule } from 'primeng/dialog';
import { ButtonModule } from 'primeng/button';
import { SelectModule } from 'primeng/select';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { ProgressBarModule } from 'primeng/progressbar';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { CardModule } from 'primeng/card';
import { TabsModule } from 'primeng/tabs';

@Component({
  selector: 'app-bulk-operation-dialog',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    DialogModule,
    ButtonModule,
    SelectModule,
    InputTextModule,
    TextareaModule,
    TableModule,
    TagModule,
    ProgressBarModule,
    ToastModule,
    CardModule,
    TabsModule
  ],
  providers: [MessageService],
  templateUrl: './bulk-operation-dialog.component.html',
  styleUrls: ['./bulk-operation-dialog.component.scss']
})
export class BulkOperationDialogComponent implements OnInit {
  @Input() visible = false;
  @Input() moduleName: string = '';
  @Input() selectedIds: string[] = [];
  @Output() closed = new EventEmitter<void>();
  @Output() executed = new EventEmitter<void>();

  operationRequest: BulkOperationRequest = {
    moduleName: '',
    operationType: 'Update',
    selectedIds: [],
    updateData: {}
  };

  operationTypeOptions = BULK_OPERATION_TYPES.map(type => ({
    label: type,
    value: type
  }));

  preview: BulkOperationPreview | null = null;
  previewLoading = false;
  executing = false;

  constructor(
    private bulkOperationService: BulkOperationService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.operationRequest.moduleName = this.moduleName;
    this.operationRequest.selectedIds = [...this.selectedIds];
    this.operationRequest.updateData = {};
  }

  showUpdateFields(): boolean {
    return ['Update', 'Assign', 'StatusChange'].includes(this.operationRequest.operationType);
  }

  getUpdateFields(): Array<{ key: string; label: string }> {
    const fields: Array<{ key: string; label: string }> = [];
    
    switch (this.operationRequest.operationType) {
      case 'Update':
        if (this.moduleName === 'Account') {
          fields.push({ key: 'accountType', label: 'Account Type' });
          fields.push({ key: 'industry', label: 'Industry' });
          fields.push({ key: 'rating', label: 'Rating' });
        } else if (this.moduleName === 'Contact') {
          fields.push({ key: 'title', label: 'Title' });
          fields.push({ key: 'department', label: 'Department' });
        } else if (this.moduleName === 'Lead') {
          fields.push({ key: 'leadSource', label: 'Lead Source' });
          fields.push({ key: 'status', label: 'Status' });
        } else if (this.moduleName === 'Opportunity') {
          fields.push({ key: 'stage', label: 'Stage' });
          fields.push({ key: 'probability', label: 'Probability' });
        }
        break;
      case 'Assign':
        fields.push({ key: 'assignedTo', label: 'Assigned To' });
        break;
      case 'StatusChange':
        if (this.moduleName === 'Lead') {
          fields.push({ key: 'status', label: 'Status' });
        } else if (this.moduleName === 'Opportunity') {
          fields.push({ key: 'stage', label: 'Stage' });
        } else if (this.moduleName === 'Case') {
          fields.push({ key: 'status', label: 'Status' });
        }
        break;
    }
    
    return fields;
  }

  onOperationTypeChange(): void {
    this.operationRequest.updateData = {};
    this.preview = null;
  }

  previewOperation(): void {
    if (!this.operationRequest.selectedIds || this.operationRequest.selectedIds.length === 0) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'Please select at least one record'
      });
      return;
    }

    this.previewLoading = true;
    this.bulkOperationService.previewOperation(this.operationRequest).subscribe({
      next: (preview) => {
        this.preview = preview;
        this.previewLoading = false;
      },
      error: () => {
        this.previewLoading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to preview operation'
        });
      }
    });
  }

  canExecute(): boolean {
    if (this.operationRequest.operationType === 'Delete') {
      return this.selectedIds.length > 0;
    }
    return this.selectedIds.length > 0 && 
           this.operationRequest.updateData && 
           Object.keys(this.operationRequest.updateData).length > 0;
  }

  executeOperation(): void {
    if (!this.canExecute()) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation Error',
        detail: 'Please fill in all required fields'
      });
      return;
    }

    this.executing = true;
    this.bulkOperationService.executeOperation(this.operationRequest).subscribe({
      next: () => {
        this.executing = false;
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Bulk operation started successfully'
        });
        this.executed.emit();
        this.onClose();
      },
      error: () => {
        this.executing = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to execute bulk operation'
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

  onClose(): void {
    this.visible = false;
    this.closed.emit();
  }
}
