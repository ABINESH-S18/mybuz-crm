import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { PriceBookService } from '../../../core/services/pricebook.service';
import { PriceBook, PRICE_BOOK_STATUSES } from '../../../core/models/pricebook.model';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService } from 'primeng/api';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';
import { PriceBookFormComponent } from '../pricebook-form/pricebook-form.component';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-pricebook-list',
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
    TagModule,
    TooltipModule,
    PriceBookFormComponent
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './pricebook-list.component.html',
  styleUrls: ['./pricebook-list.component.scss']
})
export class PriceBookListComponent implements OnInit {
  priceBooks: PriceBook[] = [];
  loading = false;
  searchTerm = '';
  selectedStatus: string | null = null;
  showCreateDialog = false;
  selectedPriceBook: PriceBook | null = null;

  statusOptions = PRICE_BOOK_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private priceBookService: PriceBookService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadPriceBooks();
  }

  loadPriceBooks(): void {
    this.loading = true;
    this.priceBookService.getAllPriceBooks().subscribe({
      next: (priceBooks) => {
        this.priceBooks = priceBooks;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load price books'
        });
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loadPriceBooks();
    }
  }

  onStatusFilter(): void {
    this.loadPriceBooks();
  }

  editPriceBook(priceBook: PriceBook): void {
    this.selectedPriceBook = priceBook;
    this.showCreateDialog = true;
  }

  confirmDelete(priceBook: PriceBook): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete price book "${priceBook.name}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deletePriceBook(priceBook);
      }
    });
  }

  deletePriceBook(priceBook: PriceBook): void {
    if (priceBook.id) {
      this.priceBookService.deletePriceBook(priceBook.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Price book deleted successfully'
          });
          this.loadPriceBooks();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete price book'
          });
        }
      });
    }
  }

  onPriceBookSaved(): void {
    this.showCreateDialog = false;
    this.loadPriceBooks();
  }

  resetForm(): void {
    this.selectedPriceBook = null;
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Active') return 'success';
    if (status === 'Inactive') return 'secondary';
    if (status === 'Expired') return 'danger';
    return 'warn';
  }
}


