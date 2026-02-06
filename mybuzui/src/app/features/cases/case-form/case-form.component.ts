import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Case, CaseCreateRequest, CASE_STATUSES, CASE_PRIORITIES, CASE_TYPES } from '../../../core/models/case.model';
import { CaseService } from '../../../core/services/case.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-case-form',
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
  templateUrl: './case-form.component.html',
  styleUrls: ['./case-form.component.scss']
})
export class CaseFormComponent implements OnInit {
  @Input() case: Case | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  caseForm: FormGroup;
  loading = false;

  statusOptions = CASE_STATUSES.map(status => ({ label: status, value: status }));
  priorityOptions = CASE_PRIORITIES.map(priority => ({ label: priority, value: priority }));
  typeOptions = CASE_TYPES.map(type => ({ label: type, value: type }));

  constructor(
    private fb: FormBuilder,
    private caseService: CaseService,
    private messageService: MessageService
  ) {
    this.caseForm = this.fb.group({
      subject: ['', [Validators.required]],
      description: [''],
      status: ['New'],
      priority: ['P3'],
      type: [''],
      accountId: [''],
      contactId: [''],
      resolution: [''],
      workLog: ['']
    });
  }

  ngOnInit(): void {
    if (this.case) {
      this.caseForm.patchValue(this.case);
    }
  }

  onSubmit(): void {
    if (this.caseForm.valid) {
      this.loading = true;
      const caseData: CaseCreateRequest = { ...this.caseForm.value };

      Object.keys(caseData).forEach(key => {
        if ((caseData as any)[key] === '') {
          delete (caseData as any)[key];
        }
      });

      if (this.case?.id) {
        this.caseService.updateCase(this.case.id, caseData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Case updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update case'
            });
          }
        });
      } else {
        this.caseService.createCase(caseData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Case created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create case'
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
