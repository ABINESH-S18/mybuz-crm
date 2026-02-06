import { Component, OnInit, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { CheckboxModule } from 'primeng/checkbox';
import { TooltipModule } from 'primeng/tooltip';
import { AdvancedSearchService } from '../../../core/services/advanced-search.service';
import { AuthService } from '../../../core/services/auth.service';
import { SavedSearch } from '../../../core/models/advanced-search.model';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-saved-searches',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    CheckboxModule,
    TooltipModule
  ],
  templateUrl: './saved-searches.component.html',
  styleUrls: ['./saved-searches.component.scss'],
  providers: [MessageService]
})
export class SavedSearchesComponent implements OnInit {
  @Input() entityType: string = '';

  savedSearches: SavedSearch[] = [];
  sharedSearches: SavedSearch[] = [];
  loading = false;
  displayDialog = false;
  selectedSearch: SavedSearch | null = null;
  userId: string = '';

  constructor(
    private advancedSearchService: AdvancedSearchService,
    private authService: AuthService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (user) {
      this.userId = user.userId;
      this.loadSearches();
    }
  }

  loadSearches(): void {
    if (!this.userId || !this.entityType) return;
    
    this.loading = true;
    this.advancedSearchService.getSavedSearches(this.userId, this.entityType).subscribe({
      next: (searches) => {
        this.savedSearches = searches;
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
      }
    });

    this.advancedSearchService.getSharedSearches(this.entityType).subscribe({
      next: (searches) => {
        this.sharedSearches = searches;
      }
    });
  }

  saveCurrentSearch(filters: any[]): void {
    this.selectedSearch = {
      searchName: '',
      entityType: this.entityType,
      filterCriteria: JSON.stringify(filters),
      userId: this.userId,
      isShared: false,
      isDefault: false
    };
    this.displayDialog = true;
  }

  loadSearch(search: SavedSearch): void {
    // Emit event to load search filters
    // This would be handled by parent component
  }

  deleteSearch(search: SavedSearch): void {
    if (!search.id) return;
    
    if (confirm(`Are you sure you want to delete the saved search "${search.searchName}"?`)) {
      this.advancedSearchService.deleteSavedSearch(search.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Saved search deleted successfully'
          });
          this.loadSearches();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete saved search'
          });
        }
      });
    }
  }

  saveSearch(): void {
    if (!this.selectedSearch) return;

    const search = { ...this.selectedSearch };
    
    if (search.id) {
      this.advancedSearchService.updateSavedSearch(search.id, search).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Saved search updated successfully'
          });
          this.displayDialog = false;
          this.loadSearches();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to update saved search'
          });
        }
      });
    } else {
      this.advancedSearchService.createSavedSearch(search).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Saved search created successfully'
          });
          this.displayDialog = false;
          this.loadSearches();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to create saved search'
          });
        }
      });
    }
  }
}


