import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { OrderService } from '../../../core/services/order.service';
import { Order, ORDER_STATUSES, PAYMENT_STATUSES } from '../../../core/models/order.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { SelectModule } from 'primeng/select';
import { InputTextModule } from 'primeng/inputtext';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-order-detail',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    CardModule,
    ButtonModule,
    TabsModule,
    TagModule,
    TableModule,
    DialogModule,
    SelectModule,
    InputTextModule,
    ToastModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './order-detail.component.html',
  styleUrls: ['./order-detail.component.scss']
})
export class OrderDetailComponent implements OnInit {
  order: Order | null = null;
  loading = false;
  showStatusDialog = false;
  showTrackingDialog = false;
  newStatus = '';
  newTrackingNumber = '';

  statusOptions = ORDER_STATUSES.map(s => ({ label: s, value: s }));

  constructor(
    private route: ActivatedRoute,
    private orderService: OrderService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadOrder(id);
    }
  }

  loadOrder(id: string): void {
    this.loading = true;
    this.orderService.getOrderById(id).subscribe({
      next: (order) => {
        this.order = order;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load order'
        });
      }
    });
  }

  updateStatus(): void {
    if (this.order?.id && this.newStatus) {
      this.orderService.updateOrderStatus(this.order.id, this.newStatus).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Order status updated'
          });
          this.showStatusDialog = false;
          this.loadOrder(this.order!.id!);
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

  updateTracking(): void {
    if (this.order?.id && this.newTrackingNumber) {
      this.orderService.updateTrackingNumber(this.order.id, this.newTrackingNumber).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Tracking number updated'
          });
          this.showTrackingDialog = false;
          this.loadOrder(this.order!.id!);
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update tracking number'
          });
        }
      });
    }
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Completed' || status === 'Delivered') return 'success';
    if (status === 'Shipped' || status === 'Processing') return 'info';
    if (status === 'Cancelled') return 'danger';
    if (status === 'Pending') return 'warn';
    return 'secondary';
  }

  getPaymentStatusSeverity(status?: string): TagSeverity {
    if (status === 'Paid') return 'success';
    if (status === 'Partial') return 'warn';
    if (status === 'Overdue') return 'danger';
    return 'secondary';
  }
}


