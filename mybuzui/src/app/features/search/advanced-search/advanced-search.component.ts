import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ElasticsearchService } from '../../../core/services/elasticsearch.service';
import { SearchRequest, SearchResult, SearchDocument } from '../../../core/models/elasticsearch.model';
import { MessageService } from 'primeng/api';
import { debounceTime, distinctUntilChanged, Subject } from 'rxjs';
import { InputTextModule } from 'primeng/inputtext';
import { ButtonModule } from 'primeng/button';
import { MultiSelectModule } from 'primeng/multiselect';
import { SelectModule } from 'primeng/select';
import { PaginatorModule } from 'primeng/paginator';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-advanced-search',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    InputTextModule,
    ButtonModule,
    MultiSelectModule,
    SelectModule,
    PaginatorModule,
    ToastModule,
    DatePipe
  ],
  templateUrl: './advanced-search.component.html',
  styleUrls: ['./advanced-search.component.scss'],
  providers: [MessageService, DatePipe]
})
export class AdvancedSearchComponent implements OnInit {
  searchQuery: string = '';
  searchResults?: SearchResult;
  loading = false;
  showFilters = false;
  
  entityTypes: string[] = [];
  entityTypeOptions: { label: string; value: string }[] = [];
  selectedEntityTypes: string[] = [];
  
  filters: { [key: string]: any } = {};
  availableFilters: string[] = ['ownerId', 'teamId', 'status'];
  
  sortBy: string = 'updatedAt';
  sortOrder: 'asc' | 'desc' = 'desc';
  
  page: number = 0;
  size: number = 20;
  
  private searchSubject = new Subject<string>();

  constructor(
    private elasticsearchService: ElasticsearchService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.entityTypes = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice'];
    this.entityTypeOptions = this.entityTypes.map(value => ({ label: value, value }));
    
    // Debounce search input
    this.searchSubject.pipe(
      debounceTime(300),
      distinctUntilChanged()
    ).subscribe(query => {
      if (query && query.trim().length >= 2) {
        this.performSearch();
      } else if (query.trim().length === 0) {
        this.searchResults = undefined;
      }
    });
  }

  onSearchInput(): void {
    this.searchSubject.next(this.searchQuery);
  }

  performSearch(): void {
    if (!this.searchQuery || this.searchQuery.trim().length < 2) {
      return;
    }
    
    this.loading = true;
    
    const request: SearchRequest = {
      query: this.searchQuery,
      entityTypes: this.selectedEntityTypes.length > 0 ? this.selectedEntityTypes : undefined,
      filters: Object.keys(this.filters).length > 0 ? this.filters : undefined,
      sortBy: this.sortBy,
      sortOrder: this.sortOrder,
      page: this.page,
      size: this.size,
      highlight: true
    };
    
    this.elasticsearchService.search(request).subscribe({
      next: (result) => {
        this.searchResults = result;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Search failed. Please try again.'
        });
        this.loading = false;
      }
    });
  }

  onEntityTypeChange(): void {
    this.page = 0;
    this.performSearch();
  }

  onFilterChange(): void {
    this.page = 0;
    this.performSearch();
  }

  onSortChange(): void {
    this.page = 0;
    this.performSearch();
  }

  onPageChange(event: any): void {
    this.page = event.page;
    this.performSearch();
  }

  clearFilters(): void {
    this.selectedEntityTypes = [];
    this.filters = {};
    this.page = 0;
    this.performSearch();
  }

  getHighlightedContent(document: SearchDocument, field: string): string {
    if (document.highlights && document.highlights[field]) {
      return document.highlights[field].join(' ... ');
    }
    return field === 'title' ? document.title : (document.content || '').substring(0, 200);
  }

  navigateToEntity(document: SearchDocument): void {
    // Navigate to entity detail page
    // this.router.navigate([`/${document.entityType.toLowerCase()}s`, document.entityId]);
  }
}


