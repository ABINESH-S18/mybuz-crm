import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SelectModule } from 'primeng/select';
import { I18nService } from '../../../core/services/i18n.service';
import { Language } from '../../../core/models/i18n.model';

@Component({
  selector: 'app-language-selector',
  standalone: true,
  imports: [CommonModule, FormsModule, SelectModule],
  templateUrl: './language-selector.component.html',
  styleUrls: ['./language-selector.component.scss']
})
export class LanguageSelectorComponent implements OnInit {
  languages: Language[] = [];
  selectedLanguage?: Language;

  constructor(private i18nService: I18nService) {}

  ngOnInit(): void {
    this.loadLanguages();
    this.loadCurrentLanguage();
  }

  loadLanguages(): void {
    this.i18nService.getActiveLanguages().subscribe({
      next: (languages) => {
        this.languages = languages;
      },
      error: (err) => {
        console.error('Failed to load languages', err);
      }
    });
  }

  loadCurrentLanguage(): void {
    const savedLanguageCode = localStorage.getItem('languageCode') || 'en';
    this.i18nService.getLanguageByCode(savedLanguageCode).subscribe({
      next: (language) => {
        this.selectedLanguage = language;
      },
      error: () => {
        this.i18nService.getDefaultLanguage().subscribe({
          next: (language) => {
            this.selectedLanguage = language;
          }
        });
      }
    });
  }

  onLanguageChange(): void {
    if (this.selectedLanguage) {
      localStorage.setItem('languageCode', this.selectedLanguage.code);
      this.loadTranslations(this.selectedLanguage.code);
      this.applyRtl(this.selectedLanguage.isRtl || false);
    }
  }

  loadTranslations(languageCode: string): void {
    this.i18nService.getTranslationBundle(languageCode).subscribe({
      next: (bundle) => {
        console.log('Translations loaded', bundle);
      },
      error: (err) => {
        console.error('Failed to load translations', err);
      }
    });
  }

  applyRtl(isRtl: boolean): void {
    const htmlElement = document.documentElement;
    if (isRtl) {
      htmlElement.setAttribute('dir', 'rtl');
      htmlElement.setAttribute('lang', this.selectedLanguage?.code || 'en');
    } else {
      htmlElement.setAttribute('dir', 'ltr');
      htmlElement.setAttribute('lang', this.selectedLanguage?.code || 'en');
    }
  }
}
