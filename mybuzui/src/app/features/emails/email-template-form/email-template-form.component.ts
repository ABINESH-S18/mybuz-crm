import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EmailService } from '../../../core/services/email.service';
import { EmailTemplate, EmailTemplateCreateRequest, EMAIL_TEMPLATE_CATEGORIES } from '../../../core/models/email.model';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { CheckboxModule } from 'primeng/checkbox';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { CardModule } from 'primeng/card';
import { TabsModule } from 'primeng/tabs';
import { TagModule } from 'primeng/tag';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-email-template-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    CheckboxModule,
    ToastModule,
    CardModule,
    TabsModule,
    TagModule
  ],
  providers: [MessageService],
  templateUrl: './email-template-form.component.html',
  styleUrls: ['./email-template-form.component.scss']
})
export class EmailTemplateFormComponent implements OnInit {
  @Input() template: EmailTemplate | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  isEditMode = false;
  templateData: EmailTemplate = {
    name: '',
    subject: '',
    body: '',
    category: '',
    description: '',
    isActive: true,
    language: 'en',
    relatedModule: ''
  };

  categoryOptions = EMAIL_TEMPLATE_CATEGORIES.map(c => ({ label: c, value: c }));
  moduleOptions = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Activity', 'Product', 'Quote', 'Invoice'].map(m => ({ label: m, value: m }));
  languageOptions = [
    { label: 'English', value: 'en' },
    { label: 'Spanish', value: 'es' },
    { label: 'French', value: 'fr' },
    { label: 'German', value: 'de' }
  ];

  constructor(
    private emailService: EmailService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    if (this.template && this.template.id) {
      this.isEditMode = true;
      this.templateData = { ...this.template } as EmailTemplate;
    }
  }

  onSubmit(): void {
    if (!this.templateData.name) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation Error',
        detail: 'Template name is required'
      });
      return;
    }

    if (this.isEditMode && this.template?.id) {
      this.emailService.updateTemplate(this.template.id, this.templateData).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Template updated successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update template'
          });
        }
      });
    } else {
      const createRequest: EmailTemplateCreateRequest = {
        name: this.templateData.name,
        subject: this.templateData.subject,
        body: this.templateData.body,
        category: this.templateData.category,
        description: this.templateData.description,
        isActive: this.templateData.isActive ?? true,
        language: this.templateData.language,
        relatedModule: this.templateData.relatedModule
      };

      this.emailService.createTemplate(createRequest).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Template created successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create template'
          });
        }
      });
    }
  }

  onCancel(): void {
    this.cancelled.emit();
  }
}
