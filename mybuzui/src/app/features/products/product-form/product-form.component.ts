import { Component, Input, Output, EventEmitter, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Product, ProductCreateRequest, PRODUCT_TYPES, PRODUCT_STATUSES } from '../../../core/models/product.model';
import { ProductService } from '../../../core/services/product.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { InputNumberModule } from 'primeng/inputnumber';
import { CheckboxModule } from 'primeng/checkbox';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-product-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    InputNumberModule,
    CheckboxModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './product-form.component.html',
  styleUrls: ['./product-form.component.scss']
})
export class ProductFormComponent implements OnInit, OnChanges {
  @Input() product: Product | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  productForm: FormGroup;
  loading = false;

  typeOptions = PRODUCT_TYPES.map(type => ({ label: type, value: type }));
  statusOptions = PRODUCT_STATUSES.map(status => ({ label: status, value: status }));
  weightUnitOptions = [
    { label: 'kg', value: 'kg' },
    { label: 'lb', value: 'lb' },
    { label: 'g', value: 'g' },
    { label: 'oz', value: 'oz' }
  ];

  constructor(
    private fb: FormBuilder,
    private productService: ProductService,
    private messageService: MessageService
  ) {
    this.productForm = this.fb.group({
      name: ['', [Validators.required]],
      productCode: [''],
      description: [''],
      category: [''],
      type: ['Product'],
      unitPrice: [0, [Validators.required, Validators.min(0)]],
      costPrice: [null],
      quantityInStock: [0],
      reorderLevel: [null],
      taxable: [true],
      taxRate: [null],
      weight: [null],
      weightUnit: [''],
      manufacturer: [''],
      vendor: [''],
      status: ['Active'],
      isActive: [true],
      imageUrl: ['']
    });
  }

  ngOnInit(): void {
    // Initial setup if needed
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['product'] && this.product) {
      this.productForm.patchValue(this.product);
    } else if (changes['product'] && !this.product) {
      // Reset form when product is cleared (for create mode)
      this.productForm.reset({
        type: 'Product',
        unitPrice: 0,
        quantityInStock: 0,
        taxable: true,
        status: 'Active',
        isActive: true
      });
    }
  }

  onSubmit(): void {
    if (this.productForm.valid) {
      this.loading = true;
      const productData: ProductCreateRequest = { ...this.productForm.value };

      Object.keys(productData).forEach(key => {
        if (productData[key as keyof ProductCreateRequest] === '' || productData[key as keyof ProductCreateRequest] === null) {
          delete productData[key as keyof ProductCreateRequest];
        }
      });

      if (this.product?.id) {
        this.productService.updateProduct(this.product.id, productData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Product updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update product'
            });
          }
        });
      } else {
        this.productService.createProduct(productData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Product created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create product'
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
