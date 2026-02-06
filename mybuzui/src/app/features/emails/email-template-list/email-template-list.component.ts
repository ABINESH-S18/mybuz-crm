import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { EmailService } from '../../../core/services/email.service';
import { EmailTemplate, EMAIL_TEMPLATE_CATEGORIES } from '../../../core/models/email.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { EmailTemplateFormComponent } from '../email-template-form/email-template-form.component';

@Component({
  selector: 'app-email-template-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    TableModule,
    CardModule,
    ButtonModule,
    InputTextModule,
    SelectModule,
    ToastModule,
    DialogModule,
    ConfirmDialogModule,
    TagModule,
    TooltipModule,
    EmailTemplateFormComponent
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './email-template-list.component.html',
  styleUrls: ['./email-template-list.component.scss']
})
export class EmailTemplateListComponent implements OnInit {
  templates: EmailTemplate[] = [];
  loading = false;
  searchTerm = '';
  selectedCategory: string | null = null;
  categoryOptions = EMAIL_TEMPLATE_CATEGORIES.map(c => ({ label: c, value: c }));
  showCreateDialog = false;
  showPreviewDialog = false;
  isEditMode = false;
  selectedTemplate: EmailTemplate | null = null;
  previewTemplateData: EmailTemplate | null = null;

  constructor(
    private emailService: EmailService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadTemplates();
  }

  loadTemplates(): void {
    this.loading = true;
    this.emailService.getAllTemplates(this.searchTerm || undefined, this.selectedCategory || undefined).subscribe({
      next: (templates) => {
        this.templates = templates;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load templates'
        });
      }
    });
  }

  onSearch(): void {
    this.loadTemplates();
  }

  onCategoryFilter(): void {
    this.loadTemplates();
  }

  editTemplate(template: EmailTemplate): void {
    this.selectedTemplate = { ...template };
    this.isEditMode = true;
    this.showCreateDialog = true;
  }

  openPreview(template: EmailTemplate): void {
    this.previewTemplateData = template;
    this.showPreviewDialog = true;
  }

  deleteTemplate(template: EmailTemplate): void {
    if (template.isSystem) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'System templates cannot be deleted'
      });
      return;
    }

    this.confirmationService.confirm({
      message: `Are you sure you want to delete template "${template.name}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        if (template.id) {
          this.emailService.deleteTemplate(template.id).subscribe({
            next: () => {
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: 'Template deleted successfully'
              });
              this.loadTemplates();
            },
            error: () => {
              this.messageService.add({
                severity: 'error',
                summary: 'Error',
                detail: 'Failed to delete template'
              });
            }
          });
        }
      }
    });
  }

  onTemplateSaved(): void {
    this.showCreateDialog = false;
    this.selectedTemplate = null;
    this.isEditMode = false;
    this.loadTemplates();
  }
}
