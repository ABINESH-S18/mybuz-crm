import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { EmailService } from '../../../core/services/email.service';
import { Email, EMAIL_STATUSES, EMAIL_PRIORITIES } from '../../../core/models/email.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { TabsModule } from 'primeng/tabs';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { EmailComposeComponent } from '../email-compose/email-compose.component';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { CheckboxModule } from 'primeng/checkbox';

@Component({
  selector: 'app-email-list',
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
    TabsModule,
    ToastModule,
    DialogModule,
    ConfirmDialogModule,
    EmailComposeComponent,
    TagModule,
    TooltipModule,
    CheckboxModule
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './email-list.component.html',
  styleUrls: ['./email-list.component.scss']
})
export class EmailListComponent implements OnInit {
  inboxEmails: Email[] = [];
  sentEmails: Email[] = [];
  draftEmails: Email[] = [];
  starredEmails: Email[] = [];
  emails: Email[] = [];
  loading = false;
  searchTerm = '';
  selectedStatus: string | null = null;
  activeTabIndex = 0;
  showComposeDialog = false;
  showViewDialog = false;
  editingEmail: Email | null = null;
  replyingTo: Email | null = null;
  viewingEmail: Email | null = null;

  statusOptions = EMAIL_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private emailService: EmailService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadEmails();
  }

  loadEmails(): void {
    this.loading = true;
    this.emailService.getAllEmails().subscribe({
      next: (emails) => {
        this.emails = emails;
        this.inboxEmails = emails.filter(e => e.emailType === 'Inbound' || e.status === 'Received');
        this.sentEmails = emails.filter(e => e.emailType === 'Outbound' && e.status === 'Sent');
        this.draftEmails = emails.filter(e => e.status === 'Draft');
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load emails'
        });
      }
    });
    
    this.emailService.getStarredEmails().subscribe({
      next: (emails) => {
        this.starredEmails = emails;
      }
    });
  }

  onTabChange(): void {
    this.loadEmails();
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.emailService.getAllEmails(this.searchTerm).subscribe({
        next: (emails) => {
          this.emails = emails;
          this.inboxEmails = emails.filter(e => e.emailType === 'Inbound' || e.status === 'Received');
          this.sentEmails = emails.filter(e => e.emailType === 'Outbound' && e.status === 'Sent');
          this.draftEmails = emails.filter(e => e.status === 'Draft');
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  onStatusFilter(): void {
    this.loading = true;
    this.emailService.getAllEmails(undefined, this.selectedStatus || undefined).subscribe({
      next: (emails) => {
        this.emails = emails;
        this.inboxEmails = emails.filter(e => e.emailType === 'Inbound' || e.status === 'Received');
        this.sentEmails = emails.filter(e => e.emailType === 'Outbound' && e.status === 'Sent');
        this.draftEmails = emails.filter(e => e.status === 'Draft');
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  viewEmail(email: Email): void {
    this.viewingEmail = email;
    this.showViewDialog = true;
    if (!email.isRead && email.id) {
      this.markAsRead(email);
    }
  }

  editEmail(email: Email): void {
    this.editingEmail = email;
    this.showComposeDialog = true;
  }

  replyToEmail(email: Email): void {
    this.replyingTo = email;
    this.showViewDialog = false;
    this.showComposeDialog = true;
  }

  markAsRead(email: Email): void {
    if (email.id) {
      this.emailService.markAsRead(email.id).subscribe({
        next: () => {
          email.isRead = true;
          this.loadEmails();
        },
        error: () => {
          // Silent fail
        }
      });
    }
  }

  toggleStar(email: Email): void {
    if (email.id) {
      this.emailService.toggleStar(email.id).subscribe({
        next: () => {
          email.isStarred = !email.isStarred;
          this.loadEmails();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update star status'
          });
        }
      });
    }
  }

  confirmDelete(email: Email): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete this email?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteEmail(email);
      }
    });
  }

  deleteEmail(email: Email): void {
    if (email.id) {
      this.emailService.deleteEmail(email.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Email deleted successfully'
          });
          this.loadEmails();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete email'
          });
        }
      });
    }
  }

  onEmailSaved(): void {
    this.showComposeDialog = false;
    this.loadEmails();
  }

  onEmailSent(): void {
    this.showComposeDialog = false;
    this.messageService.add({
      severity: 'success',
      summary: 'Success',
      detail: 'Email sent successfully'
    });
    this.loadEmails();
  }

  resetCompose(): void {
    this.editingEmail = null;
    this.replyingTo = null;
  }
}
