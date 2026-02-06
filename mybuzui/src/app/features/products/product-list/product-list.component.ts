import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ProductService } from '../../../core/services/product.service';
import { Product, PRODUCT_TYPES, PRODUCT_STATUSES } from '../../../core/models/product.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { ProductFormComponent } from '../product-form/product-form.component';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { StatusSeverityPipe } from '../../../shared/pipes/status-severity.pipe';
import { LowStockPipe } from '../../../shared/pipes/low-stock.pipe';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-product-list',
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
    ProductFormComponent,
    TagModule,
    TooltipModule,
    StatusSeverityPipe,
    LowStockPipe
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProductListComponent implements OnInit {
  products: Product[] = [];
  loading = false;
  searchTerm = '';
  selectedType: string | null = null;
  selectedStatus: string | null = null;
  showCreateDialog = false;
  selectedProduct: Product | null = null;

  typeOptions = PRODUCT_TYPES.map(type => ({ label: type, value: type }));
  statusOptions = PRODUCT_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private productService: ProductService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.loading = true;
    this.productService.getAllProducts().subscribe({
      next: (products) => {
        this.products = products;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: (error) => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load products'
        });
        this.cdr.markForCheck();
      }
    });
  }

  loadLowStock(): void {
    this.loading = true;
    this.productService.getLowStockProducts().subscribe({
      next: (products) => {
        this.products = products;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.productService.getAllProducts(this.searchTerm).subscribe({
        next: (products) => {
          this.products = products;
          this.loading = false;
          this.cdr.markForCheck();
        },
        error: () => {
          this.loading = false;
          this.cdr.markForCheck();
        }
      });
    }
  }

  onTypeFilter(): void {
    this.loading = true;
    this.productService.getAllProducts(undefined, undefined, this.selectedType || undefined).subscribe({
      next: (products) => {
        this.products = products;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  onStatusFilter(): void {
    this.loading = true;
    this.productService.getAllProducts(undefined, undefined, undefined, this.selectedStatus || undefined).subscribe({
      next: (products) => {
        this.products = products;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.loading = false;
        this.cdr.markForCheck();
      }
    });
  }

  editProduct(product: Product): void {
    this.selectedProduct = product;
    this.showCreateDialog = true;
  }

  confirmDelete(product: Product): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${product.name}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteProduct(product);
      }
    });
  }

  deleteProduct(product: Product): void {
    if (product.id) {
      this.productService.deleteProduct(product.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Product deleted successfully'
          });
          this.loadProducts();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete product'
          });
          this.cdr.markForCheck();
        }
      });
    }
  }

  onProductSaved(): void {
    this.showCreateDialog = false;
    this.loadProducts();
  }

  resetForm(): void {
    this.selectedProduct = null;
  }
}


