import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { ToggleSwitchModule } from 'primeng/toggleswitch';
import { TooltipModule } from 'primeng/tooltip';
import { StudioService } from '../../../core/services/studio.service';
import { Layout, Widget, ViewType, WidgetType } from '../../../core/models/studio.model';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-studio-customization',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    TableModule,
    TagModule,
    ToggleSwitchModule,
    TooltipModule
  ],
  templateUrl: './studio-customization.component.html',
  styleUrls: ['./studio-customization.component.scss'],
  providers: [MessageService] 
})
export class StudioCustomizationComponent implements OnInit {
  layouts: Layout[] = [];
  widgets: Widget[] = [];
  loading = false;
  userId: string = '';
  
  selectedEntityType: string = '';
  selectedViewType: ViewType = ViewType.DETAIL_VIEW;
  entityTypes: string[] = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice'];
  viewTypes = Object.values(ViewType);
  
  displayLayoutDialog = false;
  selectedLayout?: Layout;
  layoutConfigJson: string = '';

  constructor(
    private studioService: StudioService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.userId = localStorage.getItem('userId') || '';
    this.loadWidgets();
  }

  loadWidgets(): void {
    this.studioService.getActiveWidgets().subscribe({
      next: (widgets) => {
        this.widgets = widgets;
      },
      error: (err) => {
        console.error('Failed to load widgets', err);
      }
    });
  }

  loadLayouts(): void {
    if (!this.selectedEntityType) return;
    
    this.loading = true;
    this.studioService.getLayoutsByEntityAndView(this.selectedEntityType, this.selectedViewType, this.userId).subscribe({
      next: (layouts) => {
        this.layouts = layouts;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load layouts'
        });
        this.loading = false;
      }
    });
  }

  onEntityTypeChange(): void {
    this.loadLayouts();
  }

  onViewTypeChange(): void {
    this.loadLayouts();
  }

  createLayout(): void {
    if (!this.selectedEntityType) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please select an entity type first'
      });
      return;
    }
    
    this.selectedLayout = {
      entityType: this.selectedEntityType,
      viewType: this.selectedViewType,
      userId: this.userId,
      layoutName: '',
      layoutConfig: {
        rows: [],
        columns: 12
      },
      isDefault: false,
      isActive: true
    };
    this.layoutConfigJson = JSON.stringify(this.selectedLayout.layoutConfig, null, 2);
    this.displayLayoutDialog = true;
  }

  editLayout(layout: Layout): void {
    this.selectedLayout = { ...layout };
    this.layoutConfigJson = JSON.stringify(layout.layoutConfig || {}, null, 2);
    this.displayLayoutDialog = true;
  }

  deleteLayout(layout: Layout): void {
    if (confirm(`Delete layout "${layout.layoutName || 'Unnamed'}"?`)) {
      this.studioService.deleteLayout(layout.id!).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Layout deleted'
          });
          this.loadLayouts();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete layout'
          });
        }
      });
    }
  }

  saveLayout(): void {
    if (!this.selectedLayout) return;
    
    if (!this.selectedLayout.layoutName) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Layout name is required'
      });
      return;
    }
    
    // Parse JSON config
    try {
      this.selectedLayout.layoutConfig = JSON.parse(this.layoutConfigJson);
    } catch (e) {
      this.messageService.add({
        severity: 'error',
        summary: 'Validation Error',
        detail: 'Invalid JSON in layout configuration'
      });
      return;
    }
    
    this.selectedLayout.createdBy = this.userId;
    
    const observable = this.selectedLayout.id
      ? this.studioService.updateLayout(this.selectedLayout.id, this.selectedLayout)
      : this.studioService.createLayout(this.selectedLayout);
    
    observable.subscribe({
      next: (saved) => {
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: 'Layout saved successfully'
        });
        this.displayLayoutDialog = false;
        this.loadLayouts();
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to save layout'
        });
      }
    });
  }
}


