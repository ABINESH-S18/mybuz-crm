import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Order, OrderCreateRequest, OrderLineItem, ORDER_STATUSES, PAYMENT_STATUSES } from '../../../core/models/order.model';
import { OrderService } from '../../../core/services/order.service';
import { ProductService } from '../../../core/services/product.service';
import { Product } from '../../../core/models/product.model';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { InputNumberModule } from 'primeng/inputnumber';
import { DatePickerModule } from 'primeng/datepicker';

@Component({
  selector: 'app-order-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    TableModule,
    DialogModule,
    ToastModule,
    InputNumberModule,
    DatePickerModule
  ],
  providers: [MessageService],
  templateUrl: './order-form.component.html',
  styleUrls: ['./order-form.component.scss']
})
export class OrderFormComponent implements OnInit {
  @Input() order: Order | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  orderForm: Partial<Order> = {};
  lineItems: OrderLineItem[] = [];
  products: Product[] = [];
  showProductDialog = false;
  selectedProduct: Product | null = null;
  quantity = 1;
  unitPrice = 0;
  discount = 0;

  statusOptions = ORDER_STATUSES.map(s => ({ label: s, value: s }));
  paymentStatusOptions = PAYMENT_STATUSES.map(s => ({ label: s, value: s }));

  constructor(
    private orderService: OrderService,
    private productService: ProductService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadProducts();
    if (this.order) {
      this.orderForm = { ...this.order };
      this.lineItems = this.order.lineItems || [];
    } else {
      this.orderForm = {
        status: 'Draft',
        paymentStatus: 'Pending'
      };
    }
  }

  loadProducts(): void {
    this.productService.getAllProducts().subscribe({
      next: (products) => {
        this.products = products;
      }
    });
  }

  addLineItem(): void {
    if (this.selectedProduct && this.quantity > 0) {
      const lineItem: OrderLineItem = {
        productId: this.selectedProduct.id,
        productName: this.selectedProduct.name,
        quantity: this.quantity,
        unitPrice: this.unitPrice || this.selectedProduct.unitPrice,
        discount: this.discount || 0,
        lineTotal: (this.unitPrice || this.selectedProduct.unitPrice) * this.quantity * (1 - (this.discount || 0) / 100)
      };
      this.lineItems.push(lineItem);
      this.calculateTotals();
      this.resetLineItemForm();
      this.showProductDialog = false;
    }
  }

  removeLineItem(index: number): void {
    this.lineItems.splice(index, 1);
    this.calculateTotals();
  }

  calculateTotals(): void {
    const subtotal = this.lineItems.reduce((sum, item) => {
      const itemTotal = (item.unitPrice * item.quantity) * (1 - (item.discount || 0) / 100);
      return sum + itemTotal;
    }, 0);

    this.orderForm.subtotal = subtotal;
    this.orderForm.taxAmount = (subtotal * 0.1); // 10% tax example
    this.orderForm.totalAmount = subtotal + (this.orderForm.taxAmount || 0) + (this.orderForm.shippingAmount || 0) - (this.orderForm.discountAmount || 0);
  }

  resetLineItemForm(): void {
    this.selectedProduct = null;
    this.quantity = 1;
    this.unitPrice = 0;
    this.discount = 0;
  }

  onProductSelect(product: Product): void {
    this.selectedProduct = product;
    this.unitPrice = product.unitPrice;
    this.showProductDialog = true;
  }

  save(): void {
    if (!this.orderForm.accountId || this.lineItems.length === 0) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields and add at least one line item'
      });
      return;
    }

    const orderRequest: OrderCreateRequest = {
      accountId: this.orderForm.accountId,
      contactId: this.orderForm.contactId,
      quoteId: this.orderForm.quoteId,
      shippingAddress: this.orderForm.shippingAddress,
      billingAddress: this.orderForm.billingAddress,
      notes: this.orderForm.notes,
      assignedUserId: this.orderForm.assignedUserId,
      lineItems: this.lineItems.map(item => ({
        productId: item.productId!,
        quantity: item.quantity,
        unitPrice: item.unitPrice,
        discount: item.discount
      }))
    };

    if (this.order?.id) {
      this.orderService.updateOrder(this.order.id, this.orderForm).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Order updated successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update order'
          });
        }
      });
    } else {
      this.orderService.createOrder(orderRequest).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Order created successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create order'
          });
        }
      });
    }
  }

  cancel(): void {
    this.cancelled.emit();
  }
}


