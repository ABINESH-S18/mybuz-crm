import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { PaymentService } from '../../../core/services/payment.service';
import { Payment, PAYMENT_STATUSES, PAYMENT_METHODS } from '../../../core/models/payment.model';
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
import { PaymentFormComponent } from '../payment-form/payment-form.component';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-payment-list',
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
    PaymentFormComponent
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './payment-list.component.html',
  styleUrls: ['./payment-list.component.scss']
})
export class PaymentListComponent implements OnInit {
  payments: Payment[] = [];
  loading = false;
  searchTerm = '';
  selectedStatus: string | null = null;
  selectedMethod: string | null = null;
  startDate: Date | null = null;
  endDate: Date | null = null;
  showCreateDialog = false;
  selectedPayment: Payment | null = null;

  statusOptions = PAYMENT_STATUSES.map(status => ({ label: status, value: status }));
  methodOptions = PAYMENT_METHODS.map(method => ({ label: method, value: method }));

  constructor(
    private paymentService: PaymentService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadPayments();
  }

  loadPayments(): void {
    this.loading = true;
    const startDateStr = this.startDate ? this.startDate.toISOString().split('T')[0] : undefined;
    const endDateStr = this.endDate ? this.endDate.toISOString().split('T')[0] : undefined;

    this.paymentService.getAllPayments(
      undefined,
      undefined,
      undefined,
      this.selectedStatus || undefined,
      startDateStr,
      endDateStr
    ).subscribe({
      next: (payments) => {
        // Filter by method if selected
        if (this.selectedMethod) {
          this.payments = payments.filter(p => p.paymentMethod === this.selectedMethod);
        } else {
          this.payments = payments;
        }
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load payments'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loadPayments();
    }
  }

  onStatusFilter(): void {
    this.loadPayments();
  }

  onMethodFilter(): void {
    this.loadPayments();
  }

  onDateFilter(): void {
    if (this.startDate && this.endDate) {
      this.loadPayments();
    }
  }

  editPayment(payment: Payment): void {
    this.selectedPayment = payment;
    this.showCreateDialog = true;
  }

  confirmDelete(payment: Payment): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete payment "${payment.paymentNumber}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deletePayment(payment);
      }
    });
  }

  deletePayment(payment: Payment): void {
    if (payment.id) {
      this.paymentService.deletePayment(payment.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Payment deleted successfully'
          });
          this.loadPayments();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete payment'
          });
        }
      });
    }
  }

  onPaymentSaved(): void {
    this.showCreateDialog = false;
    this.loadPayments();
  }

  resetForm(): void {
    this.selectedPayment = null;
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Completed') return 'success';
    if (status === 'Processing') return 'info';
    if (status === 'Failed' || status === 'Cancelled') return 'danger';
    if (status === 'Refunded') return 'warn';
    return 'secondary';
  }

  getMethodIcon(method?: string): string {
    switch (method) {
      case 'Credit Card': return 'pi pi-credit-card';
      case 'Bank Transfer': return 'pi pi-building';
      case 'PayPal': return 'pi pi-paypal';
      case 'Check': return 'pi pi-file';
      case 'Cash': return 'pi pi-money-bill';
      default: return 'pi pi-wallet';
    }
  }
}


