import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { PriceBookService } from '../../../core/services/pricebook.service';
import { PriceBook, PriceBookEntry, ProductPriceRequest, ProductPriceResponse } from '../../../core/models/pricebook.model';
import { ProductService } from '../../../core/services/product.service';
import { Product } from '../../../core/models/product.model';
import { CardModule } from 'primeng/card';
import { ButtonModule } from 'primeng/button';
import { TabsModule } from 'primeng/tabs';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { InputNumberModule } from 'primeng/inputnumber';
import { DatePickerModule } from 'primeng/datepicker';
import { SelectModule } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { FormsModule } from '@angular/forms';
import { TagModule } from 'primeng/tag';

@Component({
  selector: 'app-pricebook-detail',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule,
    CardModule,
    ButtonModule,
    TabsModule,
    TableModule,
    DialogModule,
    InputTextModule,
    InputNumberModule,
    DatePickerModule,
    SelectModule,
    ToastModule,
    TagModule
  ],
  providers: [MessageService, DatePipe],
  templateUrl: './pricebook-detail.component.html',
  styleUrls: ['./pricebook-detail.component.scss']
})
export class PriceBookDetailComponent implements OnInit {
  priceBook: PriceBook | null = null;
  entries: PriceBookEntry[] = [];
  loading = false;
  showEntryDialog = false;
  showPriceLookupDialog = false;
  selectedEntry: PriceBookEntry | null = null;
  entryForm: Partial<PriceBookEntry> = {};
  products: Product[] = [];
  selectedProduct: Product | null = null;

  // Price Lookup
  priceLookupRequest: ProductPriceRequest = {
    productId: '',
    quantity: 1
  };
  priceLookupResponse: ProductPriceResponse | null = null;

  validFrom: Date | null = null;
  validTo: Date | null = null;

  constructor(
    private route: ActivatedRoute,
    private priceBookService: PriceBookService,
    private productService: ProductService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadPriceBook(id);
      this.loadEntries(id);
    }
    this.loadProducts();
  }

  loadPriceBook(id: string): void {
    this.loading = true;
    this.priceBookService.getPriceBookById(id).subscribe({
      next: (priceBook) => {
        this.priceBook = priceBook;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load price book'
        });
      }
    });
  }

  loadEntries(priceBookId: string): void {
    this.priceBookService.getPriceBookEntries(priceBookId).subscribe({
      next: (entries) => {
        this.entries = entries;
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load price book entries'
        });
      }
    });
  }

  loadProducts(): void {
    this.productService.getAllProducts().subscribe({
      next: (products) => {
        this.products = products;
      }
    });
  }

  addEntry(): void {
    this.selectedEntry = null;
    this.entryForm = {
      unitPrice: 0
    };
    this.validFrom = null;
    this.validTo = null;
    this.showEntryDialog = true;
  }

  editEntry(entry: PriceBookEntry): void {
    this.selectedEntry = entry;
    this.entryForm = { ...entry };
    if (entry.validFrom) this.validFrom = new Date(entry.validFrom);
    if (entry.validTo) this.validTo = new Date(entry.validTo);
    this.showEntryDialog = true;
  }

  saveEntry(): void {
    if (!this.priceBook?.id || !this.entryForm.productId || !this.entryForm.unitPrice) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please fill in required fields'
      });
      return;
    }

    const entryToSave: PriceBookEntry = {
      ...this.entryForm,
      validFrom: this.validFrom ? this.validFrom.toISOString().split('T')[0] : undefined,
      validTo: this.validTo ? this.validTo.toISOString().split('T')[0] : undefined
    } as PriceBookEntry;

    if (this.selectedEntry?.id) {
      this.priceBookService.updatePriceBookEntry(
        this.priceBook.id,
        this.selectedEntry.id,
        entryToSave
      ).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Price book entry updated successfully'
          });
          this.showEntryDialog = false;
          this.loadEntries(this.priceBook!.id!);
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to update entry'
          });
        }
      });
    } else {
      this.priceBookService.addPriceBookEntry(this.priceBook.id, entryToSave).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Price book entry added successfully'
          });
          this.showEntryDialog = false;
          this.loadEntries(this.priceBook!.id!);
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to add entry'
          });
        }
      });
    }
  }

  deleteEntry(entry: PriceBookEntry): void {
    if (this.priceBook?.id && entry.id) {
      this.priceBookService.deletePriceBookEntry(this.priceBook.id, entry.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Entry deleted successfully'
          });
          this.loadEntries(this.priceBook!.id!);
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete entry'
          });
        }
      });
    }
  }

  lookupPrice(): void {
    if (!this.priceLookupRequest.productId) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Validation',
        detail: 'Please select a product'
      });
      return;
    }

    this.priceBookService.getProductPrice(this.priceLookupRequest).subscribe({
      next: (response) => {
        this.priceLookupResponse = response;
      },
      error: () => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to lookup price'
        });
      }
    });
  }

  resetEntryForm(): void {
    this.selectedEntry = null;
    this.entryForm = {};
    this.validFrom = null;
    this.validTo = null;
  }

  onProductSelect(product: Product): void {
    this.selectedProduct = product;
    this.entryForm.productId = product.id;
    this.entryForm.productName = product.name;
    if (product.unitPrice) {
      this.entryForm.unitPrice = product.unitPrice;
      this.entryForm.listPrice = product.unitPrice;
    }
  }
}


