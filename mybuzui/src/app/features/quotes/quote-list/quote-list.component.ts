import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { QuoteService } from '../../../core/services/quote.service';
import { Quote, QUOTE_STATUSES } from '../../../core/models/quote.model';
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
import { QuoteFormComponent } from '../quote-form/quote-form.component';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-quote-list',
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
    QuoteFormComponent,
    TagModule,
    TooltipModule
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './quote-list.component.html',
  styleUrls: ['./quote-list.component.scss']
})
export class QuoteListComponent implements OnInit {
  quotes: Quote[] = [];
  loading = false;
  searchTerm = '';
  selectedStatus: string | null = null;
  showCreateDialog = false;
  selectedQuote: Quote | null = null;

  statusOptions = QUOTE_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private quoteService: QuoteService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadQuotes();
  }

  loadQuotes(): void {
    this.loading = true;
    this.quoteService.getAllQuotes().subscribe({
      next: (quotes) => {
        this.quotes = quotes;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load quotes'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.quoteService.getAllQuotes(this.searchTerm).subscribe({
        next: (quotes) => {
          this.quotes = quotes;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  onStatusFilter(): void {
    this.loading = true;
    this.quoteService.getAllQuotes(undefined, this.selectedStatus || undefined).subscribe({
      next: (quotes) => {
        this.quotes = quotes;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  editQuote(quote: Quote): void {
    this.selectedQuote = quote;
    this.showCreateDialog = true;
  }

  confirmDelete(quote: Quote): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete quote "${quote.quoteNumber}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteQuote(quote);
      }
    });
  }

  deleteQuote(quote: Quote): void {
    if (quote.id) {
      this.quoteService.deleteQuote(quote.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Quote deleted successfully'
          });
          this.loadQuotes();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete quote'
          });
        }
      });
    }
  }

  onQuoteSaved(): void {
    this.showCreateDialog = false;
    this.loadQuotes();
  }

  resetForm(): void {
    this.selectedQuote = null;
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Accepted' || status === 'Approved') return 'success';
    if (status === 'Sent') return 'info';
    if (status === 'Rejected' || status === 'Expired') return 'danger';
    return 'secondary';
  }
}


