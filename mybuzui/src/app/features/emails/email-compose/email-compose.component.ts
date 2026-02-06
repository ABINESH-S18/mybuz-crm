import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Email, EmailCreateRequest, EMAIL_PRIORITIES, EmailTemplate } from '../../../core/models/email.model';
import { EmailService } from '../../../core/services/email.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';
import { FormsModule } from '@angular/forms';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-email-compose',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    FormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    ToastModule,
    DialogModule
  ],
  providers: [MessageService],
  templateUrl: './email-compose.component.html',
  styleUrls: ['./email-compose.component.scss']
})
export class EmailComposeComponent implements OnInit {
  @Input() email: Email | null = null;
  @Input() replyTo: Email | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() sent = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  emailForm: FormGroup;
  sending = false;
  templates: EmailTemplate[] = [];
  templateOptions: any[] = [];
  selectedTemplateId: string | null = null;
  showVariableDialog = false;
  templateVariables: Record<string, string> = {};

  get templateVariableKeys(): string[] {
    return Object.keys(this.templateVariables || {});
  }

  priorityOptions = EMAIL_PRIORITIES.map(priority => ({ label: priority, value: priority }));

  constructor(
    private fb: FormBuilder,
    private emailService: EmailService,
    private messageService: MessageService
  ) {
    this.emailForm = this.fb.group({
      toAddresses: ['', [Validators.required, Validators.minLength(1)]],
      ccAddresses: [''],
      bccAddresses: [''],
      subject: ['', [Validators.required]],
      body: ['', [Validators.required]],
      priority: ['Normal']
    });
  }

  ngOnInit(): void {
    this.loadTemplates();

    if (this.replyTo) {
      const replySubject = this.replyTo.subject.startsWith('Re:')
        ? this.replyTo.subject
        : 'Re: ' + this.replyTo.subject;
      this.emailForm.patchValue({
        toAddresses: this.arrayToCsv([this.replyTo.fromAddress]),
        subject: replySubject,
        body: `\n\n--- Original Message ---\nFrom: ${this.replyTo.fromAddress}\nDate: ${this.replyTo.sentDate || this.replyTo.receivedDate}\n\n${this.replyTo.body || ''}`
      });
    } else if (this.email) {
      this.emailForm.patchValue({
        toAddresses: this.arrayToCsv(this.email.toAddresses || []),
        ccAddresses: this.arrayToCsv(this.email.ccAddresses || []),
        bccAddresses: this.arrayToCsv(this.email.bccAddresses || []),
        subject: this.email.subject,
        body: this.email.body,
        priority: this.email.priority || 'Normal'
      });
    }
  }

  onSubmit(): void {
    if (this.emailForm.valid) {
      this.sending = true;
      const emailData: EmailCreateRequest = { ...this.emailForm.value };
      emailData.toAddresses = this.csvToArray(this.emailForm.value.toAddresses);
      emailData.ccAddresses = this.csvToArray(this.emailForm.value.ccAddresses);
      emailData.bccAddresses = this.csvToArray(this.emailForm.value.bccAddresses);

      if (this.replyTo?.id) {
        emailData.parentEmailId = this.replyTo.id;
      }

      if (this.email?.id) {
        this.emailService.updateEmail(this.email.id, emailData).subscribe({
          next: () => {
            this.sending = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Email sent successfully'
            });
            this.sent.emit();
          },
          error: () => {
            this.sending = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to send email'
            });
          }
        });
      } else {
        this.emailService.sendEmail(emailData).subscribe({
          next: () => {
            this.sending = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Email sent successfully'
            });
            this.sent.emit();
          },
          error: () => {
            this.sending = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to send email'
            });
          }
        });
      }
    }
  }

  saveDraft(): void {
    if (this.emailForm.valid) {
      const emailData: EmailCreateRequest = { ...this.emailForm.value };
      emailData.toAddresses = this.csvToArray(this.emailForm.value.toAddresses);
      emailData.ccAddresses = this.csvToArray(this.emailForm.value.ccAddresses);
      emailData.bccAddresses = this.csvToArray(this.emailForm.value.bccAddresses);

      if (this.email?.id) {
        this.emailService.updateEmail(this.email.id, emailData).subscribe({
          next: () => {
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Draft saved successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to save draft'
            });
          }
        });
      } else {
        this.emailService.createEmail(emailData).subscribe({
          next: () => {
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Draft saved successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to save draft'
            });
          }
        });
      }
    }
  }

  onCancel(): void {
    this.cancelled.emit();
  }

  loadTemplates(): void {
    this.emailService.getActiveTemplates().subscribe({
      next: (templates) => {
        this.templates = templates;
        this.templateOptions = templates.map(t => ({
          label: t.name,
          value: t.id,
          ...t
        }));
      },
      error: () => {
        // Templates optional; ignore errors
      }
    });
  }

  onTemplateSelected(): void {
    // placeholder for selection handling
  }

  applyTemplate(): void {
    if (!this.selectedTemplateId) return;

    const template = this.templates.find(t => t.id === this.selectedTemplateId);
    if (!template) return;

    const variables = this.extractVariables(template);

    if (variables.length > 0) {
      this.templateVariables = {};
      variables.forEach(v => {
        this.templateVariables[v] = '';
      });
      this.showVariableDialog = true;
    } else {
      this.applyTemplateWithVariables({});
    }
  }

  applyTemplateWithVariables(variables: Record<string, string>): void {
    if (!this.selectedTemplateId) return;

    this.emailService.applyTemplate(this.selectedTemplateId, variables).subscribe({
      next: (result) => {
        this.emailForm.patchValue({
          subject: result.subject || '',
          body: result.body || ''
        });
        this.showVariableDialog = false;
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Template applied successfully'
        });
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to apply template'
        });
      }
    });
  }

  extractVariables(template: EmailTemplate): string[] {
    const variables: string[] = [];
    const pattern = /\{\{([^}]+)\}\}/g;

    if (template.subject) {
      let match;
      while ((match = pattern.exec(template.subject)) !== null) {
        const varName = match[1].trim();
        if (!variables.includes(varName)) variables.push(varName);
      }
    }

    if (template.body) {
      pattern.lastIndex = 0;
      let match;
      while ((match = pattern.exec(template.body)) !== null) {
        const varName = match[1].trim();
        if (!variables.includes(varName)) variables.push(varName);
      }
    }

    return variables;
  }

  private csvToArray(value: string | string[] | null | undefined): string[] {
    if (Array.isArray(value)) return value;
    if (!value) return [];
    return value
      .split(',')
      .map(v => v.trim())
      .filter(v => v.length > 0);
  }

  private arrayToCsv(values: string[]): string {
    return (values || []).join(', ');
  }

  onVariableDialogSubmit(): void {
    this.applyTemplateWithVariables(this.templateVariables);
  }
}
