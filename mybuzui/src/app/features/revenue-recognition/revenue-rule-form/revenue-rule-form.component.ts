import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RevenueRecognitionRule, RECOGNITION_TYPES, ENTITY_TYPES_REVENUE } from '../../../core/models/revenue-recognition.model';
import { RevenueRecognitionService } from '../../../core/services/revenue-recognition.service';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { InputNumberModule } from 'primeng/inputnumber';
import { CheckboxModule } from 'primeng/checkbox';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-revenue-rule-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    InputNumberModule,
    CheckboxModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './revenue-rule-form.component.html',
  styleUrls: ['./revenue-rule-form.component.scss']
})
export class RevenueRuleFormComponent implements OnInit {
  @Input() rule: RevenueRecognitionRule | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  ruleForm: Partial<RevenueRecognitionRule> = {};

  recognitionTypeOptions = RECOGNITION_TYPES.map(t => ({ label: t, value: t }));
  entityTypeOptions = ENTITY_TYPES_REVENUE.map(t => ({ label: t, value: t }));

  constructor(
    private revenueService: RevenueRecognitionService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    if (this.rule) {
      this.ruleForm = { ...this.rule };
    } else {
      this.ruleForm = {
        isActive: true,
        recognitionType: 'Time-Based',
        entityType: 'Order'
      };
    }
  }

  onRecognitionTypeChange(): void {
    // Clear irrelevant fields when type changes
    if (this.ruleForm.recognitionType !== 'Time-Based') {
      this.ruleForm.recognitionPeriodMonths = undefined;
    }
    if (this.ruleForm.recognitionType !== 'Percentage-Based') {
      this.ruleForm.recognitionPercentage = undefined;
    }
    if (this.ruleForm.recognitionType !== 'Milestone-Based') {
      this.ruleForm.milestoneCount = undefined;
    }
  }

  save(): void {
    if (!this.ruleForm.name || !this.ruleForm.recognitionType || !this.ruleForm.entityType) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    if (this.rule?.id) {
      this.revenueService.updateRule(this.rule.id, this.ruleForm).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Revenue recognition rule updated successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update revenue recognition rule'
          });
        }
      });
    } else {
      this.revenueService.createRule(this.ruleForm as RevenueRecognitionRule).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Revenue recognition rule created successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create revenue recognition rule'
          });
        }
      });
    }
  }

  cancel(): void {
    this.cancelled.emit();
  }
}


