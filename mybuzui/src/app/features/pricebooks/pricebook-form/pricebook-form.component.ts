import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PriceBook, PRICE_BOOK_STATUSES } from '../../../core/models/pricebook.model';
import { PriceBookService } from '../../../core/services/pricebook.service';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { CheckboxModule } from 'primeng/checkbox';
import { DatePickerModule } from 'primeng/datepicker';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-pricebook-form',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    CheckboxModule,
    DatePickerModule,
    ToastModule
  ],
  providers: [MessageService],
  templateUrl: './pricebook-form.component.html',
  styleUrls: ['./pricebook-form.component.scss']
})
export class PriceBookFormComponent implements OnInit {
  @Input() priceBook: PriceBook | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  priceBookForm: Partial<PriceBook> = {};
  validFrom: Date | null = null;
  validTo: Date | null = null;

  statusOptions = PRICE_BOOK_STATUSES.map(s => ({ label: s, value: s }));

  constructor(
    private priceBookService: PriceBookService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    if (this.priceBook) {
      this.priceBookForm = { ...this.priceBook };
      if (this.priceBook.validFrom) this.validFrom = new Date(this.priceBook.validFrom);
      if (this.priceBook.validTo) this.validTo = new Date(this.priceBook.validTo);
    } else {
      this.priceBookForm = {
        status: 'Active',
        isDefault: false
      };
    }
  }

  save(): void {
    if (!this.priceBookForm.name) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please enter a price book name'
      });
      return;
    }

    const priceBookToSave: PriceBook = {
      ...this.priceBookForm,
      validFrom: this.validFrom ? this.validFrom.toISOString().split('T')[0] : undefined,
      validTo: this.validTo ? this.validTo.toISOString().split('T')[0] : undefined
    } as PriceBook;

    if (this.priceBook?.id) {
      this.priceBookService.updatePriceBook(this.priceBook.id, priceBookToSave).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Price book updated successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update price book'
          });
        }
      });
    } else {
      this.priceBookService.createPriceBook(priceBookToSave).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Price book created successfully'
          });
          this.saved.emit();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to create price book'
          });
        }
      });
    }
  }

  cancel(): void {
    this.cancelled.emit();
  }
}


