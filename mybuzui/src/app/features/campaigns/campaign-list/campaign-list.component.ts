type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CampaignService } from '../../../core/services/campaign.service';
import { Campaign, CAMPAIGN_TYPES, CAMPAIGN_STATUSES } from '../../../core/models/campaign.model';
import { ProductService } from '../../../core/services/product.service';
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
import { CampaignFormComponent } from '../campaign-form/campaign-form.component';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { CampaignStatusSeverityPipe } from '../../../shared/pipes/campaign-status-severity.pipe';

@Component({
  selector: 'app-campaign-list',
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
    CampaignFormComponent,
    TagModule,
    TooltipModule,
    CampaignStatusSeverityPipe
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './campaign-list.component.html',
  styleUrls: ['./campaign-list.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CampaignListComponent implements OnInit {
  campaigns: Campaign[] = [];
  loading = false;
  searchTerm = '';
  selectedType: string | null = null;
  selectedStatus: string | null = null;
  selectedProductId: string | null = null;
  showCreateDialog = false;
  selectedCampaign: Campaign | null = null;
  productOptions: { label: string; value: string }[] = [];

  typeOptions = CAMPAIGN_TYPES.map(type => ({ label: type, value: type }));
  statusOptions = CAMPAIGN_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private campaignService: CampaignService,
    private productService: ProductService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadProducts();
    this.loadCampaigns();
  }

  loadCampaigns(): void {
    this.loading = true;
    this.fetchCampaigns();
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.fetchCampaigns();
    }
  }

  onTypeFilter(): void {
    this.loading = true;
    this.fetchCampaigns();
  }

  onStatusFilter(): void {
    this.loading = true;
    this.fetchCampaigns();
  }

  onProductFilter(): void {
    this.loading = true;
    this.fetchCampaigns();
  }

  editCampaign(campaign: Campaign): void {
    this.selectedCampaign = campaign;
    this.showCreateDialog = true;
  }

  confirmDelete(campaign: Campaign): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${campaign.name}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteCampaign(campaign);
      }
    });
  }

  deleteCampaign(campaign: Campaign): void {
    if (campaign.id) {
      this.campaignService.deleteCampaign(campaign.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Campaign deleted successfully'
          });
          this.loadCampaigns();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete campaign'
          });
          this.cdr.markForCheck();
        }
      });
    }
  }

  onCampaignSaved(): void {
    this.showCreateDialog = false;
    this.loadCampaigns();
  }

  resetForm(): void {
    this.selectedCampaign = null;
  }

  productNameLookup(productId?: string): string | undefined {
    if (!productId) return undefined;
    return this.productOptions.find(p => p.value === productId)?.label;
  }

  private fetchCampaigns(): void {
    this.campaignService
      .getAllCampaigns(
        this.searchTerm || undefined,
        this.selectedStatus || undefined,
        this.selectedType || undefined,
        this.selectedProductId || undefined
      )
      .subscribe({
        next: (campaigns) => {
          this.campaigns = campaigns;
          this.loading = false;
          this.cdr.markForCheck();
        },
        error: () => {
          this.loading = false;
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to load campaigns'
          });
          this.cdr.markForCheck();
        }
      });
  }

  private loadProducts(): void {
    this.productService.getActiveProducts().subscribe({
      next: (products) => {
        this.productOptions = products
          .filter(p => p.isActive !== false && p.status !== 'Inactive')
          .map(p => ({ label: p.name, value: p.id! }));
        this.cdr.markForCheck();
      },
      error: () => {
        this.productOptions = [];
        this.cdr.markForCheck();
      }
    });
  }
}


