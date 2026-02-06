import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Setting, SettingCreateRequest, SETTING_CATEGORIES, DATA_TYPES } from '../../../core/models/setting.model';
import { SettingService } from '../../../core/services/setting.service';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { CheckboxModule } from 'primeng/checkbox';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-setting-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    ButtonModule,
    CheckboxModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './setting-form.component.html',
  styleUrls: ['./setting-form.component.scss']
})
export class SettingFormComponent implements OnInit {
  @Input() setting: Setting | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  settingForm: FormGroup;
  loading = false;

  categoryOptions = SETTING_CATEGORIES.map(cat => ({ label: cat, value: cat }));
  dataTypeOptions = DATA_TYPES.map(type => ({ label: type, value: type }));

  constructor(
    private fb: FormBuilder,
    private settingService: SettingService,
    private messageService: MessageService
  ) {
    this.settingForm = this.fb.group({
      category: ['', [Validators.required]],
      key: ['', [Validators.required]],
      value: [''],
      description: [''],
      dataType: ['String'],
      isEncrypted: [false],
      isPublic: [false],
      isReadonly: [false],
      validationRule: [''],
      defaultValue: [''],
      groupName: [''],
      sortOrder: [0]
    });
  }

  ngOnInit(): void {
    if (this.setting) {
      this.settingForm.patchValue({
        category: this.setting.category,
        key: this.setting.key,
        value: this.setting.value,
        description: this.setting.description,
        dataType: this.setting.dataType || 'String',
        isEncrypted: this.setting.isEncrypted || false,
        isPublic: this.setting.isPublic || false,
        isReadonly: this.setting.isReadonly || false,
        validationRule: this.setting.validationRule,
        defaultValue: this.setting.defaultValue,
        groupName: this.setting.groupName,
        sortOrder: this.setting.sortOrder || 0
      });
    }
  }

  onSubmit(): void {
    if (this.settingForm.valid) {
      this.loading = true;
      const formValue = this.settingForm.value;
      const settingData: SettingCreateRequest = {
        category: formValue.category,
        key: formValue.key,
        value: formValue.value,
        description: formValue.description,
        dataType: formValue.dataType,
        isEncrypted: formValue.isEncrypted,
        isPublic: formValue.isPublic,
        isReadonly: formValue.isReadonly,
        validationRule: formValue.validationRule,
        defaultValue: formValue.defaultValue,
        groupName: formValue.groupName,
        sortOrder: formValue.sortOrder || 0
      };

      if (this.setting?.id) {
        this.settingService.updateSetting(this.setting.id, settingData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Setting updated successfully'
            });
            this.saved.emit();
          },
          error: (error) => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: error.error?.message || 'Failed to update setting'
            });
          }
        });
      } else {
        this.settingService.createSetting(settingData).subscribe({
          next: () => {
            this.loading = false;
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Setting created successfully'
            });
            this.saved.emit();
          },
          error: (error) => {
            this.loading = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: error.error?.message || 'Failed to create setting'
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
