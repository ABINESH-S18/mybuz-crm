import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ValidationService } from '../../../core/services/validation.service';
import { ValidationRule, RuleType, ValidationTrigger } from '../../../core/models/validation.model';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { InputNumberModule } from 'primeng/inputnumber';
import { SelectModule } from 'primeng/select';
import { CheckboxModule } from 'primeng/checkbox';
import { TagModule } from 'primeng/tag';

@Component({
  selector: 'app-validation-rule-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ToastModule,
    TableModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    InputNumberModule,
    SelectModule,
    CheckboxModule,
    TagModule
  ],
  providers: [MessageService],
  templateUrl: './validation-rule-list.component.html',
  styleUrls: ['./validation-rule-list.component.scss']
})
export class ValidationRuleListComponent implements OnInit {
  rules: ValidationRule[] = [];
  loading = false;
  selectedEntityType: string = 'Account';
  entityTypes: string[] = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice', 'Campaign'];

  displayDialog = false;
  selectedRule?: ValidationRule;
  ruleTypes = Object.values(RuleType);
  validationTriggers = Object.values(ValidationTrigger);

  constructor(
    private validationService: ValidationService,
    private messageService: MessageService
  ) { }

  ngOnInit(): void {
    setTimeout(() => {
      this.loadRules();
    }, 0);
  }

  loadRules(): void {
    this.loading = true;
    console.log('Fetching rules for entity:', this.selectedEntityType);
    this.validationService.getRulesByEntityType(this.selectedEntityType).subscribe({
      next: (rules) => {
        console.log('Rules received:', rules);
        this.rules = rules;
        this.loading = false;
      },
      error: (err) => {
        console.error('Failed to load validation rules:', err);
        this.loading = false;

        let detailMsg = 'Failed to load validation rules';
        if (err.error && typeof err.error === 'object') {
          if (err.error.message) {
            detailMsg = err.error.message;
          }
        } else if (err.status === 0) {
          detailMsg = 'Unable to connect to server';
        }

        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: detailMsg
        });
      }
    });
  }

  onEntityTypeChange(): void {
    // Use setTimeout to defer the loading to the next tick
    // This prevents ExpressionChangedAfterItHasBeenCheckedError
    setTimeout(() => {
      this.loadRules();
    }, 0);
  }

  createRule(): void {
    this.selectedRule = {
      ruleName: '',
      entityType: this.selectedEntityType,
      ruleType: RuleType.REQUIRED,
      ruleExpression: '',
      validationTrigger: ValidationTrigger.ON_SAVE,
      priority: 0,
      isActive: true,
      isBlocking: true
    };
    this.displayDialog = true;
  }

  editRule(rule: ValidationRule): void {
    this.selectedRule = { ...rule };
    this.displayDialog = true;
  }

  deleteRule(rule: ValidationRule): void {
    if (!rule.id) return;

    if (confirm(`Are you sure you want to delete the validation rule "${rule.ruleName}"?`)) {
      this.validationService.deleteRule(rule.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Validation rule deleted'
          });
          this.loadRules();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete validation rule'
          });
        }
      });
    }
  }

  saveRule(): void {
    if (!this.selectedRule) return;

    const rule = { ...this.selectedRule };

    if (rule.id) {
      this.validationService.updateRule(rule.id, rule).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Validation rule updated'
          });
          this.displayDialog = false;
          this.loadRules();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update validation rule'
          });
        }
      });
    } else {
      this.validationService.createRule(rule).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Validation rule created'
          });
          this.displayDialog = false;
          this.loadRules();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create validation rule'
          });
        }
      });
    }
  }

  getRuleTypeLabel(type: RuleType): string {
    return type.replace(/_/g, ' ').toLowerCase()
      .replace(/\b\w/g, l => l.toUpperCase());
  }

  getRuleExpressionPlaceholder(type: RuleType): string {
    const placeholders: { [key: string]: string } = {
      'REQUIRED': 'Not applicable',
      'MIN_LENGTH': 'Minimum length (e.g., 5)',
      'MAX_LENGTH': 'Maximum length (e.g., 100)',
      'MIN_VALUE': 'Minimum value (e.g., 0)',
      'MAX_VALUE': 'Maximum value (e.g., 1000)',
      'PATTERN': 'Regex pattern (e.g., ^[A-Za-z]+$)',
      'CUSTOM_EXPRESSION': 'MVEL expression (e.g., field1 > 0 && field2 != null)',
      'CROSS_FIELD': 'MVEL expression using multiple fields',
      'UNIQUE': 'Not applicable',
      'DEPENDENCY': 'MVEL expression for dependency check'
    };
    return placeholders[type] || 'Enter expression';
  }
}


