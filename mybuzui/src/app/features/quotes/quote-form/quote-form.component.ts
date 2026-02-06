import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormArray } from '@angular/forms';
import { Quote, QuoteCreateRequest, QuoteLineItem, QUOTE_STATUSES } from '../../../core/models/quote.model';
import { QuoteService } from '../../../core/services/quote.service';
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
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { AutoCompleteSelectEvent } from 'primeng/autocomplete';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-quote-form',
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
    DialogModule,
    AutoCompleteModule
  ],
  providers: [MessageService],
  templateUrl: './quote-form.component.html',
  styleUrls: ['./quote-form.component.scss']
})
export class QuoteFormComponent implements OnInit {
  @Input() quote: Quote | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  quoteForm: FormGroup;
  loading = false;
  productSuggestions: Product[] = [];
  allProducts: Product[] = [];

  statusOptions = QUOTE_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private fb: FormBuilder,
    private quoteService: QuoteService,
    private productService: ProductService,
    private messageService: MessageService
  ) {
    this.quoteForm = this.fb.group({
      subject: [''],
      description: [''],
      status: ['Draft'],
      quoteDate: [new Date(), [Validators.required]],
      expirationDate: [null],
      discountPercent: [null],
      lineItems: this.fb.array([])
    });
  }

  get lineItemsArray(): FormArray {
    return this.quoteForm.get('lineItems') as FormArray;
  }

  ngOnInit(): void {
    this.loadProducts();
    if (this.quote) {
      this.quoteForm.patchValue({
        subject: this.quote.subject,
        description: this.quote.description,
        status: this.quote.status || 'Draft',
        quoteDate: this.quote.quoteDate ? new Date(this.quote.quoteDate) : new Date(),
        expirationDate: this.quote.expirationDate ? new Date(this.quote.expirationDate) : null,
        discountPercent: this.quote.discountPercent
      });

      if (this.quote.lineItems && this.quote.lineItems.length > 0) {
        this.quote.lineItems.forEach(item => {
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

  onProductSelect(event: AutoCompleteSelectEvent, index: number): void {
    const product = event?.value as Product;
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

  addLineItem(item?: QuoteLineItem): void {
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
    // Totals are calculated on the backend, but we can show estimates here
  }

  getLineTotal(index: number): number {
    const lineItem = this.lineItemsArray.at(index);
    return lineItem.get('lineTotal')?.value || 0;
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
    if (this.quoteForm.valid && this.lineItemsArray.length > 0) {
      this.loading = true;
      const formValue = this.quoteForm.value;
      const quoteData: QuoteCreateRequest = {
        subject: formValue.subject,
        description: formValue.description,
        status: formValue.status,
        quoteDate: formValue.quoteDate.toISOString().split('T')[0],
        expirationDate: formValue.expirationDate ? formValue.expirationDate.toISOString().split('T')[0] : undefined,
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

      if (this.quote?.id) {
        this.quoteService.updateQuote(this.quote.id, quoteData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Quote updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update quote'
            });
          }
        });
      } else {
        this.quoteService.createQuote(quoteData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Quote created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create quote'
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
