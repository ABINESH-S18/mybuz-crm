import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { SettingService } from '../../../core/services/setting.service';
import { Setting, SETTING_CATEGORIES } from '../../../core/models/setting.model';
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
import { SettingFormComponent } from '../setting-form/setting-form.component';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { AccordionModule } from 'primeng/accordion';

@Component({
  selector: 'app-settings-list',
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
    SettingFormComponent,
    TagModule,
    TooltipModule,
    AccordionModule
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './settings-list.component.html',
  styleUrls: ['./settings-list.component.scss']
})
export class SettingsListComponent implements OnInit {
  settings: Setting[] = [];
  loading = false;
  searchTerm = '';
  selectedCategory: string | null = null;
  showCreateDialog = false;
  selectedSetting: Setting | null = null;

  categoryOptions = SETTING_CATEGORIES.map(cat => ({ label: cat, value: cat }));

  get groupedSettings(): Map<string, Setting[]> {
    const grouped = new Map<string, Setting[]>();
    this.settings.forEach(setting => {
      const category = setting.category;
      if (!grouped.has(category)) {
        grouped.set(category, []);
      }
      grouped.get(category)!.push(setting);
    });
    return grouped;
  }

  constructor(
    private settingService: SettingService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadSettings();
  }

  loadSettings(): void {
    this.loading = true;
    this.settingService.getAllSettings().subscribe({
      next: (settings) => {
        this.settings = settings;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load settings'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.settingService.getAllSettings(this.searchTerm).subscribe({
        next: (settings) => {
          this.settings = settings;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  onCategoryFilter(): void {
    this.loading = true;
    this.settingService.getAllSettings(undefined, this.selectedCategory || undefined).subscribe({
      next: (settings) => {
        this.settings = settings;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  editSetting(setting: Setting): void {
    this.selectedSetting = setting;
    this.showCreateDialog = true;
  }

  confirmDelete(setting: Setting): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${setting.category}.${setting.key}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteSetting(setting);
      }
    });
  }

  deleteSetting(setting: Setting): void {
    if (setting.id) {
      this.settingService.deleteSetting(setting.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Setting deleted successfully'
          });
          this.loadSettings();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete setting'
          });
        }
      });
    }
  }

  onSettingSaved(): void {
    this.showCreateDialog = false;
    this.loadSettings();
  }

  resetForm(): void {
    this.selectedSetting = null;
  }
}
