import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ContractService } from '../../../core/services/contract.service';
import { Contract, CONTRACT_STATUSES, CONTRACT_TYPES, BILLING_FREQUENCIES } from '../../../core/models/contract.model';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { CheckboxModule } from 'primeng/checkbox';
import { InputNumberModule } from 'primeng/inputnumber';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-contract-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    DatePickerModule,
    CheckboxModule,
    InputNumberModule,
    ToastModule
  ],
  providers: [MessageService],
  template: `
    <div class="contract-form">
      <p-toast></p-toast>
      <form (ngSubmit)="onSubmit()">
        <div class="form-grid">
          <div class="form-group">
            <label for="contractNumber">Contract Number *</label>
            <input 
              type="text" 
              id="contractNumber"
              pInputText 
              [(ngModel)]="contractData.contractNumber"
              name="contractNumber"
              required
              class="w-full"
            />
          </div>

          <div class="form-group">
            <label for="name">Contract Name *</label>
            <input 
              type="text" 
              id="name"
              pInputText 
              [(ngModel)]="contractData.name"
              name="name"
              required
              class="w-full"
            />
          </div>

          <div class="form-group">
            <label for="contractType">Contract Type</label>
          <p-select 
              id="contractType"
              [options]="contractTypeOptions" 
              [(ngModel)]="contractData.contractType"
              name="contractType"
              placeholder="Select Type"
              class="w-full"
          ></p-select>
          </div>

          <div class="form-group">
            <label for="status">Status</label>
          <p-select 
              id="status"
              [options]="statusOptions" 
              [(ngModel)]="contractData.status"
              name="status"
              class="w-full"
          ></p-select>
          </div>

          <div class="form-group">
            <label for="accountId">Account ID *</label>
            <input 
              type="text" 
              id="accountId"
              pInputText 
              [(ngModel)]="contractData.accountId"
              name="accountId"
              required
              class="w-full"
              placeholder="Enter Account UUID"
            />
          </div>

          <div class="form-group">
            <label for="contactId">Contact ID</label>
            <input 
              type="text" 
              id="contactId"
              pInputText 
              [(ngModel)]="contractData.contactId"
              name="contactId"
              class="w-full"
              placeholder="Enter Contact UUID"
            />
          </div>
        </div>

        <div class="form-grid">
          <div class="form-group">
            <label for="startDate">Start Date *</label>
            <p-datepicker 
              id="startDate"
              [(ngModel)]="contractData.startDate"
              name="startDate"
              dateFormat="yy-mm-dd"
              class="w-full"
            ></p-datepicker>
          </div>

          <div class="form-group">
            <label for="endDate">End Date *</label>
            <p-datepicker 
              id="endDate"
              [(ngModel)]="contractData.endDate"
              name="endDate"
              dateFormat="yy-mm-dd"
              class="w-full"
            ></p-datepicker>
          </div>

          <div class="form-group">
            <label for="totalContractValue">Total Contract Value</label>
            <p-inputNumber 
              id="totalContractValue"
              [(ngModel)]="contractData.totalContractValue"
              name="totalContractValue"
              mode="decimal"
              [min]="0"
              [maxFractionDigits]="2"
              currency="USD"
              class="w-full"
            ></p-inputNumber>
          </div>

          <div class="form-group">
            <label for="billingFrequency">Billing Frequency</label>
            <p-select 
              id="billingFrequency"
              [options]="billingFrequencyOptions" 
              [(ngModel)]="contractData.billingFrequency"
              name="billingFrequency"
              placeholder="Select Frequency"
              class="w-full"
            ></p-select>
          </div>
        </div>

        <div class="form-group">
          <label for="description">Description</label>
          <textarea 
            id="description"
            pInputTextarea 
            [(ngModel)]="contractData.description"
            name="description"
            rows="3"
            class="w-full"
          ></textarea>
        </div>

        <div class="form-group">
          <label for="termsAndConditions">Terms and Conditions</label>
          <textarea 
            id="termsAndConditions"
            pInputTextarea 
            [(ngModel)]="contractData.termsAndConditions"
            name="termsAndConditions"
            rows="5"
            class="w-full"
          ></textarea>
        </div>

        <div class="form-grid">
          <div class="form-group">
            <p-checkbox 
              [(ngModel)]="contractData.autoRenew"
              name="autoRenew"
              [binary]="true"
              label="Auto Renew"
            ></p-checkbox>
          </div>

          @if (contractData.autoRenew) {
            <div class="form-group">
              <label for="renewalPeriodMonths">Renewal Period (Months)</label>
              <p-inputNumber 
                id="renewalPeriodMonths"
                [(ngModel)]="contractData.renewalPeriodMonths"
                name="renewalPeriodMonths"
                [min]="1"
                [max]="120"
                class="w-full"
              ></p-inputNumber>
            </div>
          }
        </div>

        <div class="form-actions">
          <p-button 
            label="Cancel" 
            icon="pi pi-times" 
            severity="secondary"
            (onClick)="onCancel()"
            type="button"
          ></p-button>
          <p-button 
            [label]="isEditMode ? 'Update' : 'Create'" 
            icon="pi pi-check" 
            type="submit"
            [disabled]="!contractData.contractNumber || !contractData.name || !contractData.accountId"
          ></p-button>
        </div>
      </form>
    </div>
  `,
  styles: [`
    .contract-form {
      padding: 1rem;
    }

    .form-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 1rem;
      margin-bottom: 1rem;
    }

    .form-group {
      margin-bottom: 1.5rem;
    }

    .form-group label {
      display: block;
      margin-bottom: 0.5rem;
      font-weight: 500;
      color: #333;
    }

    .w-full {
      width: 100%;
    }

    .form-actions {
      display: flex;
      justify-content: flex-end;
      gap: 1rem;
      margin-top: 2rem;
      padding-top: 1rem;
      border-top: 1px solid #e5e7eb;
    }
  `]
})
export class ContractFormComponent implements OnInit {
  @Input() contract: Contract | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  isEditMode = false;
  contractData: Contract = {
    contractNumber: '',
    name: '',
    accountId: '',
    startDate: new Date().toISOString().split('T')[0],
    endDate: new Date().toISOString().split('T')[0],
    status: 'Draft',
    currency: 'USD',
    autoRenew: false
  };

  statusOptions = CONTRACT_STATUSES.map(status => ({
    label: status,
    value: status
  }));

  contractTypeOptions = CONTRACT_TYPES.map(type => ({
    label: type,
    value: type
  }));

  billingFrequencyOptions = BILLING_FREQUENCIES.map(freq => ({
    label: freq,
    value: freq
  }));

  constructor(
    private contractService: ContractService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    if (this.contract && this.contract.id) {
      this.isEditMode = true;
      this.contractData = { ...this.contract };
    }
  }

  onSubmit(): void {
    if (!this.contractData.contractNumber || !this.contractData.name || !this.contractData.accountId) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation Error',
        detail: 'Please fill in all required fields'
      });
      return;
    }

    if (this.isEditMode && this.contract?.id) {
      this.contractService.updateContract(this.contract.id, this.contractData).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Contract updated successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update contract'
          });
        }
      });
    } else {
      this.contractService.createContract(this.contractData).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Contract created successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create contract'
          });
        }
      });
    }
  }

  onCancel(): void {
    this.cancelled.emit();
  }
}


