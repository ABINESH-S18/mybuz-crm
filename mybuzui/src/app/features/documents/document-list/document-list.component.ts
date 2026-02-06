import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { DocumentService } from '../../../core/services/document.service';
import { Document, DOCUMENT_CATEGORIES, formatFileSize } from '../../../core/models/document.model';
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
import { FileUploadModule } from 'primeng/fileupload';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';

@Component({
  selector: 'app-document-list',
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
    FileUploadModule,
    TagModule,
    TooltipModule
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './document-list.component.html',
  styleUrls: ['./document-list.component.scss']
})
export class DocumentListComponent implements OnInit {
  documents: Document[] = [];
  loading = false;
  searchTerm = '';
  selectedCategory: string | null = null;
  showUploadDialog = false;
  selectedFile: File | null = null;
  uploadTitle = '';
  uploadDescription = '';
  uploadCategory: string | null = null;
  uploading = false;

  categoryOptions = DOCUMENT_CATEGORIES.map(cat => ({ label: cat, value: cat }));
  formatFileSize = formatFileSize;

  constructor(
    private documentService: DocumentService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadDocuments();
  }

  loadDocuments(): void {
    this.loading = true;
    this.documentService.getAllDocuments().subscribe({
      next: (documents) => {
        this.documents = documents;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load documents'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.documentService.getAllDocuments(this.searchTerm).subscribe({
        next: (documents) => {
          this.documents = documents;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  onCategoryFilter(): void {
    this.loading = true;
    this.documentService.getAllDocuments(undefined, this.selectedCategory || undefined).subscribe({
      next: (documents) => {
        this.documents = documents;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  onFileUpload(event: any): void {
    this.showUploadDialog = true;
  }

  onFileSelect(event: any): void {
    this.selectedFile = event.files[0];
  }

  uploadFile(): void {
    if (!this.selectedFile) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'Please select a file'
      });
      return;
    }

    this.uploading = true;
    const uploadData = {
      title: this.uploadTitle || undefined,
      description: this.uploadDescription || undefined,
      category: this.uploadCategory || undefined
    };

    this.documentService.uploadDocument(this.selectedFile, uploadData).subscribe({
      next: () => {
        this.uploading = false;
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Document uploaded successfully'
        });
        this.showUploadDialog = false;
        this.resetUpload();
        this.loadDocuments();
      },
      error: () => {
        this.uploading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to upload document'
        });
      }
    });
  }

  downloadDocument(document: Document): void {
    if (document.id) {
      this.documentService.downloadDocument(document.id).subscribe({
        next: (blob) => {
          const url = window.URL.createObjectURL(blob);
          const a = window.document.createElement('a');
          a.href = url;
          a.download = document.originalFileName || document.fileName || 'document';
          a.click();
          window.URL.revokeObjectURL(url);
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Document downloaded'
          });
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to download document'
          });
        }
      });
    }
  }

  confirmDelete(document: Document): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${document.originalFileName || document.fileName}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteDocument(document);
      }
    });
  }

  deleteDocument(document: Document): void {
    if (document.id) {
      this.documentService.deleteDocument(document.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Document deleted successfully'
          });
          this.loadDocuments();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete document'
          });
        }
      });
    }
  }

  resetUpload(): void {
    this.selectedFile = null;
    this.uploadTitle = '';
    this.uploadDescription = '';
    this.uploadCategory = null;
  }

  getRelatedInfo(document: Document): string {
    if (document.relatedModule && document.relatedId) {
      return `${document.relatedModule} (${document.relatedId.substring(0, 8)}...)`;
    }
    return '-';
  }
}


