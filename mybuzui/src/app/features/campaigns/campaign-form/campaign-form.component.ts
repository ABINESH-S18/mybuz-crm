import { Component, Input, Output, EventEmitter, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Campaign, CampaignCreateRequest, CAMPAIGN_TYPES, CAMPAIGN_STATUSES } from '../../../core/models/campaign.model';
import { CampaignService } from '../../../core/services/campaign.service';
import { ProductService } from '../../../core/services/product.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { InputNumberModule } from 'primeng/inputnumber';
import { DatePickerModule } from 'primeng/datepicker';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-campaign-form',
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
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './campaign-form.component.html',
  styleUrls: ['./campaign-form.component.scss']
})
export class CampaignFormComponent implements OnInit, OnChanges {
  @Input() campaign: Campaign | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  campaignForm: FormGroup;
  loading = false;
  productOptions: { label: string; value: string }[] = [];

  typeOptions = CAMPAIGN_TYPES.map(type => ({ label: type, value: type }));
  statusOptions = CAMPAIGN_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private fb: FormBuilder,
    private campaignService: CampaignService,
    private productService: ProductService,
    private messageService: MessageService
  ) {
    this.campaignForm = this.fb.group({
      name: ['', [Validators.required]],
      campaignType: [''],
      status: ['Planning'],
      targetProductId: [''],
      startDate: [null],
      endDate: [null],
      budgetedCost: [null],
      actualCost: [null],
      expectedRevenue: [null],
      expectedResponse: [null],
      description: [''],
      objective: ['']
    });
  }

  ngOnInit(): void {
    this.loadProducts();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['campaign'] && this.campaign) {
      this.campaignForm.patchValue({
        name: this.campaign.name,
        campaignType: this.campaign.campaignType,
        status: this.campaign.status || 'Planning',
        targetProductId: this.campaign.targetProductId,
        startDate: this.campaign.startDate ? new Date(this.campaign.startDate) : null,
        endDate: this.campaign.endDate ? new Date(this.campaign.endDate) : null,
        budgetedCost: this.campaign.budgetedCost,
        actualCost: this.campaign.actualCost,
        expectedRevenue: this.campaign.expectedRevenue,
        expectedResponse: this.campaign.expectedResponse,
        description: this.campaign.description,
        objective: this.campaign.objective
      });
    } else if (changes['campaign'] && !this.campaign) {
      // Reset form when campaign is cleared (for create mode)
      this.campaignForm.reset({
        status: 'Planning'
      });
    }
  }

  private loadProducts(): void {
    this.productService.getActiveProducts().subscribe({
      next: (products) => {
        this.productOptions = products
          .filter(p => p.isActive !== false && p.status !== 'Inactive')
          .map(p => ({ label: p.name, value: p.id! }));
      },
      error: () => {
        this.productOptions = [];
      }
    });
  }

  onSubmit(): void {
    if (this.campaignForm.valid) {
      this.loading = true;
      const formValue = this.campaignForm.value;
      const campaignData: CampaignCreateRequest = {
        name: formValue.name,
        campaignType: formValue.campaignType,
        status: formValue.status,
        targetProductId: formValue.targetProductId || undefined,
        startDate: formValue.startDate ? formValue.startDate.toISOString().split('T')[0] : undefined,
        endDate: formValue.endDate ? formValue.endDate.toISOString().split('T')[0] : undefined,
        budgetedCost: formValue.budgetedCost,
        actualCost: formValue.actualCost,
        expectedRevenue: formValue.expectedRevenue,
        expectedResponse: formValue.expectedResponse,
        description: formValue.description,
        objective: formValue.objective
      };

      if (this.campaign?.id) {
        this.campaignService.updateCampaign(this.campaign.id, campaignData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Campaign updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update campaign'
            });
          }
        });
      } else {
        this.campaignService.createCampaign(campaignData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Campaign created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create campaign'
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


