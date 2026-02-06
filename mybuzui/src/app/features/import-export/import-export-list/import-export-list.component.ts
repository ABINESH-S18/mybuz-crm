import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ImportExportService } from '../../../core/services/import-export.service';
import { ImportJob, ExportJob } from '../../../core/models/import-export.model';
import { Page } from '../../../core/models/common.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { TagModule } from 'primeng/tag';
import { TabsModule } from 'primeng/tabs';
import { FileUploadModule } from 'primeng/fileupload';
import { DialogModule } from 'primeng/dialog';
import { ProgressBarModule } from 'primeng/progressbar';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { PaginatorModule } from 'primeng/paginator';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-import-export-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    CardModule,
    ButtonModule,
    SelectModule,
    ToastModule,
    TagModule,
    TabsModule,
    FileUploadModule,
    DialogModule,
    ProgressBarModule,
    ConfirmDialogModule,
    PaginatorModule
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './import-export-list.component.html',
  styleUrls: ['./import-export-list.component.scss']
})
export class ImportExportListComponent implements OnInit {
  importJobs: ImportJob[] = [];
  exportJobs: ExportJob[] = [];
  importLoading = false;
  exportLoading = false;
  importTotalRecords = 0;
  exportTotalRecords = 0;
  pageSize = 20;
  importFirst = 0;
  exportFirst = 0;
  importEntityType: string | null = null;
  exportEntityType: string | null = null;
  showImportDialog = false;
  showExportDialog = false;
  selectedFile: File | null = null;

  importForm = {
    entityType: null as string | null
  };

  exportForm = {
    entityType: null as string | null,
    fileType: 'CSV' as string
  };

  entityTypesForImport = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice', 'Campaign'];
  fileTypes = ['CSV', 'XLSX', 'PDF'];
  entityTypeOptions = this.entityTypesForImport.map((type: string) => ({ label: type, value: type }));
  fileTypeOptions = this.fileTypes.map((type: string) => ({ label: type, value: type }));

  constructor(
    private importExportService: ImportExportService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadImportJobs();
    this.loadExportJobs();
  }

  loadImportJobs(event?: any): void {
    this.importLoading = true;
    const page = event ? event.first / event.rows : this.importFirst / this.pageSize;
    
    this.importExportService.getAllImportJobs(page, this.pageSize, this.importEntityType || undefined).subscribe(
      (result: any) => {
        this.importJobs = result.content;
        this.importTotalRecords = result.totalElements;
        this.importLoading = false;
      },
      () => {
        this.importLoading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load import jobs'
        });
      }
    );
  }

  loadExportJobs(event?: any): void {
    this.exportLoading = true;
    const page = event ? event.first / event.rows : this.exportFirst / this.pageSize;
    
    this.importExportService.getAllExportJobs(page, this.pageSize, this.exportEntityType || undefined).subscribe(
      (result: any) => {
        this.exportJobs = result.content;
        this.exportTotalRecords = result.totalElements;
        this.exportLoading = false;
      },
      () => {
        this.exportLoading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load export jobs'
        });
      }
    );
  }

  onImportPageChange(event: any): void {
    this.importFirst = event.first;
    this.pageSize = event.rows;
    this.loadImportJobs(event);
  }

  onExportPageChange(event: any): void {
    this.exportFirst = event.first;
    this.pageSize = event.rows;
    this.loadExportJobs(event);
  }

  onFileSelect(event: any): void {
    this.selectedFile = event.files[0];
  }

  submitImport(): void {
    if (!this.importForm.entityType || !this.selectedFile) return;

    this.importExportService.createImportJob(
      this.importForm.entityType,
      this.selectedFile
    ).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Import job created successfully'
        });
        this.showImportDialog = false;
        this.selectedFile = null;
        this.importForm.entityType = null;
        this.loadImportJobs();
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to create import job'
        });
      }
    });
  }

  submitExport(): void {
    if (!this.exportForm.entityType || !this.exportForm.fileType) return;

    this.importExportService.createExportJob(
      this.exportForm.entityType,
      this.exportForm.fileType
    ).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Export job created successfully'
        });
        this.showExportDialog = false;
        this.exportForm = { entityType: null, fileType: 'CSV' };
        this.loadExportJobs();
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to create export job'
        });
      }
    });
  }

  cancelImportJob(job: ImportJob): void {
    if (!job.id) return;
    
    this.confirmationService.confirm({
      message: 'Are you sure you want to cancel this import job?',
      header: 'Confirm Cancel',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.importExportService.cancelImportJob(job.id!).subscribe({
          next: () => {
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Import job cancelled'
            });
            this.loadImportJobs();
          },
          error: () => {
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to cancel import job'
            });
          }
        });
      }
    });
  }

  cancelExportJob(job: ExportJob): void {
    if (!job.id) return;
    
    this.confirmationService.confirm({
      message: 'Are you sure you want to cancel this export job?',
      header: 'Confirm Cancel',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.importExportService.cancelExportJob(job.id!).subscribe({
          next: () => {
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Export job cancelled'
            });
            this.loadExportJobs();
          },
          error: () => {
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to cancel export job'
            });
          }
        });
      }
    });
  }

  downloadExportFile(job: ExportJob): void {
    if (!job.id) return;
    
    this.importExportService.downloadExportFile(job.id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = job.fileName || 'export.csv';
        a.click();
        window.URL.revokeObjectURL(url);
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to download export file'
        });
      }
    });
  }

  downloadErrorFile(job: ImportJob): void {
    if (!job.id) return;
    
    this.importExportService.downloadErrorFile(job.id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'errors.csv';
        a.click();
        window.URL.revokeObjectURL(url);
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to download error file'
        });
      }
    });
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'COMPLETED') return 'success';
    if (status === 'FAILED') return 'danger';
    if (status === 'PROCESSING') return 'info';
    if (status === 'CANCELLED') return 'secondary';
    return 'warn';
  }

  formatFileSize(bytes: number): string {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
  }
}


