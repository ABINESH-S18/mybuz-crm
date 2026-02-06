import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CommissionPlan, CommissionTier, COMMISSION_PLAN_TYPES, QUOTA_PERIODS } from '../../../core/models/commission.model';
import { CommissionService } from '../../../core/services/commission.service';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { InputNumberModule } from 'primeng/inputnumber';
import { DatePickerModule } from 'primeng/datepicker';
import { TableModule } from 'primeng/table';
import { CheckboxModule } from 'primeng/checkbox';
import { DialogModule } from 'primeng/dialog';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-commission-plan-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    InputNumberModule,
    DatePickerModule,
    TableModule,
    CheckboxModule,
    DialogModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './commission-plan-form.component.html',
  styleUrls: ['./commission-plan-form.component.scss']
})
export class CommissionPlanFormComponent implements OnInit {
  @Input() plan: CommissionPlan | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  planForm: Partial<CommissionPlan> = {};
  tiers: CommissionTier[] = [];
  showTierDialog = false;
  selectedTier: CommissionTier | null = null;
  tierForm: Partial<CommissionTier> = {};

  planTypeOptions = COMMISSION_PLAN_TYPES.map(t => ({ label: t, value: t }));
  quotaPeriodOptions = QUOTA_PERIODS.map(p => ({ label: p, value: p }));

  validFrom: Date | null = null;
  validTo: Date | null = null;

  constructor(
    private commissionService: CommissionService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    if (this.plan) {
      this.planForm = { ...this.plan };
      this.tiers = this.plan.tiers || [];
      if (this.plan.validFrom) this.validFrom = new Date(this.plan.validFrom);
      if (this.plan.validTo) this.validTo = new Date(this.plan.validTo);
    } else {
      this.planForm = {
        isActive: true,
        planType: 'Percentage'
      };
    }
  }

  onPlanTypeChange(): void {
    // Clear irrelevant fields when plan type changes
    if (this.planForm.planType !== 'Fixed') {
      this.planForm.fixedAmount = undefined;
    }
    if (this.planForm.planType !== 'Percentage') {
      this.planForm.baseCommissionRate = undefined;
    }
    if (this.planForm.planType !== 'Tiered') {
      this.tiers = [];
    }
    if (this.planForm.planType !== 'Quota-Based') {
      this.planForm.quotaAmount = undefined;
      this.planForm.quotaPeriod = undefined;
    }
  }

  addTier(): void {
    this.selectedTier = null;
    this.tierForm = {
      tierNumber: this.tiers.length + 1,
      commissionRate: 0
    };
    this.showTierDialog = true;
  }

  editTier(tier: CommissionTier, index: number): void {
    this.selectedTier = tier;
    this.tierForm = { ...tier };
    this.showTierDialog = true;
  }

  saveTier(): void {
    if (!this.tierForm.commissionRate || !this.tierForm.tierNumber) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    if (this.selectedTier) {
      // Update existing tier
      const index = this.tiers.findIndex(t => t.id === this.selectedTier?.id);
      if (index >= 0) {
        this.tiers[index] = { ...this.tierForm as CommissionTier };
      }
    } else {
      // Add new tier
      this.tiers.push({ ...this.tierForm as CommissionTier });
      // Reorder tiers
      this.tiers.sort((a, b) => (a.tierNumber || 0) - (b.tierNumber || 0));
    }

    this.showTierDialog = false;
    this.resetTierForm();
  }

  removeTier(index: number): void {
    this.tiers.splice(index, 1);
    // Renumber tiers
    this.tiers.forEach((tier, i) => {
      tier.tierNumber = i + 1;
    });
  }

  resetTierForm(): void {
    this.selectedTier = null;
    this.tierForm = {};
  }

  save(): void {
    if (!this.planForm.name || !this.planForm.planType) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    if (this.planForm.planType === 'Tiered' && this.tiers.length === 0) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Tiered plans require at least one tier'
      });
      return;
    }

    const planToSave: CommissionPlan = {
      ...this.planForm,
      validFrom: this.validFrom ? this.validFrom.toISOString().split('T')[0] : undefined,
      validTo: this.validTo ? this.validTo.toISOString().split('T')[0] : undefined,
      tiers: this.planForm.planType === 'Tiered' ? this.tiers : undefined
    } as CommissionPlan;

    if (this.plan?.id) {
      this.commissionService.updatePlan(this.plan.id, planToSave).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Commission plan updated successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update commission plan'
          });
        }
      });
    } else {
      this.commissionService.createPlan(planToSave).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Commission plan created successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create commission plan'
          });
        }
      });
    }
  }

  cancel(): void {
    this.cancelled.emit();
  }
}


