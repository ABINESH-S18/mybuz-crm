import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SlaDefinition, SlaEscalationRule, ENTITY_TYPES, PRIORITIES, ESCALATION_TYPES } from '../../../core/models/sla.model';
import { SlaService } from '../../../core/services/sla.service';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { InputNumberModule } from 'primeng/inputnumber';
import { CheckboxModule } from 'primeng/checkbox';
import { TableModule } from 'primeng/table';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';

@Component({
  selector: 'app-sla-definition-form',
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
    TableModule,
    ToastModule,
    DialogModule
  ],
  providers: [MessageService],
  templateUrl: './sla-definition-form.component.html',
  styleUrls: ['./sla-definition-form.component.scss']
})
export class SlaDefinitionFormComponent implements OnInit {
  @Input() definition: SlaDefinition | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  definitionForm: Partial<SlaDefinition> = {};
  escalationRules: SlaEscalationRule[] = [];
  showEscalationDialog = false;
  selectedRule: SlaEscalationRule | null = null;
  ruleForm: Partial<SlaEscalationRule> = {};

  entityTypeOptions = ENTITY_TYPES.map(t => ({ label: t, value: t }));
  priorityOptions = PRIORITIES.map(p => ({ label: p, value: p }));
  escalationTypeOptions = ESCALATION_TYPES.map(t => ({ label: t, value: t }));

  constructor(
    private slaService: SlaService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    if (this.definition) {
      this.definitionForm = { ...this.definition };
      this.escalationRules = this.definition.escalationRules || [];
    } else {
      this.definitionForm = {
        isActive: true,
        businessHoursOnly: false,
        entityType: 'Case'
      };
      this.escalationRules = [];
    }
  }

  addEscalationRule(): void {
    this.selectedRule = null;
    this.ruleForm = {
      escalationLevel: 1,
      triggerTimeMinutes: 0,
      escalationType: 'Notification',
      isActive: true
    };
    this.showEscalationDialog = true;
  }

  editEscalationRule(rule: SlaEscalationRule): void {
    this.selectedRule = rule;
    this.ruleForm = { ...rule };
    this.showEscalationDialog = true;
  }

  saveEscalationRule(): void {
    if (!this.ruleForm.escalationLevel || !this.ruleForm.triggerTimeMinutes || !this.ruleForm.escalationType) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    if (this.selectedRule) {
      const index = this.escalationRules.findIndex(r => r.id === this.selectedRule!.id);
      if (index >= 0) {
        this.escalationRules[index] = { ...this.ruleForm } as SlaEscalationRule;
      }
    } else {
      this.escalationRules.push({ ...this.ruleForm } as SlaEscalationRule);
    }

    this.showEscalationDialog = false;
    this.resetRuleForm();
  }

  removeEscalationRule(rule: SlaEscalationRule): void {
    this.escalationRules = this.escalationRules.filter(r => r.id !== rule.id);
  }

  resetRuleForm(): void {
    this.selectedRule = null;
    this.ruleForm = {};
  }

  save(): void {
    if (!this.definitionForm.name || !this.definitionForm.entityType || 
        !this.definitionForm.firstResponseTimeMinutes || !this.definitionForm.resolutionTimeMinutes) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    const definitionToSave: SlaDefinition = {
      ...this.definitionForm,
      escalationRules: this.escalationRules
    } as SlaDefinition;

    if (this.definition?.id) {
      this.slaService.updateSlaDefinition(this.definition.id, definitionToSave).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'SLA definition updated successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update SLA definition'
          });
        }
      });
    } else {
      this.slaService.createSlaDefinition(definitionToSave).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'SLA definition created successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create SLA definition'
          });
        }
      });
    }
  }

  cancel(): void {
    this.cancelled.emit();
  }
}


