import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommissionService } from '../../../core/services/commission.service';
import { Commission, COMMISSION_STATUSES } from '../../../core/models/commission.model';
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
import { DatePickerModule } from 'primeng/datepicker';
import { InputNumberModule } from 'primeng/inputnumber';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-commission-list',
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
    DatePickerModule,
    InputNumberModule
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './commission-list.component.html',
  styleUrls: ['./commission-list.component.scss']
})
export class CommissionListComponent implements OnInit {
  commissions: Commission[] = [];
  loading = false;
  searchTerm = '';
  selectedStatus: string | null = null;
  selectedUserId: string = '';
  startDate: Date | null = null;
  endDate: Date | null = null;
  showPaymentDialog = false;
  selectedCommission: Commission | null = null;
  paymentDate: Date = new Date();
  paymentReference = '';

  statusOptions = COMMISSION_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private commissionService: CommissionService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadCommissions();
  }

  loadCommissions(): void {
    this.loading = true;
    const startDateStr = this.startDate ? this.startDate.toISOString().split('T')[0] : undefined;
    const endDateStr = this.endDate ? this.endDate.toISOString().split('T')[0] : undefined;

    this.commissionService.getAllCommissions(
      this.selectedUserId || undefined,
      undefined,
      undefined,
      this.selectedStatus || undefined,
      startDateStr,
      endDateStr
    ).subscribe({
      next: (commissions) => {
        this.commissions = commissions;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load commissions'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loadCommissions();
    }
  }

  onStatusFilter(): void {
    this.loadCommissions();
  }

  onDateFilter(): void {
    if (this.startDate && this.endDate) {
      this.loadCommissions();
    }
  }

  updateStatus(commission: Commission, status: string): void {
    if (commission.id) {
      this.commissionService.updateCommissionStatus(commission.id, status).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Commission status updated'
          });
          this.loadCommissions();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update status'
          });
        }
      });
    }
  }

  recordPayment(commission: Commission): void {
    this.selectedCommission = commission;
    this.paymentDate = new Date();
    this.paymentReference = '';
    this.showPaymentDialog = true;
  }

  savePayment(): void {
    if (this.selectedCommission?.id) {
      const paymentDateStr = this.paymentDate.toISOString().split('T')[0];
      this.commissionService.updateCommissionPayment(
        this.selectedCommission.id,
        paymentDateStr,
        this.paymentReference || undefined
      ).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Payment recorded successfully'
          });
          this.showPaymentDialog = false;
          this.loadCommissions();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to record payment'
          });
        }
      });
    }
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Paid') return 'success';
    if (status === 'Approved') return 'info';
    if (status === 'Cancelled') return 'danger';
    return 'warn';
  }
}


