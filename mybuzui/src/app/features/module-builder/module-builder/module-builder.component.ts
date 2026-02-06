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
import { ModuleBuilderService } from '../../../core/services/module-builder.service';
import { CustomModule, CustomField, FieldType } from '../../../core/models/module-builder.model';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-module-builder',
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
  templateUrl: './module-builder.component.html',
  styleUrls: ['./module-builder.component.scss'],
  providers: [MessageService] 
})
export class ModuleBuilderComponent implements OnInit {
  modules: CustomModule[] = [];
  loading = false;
  userId: string = '';
  
  displayModuleDialog = false;
  displayFieldDialog = false;
  selectedModule?: CustomModule;
  selectedField?: CustomField;
  fieldIndex = -1;
  
  fieldTypes = Object.values(FieldType);

  onOptionsInput(event: Event): void {
    if (!this.selectedField) return;
    const value = (event.target as HTMLTextAreaElement)?.value || '';
    this.selectedField.options = value.split('\n').filter(o => o.trim());
  }

  constructor(
    private moduleBuilderService: ModuleBuilderService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    this.loadModules();
  }

  loadModules(): void {
    this.loading = true;
    this.moduleBuilderService.getAllModules().subscribe({
      next: (modules) => {
        this.modules = modules;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load modules'
        });
        this.loading = false;
      }
    });
  }

  createModule(): void {
    this.selectedModule = {
      moduleName: '',
      displayName: '',
      hasActivities: true,
      hasNotes: true,
      hasAttachments: true,
      hasAudit: true,
      fields: []
    };
    this.displayModuleDialog = true;
  }

  editModule(module: CustomModule): void {
    this.moduleBuilderService.getModuleById(module.id!).subscribe({
      next: (fullModule) => {
        this.selectedModule = fullModule;
        this.displayModuleDialog = true;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load module details'
        });
      }
    });
  }

  deleteModule(module: CustomModule): void {
    if (module.isActive) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'Cannot delete active module. Deactivate it first.'
      });
      return;
    }
    
    if (confirm(`Delete module "${module.displayName}"?`)) {
      this.moduleBuilderService.deleteModule(module.id!).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Module deleted'
          });
          this.loadModules();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete module'
          });
        }
      });
    }
  }

  activateModule(module: CustomModule): void {
    this.moduleBuilderService.activateModule(module.id!).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Module activated'
        });
        this.loadModules();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to activate module'
        });
      }
    });
  }

  deactivateModule(module: CustomModule): void {
    this.moduleBuilderService.deactivateModule(module.id!).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Module deactivated'
        });
        this.loadModules();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to deactivate module'
        });
      }
    });
  }

  saveModule(): void {
    if (!this.selectedModule || !this.selectedModule.moduleName || !this.selectedModule.displayName) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Module name and display name are required'
      });
      return;
    }
    
    this.selectedModule.createdBy = this.userId;
    
    const observable = this.selectedModule.id
      ? this.moduleBuilderService.updateModule(this.selectedModule.id, this.selectedModule)
      : this.moduleBuilderService.createModule(this.selectedModule);
    
    observable.subscribe({
      next: (saved) => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Module saved successfully'
        });
        this.displayModuleDialog = false;
        this.loadModules();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to save module'
        });
      }
    });
  }

  addField(): void {
    if (!this.selectedModule || !this.selectedModule.id) return;
    
    this.selectedField = {
      moduleId: this.selectedModule.id,
      fieldName: '',
      fieldLabel: '',
      fieldType: FieldType.TEXT,
      isRequired: false,
      displayOrder: this.selectedModule.fields?.length || 0
    };
    this.fieldIndex = -1;
    this.displayFieldDialog = true;
  }

  editField(field: CustomField, index: number): void {
    this.selectedField = { ...field };
    this.fieldIndex = index;
    this.displayFieldDialog = true;
  }

  deleteField(field: CustomField, index: number): void {
    if (!this.selectedModule || !this.selectedModule.id) return;
    
    if (confirm(`Delete field "${field.fieldLabel}"?`)) {
      if (field.id) {
        this.moduleBuilderService.deleteField(this.selectedModule.id, field.id).subscribe({
          next: () => {
            this.selectedModule!.fields!.splice(index, 1);
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Field deleted'
            });
          },
          error: (err) => {
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to delete field'
            });
          }
        });
      } else {
        this.selectedModule!.fields!.splice(index, 1);
      }
    }
  }

  saveField(): void {
    if (!this.selectedField || !this.selectedModule || !this.selectedModule.id) return;
    
    if (!this.selectedField.fieldLabel || !this.selectedField.fieldName) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Field label and name are required'
      });
      return;
    }
    
    if (!this.selectedModule.fields) {
      this.selectedModule.fields = [];
    }
    
    if (this.fieldIndex >= 0) {
      this.selectedModule.fields[this.fieldIndex] = { ...this.selectedField };
    } else {
      this.selectedField.displayOrder = this.selectedModule.fields.length;
      this.selectedModule.fields.push({ ...this.selectedField });
    }
    
    this.displayFieldDialog = false;
    this.selectedField = undefined;
  }
}


