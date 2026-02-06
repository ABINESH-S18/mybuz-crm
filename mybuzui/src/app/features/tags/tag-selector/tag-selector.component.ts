import { Component, Input, Output, EventEmitter, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { TagService } from '../../../core/services/tag.service';
import { Tag } from '../../../core/models/tag.model';

@Component({
  selector: 'app-tag-selector',
  templateUrl: './tag-selector.component.html',
  styleUrls: ['./tag-selector.component.scss']
})
export class TagSelectorComponent implements OnInit, OnChanges {
  @Input() entityType: string = '';
  @Input() entityId?: string;
  @Input() selectedTagIds: string[] = [];
  @Output() tagChange = new EventEmitter<string[]>();

  availableTags: Tag[] = [];
  entityTags: Tag[] = [];
  loading = false;
  selectedTags: Tag[] = [];

  constructor(private tagService: TagService) {}

  ngOnInit(): void {
    this.loadTags();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['entityType'] && !changes['entityType'].firstChange) {
      this.loadTags();
    }
    if (changes['entityId'] && this.entityId) {
      this.loadEntityTags();
    }
    if (changes['selectedTagIds']) {
      this.updateSelectedTags();
    }
  }

  loadTags(): void {
    if (!this.entityType) return;
    
    this.loading = true;
    this.tagService.getTagsByEntityType(this.entityType).subscribe({
      next: (tags) => {
        this.availableTags = tags;
        this.updateSelectedTags();
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
      }
    });
  }

  loadEntityTags(): void {
    if (!this.entityType || !this.entityId) return;
    
    this.tagService.getTagsForEntity(this.entityType, this.entityId).subscribe({
      next: (tags) => {
        this.entityTags = tags;
        this.selectedTagIds = tags.map(t => t.id!).filter(id => id !== undefined) as string[];
        this.updateSelectedTags();
        this.tagChange.emit(this.selectedTagIds);
      }
    });
  }

  updateSelectedTags(): void {
    if (this.selectedTagIds && this.selectedTagIds.length > 0) {
      this.selectedTags = this.availableTags.filter(tag => 
        tag.id && this.selectedTagIds.includes(tag.id)
      );
    } else {
      this.selectedTags = [];
    }
  }

  onTagSelect(event: any): void {
    this.selectedTagIds = event.value.map((tag: Tag) => tag.id).filter((id: string | undefined): id is string => id !== undefined);
    this.tagChange.emit(this.selectedTagIds);
  }

  removeTag(tag: Tag): void {
    this.selectedTagIds = this.selectedTagIds.filter(id => id !== tag.id);
    this.updateSelectedTags();
    this.tagChange.emit(this.selectedTagIds);
  }

  getContrastColor(hexColor: string): string {
    // Remove # if present
    const color = hexColor.replace('#', '');
    // Convert to RGB
    const r = parseInt(color.substr(0, 2), 16);
    const g = parseInt(color.substr(2, 2), 16);
    const b = parseInt(color.substr(4, 2), 16);
    // Calculate brightness
    const brightness = (r * 299 + g * 587 + b * 114) / 1000;
    // Return black or white based on brightness
    return brightness > 128 ? '#000000' : '#ffffff';
  }
}


