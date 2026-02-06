type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { AuditService } from '../../../core/services/audit.service';
import { AuditLog, AuditLogPage, AUDIT_ACTIONS, AUDIT_STATUSES } from '../../../core/models/audit-log.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { DatePickerModule } from 'primeng/datepicker';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { TagModule } from 'primeng/tag';
import { DialogModule } from 'primeng/dialog';
import { PaginatorModule } from 'primeng/paginator';

@Component({
  selector: 'app-audit-log-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    CardModule,
    ButtonModule,
    InputTextModule,
    SelectModule,
    DatePickerModule,
    ToastModule,
    TagModule,
    DialogModule,
    PaginatorModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './audit-log-list.component.html',
  styleUrls: ['./audit-log-list.component.scss']
})
export class AuditLogListComponent implements OnInit {
  auditLogs: AuditLog[] = [];
  loading = false;
  totalRecords = 0;
  pageSize = 20;
  first = 0;
  showDetailsDialog = false;
  selectedLog: AuditLog | null = null;

  filters = {
    entityType: null as string | null,
    entityId: null as string | null,
    userId: null as string | null,
    action: null as string | null,
    status: null as string | null,
    startDate: null as Date | null,
    endDate: null as Date | null
  };

  entityTypeOptions: any[] = [];
  actionOptions = AUDIT_ACTIONS.map(action => ({ label: action, value: action }));
  statusOptions = AUDIT_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private auditService: AuditService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadEntityTypes();
    this.loadAuditLogs();
  }

  loadEntityTypes(): void {
    this.auditService.getEntityTypes().subscribe({
      next: (types) => {
        this.entityTypeOptions = types.map(type => ({ label: type, value: type }));
      }
    });
  }

  loadAuditLogs(event?: any): void {
    this.loading = true;
    const page = event ? event.first / event.rows : this.first / this.pageSize;

    const filterParams: any = {};
    if (this.filters.entityType) filterParams.entityType = this.filters.entityType;
    if (this.filters.entityId) filterParams.entityId = this.filters.entityId;
    if (this.filters.userId) filterParams.userId = this.filters.userId;
    if (this.filters.action) filterParams.action = this.filters.action;
    if (this.filters.status) filterParams.status = this.filters.status;
    if (this.filters.startDate) filterParams.startDate = this.filters.startDate.toISOString();
    if (this.filters.endDate) filterParams.endDate = this.filters.endDate.toISOString();

    this.auditService.getAllAuditLogs(page, this.pageSize, 'createdAt', 'DESC', filterParams).subscribe({
      next: (pageData: AuditLogPage) => {
        this.auditLogs = pageData.content;
        this.totalRecords = pageData.totalElements;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load audit logs'
        });
      }
    });
  }

  applyFilters(): void {
    this.first = 0;
    this.loadAuditLogs();
  }

  clearFilters(): void {
    this.filters = {
      entityType: null,
      entityId: null,
      userId: null,
      action: null,
      status: null,
      startDate: null,
      endDate: null
    };
    this.applyFilters();
  }

  onEntityIdChange(): void {
    // Debounce could be added here
    this.applyFilters();
  }

  onPageChange(event: any): void {
    this.first = event.first;
    this.pageSize = event.rows;
    this.loadAuditLogs(event);
  }

  viewDetails(log: AuditLog): void {
    this.selectedLog = log;
    this.showDetailsDialog = true;
  }

  getActionSeverity(action: string): TagSeverity {
    if (action === 'DELETE') return 'danger';
    if (action === 'CREATE') return 'success';
    if (action === 'UPDATE') return 'info';
    return 'secondary';
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'ERROR' || status === 'FAILURE') return 'danger';
    if (status === 'SUCCESS') return 'success';
    return 'info';
  }
}
