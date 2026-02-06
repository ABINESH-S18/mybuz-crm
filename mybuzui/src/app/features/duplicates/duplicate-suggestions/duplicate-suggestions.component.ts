import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { DuplicateService } from '../../../core/services/duplicate.service';
import { DuplicateSuggestion, DuplicateCheckRequest } from '../../../core/models/duplicate.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TagModule } from 'primeng/tag';
import { ProgressBarModule } from 'primeng/progressbar';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-duplicate-suggestions',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    CardModule,
    ButtonModule,
    TagModule,
    ProgressBarModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './duplicate-suggestions.component.html',
  styleUrls: ['./duplicate-suggestions.component.scss']
})
export class DuplicateSuggestionsComponent implements OnInit {
  @Input() moduleName: string = '';
  @Input() recordData: Record<string, any> = {};
  @Input() recordId?: string;

  suggestions: DuplicateSuggestion[] = [];
  loading = false;

  constructor(
    private duplicateService: DuplicateService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    if (this.moduleName && Object.keys(this.recordData).length > 0) {
      this.checkDuplicates();
    }
  }

  checkDuplicates(): void {
    this.loading = true;
    const request: DuplicateCheckRequest = {
      moduleName: this.moduleName,
      recordId: this.recordId,
      recordData: this.recordData
    };

    this.duplicateService.checkDuplicates(request).subscribe({
      next: (response) => {
        this.suggestions = response.suggestions || [];
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to check for duplicates'
        });
      }
    });
  }

  getRecordName(record: any): string {
    if (!record) return 'Unknown';
    if (record.name) return record.name;
    if (record.firstName && record.lastName) {
      return `${record.firstName} ${record.lastName}`;
    }
    if (record.firstName) return record.firstName;
    if (record.email1) return record.email1;
    if (record.id) return record.id;
    return 'Unknown Record';
  }

  getRecordLink(record: any): string {
    if (!record || !record.id) return '#';
    const module = this.moduleName.toLowerCase();
    return `/${module}s/${record.id}`;
  }

  ignoreSuggestion(suggestion: DuplicateSuggestion): void {
    this.suggestions = this.suggestions.filter(s => s.recordId !== suggestion.recordId);
    this.messageService.add({
      severity: 'info',
      summary: 'Ignored',
      detail: 'Duplicate suggestion ignored'
    });
  }
}
