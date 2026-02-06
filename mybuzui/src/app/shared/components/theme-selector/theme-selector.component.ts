import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { ColorPickerModule } from 'primeng/colorpicker';
import { ThemeService } from '../../../core/services/theme.service';
import { Theme, UserTheme } from '../../../core/models/theme.model';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-theme-selector',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    SelectModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    ColorPickerModule
  ],
  templateUrl: './theme-selector.component.html',
  styleUrls: ['./theme-selector.component.scss']
})
export class ThemeSelectorComponent implements OnInit {
  themes: Theme[] = [];
  selectedTheme?: Theme;
  displayDialog = false;
  userId: string = '';

  constructor(
    private themeService: ThemeService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    this.loadThemes();
    this.loadUserTheme();
  }

  loadThemes(): void {
    this.themeService.getActiveThemes().subscribe({
      next: (themes) => {
        this.themes = themes;
      },
      error: (err) => {
        console.error('Failed to load themes', err);
      }
    });
  }

  loadUserTheme(): void {
    if (!this.userId) return;
    
    this.themeService.getUserTheme(this.userId).subscribe({
      next: (userTheme) => {
        if (userTheme.theme) {
          this.selectedTheme = userTheme.theme;
          this.themeService.applyTheme(userTheme.theme);
        }
      },
      error: () => {
        // User may not have a theme set yet
      }
    });
  }

  showThemeDialog(): void {
    this.displayDialog = true;
  }

  selectTheme(theme: Theme): void {
    this.selectedTheme = theme;
  }

  applyTheme(): void {
    if (!this.selectedTheme || !this.userId) return;
    
    this.themeService.setUserTheme(this.userId, this.selectedTheme.id!).subscribe({
      next: () => {
        this.themeService.applyTheme(this.selectedTheme!);
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Theme applied successfully'
        });
        this.displayDialog = false;
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to apply theme'
        });
      }
    });
  }
}
