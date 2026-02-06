import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TagService } from '../../../core/services/tag.service';
import { Tag } from '../../../core/models/tag.model';
import { MessageService } from 'primeng/api';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { CheckboxModule } from 'primeng/checkbox';
import { TooltipModule } from 'primeng/tooltip';

@Component({
  selector: 'app-tag-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    CheckboxModule,
    TooltipModule
  ],
  templateUrl: './tag-list.component.html',
  styleUrls: ['./tag-list.component.scss'],
  providers: [MessageService]
})
export class TagListComponent implements OnInit {
  tags: Tag[] = [];
  loading = false;
  selectedEntityType = '';
  entityTypes = [
    { label: 'All Entity Types', value: '' },
    { label: 'Account', value: 'Account' },
    { label: 'Contact', value: 'Contact' },
    { label: 'Lead', value: 'Lead' },
    { label: 'Opportunity', value: 'Opportunity' },
    { label: 'Case', value: 'Case' },
    { label: 'Product', value: 'Product' },
    { label: 'Quote', value: 'Quote' },
    { label: 'Invoice', value: 'Invoice' },
    { label: 'Campaign', value: 'Campaign' }
  ];
  
  displayDialog = false;
  selectedTag: Tag | null = null;

  constructor(
    private tagService: TagService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadTags();
  }

  loadTags(): void {
    this.loading = true;
    const observable = this.selectedEntityType 
      ? this.tagService.getTagsByEntityType(this.selectedEntityType)
      : this.tagService.getAllTags();
    
    observable.subscribe({
      next: (tags) => {
        this.tags = tags;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load tags'
        });
        this.loading = false;
      }
    });
  }

  onEntityTypeChange(): void {
    this.loadTags();
  }

  createTag(): void {
    this.selectedTag = {
      name: '',
      description: '',
      color: '#3498db',
      entityType: this.selectedEntityType || undefined,
      isActive: true,
      usageCount: 0
    };
    this.displayDialog = true;
  }

  editTag(tag: Tag): void {
    this.selectedTag = { ...tag };
    this.displayDialog = true;
  }

  deleteTag(tag: Tag): void {
    if (!tag.id) return;
    
    if (confirm(`Are you sure you want to delete the tag "${tag.name}"? This will remove it from all entities.`)) {
      this.tagService.deleteTag(tag.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Tag deleted successfully'
          });
          this.loadTags();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete tag'
          });
        }
      });
    }
  }

  saveTag(): void {
    if (!this.selectedTag) return;

    const tag = { ...this.selectedTag };
    
    if (tag.id) {
      this.tagService.updateTag(tag.id, tag).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Tag updated successfully'
          });
          this.displayDialog = false;
          this.loadTags();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to update tag'
          });
        }
      });
    } else {
      this.tagService.createTag(tag).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Tag created successfully'
          });
          this.displayDialog = false;
          this.loadTags();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to create tag'
          });
        }
      });
    }
  }
}


