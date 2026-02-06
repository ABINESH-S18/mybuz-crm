import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { OrderService } from '../../../core/services/order.service';
import { Order, ORDER_STATUSES, PAYMENT_STATUSES } from '../../../core/models/order.model';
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
import { OrderFormComponent } from '../order-form/order-form.component';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-order-list',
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
    OrderFormComponent
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './order-list.component.html',
  styleUrls: ['./order-list.component.scss']
})
export class OrderListComponent implements OnInit {
  orders: Order[] = [];
  loading = false;
  searchTerm = '';
  selectedStatus: string | null = null;
  selectedPaymentStatus: string | null = null;
  showCreateDialog = false;
  selectedOrder: Order | null = null;

  statusOptions = ORDER_STATUSES.map(status => ({ label: status, value: status }));
  paymentStatusOptions = PAYMENT_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private orderService: OrderService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(): void {
    this.loading = true;
    this.orderService.getAllOrders(this.searchTerm || undefined, this.selectedStatus || undefined).subscribe({
      next: (orders) => {
        this.orders = orders;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load orders'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loadOrders();
    }
  }

  onStatusFilter(): void {
    this.loadOrders();
  }

  onPaymentStatusFilter(): void {
    // Filter locally for payment status
    this.loadOrders();
  }

  editOrder(order: Order): void {
    this.selectedOrder = order;
    this.showCreateDialog = true;
  }

  confirmDelete(order: Order): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete order "${order.orderNumber}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteOrder(order);
      }
    });
  }

  deleteOrder(order: Order): void {
    if (order.id) {
      this.orderService.deleteOrder(order.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Order deleted successfully'
          });
          this.loadOrders();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete order'
          });
        }
      });
    }
  }

  onOrderSaved(): void {
    this.showCreateDialog = false;
    this.loadOrders();
  }

  resetForm(): void {
    this.selectedOrder = null;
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


