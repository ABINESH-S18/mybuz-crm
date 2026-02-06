import { Component, Input, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductCatalogService } from '../../../core/services/product-catalog.service';
import { ProductVariant } from '../../../core/models/product-catalog.model';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { InputNumberModule } from 'primeng/inputnumber';
import { DialogModule } from 'primeng/dialog';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { CheckboxModule } from 'primeng/checkbox';

@Component({
  selector: 'app-product-variants',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    ButtonModule,
    InputTextModule,
    InputNumberModule,
    DialogModule,
    ToastModule,
    CheckboxModule
  ],
  providers: [MessageService],
  templateUrl: './product-variants.component.html',
  styleUrls: ['./product-variants.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProductVariantsComponent implements OnInit {
  @Input() productId!: string;

  variants: ProductVariant[] = [];
  loading = false;
  showVariantDialog = false;
  selectedVariant: ProductVariant | null = null;
  variantForm: Partial<ProductVariant> = {};

  constructor(
    private catalogService: ProductCatalogService,
    private messageService: MessageService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    if (this.productId) {
      this.loadVariants();
    }
  }

  loadVariants(): void {
    this.loading = true;
    this.catalogService.getProductVariants(this.productId).subscribe({
      next: (variants) => {
        this.variants = variants;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load variants'
        });
        this.cdr.markForCheck();
      }
    });
  }

  addVariant(): void {
    this.selectedVariant = null;
    this.variantForm = {
      isActive: true,
      isDefault: false,
      quantityInStock: 0
    };
    this.showVariantDialog = true;
  }

  editVariant(variant: ProductVariant): void {
    this.selectedVariant = variant;
    this.variantForm = { ...variant };
    this.showVariantDialog = true;
  }

  saveVariant(): void {
    if (!this.variantForm.variantName || !this.variantForm.unitPrice) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    if (this.selectedVariant?.id) {
      this.catalogService.updateVariant(this.selectedVariant.id, this.variantForm).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Variant updated successfully'
          });
          this.showVariantDialog = false;
          this.loadVariants();
          this.cdr.markForCheck();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update variant'
          });
          this.cdr.markForCheck();
        }
      });
    } else {
      this.catalogService.createVariant(this.productId, this.variantForm as ProductVariant).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Variant created successfully'
          });
          this.showVariantDialog = false;
          this.loadVariants();
          this.cdr.markForCheck();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create variant'
          });
          this.cdr.markForCheck();
        }
      });
    }
  }

  resetForm(): void {
    this.selectedVariant = null;
    this.variantForm = {};
  }
}


