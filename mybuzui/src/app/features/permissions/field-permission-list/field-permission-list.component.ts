import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FieldPermissionService } from '../../../core/services/field-permission.service';
import { FieldPermission, PermissionType } from '../../../core/models/field-permission.model';
import { MessageService } from 'primeng/api';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { ToastModule } from 'primeng/toast';
import { CardModule } from 'primeng/card';
import { TagModule } from 'primeng/tag';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { TooltipModule } from 'primeng/tooltip';
import { SkeletonModule } from 'primeng/skeleton';
import { forkJoin, of } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';

interface PermissionSummary {
  entityType: string;
  roleId: string;
  roleName: string;
  fieldCount: number;
  permissions: { [fieldName: string]: PermissionType };
  lastUpdated?: string;
}

@Component({
  selector: 'app-field-permission-list',
  standalone: true,
  imports: [
    CommonModule,
    TableModule,
    ButtonModule,
    ToastModule,
    CardModule,
    TagModule,
    ConfirmDialogModule,
    TooltipModule,
    SkeletonModule
  ],
  templateUrl: './field-permission-list.component.html',
  styleUrls: ['./field-permission-list.component.scss'],
  providers: [MessageService, ConfirmationService]
})
export class FieldPermissionListComponent implements OnInit {
  permissionSummaries: PermissionSummary[] = [];
  loading = false;
  
  entityTypes = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice', 'Campaign'];
  roles = [
    { id: 'admin', name: 'Administrator' },
    { id: 'manager', name: 'Manager' },
    { id: 'user', name: 'User' }
  ];

  constructor(
    private permissionService: FieldPermissionService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadPermissionSummaries();
  }

  loadPermissionSummaries(): void {
    this.loading = true;
    this.permissionSummaries = [];

    // Create observables for each entity type
    const permissionObservables = this.entityTypes.map(entityType => 
      this.permissionService.getPermissionsByEntityType(entityType).pipe(
        catchError(() => of([])) // Return empty array on error
      )
    );

    // Use forkJoin to load all permissions concurrently
    forkJoin(permissionObservables).pipe(
      finalize(() => this.loading = false)
    ).subscribe({
      next: (results) => {
        results.forEach((permissions, index) => {
          const entityType = this.entityTypes[index];
          
          if (permissions && permissions.length > 0) {
            // Group permissions by role
            const roleGroups: { [roleId: string]: FieldPermission[] } = {};
            
            permissions.forEach(permission => {
              if (!roleGroups[permission.roleId]) {
                roleGroups[permission.roleId] = [];
              }
              roleGroups[permission.roleId].push(permission);
            });

            // Create summaries for each role that has permissions
            Object.keys(roleGroups).forEach(roleId => {
              const role = this.roles.find(r => r.id === roleId);
              const rolePermissions = roleGroups[roleId];
              
              if (role && rolePermissions.length > 0) {
                const permissionsMap: { [fieldName: string]: PermissionType } = {};
                rolePermissions.forEach(perm => {
                  permissionsMap[perm.fieldName] = perm.permissionType;
                });

                this.permissionSummaries.push({
                  entityType,
                  roleId: role.id,
                  roleName: role.name,
                  fieldCount: rolePermissions.length,
                  permissions: permissionsMap,
                  lastUpdated: rolePermissions[0].updatedAt ? 
                    new Date(rolePermissions[0].updatedAt).toLocaleDateString() : 
                    new Date().toLocaleDateString()
                });
              }
            });
          }
        });
      },
      error: (error) => {
        console.error('Error loading permission summaries:', error);
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load field permissions'
        });
      }
    });
  }

  createNewPermission(): void {
    this.router.navigate(['/field-permissions/matrix']);
  }

  editPermission(summary: PermissionSummary): void {
    // Navigate to the field permission matrix with pre-selected entity and role
    this.router.navigate(['/field-permissions/matrix'], {
      queryParams: {
        entityType: summary.entityType,
        roleId: summary.roleId
      }
    });
  }

  deletePermission(summary: PermissionSummary): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete all field permissions for ${summary.entityType} - ${summary.roleName}?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.loading = true;
        this.permissionService.deletePermissionsByRole(summary.entityType, summary.roleId).subscribe({
          next: () => {
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Field permissions deleted successfully'
            });
            this.loadPermissionSummaries();
          },
          error: (err) => {
            console.error('Error deleting permissions:', err);
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to delete permissions'
            });
            this.loading = false;
          }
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

  getPermissionTypeSeverity(type: PermissionType): string {
    const severities: { [key: string]: string } = {
      'READ_ONLY': 'info',
      'READ_WRITE': 'success',
      'HIDDEN': 'secondary',
      'REQUIRED': 'warning'
    };
    return severities[type] || 'info';
  }

  getPermissionSummaryText(permissions: { [fieldName: string]: PermissionType }): string {
    const counts: { [key: string]: number } = {};
    Object.values(permissions).forEach(type => {
      counts[type] = (counts[type] || 0) + 1;
    });

    const parts: string[] = [];
    if (counts['READ_WRITE']) parts.push(`${counts['READ_WRITE']} R/W`);
    if (counts['READ_ONLY']) parts.push(`${counts['READ_ONLY']} RO`);
    if (counts['REQUIRED']) parts.push(`${counts['REQUIRED']} Req`);
    if (counts['HIDDEN']) parts.push(`${counts['HIDDEN']} Hidden`);

    return parts.join(', ');
  }
}