import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { RouterModule } from '@angular/router';
import { InvoiceService } from '../../../core/services/invoice.service';
import { Invoice, INVOICE_STATUSES } from '../../../core/models/invoice.model';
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
import { InvoiceFormComponent } from '../invoice-form/invoice-form.component';
import { TagModule } from 'primeng/tag';
import { TooltipModule } from 'primeng/tooltip';

type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

@Component({
  selector: 'app-invoice-list',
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
    InvoiceFormComponent,
    TagModule,
    TooltipModule
  ],
  providers: [MessageService, ConfirmationService, DatePipe],
  templateUrl: './invoice-list.component.html',
  styleUrls: ['./invoice-list.component.scss']
})
export class InvoiceListComponent implements OnInit {
  invoices: Invoice[] = [];
  loading = false;
  searchTerm = '';
  selectedStatus: string | null = null;
  showCreateDialog = false;
  selectedInvoice: Invoice | null = null;

  statusOptions = INVOICE_STATUSES.map(status => ({ label: status, value: status }));

  constructor(
    private invoiceService: InvoiceService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadInvoices();
  }

  loadInvoices(): void {
    this.loading = true;
    this.invoiceService.getAllInvoices().subscribe({
      next: (invoices) => {
        this.invoices = invoices;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load invoices'
        });
      }
    });
  }

  loadOverdue(): void {
    this.loading = true;
    this.invoiceService.getOverdueInvoices().subscribe({
      next: (invoices) => {
        this.invoices = invoices;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  onSearch(): void {
    if (this.searchTerm.length > 2 || this.searchTerm.length === 0) {
      this.loading = true;
      this.invoiceService.getAllInvoices(this.searchTerm).subscribe({
        next: (invoices) => {
          this.invoices = invoices;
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
    this.invoiceService.getAllInvoices(undefined, this.selectedStatus || undefined).subscribe({
      next: (invoices) => {
        this.invoices = invoices;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  editInvoice(invoice: Invoice): void {
    this.selectedInvoice = invoice;
    this.showCreateDialog = true;
  }

  confirmDelete(invoice: Invoice): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete invoice "${invoice.invoiceNumber}"?`,
      header: 'Confirm Delete',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.deleteInvoice(invoice);
      }
    });
  }

  deleteInvoice(invoice: Invoice): void {
    if (invoice.id) {
      this.invoiceService.deleteInvoice(invoice.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Invoice deleted successfully'
          });
          this.loadInvoices();
        },
        error: () => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete invoice'
          });
        }
      });
    }
  }

  onInvoiceSaved(): void {
    this.showCreateDialog = false;
    this.loadInvoices();
  }

  resetForm(): void {
    this.selectedInvoice = null;
  }

  getStatusSeverity(status?: string): TagSeverity {
    if (status === 'Paid') return 'success';
    if (status === 'Sent' || status === 'Partially Paid') return 'info';
    if (status === 'Overdue') return 'danger';
    if (status === 'Cancelled') return 'secondary';
    return 'warn';
  }

  isOverdue(invoice: Invoice): boolean {
    if (invoice.dueDate && invoice.status !== 'Paid' && invoice.status !== 'Cancelled') {
      const dueDate = new Date(invoice.dueDate);
      const today = new Date();
      return dueDate < today;
    }
    return false;
  }
}


