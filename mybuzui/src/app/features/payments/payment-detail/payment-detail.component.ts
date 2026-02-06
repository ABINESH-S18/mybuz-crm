import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { PaymentService } from '../../../core/services/payment.service';
import { Payment, PAYMENT_STATUSES } from '../../../core/models/payment.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { DialogModule } from 'primeng/dialog';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-payment-detail',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    CardModule,
    ButtonModule,
    TabsModule,
    TagModule,
    DialogModule,
    SelectModule,
    ToastModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './payment-detail.component.html',
  styleUrls: ['./payment-detail.component.scss']
})
export class PaymentDetailComponent implements OnInit {
  payment: Payment | null = null;
  loading = false;
  showStatusDialog = false;
  newStatus = '';

  statusOptions = PAYMENT_STATUSES.map(s => ({ label: s, value: s }));

  constructor(
    private route: ActivatedRoute,
    private paymentService: PaymentService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadPayment(id);
    }
  }

  loadPayment(id: string): void {
    this.loading = true;
    this.paymentService.getPaymentById(id).subscribe({
      next: (payment) => {
        this.payment = payment;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load payment'
        });
      }
    });
  }

  updateStatus(): void {
    if (this.payment?.id && this.newStatus) {
      this.paymentService.updatePaymentStatus(this.payment.id, this.newStatus).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Payment status updated'
          });
          this.showStatusDialog = false;
          this.loadPayment(this.payment!.id!);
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


