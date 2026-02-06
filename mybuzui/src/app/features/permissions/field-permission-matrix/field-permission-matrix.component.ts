import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { FieldPermissionService } from '../../../core/services/field-permission.service';
import { FieldPermission, PermissionType } from '../../../core/models/field-permission.model';
import { MessageService } from 'primeng/api';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-field-permission-matrix',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    SelectModule,
    TableModule,
    ButtonModule,
    ToastModule
  ],
  templateUrl: './field-permission-matrix.component.html',
  styleUrls: ['./field-permission-matrix.component.scss'],
  providers: [MessageService]
})
export class FieldPermissionMatrixComponent implements OnInit {
  selectedEntityType: string = 'Account';
  selectedRoleId: string = '';
  entityTypes: string[] = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice', 'Campaign'];
  entityTypeOptions = this.entityTypes.map(value => ({ label: value, value }));
  roles: { id: string; name: string }[] = []; // TODO: Load from RBAC service
  availableFields: { name: string; label: string }[] = [];

  permissions: { [fieldName: string]: PermissionType } = {};
  loading = false;
  displayDialog = false;
  selectedField?: string;

  permissionTypes = Object.values(PermissionType);
  permissionTypeOptions = this.permissionTypes.map(value => ({ label: this.getPermissionTypeLabel(value), value }));

  constructor(
    private permissionService: FieldPermissionService,
    private messageService: MessageService,
    private router: Router,
    private route: ActivatedRoute
  ) { }

  ngOnInit(): void {
    this.loadRoles();
    this.loadFields();
    
    // Check for query parameters to pre-select entity type and role
    this.route.queryParams.subscribe(params => {
      if (params['entityType']) {
        this.selectedEntityType = params['entityType'];
        // Don't call onEntityTypeChange as it resets permissions
        this.loadFields();
      }
      if (params['roleId']) {
        this.selectedRoleId = params['roleId'];
      }
      
      // Load permissions if both are selected
      if (this.selectedEntityType && this.selectedRoleId) {
        // Use setTimeout to ensure the UI is updated before loading permissions
        setTimeout(() => {
          this.loadPermissions();
        }, 100);
      }
    });
  }

  loadRoles(): void {
    // TODO: Load from RBAC service
    this.roles = [
      { id: 'admin', name: 'Administrator' },
      { id: 'manager', name: 'Manager' },
      { id: 'user', name: 'User' }
    ];
  }

  loadFields(): void {
    // TODO: Load from entity service or custom fields service
    // For now, using common fields
    this.availableFields = [
      { name: 'name', label: 'Name' },
      { name: 'email', label: 'Email' },
      { name: 'phone', label: 'Phone' },
      { name: 'status', label: 'Status' },
      { name: 'assignedTo', label: 'Assigned To' }
    ];
  }

  onEntityTypeChange(): void {
    this.loadFields();
    this.permissions = {};
    if (this.selectedRoleId) {
      this.loadPermissions();
    }
  }

  onRoleChange(): void {
    if (this.selectedRoleId) {
      this.loadPermissions();
    } else {
      this.permissions = {};
    }
  }

  loadPermissions(): void {
    if (!this.selectedEntityType || !this.selectedRoleId) return;

    // Use setTimeout to avoid ExpressionChangedAfterItHasBeenCheckedError
    setTimeout(() => {
      this.loading = true;
    });
    
    this.permissionService.getFieldPermissionsForRole(this.selectedEntityType, this.selectedRoleId).subscribe({
      next: (perms) => {
        this.permissions = perms;
        // Initialize missing fields with default (READ_WRITE)
        this.availableFields.forEach(field => {
          if (!this.permissions[field.name]) {
            this.permissions[field.name] = PermissionType.READ_WRITE;
          }
        });
        setTimeout(() => {
          this.loading = false;
        });
      },
      error: (err) => {
        console.error('Error loading permissions:', err);
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load permissions'
        });
        setTimeout(() => {
          this.loading = false;
        });
      }
    });
  }

  savePermissions(): void {
    if (!this.selectedEntityType || !this.selectedRoleId) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'Please select both entity type and role before saving permissions'
      });
      return;
    }

    // Check if there are any permissions to save
    const hasPermissions = Object.keys(this.permissions).length > 0;
    if (!hasPermissions) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'No permissions to save. Please configure field permissions first.'
      });
      return;
    }

    // Use setTimeout to avoid ExpressionChangedAfterItHasBeenCheckedError
    setTimeout(() => {
      this.loading = true;
    });
    
    this.permissionService.bulkUpdatePermissions({
      entityType: this.selectedEntityType,
      roleId: this.selectedRoleId,
      permissions: this.permissions
    }).subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Field permissions updated successfully'
        });
        setTimeout(() => {
          this.loading = false;
          // Navigate back to field permissions list after successful save
          setTimeout(() => {
            this.router.navigate(['/field-permissions']);
          }, 2000); // Wait 2 seconds to show the success message
        });
      },
      error: (err) => {
        console.error('Error saving permissions:', err);
        let errorMessage = 'Failed to update permissions';
        
        // Extract error message from response
        if (err.error && err.error.message) {
          errorMessage = err.error.message;
        } else if (err.message) {
          errorMessage = err.message;
        }
        
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: errorMessage
        });
        setTimeout(() => {
          this.loading = false;
        });
      }
    });
  }

  getPermissionTypeLabel(type: PermissionType): string {
    const labels: { [key: string]: string } = {
      'READ_ONLY': 'Read Only',
      'READ_WRITE': 'Read/Write',
      'HIDDEN': 'Hidden',
      'REQUIRED': 'Required'
    };
    return labels[type] || type;
  }

  getPermissionTypeColor(type: PermissionType): string {
    const colors: { [key: string]: string } = {
      'READ_ONLY': '#3498db',
      'READ_WRITE': '#2ecc71',
      'HIDDEN': '#95a5a6',
      'REQUIRED': '#f39c12'
    };
    return colors[type] || '#7f8c8d';
  }

  hasPermissions(): boolean {
    return Object.keys(this.permissions).length > 0;
  }

  goBack(): void {
    // Check if there are unsaved changes
    if (this.hasPermissions() && this.selectedRoleId && this.selectedEntityType) {
      // Show confirmation dialog
      if (confirm('You have unsaved changes. Are you sure you want to leave?')) {
        this.router.navigate(['/field-permissions']);
      }
    } else {
      this.router.navigate(['/field-permissions']);
    }
  }
}


