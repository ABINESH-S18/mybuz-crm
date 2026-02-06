import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { ColorPickerModule } from 'primeng/colorpicker';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { ThemeService } from '../../../core/services/theme.service';
import { Theme } from '../../../core/models/theme.model';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-theme-customization',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    ColorPickerModule,
    TagModule,
    TooltipModule
  ],
  templateUrl: './theme-customization.component.html',
  styleUrls: ['./theme-customization.component.scss']
})
export class ThemeCustomizationComponent implements OnInit {
  themes: Theme[] = [];
  selectedTheme?: Theme;
  loading = false;
  saving = false;
  displayDialog = false;
  userId: string = '';

  constructor(
    private themeService: ThemeService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    this.loadThemes();
  }

  loadThemes(): void {
    this.loading = true;
    this.themeService.getAllThemes().subscribe({
      next: (themes) => {
        this.themes = themes;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load themes'
        });
        this.loading = false;
      }
    });
  }

  createTheme(): void {
    this.selectedTheme = {
      name: '',
      isActive: true,
      primaryColor: '#3498db',
      secondaryColor: '#2ecc71',
      accentColor: '#e74c3c',
      backgroundColor: '#ffffff',
      textColor: '#333333',
      borderColor: '#e0e0e0',
      fontFamily: 'Arial, sans-serif',
      fontSize: '14px',
      borderRadius: '4px',
      spacingUnit: '8px'
    };
    this.displayDialog = true;
  }

  editTheme(theme: Theme): void {
    this.selectedTheme = { ...theme };
    this.displayDialog = true;
  }

  deleteTheme(theme: Theme): void {
    if (theme.isSystem) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'Cannot delete system theme'
      });
      return;
    }
    
    if (confirm(`Delete theme "${theme.name}"?`)) {
      this.themeService.deleteTheme(theme.id!).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Theme deleted'
          });
          this.loadThemes();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete theme'
          });
        }
      });
    }
  }

  previewTheme(theme: Theme): void {
    this.themeService.applyTheme(theme);
  }

  saveTheme(): void {
    if (!this.selectedTheme || !this.selectedTheme.name) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Theme name is required'
      });
      return;
    }
    
    this.saving = true;
    this.selectedTheme.createdBy = this.userId;
    
    const observable = this.selectedTheme.id
      ? this.themeService.updateTheme(this.selectedTheme.id, this.selectedTheme)
      : this.themeService.createTheme(this.selectedTheme);
    
    observable.subscribe({
      next: (saved) => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Theme saved successfully'
        });
        this.displayDialog = false;
        this.loadThemes();
        this.saving = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to save theme'
        });
        this.saving = false;
      }
    });
  }
}


