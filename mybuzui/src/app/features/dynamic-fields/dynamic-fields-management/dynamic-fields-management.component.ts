import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { ToggleSwitchModule } from 'primeng/toggleswitch';
import { TooltipModule } from 'primeng/tooltip';
import { DynamicFieldService } from '../../../core/services/dynamic-field.service';
import { DynamicField, DynamicFieldType } from '../../../core/models/dynamic-field.model';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-dynamic-fields-management',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    TableModule,
    TagModule,
    ToggleSwitchModule,
    TooltipModule
  ],
  templateUrl: './dynamic-fields-management.component.html',
  styleUrls: ['./dynamic-fields-management.component.scss'],
  providers: [MessageService] 
})
export class DynamicFieldsManagementComponent implements OnInit {
  fields: DynamicField[] = [];
  loading = false;
  userId: string = '';
  
  selectedEntityType: string = '';
  entityTypes: string[] = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice', 'Campaign'];
  fieldTypes = Object.values(DynamicFieldType);
  
  displayFieldDialog = false;
  selectedField?: DynamicField;

  constructor(
    private dynamicFieldService: DynamicFieldService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
  }

  loadFields(): void {
    if (!this.selectedEntityType) return;
    
    this.loading = true;
    this.dynamicFieldService.getFieldsByEntity(this.selectedEntityType).subscribe({
      next: (fields) => {
        this.fields = fields;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load fields'
        });
        this.loading = false;
      }
    });
  }

  onEntityTypeChange(): void {
    this.loadFields();
  }

  createField(): void {
    if (!this.selectedEntityType) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please select an entity type first'
      });
      return;
    }
    
    this.selectedField = {
      entityType: this.selectedEntityType,
      fieldName: '',
      fieldLabel: '',
      fieldType: DynamicFieldType.TEXT,
      isRequired: false,
      displayOrder: this.fields.length
    };
    this.displayFieldDialog = true;
  }

  editField(field: DynamicField): void {
    this.selectedField = { ...field };
    this.displayFieldDialog = true;
  }

  deleteField(field: DynamicField): void {
    if (confirm(`Delete field "${field.fieldLabel}"? This will deactivate the field but preserve data.`)) {
      this.dynamicFieldService.deleteField(field.id!).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Field deactivated'
          });
          this.loadFields();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete field'
          });
        }
      });
    }
  }

  activateField(field: DynamicField): void {
    this.dynamicFieldService.activateField(field.id!).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Field activated'
        });
        this.loadFields();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to activate field'
        });
      }
    });
  }

  deactivateField(field: DynamicField): void {
    this.dynamicFieldService.deactivateField(field.id!).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Field deactivated'
        });
        this.loadFields();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to deactivate field'
        });
      }
    });
  }

  saveField(): void {
    if (!this.selectedField || !this.selectedField.fieldLabel || !this.selectedField.fieldName) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Field label and name are required'
      });
      return;
    }
    
    this.selectedField.createdBy = this.userId;
    
    const observable = this.selectedField.id
      ? this.dynamicFieldService.updateField(this.selectedField.id, this.selectedField)
      : this.dynamicFieldService.createField(this.selectedField);
    
    observable.subscribe({
      next: (saved) => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Field saved successfully'
        });
        this.displayFieldDialog = false;
        this.loadFields();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: err.error?.message || 'Failed to save field'
        });
      }
    });
  }

  onFieldLabelChange(): void {
    if (this.selectedField && this.selectedField.fieldLabel && !this.selectedField.id) {
      // Auto-generate field name from label
      this.selectedField.fieldName = this.selectedField.fieldLabel
        .toLowerCase()
        .replace(/[^a-z0-9]+/g, '_')
        .replace(/^_|_$/g, '');
    }
  }

  updateOptions(event: any): void {
    const raw = (event?.target?.value || '') as string;
    if (!this.selectedField) return;
    this.selectedField.options = raw
      .split('\n')
      .map(o => o.trim())
      .filter(o => o.length > 0);
  }
}


