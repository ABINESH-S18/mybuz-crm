import { Component, OnInit, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { SearchService } from '../../../core/services/search.service';
import { SearchResponse, SearchResult } from '../../../core/models/search.model';
import { InputTextModule } from 'primeng/inputtext';
import { PopoverModule } from 'primeng/popover';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { TagModule } from 'primeng/tag';
import { ProgressSpinnerModule } from 'primeng/progressspinner';

@Component({
  selector: 'app-global-search',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    InputTextModule,
    PopoverModule,
    ToastModule,
    TagModule,
    ProgressSpinnerModule
  ],
  providers: [MessageService],
  template: `
    <div class="global-search">
      <span class="p-input-icon-left">
        <i class="pi pi-search"></i>
        <input 
          type="text" 
          pInputText 
          [(ngModel)]="searchQuery"
          (input)="onSearchInput()"
          (focus)="op.toggle($event)"
          placeholder="Search accounts, contacts, leads..."
          class="search-input"
          #searchInput
        />
        @if (loading) {
          <i class="pi pi-spin pi-spinner search-spinner"></i>
        }
      </span>

      <p-popover 
        #op 
        [dismissable]="true"
        [style]="{width: '600px', maxHeight: '500px'}"
      >
        <div class="search-results">
          @if (loading) {
            <div class="loading-state">
              <p-progressSpinner [style]="{width: '50px', height: '50px'}"></p-progressSpinner>
              <p>Searching...</p>
            </div>
          } @else if (searchResponse && searchResponse.totalResults > 0) {
            <div class="results-header">
              <h4>Found {{ searchResponse.totalResults }} result(s)</h4>
              @if (searchResponse.resultsByType) {
                <div class="results-summary">
                  @for (entry of searchResponse.resultsByType | keyvalue; track entry.key) {
                    <p-tag [value]="entry.key + ': ' + entry.value" severity="info" styleClass="mr-2"></p-tag>
                  }
                </div>
              }
            </div>
            <div class="results-list">
              @for (result of searchResponse.results; track result.id) {
                <div class="result-item" (click)="navigateToResult(result)">
                  <div class="result-icon">
                    <i [class]="'pi ' + (result.icon || 'pi-circle')"></i>
                  </div>
                  <div class="result-content">
                    <div class="result-title">{{ result.title }}</div>
                    @if (result.description) {
                      <div class="result-description">{{ result.description }}</div>
                    }
                    <div class="result-meta">
                      <p-tag [value]="result.entityType" severity="info"></p-tag>
                      @if (result.relevanceScore) {
                        <span class="relevance-score">Score: {{ result.relevanceScore | number:'1.1-1' }}</span>
                      }
                    </div>
                  </div>
                </div>
              }
            </div>
            @if (searchResponse.searchTimeMs) {
              <div class="search-footer">
                <small>Search completed in {{ searchResponse.searchTimeMs }}ms</small>
              </div>
            }
          } @else if (searchQuery && searchQuery.length > 2 && !loading) {
            <div class="no-results">
              <p>No results found for "{{ searchQuery }}"</p>
            </div>
          } @else if (searchQuery && searchQuery.length <= 2) {
            <div class="no-results">
              <p>Type at least 3 characters to search</p>
            </div>
          }
        </div>
      </p-popover>
    </div>
  `,
  styles: [`
    .global-search {
      position: relative;
    }

    .search-input {
      width: 300px;
    }

    .search-spinner {
      position: absolute;
      right: 10px;
      top: 50%;
      transform: translateY(-50%);
    }

    .search-results {
      max-height: 500px;
      overflow-y: auto;
    }

    .loading-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 2rem;
      gap: 1rem;
    }

    .results-header {
      padding: 1rem;
      border-bottom: 1px solid #e5e7eb;
    }

    .results-header h4 {
      margin: 0 0 0.5rem 0;
    }

    .results-summary {
      display: flex;
      flex-wrap: wrap;
      gap: 0.5rem;
    }

    .results-list {
      max-height: 400px;
      overflow-y: auto;
    }

    .result-item {
      display: flex;
      padding: 1rem;
      border-bottom: 1px solid #f3f4f6;
      cursor: pointer;
      transition: background-color 0.2s;
    }

    .result-item:hover {
      background-color: #f9fafb;
    }

    .result-icon {
      margin-right: 1rem;
      color: #667eea;
      font-size: 1.5rem;
    }

    .result-content {
      flex: 1;
    }

    .result-title {
      font-weight: 500;
      color: #111827;
      margin-bottom: 0.25rem;
    }

    .result-description {
      color: #6b7280;
      font-size: 0.875rem;
      margin-bottom: 0.5rem;
    }

    .result-meta {
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .relevance-score {
      color: #9ca3af;
      font-size: 0.75rem;
    }

    .search-footer {
      padding: 0.75rem 1rem;
      border-top: 1px solid #e5e7eb;
      text-align: center;
      color: #6b7280;
      font-size: 0.875rem;
    }

    .no-results {
      padding: 2rem;
      text-align: center;
      color: #6b7280;
    }

    .mr-2 {
      margin-right: 0.5rem;
    }
  `]
})
export class GlobalSearchComponent implements OnInit {
  searchQuery = '';
  searchResponse: SearchResponse | null = null;
  loading = false;
  private searchTimeout: any;

  constructor(
    private searchService: SearchService,
    private router: Router,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {}

  onSearchInput(): void {
    if (this.searchTimeout) {
      clearTimeout(this.searchTimeout);
    }

    if (this.searchQuery.length < 3) {
      this.searchResponse = null;
      return;
    }

    this.searchTimeout = setTimeout(() => {
      this.performSearch();
    }, 300); // Debounce 300ms
  }

  performSearch(): void {
    if (this.searchQuery.length < 3) {
      return;
    }

    this.loading = true;
    this.searchService.quickSearch(this.searchQuery, 10).subscribe({
      next: (response) => {
        this.searchResponse = response;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Search failed'
        });
      }
    });
  }

  navigateToResult(result: SearchResult): void {
    if (result.url) {
      this.router.navigate([result.url]);
      this.searchQuery = '';
      this.searchResponse = null;
    }
  }
}


