import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TerritoryService } from '../../../core/services/territory.service';
import { Territory, TERRITORY_TYPES, TERRITORY_STATUSES } from '../../../core/models/territory.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { TerritoryFormComponent } from '../territory-form/territory-form.component';

@Component({
  selector: 'app-territory-list',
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
    TagModule,
    TooltipModule,
    TerritoryFormComponent
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './territory-list.component.html',
  styleUrls: ['./territory-list.component.scss']
})
export class TerritoryListComponent implements OnInit {
  territories: Territory[] = [];
  loading = false;
  searchTerm = '';
  selectedType: string | null = null;
  selectedStatus: string | null = null;
  showCreateDialog = false;
  selectedTerritory: Territory | null = null;

  typeOptions = TERRITORY_TYPES.map(t => ({ label: t, value: t }));
  statusOptions = TERRITORY_STATUSES.map(s => ({ label: s, value: s }));

  constructor(
    private territoryService: TerritoryService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadTerritories();
  }

  loadTerritories(): void {
    this.loading = true;
    this.territoryService.getAllTerritories(
      this.selectedType || undefined,
      undefined,
      undefined,
      undefined,
      undefined,
      undefined
    ).subscribe({
      next: (territories) => {
        this.territories = territories;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load territories'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loadTerritories();
    }
  }

  onTypeFilter(): void {
    this.loadTerritories();
  }

  onStatusFilter(): void {
    this.loadTerritories();
  }

  editTerritory(territory: Territory): void {
    this.selectedTerritory = territory;
    this.showCreateDialog = true;
  }

  confirmDelete(territory: Territory): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete territory "${territory.name}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteTerritory(territory);
      }
    });
  }

  deleteTerritory(territory: Territory): void {
    if (territory.id) {
      this.territoryService.deleteTerritory(territory.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Territory deleted successfully'
          });
          this.loadTerritories();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete territory'
          });
        }
      });
    }
  }

  onTerritorySaved(): void {
    this.showCreateDialog = false;
    this.loadTerritories();
  }

  resetForm(): void {
    this.selectedTerritory = null;
  }

  getTypeSeverity(type?: string): 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast' | null | undefined {
    if (type === 'Geographic') return 'info';
    if (type === 'Account-Based') return 'success';
    if (type === 'Industry-Based') return 'warn';
    return 'secondary';
  }

  getStatusSeverity(status?: string): 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast' | null | undefined {
    if (status === 'Active') return 'success';
    if (status === 'Inactive') return 'secondary';
    if (status === 'Archived') return 'danger';
    return 'warn';
  }
}


