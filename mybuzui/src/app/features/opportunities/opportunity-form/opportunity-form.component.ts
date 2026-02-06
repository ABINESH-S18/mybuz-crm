import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Opportunity, OpportunityCreateRequest, SALES_STAGES } from '../../../core/models/opportunity.model';
import { OpportunityService } from '../../../core/services/opportunity.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { InputNumberModule } from 'primeng/inputnumber';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-opportunity-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    DatePickerModule,
    InputNumberModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './opportunity-form.component.html',
  styleUrls: ['./opportunity-form.component.scss']
})
export class OpportunityFormComponent implements OnInit {
  @Input() opportunity: Opportunity | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  opportunityForm: FormGroup;
  loading = false;

  stageOptions = SALES_STAGES.map(stage => ({ label: stage, value: stage }));

  leadSources = [
    'Cold Call',
    'Existing Customer',
    'Self Generated',
    'Employee',
    'Partner',
    'Web Site',
    'Word of mouth',
    'Email',
    'Campaign',
    'Other'
  ];

  typeOptions = [
    { label: 'New Business', value: 'New Business' },
    { label: 'Existing Business', value: 'Existing Business' },
    { label: 'Upsell', value: 'Upsell' },
    { label: 'Renewal', value: 'Renewal' }
  ];

  constructor(
    private fb: FormBuilder,
    private opportunityService: OpportunityService,
    private messageService: MessageService
  ) {
    this.opportunityForm = this.fb.group({
      name: ['', [Validators.required]],
      amount: [0, [Validators.required, Validators.min(0)]],
      salesStage: ['Prospecting', [Validators.required]],
      probability: [10],
      dateClosed: [null],
      leadSource: [''],
      type: [''],
      nextStep: [''],
      description: ['']
    });
  }

  ngOnInit(): void {
    if (this.opportunity) {
      const oppData = { ...this.opportunity } as any;
      if (oppData.dateClosed) {
        oppData.dateClosed = new Date(oppData.dateClosed as any) as any;
      }
      this.opportunityForm.patchValue(oppData);
    }
  }

  onSubmit(): void {
    if (this.opportunityForm.valid) {
      this.loading = true;
      const opportunityData: OpportunityCreateRequest = { ...this.opportunityForm.value };

      if (opportunityData.dateClosed) {
        const parsedDate = new Date(opportunityData.dateClosed as any);
        if (!isNaN(parsedDate.getTime())) {
          opportunityData.dateClosed = parsedDate.toISOString().split('T')[0];
        }
      }

      if (this.opportunity?.id) {
        this.opportunityService.updateOpportunity(this.opportunity.id, opportunityData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Opportunity updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update opportunity'
            });
          }
        });
      } else {
        this.opportunityService.createOpportunity(opportunityData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Opportunity created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create opportunity'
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
