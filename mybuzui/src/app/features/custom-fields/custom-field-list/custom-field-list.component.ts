import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CustomFieldService } from '../../../core/services/custom-field.service';
import { CustomField, FieldType } from '../../../core/models/custom-field.model';
import { MessageService } from 'primeng/api';
import { CardModule } from 'primeng/card';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { InputNumberModule } from 'primeng/inputnumber';
import { CheckboxModule } from 'primeng/checkbox';
import { ToastModule } from 'primeng/toast';
import { TooltipModule } from 'primeng/tooltip';

@Component({
  selector: 'app-custom-field-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CardModule,
    TableModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    InputNumberModule,
    CheckboxModule,
    ToastModule,
    TooltipModule
  ],
  providers: [MessageService],
  templateUrl: './custom-field-list.component.html',
  styleUrls: ['./custom-field-list.component.scss']
})
export class CustomFieldListComponent implements OnInit {
  fields: CustomField[] = [];
  loading = false;
  selectedEntityType: string = 'Account';
  entityTypes: string[] = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice', 'Campaign'];
  
  displayDialog = false;
  selectedField?: CustomField;
  fieldTypes = Object.values(FieldType);

  constructor(
    private customFieldService: CustomFieldService,
    private messageService: MessageService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadFields();
  }

  loadFields(): void {
    this.loading = true;
    this.customFieldService.getFieldsByEntityType(this.selectedEntityType).subscribe({
      next: (fields) => {
        this.fields = fields;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load custom fields'
        });
        this.loading = false;
      }
    });
  }

  onEntityTypeChange(): void {
    this.loadFields();
  }

  createField(): void {
    this.selectedField = {
      fieldName: '',
      fieldLabel: '',
      entityType: this.selectedEntityType,
      fieldType: FieldType.TEXT,
      isRequired: false,
      isUnique: false,
      displayOrder: 0,
      isActive: true,
      isSearchable: true,
      isAuditable: true
    };
    this.displayDialog = true;
  }

  editField(field: CustomField): void {
    this.selectedField = { ...field };
    this.displayDialog = true;
  }

  deleteField(field: CustomField): void {
    if (!field.id) return;
    
    if (confirm(`Are you sure you want to delete the field "${field.fieldLabel}"? This will also delete all values for this field.`)) {
      this.customFieldService.deleteField(field.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Custom field deleted successfully'
          });
          this.loadFields();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete custom field'
          });
        }
      });
    }
  }

  saveField(): void {
    if (!this.selectedField) return;

    const field = { ...this.selectedField };
    
    if (field.id) {
      this.customFieldService.updateField(field.id, field).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Custom field updated successfully'
          });
          this.displayDialog = false;
          this.loadFields();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to update custom field'
          });
        }
      });
    } else {
      this.customFieldService.createField(field).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Custom field created successfully'
          });
          this.displayDialog = false;
          this.loadFields();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to create custom field'
          });
        }
      });
    }
  }

  getFieldTypeLabel(type: FieldType): string {
    return type.replace(/_/g, ' ').toLowerCase()
      .replace(/\b\w/g, l => l.toUpperCase());
  }
}


