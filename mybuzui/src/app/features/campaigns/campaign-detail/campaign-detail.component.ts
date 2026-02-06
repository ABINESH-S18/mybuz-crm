import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { CampaignService } from '../../../core/services/campaign.service';
import { ProductService } from '../../../core/services/product.service';
import { Campaign, CampaignMember } from '../../../core/models/campaign.model';
import { CampaignProduct } from '../../../core/models/campaign-product.model';
import { Product } from '../../../core/models/product.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { SelectModule } from 'primeng/select';
import { InputNumberModule } from 'primeng/inputnumber';
import { TextareaModule } from 'primeng/textarea';
import { CheckboxModule } from 'primeng/checkbox';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-campaign-detail',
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
    InputNumberModule,
    TextareaModule,
    CheckboxModule,
    ToastModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './campaign-detail.component.html',
  styleUrls: ['./campaign-detail.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CampaignDetailComponent implements OnInit {
  campaign: Campaign | null = null;
  members: CampaignMember[] = [];
  products: CampaignProduct[] = [];
  allProducts: Product[] = [];
  loading = false;
  membersLoading = false;
  showProductDialog = false;
  selectedProduct: CampaignProduct | null = null;
  productForm: Partial<CampaignProduct> = {};
  selectedProductForForm: Product | null = null;

  constructor(
    private route: ActivatedRoute,
    private campaignService: CampaignService,
    private productService: ProductService,
    private messageService: MessageService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadCampaign(id);
    }
  }

  loadCampaign(id: string): void {
    this.loading = true;
    this.campaignService.getCampaignById(id).subscribe({
      next: (campaign) => {
        this.campaign = campaign;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load campaign'
        });
        this.cdr.markForCheck();
      }
    });
  }

  loadMembers(campaignId: string): void {
    this.membersLoading = true;
    this.campaignService.getCampaignMembers(campaignId).subscribe({
      next: (members) => {
        this.members = members;
        this.membersLoading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.membersLoading = false;
        this.cdr.markForCheck();
      }
    });
  }

  loadProducts(campaignId: string): void {
    this.campaignService.getCampaignProducts(campaignId).subscribe({
      next: (products) => {
        this.products = products;
        this.cdr.markForCheck();
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load products'
        });
        this.cdr.markForCheck();
      }
    });
  }

  loadAllProducts(): void {
    this.productService.getAllProducts().subscribe({
      next: (products) => {
        this.allProducts = products;
        this.cdr.markForCheck();
      }
    });
  }

  getProductName(productId: string): string {
    const product = this.allProducts.find(p => p.id === productId);
    return product ? product.name : productId;
  }

  addProduct(): void {
    if (this.allProducts.length === 0) {
      this.loadAllProducts();
    }
    this.selectedProduct = null;
    this.productForm = {
      isPrimary: false
    };
    this.selectedProductForForm = null;
    this.showProductDialog = true;
  }

  editProduct(product: CampaignProduct): void {
    if (this.allProducts.length === 0) {
      this.loadAllProducts();
    }
    this.selectedProduct = product;
    this.productForm = { ...product };
    if (product.productId) {
      this.selectedProductForForm = this.allProducts.find(p => p.id === product.productId) || null;
    }
    this.showProductDialog = true;
  }

  onProductSelect(product: Product): void {
    this.selectedProductForForm = product;
    this.productForm.productId = product.id!;
  }

  saveProduct(): void {
    if (!this.campaign?.id || !this.productForm.productId) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please select a product'
      });
      return;
    }

    if (this.selectedProduct?.id) {
      this.campaignService.updateCampaignProduct(
        this.campaign.id,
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
          this.loadProducts(this.campaign!.id!);
          this.cdr.markForCheck();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update product'
          });
          this.cdr.markForCheck();
        }
      });
    } else {
      this.campaignService.addProductToCampaign(this.campaign.id, this.productForm as CampaignProduct).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Product added successfully'
          });
          this.showProductDialog = false;
          this.loadProducts(this.campaign!.id!);
          this.cdr.markForCheck();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to add product'
          });
          this.cdr.markForCheck();
        }
      });
    }
  }

  deleteProduct(product: CampaignProduct): void {
    if (this.campaign?.id && product.id) {
      this.campaignService.deleteCampaignProduct(this.campaign.id, product.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Product removed successfully'
          });
          this.loadProducts(this.campaign!.id!);
          this.cdr.markForCheck();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to remove product'
          });
          this.cdr.markForCheck();
        }
      });
    }
  }

  editCampaign(): void {
    // TODO: Navigate to edit or open edit dialog
    console.log('Edit campaign:', this.campaign);
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Active' || status === 'Complete') return 'success';
    if (status === 'Planning') return 'info';
    if (status === 'Cancelled') return 'danger';
    return 'secondary';
  }

  resetProductForm(): void {
    this.selectedProduct = null;
    this.productForm = {};
    this.selectedProductForForm = null;
  }
}

