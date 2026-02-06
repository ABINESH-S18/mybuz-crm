import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormArray } from '@angular/forms';
import { Invoice, InvoiceCreateRequest, InvoiceLineItem, INVOICE_STATUSES } from '../../../core/models/invoice.model';
import { InvoiceService } from '../../../core/services/invoice.service';
import { ProductService } from '../../../core/services/product.service';
import { Product } from '../../../core/models/product.model';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { InputNumberModule } from 'primeng/inputnumber';
import { DatePickerModule } from 'primeng/datepicker';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import { AutoCompleteModule } from 'primeng/autocomplete';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-invoice-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    InputNumberModule,
    DatePickerModule,
    ToastModule,
    TableModule,
    AutoCompleteModule
  ],
  providers: [MessageService],
  templateUrl: './invoice-form.component.html',
  styleUrls: ['./invoice-form.component.scss']
})
export class InvoiceFormComponent implements OnInit {
  @Input() invoice: Invoice | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  invoiceForm: FormGroup;
  loading = false;
  productSuggestions: Product[] = [];
  allProducts: Product[] = [];

  statusOptions = INVOICE_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private fb: FormBuilder,
    private invoiceService: InvoiceService,
    private productService: ProductService,
    private messageService: MessageService
  ) {
    this.invoiceForm = this.fb.group({
      subject: [''],
      description: [''],
      status: ['Draft'],
      invoiceDate: [new Date(), [Validators.required]],
      dueDate: [null],
      discountPercent: [null],
      lineItems: this.fb.array([])
    });
  }

  get lineItemsArray(): FormArray {
    return this.invoiceForm.get('lineItems') as FormArray;
  }

  ngOnInit(): void {
    this.loadProducts();
    if (this.invoice) {
      this.invoiceForm.patchValue({
        subject: this.invoice.subject,
        description: this.invoice.description,
        status: this.invoice.status || 'Draft',
        invoiceDate: this.invoice.invoiceDate ? new Date(this.invoice.invoiceDate) : new Date(),
        dueDate: this.invoice.dueDate ? new Date(this.invoice.dueDate) : null,
        discountPercent: this.invoice.discountPercent
      });

      if (this.invoice.lineItems && this.invoice.lineItems.length > 0) {
        this.invoice.lineItems.forEach(item => {
          this.addLineItem(item);
        });
      }
    } else {
      this.addLineItem();
    }
  }

  loadProducts(): void {
    this.productService.getActiveProducts().subscribe({
      next: (products) => {
        this.allProducts = products;
      }
    });
  }

  searchProducts(event: any, index: number): void {
    const query = (event.query || '').toLowerCase();
    this.productSuggestions = this.allProducts.filter(p =>
      p.name?.toLowerCase().includes(query) ||
      p.productCode?.toLowerCase().includes(query)
    );
  }

  onProductSelect(event: any, index: number): void {
    const product = (event?.value || event) as Product;
    if (!product) return;
    const lineItem = this.lineItemsArray.at(index);
    lineItem.patchValue({
      productId: product.id,
      productName: product.name,
      productCode: product.productCode,
      unitPrice: product.unitPrice || 0,
      taxRate: product.taxRate || 0
    });
    this.calculateLineTotal(index);
  }

  addLineItem(item?: InvoiceLineItem): void {
    const lineItemForm = this.fb.group({
      productId: [item?.productId || null],
      productName: [item?.productName || ''],
      productCode: [item?.productCode || ''],
      description: [item?.description || ''],
      quantity: [item?.quantity || 1, [Validators.required, Validators.min(1)]],
      unitPrice: [item?.unitPrice || 0, [Validators.required, Validators.min(0)]],
      discountPercent: [item?.discountPercent || null],
      taxRate: [item?.taxRate || null],
      lineTotal: [item?.lineTotal || 0]
    });
    this.lineItemsArray.push(lineItemForm);
  }

  removeLineItem(index: number): void {
    this.lineItemsArray.removeAt(index);
    this.calculateTotals();
  }

  calculateLineTotal(index: number): void {
    const lineItem = this.lineItemsArray.at(index);
    const quantity = lineItem.get('quantity')?.value || 0;
    const unitPrice = lineItem.get('unitPrice')?.value || 0;
    const discountPercent = lineItem.get('discountPercent')?.value || 0;
    const taxRate = lineItem.get('taxRate')?.value || 0;

    const baseAmount = quantity * unitPrice;
    const discount = (baseAmount * discountPercent) / 100;
    const amountAfterDiscount = baseAmount - discount;
    const tax = (amountAfterDiscount * taxRate) / 100;
    const lineTotal = amountAfterDiscount + tax;

    lineItem.patchValue({ lineTotal }, { emitEvent: false });
    this.calculateTotals();
  }

  calculateTotals(): void {
    // Totals calculated on backend; front-end shows estimates
  }

  getLineTotal(index: number): number {
    return this.lineItemsArray.at(index).get('lineTotal')?.value || 0;
  }

  getSubtotal(): number {
    return this.lineItemsArray.controls.reduce((sum, control) => {
      const quantity = control.get('quantity')?.value || 0;
      const unitPrice = control.get('unitPrice')?.value || 0;
      return sum + quantity * unitPrice;
    }, 0);
  }

  getTotalDiscount(): number {
    return this.lineItemsArray.controls.reduce((sum, control) => {
      const quantity = control.get('quantity')?.value || 0;
      const unitPrice = control.get('unitPrice')?.value || 0;
      const discountPercent = control.get('discountPercent')?.value || 0;
      const baseAmount = quantity * unitPrice;
      return sum + (baseAmount * discountPercent) / 100;
    }, 0);
  }

  getTotalTax(): number {
    return this.lineItemsArray.controls.reduce((sum, control) => {
      const quantity = control.get('quantity')?.value || 0;
      const unitPrice = control.get('unitPrice')?.value || 0;
      const discountPercent = control.get('discountPercent')?.value || 0;
      const taxRate = control.get('taxRate')?.value || 0;
      const baseAmount = quantity * unitPrice;
      const discount = (baseAmount * discountPercent) / 100;
      const amountAfterDiscount = baseAmount - discount;
      return sum + (amountAfterDiscount * taxRate) / 100;
    }, 0);
  }

  getTotal(): number {
    return this.getSubtotal() - this.getTotalDiscount() + this.getTotalTax();
  }

  onSubmit(): void {
    if (this.invoiceForm.valid && this.lineItemsArray.length > 0) {
      this.loading = true;
      const formValue = this.invoiceForm.value;
      const invoiceData: InvoiceCreateRequest = {
        subject: formValue.subject,
        description: formValue.description,
        status: formValue.status,
        invoiceDate: formValue.invoiceDate.toISOString().split('T')[0],
        dueDate: formValue.dueDate ? formValue.dueDate.toISOString().split('T')[0] : undefined,
        discountPercent: formValue.discountPercent,
        lineItems: formValue.lineItems.map((item: any, index: number) => ({
          productId: item.productId,
          productName: item.productName,
          productCode: item.productCode,
          description: item.description,
          quantity: item.quantity,
          unitPrice: item.unitPrice,
          discountPercent: item.discountPercent,
          taxRate: item.taxRate,
          sortOrder: index
        }))
      };

      if (this.invoice?.id) {
        this.invoiceService.updateInvoice(this.invoice.id, invoiceData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Invoice updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update invoice'
            });
          }
        });
      } else {
        this.invoiceService.createInvoice(invoiceData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Invoice created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create invoice'
            });
          }
        });
      }
    }
  }

  onCancel(): void {
    this.cancelled.emit();
  }
}
