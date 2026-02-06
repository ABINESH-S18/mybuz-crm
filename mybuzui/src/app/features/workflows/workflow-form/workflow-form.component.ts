import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormArray } from '@angular/forms';
import { Workflow, WorkflowCreateRequest, WorkflowRule, ENTITY_TYPES, TRIGGER_TYPES, WORKFLOW_STATUSES, ACTION_TYPES, CONDITION_OPERATORS } from '../../../core/models/workflow.model';
import { WorkflowService } from '../../../core/services/workflow.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { CheckboxModule } from 'primeng/checkbox';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { TableModule } from 'primeng/table';
import { AccordionModule } from 'primeng/accordion';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-workflow-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    CheckboxModule,
    ToastModule,
    TableModule,
    AccordionModule
  ],
  providers: [MessageService],
  templateUrl: './workflow-form.component.html',
  styleUrls: ['./workflow-form.component.scss']
})
export class WorkflowFormComponent implements OnInit {
  @Input() workflow: Workflow | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  workflowForm: FormGroup;
  loading = false;

  entityTypeOptions = ENTITY_TYPES.map(type => ({ label: type, value: type }));
  triggerTypeOptions = TRIGGER_TYPES.map(type => ({ label: type, value: type }));
  statusOptions = WORKFLOW_STATUSES.map(status => ({ label: status, value: status }));
  actionTypeOptions = ACTION_TYPES.map(type => ({ label: type, value: type }));
  conditionOperatorOptions = CONDITION_OPERATORS;

  constructor(
    private fb: FormBuilder,
    private workflowService: WorkflowService,
    private messageService: MessageService
  ) {
    this.workflowForm = this.fb.group({
      name: ['', [Validators.required]],
      description: [''],
      entityType: ['', [Validators.required]],
      triggerType: ['', [Validators.required]],
      triggerField: [''],
      triggerValue: [''],
      status: ['Draft'],
      isActive: [true],
      rules: this.fb.array([])
    });
  }

  get rulesArray(): FormArray {
    return this.workflowForm.get('rules') as FormArray;
  }

  ngOnInit(): void {
    if (this.workflow) {
      this.workflowForm.patchValue({
        name: this.workflow.name,
        description: this.workflow.description,
        entityType: this.workflow.entityType,
        triggerType: this.workflow.triggerType,
        triggerField: this.workflow.triggerField,
        triggerValue: this.workflow.triggerValue,
        status: this.workflow.status || 'Draft',
        isActive: this.workflow.isActive !== false
      });

      if (this.workflow.rules && this.workflow.rules.length > 0) {
        this.workflow.rules.forEach(rule => {
          this.addRule(rule);
        });
      }
    } else {
      this.addRule();
    }
  }

  addRule(rule?: WorkflowRule): void {
    const ruleForm = this.fb.group({
      actionType: [rule?.actionType || '', [Validators.required]],
      actionConfig: [rule?.actionConfig || ''],
      conditionField: [rule?.conditionField || ''],
      conditionOperator: [rule?.conditionOperator || ''],
      conditionValue: [rule?.conditionValue || ''],
      sortOrder: [rule?.sortOrder || 0],
      isActive: [rule?.isActive !== false]
    });
    this.rulesArray.push(ruleForm);
  }

  removeRule(index: number): void {
    this.rulesArray.removeAt(index);
  }

  onSubmit(): void {
    if (this.workflowForm.valid) {
      this.loading = true;
      const formValue = this.workflowForm.value;
      const workflowData: WorkflowCreateRequest = {
        name: formValue.name,
        description: formValue.description,
        entityType: formValue.entityType,
        triggerType: formValue.triggerType,
        triggerField: formValue.triggerField,
        triggerValue: formValue.triggerValue,
        status: formValue.status,
        isActive: formValue.isActive,
        rules: formValue.rules.map((rule: any) => ({
          actionType: rule.actionType,
          actionConfig: rule.actionConfig,
          conditionField: rule.conditionField,
          conditionOperator: rule.conditionOperator,
          conditionValue: rule.conditionValue,
          sortOrder: rule.sortOrder || 0,
          isActive: rule.isActive !== false
        }))
      };

      if (this.workflow?.id) {
        this.workflowService.updateWorkflow(this.workflow.id, workflowData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Workflow updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update workflow'
            });
          }
        });
      } else {
        this.workflowService.createWorkflow(workflowData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Workflow created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create workflow'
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
