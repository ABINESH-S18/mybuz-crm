import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Role, Permission, RoleCreateRequest } from '../../../core/models/rbac.model';
import { RbacService } from '../../../core/services/rbac.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { ButtonModule } from 'primeng/button';
import { CheckboxModule } from 'primeng/checkbox';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import { MultiSelectModule } from 'primeng/multiselect';

@Component({
  selector: 'app-role-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    InputTextModule,
    TextareaModule,
    ButtonModule,
    CheckboxModule,
    ToastModule,
    TableModule,
    MultiSelectModule
  ],
  providers: [MessageService],
  templateUrl: './role-form.component.html',
  styleUrls: ['./role-form.component.scss']
})
export class RoleFormComponent implements OnInit {
  @Input() role: Role | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  roleForm: FormGroup;
  loading = false;
  allPermissions: Permission[] = [];
  permissionOptions: any[] = [];

  constructor(
    private fb: FormBuilder,
    private rbacService: RbacService,
    private messageService: MessageService
  ) {
    this.roleForm = this.fb.group({
      name: ['', [Validators.required]],
      description: [''],
      isActive: [true],
      permissions: [[]]
    });
  }

  ngOnInit(): void {
    this.loadPermissions();
    
    if (this.role) {
      this.roleForm.patchValue({
        name: this.role.name,
        description: this.role.description,
        isActive: this.role.isActive !== false
      });
      
      if (this.role.permissions && this.role.permissions.length > 0) {
        const permissionIds = this.role.permissions.map(p => p.id).filter(id => id !== undefined) as string[];
        this.roleForm.patchValue({
          permissions: permissionIds
        });
      }
    }
  }

  loadPermissions(): void {
    this.rbacService.getAllPermissions().subscribe({
      next: (permissions) => {
        this.allPermissions = permissions;
        this.permissionOptions = permissions.map(p => ({
          label: `${p.resource}.${p.action} - ${p.description || ''}`,
          value: p.id
        }));
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load permissions'
        });
      }
    });
  }

  onSubmit(): void {
    if (this.roleForm.valid) {
      this.loading = true;
      const formValue = this.roleForm.value;
      
      const permissions = formValue.permissions
        .map((id: string) => this.allPermissions.find(p => p.id === id))
        .filter((p: Permission | undefined) => p !== undefined) as Permission[];
      
      const roleData: RoleCreateRequest = {
        name: formValue.name,
        description: formValue.description,
        isActive: formValue.isActive,
        permissions: permissions
      };

      if (this.role?.id) {
        this.rbacService.updateRole(this.role.id, roleData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Role updated successfully'
            });
            this.saved.emit();
          },
          error: (error) => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: error.error?.message || 'Failed to update role'
            });
          }
        });
      } else {
        this.rbacService.createRole(roleData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Role created successfully'
            });
            this.saved.emit();
          },
          error: (error) => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: error.error?.message || 'Failed to create role'
            });
          }
        });
      }
    }
  }

  onCancel(): void {
    this.cancelled.emit();
  }
}
