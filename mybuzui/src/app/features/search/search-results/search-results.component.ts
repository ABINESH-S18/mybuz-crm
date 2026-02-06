import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { SearchService } from '../../../core/services/search.service';
import { SearchResponse, SearchResult } from '../../../core/models/search.model';
import { CardModule } from 'primeng/card';
import { InputTextModule } from 'primeng/inputtext';
import { ButtonModule } from 'primeng/button';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { TagModule } from 'primeng/tag';
import { AccordionModule } from 'primeng/accordion';
import { CheckboxModule } from 'primeng/checkbox';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-search-results',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CardModule,
    InputTextModule,
    ButtonModule,
    ToastModule,
    TagModule,
    AccordionModule,
    CheckboxModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './search-results.component.html',
  styleUrls: ['./search-results.component.scss']
})
export class SearchResultsComponent implements OnInit {
  searchQuery = '';
  searchResponse: SearchResponse | null = null;
  loading = false;
  entityTypes = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice', 'Campaign'];
  selectedEntityTypes: Record<string, boolean> = {};

  get groupedResults(): Map<string, SearchResult[]> {
    const grouped = new Map<string, SearchResult[]>();
    if (this.searchResponse && this.searchResponse.results) {
      this.searchResponse.results.forEach(result => {
        const type = result.entityType;
        if (!grouped.has(type)) grouped.set(type, []);
        grouped.get(type)!.push(result);
      });
    }
    return grouped;
  }

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private searchService: SearchService,
    private messageService: MessageService
  ) {
    this.entityTypes.forEach(type => {
      this.selectedEntityTypes[type] = true;
    });
  }

  ngOnInit(): void {
    const query = this.route.snapshot.queryParamMap.get('q');
    if (query) {
      this.searchQuery = query;
      this.performSearch();
    }
  }

  performSearch(): void {
    if (this.searchQuery.length < 3) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'Please enter at least 3 characters to search'
      });
      return;
    }

    this.loading = true;
    const selectedTypes = Object.keys(this.selectedEntityTypes).filter(type => this.selectedEntityTypes[type]);

    this.searchService.search(this.searchQuery, selectedTypes.length > 0 ? selectedTypes : undefined).subscribe({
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
    }
  }
}
