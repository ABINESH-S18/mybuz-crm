import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Contact, ContactCreateRequest } from '../../../core/models/contact.model';
import { ContactService } from '../../../core/services/contact.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { DatePickerModule } from 'primeng/datepicker';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-contact-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    DatePickerModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './contact-form.component.html',
  styleUrls: ['./contact-form.component.scss']
})
export class ContactFormComponent implements OnInit {
  @Input() contact: Contact | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  contactForm: FormGroup;
  loading = false;

  salutations = [
    { label: 'Mr.', value: 'Mr.' },
    { label: 'Mrs.', value: 'Mrs.' },
    { label: 'Ms.', value: 'Ms.' },
    { label: 'Dr.', value: 'Dr.' },
    { label: 'Prof.', value: 'Prof.' }
  ];

  leadSources = [
    'Cold Call',
    'Existing Customer',
    'Self Generated',
    'Employee',
    'Partner',
    'Public Relations',
    'Direct Mail',
    'Conference',
    'Trade Show',
    'Web Site',
    'Word of mouth',
    'Email',
    'Campaign',
    'Other'
  ];

  constructor(
    private fb: FormBuilder,
    private contactService: ContactService,
    private messageService: MessageService
  ) {
    this.contactForm = this.fb.group({
      salutation: [''],
      firstName: ['', [Validators.required]],
      lastName: ['', [Validators.required]],
      title: [''],
      department: [''],
      email1: [''],
      phoneMobile: [''],
      phoneWork: [''],
      leadSource: [''],
      birthdate: [null],
      description: ['']
    });
  }

  ngOnInit(): void {
    if (this.contact) {
      const contactData = { ...this.contact } as any;
      if (contactData.birthdate) {
        contactData.birthdate = new Date(contactData.birthdate);
      }
      this.contactForm.patchValue(contactData);
    }
  }

  onSubmit(): void {
    if (this.contactForm.valid) {
      this.loading = true;
      const contactData: ContactCreateRequest = { ...this.contactForm.value } as ContactCreateRequest;

      if (contactData.birthdate) {
        const parsed = new Date(contactData.birthdate as any);
        if (!isNaN(parsed.getTime())) {
          contactData.birthdate = parsed.toISOString().split('T')[0] as any;
        }
      }

      if (this.contact?.id) {
        this.contactService.updateContact(this.contact.id, contactData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Contact updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update contact'
            });
          }
        });
      } else {
        this.contactService.createContact(contactData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Contact created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create contact'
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
