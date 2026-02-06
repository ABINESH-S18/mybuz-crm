import { Component, OnInit, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ImportExportService } from '../../../core/services/import-export.service';
import { ImportPreview, FieldMapping } from '../../../core/models/import-export.model';
import { MessageService } from 'primeng/api';
import { Router } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { SelectModule } from 'primeng/select';
import { FileUploadModule } from 'primeng/fileupload';
import { TableModule } from 'primeng/table';
import { CheckboxModule } from 'primeng/checkbox';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-import-wizard',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    SelectModule,
    FileUploadModule,
    TableModule,
    CheckboxModule,
    ToastModule
  ],
  templateUrl: './import-wizard.component.html',
  styleUrls: ['./import-wizard.component.scss'],
  providers: [MessageService],
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class ImportWizardComponent implements OnInit {
  step: number = 1;
  entityType: string = 'Account';
  entityTypes: string[] = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice', 'Campaign'];
  
  selectedFile?: File;
  preview?: ImportPreview;
  loading = false;
  
  fieldMapping: FieldMapping = {
    entityType: '',
    mappings: {},
    defaultValues: {},
    skipHeaderRow: true,
    updateExisting: false
  };
  
  availableFields: { name: string; label: string }[] = [];
  csvHeaders: string[] = [];

  get mappedFieldCount(): number {
    return Object.values(this.fieldMapping.mappings || {}).filter(val => (val ?? '').toString().trim() !== '').length;
  }

  constructor(
    private importExportService: ImportExportService,
    private messageService: MessageService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadEntityFields();
  }

  loadEntityFields(): void {
    // TODO: Load fields from entity service or custom fields service
    // For now, using common fields
    this.availableFields = [
      { name: 'name', label: 'Name' },
      { name: 'email', label: 'Email' },
      { name: 'phone', label: 'Phone' },
      { name: 'status', label: 'Status' },
      { name: 'assignedTo', label: 'Assigned To' }
    ];
  }

  onFileSelect(event: any): void {
    const file = event.files[0];
    if (file) {
      this.selectedFile = file;
      this.previewFile();
    }
  }

  previewFile(): void {
    if (!this.selectedFile || !this.entityType) return;
    
    this.loading = true;
    this.importExportService.previewImportFile(this.selectedFile, this.entityType).subscribe({
      next: (preview) => {
        this.preview = preview;
        this.csvHeaders = preview.headers;
        
        // Initialize mappings with suggested mappings or empty
        this.fieldMapping.mappings = preview.suggestedMappings || {};
        this.fieldMapping.entityType = this.entityType;
        
        // Initialize all CSV headers
        this.csvHeaders.forEach(header => {
          if (!this.fieldMapping.mappings[header]) {
            this.fieldMapping.mappings[header] = '';
          }
        });
        
        this.step = 2;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to preview file. Please check the file format.'
        });
        this.loading = false;
      }
    });
  }

  onEntityTypeChange(): void {
    this.loadEntityFields();
    if (this.fieldMapping) {
      this.fieldMapping.entityType = this.entityType;
    }
  }

  startImport(): void {
    if (!this.selectedFile || !this.fieldMapping) return;
    
    // Validate that at least one field is mapped
    const mappedFields = Object.values(this.fieldMapping.mappings).filter(f => f && f.trim() !== '');
    if (mappedFields.length === 0) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation Error',
        detail: 'Please map at least one field before importing'
      });
      return;
    }
    
    this.loading = true;
    this.importExportService.createImportJobWithMapping(
      this.entityType,
      this.selectedFile,
      this.fieldMapping
    ).subscribe({
      next: (job) => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Import job created successfully. Processing will begin shortly.'
        });
        this.router.navigate(['/import-export']);
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: err.error?.message || 'Failed to create import job'
        });
        this.loading = false;
      }
    });
  }

  nextStep(): void {
    if (this.step === 1 && this.selectedFile) {
      this.previewFile();
    } else if (this.step === 2) {
      this.step = 3;
    }
  }

  previousStep(): void {
    if (this.step > 1) {
      this.step--;
    }
  }

  autoMapFields(): void {
    if (!this.preview?.suggestedMappings) return;
    
    this.csvHeaders.forEach(header => {
      if (this.preview?.suggestedMappings && this.preview.suggestedMappings[header]) {
        this.fieldMapping.mappings[header] = this.preview.suggestedMappings[header];
      }
    });
  }

  getMappedLabel(header: string): string {
    const mapping = this.fieldMapping.mappings[header];
    const match = this.availableFields.find(f => f.name === mapping);
    return match?.label || mapping || '(Not mapped)';
  }
}


