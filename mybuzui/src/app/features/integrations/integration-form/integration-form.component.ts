import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Integration, IntegrationCreateRequest, INTEGRATION_TYPES, PROVIDERS, AUTH_TYPES, INTEGRATION_STATUSES, SYNC_FREQUENCIES } from '../../../core/models/integration.model';
import { IntegrationService } from '../../../core/services/integration.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { CheckboxModule } from 'primeng/checkbox';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { PasswordModule } from 'primeng/password';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-integration-form',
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
    PasswordModule
  ],
  providers: [MessageService],
  templateUrl: './integration-form.component.html',
  styleUrls: ['./integration-form.component.scss']
})
export class IntegrationFormComponent implements OnInit {
  @Input() integration: Integration | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  integrationForm: FormGroup;
  loading = false;

  integrationTypeOptions = INTEGRATION_TYPES.map(type => ({ label: type, value: type }));
  providerOptions = PROVIDERS.map(provider => ({ label: provider, value: provider }));
  authTypeOptions = AUTH_TYPES.map(type => ({ label: type, value: type }));
  statusOptions = INTEGRATION_STATUSES.map(status => ({ label: status, value: status }));
  syncFrequencyOptions = SYNC_FREQUENCIES.map(freq => ({ label: freq, value: freq }));

  constructor(
    private fb: FormBuilder,
    private integrationService: IntegrationService,
    private messageService: MessageService
  ) {
    this.integrationForm = this.fb.group({
      name: ['', [Validators.required]],
      description: [''],
      integrationType: ['', [Validators.required]],
      provider: [''],
      baseUrl: [''],
      apiKey: [''],
      apiSecret: [''],
      accessToken: [''],
      refreshToken: [''],
      authType: [''],
      webhookUrl: [''],
      webhookSecret: [''],
      config: [''],
      status: ['Pending'],
      isActive: [true],
      syncFrequency: ['']
    });
  }

  ngOnInit(): void {
    if (this.integration) {
      this.integrationForm.patchValue({
        name: this.integration.name,
        description: this.integration.description,
        integrationType: this.integration.integrationType,
        provider: this.integration.provider,
        baseUrl: this.integration.baseUrl,
        apiKey: this.integration.apiKey,
        apiSecret: this.integration.apiSecret,
        accessToken: this.integration.accessToken,
        refreshToken: this.integration.refreshToken,
        authType: this.integration.authType,
        webhookUrl: this.integration.webhookUrl,
        webhookSecret: this.integration.webhookSecret,
        config: this.integration.config,
        status: this.integration.status || 'Pending',
        isActive: this.integration.isActive !== false,
        syncFrequency: this.integration.syncFrequency
      });
    }
  }

  onSubmit(): void {
    if (this.integrationForm.valid) {
      this.loading = true;
      const formValue = this.integrationForm.value;
      const integrationData: IntegrationCreateRequest = {
        name: formValue.name,
        description: formValue.description,
        integrationType: formValue.integrationType,
        provider: formValue.provider,
        baseUrl: formValue.baseUrl,
        apiKey: formValue.apiKey,
        apiSecret: formValue.apiSecret,
        accessToken: formValue.accessToken,
        refreshToken: formValue.refreshToken,
        authType: formValue.authType,
        webhookUrl: formValue.webhookUrl,
        webhookSecret: formValue.webhookSecret,
        config: formValue.config,
        status: formValue.status,
        isActive: formValue.isActive,
        syncFrequency: formValue.syncFrequency
      };

      if (this.integration?.id) {
        this.integrationService.updateIntegration(this.integration.id, integrationData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Integration updated successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update integration'
            });
          }
        });
      } else {
        this.integrationService.createIntegration(integrationData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Integration created successfully'
            });
            this.saved.emit();
          },
          error: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create integration'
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
