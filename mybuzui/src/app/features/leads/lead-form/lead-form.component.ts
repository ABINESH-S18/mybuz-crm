import { Component, Input, Output, EventEmitter, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Lead, LeadCreateRequest } from '../../../core/models/lead.model';
import { LeadService } from '../../../core/services/lead.service';
import { ProductService } from '../../../core/services/product.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-lead-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './lead-form.component.html',
  styleUrls: ['./lead-form.component.scss']
})
export class LeadFormComponent implements OnInit, OnChanges {
  @Input() lead: Lead | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  leadForm: FormGroup;
  loading = false;
  productOptions: { label: string; value: string }[] = [];

  salutations = [
    { label: 'Mr.', value: 'Mr.' },
    { label: 'Mrs.', value: 'Mrs.' },
    { label: 'Ms.', value: 'Ms.' },
    { label: 'Dr.', value: 'Dr.' },
    { label: 'Prof.', value: 'Prof.' }
  ];

  leadSources = [
    'Cold Call',
    'Existing Customer',
    'Self Generated',
    'Employee',
    'Partner',
    'Public Relations',
    'Direct Mail',
    'Conference',
    'Trade Show',
    'Web Site',
    'Word of mouth',
    'Email',
    'Campaign',
    'Other'
  ];

  statusOptions = [
    { label: 'New', value: 'New' },
    { label: 'Contacted', value: 'Contacted' },
    { label: 'Qualified', value: 'Qualified' },
    { label: 'Unqualified', value: 'Unqualified' },
    { label: 'Nurturing', value: 'Nurturing' },
    { label: 'Converted', value: 'Converted' }
  ];

  constructor(
    private fb: FormBuilder,
    private leadService: LeadService,
    private productService: ProductService,
    private messageService: MessageService
  ) {
    this.leadForm = this.fb.group({
      salutation: [''],
      firstName: [''],
      lastName: [''],
      title: [''],
      email1: [''],
      phoneMobile: [''],
      leadSource: ['', [Validators.required]],
      status: ['New'],
      description: [''],
      productId: ['']
    });
  }

  ngOnInit(): void {
    this.loadProducts();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['lead'] && this.lead) {
      this.leadForm.patchValue(this.lead);
    } else if (changes['lead'] && !this.lead) {
      // Reset form when lead is cleared (for create mode)
      this.leadForm.reset({
        status: 'New'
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
    if (this.leadForm.valid) {
      this.loading = true;
      const leadData: LeadCreateRequest = this.leadForm.value;

      if (this.lead?.id) {
        // Update
        this.leadService.updateLead(this.lead.id, leadData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Lead updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update lead'
            });
          }
        });
      } else {
        // Create
        this.leadService.createLead(leadData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Lead created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create lead'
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


