import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ContactService } from '../../../core/services/contact.service';
import { Contact } from '../../../core/models/contact.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { ContactFormComponent } from '../contact-form/contact-form.component';
import { TooltipModule } from 'primeng/tooltip';

@Component({
  selector: 'app-contact-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    TableModule,
    CardModule,
    ButtonModule,
    InputTextModule,
    ToastModule,
    DialogModule,
    ConfirmDialogModule,
    ContactFormComponent,
    TooltipModule
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './contact-list.component.html',
  styleUrls: ['./contact-list.component.scss']
})
export class ContactListComponent implements OnInit {
  contacts: Contact[] = [];
  loading = false;
  searchTerm = '';
  showCreateDialog = false;
  selectedContact: Contact | null = null;

  constructor(
    private contactService: ContactService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadContacts();
  }

  loadContacts(): void {
    this.loading = true;
    this.contactService.getAllContacts().subscribe({
      next: (contacts) => {
        this.contacts = contacts;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load contacts'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.contactService.getAllContacts(this.searchTerm).subscribe({
        next: (contacts) => {
          this.contacts = contacts;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  editContact(contact: Contact): void {
    this.selectedContact = contact;
    this.showCreateDialog = true;
  }

  confirmDelete(contact: Contact): void {
    const fullName = contact.fullName || `${contact.firstName} ${contact.lastName}`;
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${fullName}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteContact(contact);
      }
    });
  }

  deleteContact(contact: Contact): void {
    if (contact.id) {
      this.contactService.deleteContact(contact.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Contact deleted successfully'
          });
          this.loadContacts();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete contact'
          });
        }
      });
    }
  }

  onContactSaved(): void {
    this.showCreateDialog = false;
    this.loadContacts();
  }

  resetForm(): void {
    this.selectedContact = null;
  }
}
