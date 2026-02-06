import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { OpportunityService } from '../../../core/services/opportunity.service';
import { Opportunity } from '../../../core/models/opportunity.model';
import { OpportunityProduct } from '../../../core/models/opportunity-product.model';
import { ProductService } from '../../../core/services/product.service';
import { Product } from '../../../core/models/product.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { SelectModule } from 'primeng/select';
import { InputTextModule } from 'primeng/inputtext';
import { InputNumberModule } from 'primeng/inputnumber';
import { TextareaModule } from 'primeng/textarea';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-opportunity-detail',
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
    InputNumberModule,
    TextareaModule,
    ToastModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './opportunity-detail.component.html',
  styleUrls: ['./opportunity-detail.component.scss']
})
export class OpportunityDetailComponent implements OnInit {
  opportunity: Opportunity | null = null;
  products: OpportunityProduct[] = [];
  allProducts: Product[] = [];
  loading = false;
  showProductDialog = false;
  selectedProduct: OpportunityProduct | null = null;
  productForm: Partial<OpportunityProduct> = {};
  selectedProductForForm: Product | null = null;

  constructor(
    private route: ActivatedRoute,
    private opportunityService: OpportunityService,
    private productService: ProductService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadOpportunity(id);
      this.loadProducts(id);
    }
    this.loadAllProducts();
  }

  loadOpportunity(id: string): void {
    this.loading = true;
    this.opportunityService.getOpportunityById(id).subscribe({
      next: (opportunity) => {
        this.opportunity = opportunity;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load opportunity'
        });
      }
    });
  }

  loadProducts(opportunityId: string): void {
    this.opportunityService.getOpportunityProducts(opportunityId).subscribe({
      next: (products) => {
        this.products = products;
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load products'
        });
      }
    });
  }

  loadAllProducts(): void {
    this.productService.getAllProducts().subscribe({
      next: (products) => {
        this.allProducts = products;
      }
    });
  }

  addProduct(): void {
    this.selectedProduct = null;
    this.productForm = {
      quantity: 1,
      unitPrice: 0,
      lineTotal: 0
    };
    this.selectedProductForForm = null;
    this.showProductDialog = true;
  }

  editProduct(product: OpportunityProduct): void {
    this.selectedProduct = product;
    this.productForm = { ...product };
    if (product.productId) {
      this.selectedProductForForm = this.allProducts.find(p => p.id === product.productId) || null;
    }
    this.showProductDialog = true;
  }

  onProductSelect(product: Product): void {
    this.selectedProductForForm = product;
    this.productForm.productId = product.id;
    this.productForm.productName = product.name;
    this.productForm.productCode = product.productCode;
    if (product.unitPrice) {
      this.productForm.unitPrice = product.unitPrice;
      this.calculateLineTotal();
    }
  }

  calculateLineTotal(): void {
    if (this.productForm.quantity && this.productForm.unitPrice) {
      let total = this.productForm.quantity * this.productForm.unitPrice;
      
      if (this.productForm.discountPercent) {
        total = total * (1 - this.productForm.discountPercent / 100);
      } else if (this.productForm.discountAmount) {
        total = total - this.productForm.discountAmount;
      }
      
      if (this.productForm.taxRate) {
        total = total * (1 + this.productForm.taxRate / 100);
      } else if (this.productForm.taxAmount) {
        total = total + this.productForm.taxAmount;
      }
      
      this.productForm.lineTotal = total;
    }
  }

  saveProduct(): void {
    if (!this.opportunity?.id || !this.productForm.productId || !this.productForm.quantity || !this.productForm.unitPrice) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    this.calculateLineTotal();

    if (this.selectedProduct?.id) {
      this.opportunityService.updateOpportunityProduct(
        this.opportunity.id,
        this.selectedProduct.id,
        this.productForm
      ).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Product updated successfully'
          });
          this.showProductDialog = false;
          this.loadProducts(this.opportunity!.id!);
          this.loadOpportunity(this.opportunity!.id!);
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update product'
          });
        }
      });
    } else {
      this.opportunityService.addProductToOpportunity(this.opportunity.id, this.productForm as OpportunityProduct).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Product added successfully'
          });
          this.showProductDialog = false;
          this.loadProducts(this.opportunity!.id!);
          this.loadOpportunity(this.opportunity!.id!);
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to add product'
          });
        }
      });
    }
  }

  deleteProduct(product: OpportunityProduct): void {
    if (this.opportunity?.id && product.id) {
      this.opportunityService.deleteOpportunityProduct(this.opportunity.id, product.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Product removed successfully'
          });
          this.loadProducts(this.opportunity!.id!);
          this.loadOpportunity(this.opportunity!.id!);
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to remove product'
          });
        }
      });
    }
  }

  editOpportunity(): void {
    // TODO: Navigate to edit or open edit dialog
    console.log('Edit opportunity:', this.opportunity);
  }

  getStageSeverity(stage: string): 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast' {
    if (stage === 'Closed Won') return 'success';
    if (stage === 'Closed Lost') return 'danger';
    if (stage.includes('Proposal') || stage.includes('Negotiation')) return 'warn';
    return 'info';
  }

  resetProductForm(): void {
    this.selectedProduct = null;
    this.productForm = {};
    this.selectedProductForForm = null;
  }
}

