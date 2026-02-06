import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { LeadService } from '../../../core/services/lead.service';
import { ProductService } from '../../../core/services/product.service';
import { Lead } from '../../../core/models/lead.model';
import { LeadProductInterest, INTEREST_LEVELS, PURCHASE_TIMELINES } from '../../../core/models/lead-product-interest.model';
import { Product } from '../../../core/models/product.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { SelectModule } from 'primeng/select';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { MessageService, ConfirmationService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { FormsModule } from '@angular/forms';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-lead-detail',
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
    TextareaModule,
    ToastModule,
    ConfirmDialogModule
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './lead-detail.component.html',
  styleUrls: ['./lead-detail.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class LeadDetailComponent implements OnInit {
  lead: Lead | null = null;
  interests: LeadProductInterest[] = [];
  allProducts: Product[] = [];
  productMap = new Map<string, string>();
  loading = false;
  showConvertDialog = false;
  showInterestDialog = false;
  selectedInterest: LeadProductInterest | null = null;
  interestForm: Partial<LeadProductInterest> = {};
  selectedProductForForm: Product | null = null;

  interestLevelOptions = INTEREST_LEVELS.map(level => ({ label: level, value: level }));
  purchaseTimelineOptions = PURCHASE_TIMELINES.map(timeline => ({ label: timeline, value: timeline }));

  constructor(
    private route: ActivatedRoute,
    private leadService: LeadService,
    private productService: ProductService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadLead(id);
      this.loadInterests(id);
    }
    this.loadAllProducts();
  }

  loadLead(id: string): void {
    this.loading = true;
    this.leadService.getLeadById(id).subscribe({
      next: (lead) => {
        this.lead = lead;
        this.loading = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load lead'
        });
        this.cdr.markForCheck();
      }
    });
  }

  loadInterests(leadId: string): void {
    this.leadService.getLeadProductInterests(leadId).subscribe({
      next: (interests) => {
        this.interests = interests || [];
        this.cdr.markForCheck();
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load product interests'
        });
        this.cdr.markForCheck();
      }
    });
  }

  loadAllProducts(): void {
    this.productService.getAllProducts().subscribe({
      next: (products) => {
        this.allProducts = products;
        this.productMap.clear();
        this.allProducts.forEach(p => {
          if (p.id) {
            this.productMap.set(p.id, p.name);
          }
        });
        this.cdr.markForCheck();
      }
    });
  }

  getProductName(productId: string): string {
    return this.productMap.get(productId) || productId;
  }

  addInterest(): void {
    this.selectedInterest = null;
    this.interestForm = {};
    this.selectedProductForForm = null;
    this.showInterestDialog = true;
  }

  editInterest(interest: LeadProductInterest): void {
    this.selectedInterest = interest;
    this.interestForm = { ...interest };
    if (interest.productId) {
      this.selectedProductForForm = this.allProducts.find(p => p.id === interest.productId) || null;
    }
    this.showInterestDialog = true;
  }

  onProductSelect(product: Product): void {
    this.selectedProductForForm = product;
    this.interestForm.productId = product.id!;
  }

  saveInterest(): void {
    if (!this.lead?.id || !this.interestForm.productId) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please select a product'
      });
      return;
    }

    if (this.selectedInterest?.id) {
      this.leadService.updateLeadProductInterest(
        this.lead.id,
        this.selectedInterest.id,
        this.interestForm
      ).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Product interest updated successfully'
          });
          this.showInterestDialog = false;
          this.loadInterests(this.lead!.id!);
          this.cdr.markForCheck();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update product interest'
          });
          this.cdr.markForCheck();
        }
      });
    } else {
      this.leadService.addProductInterestToLead(this.lead.id, this.interestForm as LeadProductInterest).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Product interest added successfully'
          });
          this.showInterestDialog = false;
          this.loadInterests(this.lead!.id!);
          this.cdr.markForCheck();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to add product interest'
          });
          this.cdr.markForCheck();
        }
      });
    }
  }

  deleteInterest(interest: LeadProductInterest): void {
    if (this.lead?.id && interest.id) {
      this.confirmationService.confirm({
        message: 'Are you sure you want to delete this product interest?',
        header: 'Confirm Delete',
        icon: 'pi pi-exclamation-triangle',
        accept: () => {
          this.leadService.deleteLeadProductInterest(this.lead!.id!, interest.id!).subscribe({
            next: () => {
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: 'Product interest removed successfully'
              });
              this.loadInterests(this.lead!.id!);
              this.cdr.markForCheck();
            },
            error: () => {
              this.messageService.add({
                severity: 'error',
                summary: 'Error',
                detail: 'Failed to remove product interest'
              });
              this.cdr.markForCheck();
            }
          });
        }
      });
    }
  }

  editLead(): void {
    // TODO: Navigate to edit or open edit dialog
    console.log('Edit lead:', this.lead);
  }

  confirmConvert(): void {
    if (this.lead?.id) {
      this.leadService.convertLead(this.lead.id, {
        createContact: true,
        createOpportunity: false
      }).subscribe({
        next: () => {
          this.showConvertDialog = false;
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Lead converted successfully'
          });
          this.loadLead(this.lead!.id!);
          this.cdr.markForCheck();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to convert lead'
          });
          this.cdr.markForCheck();
        }
      });
    }
  }

  getStatusSeverity(status: string): TagSeverity {
    const statusMap: { [key: string]: TagSeverity } = {
      'New': 'info',
      'Contacted': 'warn',
      'Qualified': 'success',
      'Unqualified': 'danger',
      'Nurturing': 'secondary',
      'Converted': 'success'
    };
    return statusMap[status] || 'secondary';
  }

  getInterestLevelSeverity(level: string): TagSeverity {
    if (level === 'High') return 'success';
    if (level === 'Medium') return 'warn';
    if (level === 'Low') return 'info';
    return 'secondary';
  }

  resetInterestForm(): void {
    this.selectedInterest = null;
    this.interestForm = {};
    this.selectedProductForForm = null;
  }
}

