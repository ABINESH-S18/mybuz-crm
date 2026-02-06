import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AccountService } from '../../../core/services/account.service';
import { Account } from '../../../core/models/account.model';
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
import { AccountFormComponent } from '../account-form/account-form.component';
import { TooltipModule } from 'primeng/tooltip';

@Component({
  selector: 'app-account-list',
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
    AccountFormComponent,
    TooltipModule
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './account-list.component.html',
  styleUrls: ['./account-list.component.scss']
})
export class AccountListComponent implements OnInit {
  accounts: Account[] = [];
  loading = false;
  searchTerm = '';
  showCreateDialog = false;
  selectedAccount: Account | null = null;

  constructor(
    private accountService: AccountService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadAccounts();
  }

  loadAccounts(): void {
    this.loading = true;
    this.accountService.getAllAccounts().subscribe({
      next: (accounts) => {
        this.accounts = accounts;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load accounts'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.accountService.getAllAccounts(this.searchTerm).subscribe({
        next: (accounts) => {
          this.accounts = accounts;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  editAccount(account: Account): void {
    this.selectedAccount = account;
    this.showCreateDialog = true;
  }

  confirmDelete(account: Account): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${account.name}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteAccount(account);
      }
    });
  }

  deleteAccount(account: Account): void {
    if (account.id) {
      this.accountService.deleteAccount(account.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Account deleted successfully'
          });
          this.loadAccounts();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete account'
          });
        }
      });
    }
  }

  onAccountSaved(): void {
    this.showCreateDialog = false;
    this.loadAccounts();
  }

  resetForm(): void {
    this.selectedAccount = null;
  }
}
