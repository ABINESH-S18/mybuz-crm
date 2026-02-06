import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { RbacService } from '../../../core/services/rbac.service';
import { Role } from '../../../core/models/rbac.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { RoleFormComponent } from '../role-form/role-form.component';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { CheckboxModule } from 'primeng/checkbox';

@Component({
  selector: 'app-role-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    TableModule,
    CardModule,
    ButtonModule,
    InputTextModule,
    ToastModule,
    DialogModule,
    ConfirmDialogModule,
    RoleFormComponent,
    TagModule,
    TooltipModule,
    CheckboxModule
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './role-list.component.html',
  styleUrls: ['./role-list.component.scss']
})
export class RoleListComponent implements OnInit {
  roles: Role[] = [];
  loading = false;
  searchTerm = '';
  activeOnly = false;
  showCreateDialog = false;
  selectedRole: Role | null = null;

  constructor(
    private rbacService: RbacService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadRoles();
  }

  loadRoles(): void {
    this.loading = true;
    this.rbacService.getAllRoles().subscribe({
      next: (roles) => {
        this.roles = roles;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load roles'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.rbacService.getAllRoles(this.searchTerm).subscribe({
        next: (roles) => {
          this.roles = roles;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  toggleActiveOnly(): void {
    this.loading = true;
    this.rbacService.getAllRoles(undefined, this.activeOnly).subscribe({
      next: (roles) => {
        this.roles = roles;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  editRole(role: Role): void {
    this.selectedRole = role;
    this.showCreateDialog = true;
  }

  confirmDelete(role: Role): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${role.name}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteRole(role);
      }
    });
  }

  deleteRole(role: Role): void {
    if (role.id) {
      this.rbacService.deleteRole(role.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Role deleted successfully'
          });
          this.loadRoles();
        },
        error: (error) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: error.error?.message || 'Failed to delete role'
          });
        }
      });
    }
  }

  onRoleSaved(): void {
    this.showCreateDialog = false;
    this.loadRoles();
  }

  resetForm(): void {
    this.selectedRole = null;
  }
}
