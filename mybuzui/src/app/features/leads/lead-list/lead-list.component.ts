import { Component, OnInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { LeadService } from '../../../core/services/lead.service';
import { ProductService } from '../../../core/services/product.service';
import { Lead } from '../../../core/models/lead.model';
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
import { LeadFormComponent } from '../lead-form/lead-form.component';
import { TooltipModule } from 'primeng/tooltip';
import { TagModule } from 'primeng/tag';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-lead-list',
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
    LeadFormComponent,
    TooltipModule,
    TagModule
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './lead-list.component.html',
  styleUrls: ['./lead-list.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LeadListComponent implements OnInit {
  leads: Lead[] = [];
  loading = false;
  searchTerm = '';
  selectedStatus: string | null = null;
  selectedProductId: string | null = null;
  showCreateDialog = false;
  selectedLead: Lead | null = null;
  productOptions: { label: string; value: string }[] = [];
  productMap = new Map<string, string>();

  statusOptions = [
    { label: 'New', value: 'New' },
    { label: 'Contacted', value: 'Contacted' },
    { label: 'Qualified', value: 'Qualified' },
    { label: 'Unqualified', value: 'Unqualified' },
    { label: 'Nurturing', value: 'Nurturing' },
    { label: 'Converted', value: 'Converted' }
  ];

  constructor(
    private leadService: LeadService,
    private productService: ProductService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadLeads();
    this.loadProducts();
  }


  loadLeads(): void {
    this.loading = true;
    this.fetchLeads();
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.fetchLeads();
    }
  }

  onStatusFilter(): void {
    this.loading = true;
    this.fetchLeads();
  }

  onProductFilter(): void {
    this.loading = true;
    this.fetchLeads();
  }

  editLead(lead: Lead): void {
    this.selectedLead = lead;
    this.showCreateDialog = true;
  }

  convertLead(lead: Lead): void {
    this.confirmationService.confirm({
      message: `Convert "${lead.fullName || (lead.firstName + ' ' + lead.lastName)}" to Contact/Opportunity?`,
      header: 'Convert Lead',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        if (lead.id) {
          this.leadService.convertLead(lead.id, {
            createContact: true,
            createOpportunity: false
          }).subscribe({
            next: () => {
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: 'Lead converted successfully'
              });
              this.loadLeads();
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
    });
  }

  confirmDelete(lead: Lead): void {
    const fullName = lead.fullName || `${lead.firstName} ${lead.lastName}`;
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${fullName}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteLead(lead);
      }
    });
  }

  deleteLead(lead: Lead): void {
    if (lead.id) {
      this.leadService.deleteLead(lead.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Lead deleted successfully'
          });
          this.loadLeads();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete lead'
          });
          this.cdr.markForCheck();
        }
      });
    }
  }

  onLeadSaved(): void {
    this.showCreateDialog = false;
    this.loadLeads();
  }

  resetForm(): void {
    this.selectedLead = null;
  }

  productNameLookup(productId?: string): string | undefined {
    if (!productId) return undefined;
    return this.productMap.get(productId);
  }

  private fetchLeads(): void {
    this.leadService
      .getAllLeads(
        this.searchTerm || undefined,
        this.selectedStatus || undefined,
        undefined,
        undefined,
        this.selectedProductId || undefined
      )
      .subscribe({
        next: (leads) => {
          this.leads = leads;
          this.loading = false;
          this.cdr.markForCheck();
        },
        error: () => {
          this.loading = false;
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to load leads'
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

        this.productMap.clear();
        this.productOptions.forEach(p => this.productMap.set(p.value, p.label));
        this.cdr.markForCheck();
      },
      error: () => {
        this.productOptions = [];
        this.cdr.markForCheck();
      }
    });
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
}


