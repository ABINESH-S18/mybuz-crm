import { Component, OnInit, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { ToggleSwitchModule } from 'primeng/toggleswitch';
import { ToastModule } from 'primeng/toast';
import { I18nService } from '../../../core/services/i18n.service';
import { Language, Translation } from '../../../core/models/i18n.model';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-translation-management',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    SelectModule,
    TableModule,
    ToggleSwitchModule,
    ToastModule
  ],
  templateUrl: './translation-management.component.html',
  styleUrls: ['./translation-management.component.scss'],
  providers: [MessageService],
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class TranslationManagementComponent implements OnInit {
  languages: Language[] = [];
  translations: Translation[] = [];
  selectedLanguage?: Language;
  selectedModule?: string;
  loading = false;
  
  displayDialog = false;
  selectedTranslation?: Translation;
  
  modules: string[] = ['common', 'account', 'contact', 'lead', 'opportunity', 'case', 'product', 'quote', 'invoice'];

  constructor(
    private i18nService: I18nService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadLanguages();
  }

  loadLanguages(): void {
    this.i18nService.getActiveLanguages().subscribe({
      next: (languages) => {
        this.languages = languages;
        if (languages.length > 0 && !this.selectedLanguage) {
          this.selectedLanguage = languages[0];
          this.loadTranslations();
        }
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load languages'
        });
      }
    });
  }

  loadTranslations(): void {
    if (!this.selectedLanguage) return;
    
    this.loading = true;
    const observable = this.selectedModule
      ? this.i18nService.getTranslationsByLanguageAndModule(this.selectedLanguage.code, this.selectedModule)
      : this.i18nService.getTranslationsByLanguage(this.selectedLanguage.code);
    
    observable.subscribe({
      next: (translations) => {
        this.translations = translations;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load translations'
        });
        this.loading = false;
      }
    });
  }

  onLanguageChange(): void {
    this.loadTranslations();
  }

  onModuleChange(): void {
    this.loadTranslations();
  }

  addTranslation(): void {
    if (!this.selectedLanguage) return;
    
    this.selectedTranslation = {
      languageCode: this.selectedLanguage.code,
      translationKey: '',
      translationValue: '',
      module: this.selectedModule
    };
    this.displayDialog = true;
  }

  editTranslation(translation: Translation): void {
    this.selectedTranslation = { ...translation };
    this.displayDialog = true;
  }

  deleteTranslation(translation: Translation): void {
    if (confirm(`Delete translation "${translation.translationKey}"?`)) {
      this.i18nService.deleteTranslation(translation.id!).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Translation deleted'
          });
          this.loadTranslations();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete translation'
          });
        }
      });
    }
  }

  saveTranslation(): void {
    if (!this.selectedTranslation) return;
    
    if (!this.selectedTranslation.translationKey || !this.selectedTranslation.translationValue) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Translation key and value are required'
      });
      return;
    }
    
    const observable = this.selectedTranslation.id
      ? this.i18nService.updateTranslation(this.selectedTranslation.id, this.selectedTranslation)
      : this.i18nService.createTranslation(this.selectedTranslation);
    
    observable.subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Translation saved successfully'
        });
        this.displayDialog = false;
        this.loadTranslations();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to save translation'
        });
      }
    });
  }
}


