import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ContractService } from '../../../core/services/contract.service';
import { Contract, CONTRACT_STATUSES } from '../../../core/models/contract.model';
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
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { ContractFormComponent } from '../contract-form/contract-form.component';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-contract-list',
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
    ContractFormComponent,
    TagModule,
    TooltipModule
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './contract-list.component.html',
  styleUrls: ['./contract-list.component.scss']
})
export class ContractListComponent implements OnInit {
  contracts: Contract[] = [];
  loading = false;
  searchTerm = '';
  selectedStatus: string | null = null;
  showCreateDialog = false;
  isEditMode = false;
  selectedContract: Contract | null = null;

  statusOptions = CONTRACT_STATUSES.map(status => ({
    label: status,
    value: status
  }));

  constructor(
    private contractService: ContractService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadContracts();
  }

  loadContracts(): void {
    this.loading = true;
    this.contractService.getAllContracts(this.searchTerm || undefined, this.selectedStatus || undefined).subscribe({
      next: (contracts) => {
        this.contracts = contracts;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load contracts'
        });
      }
    });
  }

  loadExpiringContracts(): void {
    this.loading = true;
    this.contractService.getExpiringContracts(30).subscribe({
      next: (contracts) => {
        this.contracts = contracts;
        this.loading = false;
        this.messageService.add({
          severity: 'info',
          summary: 'Info',
          detail: `Found ${contracts.length} contracts expiring in next 30 days`
        });
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load expiring contracts'
        });
      }
    });
  }

  onSearch(): void {
    this.loadContracts();
  }

  onStatusFilter(): void {
    this.loadContracts();
  }

  editContract(contract: Contract): void {
    this.selectedContract = { ...contract };
    this.isEditMode = true;
    this.showCreateDialog = true;
  }

  showRenewDialog(contract: Contract): void {
    // TODO: Implement renew dialog
    this.messageService.add({
      severity: 'info',
      summary: 'Renew Contract',
      detail: 'Renewal functionality will be implemented'
    });
  }

  deleteContract(contract: Contract): void {
    if (!contract.id) return;

    this.confirmationService.confirm({
      message: `Are you sure you want to delete contract "${contract.contractNumber}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.contractService.deleteContract(contract.id!).subscribe({
          next: () => {
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Contract deleted successfully'
            });
            this.loadContracts();
          },
          error: () => {
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to delete contract'
            });
          }
        });
      }
    });
  }

  onContractSaved(): void {
    this.showCreateDialog = false;
    this.selectedContract = null;
    this.isEditMode = false;
    this.loadContracts();
  }

  getStatusSeverity(status?: string): TagSeverity {
    switch (status) {
      case 'Active':
        return 'success';
      case 'Expired':
        return 'danger';
      case 'Cancelled':
        return 'secondary';
      case 'Renewed':
        return 'info';
      default:
        return 'warn';
    }
  }
}
